package io.github.leroyjg.arabe.ui.conjugation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.conjugation.ConjugationDeck
import io.github.leroyjg.arabe.conjugation.ConjugationIndex
import io.github.leroyjg.arabe.conjugation.ConjugationPlanner
import io.github.leroyjg.arabe.conjugation.ConjugationUnlock
import io.github.leroyjg.arabe.conjugation.Person
import io.github.leroyjg.arabe.conjugation.Tense
import io.github.leroyjg.arabe.conjugation.VerbTable
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.SearchField
import io.github.leroyjg.arabe.ui.activity.ReviewKind
import io.github.leroyjg.arabe.ui.review.DailyBanner
import io.github.leroyjg.arabe.ui.review.DailyProgress
import io.github.leroyjg.arabe.ui.review.DailyReview
import io.github.leroyjg.arabe.ui.review.EmptyState
import io.github.leroyjg.arabe.ui.review.MoreLink
import io.github.leroyjg.arabe.ui.review.StartButton
import io.github.leroyjg.arabe.ui.review.normalize
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Un verbe de la liste, préparé pour la recherche ; [forms] : toutes ses formes, sans voyelles. */
private class VerbEntry(val verb: VerbTable, val item: Item) {
    val frSearch: String = normalize(Markup.plainText(item.fr))
    val arSearch: String = ArabicScript.lettersOnly(item.ar)
    val forms: Set<String> by lazy {
        (verb.past + verb.present + verb.imperative.orEmpty() + verb.variants.values.flatten()).mapTo(mutableSetOf(), ArabicScript::lettersOnly)
    }
}

/** Où en est l'élève : la conjugaison du jour, et la maîtrise de chaque verbe (absent : pas encore étudié). */
private class ConjugationProgress(
    val unlock: ConjugationUnlock,
    /** Null : aucune forme à travailler (les leçons de conjugaison ne sont pas encore faites). */
    val daily: DailyProgress?,
    val mastery: Map<String, Mastery>,
)

