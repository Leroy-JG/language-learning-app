package io.github.leroyjg.arabe.ui.review

import io.github.leroyjg.arabe.conjugation.ConjugationPlanner
import io.github.leroyjg.arabe.data.DailyReviewStore
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewPlanner

/**
 * Le bloc de révision du jour, le même partout (onglet Réviser et séances) : choisi la première fois qu'on le
 * demande dans la journée, puis gardé jusqu'au lendemain (voir [DailyReviewStore]).
 */
object DailyReview {
    /** Les mots du jour (12 minutes au plus), parmi [cards] (toutes les cartes). */
    fun vocabularyBlock(store: DailyReviewStore, planner: ReviewPlanner, cards: List<ReviewCard>, today: Long, allowTyping: Boolean): List<String> =
        store.block(DailyReviewStore.VOCABULARY, today) { planner.vocabularyBlock(cards, today, allowTyping) }

    /** Les points de grammaire du jour (8 minutes au plus), parmi [cards] (toutes les cartes). */
    fun grammarBlock(store: DailyReviewStore, planner: ReviewPlanner, cards: List<ReviewCard>, today: Long): List<String> =
        store.block(DailyReviewStore.GRAMMAR, today) { planner.grammarBlock(cards, today) }

    /**
     * La conjugaison du jour (5 minutes au plus). Un bloc vide n'est pas gardé : les formes d'une leçon faite dans la
     * journée peuvent s'entraîner aussitôt.
     */
    fun conjugationBlock(store: DailyReviewStore, planner: ConjugationPlanner, today: Long): List<String> =
        store.block(DailyReviewStore.CONJUGATION, today, keepEmpty = false) { planner.dailyBlock() }
}

/** Où en est le bloc du jour : ce qu'il reste à faire dedans, ce qui reste à revoir en dehors, la durée estimée ([seconds]). */
class DailyProgress(val blockSize: Int, val remaining: Int, val extra: Int, val seconds: Int) {
    val minutes: Int get() = minutesOf(seconds)

    /** Le bloc avait quelque chose à faire et tout est fait. */
    val done: Boolean get() = blockSize > 0 && remaining == 0

    companion object {
        /** Une durée en minutes, arrondie au-dessus. */
        fun minutesOf(seconds: Int): Int = ((seconds + 59) / 60).coerceAtLeast(1)
    }
}
