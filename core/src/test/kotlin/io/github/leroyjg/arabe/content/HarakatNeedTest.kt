package io.github.leroyjg.arabe.content

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Quels écrans gardent leurs voyelles quand l'élève les masque. */
class HarakatNeedTest {
    private fun question(prompt: String, vararg choices: String) =
        QuestionScreen("c.a#1", Txt(fr = prompt), choices.map { Txt(fr = it) }, 0)

    @Test
    fun `une question sur une voyelle garde ses voyelles`() {
        assertTrue(question("Quelle voyelle porte la 2ᵉ lettre ?", "une damma", "une kasra").needsHarakat())
    }

    @Test
    fun `des choix qui nomment une voyelle suffisent`() {
        assertTrue(question("Que porte le {ar|ع} ?", "une fatha", "un soukoûn").needsHarakat())
    }

    @Test
    fun `une question ordinaire n'est pas concernée`() {
        assertFalse(question("Que veut dire {ar|كِتَابٌ} ?", "un livre", "une porte").needsHarakat())
    }

    @Test
    fun `un vrai ou faux sur une kasra garde ses voyelles`() {
        val s = TrueFalseScreen("c.a#2", Statement(fr = "Le {ar|ك} porte une kasra."), true)
        assertTrue(s.needsHarakat())
    }

    @Test
    fun `une saisie aux voyelles obligatoires garde ses voyelles`() {
        val s = TypingScreen("c.a#3", ask = TypingAsk.QUESTION, answers = listOf("يَكْتُبُ"), question = "كَتَبَ", harakat = true)
        assertTrue(s.needsHarakat())
        assertFalse(s.copy(harakat = false).needsHarakat())
    }

    @Test
    fun `une astuce n'est jamais concernée`() {
        assertFalse(TipScreen("c.a#4", "Une voyelle", emptyList()).needsHarakat())
    }
}
