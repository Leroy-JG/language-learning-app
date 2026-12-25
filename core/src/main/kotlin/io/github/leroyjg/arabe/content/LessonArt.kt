package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.arabic.Markup

/**
 * Ce qui illustre une leçon dans la liste de son chapitre : son image quand elle montre de quoi parle la leçon (une mosquée,
 * une boutique), sinon un mot arabe qu'elle enseigne, sinon le symbole de sa nature. Une image passe-partout (un livre, une
 * étoile) se répétait jusqu'à vingt-huit fois de suite.
 */
sealed interface LessonArt {
    data class Picture(val icon: String) : LessonArt

    data class Word(val ar: String) : LessonArt

    data object Symbol : LessonArt

    companion object {
        /** Images passe-partout : elles ne disent rien de la leçon, sauf si elle présente ce mot-là (`كِتَابٌ`). */
        private val GENERIC = setOf(
            "book", "books", "notebook", "pen", "puzzle", "star", "pointing", "speech", "question", "telescope", "eye", "key",
        )

        /** Au-delà, un mot s'écrirait trop petit dans le médaillon. */
        const val MAX_LETTERS = 7

        /** Les leçons qui expliquent quelque chose. */
        private val TEACHING = setOf(ActivityType.GRAMMAR, ActivityType.VOCABULARY, ActivityType.REVIEW)

        /** Mots fréquents dans les explications, mais qui ne disent rien de la leçon. */
        private val SKIPPED = setOf("الْ", "أَلْ", "اصْطِلَاحًا", "لُغَةً")

        /** L'image de chaque leçon de [chapter] (par identifiant), sans montrer deux fois la même chose tant que c'est possible. */
        fun of(chapter: Chapter, course: Course): Map<String, LessonArt> {
            val shown = mutableSetOf<LessonArt>()
            return chapter.activities.associate { activity ->
                val picture = if (activity.file.word == null) picture(activity, course) else null
                val word = word(activity, course, shown)
                val art = picture?.takeIf { it !in shown } ?: word ?: picture ?: Symbol
                shown += art
                activity.id to art
            }
        }

        private fun picture(activity: Activity, course: Course): Picture? {
            val icon = activity.file.icon ?: return null
            return if (icon !in GENERIC || itemsOf(activity, course).any { it.icon == icon }) Picture(icon) else null
        }

        private fun word(activity: Activity, course: Course, shown: Set<LessonArt>): Word? {
            activity.file.word?.let { return Word(ArabicScript.nfc(it)) }
            arabicOf(activity.file.title).firstOrNull { fits(it) }?.let { return Word(it) }
            // Un dialogue ou des exercices n'enseignent pas de mot : leur titre seul peut en citer un.
            if (activity.file.type !in TEACHING) return null
            // D'abord les mots que la leçon présente (même d'une lettre : « وَ ») ; puis ceux de ses explications, seuls ou dans une phrase.
            val presented = itemsOf(activity, course).map { it.ar }
            val quoted = activity.screens.filterIsInstance<TipScreen>().flatMap { tip -> arabicOf(tip.title) + tip.blocks.flatMap { arabicOf(it) } }
            val phrases = presented + quoted
            val words = (presented + (quoted + phrases.flatMap { it.split(' ') }).filter { ArabicScript.lettersOnly(it).length > 1 })
                .filter { fits(it) }.map { Word(it) }
            return words.firstOrNull { it !in shown } ?: words.firstOrNull()
        }

        private fun itemsOf(activity: Activity, course: Course): List<Item> =
            activity.screens.filterIsInstance<PresentScreen>().mapNotNull { course.item(it.item) }

        private fun arabicOf(text: String): List<String> =
            Markup.parse(text, joinArabic = false).segments.filter { it.arabic }.map { it.text }

        private fun arabicOf(block: Block): List<String> = when (block) {
            is ParagraphBlock -> arabicOf(block.text)
            is ExampleBlock -> listOf(block.ar)
            is BreakdownBlock -> block.parts.map { it.ar }
            is CompareBlock -> block.rows.map { it.from.ar }
            is TableBlock -> block.rows.flatten().flatMap { arabicOf(it) }
            is NoteBlock -> arabicOf(block.text)
            // La traduction d'un rappel cite ses mots importants ; son texte arabe les noierait dans une phrase.
            is ResumeBlock -> arabicOf(block.fr)
            is RappelBlock -> arabicOf(block.fr)
            is GalleryBlock, is IllustrationBlock -> emptyList()
        }

        /** Un seul mot, assez court pour le médaillon. */
        fun fits(ar: String): Boolean =
            ar !in SKIPPED && ar.none { it.isWhitespace() || it in "…()[]/◌؟.،:!" } && ArabicScript.lettersOnly(ar).length in 1..MAX_LETTERS
    }
}
