package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.arabic.ArabicScript
import java.security.MessageDigest

/** Un audio attendu : le texte envoyé à la synthèse vocale et la voix (docs/content-format.md §10). */
data class AudioNeed(val text: String, val voiceKey: String)

object Audio {
    const val DIR = "audio"

    /**
     * Formats possibles d'un audio, du préféré au plus ancien : Opus (dans un conteneur WebM, lu par Android depuis
     * la version 5), deux fois plus léger que le MP3 pour une voix, adopté le 15 décembre ; puis MP3.
     */
    val EXTENSIONS = listOf("webm", "mp3")

    /** Nom du fichier : empreinte de la voix et du texte, donc régénéré dès que l'un d'eux change. */
    fun fileName(voice: Voice, text: String): String {
        val key = "${voice.provider}|${voice.name}|${voice.rate}|${ArabicScript.nfc(text)}"
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(20) + ".mp3"
    }

    /** Le même audio dans chacun des formats possibles ([EXTENSIONS], dans l'ordre de préférence). */
    fun variants(path: String): List<String> {
        val base = path.substringBeforeLast('.')
        return EXTENSIONS.map { "$base.$it" }
    }

    /** Le fichier sans son extension (pour comparer deux formats du même audio). */
    fun stem(path: String): String = path.substringBeforeLast('.')

    /** Fichier de l'APK où sont rangés tous les sons ([AudioPack]). */
    const val PACK = "sons/loura.sons"

    /** Longueur du nom d'un son dans ce fichier, en octets. */
    const val PACK_KEY = 10

    /**
     * Nom d'un son dans le fichier des sons, quel que soit son format : les vingt chiffres de son empreinte ([fileName]), ou
     * l'empreinte de son nom pour un enregistrement manuel.
     */
    fun packKey(path: String): ByteArray {
        val name = stem(path).removePrefix("$DIR/")
        if (GENERATED.matches(name)) return ByteArray(PACK_KEY) { i -> name.substring(2 * i, 2 * i + 2).toInt(16).toByte() }
        return MessageDigest.getInstance("SHA-256").digest(name.toByteArray(Charsets.UTF_8)).copyOf(PACK_KEY)
    }

    private val GENERATED = Regex("[0-9a-f]{${2 * PACK_KEY}}")

    /** Chemin dans les assets de l'audio d'un texte. */
    fun path(course: Course, need: AudioNeed): String = "$DIR/" + fileName(course.voice(need.voiceKey), need.text)

    /** Audio d'un élément : enregistrement manuel, ou synthèse de `tts` (sinon `ar`). */
    fun itemPath(course: Course, item: Item): String =
        item.audioFile ?: path(course, AudioNeed(item.tts ?: item.ar, item.voice ?: course.file.defaultVoice))

    /** Phrase complète d'un texte à trous (premier choix de chaque trou). */
    fun fillGapSentence(screen: FillGapScreen): String =
        screen.gaps.foldIndexed(screen.sentence) { i, s, gap -> s.replace("{$i}", gap.answers.first()) }

    /** Phrase complète d'une remise en ordre (première suite + ponctuation finale). */
    fun orderSentence(screen: OrderScreen): String =
        screen.answers.first().joinToString(" ") + (screen.punctuation ?: "")

    /** Phrase d'un exercice « repérer ». */
    fun spotSentence(screen: SpotScreen): String = screen.words.joinToString(" ")

    /** Lettres d'un mot à écrire, sans harakat ni alif suscrit (هٰذَا → هذا). */
    fun buildLetters(ar: String): String = ArabicScript.lettersOnly(ar)

