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
    fun `les chapitres 4 à 7 du tome 3 sont au palier 2 et ont des consignes arabes écrites à la main`() {
        for (code in listOf("l04", "l05", "l06", "l07")) {
            val chapter = TestContent.course.chapter("medine-t3.$code")!!
            assertEquals(2, chapter.file.immersion, code)
            val exercises = chapter.activities.flatMap { it.screens }.filterIsInstance<Exercise>()
            assertTrue(exercises.count { it.instructionAr != null } >= 20, "$code : consignes arabes attendues")
            assertTrue(exercises.all { it.instructionAr == null || it.instruction != null }, "$code : arabe sans français")
        }
    }

    @Test
    fun `un énoncé arabe de question en immersion a son aide française`() {
        val questions = TestContent.course.chapters
            .filter { it.file.immersion >= 2 }
            .flatMap { c -> c.activities.flatMap { it.screens } }
            .filterIsInstance<QuestionScreen>()
        val arabes = questions.filter { it.prompt.ar != null }
        assertTrue(arabes.size >= 40, "des questions arabes attendues, trouvées : ${arabes.size}")
        val sansAide = arabes.filter { it.hint == null }.map { it.id }
        assertTrue(sansAide.isEmpty(), "énoncé arabe sans aide française : $sansAide")
    }

    @Test
    fun `les chapitres 8 à 12 du tome 3 sont au palier 3 et ont des résumés arabes`() {
        for (code in listOf("l08", "l09", "l10", "l11", "l12")) {
            val chapter = TestContent.course.chapter("medine-t3.$code")!!
            assertEquals(3, chapter.file.immersion, code)
        }
        val resumes = (8..12).flatMap { n ->
            TestContent.course.chapter("medine-t3.l%02d".format(n))!!.activities.flatMap { it.screens }
        }.filterIsInstance<TipScreen>().flatMap { it.blocks }.filterIsInstance<ResumeBlock>()
        assertTrue(resumes.size >= 5, "résumés arabes attendus, trouvés : ${resumes.size}")
    }

    @Test
    fun `les chapitres 13 à 17, les défis 10 et 11 et le grand défi du tome 3 sont au palier 4`() {
        for (code in listOf("l13", "l14", "l15", "l16", "l17", "q10", "q11", "exam")) {
            val chapter = TestContent.course.chapter("medine-t3.$code")!!
            assertEquals(4, chapter.file.immersion, code)
        }
        val vraiFauxArabes = (13..17).flatMap { n ->
            TestContent.course.chapter("medine-t3.l%02d".format(n))!!.activities.flatMap { it.screens }
        }.filterIsInstance<TrueFalseScreen>().filter { it.statement.ar != null }
        assertTrue(vraiFauxArabes.size >= 6, "vrai/faux arabes attendus, trouvés : ${vraiFauxArabes.size}")
    }

    @Test
    fun `les chapitres du tome 3 déjà en immersion ont un palier valide`() {
        val levels = TestContent.course.chapters.map { it.file.immersion }
        assertTrue(levels.all { it in Immersion.MIN..Immersion.MAX })
        assertTrue(levels.any { it > 0 }, "au moins un chapitre est en immersion")
    }
}
