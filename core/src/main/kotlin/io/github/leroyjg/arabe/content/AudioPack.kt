package io.github.leroyjg.arabe.content

/**
 * Les sons de l'app, rangés dans un seul fichier de l'APK (docs/poids.md).
 *
 * Chaque son est un petit fichier WebM (voix en Opus) fabriqué par `tools/generate_audio.py`. Un cinquième de son poids
 * n'est que de l'emballage, le même dans les 28 501 fichiers : étiquettes, index, un en-tête toutes les 20
 * millisecondes. Le rangement ne garde que la voix et les quelques octets qui permettent de refaire l'emballage
 * ([OpusWebm]) : [load] rend le fichier d'origine **à l'octet près**, vérifié pour chaque son à chaque compilation.
 *
 * Forme du fichier (nombres : octet de poids fort d'abord) :
 * - 8 octets « LOURASON », 1 octet de version, 4 octets : le nombre de sons ;
 * - le nom de chaque son (10 octets, voir [Audio.packKey]), dans l'ordre croissant ;
 * - la fin de chaque son dans la zone des sons (4 octets), dans le même ordre ;
 * - les sons, l'un derrière l'autre.
 *
 * [read] lit un morceau du fichier ; il est appelé depuis plusieurs fils.
 */
class AudioPack(private val read: (offset: Long, size: Int) -> ByteArray) {
    private val names: ByteArray
    private val ends: ByteArray
    private val sounds: Long

    /** Nombre de sons rangés. */
    val size: Int

    init {
        val head = read(0, HEAD)
        require(head.copyOf(MAGIC.size).contentEquals(MAGIC) && head[MAGIC.size] == VERSION) { "fichier des sons illisible" }
        size = head.int(MAGIC.size + 1)
        val index = read(HEAD.toLong(), size * (Audio.PACK_KEY + END))
        names = index.copyOf(size * Audio.PACK_KEY)
        ends = index.copyOfRange(names.size, index.size)
        sounds = HEAD.toLong() + index.size
    }

    /** Ce son est-il enregistré dans l'app ? */
    operator fun contains(path: String): Boolean = find(Audio.packKey(path)) >= 0

    /** Le fichier du son [path] (« audio/….webm » ou « .mp3 »), tel qu'il était avant le rangement ; null s'il n'existe pas. */
    fun load(path: String): ByteArray? {
        val i = find(Audio.packKey(path))
        if (i < 0) return null
        val from = if (i == 0) 0L else end(i - 1)
        return unpack(read(sounds + from, (end(i) - from).toInt()))
    }

    private fun end(i: Int): Long = ends.int(i * END).toLong() and 0xFFFFFFFFL

    /** Rang du nom [key] (recherche par dichotomie), ou un nombre négatif s'il est absent. */
    private fun find(key: ByteArray): Int {
        var low = 0
        var high = size - 1
        while (low <= high) {
            val middle = (low + high) ushr 1
            val order = compare(key, middle)
            when {
                order == 0 -> return middle
                order < 0 -> high = middle - 1
                else -> low = middle + 1
            }
        }
        return -1
    }

    private fun compare(key: ByteArray, i: Int): Int {
        val at = i * Audio.PACK_KEY
        for (k in key.indices) {
            val order = (key[k].toInt() and 0xFF) - (names[at + k].toInt() and 0xFF)
            if (order != 0) return order
        }
        return 0
    }

