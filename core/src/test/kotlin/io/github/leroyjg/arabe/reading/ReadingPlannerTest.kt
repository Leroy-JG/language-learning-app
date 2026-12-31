package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.Memory
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewScheduler
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReadingPlannerTest {
    private val course get() = readingCourse
    private val scheduler = ReviewScheduler()
    private val planner = ReadingPlanner(course, scheduler)
    private val today = 20_000L
    private val everything = course.lessons.map { it.id }.toSet()

    private fun card(key: String, stability: Double, reps: Int = 3, grade: Grade = Grade.GOOD, last: Long = today - 30) =
        ReviewCard(key, CardKind.READING, Memory(stability, 6.0), last, today, reps, 0, grade)

    private fun question(card: ReviewCard, completed: Set<String> = everything, random: Random = Random(1)): ReadingQuestion? =
        planner.session(listOf(card), completed, today, random).singleOrNull()

    @Test
    fun `cent soixante-dix-neuf cartes, dans les deux sens`() {
        assertEquals(179, course.deck.cards.size)
        assertEquals(132, course.deck.cards.values.count { it.side == CardSide.SEE })
        assertEquals(47, course.deck.cards.values.count { it.side == CardSide.HEAR })
    }

    @Test
    fun `les cartes d'une leçon entrent une seule fois, et reviennent le lendemain`() {
        val lesson = course.lessons.first()
        val cards = planner.unlockedBy(lesson, known = emptySet())
        assertEquals(lesson.cards, cards.map { it.key })
        assertEquals(emptyList(), planner.unlockedBy(lesson, lesson.cards.toSet()))
        val made = cards.map { scheduler.create(it.key, it.kind, it.grade, today) }
        assertTrue(planner.due(made, today).isEmpty(), "rien le jour même")
        assertTrue(planner.due(made, today + 1).isNotEmpty(), "tout de suite le lendemain")
    }

    @Test
    fun `jamais deux cartes de la même lettre le même jour`() {
        val all = course.deck.cards.keys.map { card(it, 5.0) }
        val families = planner.due(all, today).map { course.deck.card(it.key)!!.family }
        assertEquals(families.size, families.toSet().size)
        // Une carte de « ba » déjà revue ce matin : les autres attendent demain.
        val seen = all.map { if (it.key == "lire:voir:ba.debut") it.copy(lastReviewDay = today, dueDay = today + 9) else it }
        assertTrue(planner.due(seen, today).none { course.deck.card(it.key)!!.family == "ba" })
    }

    @Test
    fun `cinq minutes par jour au plus, même après une longue absence`() {
        val all = course.deck.cards.keys.map { card(it, 5.0) }
        val first = planner.forToday(all, today)
        assertEquals(ReadingPlanner.DAILY_CARDS, first.size)
        assertEquals(5, planner.minutes(first.size))
        val done = first.map { it.key }.toSet()
        val after = all.map { if (it.key in done) it.copy(lastReviewDay = today, dueDay = today + 9) else it }
        assertEquals(emptyList(), planner.forToday(after, today))
        assertTrue(planner.session(after, everything, today, Random(2)).isNotEmpty(), "une séance de plus reste permise")
    }

    @Test
    fun `plus on connaît une carte, moins on est aidé`() {
        val fresh = assertNotNull(question(card("lire:ouir:hha", 1.0, reps = 1)) as? PickQuestion)
        assertEquals(2, fresh.choices.size)
        assertTrue(fresh.showsName())
        assertNull(fresh.word)
        assertEquals(4, (question(card("lire:ouir:hha", 2.0, reps = 2)) as PickQuestion).choices.size)
        val learning = question(card("lire:ouir:hha", 5.0))
        assertTrue(learning is DrawQuestion && learning.showsName())
        val known = assertNotNull(question(card("lire:ouir:hha", 15.0, reps = 5)) as? PickQuestion)
        assertFalse(known.showsName())
        assertNotNull(known.word)
        assertTrue(question(card("lire:ouir:hha", 15.0, reps = 6)) is DrawQuestion)
        // Ratée la dernière fois : on repart avec toute l'aide.
        assertEquals(ReadingStage.NEW, planner.stage(card("lire:ouir:hha", 40.0, grade = Grade.AGAIN)))
    }

    @Test
    fun `le schéma de la bouche ne se propose qu'aux cartes nouvelles`() {
        assertTrue((question(card("lire:voir:sad.debut", 1.0)) as SayQuestion).hint)
        assertFalse((question(card("lire:voir:sad.debut", 5.0)) as SayQuestion).hint)
        assertFalse((question(card("lire:voir:ba.debut", 1.0)) as SayQuestion).hint)
    }

    @Test
    fun `les autres choix ont été appris, et aucun ne serait juste aussi`() {
        val sameSound = listOf(setOf("alif", "maqsura"), setOf("ta", "tamarbuta"))
        for (count in listOf(1, 2, 3, 4, 12, 25, 45, course.lessons.size)) {
            val completed = course.lessons.take(count).map { it.id }.toSet()
            val known = course.lessons.take(count).flatMap { it.introduces }.toSet()
            val cards = course.lessons.take(count).flatMap { it.cards }
            for (key in cards.filter { it.startsWith(ReadingDeck.HEAR) }) for (stability in listOf(1.0, 5.0, 15.0)) for (reps in 1..5) {
                val q = question(card(key, stability, reps), completed, Random(reps)) as? PickQuestion ?: continue
                assertTrue(q.answer in q.choices, key)
                assertTrue(q.choices.size in 2..4, "$key : ${q.choices}")
                assertEquals(q.choices.size, q.choices.toSet().size, "$key : ${q.choices}")
                q.choices.forEach { assertTrue(known.containsAll(ReadingScript.needs(it)), "$key après $count leçons : $it") }
                val letter = q.card.letter ?: continue
                val others = (q.choices - q.answer).map { ReadingScript.needs(it).single() }
                assertFalse(letter.id in others, key)
                sameSound.filter { letter.id in it }.forEach { pair -> assertTrue(others.none { it in pair }, "$key : ${q.choices}") }
            }
        }
    }

    /** « C'est crucial de connaître les lettres sous toutes leurs formes » : Réviser les fait toutes tracer, l'une après l'autre. */
    @Test
    fun `une lettre se trace sous toutes ses formes, et seulement celles qu'on a vues`() {
        for (letter in course.letters) {
            val asked = (1..12).map { (question(card("lire:ouir:${letter.id}", 5.0, reps = it)) as DrawQuestion).form }
            assertEquals(letter.forms.toSet(), asked.toSet(), letter.name)
            assertTrue(asked.all { it.trace in course.shapes }, letter.name)
        }
        for (count in listOf(1, 2, 3, 4, 5, 8, 20, 45)) {
            val lessons = course.lessons.take(count)
            val seen = lessons.flatMap { it.cards }.toSet()
            val shown = course.letters.flatMap { l -> l.forms.filterIndexed { i, f -> i == 0 || "lire:voir:${l.id}.${f.id}" in seen }.map { it.show } }.toSet()
            for (key in seen.filter { it.startsWith(ReadingDeck.HEAR) }) for (stability in listOf(1.0, 5.0, 15.0)) for (reps in 1..8) {
                val q = question(card(key, stability, reps), lessons.map { it.id }.toSet(), Random(reps))
                if (q!!.card.letter == null) continue
                val asks = if (q is DrawQuestion) listOf(q.form.show) else (q as PickQuestion).choices
                asks.forEach { assertTrue(it in shown, "$key après $count leçons : $it") }
            }
        }
    }

    @Test
    fun `le son d'une hamza est celui de sa place`() {
        val hamza = course.letter("hamza")!!
        assertEquals(listOf("إِ"), hamza.soundsOf(hamza.forms.first { it.id == "alif_bas" }))
        assertEquals(listOf("آ"), hamza.soundsOf(hamza.forms.first { it.id == "madda" }))
        for (reps in 2..40) {
            val q = question(card("lire:ouir:hamza", 2.0, reps), random = Random(reps)) as PickQuestion
            when (q.answer) {
                "إ" -> assertEquals(listOf("إِ"), q.sounds)
                "أ" -> assertEquals(listOf("أَ"), q.sounds)
                "آ" -> assertEquals(listOf("آ"), q.sounds)
            }
        }
    }

    /** L'utilisateur, 31 décembre : « ça prononce alif, et ensuite ça fait na ». Une lettre ne fait entendre qu'elle-même. */
    @Test
    fun `alif dit « aaa » tout seul, wâw et yâ' leur consonne puis leur voyelle longue`() {
        for (reps in 1..6) for (stability in listOf(2.0, 5.0, 15.0)) {
            fun sounds(id: String) = when (val q = question(card("lire:ouir:$id", stability, reps), random = Random(reps))) {
                is PickQuestion -> q.sounds
                is DrawQuestion -> q.sounds
                else -> error("$id : $q")
            }
            assertEquals(listOf("◌َا"), sounds("alif"))
            assertEquals(listOf("◌َى"), sounds("maqsura"))
            assertTrue(sounds("waw").let { it.size == 2 && it[0] in listOf("وَ", "وِ", "وُ") && it[1] == "◌ُو" })
            assertTrue(sounds("ya").let { it.size == 2 && it[0] in listOf("يَ", "يُ") && it[1] == "◌ِي" })
            assertEquals(1, sounds("ba").size)
        }
        // Une voyelle non plus : « a », pas « ba ».
        assertEquals(listOf("◌َ", "◌ِ", "◌ُ", "◌َا", "◌ِي", "◌ُو"), listOf("fatha", "kasra", "damma", "a_long", "i_long", "ou_long").map { course.sign(it)!!.sound })
        for (letter in course.letters.filter { it.id != "lamalif" }) for (form in letter.forms) for (sound in letter.soundsOf(form)) {
            assertEquals(setOf(letter.id), ReadingScript.needs(sound).filter { course.letter(it) != null }.toSet(), "${letter.name} : $sound")
        }
    }

    @Test
    fun `les lettres sans son à elles gardent leur nom`() {
        for (id in listOf("alif", "tamarbuta", "maqsura", "lamalif")) {
            val q = question(card("lire:ouir:$id", 20.0, reps = 5))!!
            assertTrue(q.showsName(), id)
        }
        assertEquals(setOf("alif", "tamarbuta", "maqsura"), course.letters.filter { it.askedByName }.map { it.id }.toSet())
    }

    @Test
    fun `chaque carte donne une question à chaque étape`() {
        for (key in course.deck.cards.keys) for (stability in listOf(1.0, 5.0, 15.0)) for (reps in 1..6) assertNotNull(question(card(key, stability, reps)), "$key $stability $reps")
    }

    @Test
    fun `dès la première leçon, chaque carte à revoir donne une vraie question`() {
        for (count in 1..12) {
            val completed = course.lessons.take(count).map { it.id }.toSet()
            for (key in course.lessons.take(count).flatMap { it.cards }) for (reps in 1..3) {
                val q = assertNotNull(question(card(key, 1.0, reps), completed), "$key après $count leçons")
                if (q is PickQuestion) assertTrue(q.choices.size > 1, "$key après $count leçons : un seul choix")
            }
        }
        // Le lendemain de la première leçon : bâ' à tracer, et le « a » à dire.
        val first = course.lessons.first()
        val made = planner.unlockedBy(first, emptySet()).map { scheduler.create(it.key, it.kind, it.grade, today) }
        val session = planner.session(made, setOf(first.id), today + 1, Random(1))
        assertEquals(planner.forToday(made, today + 1).size, session.size)
        assertTrue(session.any { it is DrawQuestion && it.card.letter?.id == "ba" })
    }

    @Test
    fun `un signe se montre sur des exemples qui changent`() {
        val seen = (1..6).mapNotNull { (question(card("lire:voir:fatha", 5.0, reps = it)) as SayQuestion).ar }.toSet()
        assertEquals(6, seen.size)
    }

    @Test
    fun `la maîtrise d'une lettre est celle de sa carte la moins sûre`() {
        assertNull(planner.mastery("ba", emptyList(), today))
        val weak = card("lire:voir:ba.seule", 0.5, last = today - 5)
        val strong = card("lire:voir:ba.debut", 200.0, last = today - 1)
        assertEquals(scheduler.mastery(weak, today), planner.mastery("ba", listOf(weak, strong), today))
    }
}
