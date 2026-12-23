package io.github.leroyjg.arabe.conjugation

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.content.BuildScreen
import io.github.leroyjg.arabe.content.CourseIndex
import io.github.leroyjg.arabe.content.FileContentSource
import io.github.leroyjg.arabe.content.FillGapScreen
import io.github.leroyjg.arabe.content.FillTableScreen
import io.github.leroyjg.arabe.content.MatchScreen
import io.github.leroyjg.arabe.content.QuestionScreen
import io.github.leroyjg.arabe.content.SortScreen
import io.github.leroyjg.arabe.content.SpotScreen
import io.github.leroyjg.arabe.content.TrueFalseScreen
import io.github.leroyjg.arabe.content.TypingScreen
import io.github.leroyjg.arabe.engine.ExerciseFactory
import io.github.leroyjg.arabe.engine.TimeEstimate
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.review.Memory
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewScheduler
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** L'entraînement de conjugaison : aucune mauvaise réponse qui serait juste, des séances de cinq minutes au plus. */
class ConjugationTrainingTest {
    private val course = TestContent.course
    private val index by lazy { ConjugationIndex(Conjugations.load(FileContentSource(TestContent.dir), "ar", mutableListOf())!!) }
    private val all by lazy { index.verbs.mapTo(mutableSetOf()) { it.item } }
    private val today = 20_000L

    /** Des textes que les tests savent relire : la personne est son nom dans l'énumération. */
    private object Texts : ConjugationTexts {
        override fun person(person: Person) = person.name
        override fun tense(tense: Tense) = tense.name
        override fun cell(tense: Tense, person: Person) = "${tense.name}/${person.name}"
        override fun instruction(type: ConjugationType, present: Boolean) = type.name
        override fun whose(form: String, tense: Tense, persons: List<Person>) = "$form=$tense/$persons"
        override fun formStatement(form: String, person: Person) = "$form/${person.name}"
        override fun presentStatement(past: String, present: String) = "$past/$present"
        override fun rightForm(person: Person, form: String) = "$person=$form"
        override fun also(forms: List<String>) = "aussi $forms"
    }

    private fun deck(lesson: String, learned: Set<String> = all) = ConjugationDeck(index, ConjugationUnlock(course, setOf(lesson)), learned)
    private val whole by lazy { deck(course.activities.last { it.id.startsWith("medine-t4") }.id) }
    private fun verb(past: String) = index.verbs.first { ConjugationIndex.key(it.past[Person.HUWA.ordinal]) == ConjugationIndex.key(past) }
    private fun keys(verb: VerbTable, tense: Tense, person: Person) = ConjugationExercises.rightKeys(verb, tense, person)
    private fun card(key: String, stability: Double, dueIn: Long, grade: Grade = Grade.GOOD) =
        ReviewCard(key, CardKind.CONJUGATION, Memory(stability, 5.0), today - stability.toLong().coerceAtLeast(1), today + dueIn, 3, 0, grade)