    companion object {
        internal val MAGIC = "LOURASON".encodeToByteArray()
        internal const val VERSION: Byte = 1
        internal const val END = 4
        internal val HEAD = MAGIC.size + 1 + 4

        /** Premier octet d'un son : le fichier d'origine suit tel quel, ou la voix sans son emballage. */
        private const val AS_IS = 0
        private const val VOICE = 1

        /** Présence de chaque partie facultative, dans le même octet que [VOICE]. */
        private const val FULL_RATE = 2
        private const val PADDED = 4
        private const val TWO_KINDS = 8

        /**
         * Range un fichier : sa voix seule si l'on sait refaire exactement le même fichier, sinon le fichier entier.
         * Rien n'est donc jamais perdu, même si l'outil qui fabrique les sons change un jour.
         */
        fun pack(file: ByteArray): ByteArray {
            val voice = OpusWebm.parse(file)?.let(::packVoice)
            if (voice != null && unpack(voice).contentEquals(file)) return voice
            return byteArrayOf(AS_IS.toByte()) + file
        }

        /**
         * La voix : l'octet de forme, le numéro de piste (8 octets), le nombre de paquets (2), le silence ajouté à la fin
         * (2, s'il est noté), le premier octet commun aux paquets (1), puis, s'il y a deux sortes de paquets, l'autre premier
         * octet et la sorte de chacun (1 bit) ; ensuite la longueur de chaque paquet (1 octet) et les paquets, sans leur
         * premier octet. Null si un son ne tient pas dans cette forme.
         */
        private fun packVoice(sound: OpusWebm.Sound): ByteArray? {
            val packets = sound.packets
            val padding = sound.padding
            if (packets.isEmpty() || packets.size > 0xFFFF || packets.any { it.isEmpty() || it.size > 0x100 }) return null
            if (padding != null && padding !in 0..0xFFFF) return null
            val kinds = packets.map { it[0] }.distinct()
            if (kinds.size > 2) return null
            val out = Bytes(packets.sumOf { it.size } + 64)
            out.number(
                (VOICE or (if (sound.fullRate) FULL_RATE else 0) or (if (padding != null) PADDED else 0) or (if (kinds.size == 2) TWO_KINDS else 0)).toLong(),
                1,
            )
            out.bytes(sound.track)
            out.number(packets.size.toLong(), 2)
            if (padding != null) out.number(padding.toLong(), 2)
            out.number(kinds[0].toLong(), 1)
            if (kinds.size == 2) {
                out.number(kinds[1].toLong(), 1)
                val bits = ByteArray((packets.size + 7) / 8)
                packets.forEachIndexed { i, p -> if (p[0] == kinds[1]) bits[i / 8] = (bits[i / 8].toInt() or (1 shl (i % 8))).toByte() }
                out.bytes(bits)
            }
            packets.forEach { out.number((it.size - 1).toLong(), 1) }
            packets.forEach { out.bytes(it, from = 1) }
            return out.toByteArray()
        }

        /** Le fichier d'origine d'un son rangé par [pack]. */
        fun unpack(record: ByteArray): ByteArray {
            val form = record[0].toInt()
            if (form == AS_IS) return record.copyOfRange(1, record.size)
            require(form and VOICE != 0) { "son illisible" }
            var at = 1
            fun number(bytes: Int): Int {
                var value = 0
                repeat(bytes) { value = (value shl 8) or (record[at++].toInt() and 0xFF) }
                return value
            }
            val track = record.copyOfRange(at, at + OpusWebm.TRACK).also { at += OpusWebm.TRACK }
            val count = number(2)
            val padding = if (form and PADDED != 0) number(2) else null
            val first = number(1).toByte()
            var second = first
            var bits: ByteArray? = null
            if (form and TWO_KINDS != 0) {
                second = number(1).toByte()
                bits = record.copyOfRange(at, at + (count + 7) / 8).also { at += it.size }
            }
            val lengths = at
            at += count
            val packets = List(count) { i ->
                val length = record[lengths + i].toInt() and 0xFF
                val packet = ByteArray(length + 1)
                packet[0] = if (bits != null && (bits[i / 8].toInt() shr (i % 8)) and 1 == 1) second else first
                record.copyInto(packet, 1, at, at + length)
                at += length
                packet
            }
            return OpusWebm.write(OpusWebm.Sound(track, form and FULL_RATE != 0, padding, packets))
        }
    }
}

/**
 * L'emballage des sons : un fichier WebM comme l'écrit ffmpeg pour une voix en Opus (une piste, un paquet toutes les 20 ms).
 * Tout s'y calcule à partir des paquets : positions, tailles, durée, index.
 */
