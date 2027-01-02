package io.github.leroyjg.arabe.ui.reading

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.data.ContentState
import io.github.leroyjg.arabe.reading.Letter
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.reading.ReadingPlanner
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.ui.CalamDot
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.MetaLine
import io.github.leroyjg.arabe.ui.PageWindow
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.home.durationText
import io.github.leroyjg.arabe.ui.rememberDayWindow
import io.github.leroyjg.arabe.ui.rememberLearnerDay
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.firstBaselineAt
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlinx.coroutines.delay

/*
 * Ce que « L'alphabet arabe » dit par-dessus ses écrans, une seule fois chacun : Réviser est encore fermé, voici à quoi il sert, l'application peut se tromper sur une lettre écrite au doigt, et,
 * chaque nouveau jour, les lettres des fois d'avant à revoir.
 */

// ---------------------------------------------------------------- chaque nouveau jour

/** Combien de lettres au plus tiennent sur la ligne d'écriture de la fenêtre. */
private const val LETTERS_SHOWN = 5

/**
 * À la première ouverture de chaque nouvelle journée ([rememberDayWindow]) : les lettres des fois d'avant, à revoir. Rien le jour de la
 * première leçon, ni s'il n'y a rien à revoir.
 */
@Composable
fun DailyReview(onStart: () -> Unit) {
    val container = LocalAppContainer.current
    val course by container.content.reading.collectAsStateWithLifecycle()
    val content by container.content.state.collectAsStateWithLifecycle()
    val cards by container.review.cards.collectAsStateWithLifecycle(initialValue = null)
    val today = rememberLearnerDay()
    // Pas avant que l'écran d'ouverture ait laissé la place à l'accueil.
    if (content == ContentState.Loading) return
    val loaded = course ?: return
    val memory = cards ?: return
    val planner = remember(loaded) { ReadingPlanner(loaded, container.review.scheduler) }
    val due = remember(memory, today) { planner.forToday(memory, today) }
    var open by rememberDayWindow(memory, today, due.isNotEmpty())
    if (!open || due.isEmpty()) return
    val shapes = remember(due) { lettersOf(loaded, due).take(LETTERS_SHOWN).map { loaded.shapes.getValue(it.forms.first().trace) } }
    // Vues un seul jour : « la dernière fois ». Sur plusieurs : « les dernières fois ».
    val days = remember(due) { due.map { it.lastReviewDay }.distinct().size }
    PageWindow(onDismiss = { open = false }, page = { if (shapes.isNotEmpty()) RuledLine(shapes, Modifier.fillMaxWidth().height(132.dp)) }) {
        Text(stringResource(if (days == 1) R.string.reading_day_once else R.string.reading_day_many), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        MetaLine(pluralStringResource(R.plurals.reading_step_review, due.size, due.size), durationText(planner.minutes(due.size)))
        Spacer(Modifier.height(2.dp))
        LouraButton(stringResource(R.string.reading_review_start), onClick = {
            open = false
            onStart()
        }, modifier = Modifier.fillMaxWidth())
        QuietButton(onClick = { open = false }) { Text(stringResource(R.string.reading_day_later)) }
    }
}

/** Les lettres de ces cartes, sans répétition. */
private fun lettersOf(course: ReadingCourse, cards: List<ReviewCard>): List<Letter> = cards.mapNotNull { course.deck.card(it.key)?.letter }.distinctBy { it.id }

// ---------------------------------------------------------------- Réviser, la première fois

/** Au bout de combien de jours une lettre revient, si on la sait à chaque fois : la répétition espacée de l'app, à partir d'une carte neuve. */
private val RETURNS = listOf(1, 3, 9, 25)

/** La toute première visite de Réviser : à quoi il sert, comment on y répond, et pourquoi y revenir. [due] : des cartes attendent déjà. */
@Composable
fun ReviewIntro(ar: String, due: Boolean, onDone: (start: Boolean) -> Unit) {
    PageWindow(onDismiss = { onDone(false) }, page = { ReturningLetter(ar) }) {
        Text(stringResource(R.string.reading_intro_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        listOf(R.string.reading_intro_what, R.string.reading_intro_how, R.string.reading_intro_why).forEach {
            Text(stringResource(it), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(2.dp))
        LouraButton(stringResource(if (due) R.string.reading_review_start else R.string.reading_intro_ok), onClick = { onDone(due) }, modifier = Modifier.fillMaxWidth())
        if (due) QuietButton(onClick = { onDone(false) }) { Text(stringResource(R.string.reading_day_later)) }
    }
}

/** La même lettre, de plus en plus loin sur la ligne : demain, trois jours après, neuf jours après… */
@Composable
private fun ReturningLetter(ar: String) {
    val lines = AppTheme.colors.grammar
    val density = LocalDensity.current
    val label = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp * (1.2f / density.fontScale).coerceAtMost(1f))
    Box(
        Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp).drawBehind {
            val y = RETURN_LINE.toPx()
            drawLine(lines, Offset(0f, y), Offset(size.width, y), 2.dp.toPx(), alpha = 0.75f)
        }.padding(horizontal = 22.dp),
    ) {
        RETURNS.forEachIndexed { i, days ->
            Column(Modifier.align(BiasAlignment(RETURN_PLACES[i], -1f)), horizontalAlignment = Alignment.CenterHorizontally) {
                // Un dessin : la lettre est écrite sur la ligne, toujours de la même taille.
                CompositionLocalProvider(LocalReadingPrefs provides LocalReadingPrefs.current.drawn()) {
                    val onLine = Modifier.height(RETURN_LINE).wrapContentHeight(Alignment.Top, unbounded = true).firstBaselineAt(with(density) { RETURN_LINE.toSp() })
                    Script(ar, with(density) { 40.dp.toSp() }, onLine, color = AppTheme.colors.accent)
                }
                CalamDot(AppTheme.colors.gold, Modifier.padding(top = 20.dp, bottom = 4.dp), size = 9.dp)
                Text(if (days == 1) stringResource(R.string.reading_intro_tomorrow) else pluralStringResource(R.plurals.reading_intro_days, days, days), style = label, maxLines = 1)
            }
        }
    }
}

/** La ligne où s'écrit la lettre, depuis le haut du dessin. */
private val RETURN_LINE = 64.dp

/** Où se posent les retours sur la ligne, de gauche (-1) à droite (1) : l'écart grandit. */
private val RETURN_PLACES = listOf(-1f, -0.52f, 0.12f, 1f)

// ---------------------------------------------------------------- la première lettre écrite de mémoire

/**
 * Une fenêtre explique « J'avais bon », une seule fois pour toujours, et seulement sur le tout [first] tracé de mémoire du cursus ([ReadingCourse.firstMemoryTrace]) : qui saute la première
 * leçon ne la verra pas ailleurs (demande de l'utilisateur, 2 janvier). Faux tant qu'elle n'est pas lue.
 */
@Composable
fun mineIntroRead(first: Boolean): Boolean {
    val settings = LocalAppContainer.current.settings
    var toRead by rememberSaveable(first) { mutableStateOf(first && !settings.current.mineIntroSeen) }
    if (!toRead) return true
    // L'exercice se montre d'abord : on sait de quoi parle la fenêtre.
    var open by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(MINE_AFTER_MILLIS)
        open = true
        // Vue dès qu'elle s'ouvre : quitter l'application sans la fermer ne la ramène pas.
        settings.update { it.copy(mineIntroSeen = true) }
    }
    if (open) MineIntro { toRead = false }
    return false
}

private const val MINE_AFTER_MILLIS = 700L

@Composable
private fun MineIntro(onDone: () -> Unit) {
    PageWindow(onDismiss = onDone, page = { MineDemo() }) {
        Text(stringResource(R.string.reading_mine_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(stringResource(R.string.reading_mine_text, stringResource(R.string.reading_ink_mine)), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(2.dp))
        LouraButton(stringResource(R.string.reading_intro_ok), onClick = onDone, modifier = Modifier.fillMaxWidth())
    }
}

/** Le panneau de correction en petit, qui se joue tout seul : l'app dit que c'est faux, un doigt touche « J'avais bon », et c'est juste. */
@Composable
private fun MineDemo() {
    val colors = AppTheme.colors
    val touch = remember { Animatable(0f) }
    var right by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            right = false
            touch.snapTo(0f)
            delay(1500)
            touch.play(1300)
            right = true
            delay(1900)
        }
    }
    val accent by animateColorAsState(if (right) colors.correct else colors.wrong, tween(260), label = "encre")
    val container by animateColorAsState(if (right) colors.correctContainer else colors.wrongContainer, tween(260), label = "panneau")
    val praise = stringArrayResource(R.array.praise)[0]
    Column(
        Modifier.padding(start = 28.dp, end = 28.dp, top = 26.dp).fillMaxWidth().background(container, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)).padding(horizontal = 18.dp, vertical = 16.dp)
            .clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(28.dp).background(accent, CircleShape), contentAlignment = Alignment.Center) {
                Icon(if (right) Icons.Filled.Check else Icons.Filled.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text(if (right) praise else stringResource(R.string.feedback_wrong), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.text(accent))
        }
        // Le doigt touche le bouton ; une fois la réponse comptée juste, il n'y a plus rien à dire.
        Box(Modifier.drawBehind { if (!right && touch.value > 0f) finger(touch.value) }.padding(vertical = 10.dp)) {
            Text(stringResource(R.string.reading_ink_mine), Modifier.graphicsLayer { alpha = if (right) 0f else 1f }, style = MaterialTheme.typography.labelLarge, color = colors.accent)
        }
    }
}