    /** Vérifie un exercice : la réponse désignée est la seule juste. */
    private fun check(made: ConjugationExercise, card: ConjugationCard) {
        val where = "${made.type} ${card.key} ${made.verb}"
        val verb = made.verb?.let { index.ofItem(it) }
        val ending = card as? ConjugationCard.Ending
        when (val s = made.screen) {
            is QuestionScreen -> {
                assertEquals(0, s.answer)
                assertTrue(s.choices.size in 2..4, where)
                assertEquals(s.choices.size, s.choices.toSet().size, where)
                if (made.type == ConjugationType.WHO || made.type == ConjugationType.LISTEN) {
                    val form = s.prompt.ar!!
                    val places = index.placesOf(form).map { it.person.name }.toSet()
                    assertEquals(ending!!.person.name, s.choices[0].fr)
                    assertTrue(ending.person.name in places, where)
                    s.choices.drop(1).forEach { c ->
                        assertTrue(c.fr !in places, "$where : ${c.fr} convient aussi à $form")
                        if (s.listen) {
                            val other = verb!!.form(ending.tense, Person.valueOf(c.fr!!))!!
                            assertTrue(ConjugationExercises.bare(other) != ConjugationExercises.bare(form), "$where : $other et $form s'entendent presque pareil")
                        }
                    }
                } else {
                    val (tense, person) = ending?.let { it.tense to it.person } ?: (Tense.PRESENT to Person.HUWA)
                    val right = keys(verb!!, tense, person)
                    assertTrue(ConjugationIndex.key(s.choices[0].ar!!) in right, where)
                    s.choices.drop(1).forEach { c -> assertTrue(ConjugationIndex.key(c.ar!!) !in right, "$where : ${c.ar} est juste aussi") }
                }
            }
            is TrueFalseScreen -> {
                val (left, right) = s.statement.fr.split('/')
                if (ending != null) {
                    assertEquals(s.answer, right in index.placesOf(left).map { it.person.name }, "$where : ${s.statement.fr}")
                } else {
                    assertEquals(s.answer, ConjugationIndex.key(right) in keys(verb!!, Tense.PRESENT, Person.HUWA), where)
                }
            }
            is BuildScreen -> {
                val form = verb!!.form(ending!!.tense, ending.person)
                assertEquals(form, s.parts!!.joinToString(""), where)
                assertTrue(s.extra.isNotEmpty(), where)
                // Chaque étiquette est un morceau entier : elle commence par une lettre qui n'est pas doublée.
                (s.parts!!.drop(1) + s.extra).forEach { assertTrue(!ConjugationExercises.isFused(it), "$where : étiquette « $it »") }
                val p = ExerciseFactory(course, CourseIndex(course), Random(1), made.items.associateBy { it.id }).build(s)
                val picked = mutableListOf<Int>()
                for (part in s.parts!!) picked += p.tiles.indices.first { it !in picked && p.tiles[it] == part }
                assertTrue(p.check(picked), where)
            }
            is TypingScreen -> {
                val (tense, person) = ending?.let { it.tense to it.person } ?: (Tense.PRESENT to Person.HUWA)
                val form = verb!!.form(tense, person)!!
                assertEquals(form, s.answers!!.first())
                fun verdict(text: String) = AnswerMatcher.check(text, s.answers!!, strictHarakat = s.harakat).verdict
                assertTrue(verdict(form) != AnswerMatcher.Verdict.WRONG, where)
                // Aucune autre forme du verbe n'est acceptée, voyelles comprises.
                for (t in Tense.entries) for (p in Person.entries) {
                    val other = verb.form(t, p) ?: continue
                    if (ConjugationIndex.key(other) in keys(verb, tense, person)) continue
                    assertEquals(AnswerMatcher.Verdict.WRONG, verdict(other), "$where : $other acceptée pour $form")
                }
            }
            is FillGapScreen -> assertTrue(ConjugationIndex.key(s.gaps[0].answers[0]) in keys(verb!!, ending!!.tense, ending.person), where)
            else -> error("exercice inattendu : $where")
        }
    }

    @Test
    fun `une terminaison fondue dans le verbe ne se sépare pas`() {
        val made = ConjugationExercises(course, whole, Texts, Random(1))
        fun build(past: String, person: Person) =
            made.single(ConjugationType.BUILD, ConjugationCard.Ending(ConjugationDeck.familyOf(verb(past), Tense.PAST), Tense.PAST, person), "x", only = verb(past))
        assertNull(build("سَكَنَ", Person.HUNNA))
        assertNull(build("مَاتَ", Person.ANA))
        assertNotNull(build("سَكَنَ", Person.ANTUNNA))
    }

    @Test
    fun `les cartes gardent leur clé et se relisent`() {
        for (c in whole.endings + whole.presents) assertEquals(c, ConjugationCard.parse(c.key))
        assertEquals("conj:salim:present:anti", ConjugationCard.Ending(VerbFamily.SALIM, Tense.PRESENT, Person.ANTI).key)
        assertEquals(null, ConjugationCard.parse("w:kataba"))
        assertEquals(null, ConjugationCard.parse("conj:salim:present"))
        // Sain 31, assimilé 18, creux, défectueux, doublé et à hamza 30 chacun.
        assertEquals(31 + 18 + 4 * 30, whole.endings.size)
        assertTrue(whole.presents.size > 250)
        ConjugationDeck.MEASURE_LESSONS.values.plus(ConjugationDeck.HAMZA_LESSON).forEach { assertNotNull(course.activity(it), it) }
    }

    /** À part, avec un nom sans accent : le compilateur en tire un nom de fichier. */
    private fun checkEveryVerb(types: List<ConjugationType>, count: ConcurrentHashMap<ConjugationType, Int>, impossible: ConcurrentLinkedQueue<String>) {
        whole.endings.parallelStream().forEach { card ->
            val made = ConjugationExercises(course, whole, Texts, Random(card.key.hashCode()))
            for (verb in whole.verbsFor(card)) {
                for (type in types) {
                    val ex = made.single(type, card, "x", only = verb) ?: continue
                    check(ex, card)
                    count.merge(type, 1, Int::plus)
                }
                if (made.single(ConjugationType.TRUE_FALSE, card, "x", only = verb) == null) impossible += "${verb.item} ${card.key}"
            }
        }
    }

