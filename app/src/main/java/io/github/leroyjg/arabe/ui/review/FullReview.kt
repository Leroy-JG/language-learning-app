@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.leroyjg.arabe.ui.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.leroyjg.arabe.AppContainer
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.conjugation.ConjugationTexts
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Immersion
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.data.ProgressRepository
import io.github.leroyjg.arabe.data.SessionFacts
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.GradedKey
import io.github.leroyjg.arabe.review.ReviewExercise
import io.github.leroyjg.arabe.review.ReviewMix
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.review.ReviewRules
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.WithContent
import io.github.leroyjg.arabe.ui.activity.ActivityResult
import io.github.leroyjg.arabe.ui.activity.GrammarGrader
import io.github.leroyjg.arabe.ui.activity.NothingToReview
import io.github.leroyjg.arabe.ui.activity.Playback
import io.github.leroyjg.arabe.ui.activity.Player
import io.github.leroyjg.arabe.ui.activity.PlayerViewModel
import io.github.leroyjg.arabe.ui.activity.ReviewKind
import io.github.leroyjg.arabe.ui.activity.ReviewPlan
import io.github.leroyjg.arabe.ui.activity.SessionKind
import io.github.leroyjg.arabe.ui.activity.grammarOfTheDay
import io.github.leroyjg.arabe.ui.activity.immersionOfTopic
import io.github.leroyjg.arabe.ui.activity.sessionFacts
import io.github.leroyjg.arabe.ui.conjugation.AppConjugationTexts
import io.github.leroyjg.arabe.ui.conjugation.ConjugationSession
import io.github.leroyjg.arabe.ui.conjugation.conjugationDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/*
 * « Tout réviser » (demande de l'utilisateur, 23 décembre) : ce qui reste des trois blocs du jour (vocabulaire, grammaire,
 * conjugaison) en une seule séance, questions mélangées. Chaque réponse est notée dans la répétition espacée de son module,
 * exactement comme dans les séances séparées.
 */

/** Un module du jour : son nom, où il en est, et comment on compte ce qui reste. */
internal class DayPart(val name: Int, val daily: DailyProgress, val count: Int)

/** Les modules où il reste quelque chose aujourd'hui, dans l'ordre des onglets. */
internal fun dayParts(vocabulary: DailyProgress, grammar: DailyProgress, conjugation: DailyProgress?): List<DayPart> = listOfNotNull(
    DayPart(R.string.review_vocabulary, vocabulary, R.plurals.review_all_words),
    DayPart(R.string.review_grammar, grammar, R.plurals.review_all_points),
    conjugation?.let { DayPart(R.string.review_conjugation, it, R.plurals.review_all_forms) },
).filter { it.daily.remaining > 0 }

/** Le temps que prennent ces modules, en minutes. */
internal fun dayMinutes(parts: List<DayPart>): Int = DailyProgress.minutesOf(parts.sumOf { it.daily.seconds })

/** Ce qui reste aujourd'hui, une ligne par module. */
@Composable
internal fun DayTable(parts: List<DayPart>) {
    val scheme = MaterialTheme.colorScheme
    Column {
        parts.forEachIndexed { i, part ->
            if (i > 0) HorizontalDivider(color = scheme.outlineVariant)
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(part.name), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).alignByBaseline())
                Text(
                    pluralStringResource(part.count, part.daily.remaining, part.daily.remaining),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
    }
}

