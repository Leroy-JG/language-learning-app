package io.github.leroyjg.arabe.badges

import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewScheduler
import kotlinx.serialization.Serializable

/**
 * Une séance terminée (table `activity_result`) : leçon, défi, examen, ou révision (identifiant « revision:… »).
 * [trusted] : faux si l'heure du téléphone était douteuse à ce moment (anti-triche) ; la séance compte alors pour les
 * badges de parcours, pas pour ceux de dates et d'heures.
 */
data class SessionRecord(
    val activityId: String,
    /** Heure de fin, en millisecondes (ordre des séances). */
    val finishedAt: Long,
    /** Jour local (jours depuis le 1er janvier 1970). */
    val day: Long,
    /** Minute de la journée locale (0 à 1439). */
    val minute: Int,
    val score: Double,
    val firstTryCorrect: Int,
    val exerciseCount: Int,
    val passed: Boolean,
    val trusted: Boolean = true,
) {
    val isReview: Boolean get() = activityId.startsWith(REVIEW_PREFIX)

    /** Toutes les réponses justes du premier coup (au moins un exercice). */
    val perfect: Boolean get() = exerciseCount > 0 && firstTryCorrect >= exerciseCount

    companion object {
        const val REVIEW_PREFIX = "revision:"
    }
}

/**
 * Ce que l'historique des séances ne dit pas, compté par l'app au fil des séances à partir de la mise à jour
 * (fichier des badges, sauvegardé avec la progression).
 */
@Serializable
data class BadgeCounters(
    /** Jours où le bloc de vocabulaire du jour a été fini (heure fiable). */
    val missionDays: Set<Long> = emptySet(),
    /** Jours où le bloc de grammaire du jour a été fini (heure fiable). */
    val grammarMissionDays: Set<Long> = emptySet(),
    /** Jours où le bloc de vocabulaire a été fini sans aucune erreur, au moins 20 mots. */
    val perfectMissionDays: Set<Long> = emptySet(),
    /** Jours où la révision du jour de « L'alphabet arabe » a été finie (heure fiable). */
    val lettersMissionDays: Set<Long> = emptySet(),
    /** Lettres dont la jauge a déjà été pleine dans Réviser : chacune compte une fois pour toutes, même si on l'oublie ensuite un peu. */
    val strongLetters: Set<String> = emptySet(),
    /** Meilleur enchaînement de bonnes réponses dans une séance. */
    val bestCombo: Int = 0,
    /** Mots ou phrases écrits en arabe sans faute du premier coup. */
    val typingCorrect: Int = 0,
    /** Écrans « analyse » réussis du premier coup (identifiants). */
    val analysisDone: Set<String> = emptySet(),
    /** Types d'exercices réussis au moins une fois (« mcq », « typing »…). */
    val exerciseTypes: Set<String> = emptySet(),
    /** Une révision de vocabulaire d'au moins 10 mots, tous écrits sans faute. */
    val typingPerfectSession: Boolean = false,
    val searched: Boolean = false,
    val shared: Boolean = false,
    val reported: Boolean = false,
    /** Une leçon ouverte depuis « Revoir la leçon » et terminée. */
    val goodReflex: Boolean = false,
    /** Heures de fin (millisecondes) des séances faites à une heure douteuse. */
    val suspects: Set<Long> = emptySet(),
)

/** Ce que disent les cartes de révision, les favoris et les réglages, au moment du calcul. */
data class CardFacts(
    val strongWords: Int = 0,
    val strongGrammar: Int = 0,
    /** Mots rencontrés dans les leçons du périmètre (une carte existe). */
    val discovered: Int = 0,
    /** Mots oubliés au moins une fois et de nouveau solides. */
    val reconquered: Int = 0,
    /** Cartes revues en séance de révision (journal). */
    val reviews: Int = 0,
    /** Un mot retrouvé du premier coup après au moins six mois sans le revoir. */
    val comeBack: Boolean = false,
    /** Tous les passages du matn d'Al-Ajroumiya au niveau « solide ». */
    val matnStrong: Boolean = false,
    val saved: Int = 0,
    val reminder: Boolean = false,
) {
    companion object {
        const val COME_BACK_DAYS = 182

        /** Une ligne du journal des révisions : carte, jour, note, origine (0 leçon, 1 révision, 2 reprise). */
        data class Log(val cardKey: String, val day: Long, val grade: Int, val source: Int)

        const val SOURCE_REVIEW = 1

        fun of(
            course: Course,
            perimetre: Set<String>,
            scheduler: ReviewScheduler,
            cards: List<ReviewCard>,
            logs: List<Log>,
            today: Long,
            saved: Int,
            reminder: Boolean,
        ): CardFacts {
            val items = cards.filter { it.kind == CardKind.ITEM && course.item(it.key)?.review == true }
            val grammar = cards.filter { it.kind == CardKind.GRAMMAR && course.activity(it.key)?.isGrammarTopic == true }
            val strong = { c: ReviewCard -> scheduler.mastery(c, today) == Mastery.STRONG }
            val inScope = { id: String -> course.chapterOfItem(id)?.levelId in perimetre }
            val matn = course.levels.firstOrNull { it.id == MATN_LEVEL }?.chapters.orEmpty()
                .flatMap { it.items }.filter { it.id.startsWith(MATN_PREFIX) && it.review }.map { it.id }.toSet()
            val strongKeys = items.filter(strong).map { it.key }.toSet()
            val comeBack = logs.groupBy { it.cardKey }.values.any { list ->
                list.sortedBy { it.day }.zipWithNext().any { (a, b) -> b.grade >= Grade.GOOD.value && b.day - a.day >= COME_BACK_DAYS }
            }
            return CardFacts(
                strongWords = strongKeys.size,
                strongGrammar = grammar.count(strong),
                discovered = items.count { inScope(it.key) },
                reconquered = items.count { it.lapses > 0 && strong(it) },
                reviews = logs.count { it.source == SOURCE_REVIEW },
                comeBack = comeBack,
                matnStrong = matn.isNotEmpty() && strongKeys.containsAll(matn),
                saved = saved,
                reminder = reminder,
            )
        }

        private const val MATN_LEVEL = "ajroumiya"
        private const val MATN_PREFIX = "p:"
    }
}

/** Tout ce qu'il faut pour savoir quels badges sont gagnés. */
data class BadgeInput(
    val sessions: List<SessionRecord>,
    val counters: BadgeCounters,
    val facts: CardFacts,
    val today: Long,
)