    @Test
    fun `une seule réponse juste pour chaque verbe et chaque forme`() {
        val types = listOf(
            ConjugationType.WHO, ConjugationType.LISTEN, ConjugationType.TRUE_FALSE, ConjugationType.CONJUGATE, ConjugationType.BUILD, ConjugationType.TYPING,
        )
        val count = ConcurrentHashMap<ConjugationType, Int>()
        val impossible = ConcurrentLinkedQueue<String>()
        // Plus de cent mille exercices : réparties sur tous les cœurs, les cartes prennent moins d'une minute.
        checkEveryVerb(types, count, impossible)
        val made = ConjugationExercises(course, whole, Texts, Random(7))
        assertTrue(impossible.isEmpty(), impossible.take(10).toString())
        for (card in whole.presents) for (type in listOf(ConjugationType.PRESENT, ConjugationType.TRUE_FALSE, ConjugationType.TYPING)) {
            check(assertNotNull(made.single(type, card, "x")), card)
        }
        println("exercices de conjugaison vérifiés : $count")
        types.forEach { assertTrue((count[it] ?: 0) > 3000, "$it : ${count[it]}") }
    }

    @Test
    fun `chaque terminaison a des exercices à chaque niveau`() {
        val made = ConjugationExercises(course, whole, Texts, Random(3))
        val poor = whole.endings.filter { c ->
            listOf(ConjugationType.WHO, ConjugationType.CONJUGATE, ConjugationType.BUILD, ConjugationType.TYPING).count { made.single(it, c, "x") != null } < 3
        }.map { it.key }
        println("terminaisons avec peu d'exercices : $poor")
        assertTrue(poor.size <= 6, poor.toString())
    }

    @Test
    fun `les exercices à plusieurs cartes n'ont pas deux réponses`() {
        val made = ConjugationExercises(course, whole, Texts, Random(5))
        var spots = 0
        for ((cell, cards) in whole.endings.groupBy { it.family to it.tense }) repeat(12) { turn ->
            val some = cards.shuffled(Random(turn)).take(4)
            made.group(ConjugationType.MATCH, some, "m")?.let { ex ->
                val s = ex.screen as MatchScreen
                assertEquals(4, s.items.size)
                for (a in ex.items) for (b in ex.items) if (a != b) {
                    assertTrue(b.fr !in index.placesOf(a.ar).map { it.person.name }, "$cell : ${a.ar} vaut aussi ${b.fr}")
                }
                assertTrue(ex.cards.isNotEmpty() && ex.cards.keys.all { it in s.items })
            }
            made.group(ConjugationType.TABLE, some, "t")?.let { ex ->
                val s = ex.screen as FillTableScreen
                assertEquals(s.writableCount, ex.cards.size)
                assertTrue(s.rows.map { it.cells[0].given }.toSet().size == s.rows.size)
            }
            made.group(ConjugationType.SPOT, some, "s")?.let { ex ->
                spots++
                val s = ex.screen as SpotScreen
                val verb = index.ofItem(ex.verb!!)!!
                val wrong = s.words.indices.filter { i -> ConjugationIndex.key(s.words[i]) !in keys(verb, cell.second, Person.valueOf(s.labels!![i])) }
                assertEquals(s.answers, wrong, "${ex.verb} $cell ${s.words}")
                assertTrue("${s.answers[0]}" in ex.cards)
            }
            (made.sort("r")!!.screen as SortScreen).let { s ->
                s.cards.forEach { c -> assertEquals(setOf(Tense.valueOf(s.categories[c.category].fr!!)), index.placesOf(c.ar!!).map { it.tense }.toSet()) }
            }
            assertNotNull(made.memory("y"))
        }
        assertTrue(spots > 100)
    }

    @Test
    fun `les phrases du cours sont nombreuses et sans ambiguïté`() {
        val found = ConjugationExercises.sentences(course, index)
        println("phrases du cours : ${found.size}")
        assertTrue(found.size > 200)
        val made = ConjugationExercises(course, whole, Texts, Random(2))
        val cards = whole.endings.filter { made.single(ConjugationType.SENTENCE, it, "p") != null }
        println("terminaisons avec une phrase : ${cards.size}")
        cards.forEach { check(made.single(ConjugationType.SENTENCE, it, "p")!!, it) }
    }

