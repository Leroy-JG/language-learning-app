package io.github.leroyjg.arabe.ui.activity

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.content.BuildScreen
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.CourseIndex
import io.github.leroyjg.arabe.content.DialogueScreen
import io.github.leroyjg.arabe.content.Exercise
import io.github.leroyjg.arabe.content.FillGapScreen
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.content.ListeningScreen
import io.github.leroyjg.arabe.content.MatchScreen
import io.github.leroyjg.arabe.content.McqScreen
import io.github.leroyjg.arabe.content.MemoryScreen
import io.github.leroyjg.arabe.content.MultiScreen
import io.github.leroyjg.arabe.content.OrderScreen
import io.github.leroyjg.arabe.content.PresentScreen
import io.github.leroyjg.arabe.content.QuestionScreen
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.content.SortScreen
import io.github.leroyjg.arabe.content.SpotScreen
import io.github.leroyjg.arabe.content.TipScreen
import io.github.leroyjg.arabe.content.TranscriptScreen
import io.github.leroyjg.arabe.content.isGraded
import io.github.leroyjg.arabe.content.TrueFalseScreen
import io.github.leroyjg.arabe.content.AnalysisScreen
import io.github.leroyjg.arabe.content.FillTableScreen
import io.github.leroyjg.arabe.content.TypingScreen
import io.github.leroyjg.arabe.engine.ActivitySession
import io.github.leroyjg.arabe.engine.ExerciseFactory
import io.github.leroyjg.arabe.engine.Outcome
import io.github.leroyjg.arabe.engine.PreparedBuild
import io.github.leroyjg.arabe.engine.PreparedExercise
import io.github.leroyjg.arabe.engine.PreparedFillGap
import io.github.leroyjg.arabe.engine.PreparedMatch
import io.github.leroyjg.arabe.engine.PreparedMcq
import io.github.leroyjg.arabe.engine.PreparedMemory
import io.github.leroyjg.arabe.engine.PreparedMulti
import io.github.leroyjg.arabe.engine.PreparedOrder
import io.github.leroyjg.arabe.engine.PreparedQuestion
import io.github.leroyjg.arabe.engine.PreparedSort
import io.github.leroyjg.arabe.engine.PreparedSpot
import io.github.leroyjg.arabe.engine.PreparedTrueFalse
import io.github.leroyjg.arabe.engine.PreparedAnalysis
import io.github.leroyjg.arabe.engine.PreparedTable
import io.github.leroyjg.arabe.engine.PreparedTyping
import io.github.leroyjg.arabe.engine.QUIZ_PASS_SCORE
import io.github.leroyjg.arabe.engine.TestScoring
import io.github.leroyjg.arabe.engine.sessionOrder
import io.github.leroyjg.arabe.review.CardKind

/** Résultat affiché dans le panneau de correction. */
data class Feedback(
    val verdict: AnswerMatcher.Verdict,
    /** Réponse attendue en arabe (affichée et écoutable). */
    val answerAr: String? = null,
    /** Réponse attendue ou traduction en français. */
    val answerFr: String? = null,
    val sound: Sound? = null,
    val remarks: Set<AnswerMatcher.Remark> = emptySet(),
    val explain: String? = null,
    /** Association ou rangement réussi, après tant d'erreurs corrigées en route. */
    val matchMistakes: Int = 0,
    /** Analyse terminée, avec tant d'étapes fausses. */
    val stepMistakes: Int = 0,
    /** Vrai ou faux : la bonne réponse, à rappeler. */
    val trueFalseAnswer: Boolean? = null,
    /** Bonnes réponses d'affilée, celle-ci comprise (0 si la réponse est fausse). */
    val combo: Int = 0,
)

/** Ce que joue le lecteur : une leçon du parcours, ou une séance de révision. */
sealed interface SessionKind {
    data class Lesson(val activity: Activity) : SessionKind
    data object VocabularyReview : SessionKind
    /** Révision de grammaire : un point choisi, ou le bloc du jour (plusieurs points à la suite). */
    data class GrammarReview(val topics: List<Activity>) : SessionKind
    /** Entraînement de conjugaison : la conjugaison du jour, la suite, ou un verbe (docs/conjugaison.md). */
    data object ConjugationReview : SessionKind
    /** « Tout réviser » : les trois révisions du jour mélangées ; [modules] : ce que chaque écran fait réviser. */
    data class FullReview(val modules: Map<String, CardKind>) : SessionKind
}

