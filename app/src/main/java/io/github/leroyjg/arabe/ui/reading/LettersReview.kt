@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.data.learnerToday
import io.github.leroyjg.arabe.data.studyTotals
import io.github.leroyjg.arabe.engine.ActivityStats
import io.github.leroyjg.arabe.reading.Letter
import io.github.leroyjg.arabe.reading.ReadingPlanner
import io.github.leroyjg.arabe.reading.Sign
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.MasteryGauge
import io.github.leroyjg.arabe.ui.MetaLine
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.SectionTitle
import io.github.leroyjg.arabe.ui.activity.EvenRow
import io.github.leroyjg.arabe.ui.home.StatsDialog
import io.github.leroyjg.arabe.ui.home.StatsKind
import io.github.leroyjg.arabe.ui.home.StreakCount
import io.github.leroyjg.arabe.ui.home.durationText
import io.github.leroyjg.arabe.ui.rememberLearnerDay
import io.github.leroyjg.arabe.ui.theme.AppTheme

/** L'onglet « Réviser » de « L'alphabet arabe » : les cartes du jour, puis les lettres vues et leur maîtrise, dans l'ordre de l'alphabet. */
@Composable
fun LettersReviewTab(onStart: () -> Unit, onGoLearn: () -> Unit, onOpenRegularity: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithReading { reading ->
            val container = LocalAppContainer.current
            val course = reading.course
            val completed by container.progress.completed.collectAsStateWithLifecycle(initialValue = null)
            val cards by container.review.cards.collectAsStateWithLifecycle(initialValue = null)
            val done = completed
            val memory = cards
            if (done == null || memory == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithReading
            }
            val planner = remember(course) { ReadingPlanner(course, container.review.scheduler) }
            val today = rememberLearnerDay()
            val due = remember(memory) { planner.forToday(memory, today).size }
            // Il en reste, mais la journée est faite : une séance de plus est permise, jamais réclamée.
            val more = remember(memory) { due == 0 && planner.due(memory, today).isNotEmpty() }
            val met = remember(done) { course.lessons.filter { it.id in done }.flatMap { it.introduces }.toSet() }
            val settings by container.settings.state.collectAsStateWithLifecycle()
            if (!settings.lettersIntroSeen) {
                ReviewIntro(course.knownLetters(done).firstOrNull { it.id != "alif" }?.ar ?: course.alphabet[1].ar, due = due > 0) { start ->
                    container.settings.update { it.copy(lettersIntroSeen = true) }
                    if (start) onStart()
                }
            }
            var opened by rememberSaveable { mutableStateOf<String?>(null) }
            var everything by rememberSaveable { mutableStateOf(false) }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                ReviewHeader(onOpenRegularity)
                TodayCard(due, planner.minutes(due), started = planner.cards(memory).isNotEmpty(), more = more, onStart, onGoLearn)
                // Les lettres déjà vues seulement ; le bouton qui montre les autres n'arrive, comme le parcours, qu'après deux leçons.
                val all = course.alphabet + course.letters.filter { it.rank == null }
                val (seen, ahead) = all.partition { it.id in met }
                if (seen.isNotEmpty() || everything) {
                    SectionTitle(stringResource(R.string.reading_my_letters), Modifier.padding(start = 6.dp))
                    Grid(if (everything) all else seen, columns = 4) { letter ->
                        LetterTile(letter, letter.id in met, remember(memory) { planner.mastery(letter.id, memory, today) }) { opened = letter.id }
                    }
                }
                if (ahead.isNotEmpty() && course.lessonsDone(done) >= WHOLE_PATH_FROM) {
                    QuietButton(onClick = { everything = !everything }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text(stringResource(if (everything) R.string.reading_letters_mine else R.string.reading_letters_all))
                    }
                }
                val signs = course.signs.filter { it.id in met }
                if (signs.isNotEmpty()) {
                    SectionTitle(stringResource(R.string.reading_my_signs), Modifier.padding(start = 6.dp))
                    Grid(signs, columns = 3) { sign -> SignTile(sign, reading) }
                }
                Spacer(Modifier.height(12.dp))
            }
            opened?.let { id -> course.letter(id)?.let { LetterSheet(it, reading, id in met, onDismiss = { opened = null }) } }
        }
    }
}

@Composable
private fun ReviewHeader(onOpenRegularity: () -> Unit) {
    val container = LocalAppContainer.current
    val entries by container.progress.reviewEntries.collectAsStateWithLifecycle(initialValue = null)
    val stats = remember(entries) { entries?.let { ActivityStats(it, learnerToday()) } }
    var open by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.tab_review), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
        if (stats != null) StreakCount(LouraIcon.LOOP, stats, R.string.stats_chip_reviews, onClick = { open = true })
    }
    if (open && stats != null) {
        val days by container.studyTime.days.collectAsStateWithLifecycle()
        StatsDialog(StatsKind.REVIEWS, stats, remember(days) { studyTotals(days) }, onMore = {
            open = false
            onOpenRegularity()
        }, onDismiss = { open = false })
    }
}