    @Test
    fun `une forme ou un verbe pas encore appris n'est jamais demandé`() {
        val early = deck("medine-t1.l12.grammar-2", setOf("w:dhahaba", "w:jalasa"))
        assertEquals(setOf("conj:salim:past:huwa", "conj:salim:past:hiya"), early.endings.map { it.key }.toSet())
        assertTrue(early.presents.isEmpty())
        val past = deck("medine-t2.l02.grammar-4", setOf("w:dhahaba", "w:qala"))
        assertTrue(past.endings.all { it.tense == Tense.PAST })
        assertTrue(past.endings.none { it.family == VerbFamily.AJWAF && it.person == Person.ANA })
        // Peu de verbes et peu de formes : la séance se compose quand même.
        val planner = ConjugationPlanner(early, emptyList(), today, typing = true, listening = true, random = Random(1))
        assertTrue(planner.session(planner.dailyBlock(), ConjugationExercises(course, early, Texts, Random(1))).isNotEmpty())
    }

    @Test
    fun `la séance du jour tient en cinq minutes sans deux fois de suite le même exercice`() {
        val pool = (whole.endings + whole.presents).map { it.key }
        val seen = mutableSetOf<ConjugationType>()
        var twice = 0
        var total = 0
        for (seed in 1..150) {
            val random = Random(seed)
            val cards = pool.shuffled(random).take(random.nextInt(0, 200)).map { k ->
                card(k, listOf(0.5, 2.0, 6.0, 12.0, 20.0, 60.0).random(random), dueIn = random.nextLong(-5, 6), if (random.nextInt(6) == 0) Grade.AGAIN else Grade.GOOD)
            }
            val typing = seed % 3 != 0
            val planner = ConjugationPlanner(whole, cards, today, typing, listening = seed % 2 == 0, random = random)
            val made = ConjugationExercises(course, whole, Texts, random)
            val block = planner.dailyBlock()
            assertTrue(block.isNotEmpty())
            assertTrue(block.count { it !in planner.studied } <= ConjugationPlanner.NEW_PER_DAY)
            assertEquals(block, planner.remaining(block))
            for (session in listOf(planner.session(block, made), planner.session(planner.more(block), made), planner.verbSession(whole.verbs.random(random), made, 120))) {
                assertTrue(session.isNotEmpty())
                assertTrue(session.sumOf { TimeEstimate.seconds(it.screen) } <= ConjugationPlanner.DAILY_SECONDS)
                assertEquals(session.size, session.map { it.screen.id }.toSet().size)
                assertTrue(session.none { it.type == ConjugationType.TYPING || it.type == ConjugationType.TABLE } || typing)
                assertTrue(session.count { it.type == ConjugationType.MEMORY } <= 1)
                total += session.size
                twice += session.zipWithNext().count { (a, b) -> a.type == b.type }
                seen += session.map { it.type }
            }
            // Chaque carte du bloc est travaillée, sauf si le temps manque (elle reste alors pour plus tard).
            val worked = planner.session(block, made).flatMap { it.cards.values }.toSet()
            assertTrue(worked.size >= block.size * 3 / 4, "graine $seed : ${worked.size} sur ${block.size}")
        }
        println("exercices : $total, deux fois de suite le même : $twice ; sortes vues : $seen")
        assertEquals(ConjugationType.entries.toSet(), seen)
        assertEquals(0, twice)
    }

    @Test
    fun `tout réviser, chaque forme du jour est travaillée et, tout juste, il n'en reste aucune`() {
        val scheduler = ReviewScheduler()
        val pool = (whole.endings + whole.presents).map { it.key }
        for (seed in 1..150) {
            val random = Random(seed)
            val cards = pool.shuffled(random).take(random.nextInt(0, 200)).map { k ->
                card(k, listOf(0.5, 2.0, 6.0, 12.0, 20.0, 60.0).random(random), dueIn = random.nextLong(-5, 6), if (random.nextInt(6) == 0) Grade.AGAIN else Grade.GOOD)
            }
            val typing = seed % 3 != 0
            val planner = ConjugationPlanner(whole, cards, today, typing, listening = seed % 2 == 0, random = random)
            val block = planner.dailyBlock()
            val session = planner.fullSession(block, ConjugationExercises(course, whole, Texts, random))
            assertEquals(block.toSet(), session.flatMap { it.cards.values }.toSet(), "graine $seed")
            assertTrue(session.none { it.type == ConjugationType.SORT || it.type == ConjugationType.MEMORY })
            val grader = ConjugationGrader(cards, today)
            val after = cards.associateBy { it.key }.toMutableMap()
            for (exercise in session) {
                for (g in grader.answer(exercise, missed = false, remark = false, wrongParts = emptySet())) {
                    after[g.key] = after[g.key]?.let { scheduler.review(it, g.grade, today) } ?: scheduler.create(g.key, g.kind, g.grade, today)
                }
            }
            val left = ConjugationPlanner(whole, after.values.toList(), today, typing, listening = true, random = random).remaining(block)
            assertTrue(left.isEmpty(), "graine $seed : il reste $left")
        }
    }

