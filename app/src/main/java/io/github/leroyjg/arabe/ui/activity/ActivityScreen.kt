@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.activity

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.arabic.AnswerMatcher.Verdict
import io.github.leroyjg.arabe.audio.PhoneSpeech
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.badges.BadgeEvaluator
import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.AnalysisScreen
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.DialogueScreen
import io.github.leroyjg.arabe.content.Exercise
import io.github.leroyjg.arabe.content.Immersion
import io.github.leroyjg.arabe.content.InstructionStyle
import io.github.leroyjg.arabe.content.ListeningScreen
import io.github.leroyjg.arabe.content.PresentScreen
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.content.TipScreen
import io.github.leroyjg.arabe.content.TranscriptScreen
import io.github.leroyjg.arabe.content.TypingScreen
import io.github.leroyjg.arabe.content.isGraded
import io.github.leroyjg.arabe.content.needsHarakat
import io.github.leroyjg.arabe.data.DailyReviewStore
import io.github.leroyjg.arabe.data.ProgressRepository
import io.github.leroyjg.arabe.data.ReviewRepository
import io.github.leroyjg.arabe.data.SessionFacts
import io.github.leroyjg.arabe.data.Settings
import io.github.leroyjg.arabe.engine.PreparedAnalysis
import io.github.leroyjg.arabe.engine.PreparedBuild
import io.github.leroyjg.arabe.engine.PreparedFillGap
import io.github.leroyjg.arabe.engine.PreparedMatch
import io.github.leroyjg.arabe.engine.PreparedMcq
import io.github.leroyjg.arabe.engine.PreparedMemory
import io.github.leroyjg.arabe.engine.PreparedMulti
import io.github.leroyjg.arabe.engine.PreparedOrder
import io.github.leroyjg.arabe.engine.PreparedQuestion
import io.github.leroyjg.arabe.engine.PreparedSort
import io.github.leroyjg.arabe.engine.PreparedSpot
import io.github.leroyjg.arabe.engine.PreparedTable
import io.github.leroyjg.arabe.engine.PreparedTrueFalse
import io.github.leroyjg.arabe.engine.PreparedTyping
import io.github.leroyjg.arabe.engine.TestScoring
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.GradedKey
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewExercise
import io.github.leroyjg.arabe.review.ReviewMix
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.review.ReviewRules
import io.github.leroyjg.arabe.ui.AppIcons
import io.github.leroyjg.arabe.ui.CourseBadge
import io.github.leroyjg.arabe.ui.Figure
import io.github.leroyjg.arabe.ui.FigureRow
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.LouraFlag
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.LouraTrophy
import io.github.leroyjg.arabe.ui.OutlineButton
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.WithContent
import io.github.leroyjg.arabe.ui.report.ReportProblemDialog
import io.github.leroyjg.arabe.ui.review.COUNTS_FROM
import io.github.leroyjg.arabe.ui.review.DailyReview
import io.github.leroyjg.arabe.ui.review.VocabularyFilter
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

/** Types de séances de révision (route de navigation). */
object ReviewKind {
    const val VOCABULARY = "vocabulaire"
    const val GRAMMAR = "grammaire"
    const val CONJUGATION = "conjugaison"

    /** « Tout réviser » : les trois à la fois, mélangés. */
    const val ALL = "tout"

    /** Filtre (vocabulaire) ou point (grammaire) : ce qui reste à revoir aujourd'hui une fois le bloc du jour fini. */
    const val EXTRA = "suite"
}

/** Une leçon du parcours, écran par écran, à la Busuu. */
@Composable
fun ActivityScreen(activityId: String, onClose: () -> Unit, fromReview: Boolean = false) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithContent { ready ->
            val activity = ready.course.activity(activityId)
            if (activity == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.activity_not_found)) }
                return@WithContent
            }
            val container = LocalAppContainer.current
            val vm: PlayerViewModel = viewModel(key = "lecon-$activityId") {
                PlayerViewModel(ready.course, ready.index, activity.screens, SessionKind.Lesson(activity)) { r ->
                    val finishedAt = container.progress.record(
                        activityId = activity.id,
                        score = r.score,
                        firstTryCorrect = r.firstTryCorrect,
                        exerciseCount = r.exerciseCount,
                        xp = r.xp,
                        passed = r.passed,
                    )
                    container.review.afterActivity(ready.course, activity, r.itemResults, r.score)
                    // « Le bon réflexe » : une leçon ouverte depuis « Revoir la leçon » d'une révision, et terminée.
                    container.badges.afterSession(sessionFacts(SessionFacts.Kind.LESSON, finishedAt, r, goodReflex = fromReview && r.passed))
                }
            }
            // Dans un quiz noté, les voyelles sont toujours affichées : beaucoup de questions portent dessus.
            // Une activité de morphologie peut aussi le demander (`keepHarakat`) ; les écrans qui parlent d'une voyelle
            // la gardent un par un (voir ScreenBody).
            val prefs = LocalReadingPrefs.current
            val shown = if ((activity.file.type.isGraded || activity.file.keepHarakat) && prefs.hideHarakat) prefs.copy(hideHarakat = false) else prefs
            // Consignes par défaut en arabe selon le palier d'immersion du chapitre.
            val immersion = ready.course.chapter(activity.chapterId)?.file?.immersion ?: 0
            val instructionStyle = Immersion.styleFor(immersion)
            CompositionLocalProvider(
                LocalReadingPrefs provides shown,
                LocalInstructionStyle provides instructionStyle,
                LocalRulesInArabic provides Immersion.rulesInArabic(immersion),
                LocalWordsInArabic provides Immersion.wordsInArabic(immersion),
                LocalExplanationOnDemand provides Immersion.explanationOnDemand(immersion),
            ) {
                Player(vm, Playback(ready.course, container.audio), onClose)
            }
        }
    }
}

