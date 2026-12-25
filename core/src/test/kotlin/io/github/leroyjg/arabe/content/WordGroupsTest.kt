package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** La tortue (écouter au ralenti) : à côté des mots et des groupes de mots, jamais d'une phrase. */
class WordGroupsTest {
    private val course = TestContent.course

    @Test
    fun `les mots et les groupes de mots`() {
        assertTrue(WordGroups.of("كِتَابٌ"))
        assertTrue(WordGroups.of("ذَهَبَ يَذْهَبُ"))
        assertTrue(WordGroups.of("كِتَابُ زَيْدٍ", "le livre de Zayd"))
        assertTrue(WordGroups.of("فَوْقَ الْمَكْتَبِ", "au-dessus du bureau"))
        assertTrue(WordGroups.of("ثَلَاثَ عَشْرَةَ طَالِبَةً", "treize étudiantes"))
    }

    @Test
    fun `pas les phrases, ponctuées ou non`() {
        assertFalse(WordGroups.of("هٰذَا كِتَابٌ.", "ceci est un livre"))
        assertFalse(WordGroups.of("مَا هٰذَا؟"))
        assertFalse(WordGroups.of("ضَرَبَكَ زَيْدٌ"))
        assertFalse(WordGroups.of("جَاءَ زَيْدٌ", "Zayd est venu"))
        assertFalse(WordGroups.of("هُنَّ يَكْتُبْنَ", "elles écrivent"))
        assertFalse(WordGroups.of("لَوْلَا الْإِسْلَامُ لَهَلَكَ النَّاسُ", "sans l'islam, les gens auraient péri"))
        assertFalse(WordGroups.of("إِيَّاكَ نَعْبُدُ", "« C'est Toi [Seul] que nous adorons » (Coran 1:5)"))
    }

    @Test
    fun `les fiches de vocabulaire, tous les mots et seulement les expressions`() {
        for (item in course.itemsById.values) {
            if (item.kind == ItemKind.WORD) assertTrue(WordGroups.of(item), "${item.id} : ${item.ar}")
            if (item.kind == ItemKind.PHRASE && item.ar.trim().last() in ".؟!") assertFalse(WordGroups.of(item), "${item.id} : ${item.ar}")
        }
    }
}
