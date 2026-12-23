package io.github.leroyjg.arabe.conjugation

import io.github.leroyjg.arabe.content.SpotScreen
import io.github.leroyjg.arabe.engine.TimeEstimate
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.GradedKey
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.review.ReviewRules
import io.github.leroyjg.arabe.review.ReviewScheduler
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Compose les séances de conjugaison (docs/conjugaison.md § 5) : la conjugaison du jour, « réviser plus » et
 * l'entraînement sur un verbe. [cards] : toutes les cartes de révision ; [typing] : l'élève veut bien écrire au clavier ;
 * [listening] : une voix arabe peut lire les formes.
 */
class ConjugationPlanner(
    val deck: ConjugationDeck,
    cards: List<ReviewCard>,
    private val today: Long,
    private val typing: Boolean,
    private val listening: Boolean,
    private val scheduler: ReviewScheduler = ReviewScheduler(),
    private val random: Random = Random.Default,
) {
    /** Les cartes de conjugaison que l'élève a déjà travaillées, par clé (celles d'un verbe ou d'une forme disparus sont ignorées). */
    val studied: Map<String, ReviewCard> = cards
        .filter { it.kind == CardKind.CONJUGATION && ConjugationCard.parse(it.key)?.let(deck::isAvailable) == true }
        .associateBy { it.key }

    private fun isDue(key: String): Boolean = studied[key]?.let { scheduler.isDue(it, today) } ?: false

    /** Les cartes dues aujourd'hui, les plus menacées d'oubli d'abord. */
    private val due: List<String> = studied.values.filter { scheduler.isDue(it, today) }
        .sortedBy { scheduler.retrievability(it, today) }.map { it.key }

    /** Les cartes jamais travaillées : trois terminaisons pour deux présents, dans l'ordre du parcours. */
    private fun fresh(count: Int): List<String> {
        val endings = ArrayDeque(deck.endings.map { it.key }.filter { it !in studied })
        val presents = ArrayDeque(deck.presents.map { it.key }.filter { it !in studied })
        val out = mutableListOf<String>()
        while (out.size < count && (endings.isNotEmpty() || presents.isNotEmpty())) {
            val wantPresent = out.size % 5 == 1 || out.size % 5 == 3
            val from = if (presents.isNotEmpty() && (wantPresent || endings.isEmpty())) presents else endings
            out += from.removeFirst()
        }
        return out
    }

    private enum class Level { ONE, TWO, THREE }

    private fun level(key: String): Level {
        val card = studied[key] ?: return Level.ONE
        val s = card.memory.stability
        return when {
            card.lastGrade == Grade.AGAIN || s < ReviewPlanner.RECOGNITION_UNTIL -> Level.ONE
            s < ReviewPlanner.TYPING_FROM -> Level.TWO
            else -> Level.THREE
        }
    }

    /** Durée estimée (secondes) du passage d'une carte ; une carte nouvelle passe deux fois dans la séance. */
    fun cost(key: String): Int {
        val card = studied[key] ?: return 2 * CHOICE_SECONDS
        val base = when (level(key)) {
            Level.ONE -> CHOICE_SECONDS
            Level.TWO -> BUILD_SECONDS
            Level.THREE -> if (typing) WRITE_SECONDS else BUILD_SECONDS
        }
        return base + ((1 - scheduler.retrievability(card, today)) * ReviewPlanner.ERROR_SECONDS).roundToInt()
    }

    private fun fit(keys: List<String>, budget: Int): List<String> {
        val out = mutableListOf<String>()
        var used = 0
        for (key in keys) {
            val c = cost(key)
            if (out.isNotEmpty() && used + c > budget) break
            used += c
            out += key
        }
        return out
    }

    // ------------------------------------------------------------ ce qu'on révise

    /** La conjugaison du jour : les cartes dues, puis au plus [NEW_PER_DAY] nouvelles, en [DAILY_SECONDS] au plus. */
    fun dailyBlock(): List<String> = fit(due + fresh(NEW_PER_DAY), DAILY_SECONDS)

    /** Ce qui reste à faire du bloc du jour : les cartes pas encore vues ou encore dues. */
    fun remaining(block: List<String>): List<String> =
        block.filter { key -> ConjugationCard.parse(key)?.let(deck::isAvailable) == true && (key !in studied || isDue(key)) }

    /** Les autres cartes dues aujourd'hui, en dehors du bloc. */
    fun others(block: List<String>): List<String> = due - block.toSet()

    /** « Réviser plus » : les autres cartes dues ; s'il n'y en a pas, de nouvelles cartes et les plus fragiles. */
    fun more(block: List<String>): List<String> {
        val others = others(block)
        if (others.isNotEmpty()) return fit(others, DAILY_SECONDS)
        val weakest = studied.values.sortedBy { scheduler.retrievability(it, today) * minOf(it.memory.stability, ReviewPlanner.TYPING_FROM) }.map { it.key }
        return fit(fresh(NEW_PER_DAY) + weakest, DAILY_SECONDS)
    }

    // ------------------------------------------------------------ les séances

    /** Une séance de [budget] secondes au plus sur ces cartes. */
    fun session(keys: List<String>, exercises: ConjugationExercises, budget: Int = DAILY_SECONDS): List<ConjugationExercise> =
        Composer(exercises, budget, only = null).compose(keys)

    /** Toutes ces cartes, sans les deux jeux, qui ne notent rien (« Tout réviser ») : rien ne reste de la conjugaison du jour. */
    fun fullSession(keys: List<String>, exercises: ConjugationExercises): List<ConjugationExercise> =
        Composer(exercises, Int.MAX_VALUE, only = null, withGames = false).compose(keys)

    /** « S'entraîner sur ce verbe » : toutes ses formes déjà apprises, les plus fragiles d'abord, jusqu'à remplir [budget]. */
    fun verbSession(verb: VerbTable, exercises: ConjugationExercises, budget: Int): List<ConjugationExercise> {
        val keys = deck.cardsOf(verb).map { it.key }.shuffled(random)
            .sortedBy { key -> studied[key]?.let { if (isDue(key)) 0 else 2 } ?: 1 }
        return Composer(exercises, budget, only = verb).compose(keys)
    }

    private class Slot(val keys: List<String>, val group: ConjugationType? = null, val again: Boolean = false)

    /** [only] : tous les exercices portent sur ce verbe (sinon, un verbe différent à chaque fois, si possible). */
    private inner class Composer(
        private val make: ConjugationExercises,
        private val budget: Int,
        private val only: VerbTable?,
        private val withGames: Boolean = true,
    ) {
        private val out = mutableListOf<ConjugationExercise>()
        private val used = mutableMapOf<ConjugationType, Int>()
        private val verbs = mutableSetOf<String>()
        private var seconds = 0
        private var next = 1

        fun compose(keys: List<String>): List<ConjugationExercise> {
            val slots = ArrayDeque(slots(keys))
            while (slots.isNotEmpty()) {
                val slot = takeNext(slots) ?: break
                val made = play(slot)
                if (made == null) {
                    // Un groupe impossible (formes communes à deux personnes) : ses cartes passent une par une.
                    if (slot.keys.size > 1) slots.addAll(slot.keys.map { Slot(listOf(it)) })
                    continue
                }
                val cost = TimeEstimate.seconds(made.screen)
                if (out.isNotEmpty() && seconds + cost > budget) break
                add(made)
                // L'entraînement sur un verbe tourne jusqu'au bout du temps choisi.
                if (only != null && slots.isEmpty() && seconds < budget - CHOICE_SECONDS && out.size < MAX_EXERCISES) slots.addAll(slots(keys.shuffled(random)))
            }
            if (withGames) games()
            return out
        }

        private fun add(made: ConjugationExercise, at: Int = out.size) {
            out.add(at, made)
            made.verb?.let { verbs += it }
            used[made.type] = (used[made.type] ?: 0) + 1
            seconds += TimeEstimate.seconds(made.screen)
        }

        /** Le prochain passage, en évitant deux fois de suite le même exercice à plusieurs cartes. */
        private fun takeNext(slots: ArrayDeque<Slot>): Slot? {
            val last = out.lastOrNull()?.type
            val i = slots.indexOfFirst { it.group == null || it.group != last }.coerceAtLeast(0)
            return if (slots.isEmpty()) null else slots.removeAt(i)
        }

        private fun slots(keys: List<String>): List<Slot> {
            val first = mutableListOf<Slot>()
            val left = keys.toMutableList()
            val endings = keys.mapNotNull { ConjugationCard.parse(it) as? ConjugationCard.Ending }
            for ((_, cards) in endings.groupBy { it.family to it.tense }) {
                for (level in listOf(Level.THREE, Level.TWO)) {
                    val same = cards.filter { level(it.key) == level && it.key in left }
                    if (same.size < 2) continue
                    val types = if (level == Level.TWO) listOf(ConjugationType.MATCH) else listOfNotNull(ConjugationType.SPOT, ConjugationType.TABLE.takeIf { typing })
                    val type = types.filter { t -> first.count { it.group == t } < MAX_GROUPS }.randomOrNull(random) ?: continue
                    val taken = same.take(if (type == ConjugationType.SPOT) ConjugationExercises.ROWS else ConjugationExercises.PAIRS).map { it.key }
                    first += Slot(taken, type)
                    left -= taken.toSet()
                }
            }
            left.forEach { first += Slot(listOf(it)) }
            val again = left.filter { it !in studied }.map { Slot(listOf(it), again = true) }
            return if (only != null) first.shuffled(random) else first.shuffled(random) + again
        }

        private fun play(slot: Slot): ConjugationExercise? {
            val id = "conj#${next++}"
            val cards = slot.keys.mapNotNull(ConjugationCard::parse)
            slot.group?.let { type -> return make.group(type, cards.filterIsInstance<ConjugationCard.Ending>(), id, only) }
            val card = cards.firstOrNull() ?: return null
            val last = out.lastOrNull()?.type
            val wanted = types(card, slot.again)
            // Les exercices de son niveau d'abord, ceux qu'on a le moins vus dans la séance en premier ; sinon les autres.
            val order = wanted.shuffled(random).sortedBy { used[it] ?: 0 } + (allTypes(card) - wanted.toSet()).shuffled(random)
            for (type in order.filter { it != last } + order.filter { it == last }) make.single(type, card, id, only, verbs)?.let { made -> return made }
            return null
        }

        private fun types(card: ConjugationCard, again: Boolean): List<ConjugationType> {
            val level = level(card.key)
            if (card is ConjugationCard.Present) {
                return when {
                    again -> listOf(ConjugationType.TRUE_FALSE)
                    level == Level.THREE && typing -> listOf(ConjugationType.PRESENT, ConjugationType.TYPING)
                    else -> listOf(ConjugationType.PRESENT)
                }
            }
            return when {
                again -> listOf(ConjugationType.CONJUGATE, ConjugationType.BUILD)
                level == Level.ONE -> listOfNotNull(ConjugationType.WHO, ConjugationType.TRUE_FALSE, ConjugationType.LISTEN.takeIf { listening })
                level == Level.TWO -> listOf(ConjugationType.CONJUGATE, ConjugationType.SENTENCE, ConjugationType.BUILD)
                else -> listOfNotNull(ConjugationType.BUILD, ConjugationType.TYPING.takeIf { typing }, ConjugationType.CONJUGATE.takeIf { !typing })
            }
        }

        private fun allTypes(card: ConjugationCard): List<ConjugationType> =
            if (card is ConjugationCard.Present) listOf(ConjugationType.PRESENT, ConjugationType.TRUE_FALSE)
            else listOf(ConjugationType.WHO, ConjugationType.TRUE_FALSE, ConjugationType.CONJUGATE, ConjugationType.BUILD)

        /** S'il reste du temps : un tri au milieu, un Mémory à la fin (au plus un de chaque, jamais dans une toute petite séance). */
        private fun games() {
            if (out.size < MIN_FOR_GAMES) return
            make.sort("conj#${next++}", only)?.takeIf { seconds + TimeEstimate.seconds(it.screen) <= budget }?.let { add(it, out.size / 2) }
            make.memory("conj#${next++}", only)?.takeIf { seconds + TimeEstimate.seconds(it.screen) <= budget }?.let { add(it) }
        }
    }

    // ------------------------------------------------------------ mes verbes

    /** La maîtrise d'un verbe : son présent et les terminaisons de sa famille ; null s'il n'a pas encore été travaillé. */
    fun mastery(verb: VerbTable): Mastery? {
        val all = deck.cardsOf(verb)
        val done = all.mapNotNull { studied[it.key] }
        if (done.isEmpty()) return null
        val levels = done.map { scheduler.mastery(it, today) }
        val own = studied[ConjugationCard.Present(verb.item).key]?.let { scheduler.mastery(it, today) }
        return when {
            own == Mastery.WEAK || levels.count { it == Mastery.WEAK } * 3 > levels.size -> Mastery.WEAK
            // « Acquis » : au moins la moitié de ses cartes travaillées, son présent compris, et toutes solides.
            levels.all { it == Mastery.STRONG } && done.size * 2 >= all.size && (own != null || all.none { it is ConjugationCard.Present }) -> Mastery.STRONG
            else -> Mastery.MEDIUM
        }
    }

    companion object {
        /** La conjugaison du jour et chaque « réviser plus » : 5 minutes au plus (demande de l'utilisateur). */
        const val DAILY_SECONDS = 5 * 60
        const val NEW_PER_DAY = 5

        private const val CHOICE_SECONDS = 12
        private const val BUILD_SECONDS = 15
        private const val WRITE_SECONDS = 25
        private const val MAX_GROUPS = 2
        private const val MIN_FOR_GAMES = 5
        private const val MAX_EXERCISES = 80
    }
}