/** Onglet « Conjugaison » de Réviser : la conjugaison du jour, les verbes déjà appris et leurs tableaux. */
@Composable
fun ConjugationTab(
    course: Course,
    index: ConjugationIndex?,
    /** Toutes les cartes de révision (mots, grammaire, conjugaison). */
    cards: List<ReviewCard>,
    today: Long,
    typing: Boolean,
    searching: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    onOpen: (VerbTable) -> Unit,
    /** Lance la conjugaison du jour (null) ou la suite ([ReviewKind.EXTRA]). */
    onStart: (String?) -> Unit,
    onGoLearn: () -> Unit,
) {
    val container = LocalAppContainer.current
    val completed by container.progress.completed.collectAsStateWithLifecycle(initialValue = null)
    val done = completed
    if (index == null || done == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val learned = remember(cards) { learnedItems(cards) }
    val entries = remember(index, learned) {
        index.verbs.filter { it.item in learned }.mapNotNull { v -> course.item(v.item)?.let { VerbEntry(v, it) } }
    }
    if (entries.isEmpty()) {
        EmptyState(text = stringResource(R.string.conjugation_empty), action = stringResource(R.string.review_go_learn), onAction = onGoLearn)
        return
    }
    // Calculé en arrière-plan : des centaines de verbes et de formes. L'ancien état reste affiché en attendant.
    val progress by produceState<ConjugationProgress?>(null, index, cards, done, today, typing) {
        value = withContext(Dispatchers.Default) {
            val unlock = ConjugationUnlock(course, done)
            val deck = ConjugationDeck(index, unlock, learned)
            val planner = ConjugationPlanner(deck, cards, today, typing, listening = false, scheduler = container.review.scheduler)
            val daily = if (deck.endings.isEmpty() && deck.presents.isEmpty()) {
                null
            } else {
                val block = DailyReview.conjugationBlock(container.dailyReview, planner, today)
                val left = planner.remaining(block)
                DailyProgress(block.size, left.size, planner.others(block).size, ((left.sumOf(planner::cost) + 59) / 60).coerceAtLeast(1))
            }
            ConjugationProgress(unlock, daily, deck.verbs.mapNotNull { v -> planner.mastery(v)?.let { v.item to it } }.toMap())
        }
    }
    val state = progress
    if (state == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val daily = state.daily
    val needle = normalize(query)
    val arabicNeedle = ArabicScript.lettersOnly(query)
    val shown = if (query.isBlank()) {
        entries
    } else {
        entries.filter { e ->
            (needle.isNotEmpty() && e.frSearch.contains(needle)) ||
                (arabicNeedle.isNotEmpty() && (e.arSearch.contains(arabicNeedle) || arabicNeedle in e.forms))
        }
    }
    val results = searching && query.isNotBlank()
    val listState = rememberLazyListState()
    // Chaque lettre tapée ramène en haut des résultats.
    LaunchedEffect(query) { if (query.isNotBlank()) listState.scrollToItem(0) }
    Column(Modifier.fillMaxSize()) {
        if (searching) SearchField(query, onQuery, stringResource(R.string.conjugation_search_hint))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Pendant une recherche, les résultats seuls.
                if (daily != null && !results) {
                    item(key = "banner") {
                        DailyBanner(
                            daily = daily,
                            title = pluralStringResource(R.plurals.conjugation_daily, daily.remaining, daily.remaining),
                            doneTitle = stringResource(R.string.conjugation_daily_done),
                            idleText = stringResource(R.string.conjugation_daily_idle),
                        )
                    }
                    if (daily.remaining == 0) {
                        item(key = "more") {
                            val text = if (daily.extra > 0) {
                                pluralStringResource(R.plurals.conjugation_daily_more, daily.extra, daily.extra)
                            } else {
                                stringResource(R.string.conjugation_more)
                            }
                            MoreLink(text) { onStart(ReviewKind.EXTRA) }
                        }
                    }
                }
                item(key = "title") {
                    Column(Modifier.padding(start = 4.dp, top = 4.dp)) {
                        Text(pluralStringResource(R.plurals.conjugation_verb_count, shown.size, shown.size), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(if (shown.isEmpty()) R.string.review_search_none else R.string.conjugation_list_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(shown, key = { it.verb.item }) { entry -> VerbRow(entry, state.unlock, state.mastery[entry.verb.item], onClick = { onOpen(entry.verb) }) }
            }
            if (daily != null && daily.remaining > 0 && !results) {
                StartButton(
                    text = stringResource(R.string.conjugation_start),
                    onClick = { onStart(null) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun VerbRow(entry: VerbEntry, unlock: ConjugationUnlock, mastery: Mastery?, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val verb = entry.verb
    // Les temps dont l'élève connaît au moins une personne.
    val tenses = Tense.entries.filter { t ->
        val persons = if (t == Tense.IMPERATIVE) Person.IMPERATIVE else Person.entries
        persons.any { verb.form(t, it) != null && unlock.isOpen(verb, t, it) }
    }.map { stringResource(it.label()) }
    Surface(shape = RoundedCornerShape(18.dp), color = scheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                RichText(entry.item.fr, style = MaterialTheme.typography.bodyLarge, maxLines = 2)
                Text(tenses.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                MasteryPill(mastery)
            }
            Spacer(Modifier.width(12.dp))
            ArabicText(entry.item.ar, size = 25.sp, color = AppTheme.colors.wordVerb)
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

/** La maîtrise d'un verbe, en un mot et une couleur. */
@Composable
private fun MasteryPill(mastery: Mastery?) {
    val scheme = MaterialTheme.colorScheme
    val color = mastery?.let { AppTheme.colors.forMastery(it) }
    val label = when (mastery) {
        null -> R.string.review_not_studied
        Mastery.WEAK -> R.string.mastery_weak
        Mastery.MEDIUM -> R.string.mastery_medium
        Mastery.STRONG -> R.string.mastery_strong
    }
    Text(
        stringResource(label),
        style = MaterialTheme.typography.labelMedium,
        color = if (color == null) scheme.onSurfaceVariant else scheme.onSurface,
        modifier = Modifier.padding(top = 5.dp)
            .background(color?.copy(alpha = 0.22f) ?: scheme.surfaceVariant, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 2.dp),
    )
}
