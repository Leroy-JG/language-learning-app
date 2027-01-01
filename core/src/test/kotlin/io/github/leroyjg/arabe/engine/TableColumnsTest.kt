package io.github.leroyjg.arabe.engine

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TableColumnsTest {
    private fun plan(words: List<Float>, lines: List<Float>, available: Float) =
        TableColumns.plan(margins = listOf(16f, 8f), available = available) { s -> TableColumns.Needs(words.map { it * s }, lines.map { it * s }) }

    private fun assertFills(plan: TableColumns, available: Float) = assertTrue(abs(plan.total - available) < 0.5f, "${plan.total}")

    @Test
    fun `un petit tableau garde des colonnes egales`() {
        val plan = plan(listOf(40f, 50f, 60f), listOf(40f, 50f, 60f), available = 330f)
        assertEquals(listOf(110f, 110f, 110f), plan.widths)
        assertEquals(1f, plan.scale)
    }

    @Test
    fun `une colonne plus large que les autres prend sa place`() {
        val plan = plan(listOf(40f, 120f), listOf(40f, 200f), available = 300f)
        assertFills(plan, 300f)
        assertTrue(plan.widths[1] >= 216f)
    }

    @Test
    fun `aucune colonne n'est plus etroite que son mot le plus long`() {
        val words = listOf(45f, 62f, 38f, 62f, 48f)
        val plan = plan(words, listOf(45f, 90f, 60f, 130f, 48f), available = 371f)
        assertFills(plan, 371f)
        assertEquals(1f, plan.scale)
        plan.widths.forEachIndexed { i, w -> assertTrue(w - 16f >= words[i] - 0.01f, "colonne $i") }
    }

    @Test
    fun `les textes rapetissent un peu avant de deborder`() {
        val words = listOf(80f, 80f, 80f, 80f)
        val plan = plan(words, words.map { it * 2 }, available = 350f)
        assertFills(plan, 350f)
        assertEquals(0.86f, plan.scale)
        assertFalse(plan.scrolls)
    }

    @Test
    fun `puis les marges se resserrent`() {
        val plan = plan(List(4) { 95f }, List(4) { 95f }, available = 350f)
        assertFills(plan, 350f)
        assertEquals(8f, plan.margin)
        assertFalse(plan.scrolls)
    }

    @Test
    fun `en dernier recours le tableau defile`() {
        val plan = plan(List(4) { 120f }, List(4) { 120f }, available = 350f)
        assertTrue(plan.scrolls)
        assertTrue(plan.total > 350f)
    }

    @Test
    fun `de grands mots passent seulement s'ils ne coutent rien au reste`() {
        fun table(word: Float) = plan(List(4) { word }, List(4) { word }, available = 360f)
        val before = table(70f)
        assertTrue(table(73f).asReadableAs(before), "la place est la")
        assertFalse(table(80f).asReadableAs(before), "tout le tableau rapetisserait")
        val small = table(88f)
        assertTrue(small.scale < 1f && table(88.5f).asReadableAs(small), "deja plus petit, et pas davantage")
        assertFalse(table(100f).asReadableAs(small), "marges plus etroites")
        assertFalse(table(200f).asReadableAs(table(200f)), "il defilerait")
    }
}
