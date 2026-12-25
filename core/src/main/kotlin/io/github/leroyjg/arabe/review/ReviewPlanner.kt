package io.github.leroyjg.arabe.review

import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Exercise
import io.github.leroyjg.arabe.content.Icons
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.content.McqMode
import io.github.leroyjg.arabe.content.McqScreen
import io.github.leroyjg.arabe.content.Meanings
import io.github.leroyjg.arabe.content.PresentScreen
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.content.TipScreen
import io.github.leroyjg.arabe.content.TypingAsk
import io.github.leroyjg.arabe.content.TypingScreen
import io.github.leroyjg.arabe.engine.TimeEstimate
import kotlin.math.roundToInt
import kotlin.random.Random

/** Un écran d'une séance de révision et la carte qu'il fait réviser. */
data class ReviewExercise(val screen: Screen, val cardKey: String)

/** Une carte à créer ou à réviser, avec sa note. */
data class GradedKey(val key: String, val kind: CardKind, val grade: Grade)

/** Une activité terminée : premier jour de réussite et meilleur score. */
data class Completion(val activityId: String, val day: Long, val bestScore: Double)

/** Comment les réponses deviennent des notes de révision. */
object ReviewRules {
    /** Note d'un point de grammaire selon la part de réponses justes du premier coup. */
    fun gradeForScore(score: Double): Grade = when {
        score >= 0.85 -> Grade.GOOD
        score >= 0.6 -> Grade.HARD
        else -> Grade.AGAIN
    }

    /**
     * Note d'une révision courte d'un point de grammaire (quelques exercices) : tout juste, bien ; au moins la
     * moitié, difficile ; moins, oublié.
     */
    fun gradeForShort(correct: Int, total: Int): Grade = when {
        total <= 0 || correct >= total -> Grade.GOOD
        correct * 2 >= total -> Grade.HARD
        else -> Grade.AGAIN
    }

    /** Note d'un mot révisé : raté au premier essai, juste avec une remarque, ou juste. */
    fun itemGrade(missed: Boolean, remark: Boolean): Grade = when {
        missed -> Grade.AGAIN
        remark -> Grade.HARD
        else -> Grade.GOOD
    }

    /**
     * Ce qu'une leçon terminée fait entrer en mémoire ou réviser :
     * - un mot présenté entre dans la mémoire (noté « difficile » s'il a été raté pendant la leçon) ;
     * - un mot déjà en mémoire et interrogé pendant la leçon est révisé (juste ou oublié) ;
     * - une leçon de grammaire crée ou révise son point de grammaire, noté selon le score.
     * [itemResults] : pour chaque élément interrogé, réussi du premier coup ou non ;
     * [known] : clés des cartes existantes.
     */
    fun afterActivity(
        course: Course,
        activity: Activity,
        itemResults: Map<String, Boolean>,
        score: Double,
        known: Set<String>,
    ): List<GradedKey> {
        val presented = activity.screens.filterIsInstance<PresentScreen>().map { it.item }.toSet()
        val out = mutableListOf<GradedKey>()
        for (id in (presented + itemResults.keys)) {
            if (course.item(id)?.review != true) continue
            val ok = itemResults[id]
            val grade = when {
                id !in known -> when (ok) {
                    false -> if (id in presented) Grade.HARD else Grade.AGAIN
                    else -> Grade.GOOD
                }
                ok == null -> continue
                ok -> Grade.GOOD
                else -> Grade.AGAIN
            }
            out += GradedKey(id, CardKind.ITEM, grade)
        }
        if (activity.isGrammarTopic) out += GradedKey(activity.id, CardKind.GRAMMAR, gradeForScore(score))
        return out
    }

    /**
     * Cartes à créer pour des leçons terminées avant l'arrivée des révisions : chaque mot présenté
     * et chaque point de grammaire, au jour de la première réussite. Les cartes existantes restent intactes.
     */
    fun backfill(course: Course, completions: List<Completion>, known: Set<String>): List<Pair<GradedKey, Long>> {
        val added = known.toMutableSet()
        val out = mutableListOf<Pair<GradedKey, Long>>()
        for (completion in completions.sortedBy { it.day }) {
            val activity = course.activity(completion.activityId) ?: continue
            for (screen in activity.screens) {
                if (screen !is PresentScreen || course.item(screen.item)?.review != true) continue
                if (added.add(screen.item)) out += GradedKey(screen.item, CardKind.ITEM, Grade.GOOD) to completion.day
            }
            if (activity.isGrammarTopic && added.add(activity.id)) {
                out += GradedKey(activity.id, CardKind.GRAMMAR, gradeForScore(completion.bestScore)) to completion.day
            }
        }
        return out
    }
}

