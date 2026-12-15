package io.github.leroyjg.arabe.ui.review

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
}

/** Où en est le bloc du jour : ce qu'il reste à faire dedans, ce qui reste à revoir en dehors, la durée estimée. */
class DailyProgress(val blockSize: Int, val remaining: Int, val extra: Int, val minutes: Int) {
    /** Le bloc avait quelque chose à faire et tout est fait. */
    val done: Boolean get() = blockSize > 0 && remaining == 0
}