/** La fiche qui monte du bas avant la séance : ce qu'on va réviser et le temps que cela prend. */
@Composable
internal fun FullReviewSheet(vocabulary: DailyProgress, grammar: DailyProgress, conjugation: DailyProgress?, onDismiss: () -> Unit, onStart: () -> Unit) {
    val parts = dayParts(vocabulary, grammar, conjugation)
    val minutes = dayMinutes(parts)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.review_all_title), style = MaterialTheme.typography.headlineSmall)
                Text(
                    pluralStringResource(if (parts.size > 1) R.plurals.review_all_mixed else R.plurals.review_daily_minutes, minutes, minutes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DayTable(parts)
            LouraButton(stringResource(R.string.review_all_start), onClick = onStart, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** La séance composée : ses écrans mêlés, et ce qui note chaque réponse dans son module. */
class FullReviewPlan(
    private val vocabulary: List<ReviewExercise>,
    private val grammar: ReviewPlan?,
    private val conjugation: ConjugationSession?,
) {
    private val cardOf = (vocabulary + grammar?.exercises.orEmpty()).associate { it.screen.id to it.cardKey }

    /** Ce que chaque écran fait réviser. */
    val modules: Map<String, CardKind> = vocabulary.associate { it.screen.id to CardKind.ITEM } +
        grammar?.exercises.orEmpty().associate { it.screen.id to CardKind.GRAMMAR } +
        conjugation?.exercises.orEmpty().associate { it.screen.id to CardKind.CONJUGATION }

    val screens: List<Screen> = ReviewMix.interleave(
        listOf(
            vocabulary.map { listOf(it.screen) },
            ReviewMix.units(grammar?.exercises.orEmpty()).map { unit -> unit.map { it.screen } },
            conjugation?.exercises.orEmpty().map { listOf(it.screen) },
        ),
    ).flatten()

    val grammarGrader = GrammarGrader(grammar?.grammar.orEmpty())

    val items get() = conjugation?.items.orEmpty()

    fun corrections(missed: Set<String>): List<String> = conjugation?.corrections(missed).orEmpty()

    /** La carte (mot ou point de grammaire) qu'un écran fait réviser. */
    fun card(screen: Screen): String? = cardOf[screen.id]

    /** Les notes à enregistrer après une réponse. */
    fun answer(screen: Screen, missed: Boolean, remark: Boolean, wrongParts: Set<String>): List<GradedKey> {
        val key = card(screen)
        return when (modules[screen.id]) {
            CardKind.ITEM -> listOfNotNull(key?.let { GradedKey(it, CardKind.ITEM, ReviewRules.itemGrade(missed = missed, remark = remark)) })
            CardKind.GRAMMAR -> listOfNotNull(key?.let { topic -> grammarGrader.answer(topic, missed)?.let { GradedKey(topic, CardKind.GRAMMAR, it) } })
            CardKind.CONJUGATION -> conjugation?.answer(screen, missed, remark, wrongParts).orEmpty()
            CardKind.READING, null -> emptyList()
        }
    }
}

/** Compose la séance une fois, à l'ouverture, en arrière-plan ; elle survit à la rotation de l'écran. */
class FullReviewHolder(private val container: AppContainer, private val course: Course, private val texts: ConjugationTexts) : ViewModel() {
    var loading by mutableStateOf(true)
        private set

    /** Null : il ne reste rien à réviser aujourd'hui. */
    var plan by mutableStateOf<FullReviewPlan?>(null)
        private set

    init {
        viewModelScope.launch {
            plan = compose()
            loading = false
        }
    }

    private suspend fun compose(): FullReviewPlan? {
        val review = container.review
        review.idle()
        val cards = review.cards.first()
        // Les tableaux des verbes se chargent juste après les cours ; s'ils manquaient, les deux autres révisions se font quand même.
        val index = withTimeoutOrNull(INDEX_WAIT_MILLIS) { container.content.conjugations.filterNotNull().first() }
        val day = index?.let { conjugationDay(container, course, it, texts, cards) }
        val (vocabulary, grammar, conjugation) = withContext(Dispatchers.Default) {
            val planner = ReviewPlanner(course, review.scheduler)
            val today = review.today()
            val typing = container.settings.current.typingInReview
            val block = DailyReview.vocabularyBlock(container.dailyReview, planner, cards, today, typing).toSet()
            val words = planner.itemCards(cards).filter { it.key in block && review.scheduler.isDue(it, today) }
            Triple(
                planner.vocabularyFullSession(words, today, typing),
                grammarOfTheDay(course, review, container.dailyReview, cards, extra = false),
                day?.let {
                    val forms = it.planner.remaining(DailyReview.conjugationBlock(container.dailyReview, it.planner, it.today))
                    it.session(it.planner.fullSession(forms, it.exercises))
                },
            )
        }
        return FullReviewPlan(vocabulary, grammar, conjugation).takeIf { it.screens.isNotEmpty() }
    }

    private companion object {
        const val INDEX_WAIT_MILLIS = 8_000L
    }
}

/** Quittée avant la fin, la séance compte dans la régularité à partir de tant de réponses (environ deux minutes). */
internal const val COUNTS_FROM = 10

/** La séance « Tout réviser ». */
@Composable
fun FullReviewScreen(onClose: () -> Unit, onOpenLesson: (String) -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithContent { ready ->
            val container = LocalAppContainer.current
            val resources = LocalContext.current.applicationContext.resources
            val course = ready.course
            val holder: FullReviewHolder = viewModel(key = "plan-${ReviewKind.ALL}") { FullReviewHolder(container, course, AppConjugationTexts(resources)) }
            if (holder.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithContent
            }
            val plan = holder.plan
            if (plan == null) {
                NothingToReview(onClose)
                return@WithContent
            }
            val vm: PlayerViewModel = viewModel(key = "revision-${ReviewKind.ALL}") {
                PlayerViewModel(
                    course,
                    ready.index,
                    plan.screens,
                    SessionKind.FullReview(plan.modules),
                    onAnswered = { screen, missed, remark, wrongParts ->
                        val grades = plan.answer(screen, missed, remark, wrongParts)
                        if (grades.isNotEmpty()) container.review.afterReview(grades)
                    },
                    extraItems = plan.items,
                    retryAfter = ReviewMix.RETRY_AFTER,
                    countsFrom = COUNTS_FROM,
                ) { container.recordFullReview(it, plan.modules) }
            }
            Player(
                vm,
                Playback(course, container.audio),
                onClose,
                // Chaque question suit le palier d'immersion de son chapitre ; la conjugaison garde ses consignes en français.
                immersionOf = { screen ->
                    val key = plan.card(screen)
                    when (plan.modules[screen.id]) {
                        CardKind.ITEM -> key?.let { Immersion.levelOfItem(course, it) }
                        CardKind.GRAMMAR -> key?.let { immersionOfTopic(course, it) }
                        CardKind.CONJUGATION, CardKind.READING, null -> null
                    } ?: Immersion.MIN
                },
                // Sans voyelles, كتبت vaut quatre personnes : la conjugaison les montre toujours.
                keepHarakat = { screen ->
                    plan.modules[screen.id] == CardKind.CONJUGATION || plan.card(screen)?.let { course.activity(it) }?.file?.keepHarakat == true
                },
                quitMessage = R.string.quit_message_review,
                grammarOutcomes = plan.grammarGrader.outcomes,
                onOpenLesson = onOpenLesson,
                corrections = { result -> plan.corrections(result.missedScreens) },
            )
        }
    }
}

/** Enregistre la séance comme trois révisions, une par module : la régularité et les badges comptent comme d'habitude. */
private fun AppContainer.recordFullReview(result: ActivityResult, modules: Map<String, CardKind>) {
    for ((module, name, kind) in RECORDED) {
        val part = result.only { modules[it] == module }
        if (part.exerciseCount == 0) continue
        val finishedAt = progress.record(
            activityId = ProgressRepository.REVIEW_PREFIX + name,
            score = part.score,
            firstTryCorrect = part.firstTryCorrect,
            exerciseCount = part.exerciseCount,
            xp = part.xp,
            passed = true,
        )
        badges.afterSession(sessionFacts(kind, finishedAt, part))
    }
}

private val RECORDED = listOf(
    Triple(CardKind.ITEM, ReviewKind.VOCABULARY, SessionFacts.Kind.VOCABULARY),
    Triple(CardKind.GRAMMAR, ReviewKind.GRAMMAR, SessionFacts.Kind.GRAMMAR),
    Triple(CardKind.CONJUGATION, ReviewKind.CONJUGATION, SessionFacts.Kind.CONJUGATION),
)

/** La part de la séance faite des seuls exercices choisis par [keep] (l'id de l'écran). */
private fun ActivityResult.only(keep: (String) -> Boolean): ActivityResult {
    val right = correctScreens.filter { keep(it.id) }
    val missed = missedScreens.filter(keep).toSet()
    val count = right.size + missed.size
    return copy(
        exerciseCount = count,
        firstTryCorrect = right.size,
        score = if (count == 0) 1.0 else right.size.toDouble() / count,
        xp = right.size * 10 + missed.size * 5,
        missedScreens = missed,
        correctScreens = right,
    )
}
