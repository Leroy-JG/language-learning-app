package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImmersionTest {

    @Test
    fun `selon le chapitre, le palier 0 reste en français`() {
        assertEquals(InstructionStyle.FRENCH, Immersion.styleFor(0, InstructionSetting.AUTO))
    }

    @Test
    fun `selon le chapitre, le palier 1 montre l'arabe puis le français`() {
        assertEquals(InstructionStyle.BOTH, Immersion.styleFor(1, InstructionSetting.AUTO))
    }

    @Test
    fun `selon le chapitre, les paliers 2 à 4 montrent l'arabe avec le français en aide`() {
        for (level in 2..Immersion.MAX) {
            assertEquals(InstructionStyle.ARABIC, Immersion.styleFor(level, InstructionSetting.AUTO))
        }
    }

    @Test
    fun `le réglage Français l'emporte sur le palier du chapitre`() {
        for (level in Immersion.MIN..Immersion.MAX) {
            assertEquals(InstructionStyle.FRENCH, Immersion.styleFor(level, InstructionSetting.FRENCH))
        }
    }

    @Test
    fun `le réglage Arabe l'emporte sur le palier du chapitre`() {
        for (level in Immersion.MIN..Immersion.MAX) {
            assertEquals(InstructionStyle.ARABIC, Immersion.styleFor(level, InstructionSetting.ARABIC))
        }
    }

    @Test
    fun `un palier négatif est traité comme le palier 0`() {
        assertEquals(InstructionStyle.FRENCH, Immersion.styleFor(-1, InstructionSetting.AUTO))
    }

    @Test
    fun `les chapitres du tome 3 déjà en immersion ont un palier valide`() {
        val levels = TestContent.course.chapters.map { it.file.immersion }
        assertTrue(levels.all { it in Immersion.MIN..Immersion.MAX })
        assertTrue(levels.any { it > 0 }, "au moins un chapitre est en immersion")
    }
}