/**
 * Transforme les réponses d'une séance en notes de révision, sans repousser à tort une carte : une carte pas encore due
 * ne s'enregistre que si elle est ratée ; une carte revue plusieurs fois dans la séance ne compte que la première fois,
 * sauf si elle est ratée ensuite. [cards] : les cartes au début de la séance.
 */
class ConjugationGrader(cards: List<ReviewCard>, private val today: Long, private val scheduler: ReviewScheduler = ReviewScheduler()) {
    private val before = cards.filter { it.kind == CardKind.CONJUGATION }.associateBy { it.key }
    private val given = mutableMapOf<String, Grade>()

    /**
     * Les notes à enregistrer après un exercice. [missed] : raté au premier essai ; [remark] : juste avec une remarque ;
     * [wrongParts] : les paires ou les cases ratées d'un exercice à plusieurs cartes.
     */
    fun answer(exercise: ConjugationExercise, missed: Boolean, remark: Boolean, wrongParts: Set<String>): List<GradedKey> =
        grades(exercise, missed, remark, wrongParts).mapNotNull { (key, grade) ->
            val card = before[key]
            val first = key !in given
            val record = when {
                grade == Grade.AGAIN -> first || given[key] != Grade.AGAIN
                !first -> false
                else -> card == null || scheduler.isDue(card, today)
            }
            if (first || grade == Grade.AGAIN) given[key] = grade
            if (record) GradedKey(key, CardKind.CONJUGATION, grade) else null
        }

