package io.github.leroyjg.arabe.engine

import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.content.Exercise
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.content.TranscriptScreen
import kotlin.random.Random

/** Seuil de réussite d'un quiz (docs/content-format.md §8). */
const val QUIZ_PASS_SCORE = 0.7

/**
 * L'ordre des écrans d'une séance : celui du fichier, sauf pour l'examen final, dont les questions sont mélangées à
 * chaque démarrage (demande de l'utilisateur, 22 décembre). Ses questions doivent donc se comprendre seules : aucune ne
 * renvoie à une autre (« seconde partie », « même phrase »…). Les défis gardent leur ordre.
 */
fun sessionOrder(type: ActivityType?, screens: List<Screen>, random: Random = Random.Default): List<Screen> {
    if (type != ActivityType.EXAM || screens.size < 2) return screens
    var mixed = screens.shuffled(random)
    // Jamais l'ordre du fichier, même par hasard.
    repeat(5) { if (mixed == screens) mixed = screens.shuffled(random) }
    return mixed
}

/** Ce qui s'est passé sur l'écran qu'on quitte. */
enum class Outcome {
    /** Écran sans réponse (présentation, astuce, dialogue). */
    VIEWED,

    /** Réponse juste (avec ou sans remarque). */
    CORRECT,

    /** Réponse fausse : l'exercice revient en fin d'activité. */
    WRONG,

    /** Paires associées, mais avec des erreurs en chemin : compté raté, sans revenir. */
    COMPLETED_WITH_MISTAKES,
}

/**
 * Déroulé d'une activité, à la Busuu : les écrans dans l'ordre, chaque exercice raté revient en fin
 * d'activité jusqu'à sa réussite ; le score compte les réussites du premier coup.
 * Dans un quiz noté ([retryMissed] faux), une question ratée ne revient pas : une seule tentative.
 * Dans une longue séance, elle n'attend pas la fin : elle revient après [retryAfter] autres écrans.
 */
class ActivitySession(val screens: List<Screen>, private val retryMissed: Boolean = true, private val retryAfter: Int? = null) {
    private val queue = ArrayDeque<Int>(screens.indices.toList())
    private val missed = mutableSetOf<String>()

    /** Nombre d'écrans terminés (un exercice repris compte une seule fois, quand il est réussi). */
    var completed: Int = 0
        private set

    val current: Screen? get() = queue.firstOrNull()?.let { screens[it] }

    /** L'écran courant est-il un exercice raté qui revient ? */
    val isRetry: Boolean get() = current?.id?.let { it in missed } ?: false

    val finished: Boolean get() = queue.isEmpty()

    /** Avancement de 0 à 1 ; un exercice raté rallonge le chemin restant. */
    val progress: Float
        get() = if (completed + queue.size == 0) 1f else completed.toFloat() / (completed + queue.size)

    var exerciseCount: Int = screens.count { it is Exercise }
        private set

    private val seen = mutableSetOf<String>()

    /** Ids des écrans déjà passés au moins une fois. */
    val seenScreens: Set<String> get() = seen

    val firstTryCorrect: Int get() = exerciseCount - missed.size

    /** Ids des exercices ratés au premier essai. */
    val missedScreens: Set<String> get() = missed

    /** Part des exercices réussis du premier coup (1 s'il n'y a pas d'exercice). */
    val score: Double get() = if (exerciseCount == 0) 1.0 else firstTryCorrect.toDouble() / exerciseCount

    fun advance(outcome: Outcome) {
        val index = queue.removeFirstOrNull() ?: return
        val screen = screens[index]
        seen += screen.id
        when (outcome) {
            Outcome.WRONG -> {
                missed += screen.id
                if (retryMissed) requeue(index) else completed++
            }
            Outcome.COMPLETED_WITH_MISTAKES -> {
                missed += screen.id
                completed++
            }
            Outcome.VIEWED, Outcome.CORRECT -> completed++
        }
    }

    /** Termine la séance tout de suite (temps écoulé) : seuls comptent les exercices déjà faits. */
    fun stop() {
        queue.clear()
        exerciseCount = screens.count { it is Exercise && it.id in seen }
    }

    /**
     * Un exercice raté revient en fin d'activité, mais avant la transcription d'une compréhension orale :
     * elle donne les réponses.
     */
    private fun requeue(index: Int) {
        val transcript = queue.indexOfFirst { screens[it] is TranscriptScreen }
        val last = if (transcript < 0) queue.size else transcript
        var at = minOf(retryAfter ?: last, last)
        // Jamais entre le rappel d'une règle et la question qui le suit.
        while (at in 1 until last && screens[queue[at - 1]] !is Exercise) at++
        queue.add(at, index)
    }
}
