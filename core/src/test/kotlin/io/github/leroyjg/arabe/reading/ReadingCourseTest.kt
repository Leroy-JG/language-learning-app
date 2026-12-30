package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioNeed
import io.github.leroyjg.arabe.content.FileContentSource
import java.io.File
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Le cours « Lire l'arabe » tel qu'il est dans l'app. */
internal val readingCourse: ReadingCourse by lazy {
    val loader = ReadingLoader(FileContentSource(TestContent.dir))
    val course = loader.load()
    assertEquals(emptyList(), loader.issues)
    assertNotNull(course)
}

class ReadingCourseTest {
    private val course get() = readingCourse
    private val sounds = File(TestContent.dir.parentFile, "audio")

    @Test
    fun `le cours est complet et sans faute de structure`() {
        val words = TestContent.course
        val issues = ReadingValidator(
            course,
            hasAudio = { File(TestContent.dir.parentFile, it).isFile },
            wordAudio = { text -> Audio.variants(Audio.path(words, AudioNeed(ArabicScript.nfc(text), words.file.defaultVoice))).any { File(TestContent.dir.parentFile, it).isFile } },
        ).validate()
        assertEquals(emptyList(), issues.map { "${it.where} : ${it.message}" })
        assertEquals(10, course.chapters.size)
        assertEquals(28, course.letters.count { it.id !in ReadingCourse.EXTRA_LETTERS })
    }

    @Test
    fun `chaque son découpé existe et chaque fichier sert`() {
        val used = course.sounds.values.flatten()
        assertEquals(used.size, used.toSet().size, "un fichier sert deux fois")
        val files = File(sounds, ReadingCourse.DIR).listFiles()!!.map { it.nameWithoutExtension }.toSet()
        assertEquals(files, used.toSet())
    }

    @Test
    fun `une question d'écoute n'a jamais deux choix qui s'entendent pareil`() {
        // `ا` et `ى` se disent « â », `ة` et `ت` se disent « t » : jamais l'un contre l'autre.
        val same = mapOf('ى' to 'ا', 'ة' to 'ت', 'أ' to 'ء', 'إ' to 'ء', 'ؤ' to 'ء', 'ئ' to 'ء')
        fun heard(ar: String) = ArabicScript.nfc(ar).map { same[it] ?: it }.joinToString("")
        course.lessons.flatMap { it.screens }.forEach { s ->
            val options = when (s) {
                is ListenScreen -> s.choices
                is SeeScreen -> s.sounds
                else -> return@forEach
            }
            assertEquals(options.size, options.map(::heard).toSet().size, "${s.id} : $options")
        }
    }

    @Test
    fun `la bonne réponse d'une leçon est bien ce qu'on entend`() {
        course.lessons.flatMap { it.screens }.forEach { s ->
            if (s is ListenScreen) assertEquals(ArabicScript.nfc(s.sound), ArabicScript.nfc(s.answer), s.id)
            if (s is SeeScreen) assertEquals(ArabicScript.nfc(s.ar), ArabicScript.nfc(s.answer), s.id)
            if (s is BuildScreen) s.extra.forEach { assertFalse(it in s.parts, "${s.id} : $it est à la fois utile et en trop") }
        }
    }

    @Test
    fun `chaque lettre apprise a sa fiche, et chacune de ses formes se trace au moins une fois`() {
        val traced = course.lessons.flatMap { it.screens }.filterIsInstance<TraceScreen>().filter { !it.memory }.flatMap { it.forms }.toSet()
        val forms = course.letters.flatMap { l -> l.forms.map { it.trace } }
        assertEquals(112, forms.toSet().size)
        assertEquals(emptyList(), forms.filter { it !in traced }, "formes jamais tracées dans une leçon")
        // `لا` se montre dans la leçon de l'alif, sans fiche à part.
        for (letter in course.letters.filter { it.id != "lamalif" }) {
            val first = course.lessons.indexOfFirst { letter.id in it.introduces }
            val screens = course.lessons.drop(first).take(2).flatMap { it.screens }
            assertTrue(screens.any { it is LetterScreen && it.letter == letter.id }, "pas de fiche pour ${letter.ar}")
            assertTrue(screens.any { it is TraceScreen && it.letter == letter.id }, "pas de tracé pour ${letter.ar}")
        }
    }