/**
 * Séance de révision. Vocabulaire : tout ce qui reste du bloc du jour, les autres mots du jour ([ReviewKind.EXTRA])
 * ou un filtre (maîtrise, favoris), toujours 12 minutes au plus. Grammaire : le bloc du jour (8 minutes au plus, en
 * révisions courtes), les autres points du jour ([ReviewKind.EXTRA]) ou un point choisi (révision complète).
 * Chaque réponse est enregistrée aussitôt : quitter en cours de route ne perd rien.
 */
@Composable
fun ReviewSessionScreen(kind: String, topicId: String?, filter: String?, onClose: () -> Unit, onOpenLesson: (String) -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithContent { ready ->
            val container = LocalAppContainer.current
            val cards by container.review.cards.collectAsStateWithLifecycle(initialValue = null)
            val saved by container.review.saved.collectAsStateWithLifecycle(initialValue = null)
            val all = cards
            val favorites = saved
            if (all == null || favorites == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithContent
            }
            val course = ready.course
            val review = container.review
            // La séance est composée une fois, à l'ouverture, et garde ses exercices même si l'écran tourne.
            val holder: ReviewPlanHolder = viewModel(key = "plan-$kind-$topicId-$filter") {
                ReviewPlanHolder { planReview(course, review, container.dailyReview, container.settings.current, kind, topicId, filter, all, favorites) }
            }
            if (holder.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithContent
            }
            val plan = holder.plan
            if (plan == null || plan.exercises.none { it.screen is Exercise }) {
                NothingToReview(onClose)
                return@WithContent
            }
            val sessionKind = plan.kind
            val exercises = plan.exercises
            val grammar = sessionKind is SessionKind.GrammarReview
            val vm: PlayerViewModel = viewModel(key = "revision-$kind-$topicId-$filter") {
                val cardOf = exercises.associate { it.screen.id to it.cardKey }
                PlayerViewModel(
                    course,
                    ready.index,
                    exercises.map { it.screen },
                    sessionKind,
                    onAnswered = { screen, missed, remark, _ ->
                        val key = cardOf[screen.id]
                        if (key != null && grammar) {
                            holder.grader.answer(key, missed)?.let { grade -> review.afterReview(listOf(GradedKey(key, CardKind.GRAMMAR, grade))) }
                        } else if (key != null) {
                            review.afterReview(listOf(GradedKey(key, CardKind.ITEM, ReviewRules.itemGrade(missed = missed, remark = remark))))
                        }
                    },
                    // Une séance de mots peut durer douze minutes : un mot raté revient sans attendre la fin, et l'arrêter en route compte.
                    retryAfter = if (grammar) null else ReviewMix.RETRY_AFTER,
                    countsFrom = if (grammar) null else COUNTS_FROM,
                ) { r ->
                    val topics = (sessionKind as? SessionKind.GrammarReview)?.topics.orEmpty()
                    val finishedAt = container.progress.record(
                        activityId = ProgressRepository.REVIEW_PREFIX + when {
                            topics.size == 1 -> topics[0].id
                            grammar -> ReviewKind.GRAMMAR
                            else -> ReviewKind.VOCABULARY
                        },
                        score = r.score,
                        firstTryCorrect = r.firstTryCorrect,
                        exerciseCount = r.exerciseCount,
                        xp = r.xp,
                        passed = true,
                    )
                    container.badges.afterSession(
                        sessionFacts(if (grammar) SessionFacts.Kind.GRAMMAR else SessionFacts.Kind.VOCABULARY, finishedAt, r),
                    )
                }
            }
            // Chaque exercice suit le palier d'immersion de son chapitre : celui où le mot est présenté, ou celui de
            // la leçon du point de grammaire (une séance mélange plusieurs chapitres).
            val levels = remember(exercises) {
                exercises.associate { ex ->
                    ex.screen.id to if (grammar) immersionOfTopic(course, ex.cardKey) else Immersion.levelOfItem(course, ex.cardKey)
                }
            }
            val immersionOf: (Screen) -> Int = { screen -> levels[screen.id] ?: Immersion.MIN }
            // Une leçon qui garde ses voyelles les garde aussi en révision.
            val vowelled = remember(exercises) { exercises.filter { course.activity(it.cardKey)?.file?.keepHarakat == true }.map { it.screen.id }.toSet() }
            CompositionLocalProvider(
                LocalInstructionStyle provides Immersion.styleFor(Immersion.MIN),
                LocalRulesInArabic provides Immersion.rulesInArabic(Immersion.MIN),
                LocalWordsInArabic provides Immersion.wordsInArabic(Immersion.MIN),
                LocalExplanationOnDemand provides Immersion.explanationOnDemand(Immersion.MIN),
            ) {
                Player(
                    vm,
                    Playback(course, container.audio),
                    onClose,
                    immersionOf,
                    keepHarakat = { it.id in vowelled },
                    quitMessage = R.string.quit_message_review,
                    grammarOutcomes = holder.grader.outcomes,
                    onOpenLesson = onOpenLesson,
                )
            }
        }
    }
}

