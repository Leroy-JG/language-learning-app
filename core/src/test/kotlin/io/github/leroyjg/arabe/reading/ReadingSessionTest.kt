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
    fun `une lettre mal tracée de mémoire compte comme une erreur, et ses formes ratées reviennent à la fin`() {
        val guided = TraceScreen("l#04", "ba", listOf("ب.seule"))
        val memory = TraceScreen("l#05", "ba", listOf("ب.debut", "ب.fin"), memory = true)
        val s = ReadingSession(listOf(guided, memory, first))
        assertEquals(2, s.exerciseCount)
        // Suivre les flèches ne se note pas.
        s.answered(false)
        s.next()
        s.answered(false, again = memory.copy(forms = listOf("ب.fin")))
        s.next()
        s.answered(true)
        s.next()
        assertTrue(s.isRetry)
        assertEquals(listOf("ب.fin"), (s.current as TraceScreen).forms)
        s.answered(false)
        s.next()
        assertTrue(s.finished)
        assertEquals(1, s.firstTryCorrect)
        assertEquals(0.5, s.score)
    }

    @Test
    fun `une lettre à écrire cinq fois est notée, et ratée, elle revient à écrire deux fois`() {
        val write = WriteScreen("l#06", "ba", "ب.seule", 5)
        val s = ReadingSession(listOf(write, first))
        assertEquals(2, s.exerciseCount)
        s.answered(false, again = write.copy(times = 2))
        s.next()
        s.answered(true)
        s.next()
        assertEquals(2, (s.current as WriteScreen).times)
        assertTrue(s.isRetry)
        s.answered(true)
        s.next()
        assertTrue(s.finished)
        assertEquals(1, s.firstTryCorrect)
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
