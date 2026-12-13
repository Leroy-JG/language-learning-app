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

    @Test
    fun `effacer retire un caractère à la fois jusqu'à vider le texte`() {
        var text = "بَيْت"
        val steps = mutableListOf<String>()
        while (text.isNotEmpty()) {
            text = KeyboardEditing.delete(text)
            steps += text
        }
        assertEquals(listOf("بَيْ", "بَي", "بَ", "ب", ""), steps)
    }

    @Test
    fun `deux frappes de suite partent chacune du texte à jour`() {
        var text = ""
        for (key in listOf("ك", "ت", "ا", "ب")) text = KeyboardEditing.type(text, key)
        assertEquals("كتاب", text)
        assertEquals("كتا", KeyboardEditing.delete(text))
    }
}
