package io.github.leroyjg.arabe.ui.review

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.AppContainer
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.conjugation.ConjugationDeck
import io.github.leroyjg.arabe.conjugation.ConjugationPlanner
import io.github.leroyjg.arabe.conjugation.ConjugationUnlock
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.ItemKind
import io.github.leroyjg.arabe.data.ContentState
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.PageWindow
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.conjugation.learnedItems
import io.github.leroyjg.arabe.ui.lamLogo
import io.github.leroyjg.arabe.ui.rememberDayWindow
import io.github.leroyjg.arabe.ui.rememberLearnerDay
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.firstBaselineAt
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/*
 * La fenêtre du jour des cours (demande de l'utilisateur, 31 décembre) : comme dans « L'alphabet arabe », à la première ouverture de la journée,
 * ce qu'il y a à revoir ; « Réviser » lance « Tout réviser ».
 */

/** Ce qu'il y a à revoir aujourd'hui, à l'ouverture de l'app. [words] : quelques mots à montrer ; [days] : sur combien de jours on les a vus. */
private class DayReview(val parts: List<DayPart>, val words: List<String>, val days: Int)

/** Compté en arrière-plan, sans choisir les blocs du jour : ils le sont au moment de réviser. */
private suspend fun dayReview(container: AppContainer, course: Course, cards: List<ReviewCard>, today: Long): DayReview {
    // Les tableaux des verbes arrivent juste après les cours ; s'ils manquaient, on compte le reste.
    val index = withTimeoutOrNull(INDEX_WAIT_MILLIS) { container.content.conjugations.filterNotNull().first() }
    val done = container.progress.completed.first()
    return withContext(Dispatchers.Default) {
        val scheduler = container.review.scheduler
        val planner = ReviewPlanner(course, scheduler)
        val typing = container.settings.current.typingInReview
        val vocabulary = DailyReview.vocabulary(container.dailyReview, planner, scheduler, cards, today, typing, keep = false)
        val grammar = DailyReview.grammar(container.dailyReview, planner, scheduler, cards, today, keep = false)
        val conjugation = index?.let {
            val deck = ConjugationDeck(it, ConjugationUnlock(course, done), learnedItems(cards))
            val verbs = ConjugationPlanner(deck, cards, today, typing, listening = false, scheduler = scheduler)
            DailyReview.conjugation(container.dailyReview, deck, verbs, today, keep = false)
        }
        val left = vocabulary.left + grammar.left
        DayReview(dayParts(vocabulary, grammar, conjugation), shownWords(course, vocabulary.left), left.map { it.lastReviewDay }.distinct().size)
    }
}

/** Deux ou trois mots courts du jour, qui tiennent ensemble sur la ligne d'écriture. */
private fun shownWords(course: Course, cards: List<ReviewCard>): List<String> {
    var room = LETTERS_SHOWN
    return cards.asSequence().mapNotNull { course.item(it.key) }
        .filter { it.kind == ItemKind.WORD && ' ' !in it.ar }
        .filter { item -> ArabicScript.lettersOnly(item.ar).length.let { n -> (n in 2..room).also { if (it) room -= n } } }
        .take(WORDS_SHOWN).map { it.ar }.toList()
}

/** La fenêtre du jour des cours ; [onStart] lance « Tout réviser ». */
@Composable
fun DayReviewWindow(onStart: () -> Unit) {
    val container = LocalAppContainer.current
    val content by container.content.state.collectAsStateWithLifecycle()
    val cards by container.review.cards.collectAsStateWithLifecycle(initialValue = null)
    val today = rememberLearnerDay()
    val course = (content as? ContentState.Ready)?.course ?: return
    val memory = cards ?: return
    val day by produceState<DayReview?>(null, course, memory, today) { value = dayReview(container, course, memory, today) }
    var open by rememberDayWindow(memory, today, day?.parts?.isNotEmpty() == true)
    val review = day?.takeIf { open && it.parts.isNotEmpty() } ?: return
    PageWindow(onDismiss = { open = false }, page = { WordsOnLine(review.words) }) {
        Text(stringResource(if (review.days == 1) R.string.reading_day_once else R.string.reading_day_many), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        val minutes = dayMinutes(review.parts)
        Text(pluralStringResource(R.plurals.review_daily_minutes, minutes, minutes), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        DayTable(review.parts)
        LouraButton(stringResource(R.string.reading_review_start), onClick = {
            open = false
            onStart()
        }, modifier = Modifier.fillMaxWidth())
        QuietButton(onClick = { open = false }) { Text(stringResource(R.string.reading_day_later)) }
    }
}

/** Quelques mots du jour écrits sur les lignes d'un cahier ; sans mot, le lām de Loura. */
@Composable
private fun WordsOnLine(words: List<String>) {
    val lines = AppTheme.colors.grammar
    val scheme = MaterialTheme.colorScheme
    val gold = AppTheme.colors.gold
    Box(
        Modifier.fillMaxWidth().height(116.dp).drawBehind {
            if (words.isEmpty()) return@drawBehind
            for (y in LINES) {
                val base = y == BASELINE
                drawLine(lines, Offset(0f, y.dp.toPx()), Offset(size.width, y.dp.toPx()), if (base) 2.dp.toPx() else 1.dp.toPx(), alpha = if (base) 0.75f else 0.3f)
            }
        },
        contentAlignment = if (words.isEmpty()) Alignment.Center else Alignment.TopCenter,
    ) {
        if (words.isEmpty()) {
            Canvas(Modifier.size(64.dp)) { lamLogo(center, size.height, scheme.primary, nibColor = gold) }
            return@Box
        }
        // Toujours de la même taille, quels que soient les réglages : la ligne ne grandit pas avec le texte.
        val density = LocalDensity.current
        val size = with(density) { 38.dp.toSp() }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, LocalReadingPrefs provides LocalReadingPrefs.current.drawn()) {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                words.forEach { ArabicText(it, Modifier.firstBaselineAt(with(density) { BASELINE.dp.toSp() }), size = size, color = AppTheme.colors.accent) }
            }
        }
    }
}

private const val INDEX_WAIT_MILLIS = 8_000L

/** Combien de mots, et combien de lettres en tout, tiennent sur la ligne d'un petit téléphone. */
private const val WORDS_SHOWN = 3
private const val LETTERS_SHOWN = 10

/** Les lignes du cahier, depuis le haut de la page (dp) ; on écrit sur [BASELINE]. */
private const val BASELINE = 72
private val LINES = listOf(28, 50, BASELINE, 94)
