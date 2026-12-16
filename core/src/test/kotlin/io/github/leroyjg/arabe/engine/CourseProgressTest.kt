package io.github.leroyjg.arabe.engine

import io.github.leroyjg.arabe.TestContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CourseProgressTest {
    private val course = TestContent.course
    private val all = course.activities
    private val level = course.levels.first()

    @Test
    fun `rien n'est verrouillé, la première leçon est proposée`() {
        val p = CourseProgress(course, emptySet())
        assertTrue(all.all { p.state(it) == LessonState.AVAILABLE })
        assertEquals(all[0], p.next)
        assertEquals(0f, p.fraction(level))
    }

    @Test
    fun `la leçon proposée est la première non terminée, même dans le désordre`() {
        val p = CourseProgress(course, setOf(all[0].id, all[2].id))
        assertEquals(LessonState.COMPLETED, p.state(all[0]))
        assertEquals(LessonState.AVAILABLE, p.state(all[1]))
        assertEquals(all[1], p.next)
        val chapter2 = course.chapters[1]
        val ahead = CourseProgress(course, chapter2.activities.map { it.id }.toSet())
        assertEquals(all[0], ahead.next)
        assertEquals(chapter2.activities.size, ahead.completedIn(chapter2))
        assertEquals(1f, ahead.fraction(chapter2))
        assertEquals(0, ahead.completedIn(course.chapters[0]))
    }

    @Test
    fun `tout terminé, ids inconnus ignorés`() {
        val done = CourseProgress(course, all.map { it.id }.toSet() + "id.disparu")
        assertNull(done.next)
        assertEquals(1f, done.fraction(level))
        assertEquals(all.size, course.levels.sumOf { done.completedIn(it) })
        assertTrue(course.levels.filter { it.chapters.isNotEmpty() }.all { done.fraction(it) == 1f })
    }

    @Test
    fun `on reprend après la leçon la plus avancée, pas à la première sautée`() {
        val start = CourseProgress(course, emptySet())
        assertEquals(all[0], start.resume)
        assertEquals(all[0], start.resumeIn(level))
        assertNull(start.furthest)
        val p = CourseProgress(course, setOf(all[2].id))
        assertEquals(all[0], p.next)
        assertEquals(all[2], p.furthest)
        assertEquals(all[3], p.resume)
        val levelActivities = level.chapters.flatMap { it.activities }
        val endOfLevel = CourseProgress(course, setOf(levelActivities.last().id))
        assertNull(endOfLevel.resumeIn(level))
        val doneAll = CourseProgress(course, all.map { it.id }.toSet())
        assertNull(doneAll.resume)
    }
}
