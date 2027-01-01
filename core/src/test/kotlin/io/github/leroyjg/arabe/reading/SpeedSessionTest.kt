package io.github.leroyjg.arabe.reading

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Les manches de 60 secondes. */
class SpeedSessionTest {
    private val rounds = readingCourse.lessons.mapNotNull { it.round }
    private val round = rounds.first()

    @Test
    fun `vingt questions, quatre réponses dont la bonne, et toujours une des plus trompeuses`() {
        for (r in rounds) repeat(5) { seed ->
            val s = SpeedSession(r, Random(seed))
            assertEquals(r.questions.map { it.id }.toSet(), s.turns.map { it.question.id }.toSet())
            assertEquals(SpeedSession.QUESTIONS, s.turns.size)
            for (t in s.turns) {
                assertEquals(SpeedSession.CHOICES, t.choices.toSet().size, t.question.id)
                assertEquals(1, t.choices.count { it == t.right }, t.question.id)
                assertTrue(t.question.others.take(2).any { it in t.choices }, t.question.id)
            }
        }
    }

    /** Choix de l'utilisateur, 1er janvier : huit bonnes réponses quand il faut écouter, douze quand la question s'affiche. */
    @Test
    fun `une manche se valide à huit bonnes réponses à l'écoute, à douze quand la lettre s'affiche`() {
        assertEquals(mapOf(SpeedGame.LETTER to 8, SpeedGame.SOUND to 12, SpeedGame.WORD to 8), SpeedGame.entries.associateWith { it.toPass })
        for (game in SpeedGame.entries) {
            val s = SpeedSession(rounds.first { it.game == game }, Random(3))
            fun answer(right: Boolean) = s.current!!.let { turn -> s.answer(if (right) turn.right else turn.choices.first { it != turn.right }) }
            repeat(game.toPass - 1) { answer(true) }
            answer(false)
            assertFalse(s.passed, "$game : ${s.score} bonnes réponses")
            answer(true)
            assertTrue(s.passed, "$game : ${s.score} bonnes réponses")
        }
    }

    /** « Quand je relance le même speed round, il ne faut pas que ce soit le même ordre qu'avant » ; pareil pour les réponses. */
    @Test
    fun `rejouer change l'ordre des questions, les réponses et leur place`() {
        val games = (1..30).map { SpeedSession(round, Random(it)) }
        assertEquals(30, games.map { g -> g.turns.map { it.question.id } }.toSet().size)
        for (q in round.questions) {
            val turns = games.map { g -> g.turns.first { it.question.id == q.id } }
            assertEquals(setOf(0, 1, 2, 3), turns.map { it.choices.indexOf(it.right) }.toSet(), q.id)
            if (q.others.size > 3) assertTrue(turns.map { it.choices.toSet() }.toSet().size > 1, q.id)
        }
        // Chaque question passe un peu partout dans la manche.
        for (q in round.questions) assertTrue(games.map { g -> g.turns.indexOfFirst { it.question.id == q.id } }.toSet().size > 8, q.id)
    }

    @Test
    fun `jamais la même lettre deux fois de suite`() {
        for (r in rounds.filter { it.game != SpeedGame.WORD }) repeat(40) { seed ->
            val letters = SpeedSession(r, Random(seed)).turns.map { ReadingScript.needs(it.right.ar!!).first() }
            letters.zipWithNext { a, b -> assertNotEquals(a, b, "$letters") }
        }
    }

    @Test
    fun `soixante secondes, qui continuent entre deux questions et ne comptent pas l'absence`() {
        val s = SpeedSession(round, Random(1))
        assertEquals(60_000, s.remaining)
        repeat(100) { s.tick(16) }
        assertEquals(1_600, s.elapsed)
        s.tick(45_000)
        assertEquals(1_700, s.elapsed, "l'app était en arrière-plan")
        s.tick(-5)
        assertEquals(1_700, s.elapsed)
        while (!s.finished) s.tick(100)
        assertTrue(s.timeUp)
        assertEquals(0, s.remaining)
        assertNull(s.current)
        assertNull(s.answer(s.turns.first().right), "trop tard")
        assertEquals(0, s.score)
        assertEquals(0, s.bestStreak)
    }

    @Test
    fun `le score, la série et ce qui est à réentendre`() {
        val s = SpeedSession(round, Random(3))
        fun right() = s.answer(s.current!!.right)
        fun wrong() = s.answer(s.current!!.let { t -> t.choices.first { it != t.right } })
        assertEquals(true, right())
        assertEquals(true, right())
        assertEquals(2, s.streak)
        val lost = s.current!!.question
        assertEquals(false, wrong())
        assertEquals(0, s.streak)
        assertEquals(2, s.bestStreak)
        assertEquals(listOf(true, true, false), s.answers)
        assertEquals(listOf(lost), s.missed)
        repeat(17) { right() }
        assertTrue(s.finished)
        assertFalse(s.timeUp)
        assertEquals(19, s.score)
        assertEquals(17, s.streak)
        assertEquals(17, s.bestStreak)
        val end = s.elapsed
        s.tick(50)
        assertEquals(end, s.elapsed, "une manche finie n'use plus de temps")
    }
}