    @Test
    fun `l'entraînement sur un verbe ne montre que lui et remplit son temps`() {
        val made = ConjugationExercises(course, whole, Texts, Random(4))
        val planner = ConjugationPlanner(whole, emptyList(), today, typing = true, listening = true, random = Random(4))
        val kataba = verb("كَتَبَ")
        for (minutes in listOf(2, 5, 10)) {
            val session = planner.verbSession(kataba, made, minutes * 60)
            val seconds = session.sumOf { TimeEstimate.seconds(it.screen) }
            assertTrue(seconds in (minutes * 60 - 45)..(minutes * 60), "$minutes min : $seconds s")
            session.mapNotNull { it.verb }.forEach { assertEquals(kataba.item, it) }
        }
    }

    @Test
    fun `les notes ne repoussent jamais une carte pas encore due`() {
        val a = ConjugationCard.Ending(VerbFamily.SALIM, Tense.PAST, Person.ANA).key
        val b = ConjugationCard.Ending(VerbFamily.SALIM, Tense.PAST, Person.HUM).key
        val c = ConjugationCard.Ending(VerbFamily.SALIM, Tense.PAST, Person.HUNNA).key
        val made = ConjugationExercises(course, whole, Texts, Random(4))
        val ex = { key: String -> made.single(ConjugationType.WHO, ConjugationCard.parse(key)!!, "x")!! }
        val grader = ConjugationGrader(listOf(card(a, 10.0, dueIn = 4), card(b, 10.0, dueIn = 0)), today)
        assertTrue(grader.answer(ex(a), missed = false, remark = false, emptySet()).isEmpty())
        assertEquals(listOf(Grade.GOOD), grader.answer(ex(b), missed = false, remark = false, emptySet()).map { it.grade })
        assertTrue(grader.answer(ex(b), missed = false, remark = false, emptySet()).isEmpty())
        assertEquals(listOf(Grade.AGAIN), grader.answer(ex(b), missed = true, remark = false, emptySet()).map { it.grade })
        assertEquals(listOf(Grade.AGAIN), grader.answer(ex(a), missed = true, remark = false, emptySet()).map { it.grade })
        assertTrue(grader.answer(ex(a), missed = true, remark = false, emptySet()).isEmpty())
        assertEquals(listOf(Grade.HARD), grader.answer(ex(c), missed = false, remark = true, emptySet()).map { it.grade })
        // Une paire ratée est « difficile », les autres sont justes.
        val match = made.group(ConjugationType.MATCH, listOf(a, b, c).map { ConjugationCard.parse(it) as ConjugationCard.Ending }, "m")!!
        val wrong = match.cards.entries.first { it.value == b }.key
        assertEquals(mapOf(a to Grade.GOOD, b to Grade.HARD, c to Grade.GOOD), ConjugationGrader.grades(match, missed = true, remark = false, setOf(wrong)))
    }

    @Test
    fun `la pastille d'un verbe suit ses cartes`() {
        val kataba = verb("كَتَبَ")
        fun mastery(cards: List<ReviewCard>) =
            ConjugationPlanner(whole, cards, today, typing = true, listening = true, scheduler = ReviewScheduler()).mastery(kataba)
        assertNull(mastery(emptyList()))
        val keys = whole.cardsOf(kataba).map { it.key }
        assertEquals(32, keys.size)
        assertEquals(Mastery.STRONG, mastery(keys.map { card(it, 40.0, 5).copy(lastReviewDay = today - 1) }))
        assertEquals(Mastery.MEDIUM, mastery(keys.take(3).map { card(it, 40.0, 5).copy(lastReviewDay = today - 1) }))
        assertEquals(Mastery.WEAK, mastery(listOf(card(keys[0], 5.0, 1, Grade.AGAIN))))
    }
}
