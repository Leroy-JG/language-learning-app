package io.github.leroyjg.arabe.badges

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.ReviewScheduler
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BadgeTest {
    private val catalog = BadgeCatalog.parse(File(TestContent.dir.parentFile, "badges/catalogue.json").readText())
    private val course = TestContent.course
    private val evaluator = BadgeEvaluator(catalog, course)
    private val firstLesson = course.activities.first { it.file.type == ActivityType.VOCABULARY }

    private fun lesson(id: String, day: Long, minute: Int = 600, score: Double = 1.0, exercises: Int = 10, passed: Boolean = true) =
        SessionRecord(id, day * 86_400_000L + minute * 60_000L, day, minute, score, (score * exercises).toInt(), exercises, passed)

    private fun evaluate(sessions: List<SessionRecord>, counters: BadgeCounters = BadgeCounters(), facts: CardFacts = CardFacts(), today: Long = 20_000) =
        evaluator.evaluate(BadgeInput(sessions, counters, facts, today), emptyMap())

    @Test
    fun `catalogue, 178 badges aux identifiants uniques, chaque mesure connue de l'évaluateur`() {
        assertEquals(178, catalog.badges.size)
        assertEquals(catalog.badges.size, catalog.badges.map { it.id }.toSet().size)
        val known = BadgeEvaluator.HISTORY + BadgeEvaluator.NOW + BadgeEvaluator.META
        assertTrue(catalog.badges.all { it.code in known }, catalog.badges.filter { it.code !in known }.map { it.id }.toString())
        assertTrue(catalog.badges.filter { it.niveau == BadgeCatalog.NIVEAU_EMERAUDE }.all { it.secret })
        assertTrue(catalog.perimetre.all { id -> course.levels.any { it.id == id } })
        val icons = File(TestContent.dir.parentFile, "badges/icones.json").readText()
        assertTrue(catalog.badges.all { "\"${it.icone}\"" in icons }, "icône manquante")
    }

    @Test
    fun `série de leçons, chaque badge daté du jour où la série a atteint son seuil`() {
        val won = evaluate((100L..106L).map { lesson(firstLesson.id, it) })
        assertEquals(102L, won["serie-lecons-1"])
        assertEquals(106L, won["serie-lecons-2"])
        assertFalse("serie-lecons-3" in won)
        assertEquals(100L, won["debut"])
        assertEquals(106L, won["jours-etude-1"])
    }

    @Test
    fun `une première leçon ordinaire ne donne que le badge du début`() {
        val won = evaluate(listOf(lesson(firstLesson.id, 100, score = 0.8)))
        assertEquals(setOf("debut"), won.keys)
    }

    @Test
    fun `oreille attentive demande toutes les compréhensions orales`() {
        val listenings = course.levels.filter { it.id in catalog.perimetre }.flatMap { it.chapters }.flatMap { it.activities }
            .filter { it.file.type == ActivityType.LISTENING }.map { it.id }
        assertEquals(10, listenings.size)
        assertFalse("oreille-attentive" in evaluate(listenings.dropLast(1).map { lesson(it, 100) }))
        assertEquals(101L, evaluate(listenings.dropLast(1).map { lesson(it, 100) } + lesson(listenings.last(), 101))["oreille-attentive"])
    }

    @Test
    fun `une séance à l'heure douteuse ne compte pas pour les séries, mais compte pour le parcours`() {
        val sessions = (100L..102L).map { lesson(firstLesson.id, it) }
        val won = evaluate(sessions, BadgeCounters(suspects = setOf(sessions[1].finishedAt)))
        assertFalse("serie-lecons-1" in won)
        assertEquals(100L, won["debut"])
    }

    @Test
    fun `examen final, validé du premier coup avec une belle note, puis grand chelem impossible sans les autres`() {
        val exam = course.levels.first { it.id == "medine-t1" }.chapters.flatMap { it.activities }.first { it.file.type == ActivityType.EXAM }
        val won = evaluate(listOf(lesson(exam.id, 200, score = 0.85)))
        assertEquals(200L, won["cours-valide-medine-t1"])
        assertEquals(200L, won["premier-coup"])
        assertEquals(200L, won["note-16"])
        assertEquals(200L, won["grand-saut"])
        assertFalse("note-18" in won)
        assertFalse("grand-chelem" in won)
        // Raté deux fois, puis réussi : la persévérance paie ; l'écart de note donne « En progrès ».
        val again = evaluate(listOf(lesson(exam.id, 300, score = 0.4, passed = false), lesson(exam.id, 301, score = 0.5, passed = false), lesson(exam.id, 302, score = 0.7)))
        assertEquals(302L, again["perseverance"])
        assertEquals(302L, again["on-se-releve"])
        assertTrue("en-progres" in again)
        assertFalse("premier-coup" in again)
    }

    @Test
    fun `moments rares, lève-tôt, oiseau de nuit, retour après une pause, jour rare`() {
        val won = evaluate(listOf(lesson(firstLesson.id, 19_700, minute = 300), lesson(firstLesson.id, 19_782, minute = 60)))
        assertEquals(19_700L, won["leve-tot"])
        assertEquals(19_782L, won["oiseau-de-nuit"])
        assertEquals(19_782L, won["content-de-te-revoir"])
        assertEquals(19_782L, won["jour-rare"])
        assertEquals(19_782L, won["anciennete-30"])
    }

    @Test
    fun `rituel, étudier juste avant ou juste après minuit est la même heure`() {
        val minutes = listOf(23 * 60 + 40, 10, 23 * 60 + 55, 5, 23 * 60 + 45, 20, 0)
        assertTrue("rituel" in evaluate(minutes.mapIndexed { i, m -> lesson(firstLesson.id, 19_700L + i, minute = m) }))
        assertFalse("rituel" in evaluate(minutes.mapIndexed { i, m -> lesson(firstLesson.id, 19_700L + i, minute = if (i == 3) 600 else m) }))
    }

    @Test
    fun `compteurs et cartes datés du jour du calcul, collection en dernier`() {
        val counters = BadgeCounters(missionDays = setOf(5, 6), grammarMissionDays = setOf(6), bestCombo = 25, typingCorrect = 30, searched = true)
        val facts = CardFacts(strongWords = 120, saved = 1, reminder = true)
        val won = evaluate(emptyList(), counters, facts, today = 7)
        listOf("missions-1", "double-mission", "combo-20", "ecriture-2", "curieux", "mots-solides-2", "premier-favori", "rendez-vous", "collection-1")
            .forEach { assertEquals(7L, won[it], it) }
        assertFalse("combo-50" in won)
        assertFalse("missions-2" in won)
    }

    @Test
    fun `un badge déjà gagné n'est jamais rendu de nouveau`() {
        val sessions = (100L..102L).map { lesson(firstLesson.id, it) }
        val first = evaluate(sessions)
        val second = evaluator.evaluate(BadgeInput(sessions, BadgeCounters(), CardFacts(), 20_000), first)
        assertTrue(second.isEmpty())
    }

    @Test
    fun `faits des cartes, mots solides, reconquis, journal des révisions`() {
        val scheduler = ReviewScheduler()
        val items = course.chapters.flatMap { it.items }.filter { it.review }.take(3)
        var strong = scheduler.create(items[0].id, CardKind.ITEM, Grade.AGAIN, today = 0)
        repeat(6) { strong = scheduler.review(strong, Grade.GOOD, strong.dueDay) }
        val weak = scheduler.create(items[1].id, CardKind.ITEM, Grade.GOOD, today = strong.lastReviewDay)
        val logs = listOf(CardFacts.Companion.Log(items[2].id, 0, 3, 1), CardFacts.Companion.Log(items[2].id, 200, 3, 1))
        val facts = CardFacts.of(course, catalog.perimetre, scheduler, listOf(strong, weak), logs, strong.lastReviewDay, saved = 2, reminder = false)
        assertEquals(1, facts.strongWords)
        assertEquals(1, facts.reconquered)
        assertEquals(2, facts.discovered)
        assertEquals(2, facts.reviews)
        assertTrue(facts.comeBack)
        assertFalse(facts.matnStrong)
    }
}