/** Ce qu'il y a à revoir aujourd'hui, et rien d'autre. */
@Composable
private fun TodayCard(due: Int, minutes: Int, started: Boolean, more: Boolean, onStart: () -> Unit, onGoLearn: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(if (due > 0) 2.dp else 1.dp, if (due > 0) AppTheme.colors.gold else scheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (due > 0) pluralStringResource(R.plurals.reading_step_review, due, due) else stringResource(if (started) R.string.reading_review_done else R.string.reading_review_none),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            if (due > 0) {
                MetaLine(durationText(minutes))
                LouraButton(stringResource(R.string.reading_review_start), onClick = onStart, modifier = Modifier.fillMaxWidth())
            } else {
                if (more) QuietButton(onClick = onStart) { Text(stringResource(R.string.reading_review_more)) } else QuietButton(onClick = onGoLearn) { Text(stringResource(R.string.reading_go_learn)) }
            }
        }
    }
}

private const val SHORT_IPA = 10

/** Une grille qui se lit de droite à gauche. */
@Composable
private fun <T> Grid(items: List<T>, columns: Int, cell: @Composable (T) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.chunked(columns).forEach { row -> EvenRow(10.dp, columns = columns) { row.forEach { cell(it) } } }
        }
    }
}

@Composable
private fun LetterTile(letter: Letter, met: Boolean, mastery: Mastery?, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = TileShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), modifier = Modifier.alpha(if (met) 1f else 0.5f)) {
        Column(Modifier.padding(horizontal = 4.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Script(letter.ar, 32.sp)
            LatinName(letter.name)
            // Le nom des deux formes de fin de mot est long : leur phonétique est dans leur fiche.
            if (letter.ipa.length <= SHORT_IPA) Phonetic(letter.ipa, size = 12.sp)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { MasteryGauge(mastery, Modifier.padding(top = 6.dp)) }
        }
    }
}

@Composable
private fun SignTile(sign: Sign, reading: Reading) {
    val scheme = MaterialTheme.colorScheme
    val ar = sign.samples.first().ar
    // Son nom, puis ce qu'il fait dire : « fatha », « a », sans la lettre qui le porte ici.
    Surface(onClick = { reading.playAll(sign.nameSounds + sign.sound) }, shape = TileShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
        Column(Modifier.padding(horizontal = 6.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Script(ar, if (ar.length > 12) 18.sp else if (ar.length > 6) 22.sp else 30.sp)
            Prose(sign.arabicName ?: sign.name, style = MaterialTheme.typography.bodyMedium)
            Phonetic(sign.arabicIpa ?: sign.ipa, size = 12.sp)
        }
    }
}

/** Tout sur une lettre : son nom, son son, son geste, ses formes, et la façon de la tracer. */
@Composable
fun LetterSheet(letter: Letter, reading: Reading, met: Boolean, onDismiss: () -> Unit) {
    LaunchedEffect(letter.id) { reading.playName(letter) }
    ModalBottomSheet(onDismissRequest = {
        reading.stop()
        onDismiss()
    }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 18.dp).padding(bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            LetterHero(letter, reading)
            Prose(letter.sound, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
            // `و` et `ي` : la lettre, puis la voyelle longue qu'elle est aussi.
            val sounds = letter.syllables.take(if (letter.vowel == null) 3 else 2) + listOfNotNull(letter.vowel)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { sounds.forEach { SoundTile(reading, it, Modifier.widthIn(min = 84.dp), size = 36.sp) } }
            val mouth = letter.mouth
            if (mouth != null) {
                MouthCard(reading, listOf(mouth))
                letter.gesture?.let { Prose(it, Modifier.widthIn(max = 420.dp), style = MaterialTheme.typography.bodyLarge) }
            }
            if (!met) Text(stringResource(R.string.reading_not_met), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            FormsList(letter, letter.forms, reading)
            WritingDemo(letter, reading)
        }
    }
}

/** Le tracé de chaque forme, qui s'écrit tout seul ; un appui le recommence. */
@Composable
private fun WritingDemo(letter: Letter, reading: Reading) {
    var index by remember(letter.id) { mutableIntStateOf(0) }
    var demo by remember(letter.id) { mutableIntStateOf(0) }
    val key = letter.forms[index].trace
    val state = remember(key, demo) { TraceState(reading.course.shapes.getValue(key)) }
    Surface(shape = CardShape, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        TracePad(state, demo, onDone = {}, modifier = Modifier.fillMaxWidth().height(260.dp))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuietButton(onClick = { demo++ }) { Text(stringResource(R.string.reading_trace_again)) }
        if (letter.forms.size > 1) QuietButton(onClick = {
            index = (index + 1) % letter.forms.size
            demo = 0
        }) { Text(stringResource(R.string.reading_trace_next)) }
    }
}
