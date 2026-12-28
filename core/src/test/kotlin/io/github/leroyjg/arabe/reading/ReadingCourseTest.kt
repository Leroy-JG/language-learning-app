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
    fun `chaque lettre apprise a sa fiche, et chaque dessin se trace au moins une fois`() {
        // Les lettres de même corps ne diffèrent que par leurs points ; au début et au milieu, ن et ي ont le corps de ب.
        val bodies = listOf("بتث", "جحخ", "دذ", "رز", "سش", "صض", "طظ", "عغ", "هة")
        fun family(ar: String, form: String): String = (if (form == "debut" || form == "milieu") listOf("بتثني") + bodies else bodies).firstOrNull { ar in it } ?: ar
        val traced = course.lessons.flatMap { it.screens }.filterIsInstance<TraceScreen>().filter { !it.memory }.flatMap { it.forms }.toSet()
        // `لا` se montre dans la leçon de l'alif, sans fiche à part.
        for (letter in course.letters.filter { it.id != "lamalif" }) {
            val first = course.lessons.indexOfFirst { letter.id in it.introduces }
            val screens = course.lessons.drop(first).take(2).flatMap { it.screens }
            assertTrue(screens.any { it is LetterScreen && it.letter == letter.id }, "pas de fiche pour ${letter.ar}")
            assertTrue(screens.any { it is TraceScreen && it.letter == letter.id }, "pas de tracé pour ${letter.ar}")
            for (form in letter.forms.filter { it.trace != null }) {
                assertTrue(family(letter.ar, form.id).any { "$it.${form.id}" in traced }, "${letter.ar} ${form.id} ne se trace jamais")
            }
        }
    }

    @Test
    fun `une leçon tient en quelques minutes`() {
        course.lessons.forEach { assertTrue(it.minutes() in 2..7, "${it.id} : ${it.minutes()} min") }
    }

    @Test
    fun `un tracé reste dans l'encre de la lettre et finit au bout`() {
        val traced = course.letters.flatMap { l -> l.forms.mapNotNull { it.trace } }.toSet()
        assertTrue(traced.size > 95, "${traced.size} formes tracées")
        for (key in traced) {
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
            val shape = form.trace?.let(course.shapes::getValue) ?: continue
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