/** Ce qu'une séance terminée apporte aux badges : écriture, analyse, types d'exercices, enchaînement. */
internal fun sessionFacts(kind: SessionFacts.Kind, finishedAt: Long, r: ActivityResult, goodReflex: Boolean = false): SessionFacts {
    val correct = r.correctScreens
    val typing = correct.count { it is TypingScreen }
    return SessionFacts(
        kind = kind,
        finishedAt = finishedAt,
        bestCombo = r.bestCombo,
        typingCorrect = typing,
        analysisCorrect = correct.filterIsInstance<AnalysisScreen>().map { it.id },
        typesCorrect = correct.mapNotNull { BadgeEvaluator.exerciseType(it) }.toSet(),
        // « Sur le bout des doigts » : une révision de vocabulaire d'au moins 10 mots, tous écrits, tous justes.
        allTyping = kind == SessionFacts.Kind.VOCABULARY && r.exerciseCount >= ALL_TYPING_WORDS && typing == r.exerciseCount,
        goodReflex = goodReflex,
    )
}

private const val ALL_TYPING_WORDS = 10

/** Un point de grammaire de la séance : révision complète ou courte, note qu'il avait avant, exercices à faire. */
class GrammarPlan(val topic: Activity, val full: Boolean, val previous: Grade?, val expected: Int)

/** Un point révisé : réussi ou non, et faut-il revoir sa leçon (raté deux fois de suite, la seconde avec la règle). */
data class GrammarOutcome(val topic: Activity, val ok: Boolean, val openLesson: Boolean)

/** Une séance de révision composée : ce qu'elle joue, ses écrans, et ses points de grammaire. */
class ReviewPlan(val kind: SessionKind, val exercises: List<ReviewExercise>, val grammar: List<GrammarPlan> = emptyList())

/** Le palier d'immersion de la leçon d'un point de grammaire. */
internal fun immersionOfTopic(course: Course, topicId: String): Int =
    course.activity(topicId)?.let { course.chapter(it.chapterId)?.file?.immersion } ?: Immersion.MIN

/** Compose la séance une fois, à l'ouverture, en arrière-plan (l'écran ne se fige jamais) ; elle survit à la rotation de l'écran. */
class ReviewPlanHolder(compose: () -> ReviewPlan?) : ViewModel() {
    var loading by mutableStateOf(true)
        private set

    /** Null : il n'y a rien à réviser. */
    var plan by mutableStateOf<ReviewPlan?>(null)
        private set
    var grader = GrammarGrader(emptyList())
        private set

    init {
        viewModelScope.launch {
            plan = withContext(Dispatchers.Default) { compose() }
            grader = GrammarGrader(plan?.grammar.orEmpty())
            loading = false
        }
    }
}

/** Note les points de grammaire d'une séance au fil des réponses. */
class GrammarGrader(private val plans: List<GrammarPlan>) {
    private val answered = mutableMapOf<String, Int>()
    private val correct = mutableMapOf<String, Int>()

    /** Les points déjà notés, dans l'ordre. */
    val outcomes = mutableStateListOf<GrammarOutcome>()

    /** Compte une réponse sur le point [topicId] ; rend sa note quand tous ses exercices sont faits. */
    fun answer(topicId: String, missed: Boolean): Grade? {
        val p = plans.firstOrNull { it.topic.id == topicId } ?: return null
        val n = (answered[topicId] ?: 0) + 1
        answered[topicId] = n
        if (!missed) correct[topicId] = (correct[topicId] ?: 0) + 1
        if (n != p.expected) return null
        val ok = correct[topicId] ?: 0
        val grade = if (p.full) ReviewRules.gradeForScore(ok.toDouble() / p.expected) else ReviewRules.gradeForShort(ok, p.expected)
        outcomes += GrammarOutcome(p.topic, ok = grade != Grade.AGAIN, openLesson = grade == Grade.AGAIN && p.previous == Grade.AGAIN)
        return grade
    }
}

/** Les points de grammaire du jour pas encore faits ([extra] : les autres points dus) ; null s'il n'y en a pas. */
internal fun grammarOfTheDay(course: Course, review: ReviewRepository, daily: DailyReviewStore, all: List<ReviewCard>, extra: Boolean): ReviewPlan? {
    val scheduler = review.scheduler
    val planner = ReviewPlanner(course, scheduler)
    val today = review.today()
    val block = DailyReview.grammarBlock(daily, planner, all, today).toSet()
    val cards = planner.grammarCards(all)
        .filter { scheduler.isDue(it, today) && (it.key in block) != extra }
        .sortedBy { scheduler.retrievability(it, today) }
    val topics = cards.mapNotNull { card -> course.activity(card.key)?.let { it to (scheduler.mastery(card, today) == Mastery.WEAK) } }
    if (topics.isEmpty()) return null
    val previous = cards.associate { it.key to it.lastGrade }
    val exercises = planner.grammarDailySession(topics)
    val plans = topics.map { (topic, full) ->
        GrammarPlan(topic, full, previous[topic.id], exercises.count { it.cardKey == topic.id && it.screen is Exercise })
    }
    return ReviewPlan(SessionKind.GrammarReview(topics.map { it.first }), exercises, plans)
}

