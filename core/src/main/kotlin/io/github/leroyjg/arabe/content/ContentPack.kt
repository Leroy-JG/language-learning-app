package io.github.leroyjg.arabe.content

import java.util.zip.Inflater

/**
 * Les textes des cours, rangés dans un seul fichier de l'APK (docs/poids.md). Les fichiers d'un même chapitre se ressemblent
 * beaucoup : compressés ensemble, ils prennent un tiers de place en moins, et l'app, qui les lit tous à chaque démarrage,
 * n'ouvre plus trois mille fichiers. Chaque texte est rendu tel qu'il était, vérifié à chaque compilation.
 *
 * Forme du fichier (nombres de 4 octets, octet de poids fort d'abord) :
 * - 8 octets « LOURACRS », 1 octet de version, la taille du sommaire compressé, puis sa taille ;
 * - le sommaire : une ligne par groupe de fichiers compressés ensemble (dossier, taille compressée, taille, puis le nom et la
 *   taille de chaque fichier), séparés par des tabulations ;
 * - les groupes, l'un derrière l'autre.
 *
 * [part] lit un morceau du fichier ; il est appelé depuis plusieurs fils.
 */
class ContentPack(private val part: (offset: Long, size: Int) -> ByteArray) : ContentSource {
    private class Group(val folder: String, val offset: Long, val packed: Int, val size: Int, val files: Map<String, IntRange>)

    private val groups: List<Group>
    private val byFile: Map<String, Group>

    /** Les chapitres : les dossiers dont tous les fichiers sont dans un seul groupe. */
    private val byFolder: Map<String, Group>

    init {
        val head = part(0, HEAD)
        require(head.copyOf(MAGIC.size).contentEquals(MAGIC) && head[MAGIC.size] == VERSION) { "fichier des cours illisible" }
        val packed = head.int(MAGIC.size + 1)
        val summary = inflate(part(HEAD.toLong(), packed), head.int(MAGIC.size + 5)).decodeToString()
        var offset = HEAD.toLong() + packed
        groups = summary.lines().filter { it.isNotEmpty() }.map { line ->
            val words = line.split('\t')
            var from = 0
            val files = words.drop(3).chunked(2).associate { (name, size) ->
                val range = from until from + size.toInt()
                from += size.toInt()
                "${words[0]}/$name" to range
            }
            Group(words[0], offset, words[1].toInt(), words[2].toInt(), files).also { offset += it.packed }
        }
        byFile = groups.flatMap { group -> group.files.keys.map { it to group } }.toMap()
        byFolder = groups.groupBy { it.folder }.filterValues { it.size == 1 }.mapValues { it.value.single() }
    }

    /** Tous les fichiers rangés. */
    val files: Set<String> get() = byFile.keys

    override fun read(path: String): String? = byFile[path]?.let { group -> text(open(group), group.files.getValue(path)) }

    override fun list(dir: String): List<String>? =
        byFile.keys.filter { it.startsWith("$dir/") }.map { it.removePrefix("$dir/").substringBefore('/') }.distinct().sorted().ifEmpty { null }

    /** Un chapitre, décompressé une seule fois pour tous ses fichiers. */
    override fun folder(dir: String): ContentSource {
        val group = byFolder[dir] ?: return this
        val bytes = open(group)
        return object : ContentSource {
            override fun read(path: String): String? = group.files[path]?.let { text(bytes, it) }
            override fun list(dir: String): List<String>? = this@ContentPack.list(dir)
        }
    }

    private fun open(group: Group): ByteArray = inflate(part(group.offset, group.packed), group.size)

    private fun text(bytes: ByteArray, range: IntRange): String = bytes.decodeToString(range.first, range.last + 1)

    private fun inflate(packed: ByteArray, size: Int): ByteArray {
        val out = ByteArray(size)
        val inflater = Inflater()
        try {
            inflater.setInput(packed)
            var done = 0
            while (done < size) {
                val count = inflater.inflate(out, done, size - done)
                check(count > 0) { DAMAGED }
                done += count
            }
            // Un octet de plus demandé : arrivé à la fin, le décompresseur vérifie la somme de contrôle.
            check(inflater.inflate(ByteArray(1)) == 0 && inflater.finished()) { DAMAGED }
        } finally {
            inflater.end()
        }
        return out
    }

    companion object {
        /** Fichier de l'APK où sont rangés les textes des cours. */
        const val PATH = "cours/loura.cours"

        internal val MAGIC = "LOURACRS".encodeToByteArray()
        internal const val VERSION: Byte = 1
        internal val HEAD = MAGIC.size + 1 + 4 + 4
        private const val DAMAGED = "fichier des cours abîmé"
    }
}
