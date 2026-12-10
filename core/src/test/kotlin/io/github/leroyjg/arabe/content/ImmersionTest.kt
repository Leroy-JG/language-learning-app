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
    fun `selon le chapitre, les paliers 2 à 7 montrent l'arabe avec le français en aide`() {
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
    fun `l'échelle va jusqu'au palier 7 et les rappels de règles s'ouvrent en arabe dès le palier 5`() {
        assertEquals(7, Immersion.MAX)
        for (level in Immersion.MIN until Immersion.RULES_IN_ARABIC_FROM) {
            assertEquals(false, Immersion.rulesInArabic(level, InstructionSetting.AUTO), "palier $level")
        }
        for (level in Immersion.RULES_IN_ARABIC_FROM..Immersion.MAX) {
            assertEquals(true, Immersion.rulesInArabic(level, InstructionSetting.AUTO), "palier $level")
        }
    }

    @Test
    fun `le réglage des consignes l'emporte aussi sur les rappels de règles`() {
        for (level in Immersion.MIN..Immersion.MAX) {
            assertEquals(false, Immersion.rulesInArabic(level, InstructionSetting.FRENCH), "palier $level")
            assertEquals(true, Immersion.rulesInArabic(level, InstructionSetting.ARABIC), "palier $level")
        }
    }

    @Test
    fun `les mots s'affichent d'abord en arabe dès le palier 6 et le réglage l'emporte`() {
        for (level in Immersion.MIN until Immersion.WORDS_IN_ARABIC_FROM) {
            assertEquals(false, Immersion.wordsInArabic(level, InstructionSetting.AUTO), "palier $level")
        }
        for (level in Immersion.WORDS_IN_ARABIC_FROM..Immersion.MAX) {
            assertEquals(true, Immersion.wordsInArabic(level, InstructionSetting.AUTO), "palier $level")
        }
        for (level in Immersion.MIN..Immersion.MAX) {
            assertEquals(false, Immersion.wordsInArabic(level, InstructionSetting.FRENCH), "palier $level")
            assertEquals(true, Immersion.wordsInArabic(level, InstructionSetting.ARABIC), "palier $level")
        }
    }

    @Test
    fun `l'explication d'une correction s'ouvre sur un appui dès le palier 7 et le réglage l'emporte`() {
        for (level in Immersion.MIN until Immersion.EXPLANATION_ON_DEMAND_FROM) {
            assertEquals(false, Immersion.explanationOnDemand(level, InstructionSetting.AUTO), "palier $level")
        }
        assertEquals(true, Immersion.explanationOnDemand(Immersion.EXPLANATION_ON_DEMAND_FROM, InstructionSetting.AUTO))
        for (level in Immersion.MIN..Immersion.MAX) {
            assertEquals(false, Immersion.explanationOnDemand(level, InstructionSetting.FRENCH), "palier $level")
            assertEquals(true, Immersion.explanationOnDemand(level, InstructionSetting.ARABIC), "palier $level")
        }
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
    fun `le chapitre 2 du tome 4 est au palier 5 et ses rappels s'ouvrent par un bloc bilingue`() {
        val chapter = TestContent.course.chapter("medine-t4.l02")!!
        assertEquals(5, chapter.file.immersion)
        val rappels = chapter.activities.flatMap { it.screens }
            .filterIsInstance<TipScreen>().flatMap { it.blocks }.filterIsInstance<RappelBlock>()
        assertTrue(rappels.size >= 8, "rappels bilingues attendus, trouvés : ${rappels.size}")
        val revues = chapter.activities.filter { it.file.type == ActivityType.REVIEW }
        assertTrue(revues.isNotEmpty(), "des activités de rappel attendues")
        for (revue in revues) {
            val premier = revue.screens.first() as TipScreen
            assertTrue(premier.blocks.any { it is RappelBlock }, "${revue.file.id} : l'astuce d'ouverture n'a pas de rappel bilingue")
        }
        assertTrue(rappels.all { it.ar.isNotBlank() && it.fr.isNotBlank() })
    }

    @Test
    fun `un bloc rappel n'existe que dans les chapitres du palier 5 et plus`() {
        val interdits = TestContent.course.chapters.filter { it.file.immersion < Immersion.RULES_IN_ARABIC_FROM }.filter { c ->
            c.activities.flatMap { it.screens }.filterIsInstance<TipScreen>().any { t -> t.blocks.any { it is RappelBlock } }
        }
        assertTrue(interdits.isEmpty(), "blocs rappel dans : ${interdits.map { it.id }}")
    }

    @Test
    fun `les chapitres du tome 3 déjà en immersion ont un palier valide`() {
        val levels = TestContent.course.chapters.map { it.file.immersion }
        assertTrue(levels.all { it in Immersion.MIN..Immersion.MAX })
        assertTrue(levels.any { it > 0 }, "au moins un chapitre est en immersion")
    }

    @Test
    fun `un mot de révision suit le palier du chapitre où il est présenté`() {
        val course = TestContent.course
        for (chapter in course.chapters) {
            val item = chapter.items.firstOrNull() ?: continue
            if (course.chapterOfItem(item.id) != chapter) continue
            assertEquals(chapter.file.immersion.coerceIn(Immersion.MIN, Immersion.MAX), Immersion.levelOfItem(course, item.id), item.id)
        }
        assertEquals(0, Immersion.levelOfItem(course, "w:inconnu-de-test"))
    }
}