    @Test
    fun `une leçon tient en quelques minutes`() {
        // Dix minutes au plus, quand on écrit cinq fois chacune des formes de la lettre.
        course.lessons.forEach { assertTrue(it.minutes() in 2..10, "${it.id} : ${it.minutes()} min") }
    }

    /** Demande de l'utilisateur, 30 décembre : s'entraîner à écrire la lettre sous toutes ses formes, à différents moments. */
    @Test
    fun `chaque forme s'écrit cinq fois, dans la leçon de sa lettre ou peu après, et jamais deux lignes à la suite`() {
        val lines = course.lessons.flatMapIndexed { n, l -> l.screens.filterIsInstance<WriteScreen>().map { Triple(it.form, n, it.times) } }
        assertEquals(112, lines.map { it.first }.toSet().size)
        assertEquals(112, lines.size, "une forme écrite deux fois cinq fois")
        assertTrue(lines.all { it.third == 5 })
        for (letter in course.letters) {
            val first = course.lessons.indexOfFirst { letter.id in it.introduces }
            letter.forms.forEach { f -> assertTrue(lines.first { it.first == f.trace }.second - first in 0..4, "${f.trace} s'écrit trop tard") }
        }
        course.lessons.forEach { l -> l.screens.zipWithNext { a, b -> assertFalse(a is WriteScreen && b is WriteScreen, "${a.id} et ${b.id}") } }
    }

    /** « Pour n'importe quelle orpheline », dire si la lettre d'après prend sa forme du début ou s'écrit seule. */
    @Test
    fun `chaque orpheline dit ce que devient la lettre suivante`() {
        for (orphan in "ادذرزو") {
            val lesson = course.lessons.first { l -> course.letters.first { it.ar == "$orphan" }.id in l.introduces }
            val figures = lesson.screens.filterIsInstance<NoteScreen>().flatMap { it.blocks }.filterIsInstance<FigureBlock>()
            assertTrue(figures.any { it.name == "suite" && it.ar.orEmpty().startsWith("$orphan ") }, "$orphan : ${lesson.id}")
        }
    }

    @Test
    fun `le bilan de chaque chapitre s'ouvre sur un petit mot`() {
        course.chapters.forEach { c ->
            val first = c.lessons.last().screens.first() as NoteScreen
            assertTrue(first.blocks.filterIsInstance<TextBlock>().any { "Il est temps de vérifier" in it.text }, first.id)
        }
    }

    /** « Il faut qu'à la fin de ce cursus il connaisse les noms arabes » : chacun se lit en lettres latines, puis en arabe, et s'entend. */
    @Test
    fun `chaque signe qui a un nom arabe est appelé par lui dans les leçons`() {
        val texts = course.lessons.flatMap { it.screens }.filterIsInstance<NoteScreen>().flatMap { it.blocks }.filterIsInstance<TextBlock>().joinToString("\n") { it.text }
        for (name in listOf("fatha", "kasra", "damma", "soukoûn", "chadda", "dammatayn", "fathatayn", "kasratayn", "tanwîn", "madd", "madda", "khandjariyya", "qamariyya", "chamsiyya", "hamzat al-wasl")) {
            assertTrue(Regex("(?i)(?<![\\p{L}])$name(?![\\p{L}])").containsMatchIn(texts), name)
        }
        for (script in listOf("شَدَّة", "سُكُون", "تَنْوِين", "مَدَّة", "حَرَكَات", "هَمْزَةُ\u00a0الْوَصْل", "لَام\u00a0قَمَرِيَّة", "لَام\u00a0شَمْسِيَّة")) assertTrue(script in texts, script)
    }

