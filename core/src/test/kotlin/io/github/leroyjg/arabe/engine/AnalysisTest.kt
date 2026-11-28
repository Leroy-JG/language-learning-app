package io.github.leroyjg.arabe.engine

import io.github.leroyjg.arabe.content.AnalysisChip
import io.github.leroyjg.arabe.content.AnalysisScreen
import io.github.leroyjg.arabe.content.AnalysisStep
import io.github.leroyjg.arabe.content.AnalysisTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnalysisTest {
    private val screen = AnalysisScreen(
        id = "test.analyse#1",
        words = listOf("جَاءَ", "مُوسَى"),
        fr = "Moïse est venu.",
        targets = listOf(
            AnalysisTarget(
                word = 1,
                fr = "Moïse : sujet du verbe, au nominatif, la marque est la damma sous-entendue.",
                steps = listOf(
                    AnalysisStep(AnalysisChip("الْوَظِيفَةُ"), listOf(AnalysisChip("مَفْعُولٌ بِهِ"), AnalysisChip("فَاعِلٌ")), answer = 1),
                    AnalysisStep(
                        AnalysisChip("الْعَلَامَةُ"), listOf(AnalysisChip("الضَّمَّةُ"), AnalysisChip("الْفَتْحَةُ"), AnalysisChip("الْكَسْرَةُ")),
                        answer = 0, lead = "وَعَلَامَةُ رَفْعِهِ",
                    ),
                ),
            ),
        ),
    )

    @Test
    fun `la formule se construit étape par étape`() {
        val target = screen.targets.single()
        assertEquals("مُوسَى :", screen.formula(target, 0))
        assertEquals("مُوسَى : فَاعِلٌ", screen.formula(target, 1))
        assertEquals("مُوسَى : فَاعِلٌ وَعَلَامَةُ رَفْعِهِ الضَّمَّةُ", screen.formula(target))
        assertEquals(2, screen.stepCount)
        assertEquals("جَاءَ مُوسَى", screen.sentence)
    }

    @Test
    fun `l'ordre mélangé garde la bonne réponse trouvable`() {
        val p = PreparedAnalysis(screen, listOf(listOf(1, 0), listOf(2, 0, 1)))
        assertEquals(0, p.correctPosition(0))
        assertEquals(1, p.correctPosition(1))
        assertTrue(p.check(0, 0))
        assertFalse(p.check(0, 1))
        assertTrue(p.check(1, 1))
        assertEquals("فَاعِلٌ", p.chipAt(0, 0).ar)
        assertEquals(1, p.wordIndex(1))
        assertFalse(p.check(0, 7))
    }
}