/** Bilan affiché à la fin d'une activité ou d'une révision. */
data class ActivityResult(
    val kind: SessionKind,
    val exerciseCount: Int,
    val firstTryCorrect: Int,
    val score: Double,
    val passed: Boolean,
    val xp: Int,
    /** Mots vus (leçon), révisés (révision de vocabulaire) ou ratés (« Tout réviser »). */
    val items: List<Item>,
    /** Exercices ratés au premier essai. */
    val missedScreens: Set<String>,
    /** Exercices justes au premier essai, mais avec une remarque. */
    val remarkScreens: Set<String>,
    /** Pour chaque mot interrogé : réussi du premier coup ou non. */
    val itemResults: Map<String, Boolean>,
    /** Meilleure série de bonnes réponses d'affilée. */
    val bestCombo: Int,
    /** Points gagnés et points possibles d'un quiz noté du professeur (0 et 0 ailleurs). */
    val earnedPoints: Int = 0,
    val totalPoints: Int = 0,
    /** Exercices réussis du premier coup (pour les badges : écriture, analyse, types d'exercices). */
    val correctScreens: List<Screen> = emptyList(),
) {
    private val type: ActivityType? get() = (kind as? SessionKind.Lesson)?.activity?.file?.type

    /** Bilan de chapitre. */
    val isQuiz: Boolean get() = type == ActivityType.QUIZ

    /** Quiz noté du professeur ou examen final : note sur 20. */
    val isGraded: Boolean get() = type?.isGraded == true

    /** Examen final : sa réussite valide le tome. */
    val isExam: Boolean get() = type == ActivityType.EXAM

    /** Note sur 20 d'un quiz noté. */
    val mark: Double get() = TestScoring.mark(earnedPoints, totalPoints)
}

/**
 * État d'une séance en cours. Il survit à la rotation de l'écran ; si Android ferme l'app,
 * la séance recommence proprement au début.
 */