/** Composition des séances de révision. */
class ReviewPlanner(
    private val course: Course,
    private val scheduler: ReviewScheduler = ReviewScheduler(),
    private val random: Random = Random.Default,
) {
    /** Points de grammaire : les activités de type `grammar`, dans l'ordre du cours. */
    val grammarTopics: List<Activity> = course.activities.filter { it.isGrammarTopic }

    /** Les cartes dues d'abord (les plus effacées en premier), puis les plus fragiles. */
    fun prioritize(cards: List<ReviewCard>, today: Long): List<ReviewCard> {
        val (due, notDue) = cards.partition { scheduler.isDue(it, today) }
        return due.sortedBy { scheduler.retrievability(it, today) } +
            notDue.sortedBy { scheduler.retrievability(it, today) }
    }

    fun dueCount(cards: List<ReviewCard>, today: Long): Int = cards.count { scheduler.isDue(it, today) }

    fun masteryCounts(cards: List<ReviewCard>, today: Long): Map<Mastery, Int> =
        Mastery.entries.associateWith { m -> cards.count { scheduler.mastery(it, today) == m } }

    /** Cartes de mots encore présents dans le cours. */
    fun itemCards(cards: List<ReviewCard>): List<ReviewCard> =
        cards.filter { it.kind == CardKind.ITEM && course.item(it.key)?.review == true }

    /** Cartes de grammaire encore présentes dans le cours. */
    fun grammarCards(cards: List<ReviewCard>): List<ReviewCard> {
        val topics = grammarTopics.map { it.id }.toSet()
        return cards.filter { it.kind == CardKind.GRAMMAR && it.key in topics }
    }

    /** Point de grammaire le plus urgent à réviser (null si aucun n'a encore été étudié). */
    fun mostNeededTopic(cards: List<ReviewCard>, today: Long): Activity? =
        prioritize(grammarCards(cards), today).firstOrNull()?.let { course.activity(it.key) }

    /**
     * Séance de vocabulaire : autant de mots de [cards] que [VOCABULARY_DAILY_SECONDS] en contient, les plus menacés
     * d'oubli d'abord. L'app décide seule, l'élève ne règle pas un nombre de mots (demande de l'utilisateur, 25 décembre).
     */
    fun vocabularySession(cards: List<ReviewCard>, today: Long, allowTyping: Boolean): List<ReviewExercise> =
        vocabularyFullSession(
            fitting(prioritize(itemCards(cards), today), VOCABULARY_DAILY_SECONDS) { vocabularyCost(it, today, allowTyping) },
            today,
            allowTyping,
        )

    /**
     * Tous les mots de [cards]. Le type d'exercice suit la solidité du souvenir : reconnaître (arabe → français) quand il
     * est fragile, retrouver l'arabe ensuite, l'écrire quand il est solide. Par vagues de [VOCABULARY_SESSION_SIZE], les plus menacés d'oubli
     * d'abord (une longue séance peut s'interrompre), mélangés dans chaque vague.
     */
    fun vocabularyFullSession(cards: List<ReviewCard>, today: Long, allowTyping: Boolean): List<ReviewExercise> =
        vocabularyExercises(prioritize(itemCards(cards), today).chunked(VOCABULARY_SESSION_SIZE).flatMap { it.shuffled(random) }, allowTyping)

    private fun vocabularyExercises(cards: List<ReviewCard>, allowTyping: Boolean): List<ReviewExercise> =
        cards.mapIndexedNotNull { n, card -> vocabularyExercise(card, "review#${n + 1}", allowTyping) }

    private enum class Kind { AR_FR, FR_AR, AUDIO_AR, ICON_AR, TYPING }

    private fun vocabularyExercise(card: ReviewCard, screenId: String, allowTyping: Boolean): ReviewExercise? {
        val item = course.item(card.key) ?: return null
        val s = card.memory.stability
        // « Qu'est-ce que c'est ? » : seulement si l'image montre exactement le mot (jamais un cheval pour « il a henni »).
        val pictured = item.icon != null && item.iconExact
        val kinds = when {
            card.lastGrade == Grade.AGAIN || s < RECOGNITION_UNTIL -> listOfNotNull(Kind.AR_FR, Kind.ICON_AR.takeIf { pictured })
            s < TYPING_FROM || !allowTyping -> listOfNotNull(Kind.FR_AR, Kind.AUDIO_AR, Kind.ICON_AR.takeIf { pictured })
            else -> listOf(Kind.TYPING, Kind.TYPING, Kind.AUDIO_AR)
        }
        val kind = kinds.random(random)
        if (kind == Kind.TYPING) return ReviewExercise(TypingScreen(id = screenId, ask = TypingAsk.FR, item = item.id), item.id)
        val distractors = distractors(item, 3)
        if (distractors.size < 2) {
            return if (allowTyping) ReviewExercise(TypingScreen(id = screenId, ask = TypingAsk.FR, item = item.id), item.id) else null
        }
        val mode = when (kind) {
            Kind.AR_FR -> McqMode.AR_FR
            Kind.FR_AR -> McqMode.FR_AR
            Kind.AUDIO_AR -> McqMode.AUDIO_AR
            else -> McqMode.ICON_AR
        }
        return ReviewExercise(McqScreen(id = screenId, mode = mode, item = item.id, distractors = distractors.map { it.id }), item.id)
    }

    /**
     * Distracteurs d'un QCM de révision : même sorte (mot / phrase) si possible, d'abord du même chapitre, puis
     * du même niveau, sans doublon de traduction ni de texte arabe (même sans harakat), ni de texte qui ne
     * diffère que par le démonstratif, ni de mot qui serait juste aussi (même sens, voir [Meanings], ou image qu'on
     * peut prendre pour la sienne, voir [Icons.alike]).
     */
    internal fun distractors(target: Item, count: Int): List<Item> {
        val chapter = course.chapterOfItem(target.id)
        val all = course.chapters.flatMap { it.items }.filter { it.id != target.id }
        fun tiers(items: List<Item>): List<Item> {
            val sameChapter = items.filter { course.chapterOfItem(it.id) == chapter }.shuffled(random)
            val sameLevel = items.filter {
                val c = course.chapterOfItem(it.id)
                c != chapter && c?.levelId == chapter?.levelId
            }.shuffled(random)
            return sameChapter + sameLevel
        }
        // Même sorte d'abord ; s'il n'y en a pas assez (peu de phrases), l'autre sorte complète.
        val candidates = tiers(all.filter { it.kind == target.kind }) + tiers(all.filter { it.kind != target.kind })
        val seenFr = mutableSetOf(target.fr)
        val seenAr = mutableSetOf(ArabicScript.distractorKey(target.ar))
        val picked = mutableListOf<Item>()
        for (candidate in candidates) {
            if (picked.size >= count) break
            val letters = ArabicScript.distractorKey(candidate.ar)
            if (candidate.fr in seenFr || letters in seenAr) continue
            if (course.meanings.close(target, candidate) || sameImage(target, candidate)) continue
            seenFr += candidate.fr
            seenAr += letters
            picked += candidate
        }
        return picked
    }

    private fun sameImage(a: Item, b: Item): Boolean {
        val x = a.icon ?: return false
        val y = b.icon ?: return false
        return Icons.alike(x, y)
    }

    /**
     * Séance de grammaire sur un point : jusqu'à [size] exercices de sa leçon, mélangés, précédés du
     * rappel de la règle (ses astuces) si [withReminder].
     */
    fun grammarSession(topic: Activity, withReminder: Boolean, size: Int = GRAMMAR_SESSION_SIZE): List<ReviewExercise> {
        val exercises = grammarExercises(topic)
        val reminder = if (withReminder) reminders(topic) else emptyList()
        return (reminder + exercises.shuffled(random).take(size)).map { ReviewExercise(it, topic.id) }
    }

    /** Le rappel de la règle : les astuces de la leçon, sauf une simple présentation ([TipScreen.review]). */
    private fun reminders(topic: Activity): List<TipScreen> = topic.screens.filterIsInstance<TipScreen>().filter { it.review }

    // ------------------------------------------------------------ bloc de révision du jour

    /**
     * Durée estimée (secondes) de la révision d'un mot : l'exercice que sa solidité lui donnera (reconnaître ou
     * retrouver, puis écrire), plus une marge pour une erreur probable.
     */
    fun vocabularyCost(card: ReviewCard, today: Long, allowTyping: Boolean): Int {
        val s = card.memory.stability
        val base = when {
            card.lastGrade == Grade.AGAIN || s < TYPING_FROM || !allowTyping -> CHOICE_SECONDS
            // À partir de TYPING_FROM : deux fois sur trois l'écrire, une fois sur trois l'écouter (voir vocabularyExercise).
            else -> (2 * TYPING_SECONDS + CHOICE_SECONDS) / 3
        }
        return base + errorMargin(card, today, 1)
    }

    /**
     * Durée estimée (secondes) de la révision d'un point de grammaire : révision courte ([SHORT_GRAMMAR_EXERCISES]
     * exercices), ou révision complète (rappel de la règle et [GRAMMAR_SESSION_SIZE] exercices) s'il est fragile.
     */
    fun grammarCost(card: ReviewCard, today: Long): Int {
        val topic = course.activity(card.key) ?: return 0
        val exercises = grammarExercises(topic)
        if (exercises.isEmpty()) return 0
        val average = exercises.sumOf { TimeEstimate.seconds(it) }.toDouble() / exercises.size
        val weak = scheduler.mastery(card, today) == Mastery.WEAK
        val count = minOf(exercises.size, if (weak) GRAMMAR_SESSION_SIZE else SHORT_GRAMMAR_EXERCISES)
        val reminder = if (weak) reminders(topic).sumOf { TimeEstimate.seconds(it) } else 0
        return (average * count).roundToInt() + reminder + errorMargin(card, today, count)
    }

    private fun errorMargin(card: ReviewCard, today: Long, exercises: Int): Int =
        ((1 - scheduler.retrievability(card, today)) * ERROR_SECONDS * exercises).roundToInt()

    /**
     * Le bloc de révision du jour : les cartes dues aujourd'hui, les plus menacées d'oubli d'abord, tant que la durée
     * estimée tient dans [budgetSeconds] (la première carte y entre toujours). Les autres attendent le lendemain.
     */
    fun dailyBlock(cards: List<ReviewCard>, today: Long, budgetSeconds: Int, cost: (ReviewCard) -> Int): List<String> =
        fitting(cards.filter { scheduler.isDue(it, today) }.sortedBy { scheduler.retrievability(it, today) }, budgetSeconds, cost).map { it.key }

    /** Les premières cartes de [cards], tant que leur durée estimée tient dans [budgetSeconds] (la première y entre toujours). */
    private fun fitting(cards: List<ReviewCard>, budgetSeconds: Int, cost: (ReviewCard) -> Int): List<ReviewCard> {
        var used = 0
        return cards.withIndex().takeWhile { (i, card) ->
            used += cost(card)
            i == 0 || used <= budgetSeconds
        }.map { it.value }
    }

    /** Bloc du jour en vocabulaire : [VOCABULARY_DAILY_SECONDS] au plus. */
    fun vocabularyBlock(cards: List<ReviewCard>, today: Long, allowTyping: Boolean): List<String> =
        dailyBlock(itemCards(cards), today, VOCABULARY_DAILY_SECONDS) { vocabularyCost(it, today, allowTyping) }

    /** Bloc du jour en grammaire : [GRAMMAR_DAILY_SECONDS] au plus. */
    fun grammarBlock(cards: List<ReviewCard>, today: Long): List<String> =
        dailyBlock(grammarCards(cards), today, GRAMMAR_DAILY_SECONDS) { grammarCost(it, today) }

    /**
     * Séance de grammaire de plusieurs points, dans l'ordre donné : pour chacun, une révision courte, ou la révision
     * complète (rappel de la règle compris) s'il est marqué fragile.
     */
    fun grammarDailySession(topics: List<Pair<Activity, Boolean>>): List<ReviewExercise> =
        topics.flatMap { (topic, weak) ->
            grammarSession(topic, withReminder = weak, size = if (weak) GRAMMAR_SESSION_SIZE else SHORT_GRAMMAR_EXERCISES)
        }

    private fun grammarExercises(topic: Activity): List<Exercise> =
        topic.screens.filterIsInstance<Exercise>().filter { it.context?.dialogue == null }

    companion object {
        /** En dessous de cette stabilité (jours), on reconnaît le mot plutôt que de le retrouver. */
        const val RECOGNITION_UNTIL = 4.0

        /** À partir de cette stabilité (jours), on écrit le mot. */
        const val TYPING_FROM = 15.0

        /** Une vague de mots mélangés entre eux. */
        const val VOCABULARY_SESSION_SIZE = 12
        const val GRAMMAR_SESSION_SIZE = 8

        /** Exercices d'une révision courte d'un point de grammaire (bloc du jour). */
        const val SHORT_GRAMMAR_EXERCISES = 2

        /** Durée au plus du bloc du jour : 12 minutes de vocabulaire, 8 minutes de grammaire. */
        const val VOCABULARY_DAILY_SECONDS = 12 * 60
        const val GRAMMAR_DAILY_SECONDS = 8 * 60

        /** Durées d'un exercice de révision (les mêmes que TimeEstimate) et d'une erreur (correction et reprise). */
        const val CHOICE_SECONDS = 10
        const val TYPING_SECONDS = 25
        const val ERROR_SECONDS = 8
    }
}
