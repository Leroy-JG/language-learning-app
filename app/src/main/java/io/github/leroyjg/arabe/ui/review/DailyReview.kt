package io.github.leroyjg.arabe.ui.review

import io.github.leroyjg.arabe.conjugation.ConjugationDeck
import io.github.leroyjg.arabe.conjugation.ConjugationPlanner
import io.github.leroyjg.arabe.data.DailyReviewStore
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.review.ReviewScheduler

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

    /** Où en sont les mots du jour. [keep] faux : on regarde, sans choisir le bloc de la journée (la fenêtre du jour, à l'ouverture). */
    fun vocabulary(store: DailyReviewStore, planner: ReviewPlanner, scheduler: ReviewScheduler, cards: List<ReviewCard>, today: Long, allowTyping: Boolean, keep: Boolean = true): DailyProgress {
        val block = store.block(DailyReviewStore.VOCABULARY, today, keep = keep) { planner.vocabularyBlock(cards, today, allowTyping) }
        return progress(block, planner.itemCards(cards), scheduler, today) { planner.vocabularyCost(it, today, allowTyping) }
    }

    /** Où en sont les points de grammaire du jour ; [keep] : voir [vocabulary]. */
    fun grammar(store: DailyReviewStore, planner: ReviewPlanner, scheduler: ReviewScheduler, cards: List<ReviewCard>, today: Long, keep: Boolean = true): DailyProgress {
        val block = store.block(DailyReviewStore.GRAMMAR, today, keep = keep) { planner.grammarBlock(cards, today) }
        return progress(block, planner.grammarCards(cards), scheduler, today) { planner.grammarCost(it, today) }
    }

    private fun progress(block: List<String>, cards: List<ReviewCard>, scheduler: ReviewScheduler, today: Long, cost: (ReviewCard) -> Int): DailyProgress {
        val keys = block.toSet()
        val due = cards.filter { scheduler.isDue(it, today) }
        val left = due.filter { it.key in keys }
        return DailyProgress(block.size, left.size, due.size - left.size, left.sumOf(cost), left)
    }

    /** Où en est la conjugaison du jour ; null : aucune forme à travailler. [keep] : voir [vocabulary]. */
    fun conjugation(store: DailyReviewStore, deck: ConjugationDeck, planner: ConjugationPlanner, today: Long, keep: Boolean = true): DailyProgress? {
        if (deck.endings.isEmpty() && deck.presents.isEmpty()) return null
        val block = store.block(DailyReviewStore.CONJUGATION, today, keepEmpty = false, keep = keep) { planner.dailyBlock() }
        val left = planner.remaining(block)
        return DailyProgress(block.size, left.size, planner.others(block).size, left.sumOf(planner::cost))
    }
}

/** Où en est le bloc du jour : ce qu'il reste à faire dedans, ce qui reste à revoir en dehors, la durée estimée ([seconds]). [left] : les cartes qui restent (vide pour la conjugaison). */
class DailyProgress(val blockSize: Int, val remaining: Int, val extra: Int, val seconds: Int, val left: List<ReviewCard> = emptyList()) {
    val minutes: Int get() = minutesOf(seconds)

    /** Le bloc avait quelque chose à faire et tout est fait. */
    val done: Boolean get() = blockSize > 0 && remaining == 0

    companion object {
        /** Une durée en minutes, arrondie au-dessus. */
        fun minutesOf(seconds: Int): Int = ((seconds + 59) / 60).coerceAtLeast(1)
    }
}