private fun planReview(
    course: Course,
    review: ReviewRepository,
    daily: DailyReviewStore,
    settings: Settings,
    kind: String,
    topicId: String?,
    filter: String?,
    all: List<ReviewCard>,
    favorites: Set<String>,
): ReviewPlan? {
    val scheduler = review.scheduler
    val planner = ReviewPlanner(course, scheduler)
    val today = review.today()
    if (kind == ReviewKind.GRAMMAR) {
        if (topicId == null || topicId == ReviewKind.EXTRA) return grammarOfTheDay(course, review, daily, all, extra = topicId != null)
        // Un point choisi : la révision complète, avec le rappel de la règle s'il est fragile.
        val topic = course.activity(topicId) ?: return null
        val card = planner.grammarCards(all).firstOrNull { it.key == topic.id }
        val exercises = planner.grammarSession(topic, withReminder = card == null || scheduler.mastery(card, today) == Mastery.WEAK)
        val plan = GrammarPlan(topic, full = true, previous = card?.lastGrade, expected = exercises.count { it.screen is Exercise })
        return ReviewPlan(SessionKind.GrammarReview(listOf(topic)), exercises, listOf(plan))
    }
    val itemCards = planner.itemCards(all)
    val wanted = VocabularyFilter.mastery(filter)
    val chosen = when {
        filter == VocabularyFilter.SAVED -> {
            val byKey = itemCards.associateBy { it.key }
            favorites.filter { course.item(it)?.review == true }
                .map { byKey[it] ?: scheduler.create(it, CardKind.ITEM, Grade.GOOD, today) }
        }
        wanted != null -> itemCards.filter { scheduler.mastery(it, today) == wanted }
        else -> {
            // Le bloc du jour, ou les autres mots à revoir aujourd'hui.
            val block = DailyReview.vocabularyBlock(daily, planner, all, today, settings.typingInReview).toSet()
            val extra = filter == ReviewKind.EXTRA
            itemCards.filter { scheduler.isDue(it, today) && (it.key in block) != extra }
        }
    }
    if (chosen.isEmpty()) return null
    return ReviewPlan(SessionKind.VocabularyReview, planner.vocabularySession(chosen, today, settings.typingInReview))
}

@Composable
internal fun NothingToReview(onClose: () -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        CourseBadge("medine-t1", size = 88.dp)
        Text(stringResource(R.string.review_nothing), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        LouraButton(stringResource(R.string.back), onClick = onClose, small = true)
    }
}

/**
 * Le lecteur commun aux leçons et aux révisions. [immersionOf] donne, écran par écran, le palier d'immersion à
 * appliquer (séance de vocabulaire : celui du chapitre de chaque mot) ; sans lui, les réglages fournis par
 * l'appelant valent pour toute la séance.
 */
@Composable
internal fun Player(
    vm: PlayerViewModel,
    playback: Playback,
    onClose: () -> Unit,
    immersionOf: ((Screen) -> Int)? = null,
    /** Les écrans qui montrent toujours les voyelles, même si l'élève a choisi de les masquer. */
    keepHarakat: (Screen) -> Boolean = { false },
    /** Message de la fenêtre « Quitter ? ». */
    quitMessage: Int = R.string.quit_message,
    /** Révision de grammaire : les points notés, montrés à la fin. */
    grammarOutcomes: List<GrammarOutcome> = emptyList(),
    /** Ouvre la leçon d'un point de grammaire (lien « Revoir la leçon » de la fin d'une révision). */
    onOpenLesson: ((String) -> Unit)? = null,
    /** Fin d'un entraînement de conjugaison : ce qu'il faut retenir des exercices ratés (texte balisé). */
    corrections: (ActivityResult) -> List<String> = { emptyList() },
) {
    val audio = playback.audio
    // Le mot d'un écran ne déborde jamais sur l'écran suivant (ni sur le parcours, quand on quitte).
    DisposableEffect(vm.turn) { onDispose { audio.stop() } }

    val result = vm.result
    if (result != null) {
        // L'examen final d'un cours bonus (hors des tomes) « valide le cours », pas « le tome ».
        val bonus = (result.kind as? SessionKind.Lesson)?.activity?.chapterId
            ?.let { id -> playback.course.chapter(id) }
            ?.let { chapter -> playback.course.levelOf(chapter).file.bonus } == true
        EndScreen(result, bonus, onContinue = onClose, onRetry = { vm.restart() }, grammarOutcomes = grammarOutcomes, onOpenLesson = onOpenLesson, corrections = corrections(result))
        return
    }
    // Temps d'étude : compté en silence tant que la séance est à l'écran (pas l'écran de fin).
    val studyTouches = rememberStudyTimer(vm.kind, vm.screen)

    var confirmQuit by rememberSaveable { mutableStateOf(false) }
    // Écran signalé (« » si aucun écran n'est en cours) ; null : la fenêtre « Signaler un problème » est fermée.
    var reportScreen by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler { confirmQuit = true }
    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text(stringResource(R.string.quit_title)) },
            text = { Text(stringResource(quitMessage)) },
            confirmButton = {
                QuietButton(onClick = {
                    confirmQuit = false
                    vm.leave()
                    onClose()
                }) { Text(stringResource(R.string.quit_confirm)) }
            },
            dismissButton = { QuietButton(onClick = { confirmQuit = false }) { Text(stringResource(R.string.quit_cancel)) } },
        )
    }

    val level = vm.screen?.let { screen -> immersionOf?.invoke(screen) }
    val prefs = LocalReadingPrefs.current
    val shown = if (prefs.hideHarakat && vm.screen?.let(keepHarakat) == true) prefs.copy(hideHarakat = false) else prefs
    CompositionLocalProvider(LocalReadingPrefs provides shown) {
        ImmersionLocals(level) {
            PlayerLayout(
                vm,
                playback,
                modifier = studyTouches,
                onClose = { confirmQuit = true },
                onReport = { reportScreen = vm.screen?.id ?: "" },
            )
        }
    }
    NoVoiceWarning(audio.speechStatus)
    reportScreen?.let { id ->
        ReportProblemDialog(screenId = id.ifEmpty { null }, onDismiss = { reportScreen = null })
    }
}

