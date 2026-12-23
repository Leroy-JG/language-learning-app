package io.github.leroyjg.arabe.review

import io.github.leroyjg.arabe.content.Exercise
import kotlin.random.Random

/**
 * « Tout réviser » : les mots, les points de grammaire et les formes à conjuguer du jour en une seule séance, mélangés.
 * Chaque réponse est ensuite notée dans sa propre répétition espacée, comme dans les trois séances séparées.
 */
object ReviewMix {
    /** Un exercice raté dans une longue séance revient après tant d'autres écrans (environ trois minutes), sans attendre la fin. */
    const val RETRY_AFTER = 15

    /**
     * Mêle plusieurs suites en une seule. Chacune garde son ordre (la première rencontre d'une forme avant la seconde, un
     * point de grammaire après l'autre) et s'étale du début à la fin de la séance, avec une part de hasard.
     */
    fun <T> interleave(parts: List<List<T>>, random: Random = Random.Default): List<T> =
        parts.flatMap { part -> part.mapIndexed { i, x -> (i + random.nextDouble()) / part.size to x } }
            .sortedBy { (place, _) -> place }
            .map { (_, x) -> x }

    /** Les écrans sans question (le rappel d'une règle) restent collés à la question qui les suit. */
    fun units(exercises: List<ReviewExercise>): List<List<ReviewExercise>> {
        val out = mutableListOf<MutableList<ReviewExercise>>()
        var waiting = false
        for (exercise in exercises) {
            if (waiting) out.last() += exercise else out += mutableListOf(exercise)
            waiting = exercise.screen !is Exercise
        }
        return out
    }
}