// ---------------------------------------------------------------- Réviser, encore fermé

/** La bulle au-dessus de l'onglet Réviser, touché avant la première leçon ; elle s'en va toute seule. */
@Composable
fun LockedBubble(visible: Boolean, onGone: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(visible) {
        if (visible) {
            delay(BUBBLE_MILLIS)
            onGone()
        }
    }
    AnimatedVisibility(visible, modifier, enter = fadeIn() + slideInVertically { it / 3 }, exit = fadeOut()) {
        val scheme = MaterialTheme.colorScheme
        val gold = AppTheme.colors.gold
        Box(Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp), contentAlignment = Alignment.BottomCenter) {
            // La pointe : un point de calame, à moitié caché par la bulle.
            CalamDot(gold, Modifier.offset(y = 10.dp), size = 26.dp)
            Surface(
                onClick = onGone,
                shape = RoundedCornerShape(16.dp),
                color = scheme.surface,
                border = BorderStroke(2.dp, gold),
                shadowElevation = 6.dp,
                modifier = Modifier.widthIn(max = 320.dp).semantics { liveRegion = LiveRegionMode.Polite },
            ) {
                Text(stringResource(R.string.reading_locked), Modifier.padding(horizontal = 18.dp, vertical = 12.dp), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
        }
    }
}

private const val BUBBLE_MILLIS = 4000L