class PlayerViewModel(
    private val course: Course,
    index: CourseIndex,
    private val screens: List<Screen>,
    val kind: SessionKind,
    /**
     * Appelé à chaque exercice dès sa première réponse terminée (raté ou non, juste avec une remarque ou non) :
     * une révision enregistre ainsi chaque mot tout de suite, et l'on peut la quitter sans rien perdre. [wrongParts] : ce
     * qui est faux dans un exercice à plusieurs réponses (éléments mal associés, numéros des cases d'un tableau).
     */
    private val onAnswered: ((screen: Screen, missed: Boolean, remark: Boolean, wrongParts: Set<String>) -> Unit)? = null,
    /** Éléments fabriqués pour la séance (formes conjuguées), en plus de ceux du cours. */
    extraItems: Map<String, Item> = emptyMap(),
    /** Durée de jeu après laquelle la séance s'arrête, une fois l'exercice en cours terminé ; null : pas de limite. */
    private val limitMillis: Long? = null,
    /** Longue séance : un exercice raté revient après tant d'écrans, sans attendre la fin (null : à la fin). */
    private val retryAfter: Int? = null,
    /** Longue séance : quittée avant la fin, elle compte quand même à partir de tant de réponses (null : jamais). */
    private val countsFrom: Int? = null,
    /** Appelé une fois à chaque fin de séance (enregistrement de la progression). */
    private val onFinished: (ActivityResult) -> Unit,
) : ViewModel() {
    private val factory = ExerciseFactory(course, index, extra = extraItems)

    /** Quiz noté ou examen : une seule tentative par question. */
    private val graded = (kind as? SessionKind.Lesson)?.activity?.file?.type?.isGraded == true
    private var session = newSession()
    private var pendingOutcome: Outcome = Outcome.VIEWED
    private val itemResults = mutableMapOf<String, Boolean>()
    private val remarkScreens = mutableSetOf<String>()
    private var bestCombo = 0
    private val wrongMatches = mutableSetOf<String>()
    private var spentMillis = 0L
    private var shownAt = 0L
    private var left = false

    /** Change à chaque nouvel écran : sert de clé pour réinitialiser l'affichage. */
    var turn by mutableIntStateOf(0)
        private set
    var screen by mutableStateOf<Screen?>(null)
        private set
    var prepared by mutableStateOf<PreparedExercise?>(null)
        private set
    var isRetry by mutableStateOf(false)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var feedback by mutableStateOf<Feedback?>(null)
        private set
    var result by mutableStateOf<ActivityResult?>(null)
        private set

    /** Bonnes réponses d'affilée. */
    var combo by mutableIntStateOf(0)
        private set

    // Saisies de l'écran courant.
    var choice by mutableStateOf<Int?>(null)
    var typed by mutableStateOf("")
    var trueFalseChoice by mutableStateOf<Boolean?>(null)
    val gapFill = mutableStateListOf<String?>()
    val orderPicked = mutableStateListOf<Int>()
    var matchLeft by mutableStateOf<Int?>(null)
    var matchRight by mutableStateOf<Int?>(null)
    val matchDone = mutableStateListOf<String>()
    var matchMistakes by mutableIntStateOf(0)
        private set
    var matchWrong by mutableStateOf<Pair<Int, Int>?>(null)

    /** Rangement : catégorie choisie pour chaque carte déjà rangée (dans l'ordre des cartes). */
    val sortDone = mutableStateListOf<Int>()
    var sortMistakes by mutableIntStateOf(0)
        private set

    /** Catégorie touchée à tort (secouée un instant). */
    var sortWrong by mutableStateOf<Int?>(null)

    /** Question à réponses multiples : positions cochées. */
    val multiSelected = mutableStateListOf<Int>()

    /** Repérer : mots sélectionnés. */
    val spotSelected = mutableStateListOf<Int>()

    /** Tableau à remplir : la saisie de chaque case à écrire, la case active et la correction case par case. */
    val tableInputs = mutableStateListOf<String>()
    var tableFocus by mutableIntStateOf(0)
    var tableResults by mutableStateOf<List<AnswerMatcher.Result>?>(null)
        private set

    /**
     * Analyse d'une phrase : l'étape en cours (dans [PreparedAnalysis.steps]), la pastille touchée à cette étape (reste
     * affichée le temps de la correction) et, pour chaque étape déjà terminée, vrai si l'élève s'y est trompé.
     */
    var analysisStep by mutableIntStateOf(0)
    var analysisPick by mutableStateOf<Int?>(null)
    val analysisWrong = mutableStateListOf<Boolean>()

    /** Écrire un mot : étiquettes touchées, dans l'ordre. */
    val buildPicked = mutableStateListOf<Int>()

    /** Mémoire : cartes retournées pas encore appariées (au plus deux) et éléments trouvés. */
    val memoryOpen = mutableStateListOf<Int>()
    val memoryFound = mutableStateListOf<String>()

    init {
        showCurrent()
    }

    private fun showCurrent() {
        val current = session.current
        screen = current
        isRetry = session.isRetry
        progress = session.progress
        feedback = null
        choice = null
        typed = ""
        trueFalseChoice = null
        orderPicked.clear()
        matchLeft = null
        matchRight = null
        matchDone.clear()
        matchMistakes = 0
        wrongMatches.clear()
        matchWrong = null
        sortDone.clear()
        sortMistakes = 0
        sortWrong = null
        spotSelected.clear()
        multiSelected.clear()
        buildPicked.clear()
        memoryOpen.clear()
        memoryFound.clear()
        prepared = current?.let { prepare(it) }
        gapFill.clear()
        (prepared as? PreparedFillGap)?.let { p -> repeat(p.gapCount) { gapFill.add(null) } }
        tableInputs.clear()
        tableFocus = 0
        tableResults = null
        (prepared as? PreparedTable)?.let { p -> repeat(p.writable.size) { tableInputs.add("") } }
        analysisStep = 0
        analysisPick = null
        analysisWrong.clear()
        turn++
        shownAt = SystemClock.elapsedRealtime()
        if (current == null) finish()
    }

    private fun prepare(screen: Screen): PreparedExercise? = when (screen) {
        is McqScreen -> factory.mcq(screen)
        is MatchScreen -> factory.match(screen)
        is FillGapScreen -> factory.fillGap(screen)
        is OrderScreen -> factory.order(screen)
        is TypingScreen -> factory.typing(screen)
        is FillTableScreen -> factory.table(screen)
        is AnalysisScreen -> factory.analysis(screen)
        is TrueFalseScreen -> factory.trueFalse(screen)
        is QuestionScreen -> factory.question(screen)
        is MultiScreen -> factory.multi(screen)
        is SortScreen -> factory.sort(screen)
        is SpotScreen -> factory.spot(screen)
        is BuildScreen -> factory.build(screen)
        is MemoryScreen -> factory.memory(screen)
        is PresentScreen, is TipScreen, is DialogueScreen, is ListeningScreen, is TranscriptScreen -> null
    }

    /** Le bouton « Vérifier » est-il actif ? */
    val canCheck: Boolean
        get() = feedback == null && when (prepared) {
            is PreparedMcq, is PreparedQuestion -> choice != null
            is PreparedMulti -> multiSelected.isNotEmpty()
            is PreparedTyping -> typed.isNotBlank()
            is PreparedTable -> tableInputs.all { it.isNotBlank() }
            is PreparedTrueFalse -> trueFalseChoice != null
            is PreparedFillGap -> gapFill.all { it != null }
            is PreparedOrder -> orderPicked.isNotEmpty()
            is PreparedSpot -> spotSelected.isNotEmpty()
            is PreparedBuild -> buildPicked.isNotEmpty()
            is PreparedMatch, is PreparedSort, is PreparedMemory, is PreparedAnalysis, null -> false
        }

    /** Tableau à remplir : la prochaine case vide après la case active (en repartant du début), s'il en reste une autre. */
    val nextEmptyCell: Int?
        get() {
            val n = tableInputs.size
            return (1 until n).map { (tableFocus + it) % n }.firstOrNull { tableInputs[it].isBlank() }
        }

    fun check() {
        if (!canCheck) return
        val fb = when (val p = prepared) {
            is PreparedMcq -> Feedback(
                verdict = verdict(p.check(choice!!)),
                answerAr = p.target.ar, answerFr = p.target.fr, sound = Sound.OfItem(p.target),
                explain = p.screen.explain,
            ).also { recordItem(p.target.id, it.verdict != AnswerMatcher.Verdict.WRONG) }
            is PreparedQuestion -> {
                val right = p.screen.choices[p.screen.answer]
                Feedback(
                    verdict = verdict(p.check(choice!!)),
                    answerAr = right.ar, answerFr = right.fr,
                    sound = right.ar?.let { Sound.OfText(it) },
                    explain = p.screen.explain,
                )
            }
            is PreparedMulti -> {
                val right = p.correctPositions.sorted().map { p.screen.choices[p.order[it]] }
                val arabic = right.mapNotNull { it.ar }
                Feedback(
                    verdict = verdict(p.check(multiSelected.toList())),
                    answerAr = arabic.takeIf { it.size == right.size }?.joinToString("  "),
                    answerFr = right.mapNotNull { it.fr }.takeIf { it.isNotEmpty() }?.joinToString(" · "),
                    explain = p.screen.explain,
                )
            }
            is PreparedTrueFalse -> Feedback(
                verdict = verdict(p.check(trueFalseChoice!!)),
                answerAr = p.screen.statement.ar,
                answerFr = p.screen.statement.fr.takeIf { p.screen.statement.ar != null },
                sound = p.screen.statement.ar?.let { Sound.OfText(it) },
                explain = p.screen.explain,
                trueFalseAnswer = p.screen.answer,
            )
            is PreparedTyping -> {
                val r = p.check(typed)
                val item = p.screen.item?.let { course.item(it) }
                // Phrase à trou : on montre (et on lit) la phrase entière, le trou rempli.
                val shown = p.screen.filled(r.expected)
                val sound = when {
                    item != null -> Sound.OfItem(item)
                    r.expected == p.answers.first() -> Sound.OfText(shown)
                    else -> null
                }
                item?.let { recordItem(it.id, r.verdict != AnswerMatcher.Verdict.WRONG) }
                Feedback(
                    verdict = r.verdict, answerAr = shown, answerFr = p.translation, sound = sound,
                    remarks = r.remarks, explain = p.screen.explain,
                )
            }
            is PreparedTable -> {
                val results = p.check(tableInputs.toList())
                tableResults = results
                Feedback(
                    verdict = p.verdict(results),
                    remarks = results.flatMap { it.remarks }.toSet(),
                    explain = p.screen.explain,
                )
            }
            is PreparedFillGap -> Feedback(
                verdict = verdict(p.check(gapFill.toList())),
                answerAr = p.fullSentence, answerFr = p.screen.fr, sound = Sound.OfText(p.fullSentence),
                explain = p.screen.explain,
            )
            is PreparedOrder -> Feedback(
                verdict = verdict(p.check(orderPicked.map { p.tokens[it] })),
                answerAr = p.fullSentence, answerFr = p.screen.fr, sound = Sound.OfText(p.fullSentence),
                explain = p.screen.explain,
            )
            // Un tableau de formes n'est pas une phrase : seule l'explication dit la forme juste.
            is PreparedSpot -> if (p.screen.labels != null) {
                Feedback(verdict = verdict(p.check(spotSelected.toList())), explain = p.screen.explain)
            } else {
                Feedback(
                    verdict = verdict(p.check(spotSelected.toList())),
                    answerAr = p.sentence, answerFr = p.screen.fr, sound = Sound.OfText(p.sentence),
                    explain = p.screen.explain,
                )
            }
            is PreparedBuild -> Feedback(
                verdict = verdict(p.check(buildPicked.toList())),
                answerAr = p.target.ar,
                // Une forme conjuguée : la personne est déjà dans l'explication.
                answerFr = p.target.fr.takeIf { p.screen.parts == null },
                sound = Sound.OfItem(p.target),
                explain = p.screen.explain,
            ).also { recordItem(p.target.id, it.verdict != AnswerMatcher.Verdict.WRONG) }
            is PreparedMatch, is PreparedSort, is PreparedMemory, is PreparedAnalysis, null -> return
        }
        val wrong = fb.verdict == AnswerMatcher.Verdict.WRONG
        if (!isRetry && fb.verdict == AnswerMatcher.Verdict.CORRECT_WITH_REMARK) screen?.let { remarkScreens += it.id }
        pendingOutcome = if (wrong) Outcome.WRONG else Outcome.CORRECT
        feedback = fb.copy(combo = updateCombo(!wrong))
    }

    private fun verdict(ok: Boolean) = if (ok) AnswerMatcher.Verdict.CORRECT else AnswerMatcher.Verdict.WRONG

    /** Résultat du premier essai sur un mot (les reprises ne comptent pas). */
    private fun recordItem(itemId: String, ok: Boolean) {
        if (isRetry) return
        itemResults[itemId] = (itemResults[itemId] ?: true) && ok
    }

    private fun updateCombo(ok: Boolean): Int {
        combo = if (ok) combo + 1 else 0
        bestCombo = maxOf(bestCombo, combo)
        return combo
    }

    /** Association : touche une case de gauche ou de droite. */
    fun tapMatch(left: Int?, right: Int?) {
        val p = prepared as? PreparedMatch ?: return
        if (feedback != null) return
        if (left != null) matchLeft = if (matchLeft == left) null else left
        if (right != null) matchRight = if (matchRight == right) null else right
        val l = matchLeft ?: return
        val r = matchRight ?: return
        if (p.isPair(p.left[l], p.right[r])) {
            matchDone += p.left[l].id
            matchWrong = null
        } else {
            matchMistakes++
            matchWrong = l to r
            wrongMatches += p.left[l].id
            recordItem(p.left[l].id, false)
        }
        matchLeft = null
        matchRight = null
        if (matchDone.size == p.left.size) {
            p.left.forEach { recordItem(it.id, true) }
            val clean = matchMistakes == 0
            pendingOutcome = if (clean) Outcome.CORRECT else Outcome.COMPLETED_WITH_MISTAKES
            feedback = Feedback(
                verdict = if (clean) AnswerMatcher.Verdict.CORRECT else AnswerMatcher.Verdict.CORRECT_WITH_REMARK,
                matchMistakes = matchMistakes,
                explain = p.screen.explain,
                combo = updateCombo(clean),
            )
        }
    }

    /** Rangement : range la carte du dessus dans la catégorie [category]. */
    fun tapSort(category: Int) {
        val p = prepared as? PreparedSort ?: return
        if (feedback != null) return
        val card = sortDone.size
        if (card >= p.cards.size) return
        val item = p.items[card]
        if (p.check(card, category)) {
            sortDone += category
            sortWrong = null
            item?.let { recordItem(it.id, true) }
        } else {
            sortMistakes++
            sortWrong = category
            item?.let { recordItem(it.id, false) }
        }
        if (sortDone.size == p.cards.size) {
            val clean = sortMistakes == 0
            pendingOutcome = if (clean) Outcome.CORRECT else Outcome.COMPLETED_WITH_MISTAKES
            feedback = Feedback(
                verdict = if (clean) AnswerMatcher.Verdict.CORRECT else AnswerMatcher.Verdict.CORRECT_WITH_REMARK,
                matchMistakes = sortMistakes,
                explain = p.screen.explain,
                combo = updateCombo(clean),
            )
        }
    }

    /** Analyse : touche la pastille [position] de l'étape en cours (une seule tentative, corrigée aussitôt). */
    fun tapAnalysis(position: Int) {
        val p = prepared as? PreparedAnalysis ?: return
        if (feedback != null || analysisPick != null || analysisStep >= p.steps.size) return
        analysisPick = position
        analysisWrong += !p.check(analysisStep, position)
    }

    /** Analyse : passe à l'étape suivante, une fois la correction montrée ; la dernière termine l'écran. */
    fun advanceAnalysis() {
        val p = prepared as? PreparedAnalysis ?: return
        if (feedback != null || analysisPick == null) return
        analysisPick = null
        analysisStep++
        if (analysisStep >= p.steps.size) {
            val mistakes = analysisWrong.count { it }
            val clean = mistakes == 0
            pendingOutcome = if (clean) Outcome.CORRECT else Outcome.COMPLETED_WITH_MISTAKES
            feedback = Feedback(
                verdict = if (clean) AnswerMatcher.Verdict.CORRECT else AnswerMatcher.Verdict.CORRECT_WITH_REMARK,
                stepMistakes = mistakes,
                explain = p.screen.explain,
                combo = updateCombo(clean),
            )
        }
    }

    /** Réponses multiples : coche ou décoche une réponse. */
    fun toggleMulti(position: Int) {
        if (feedback != null) return
        if (position in multiSelected) multiSelected.remove(position) else multiSelected.add(position)
    }

    /** Repérer : sélectionne ou désélectionne un mot. */
    fun toggleSpot(word: Int) {
        if (feedback != null) return
        // Dans un tableau de formes, une seule est fausse : toucher une ligne remplace la précédente.
        if ((prepared as? PreparedSpot)?.screen?.labels != null && word !in spotSelected) spotSelected.clear()
        if (word in spotSelected) spotSelected.remove(word) else spotSelected.add(word)
    }

    /** Mémoire : retourne une carte. Renvoie vrai si elle complète une paire. */
    fun tapMemory(card: Int): Boolean {
        val p = prepared as? PreparedMemory ?: return false
        if (feedback != null || card in memoryOpen || memoryOpen.size >= 2) return false
        if (p.cards[card].item.id in memoryFound) return false
        memoryOpen += card
        if (memoryOpen.size < 2) return false
        val (a, b) = memoryOpen[0] to memoryOpen[1]
        if (!p.isPair(a, b)) return false
        memoryFound += p.cards[a].item.id
        memoryOpen.clear()
        if (memoryFound.size == p.pairCount) {
            // Un jeu de mémoire se finit toujours : retourner des cartes au hasard fait partie du jeu.
            pendingOutcome = Outcome.CORRECT
            feedback = Feedback(
                verdict = AnswerMatcher.Verdict.CORRECT,
                explain = p.screen.explain,
                combo = updateCombo(true),
            )
        }
        return true
    }

    /** Mémoire : referme les deux cartes qui ne vont pas ensemble. */
    fun closeMemory() {
        memoryOpen.clear()
    }

    /** Écran suivant (après la correction, ou pour un écran sans exercice). */
    fun next() {
        if (screen == null || left) return
        val outcome = if (prepared == null) Outcome.VIEWED else if (feedback == null) return else pendingOutcome
        settle(outcome)
        // Au plus une minute comptée par écran : un téléphone posé ne mange pas le temps de la séance.
        spentMillis += (SystemClock.elapsedRealtime() - shownAt).coerceIn(0, MAX_SCREEN_MILLIS)
        if (limitMillis != null && spentMillis >= limitMillis) session.stop()
        showCurrent()
    }

    /** Compte la réponse de l'écran affiché, et avance. */
    private fun settle(outcome: Outcome) {
        val current = screen
        if (current != null && prepared != null && !isRetry) {
            val missed = outcome == Outcome.WRONG || outcome == Outcome.COMPLETED_WITH_MISTAKES
            onAnswered?.invoke(current, missed, current.id in remarkScreens, wrongParts())
        }
        session.advance(outcome)
    }

    /** On quitte avant la fin : la réponse dont on lit la correction compte, et une longue séance vaut pour ce qui a été fait. */
    fun leave() {
        if (left || result != null) return
        left = true
        if (prepared != null && feedback != null) settle(pendingOutcome)
        session.stop()
        if (countsFrom != null && session.exerciseCount >= countsFrom) onFinished(summary())
    }

    /** Ce qui est faux dans l'exercice à plusieurs réponses en cours. */
    private fun wrongParts(): Set<String> = when (prepared) {
        is PreparedMatch -> wrongMatches.toSet()
        is PreparedTable -> tableResults.orEmpty().withIndex().filter { it.value.verdict == AnswerMatcher.Verdict.WRONG }.mapTo(mutableSetOf()) { "${it.index}" }
        else -> emptySet()
    }

    /** Une séance neuve ; un examen mélange ses questions à chaque fois (l'ordre reste le même si l'écran tourne). */
    private fun newSession(): ActivitySession {
        val type = (kind as? SessionKind.Lesson)?.activity?.file?.type
        return ActivitySession(sessionOrder(type, screens), retryMissed = !graded, retryAfter = retryAfter)
    }

    fun restart() {
        session = newSession()
        itemResults.clear()
        remarkScreens.clear()
        combo = 0
        bestCombo = 0
        spentMillis = 0
        result = null
        showCurrent()
    }

    private fun finish() {
        val r = summary()
        result = r
        onFinished(r)
    }

    private fun summary(): ActivityResult {
        val s = session
        // Dans un quiz noté, une question ratée ne rapporte rien (elle ne revient pas).
        val xp = if (graded) s.firstTryCorrect * 10 else s.firstTryCorrect * 10 + (s.exerciseCount - s.firstTryCorrect) * 5
        val isQuiz = (kind as? SessionKind.Lesson)?.activity?.file?.type == ActivityType.QUIZ
        val totalPoints = if (graded) TestScoring.totalPoints(screens) else 0
        val earnedPoints = if (graded) TestScoring.earnedPoints(screens, s.missedScreens) else 0
        val items = when (kind) {
            is SessionKind.Lesson -> screens.filterIsInstance<PresentScreen>().mapNotNull { course.item(it.item) }
            SessionKind.VocabularyReview -> screens.mapNotNull(::wordOf)
            is SessionKind.FullReview -> screens.filter { it.id in s.missedScreens && kind.modules[it.id] == CardKind.ITEM }.mapNotNull(::wordOf)
            is SessionKind.GrammarReview, SessionKind.ConjugationReview -> emptyList()
        }
        return ActivityResult(
            kind = kind,
            exerciseCount = s.exerciseCount,
            firstTryCorrect = s.firstTryCorrect,
            score = if (graded && totalPoints > 0) earnedPoints.toDouble() / totalPoints else s.score,
            passed = if (graded) TestScoring.passed(earnedPoints, totalPoints) else !isQuiz || s.score >= QUIZ_PASS_SCORE,
            xp = xp,
            items = items,
            missedScreens = s.missedScreens.toSet(),
            remarkScreens = remarkScreens.toSet(),
            itemResults = itemResults.toMap(),
            bestCombo = bestCombo,
            earnedPoints = earnedPoints,
            totalPoints = totalPoints,
            correctScreens = screens.filter { it is Exercise && it.id in s.seenScreens && it.id !in s.missedScreens },
        )
    }

    /** Le mot qu'un exercice de vocabulaire fait réviser. */
    private fun wordOf(screen: Screen): Item? = when (screen) {
        is McqScreen -> course.item(screen.item)
        is TypingScreen -> screen.item?.let { course.item(it) }
        else -> null
    }

    private companion object {
        const val MAX_SCREEN_MILLIS = 60_000L
    }
}