    /**
     * Les audios enregistrés (décision de l'utilisateur, « option A ») : le mot (ou la phrase) de chaque élément, les
     * lignes et les mots nouveaux des compréhensions orales, les répliques des dialogues (15 décembre), et la phrase
     * des dictées sans élément (`typing` avec `ask: audio`), où la voix est le seul indice. Tout le reste est lu par
     * la voix du téléphone.
     * C'est la liste que `tools/generate_audio.py` génère et que la validation contrôle.
     */
    fun recorded(course: Course): Set<AudioNeed> {
        val default = course.file.defaultVoice
        val out = linkedSetOf<AudioNeed>()
        for (item in course.itemsById.values) {
            if (item.audioFile == null) out += AudioNeed(ArabicScript.nfc(item.tts ?: item.ar), item.voice ?: default)
        }
        for (activity in course.activities) for (screen in activity.screens) when (screen) {
            is ListeningScreen -> screen.lines.forEach { line ->
                out += AudioNeed(ArabicScript.nfc(line.ar), screen.speakers[line.speaker]?.voice ?: default)
            }
            is TranscriptScreen -> screen.glossary.forEach { out += AudioNeed(ArabicScript.nfc(it.ar), default) }
            // Répliques des dialogues, chacune avec la voix de son personnage (ajouté le 15 décembre).
            is DialogueScreen -> screen.lines.forEach { line ->
                val voice = screen.speakers[line.speaker]?.voice ?: default
                out += AudioNeed(ArabicScript.nfc(line.ar), voice)
                // Les mots cliquables, prononcés seuls, dans la voix du personnage.
                line.glosses.forEach { g ->
                    line.words.getOrNull(g.w)?.let { out += AudioNeed(ArabicScript.nfc(GlossTag.spoken(it)), voice) }
                }
            }
            // Dictée sans élément : on n'a que la voix pour répondre (ajouté le 11 décembre).
            is TypingScreen -> if (screen.ask == TypingAsk.AUDIO && screen.item == null) {
                screen.answers?.firstOrNull()?.let { out += AudioNeed(ArabicScript.nfc(it), default) }
            }
            else -> Unit
        }
        return out
    }

    /** Tous les audios que le contenu pourrait lire (hors enregistrements manuels). */
    fun needs(course: Course): Set<AudioNeed> {
        val default = course.file.defaultVoice
        val out = linkedSetOf<AudioNeed>()
        fun add(text: String?, voice: String? = null) {
            if (text != null) out += AudioNeed(ArabicScript.nfc(text), voice ?: default)
        }
        for (item in course.itemsById.values) {
            if (item.audioFile == null) add(item.tts ?: item.ar, item.voice)
            add(item.plural, item.voice)
            item.synonyms.forEach { add(it, item.voice) }
            item.antonyms.forEach { add(it, item.voice) }
            add(item.example?.ar, item.voice)
        }
        for (activity in course.activities) for (screen in activity.screens) when (screen) {
            is TipScreen -> screen.blocks.forEach { b ->
                when (b) {
                    is ExampleBlock -> add(b.ar)
                    is ResumeBlock -> add(b.ar)
                    is RappelBlock -> add(b.ar)
                    is CompareBlock -> b.rows.forEach { add(it.from.ar); add(it.to.ar) }
                    is BreakdownBlock -> add(b.ar)
                    is ParagraphBlock, is TableBlock, is NoteBlock, is GalleryBlock, is IllustrationBlock -> Unit
                }
            }
            is FillGapScreen -> add(fillGapSentence(screen))
            is OrderScreen -> add(orderSentence(screen))
            is TypingScreen -> {
                add(screen.question)
                add(screen.answers?.firstOrNull()?.let { screen.filled(it) })
            }
            is FillTableScreen -> screen.rows.forEach { row ->
                row.cells.forEach { cell ->
                    add(cell.given)
                    add(cell.answers?.firstOrNull())
                }
            }
            is AnalysisScreen -> {
                add(screen.sentence)
                screen.targets.forEach { add(screen.formula(it)) }
            }
            is TrueFalseScreen -> add(screen.statement.ar)
            is QuestionScreen -> {
                add(screen.prompt.ar)
                screen.choices.forEach { add(it.ar) }
            }
            is MultiScreen -> {
                add(screen.prompt.ar)
                screen.choices.forEach { add(it.ar) }
            }
            is DialogueScreen -> screen.lines.forEach { line ->
                val voice = screen.speakers[line.speaker]?.voice
                add(line.ar, voice)
                line.glosses.forEach { g -> line.words.getOrNull(g.w)?.let { add(GlossTag.spoken(it), voice) } }
            }
            is ListeningScreen -> screen.lines.forEach { line -> add(line.ar, screen.speakers[line.speaker]?.voice) }
            is TranscriptScreen -> screen.glossary.forEach { add(it.ar) }
            is SortScreen -> screen.cards.forEach { add(it.ar) }
            is SpotScreen -> add(spotSentence(screen))
            is PresentScreen, is McqScreen, is MatchScreen, is BuildScreen, is MemoryScreen -> Unit
        }
        return out
    }
}