/** L'écran d'une séance : la barre du haut, l'exercice (qui défile), puis les boutons et le clavier. */
@Composable
private fun PlayerLayout(vm: PlayerViewModel, playback: Playback, modifier: Modifier, onClose: () -> Unit, onReport: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Petit téléphone : des touches un peu moins hautes laissent la place à la question et à la réponse.
        val keyHeight = when {
            maxHeight < 800.dp -> 42.dp
            maxHeight < 860.dp -> 46.dp
            else -> 50.dp
        }
        // Le haut et les côtés ici ; le bas est géré par la zone des boutons (clavier compris).
        Column(Modifier.fillMaxSize().then(modifier).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
            PlayerTopBar(progress = vm.progress, combo = vm.combo, onClose = onClose, onReport = onReport)
            key(vm.turn) {
                Column(
                    Modifier.weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    if (vm.isRetry) {
                        Text(
                            stringResource(R.string.retry_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = AppTheme.colors.remark,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    ScreenBody(vm, playback)
                    Spacer(Modifier.height(24.dp))
                }
            }
            BottomArea(vm, playback, keyHeight)
        }
    }
}

/** Applique un palier d'immersion à son contenu ([level] nul : on garde ceux qui sont déjà en place). */
@Composable
private fun ImmersionLocals(level: Int?, content: @Composable () -> Unit) {
    if (level == null) {
        content()
        return
    }
    CompositionLocalProvider(
        LocalInstructionStyle provides Immersion.styleFor(level),
        LocalRulesInArabic provides Immersion.rulesInArabic(level),
        LocalWordsInArabic provides Immersion.wordsInArabic(level),
        LocalExplanationOnDemand provides Immersion.explanationOnDemand(level),
        content = content,
    )
}

@Composable
private fun PlayerTopBar(progress: Float, combo: Int, onClose: () -> Unit, onReport: () -> Unit) {
    val animated by animateFloatAsState(progress, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow), label = "avancement")
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close)) }
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier.weight(1f).height(12.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        ComboSlot(combo)
        // Signaler un problème sur cet écran (l'e-mail indiquera lequel).
        IconButton(onClick = onReport) {
            Icon(AppIcons.Flag, contentDescription = stringResource(R.string.report_title), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Place de la série à droite de la barre (fonction à part : hors de la portée de la ligne). */
@Composable
private fun ComboSlot(combo: Int) {
    Box(Modifier.width(64.dp), contentAlignment = Alignment.Center) {
        AnimatedVisibility(visible = combo >= 2, enter = scaleIn(spring(dampingRatio = 0.4f)) + fadeIn(), exit = scaleOut() + fadeOut()) {
            ComboBadge(combo)
        }
    }
}

/** Série de bonnes réponses d'affilée (à partir de 2). */
@Composable
private fun ComboBadge(combo: Int) {
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(combo) {
        pulse.snapTo(1.25f)
        pulse.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMediumLow))
    }
    Row(Modifier.scale(pulse.value).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        LouraIcon(LouraIcon.FLAME, size = 20.dp)
        Text("$combo", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun ScreenBody(vm: PlayerViewModel, playback: Playback) {
    val screen = vm.screen ?: return
    // Un écran dont la réponse dépend des voyelles les garde, même si l'élève a choisi de les masquer.
    val prefs = LocalReadingPrefs.current
    val shown = if (prefs.hideHarakat && screen.needsHarakat()) prefs.copy(hideHarakat = false) else prefs
    CompositionLocalProvider(LocalReadingPrefs provides shown) { ScreenBodyContent(vm, playback, screen) }
}

@Composable
private fun ScreenBodyContent(vm: PlayerViewModel, playback: Playback, screen: Screen) {
    when (val p = vm.prepared) {
        is PreparedMcq -> McqContent(p, vm, playback)
        is PreparedMatch -> MatchContent(p, vm, playback)
        is PreparedFillGap -> FillGapContent(p, vm, playback)
        is PreparedOrder -> OrderContent(p, vm, playback)
        is PreparedTyping -> TypingContent(p, vm, playback)
        is PreparedTable -> FillTableContent(p, vm, playback)
        is PreparedAnalysis -> AnalysisContent(p, vm, playback)
        is PreparedTrueFalse -> TrueFalseContent(p, vm, playback)
        is PreparedQuestion -> QuestionContent(p, vm, playback)
        is PreparedMulti -> MultiContent(p, vm, playback)
        is PreparedSort -> SortContent(p, vm, playback)
        is PreparedSpot -> SpotContent(p, vm, playback)
        is PreparedBuild -> BuildContent(p, vm, playback)
        is PreparedMemory -> MemoryContent(p, vm, playback)
        null -> when (screen) {
            is PresentScreen -> playback.course.item(screen.item)?.let { item ->
                val container = LocalAppContainer.current
                val saved by container.review.saved.collectAsStateWithLifecycle(initialValue = emptySet())
                PresentContent(
                    item = item,
                    playback = playback,
                    turn = vm.turn,
                    saved = item.id in saved,
                    onToggleSaved = { container.review.setSaved(item.id, item.id !in saved) },
                )
            }
            is TipScreen -> TipContent(screen, playback)
            is DialogueScreen -> DialogueContent(screen, playback)
            is ListeningScreen -> ListeningContent(screen, playback)
            is TranscriptScreen -> TranscriptContent(screen, playback)
            else -> Unit
        }
    }
}

@Composable
private fun BottomArea(vm: PlayerViewModel, playback: Playback, keyHeight: Dp) {
    val feedback = vm.feedback
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    LaunchedEffect(feedback) {
        if (feedback == null) return@LaunchedEffect
        if (feedback.verdict == Verdict.WRONG) {
            sounds.play(SoundEffects.Effect.WRONG)
            haptics.error()
        } else {
            sounds.play(SoundEffects.Effect.CORRECT)
            haptics.success()
        }
        // La correction ne se lit jamais toute seule : on l'écoute en touchant son haut-parleur (choix de l'utilisateur).
    }
    Box(Modifier.fillMaxWidth().imePadding()) {
        if (feedback == null) {
            val exercise = vm.prepared != null
            // Les jeux qui se corrigent au fil des gestes n'ont pas de bouton « Vérifier ».
            val selfChecking = vm.prepared is PreparedMatch || vm.prepared is PreparedSort || vm.prepared is PreparedMemory || vm.prepared is PreparedAnalysis
            val typing = vm.prepared as? PreparedTyping
            val table = vm.prepared as? PreparedTable
            if (typing != null) {
                // Écrire : le bouton, puis le clavier arabe intégré (qui gère le bas de l'écran).
                Column(Modifier.fillMaxWidth()) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                        LouraButton(stringResource(R.string.check), onClick = { vm.check() }, modifier = Modifier.fillMaxWidth(), enabled = vm.canCheck)
                    }
                    ArabicKeyboard(
                        text = { vm.typed },
                        onTextChange = { vm.typed = it },
                        punctuation = typing.answers.any { a -> a.trim().any { it == ' ' || it in "،؟!.:«»؛" } },
                        harakatRequired = typing.screen.harakat,
                        keyHeight = keyHeight,
                    )
                }
            } else if (table != null) {
                // Tableau à remplir : le bouton, puis le clavier arabe qui écrit dans la case active. Tant qu'il reste
                // une autre case vide, le bouton y mène ; il ne peut donc pas se trouver caché sous le clavier.
                Column(Modifier.fillMaxWidth()) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                        val next = vm.nextEmptyCell
                        LouraButton(
                            text = stringResource(if (next != null) R.string.table_next_cell else R.string.check),
                            onClick = { if (next != null) vm.tableFocus = next else vm.check() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = next != null || vm.canCheck,
                        )
                    }
                    ArabicKeyboard(
                        text = { vm.tableInputs.getOrElse(vm.tableFocus) { "" } },
                        onTextChange = { value -> if (vm.tableFocus in vm.tableInputs.indices) vm.tableInputs[vm.tableFocus] = value },
                        punctuation = false,
                        harakatRequired = table.screen.harakat,
                        keyHeight = keyHeight,
                    )
                }
            } else if (!selfChecking) {
                Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    LouraButton(
                        text = stringResource(if (exercise) R.string.check else R.string.continue_),
                        onClick = { if (exercise) vm.check() else vm.next() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !exercise || vm.canCheck,
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = feedback != null,
            enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
        ) {
            feedback?.let { FeedbackPanel(it, vm.turn, playback, onContinue = { vm.next() }) }
        }
    }
}

@Composable
private fun FeedbackPanel(feedback: Feedback, turn: Int, playback: Playback, onContinue: () -> Unit) {
    val colors = AppTheme.colors
    val (accent, background) = when (feedback.verdict) {
        Verdict.CORRECT -> colors.correct to colors.correctContainer
        Verdict.CORRECT_WITH_REMARK -> colors.remark to colors.remarkContainer
        Verdict.WRONG -> colors.wrong to colors.wrongContainer
    }
    // Le titre et les petits mots du panneau ; le rond et le bouton gardent la couleur.
    val ink = colors.text(accent)
    val praise = stringArrayResource(R.array.praise)
    // L'élève a écrit un autre mot, juste aussi : on le lui dit, puis on montre celui qu'on travaille.
    val otherWord = AnswerMatcher.Remark.OTHER_WORD in feedback.remarks
    val title = when {
        otherWord -> stringResource(R.string.feedback_other_word)
        feedback.matchMistakes > 0 -> pluralStringResource(R.plurals.feedback_match_mistakes, feedback.matchMistakes, feedback.matchMistakes)
        feedback.stepMistakes > 0 -> pluralStringResource(R.plurals.feedback_step_mistakes, feedback.stepMistakes, feedback.stepMistakes)
        feedback.verdict == Verdict.CORRECT -> praise[turn.mod(praise.size)]
        feedback.verdict == Verdict.CORRECT_WITH_REMARK -> stringResource(R.string.feedback_remark)
        else -> stringResource(R.string.feedback_wrong)
    }
    val iconScale = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) { iconScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)) }
    Column(
        Modifier.fillMaxWidth()
            .background(background, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Une longue explication défile à l'intérieur du panneau : le bouton reste toujours à l'écran.
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).scale(iconScale.value).background(accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (feedback.verdict == Verdict.WRONG) Icons.Filled.Close else Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, color = ink, modifier = Modifier.weight(1f))
            }
            if (feedback.combo == 3 || (feedback.combo >= 5 && feedback.combo % 5 == 0)) {
                Text(
                    stringResource(R.string.feedback_combo, feedback.combo),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text(MaterialTheme.colorScheme.secondary),
                )
            }
            feedback.remarks.forEach { RichText(stringResource(it.label()), color = ink, style = MaterialTheme.typography.bodyMedium) }
            feedback.trueFalseAnswer?.let {
                Text(stringResource(if (it) R.string.feedback_it_was_true else R.string.feedback_it_was_false), style = MaterialTheme.typography.bodyMedium)
            }
            if (feedback.answerAr != null || feedback.answerFr != null) {
                if (feedback.verdict != Verdict.CORRECT) {
                    Text(
                        stringResource(if (otherWord) R.string.feedback_word_asked else R.string.feedback_answer),
                        style = MaterialTheme.typography.labelLarge,
                        color = ink,
                    )
                }
                feedback.answerAr?.let { ar ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        feedback.sound?.let { s -> ListenButtons(playback, s, size = 38.dp, words = s.isWords(feedback.answerFr)) }
                        Spacer(Modifier.width(10.dp))
                        ArabicText(ar, size = 26.sp, textAlign = TextAlign.Start, modifier = Modifier.weight(1f, fill = false))
                    }
                }
                feedback.answerFr?.let { RichText(it, style = MaterialTheme.typography.bodyLarge) }
            }
            // L'explication parle souvent des signes eux-mêmes : on les montre toujours.
            // Au palier 7, la réponse juste (en arabe) passe d'abord ; l'explication française s'ouvre sur un appui.
            feedback.explain?.let { explain ->
                var whyOpen by remember(feedback) { mutableStateOf(false) }
                if (!LocalExplanationOnDemand.current || whyOpen) {
                    RichText(explain, style = MaterialTheme.typography.bodyMedium, keepHarakat = true)
                } else {
                    QuietButton(onClick = { whyOpen = true }) { Text(stringResource(R.string.feedback_why), color = ink) }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        LouraButton(
            stringResource(R.string.continue_),
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth(),
            color = accent,
            onColor = Color.White,
        )
    }
}

@Composable
private fun EndScreen(
    result: ActivityResult,
    bonus: Boolean,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
    grammarOutcomes: List<GrammarOutcome> = emptyList(),
    onOpenLesson: ((String) -> Unit)? = null,
    corrections: List<String> = emptyList(),
) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val failedQuiz = (result.isQuiz || result.isGraded) && !result.passed
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    LaunchedEffect(Unit) {
        if (!failedQuiz) {
            sounds.play(SoundEffects.Effect.COMPLETE)
            haptics.success()
        }
    }
    val trophyScale = remember { Animatable(0f) }
    LaunchedEffect(Unit) { trophyScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow)) }
    val title = when {
        result.kind is SessionKind.FullReview -> R.string.end_full_review_title
        result.kind !is SessionKind.Lesson -> R.string.end_review_title
        result.isExam -> if (result.passed) R.string.end_exam_passed else R.string.end_exam_failed
        result.isGraded -> if (result.passed) R.string.end_test_passed else R.string.end_test_failed
        !result.isQuiz -> R.string.end_title
        result.passed -> R.string.end_quiz_passed
        else -> R.string.end_quiz_failed
    }
    val encouragement = when {
        failedQuiz && result.isGraded -> R.string.end_test_failed_hint
        failedQuiz && result.score >= 0.5 -> R.string.end_quiz_failed_hint_close
        failedQuiz -> R.string.end_quiz_failed_hint
        result.isGraded -> R.string.end_test_passed_hint
        result.score >= 0.9 -> R.string.end_great
        result.score >= 0.7 -> R.string.end_good
        else -> R.string.end_keep_going
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            val trophy = Modifier.scale(trophyScale.value)
            if (failedQuiz) LouraFlag(trophy, size = 128.dp) else LouraTrophy(trophy, size = 136.dp)
            Text(
                stringResource(title),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.text(if (failedQuiz) colors.wrong else colors.correct),
                textAlign = TextAlign.Center,
            )
            Text(stringResource(encouragement), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            // Immersion : de temps en temps (une fois sur quatre), un mot d'encouragement en arabe, jamais après un échec.
            val inImmersion = LocalInstructionStyle.current != InstructionStyle.FRENCH
            val praiseAr = remember(result) {
                if (!failedQuiz && inImmersion && Random.nextInt(4) == 0) {
                    listOf(R.string.praise_ar_1, R.string.praise_ar_2, R.string.praise_ar_3).random()
                } else {
                    null
                }
            }
            if (praiseAr != null) {
                ArabicText(stringResource(praiseAr), size = 28.sp, color = colors.text(colors.correct), keepHarakat = true)
            }
            if (result.exerciseCount > 0) {
                val score = if (result.isGraded) stringResource(R.string.end_mark_value, TestScoring.format(result.mark)) else "${(result.score * 100).toInt()}\u00A0%"
                val detail = stringResource(if (result.isGraded) R.string.end_test_score else R.string.end_score, result.firstTryCorrect, result.exerciseCount)
                val row = pluralStringResource(R.plurals.end_row, result.bestCombo)
                Surface(shape = RoundedCornerShape(22.dp), color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
                    FigureRow(
                        Modifier.padding(vertical = 14.dp),
                        { Figure(score, detail, it) },
                        { Figure("${result.bestCombo}", row, it, icon = LouraIcon.FLAME) },
                    )
                }
            }
            if (result.isExam && result.passed) {
                Text(stringResource(if (bonus) R.string.end_exam_done_bonus else R.string.end_exam_done), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            }
            // « Tout réviser » : une longue séance ne montre à la fin que ce qui a été raté.
            val full = result.kind is SessionKind.FullReview
            val points = if (full) grammarOutcomes.filter { !it.ok } else grammarOutcomes
            if (full && (result.items.isNotEmpty() || points.isNotEmpty() || corrections.isNotEmpty())) {
                Text(stringResource(R.string.end_conjugation_missed), style = MaterialTheme.typography.titleMedium)
            }
            if (result.items.isNotEmpty()) {
                if (!full) {
                    Text(
                        stringResource(if (result.kind is SessionKind.VocabularyReview) R.string.end_words_reviewed else R.string.end_words),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    result.items.forEach { item ->
                        Surface(shape = RoundedCornerShape(12.dp), color = scheme.surfaceVariant) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                ArabicText(item.ar, size = 22.sp)
                                RichText(item.fr, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            if (points.isNotEmpty()) GrammarSummary(points, onOpenLesson, titled = !full)
            if (corrections.isNotEmpty()) CorrectionsSummary(corrections, titled = !full)
            Spacer(Modifier.height(8.dp))
            if (failedQuiz) {
                LouraButton(
                    stringResource(if (result.isGraded) R.string.end_retry_test else R.string.end_retry_quiz),
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlineButton(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
                    Text(stringResource(R.string.continue_))
                }
            } else {
                LouraButton(stringResource(R.string.continue_), onClick = onContinue, modifier = Modifier.fillMaxWidth())
            }
        }
        if (!failedQuiz) {
            Confetti(
                colors = listOf(scheme.primary, colors.gold, colors.dialogue, colors.grammar, colors.correct, scheme.secondary),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Fin d'une révision de grammaire : chaque point, réussi ou non, et sa leçon à revoir s'il a été raté deux fois. */
@Composable
private fun GrammarSummary(outcomes: List<GrammarOutcome>, onOpenLesson: ((String) -> Unit)?, titled: Boolean) {
    val colors = AppTheme.colors
    if (titled) Text(stringResource(R.string.end_grammar_points), style = MaterialTheme.typography.titleMedium)
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            outcomes.forEach { outcome ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        if (outcome.ok) Icons.Filled.Check else Icons.Filled.Close,
                        contentDescription = null,
                        tint = if (outcome.ok) colors.correct else colors.wrong,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        RichText(outcome.topic.file.title, style = MaterialTheme.typography.bodyLarge, keepHarakat = true)
                        if (outcome.openLesson && onOpenLesson != null) {
                            Text(
                                stringResource(R.string.end_open_lesson),
                                style = MaterialTheme.typography.labelLarge,
                                color = AppTheme.colors.accent,
                                modifier = Modifier.padding(top = 2.dp).clickable { onOpenLesson(outcome.topic.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Fin d'un entraînement de conjugaison : les formes ratées, avec la bonne réponse. */
@Composable
private fun CorrectionsSummary(corrections: List<String>, titled: Boolean) {
    if (titled) Text(stringResource(R.string.end_conjugation_missed), style = MaterialTheme.typography.titleMedium)
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            corrections.forEach { RichText(it, style = MaterialTheme.typography.bodyLarge, keepHarakat = true) }
        }
    }
}

/** L'avertissement « aucune voix arabe » n'est montré qu'une fois par lancement de l'app, pas à chaque activité. */
private object NoVoiceWarningState {
    var shown = false
}

@Composable
private fun NoVoiceWarning(status: PhoneSpeech.Status) {
    var dismissed by rememberSaveable { mutableStateOf(NoVoiceWarningState.shown) }
    if (status == PhoneSpeech.Status.NO_ARABIC_VOICE && !dismissed) {
        val close = {
            dismissed = true
            NoVoiceWarningState.shown = true
        }
        AlertDialog(
            onDismissRequest = close,
            text = { Text(stringResource(R.string.no_arabic_voice)) },
            confirmButton = { QuietButton(onClick = close) { Text(stringResource(android.R.string.ok)) } },
        )
    }
}