    companion object {
        fun grades(exercise: ConjugationExercise, missed: Boolean, remark: Boolean, wrongParts: Set<String>): Map<String, Grade> {
            val cards = exercise.cards
            val fine = if (remark) Grade.HARD else Grade.GOOD
            return when (exercise.type) {
                ConjugationType.SORT, ConjugationType.MEMORY -> emptyMap()
                // Une paire ratée se corrige aussitôt : « difficile », pas « oublié ».
                ConjugationType.MATCH -> cards.entries.associate { (part, key) -> key to if (part in wrongParts) Grade.HARD else Grade.GOOD }
                ConjugationType.TABLE -> cards.entries.associate { (part, key) -> key to if (part in wrongParts) Grade.AGAIN else fine }
                // Tableau à erreur : trouvée, toutes les lignes sont sues ; ratée, on ne sait que de la ligne fausse.
                ConjugationType.SPOT -> if (missed) {
                    val altered = (exercise.screen as? SpotScreen)?.answers.orEmpty().map { "$it" }
                    cards.filterKeys { it in altered }.values.associateWith { Grade.AGAIN }
                } else {
                    cards.values.associateWith { Grade.GOOD }
                }
                else -> cards.values.associateWith { ReviewRules.itemGrade(missed = missed, remark = remark) }
            }
        }
    }
}
