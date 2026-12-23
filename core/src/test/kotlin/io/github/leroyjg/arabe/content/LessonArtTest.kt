package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.arabic.ArabicScript
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** L'image d'une leçon : elle montre ce que la leçon enseigne. */
class LessonArtTest {
    private val course = TestContent.course

    private val arts: Map<String, LessonArt> = course.chapters.map { LessonArt.of(it, course) }.reduce { all, chapter -> all + chapter }

    private fun art(id: String): LessonArt = arts.getValue(id)

    @Test
    fun `une image qui montre la lecon est gardee`() {
        assertEquals(LessonArt.Picture("mosque"), art("medine-t1.l02.dialogue-1"))
    }

    @Test
    fun `sinon un mot arabe de la lecon`() {
        assertEquals(LessonArt.Word("ذٰلِكَ"), art("medine-t1.l02.grammar-1"))
        assertEquals(LessonArt.Word("إِنَّ"), art("medine-t2.l01.grammar-3"))
    }

    @Test
    fun `des exercices sans mot dans leur titre prennent le symbole de leur nature`() {
        assertEquals(LessonArt.Symbol, art("medine-t2.l27.practice-1"))
    }

    @Test
    fun `chaque mot est court et complet`() {
        for ((id, art) in arts) {
            val word = (art as? LessonArt.Word)?.ar ?: continue
            assertTrue(ArabicScript.lettersOnly(word).length in 1..7 && word.none { it.isWhitespace() }, "$id : $word")
        }
    }

    @Test
    fun `les lecons qui expliquent ne se ressemblent plus`() {
        for (chapter in course.chapters) {
            var run = 0
            var last: LessonArt? = null
            for (activity in chapter.activities.filter { it.file.type in setOf(ActivityType.GRAMMAR, ActivityType.VOCABULARY, ActivityType.REVIEW) }) {
                val art = art(activity.id)
                run = if (art == last) run + 1 else 1
                last = art
                assertTrue(run <= 3, "${activity.id} : $run fois de suite $art")
            }
        }
    }
}