object OpusWebm {
    /** Un son sans son emballage. */
    class Sound(
        /** Le numéro de la piste, tiré au hasard à la fabrication ([TRACK] octets). */
        val track: ByteArray,
        /** Rythme annoncé : 48 000 échantillons par seconde, ou 24 000. */
        val fullRate: Boolean,
        /** Silence ajouté à la fin par l'encodeur, en échantillons du rythme annoncé ; null s'il n'est pas noté. */
        val padding: Int?,
        /** Les paquets Opus, l'un derrière l'autre. */
        val packets: List<ByteArray>,
    )

    const val TRACK = 8

    /** Le fichier WebM de [sound]. */
    fun write(sound: Sound): ByteArray {
        val rate = if (sound.fullRate) 48_000 else 24_000
        val count = sound.packets.size
        val last = count - 1

        // Un paquet dure 20 ms ; annoncé à 24 000, le temps écrit est décalé d'une milliseconde après le premier (un arrondi).
        fun time(i: Int): Int = if (i == 0 || sound.fullRate) i * PACKET_MS else i * PACKET_MS + 1
        val lastMs = when {
            sound.fullRate || sound.padding == null -> PACKET_MS
            else -> rounded((rate / 50 - sound.padding) * 1_000L, rate.toLong()).toInt().takeIf { it != 0 } ?: PACKET_MS
        }
        val duration = time(last) + lastMs

        val info = element(
            0x1549A966,
            element(0x2AD7B1, number(1_000_000)),
            element(0x4D80, MUXER),
            element(0x5741, MUXER),
            element(0x4489, real(duration)),
        )
        val audio = element(0xE1, element(0x9F, byteArrayOf(1)), element(0xB5, real(rate)), element(0x6264, byteArrayOf(32)))
        val track = element(
            0xAE,
            element(0xD7, byteArrayOf(1)),
            element(0x73C5, sound.track),
            element(0x9C, byteArrayOf(0)),
            element(0x22B59C, "und".encodeToByteArray()),
            element(0x88, byteArrayOf(0)),
            element(0x86, "A_OPUS".encodeToByteArray()),
            element(0x56AA, number(6_500_000)),
            element(0x56BB, number(80_000_000)),
            element(0x83, byteArrayOf(2)),
            audio,
            element(0x63A2, OPUS_HEAD),
            sizeBytes = 8,
        )
        val tracks = element(0x1654AE6B, track)
        val tags = element(
            0x1254C367,
            element(0x7373, element(0x63C0), tag("ENCODER", MUXER)),
            element(
                0x7373,
                element(0x63C0, element(0x63C5, sound.track)),
                tag("ENCODER", ENCODER),
                tag("DURATION", clock(duration).encodeToByteArray() + 0),
            ),
        )
        val tracksAt = INFO_AT + info.size
        val tagsAt = tracksAt + tracks.size
        val clustersAt = tagsAt + tags.size

        // Les paquets, par groupes d'environ cinq secondes, et l'index qui dit où commence chaque groupe.
        val clusters = Bytes(sound.packets.sumOf { it.size } + count * 8 + 64)
        val cues = Bytes()
        val firstGroup = if (sound.fullRate) GROUP else GROUP - 1
        var start = 0
        while (start < count) {
            var end = if (start == 0) firstGroup else start + GROUP
            // Le dernier paquet ne commence jamais un groupe à lui seul.
            if (end >= last) end = count
            val origin = time(start)
            val group = Bytes((end - start) * 80)
            group.bytes(element(0xE7, number(origin.toLong())))
            val firstBlockAt = group.size
            for (i in start until end) {
                val packet = sound.packets[i]
                val block = Bytes(packet.size + 4)
                block.number(0x81, 1)
                block.number((time(i) - origin).toLong(), 2)
                if (i == last && sound.padding != null) {
                    block.number(0, 1)
                    block.bytes(packet)
                    val padding = signed(rounded(sound.padding * 1_000_000_000L, rate.toLong()))
                    group.bytes(element(0xA0, element(0xA1, block.toByteArray()), element(0x75A2, padding)))
                } else {
                    block.number(0x80, 1)
                    block.bytes(packet)
                    group.bytes(element(0xA3, block.toByteArray()))
                }
            }
            cues.bytes(
                element(
                    0xBB,
                    element(0xB3, number(origin.toLong())),
                    element(
                        0xB7,
                        element(0xF7, byteArrayOf(1)),
                        element(0xF1, number((clustersAt + clusters.size).toLong())),
                        element(0xF0, number(firstBlockAt.toLong())),
                    ),
                ),
            )
            clusters.bytes(element(0x1F43B675, group.toByteArray()))
            start = end
        }

        val seek = element(
            0x114D9B74,
            seekTo(0x1549A966, INFO_AT),
            seekTo(0x1654AE6B, tracksAt),
            seekTo(0x1254C367, tagsAt),
            seekTo(0x1C53BB6B, clustersAt + clusters.size),
        )
        // La place réservée au sommaire est complétée par du vide.
        val gap = element(0xEC, ByteArray(INFO_AT - seek.size - 9), sizeBytes = 8)
        val segment = element(0x18538067, seek, gap, info, tracks, tags, clusters.toByteArray(), element(0x1C53BB6B, cues.toByteArray()), sizeBytes = 8)
        return START + segment
    }

