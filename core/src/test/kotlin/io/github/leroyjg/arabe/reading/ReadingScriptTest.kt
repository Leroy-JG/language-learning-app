package io.github.leroyjg.arabe.reading

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReadingScriptTest {
    private fun needs(ar: String) = ReadingScript.needs(ar)

    @Test
    fun `ce qu'il faut savoir pour lire un mot`() {
        assertEquals(setOf("ba", "alif", "a_long", "fatha", "tanwin_oun"), needs("بَابٌ"))
        assertEquals(setOf("mim", "nun", "kasra", "sukun"), needs("مِنْ"))
        assertEquals(setOf("ba", "ya", "ta", "ay", "fatha", "tanwin_oun"), needs("بَيْتٌ"))
        assertEquals(setOf("ya", "waw", "mim", "aw", "fatha", "tanwin_oun"), needs("يَوْمٌ"))
        assertEquals(setOf("nun", "waw", "ra", "ou_long", "damma", "tanwin_oun"), needs("نُورٌ"))
        assertEquals(setOf("dal", "ya", "kaf", "i_long", "kasra", "tanwin_oun"), needs("دِيكٌ"))
        assertEquals(setOf("sin", "kaf", "ra", "damma", "shadda_a", "fatha", "tanwin_oun"), needs("سُكَّرٌ"))
        assertEquals(setOf("jim", "ya", "dal", "fatha", "kasra", "shadda_i", "tanwin_oun"), needs("جَيِّدٌ"))
        assertEquals(setOf("ba", "ra", "dal", "fatha", "sukun", "tanwin_an", "alif"), needs("بَرْدًا"))
        assertEquals(setOf("hamza", "ba", "fatha", "tanwin_oun"), needs("أَبٌ"))
        assertEquals(setOf("ha", "dhal", "alif", "a_long", "fatha", "petit_alif"), needs("هٰذَا"))
        assertEquals(setOf("allah"), needs("اللَّهُ"))
    }

    @Test
    fun `l'article et l'enchaînement`() {
        assertTrue("article_lune" in needs("الْبَيْتُ"))
        assertFalse("liaison" in needs("الْبَيْتُ"))
        assertFalse("shadda_a" in needs("الشَّمْسُ"))
        assertTrue("article_soleil" in needs("الشَّمْسُ"))
        assertTrue(needs("يَوْمُ السَّبْتِ").containsAll(listOf("article_soleil", "liaison")))
        assertTrue(needs("الْحَمْدُ لِلَّهِ").containsAll(listOf("article_lune", "allah")))
    }

    @Test
    fun `une lettre seule se reconnaît, attachée ou non`() {
        assertEquals(setOf("ha"), needs("ه"))
        assertEquals(setOf("ba"), needs("ـبـ"))
        assertEquals(setOf("alif"), needs("ا"))
        // Une voyelle montrée seule : le signe, aucune lettre.
        assertEquals(listOf(setOf("fatha"), setOf("kasra"), setOf("damma")), listOf("◌َ", "◌ِ", "◌ُ").map { needs(it) })
        assertEquals(1, ReadingScript.letters("ـبـ"))
        assertEquals(3, ReadingScript.letters("كَلْبٌ"))
        assertFalse(ReadingScript.hasMarks("كلب"))
        assertTrue(ReadingScript.hasMarks("بَ"))
    }

    @Test
    fun `le hā seul se montre rond, jamais attaché`() {
        val round = "\u06d5"
        assertEquals(round, ReadingScript.display("ه"))
        assertEquals("$round\u064e", ReadingScript.display("هَ"))
        assertEquals("هـ", ReadingScript.display("هـ"))
        assertEquals("ـه", ReadingScript.display("ـه"))
        assertEquals("هَلْ", ReadingScript.display("هَلْ"))
        assertEquals("وَجْهٌ", ReadingScript.display("وَجْهٌ"))
        assertEquals("بَ", ReadingScript.display("بَ"))
    }
}
