package io.github.leroyjg.arabe.reading

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReadingSessionTest {
    private val note = NoteScreen("l#01", "Titre", listOf(TextBlock("Texte.")))
    private val first = AskScreen("l#02", "Question ?", choices = listOf("oui", "non"))
    private val second = AskScreen("l#03", "Autre ?", choices = listOf("oui", "non"))

    @Test
    fun `un écran raté revient une fois, à la fin`() {
        val s = ReadingSession(listOf(note, first, second))
        s.next()
        s.answered(false)
        s.next()
        assertFalse(s.isRetry)
        s.answered(true)
        s.next()
        assertEquals(first, s.current)
        assertTrue(s.isRetry)
        s.answered(false)
        s.next()
        assertTrue(s.finished)
        assertNull(s.current)
        assertFalse(s.isRetry)
        assertEquals(1, s.firstTryCorrect)
        assertEquals(0.5, s.score)
        assertEquals(1f, s.progress)
    }

    @Test
    fun `une leçon sans faute finit au dernier écran`() {
        val s = ReadingSession(listOf(note, first))
        s.next()
        s.answered(true)
        s.next()
        assertTrue(s.finished)
        assertEquals(1.0, s.score)
        s.next()
        assertTrue(s.finished)
    }

    @Test
    fun `une leçon qui montre seulement compte comme réussie`() {
        val s = ReadingSession(listOf(note))
        s.answered(false)
        s.next()
        assertTrue(s.finished)
        assertEquals(1.0, s.score)
    }
}