    /**
     * Lit la voix d'un fichier WebM ; null si ce n'en est pas un. Le résultat n'est qu'une proposition : [AudioPack.pack]
     * vérifie que [write] redonne exactement le même fichier.
     */
    fun parse(file: ByteArray): Sound? = try {
        val packets = mutableListOf<ByteArray>()
        var track: ByteArray? = null
        var rate = 0L
        var paddingNs: Long? = null

        fun walk(from: Int, to: Int) {
            var at = from
            while (at < to) {
                val idLength = file[at].leadingLength()
                val id = file.big(at, idLength)
                at += idLength
                val sizeLength = file[at].leadingLength()
                val length = file.big(at, sizeLength) and ((1L shl (7 * sizeLength)) - 1)
                at += sizeLength
                require(length <= to - at) { "élément trop long" }
                val size = length.toInt()
                when (id) {
                    // Éléments qui en contiennent d'autres : segment, pistes, piste, son, groupe, paquet accompagné.
                    0x18538067L, 0x1654AE6BL, 0xAEL, 0xE1L, 0x1F43B675L, 0xA0L -> walk(at, at + size)
                    0x73C5L -> track = file.copyOfRange(at, at + size)
                    0xB5L -> rate = Double.fromBits(file.big(at, size)).toLong()
                    0xA3L, 0xA1L -> packets += file.copyOfRange(at + 4, at + size)
                    0x75A2L -> paddingNs = file.big(at, size)
                }
                at += size
            }
        }
        walk(0, file.size)
        val uid = track
        if (uid == null || uid.size != TRACK || rate !in listOf(24_000L, 48_000L)) {
            null
        } else {
            Sound(uid, rate == 48_000L, paddingNs?.let { rounded(it * rate, 1_000_000_000L).toInt() }, packets)
        }
    } catch (_: IndexOutOfBoundsException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private const val PACKET_MS = 20

    /** Paquets par groupe : cinq secondes. */
    private const val GROUP = 250

    /** Place de la fiche du fichier, juste après le sommaire. */
    private const val INFO_AT = 161

    private val MUXER = "Lavf60.16.100".encodeToByteArray()
    private val ENCODER = "Lavc60.31.102 libopus".encodeToByteArray()

    /** « OpusHead », version 1, une voie, 312 échantillons d'élan, enregistré à 24 000. */
    private val OPUS_HEAD = "OpusHead".encodeToByteArray() + byteArrayOf(1, 1, 0x38, 0x01, 0xC0.toByte(), 0x5D, 0, 0, 0, 0, 0)

    private val START = element(
        0x1A45DFA3,
        element(0x4286, byteArrayOf(1)),
        element(0x42F7, byteArrayOf(1)),
        element(0x42F2, byteArrayOf(4)),
        element(0x42F3, byteArrayOf(8)),
        element(0x4282, "webm".encodeToByteArray()),
        element(0x4287, byteArrayOf(4)),
        element(0x4285, byteArrayOf(2)),
    )

    private fun tag(name: String, value: ByteArray): ByteArray = element(0x67C8, element(0x45A3, name.encodeToByteArray()), element(0x4487, value))

    private fun seekTo(id: Int, position: Int): ByteArray =
        element(0x4DBB, element(0x53AB, number(id.toLong())), element(0x53AC, number(position.toLong())))

    /** « 00:00:01.040000000 ». */
    private fun clock(ms: Int): String {
        fun two(n: Int) = n.toString().padStart(2, '0')
        return "${two(ms / 3_600_000)}:${two(ms / 60_000 % 60)}:${two(ms / 1_000 % 60)}.${(ms % 1_000).toString().padStart(3, '0')}000000"
    }

    /** Division arrondie au plus proche (les nombres sont positifs). */
    private fun rounded(value: Long, by: Long): Long = (2 * value + by) / (2 * by)

    /** Un élément : son nom, sa taille (sur [sizeBytes] octets, 0 : le moins possible), son contenu. */
    private fun element(id: Int, vararg parts: ByteArray, sizeBytes: Int = 0): ByteArray {
        val size = parts.sumOf { it.size }
        var length = sizeBytes
        if (length == 0) {
            length = 1
            while (size >= (1L shl (7 * length)) - 1) length++
        }
        val out = Bytes(size + 12)
        out.bytes(number(id.toLong()))
        out.number((1L shl (7 * length)) or size.toLong(), length)
        parts.forEach { out.bytes(it) }
        return out.toByteArray()
    }

    /** Un nombre positif, sur le moins d'octets possible. */
    private fun number(value: Long): ByteArray {
        var length = 1
        while (length < 8 && value ushr (8 * length) != 0L) length++
        return Bytes(length).also { it.number(value, length) }.toByteArray()
    }

    /** Un nombre qui peut être négatif : son premier bit doit rester libre. */
    private fun signed(value: Long): ByteArray {
        var length = 1
        while (length < 8 && value !in -(1L shl (8 * length - 1)) until (1L shl (8 * length - 1))) length++
        return Bytes(length).also { it.number(value, length) }.toByteArray()
    }

    private fun real(value: Int): ByteArray = Bytes(8).also { it.number(value.toDouble().toRawBits(), 8) }.toByteArray()

    /** Longueur d'un nom ou d'une taille, donnée par ses premiers bits. */
    private fun Byte.leadingLength(): Int {
        val value = toInt() and 0xFF
        require(value != 0) { "élément illisible" }
        return value.countLeadingZeroBits() - 24 + 1
    }

    private fun ByteArray.big(at: Int, length: Int): Long {
        var value = 0L
        for (i in at until at + length) value = (value shl 8) or (this[i].toLong() and 0xFF)
        return value
    }
}

/** Le nombre de 4 octets écrit à la place [at], octet de poids fort d'abord. */
internal fun ByteArray.int(at: Int): Int {
    var value = 0
    for (i in at until at + 4) value = (value shl 8) or (this[i].toInt() and 0xFF)
    return value
}

/** Des octets écrits l'un derrière l'autre. */
internal class Bytes(capacity: Int = 64) {
    private var data = ByteArray(maxOf(capacity, 16))
    var size = 0
        private set

    fun bytes(source: ByteArray, from: Int = 0) {
        val length = source.size - from
        reserve(length)
        source.copyInto(data, size, from, source.size)
        size += length
    }

    /** [value] sur [length] octets, octet de poids fort d'abord. */
    fun number(value: Long, length: Int) {
        reserve(length)
        for (i in length - 1 downTo 0) data[size++] = (value ushr (8 * i)).toByte()
    }

    fun toByteArray(): ByteArray = data.copyOf(size)

    private fun reserve(length: Int) {
        if (size + length > data.size) data = data.copyOf(maxOf(data.size * 2, size + length))
    }
}
