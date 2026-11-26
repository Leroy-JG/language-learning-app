package io.github.leroyjg.arabe.engine

import io.github.leroyjg.arabe.arabic.AnswerMatcher.Verdict
import io.github.leroyjg.arabe.content.FillTableScreen
import io.github.leroyjg.arabe.content.TableCell
import io.github.leroyjg.arabe.content.TableRow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FillTableTest {
    // Deux lignes : le verbe est donné, le présent et l'impératif sont à écrire (le présent a deux réponses justes).
    private val screen = FillTableScreen(
        id = "test.table#1",
        columns = listOf("الْمَاضِي", "الْمُضَارِعُ", "الْأَمْرُ"),
        rows = listOf(
            TableRow(listOf(TableCell(given = "كَتَبَ"), TableCell(answers = listOf("يَكْتُبُ")), TableCell(answers = listOf("اُكْتُبْ")))),
            TableRow(listOf(TableCell(given = "نَعِمَ"), TableCell(answers = listOf("يَنْعَمُ", "يَنْعِمُ")), TableCell(given = "اِنْعَمْ"))),
        ),
        harakat = true,
    )
    private val p = PreparedTable(screen)

    @Test
    fun `les cases à écrire sont numérotées dans l'ordre de lecture`() {
        assertEquals(3, screen.writableCount)
        assertEquals(listOf(0 to 1, 0 to 2, 1 to 1), p.writable.map { it.row to it.column })
        assertEquals(0, p.writableIndex(0, 1))
        assertEquals(2, p.writableIndex(1, 1))
        assertNull(p.writableIndex(0, 0))
        assertNull(p.writableIndex(1, 2))
    }

    @Test
    fun `toutes les cases justes donnent un écran juste`() {
        val results = p.check(listOf("يَكْتُبُ", "اُكْتُبْ", "يَنْعِمُ"))
        assertEquals(Verdict.CORRECT, p.verdict(results))
    }

    @Test
    fun `une seule case fausse rend l'écran faux et la correction est case par case`() {
        val results = p.check(listOf("يَكْتُبُ", "اِكْتُبْ", "يَنْعَمُ"))
        assertEquals(listOf(Verdict.CORRECT, Verdict.WRONG, Verdict.CORRECT), results.map { it.verdict })
        assertEquals(Verdict.WRONG, p.verdict(results))
        assertEquals("اُكْتُبْ", results[1].expected)
    }

    @Test
    fun `une case vide ou manquante est fausse`() {
        assertEquals(Verdict.WRONG, p.verdict(p.check(listOf("يَكْتُبُ", "", "يَنْعَمُ"))))
        assertEquals(Verdict.WRONG, p.verdict(p.check(listOf("يَكْتُبُ"))))
    }

    @Test
    fun `les voyelles sont obligatoires quand l'écran le demande`() {
        val results = p.check(listOf("يكتب", "اكتب", "ينعم"))
        assertEquals(Verdict.WRONG, p.verdict(results))
    }
}
