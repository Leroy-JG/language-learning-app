package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.ContentJson
import io.github.leroyjg.arabe.content.ContentSource
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import java.security.MessageDigest

/** Le cours « L'alphabet arabe », chargé et prêt à servir. */
class ReadingCourse(
    val letters: List<Letter>,
    val signs: List<Sign>,
    val chapters: List<ReadingChapter>,
    /** Dessins des formes de lettres (clé : `ب.debut`). */
    val shapes: Map<String, LetterShape>,
    /** Mots dessinés avec une lettre mise en avant (clé : [LetterForm.word], puis `#`, puis l'id de la forme). */
    val words: Map<String, WordShape>,
    val mouth: Mouth,
    /** Sons découpés : ce qu'on écrit (`بَ`, `nom:ب`), puis ses enregistrements. */
    val sounds: Map<String, List<String>>,
) {
    val lessons: List<ReadingLesson> = chapters.flatMap { it.lessons }
    val deck: ReadingDeck by lazy { ReadingDeck(this) }

    /** Le premier écran du cursus où l'on écrit une lettre de mémoire : le seul qui explique « J'avais bon » (demande de l'utilisateur, 2 janvier). */
    val firstMemoryTrace: String? = lessons.asSequence().flatMap { it.screens }.firstOrNull { it is TraceScreen && it.memory }?.id

    private val lettersById = letters.associateBy { it.id }
    private val signsById = signs.associateBy { it.id }
    private val lessonsById = lessons.associateBy { it.id }
    private val chapterOf = chapters.flatMap { c -> c.lessons.map { it.id to c } }.toMap()

    fun letter(id: String): Letter? = lettersById[id]
    fun sign(id: String): Sign? = signsById[id]
    fun lesson(id: String): ReadingLesson? = lessonsById[id]
    fun chapterOf(lessonId: String): ReadingChapter? = chapterOf[lessonId]

    /** Ce qui est fait : les leçons finies ([completed]), et les manches validées, d'après le plus de bonnes réponses qu'on y ait eues ([best]). */
    fun done(completed: Set<String>, best: Map<String, Int>): Set<String> =
        completed.filterTo(mutableSetOf()) { id -> lesson(id)?.round?.let { (best[id] ?: 0) >= it.game.toPass } ?: true }

    /**
     * La prochaine leçon : celle qui suit l'étape faite la plus avancée du cursus, ou null si c'est la dernière (demande de l'utilisateur, 1er janvier ; comme dans les cours,
     * [io.github.leroyjg.arabe.engine.CourseProgress.resume]). Ce qu'on a sauté ne ramène jamais en arrière : cela reste à faire sur le chemin, si l'on veut.
     */
    fun next(completed: Set<String>): ReadingLesson? = lessons.getOrNull(lessons.indexOfLast { it.id in completed } + 1)

    /** Toutes les leçons de [chapter] sont-elles faites ? Les manches n'y comptent pas : on joue si l'on veut. */
    fun finished(chapter: ReadingChapter, completed: Set<String>): Boolean = chapter.lessons.all { it.round != null || it.id in completed }

    /** Les 28 lettres, dans l'ordre de l'alphabet. */
    val alphabet: List<Letter> = letters.filter { it.rank != null }.sortedBy { it.rank }

    /** Les lettres de l'alphabet déjà vues dans une leçon, dans l'ordre de l'alphabet. */
    fun knownLetters(completed: Set<String>): List<Letter> {
        val met = lessons.filter { it.id in completed }.flatMap { it.introduces }.toSet()
        return alphabet.filter { it.id in met }
    }

    /** Les lettres (et formes à part) vues jusqu'à la leçon [lessonId], elle comprise. */
    fun metUpTo(lessonId: String): Set<String> = lessons.take(lessons.indexOfFirst { it.id == lessonId } + 1).flatMap { it.introduces }.filter { it in lettersById }.toSet()

    /** Combien de leçons de ce cours sont faites, sans compter les manches : l'accueil et Réviser s'ouvrent peu à peu. */
    fun lessonsDone(completed: Set<String>): Int = lessons.count { it.round == null && it.id in completed }

    companion object {
        /** Dossier du cours dans le contenu. */
        const val DIR = "lire"

        /** Les leçons et les séances de ce cours, dans l'historique commun à toute l'app. */
        const val LESSON_PREFIX = "lire."
        const val LETTERS_IN_ALPHABET = 28

        /** Formes à part, enseignées comme des lettres mais qui n'en sont pas dans l'alphabet. */
        val EXTRA_LETTERS = setOf("hamza", "tamarbuta", "maqsura", "lamalif")
    }
}

/** Où est rangé un son du cours, parmi ceux de l'app. */
object ReadingSounds {
    fun path(name: String): String = "audio/${ReadingCourse.DIR}/$name.webm"
}

/** Lit le cours dans [source] ; ce qui manque ou ne se lit pas va dans [issues]. */
class ReadingLoader(private val source: ContentSource) {
    val issues = mutableListOf<ContentIssue>()

    fun load(): ReadingCourse? {
        val files = source.list(ReadingCourse.DIR) ?: return null
        val folder = source.folder(ReadingCourse.DIR)
        val chapterFiles = files.filter { CHAPTER.matches(it) }.sorted()
        val letters = read(folder, "lettres.json", LettersFile.serializer())
        val chapters = chapterFiles.mapNotNull { read(folder, it, ReadingChapter.serializer()) }
        val shapes = read(folder, "traces.json", MapSerializer(String.serializer(), LetterShape.serializer()))
        val words = read(folder, "mots.json", MapSerializer(String.serializer(), WordShape.serializer()))
        val mouth = read(folder, "bouche.json", Mouth.serializer())
        val sounds = read(folder, "sons.json", MapSerializer(String.serializer(), ListSerializer(String.serializer())))
        if (letters == null || shapes == null || words == null || mouth == null || sounds == null) return null
        return ReadingCourse(letters.letters, letters.signs, chapters, shapes, words, mouth, sounds)
    }

    private fun <T> read(folder: ContentSource, name: String, serializer: KSerializer<T>): T? {
        val path = "${ReadingCourse.DIR}/$name"
        val text = folder.read(path)
        if (text == null) {
            issues += ContentIssue(path, "fichier absent")
            return null
        }
        return try {
            ContentJson.decodeFromString(serializer, text)
        } catch (e: SerializationException) {
            issues += ContentIssue(path, e.message ?: "illisible")
            null
        }
    }

    private companion object {
        val CHAPTER = Regex("c\\d\\d\\.json")
    }
}

/** Un nombre tiré d'un texte, toujours le même : pour mélanger des choix sans que l'ordre change quand l'écran tourne. */
internal fun seedOf(text: String): Long =
    MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)).take(8).fold(0L) { acc, b -> (acc shl 8) or (b.toLong() and 0xff) }
