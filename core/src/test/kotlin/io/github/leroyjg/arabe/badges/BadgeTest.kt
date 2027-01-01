package io.github.leroyjg.arabe.badges

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.reading.LessonKind
import io.github.leroyjg.arabe.reading.ReadingLesson
import io.github.leroyjg.arabe.reading.SpeedGame
import io.github.leroyjg.arabe.reading.SpeedSession
import io.github.leroyjg.arabe.reading.readingCourse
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
    private val letters = readingCourse
    private val evaluator = BadgeEvaluator(catalog, course, letters)
    private val firstLesson = course.activities.first { it.file.type == ActivityType.VOCABULARY }

    private fun lesson(id: String, day: Long, minute: Int = 600, score: Double = 1.0, exercises: Int = 10, passed: Boolean = true) =
        SessionRecord(id, day * 86_400_000L + minute * 60_000L, day, minute, score, (score * exercises).toInt(), exercises, passed)

    private fun evaluate(sessions: List<SessionRecord>, counters: BadgeCounters = BadgeCounters(), facts: CardFacts = CardFacts(), today: Long = 20_000) =
        evaluator.evaluate(BadgeInput(sessions, counters, facts, today), emptyMap())

    @Test
    fun `catalogue, 186 badges aux identifiants uniques, chaque mesure connue de l'évaluateur`() {
        assertEquals(186, catalog.badges.size)
        assertEquals(catalog.badges.size, catalog.badges.map { it.id }.toSet().size)
        val known = BadgeEvaluator.HISTORY + BadgeEvaluator.NOW + BadgeEvaluator.META
        assertTrue(catalog.badges.all { it.code in known }, catalog.badges.filter { it.code !in known }.map { it.id }.toString())
        assertTrue(catalog.badges.filter { it.niveau == BadgeCatalog.NIVEAU_EMERAUDE }.all { it.secret })
        assertTrue(catalog.perimetre.all { id -> course.levels.any { it.id == id } })
        val icons = File(TestContent.dir.parentFile, "badges/icones.json").readText()
        assertTrue(catalog.badges.all { "\"${it.icone}\"" in icons }, "icône manquante")
        assertTrue(catalog.badges.all { it.lieu in setOf(BadgeDef.COURS, BadgeDef.ALPHABET, BadgeDef.PARTOUT) })
        // Deux badges du même métal ne portent le même dessin que dans une même famille, où le métal change.
        assertEquals(emptyList(), catalog.badges.groupBy { it.icone to it.niveau }.values.filter { it.size > 1 }.map { same -> same.map { it.nom } })
    }

    // ---------------------------------------------------------------- « L'alphabet arabe »

    private val letterLessons = letters.lessons.filter { it.round == null }
    private val rounds = letters.lessons.filter { it.round != null }

    private fun round(r: ReadingLesson, day: Long, right: Int, minute: Int = 600) =
        SessionRecord(r.id, day * 86_400_000L + minute * 60_000L, day, minute, right / 20.0, right, SpeedSession.QUESTIONS, passed = right >= r.round!!.game.toPass)

    @Test
    fun `l'alphabet a ses huit badges, et leurs nombres sont ceux d'aujourd'hui`() {
        assertEquals(8, catalog.badges.count { it.lieu == BadgeDef.ALPHABET })
        assertTrue(catalog.badges.filter { it.lieu == BadgeDef.ALPHABET }.all { "L'alphabet arabe" in it.condition })
        // Demande de l'utilisateur, 1er janvier : on ne sait qu'une manche a vingt questions qu'en répondant à toutes. Un seul badge le dit, et il est secret.
        assertEquals(listOf("lire-manche-parfaite"), catalog.badges.filter { it.lieu == BadgeDef.ALPHABET && it.secret }.map { it.id })
        assertTrue(catalog.badges.filter { "manche" in it.condition && !it.secret }.none { "20" in it.condition || "vingt" in it.condition })
        // Un contenu ajouté plus tard ne change pas ces badges : il en apporterait d'autres (docs/badges.md, § 6 quater).
        assertEquals(72, letterLessons.size)
        assertEquals(27, rounds.size)
        assertEquals(28, letters.alphabet.size)
    }

    @Test
    fun `l'alphabet, ses leçons et ses chapitres comptent comme ceux des cours`() {
        val first = letters.chapters.first().lessons
        assertEquals(setOf("debut"), evaluate(listOf(lesson(first[0].id, 100, score = 0.8))).keys)
        // Une première leçon sans faute : « Le début de l'aventure » s'annonce d'abord, puis « Dans le mille ».
        assertEquals(listOf("debut", "sans-faute-1"), evaluate(listOf(lesson(first[0].id, 100))).keys.toList())
        val won = evaluate(first.mapIndexed { i, l -> lesson(l.id, 100L + i / 3, score = 0.8) })
        assertEquals(102L, won["lire-chapitre-1"])
        assertEquals(102L, won["chapitres-1"])
        // Gagnés ensemble, celui de l'alphabet s'annonce d'abord.
        assertTrue(won.keys.indexOf("lire-chapitre-1") < won.keys.indexOf("chapitres-1"))
        assertFalse("lire-chapitre-1" in evaluate(first.dropLast(1).map { lesson(it.id, 100, score = 0.8) }))
        assertEquals(103L, evaluate(letterLessons.take(10).mapIndexed { i, l -> lesson(l.id, 100L + i / 3, score = 0.8) })["lecons-1"])
        // Sans faute, refaite, tout un chapitre le même jour, un bilan parfait, et dix leçons sans faute à la suite.
        val perfect = evaluate(letterLessons.take(13).mapIndexed { i, l -> lesson(l.id, 100L + i / 7) })
        assertEquals(100L, perfect["sans-faute-1"])
        assertEquals(101L, perfect["sans-faute-2"])
        assertEquals(100L, perfect["journee-remplie"])
        assertEquals(100L, perfect["chapitre-parfait"])
        assertEquals(100L, perfect["bilan-parfait"])
        assertEquals(101L, perfect["dix-a-la-suite"])
        assertFalse("encore-une-fois" in perfect)
        assertEquals(101L, evaluate(listOf(lesson(first[0].id, 100), lesson(first[0].id, 101)))["encore-une-fois"])
    }

    @Test
    fun `les manches ont leurs badges et ne comptent pas comme des leçons`() {
        val heard = rounds.first { it.round!!.game == SpeedGame.LETTER }
        val seen = rounds.first { it.round!!.game == SpeedGame.SOUND }
        // Ratée, puis validée ; jouée deux fois, ce n'est pas une leçon refaite.
        val won = evaluate(listOf(round(heard, 103, 7), round(heard, 104, 8), round(heard, 105, 9)))
        assertEquals(mapOf("on-se-releve" to 104L, "lire-manches-1" to 104L, "serie-lecons-1" to 105L), won)
        assertFalse("lire-manches-1" in evaluate(listOf(round(seen, 100, 11))))
        assertTrue("lire-manches-1" in evaluate(listOf(round(seen, 100, 12))))
        // Jusqu'au 1er janvier, toute manche jouée était enregistrée comme réussie : seul son score compte.
        assertEquals(emptySet(), evaluate(listOf(round(seen, 100, 3).copy(passed = true))).keys)
        assertEquals(setOf("lire-manches-1", "lire-manche-parfaite"), evaluate(listOf(round(seen, 100, 20))).keys)
        // Dix-neuf réponses, toutes justes, mais le temps s'est arrêté avant la vingtième.
        assertFalse("lire-manche-parfaite" in evaluate(listOf(round(seen, 100, 19))))
        val all = rounds.mapIndexed { i, r -> round(r, 100L + i / 5, 15) }
        assertEquals(105L, evaluate(all)["lire-manches-27"])
        assertFalse("lire-manches-27" in evaluate(all.dropLast(1)))
        assertFalse("lecons-1" in evaluate(all))
        assertFalse("debut" in evaluate(all))
    }

    @Test
    fun `les lettres vues, puis toutes les leçons`() {
        val days = letterLessons.mapIndexed { i, l -> lesson(l.id, 100L + i, score = 0.8) }
        val won = evaluate(days)
        fun dayOf(count: Int) = 100L + letterLessons.indices.first { i -> letters.knownLetters(letterLessons.take(i + 1).map { it.id }.toSet()).size >= count }
        assertEquals(dayOf(14), won["lire-lettres-14"])
        assertEquals(dayOf(28), won["lire-lettres-28"])
        assertTrue(won.getValue("lire-lettres-14") < won.getValue("lire-lettres-28"))
        assertEquals(171L, won["lire-lecons-72"])
        assertFalse("lire-lecons-72" in evaluate(days.dropLast(1)))
        assertTrue("chapitres-2" in won)
        assertFalse("chapitres-3" in won)
        assertTrue(letterLessons.last().kind == LessonKind.REVIEW)
    }

    @Test
    fun `l'alphabet, la révision du jour et les jauges pleines`() {
        val ids = letters.alphabet.map { it.id }
        assertFalse("lire-acquises-28" in evaluate(emptyList(), BadgeCounters(strongLetters = ids.drop(1).toSet())))
        assertTrue("lire-acquises-28" in evaluate(emptyList(), BadgeCounters(strongLetters = ids.toSet())))
        // Les lettres et le vocabulaire le même jour ne font qu'une mission ; les lettres ne remplacent pas le vocabulaire d'une « Double mission ».
        val six = evaluate(emptyList(), BadgeCounters(missionDays = setOf(1, 2, 3), lettersMissionDays = setOf(3, 4, 5, 6)))
        assertTrue("missions-1" in six)
        assertFalse("missions-2" in six)
        assertTrue("missions-2" in evaluate(emptyList(), BadgeCounters(missionDays = setOf(1, 2, 3), lettersMissionDays = setOf(4, 5, 6, 7))))
        assertFalse("double-mission" in evaluate(emptyList(), BadgeCounters(lettersMissionDays = setOf(4), grammarMissionDays = setOf(4))))
    }

    @Test
    fun `l'alphabet ne rend aucun badge des cours plus difficile`() {
        // Tous les badges visibles d'avant, sans un seul de l'alphabet : « Cabinet des merveilles » est gagné, comme avant son arrivée.
        val earned = catalog.badges.filter { !it.secret && it.code !in BadgeEvaluator.META && it.lieu != BadgeDef.ALPHABET }.associate { it.id to 1L }
        assertTrue("collection-6" in evaluator.evaluate(BadgeInput(emptyList(), BadgeCounters(), CardFacts(), 20_000), earned))
        assertFalse("collection-6" in evaluator.evaluate(BadgeInput(emptyList(), BadgeCounters(), CardFacts(), 20_000), earned - "debut"))
        // Ses dix chapitres ne remplacent pas un chapitre des sept cours : « Académie » les demande tous les 144.
        assertFalse("chapitres-6" in evaluate(letterLessons.map { lesson(it.id, 100) }))
        // Sans le cours des lettres (illisible), ses séances comptent comme des jours, rien de plus.
        val blind = BadgeEvaluator(catalog, course).evaluate(BadgeInput(listOf(lesson(letterLessons[0].id, 100)), BadgeCounters(), CardFacts(), 100), emptyMap())
        assertEquals(emptyMap(), blind)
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
