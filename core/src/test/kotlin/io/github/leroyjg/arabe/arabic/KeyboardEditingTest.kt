package io.github.leroyjg.arabe.arabic

import kotlin.test.Test
import kotlin.test.assertEquals

class KeyboardEditingTest {
    private fun typeAll(vararg keys: String) = keys.fold("") { t, k -> KeyboardEditing.type(t, k) }

    @Test
    fun `lettres et voyelles`() {
        assertEquals("كَتَبَ", typeAll("ك", "َ", "ت", "َ", "ب", "َ"))
    }

    @Test
    fun `une voyelle remplace la précédente, la shadda reste`() {
        assertEquals("بَ", typeAll("ب", "ُ", "َ"))
        assertEquals("رِّ", typeAll("ر", "ّ", "َ", "ِ"))
        assertEquals("رَّ", typeAll("ر", "َ", "ّ", "ّ"))
    }

    @Test
    fun `un signe sans lettre avant est ignoré`() {
        assertEquals("", typeAll("َ"))
        assertEquals("كِتَابٌ ", typeAll("ك", "ِ", "ت", "َ", "ا", "ب", "ٌ", " ", "َ"))
    }

    @Test
    fun `espace, ponctuation et guillemets`() {
        assertEquals("", typeAll(" "))
        assertEquals("نَعَمْ، ", typeAll("ن", "َ", "ع", "َ", "م", "ْ", " ", "،", " ", " "))
        assertEquals("«بَ»", typeAll("« »", "ب", "َ", " ", "« »"))
    }

    @Test
    fun `effacer`() {
        assertEquals("ب", KeyboardEditing.delete("بَ"))
        assertEquals("", KeyboardEditing.delete(""))
    }
}