    /** « On ne questionne pas assez sur les lettres dans une forme » : chaque forme est au moins une fois à reconnaître, ou à choisir, hors de son simple tracé. */
    @Test
    fun `chaque forme se demande plusieurs fois`() {
        val exercises = course.lessons.flatMap { it.screens }.filterIsInstance<ReadingExercise>()
        for (letter in course.letters.filter { it.id !in ReadingCourse.EXTRA_LETTERS }) for (form in letter.forms) {
            val asked = exercises.count { s ->
                when (s) {
                    is FindScreen -> s.hits.any { s.cells[it] == form.show }
                    is AskScreen -> s.ar == form.show || form.show in s.choices
                    is MatchScreen -> s.pairs.any { it.left == form.show || it.right == form.show }
                    else -> false
                }
            }
            assertTrue(asked >= 2, "${form.trace} : $asked")
        }
        // Et chaque lettre se cherche dans de vrais mots.
        for (letter in course.letters.filter { it.id !in ReadingCourse.EXTRA_LETTERS }) {
            assertTrue(exercises.any { s -> s is FindScreen && s.letter == letter.id && s.cells.all { c -> ReadingScript.needs(c).size > 2 } }, "pas de chasse dans des mots pour ${letter.ar}")
        }
    }

    @Test
    fun `un tracé reste dans l'encre de la lettre et finit au bout`() {
        for (key in course.letters.flatMap { l -> l.forms.map { it.trace } }) {
            val shape = course.shapes.getValue(key)
            val (left, top, width, height) = shape.frame
            shape.strokes.forEach { stroke ->
                assertTrue(stroke.size >= 2, key)
                stroke.forEach { (x, y, r) ->
                    assertTrue(x in left - 2..left + width + 2 && y in top - 2..top + height + 2, "$key : $x,$y hors du cadre")
                    assertTrue(r in 10..90, "$key : largeur $r")
                }
                // Pas de saut : la plume ne se lève pas au milieu d'un trait.
                stroke.zipWithNext { a, b -> assertTrue(hypot((a[0] - b[0]).toDouble(), (a[1] - b[1]).toDouble()) < 60, "$key : saut entre $a et $b") }
            }
        }
    }

    @Test
    fun `les points d'une lettre sont ceux de l'écriture`() {
        val dots = mapOf(
            "ب" to 1, "ت" to 2, "ث" to 3, "ج" to 1, "خ" to 1, "ذ" to 1, "ز" to 1, "ش" to 3, "ض" to 1, "ظ" to 1, "غ" to 1, "ف" to 1, "ق" to 2, "ن" to 1, "ي" to 2, "ة" to 2,
        )
        for (letter in course.letters.filter { it.id != "hamza" && it.id != "lamalif" }) for (form in letter.forms) {
            val shape = course.shapes.getValue(form.trace)
            assertEquals(dots[letter.ar] ?: 0, shape.dots.size, "${letter.ar} ${form.id}")
        }
    }

    @Test
    fun `le schéma de la bouche existe pour les quatorze lettres qui en ont besoin`() {
        val expected = "ث ذ ر خ غ ق ح ع ه ء ص ض ط ظ".split(' ').toSet()
        assertEquals(expected, course.letters.mapNotNull { it.mouth }.toSet())
        for ((ar, position) in course.mouth.letters) {
            assertTrue(position.tongue in course.mouth.tongues, "$ar : langue ${position.tongue}")
            assertTrue(position.air in course.mouth.air, "$ar : air ${position.air}")
            assertTrue(position.zones.isNotEmpty(), "$ar : aucun repère")
        }
        val points = course.mouth.tongues.values.map { it.size }.toSet()
        assertEquals(1, points.size, "toutes les langues doivent avoir autant de points, pour passer de l'une à l'autre")
    }
}
