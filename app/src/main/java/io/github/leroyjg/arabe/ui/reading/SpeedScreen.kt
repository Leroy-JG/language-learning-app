@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.reading.ReadingLesson
import io.github.leroyjg.arabe.reading.SpeedAnswer
import io.github.leroyjg.arabe.reading.SpeedGame
import io.github.leroyjg.arabe.reading.SpeedLegend
import io.github.leroyjg.arabe.reading.SpeedRound
import io.github.leroyjg.arabe.reading.SpeedSession
import io.github.leroyjg.arabe.reading.SpeedTurn
import io.github.leroyjg.arabe.ui.AppIcons
import io.github.leroyjg.arabe.ui.CALAM_LEAN
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.MetaLine
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.activity.ChoiceState
import io.github.leroyjg.arabe.ui.activity.Confetti
import io.github.leroyjg.arabe.ui.activity.EvenRow
import io.github.leroyjg.arabe.ui.activity.SpeakerGlyph
import io.github.leroyjg.arabe.ui.activity.answerAnimation
import io.github.leroyjg.arabe.ui.activity.rememberReadingTimer
import io.github.leroyjg.arabe.ui.calamDot
import io.github.leroyjg.arabe.ui.calamStroke
import io.github.leroyjg.arabe.ui.report.ReportProblemDialog
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand
import kotlinx.coroutines.delay
import kotlin.random.Random

/*
 * Les manches de 60 secondes (demande de l'utilisateur, 31 décembre ; docs/alphabet.md § 13). Un tableau vert où l'on entend, ou voit, la question ; dessous, quatre grandes cases à portée
 * de pouce ; dans le coin, le sablier. Au bas du tableau, la manche s'écrit de droite à gauche : un point d'or par bonne réponse, reliés d'un trait quand elles se suivent.
 */

/** Combien de temps on voit la réponse : juste, on file ; faux, le temps de lire et d'entendre la bonne. Le sablier, lui, ne s'arrête pas. */
private const val RIGHT_MS = 340L
private const val WRONG_MS = 1200L
private const val START_MS = 420L

/** Les dernières secondes, où le sable rougit, et celles qu'on entend passer. */
private const val LAST_SECONDS = 10
private const val HEARD_SECONDS = 5

/** À partir de combien de bonnes réponses d'affilée la flamme s'allume. */
private const val STREAK_FROM = 3

enum class SpeedPhase { INTRO, PLAY, END }

/** Une manche ; elle survit à la rotation de l'écran. Rejouer en compose une autre : mêmes questions, autre ordre, autres réponses. */
class SpeedViewModel(private val round: SpeedRound, private val onFinished: (SpeedSession) -> Unit) : ViewModel() {
    var phase by mutableStateOf(SpeedPhase.INTRO)
        private set
    var session = SpeedSession(round, Random(System.nanoTime()))
        private set

    /** Combien de manches lancées depuis l'ouverture. */
    var played by mutableIntStateOf(0)
        private set

    /** La question à l'écran ; elle y reste le temps de voir la réponse. */
    var index by mutableIntStateOf(0)
        private set
    var marks by mutableStateOf<List<Boolean>>(emptyList())
        private set
    var chosen by mutableStateOf<SpeedAnswer?>(null)
        private set
    var remaining by mutableLongStateOf(SpeedSession.LIMIT_MS)
        private set
    val turn: SpeedTurn get() = session.turns[index]

    /** Vrai si le sablier vient d'être retourné (et non l'écran, au milieu de la manche). */
    val fresh: Boolean get() = remaining == SpeedSession.LIMIT_MS

    fun start() {
        if (played > 0) session = SpeedSession(round, Random(System.nanoTime()))
        played++
        index = 0
        marks = emptyList()
        chosen = null
        remaining = SpeedSession.LIMIT_MS
        phase = SpeedPhase.PLAY
    }

    fun tick(ms: Long) {
        if (phase != SpeedPhase.PLAY) return
        session.tick(ms)
        remaining = session.remaining
        if (session.timeUp && chosen == null) finish()
    }

    /** Vrai si c'est juste ; nul si l'on a déjà répondu, ou trop tard. */
    fun answer(choice: SpeedAnswer): Boolean? {
        if (phase != SpeedPhase.PLAY || chosen != null) return null
        val right = session.answer(choice) ?: return null
        chosen = choice
        marks = session.answers.toList()
        return right
    }

    fun next() {
        if (chosen == null) return
        chosen = null
        if (session.finished) finish() else index = marks.size
    }

    private fun finish() {
        phase = SpeedPhase.END
        onFinished(session)
    }
}

/** Une manche, de la page qui explique le jeu jusqu'au score. */
@Composable
fun SpeedRoundScreen(lesson: ReadingLesson, round: SpeedRound, reading: Reading, onClose: () -> Unit, onNextLesson: (String) -> Unit) {
    val container = LocalAppContainer.current
    val vm: SpeedViewModel = viewModel(key = "manche-${lesson.id}") {
        SpeedViewModel(round) { s ->
            container.progress.record(lesson.id, score = s.score.toDouble() / s.turns.size, firstTryCorrect = s.score, exerciseCount = s.turns.size, xp = 0, passed = s.passed)
        }
    }
    DisposableEffect(Unit) { onDispose { reading.stop() } }
    // Le record d'avant cette manche : lu au départ, il dit à la fin si on l'a battu.
    var best by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(vm.played) {
        if (vm.phase == SpeedPhase.END) return@LaunchedEffect
        container.progress.idle()
        best = container.progress.best(lesson.id)
    }
    var confirmQuit by rememberSaveable { mutableStateOf(false) }
    var report by rememberSaveable { mutableStateOf(false) }
    val playing = vm.phase == SpeedPhase.PLAY
    BackHandler { if (playing) confirmQuit = true else onClose() }
    if (confirmQuit) QuitDialog(R.string.speed_quit, onStay = { confirmQuit = false }, onQuit = onClose)
    if (report) ReportProblemDialog(screenId = lesson.id, onDismiss = { report = false })
    LaunchedEffect(vm.played, playing, confirmQuit) {
        if (!playing || confirmQuit) return@LaunchedEffect
        // Le temps se compte sur les images de l'écran : quand l'app n'y est plus, il s'arrête.
        var last = withFrameMillis { it }
        while (true) withFrameMillis { now ->
            vm.tick(now - last)
            last = now
        }
    }
    Column(Modifier.fillMaxSize().then(rememberReadingTimer()).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (playing) confirmQuit = true else onClose() }) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close)) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { if (playing) Streak(vm.marks.takeLastWhile { it }.size) }
            if (playing) Countdown(vm) else IconButton(onClick = { report = true }) { Icon(AppIcons.Flag, contentDescription = stringResource(R.string.report_title), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        AnimatedContent(
            vm.phase,
            transitionSpec = { (fadeIn(tween(240)) + slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it / 14 }) togetherWith fadeOut(tween(140)) },
            modifier = Modifier.weight(1f),
            label = "manche",
        ) { phase ->
            when (phase) {
                SpeedPhase.INTRO -> Intro(round, reading, best, onStart = vm::start)
                // L'arabe y remplit déjà sa case : plus grand, il en sortirait.
                SpeedPhase.PLAY -> CompositionLocalProvider(LocalReadingPrefs provides LocalReadingPrefs.current.drawn()) { Play(vm, round, reading) }
                SpeedPhase.END -> End(vm, lesson, round, reading, best, onClose, onNextLesson)
            }
        }
    }
}

// ---------------------------------------------------------------- le but du jeu

@Composable
private fun Intro(round: SpeedRound, reading: Reading, best: Int?, onStart: () -> Unit) {
    val (title, goal) = when (round.game) {
        SpeedGame.LETTER -> R.string.speed_letter to R.string.speed_letter_goal
        SpeedGame.SOUND -> R.string.speed_sound to R.string.speed_sound_goal
        SpeedGame.WORD -> R.string.speed_word to R.string.speed_word_goal
    }
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize()) {
        CentredScroll(Modifier.weight(1f)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Plus petite quand il y a aussi des lettres latines à expliquer.
                Demo(round, (LocalRoom.current * if (round.legend == null) 0.42f else 0.32f).coerceIn(150.dp, 252.dp))
                Text(stringResource(title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LouraIcon(LouraIcon.SANDGLASS, size = 28.dp)
                    MetaLine(stringResource(R.string.speed_seconds, (SpeedSession.LIMIT_MS / 1000).toInt()), stringResource(R.string.speed_questions, round.questions.size), style = MaterialTheme.typography.titleMedium)
                }
                Text(stringResource(goal), Modifier.widthIn(max = 380.dp).padding(top = 4.dp), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                RoundStatus(round, best)
                round.legend?.let { Legend(it, reading) }
                if (best != null) Text(stringResource(R.string.speed_best, best, round.questions.size), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
            }
        }
        Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) { LouraButton(stringResource(R.string.reading_start), onClick = onStart, modifier = Modifier.fillMaxWidth()) }
    }
}

/** Validée, ou ce qu'il faut pour la valider. */
@Composable
internal fun RoundStatus(round: SpeedRound, best: Int?) {
    val scheme = MaterialTheme.colorScheme
    if (best != null && best >= round.game.toPass) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CheckMark(22.dp, scheme.primary, scheme.onPrimary)
        Text(stringResource(R.string.speed_passed), style = MaterialTheme.typography.titleMedium)
    } else Text(stringResource(R.string.speed_to_pass, round.game.toPass), Modifier.widthIn(max = 380.dp), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
}

/** Les points sous les lettres latines, à toucher pour les entendre. */
@Composable
private fun Legend(legend: SpeedLegend, reading: Reading) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.widthIn(max = 420.dp).padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        legend.text?.let { Text(it, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center) }
        EvenRow(8.dp, columns = legend.tiles.size) {
            legend.tiles.forEach { tile ->
                Surface(onClick = { reading.play(tile.sound) }, shape = TileShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
                    Column(Modifier.padding(horizontal = 6.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        SpeakerGlyph(22.dp, body = Brand.Emerald, waves = AppTheme.colors.gold, description = stringResource(R.string.listen))
                        LatinName(tile.latin, style = MaterialTheme.typography.titleLarge)
                        Phonetic(tile.ipa, size = 13.sp)
                        tile.caption?.let { Caption(it) }
                    }
                }
            }
        }
    }
}

/** L'écran de jeu en miniature, qui se joue tout seul : la question arrive, et une main touche la bonne case. */
@Composable
private fun Demo(round: SpeedRound, height: Dp) {
    val scheme = MaterialTheme.colorScheme
    val examples = remember(round) { round.questions.shuffled().take(3).map { q -> q to (listOf(q.right) + q.others.take(3)).shuffled() } }
    var example by remember { mutableIntStateOf(0) }
    val at = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            at.snapTo(0f)
            at.animateTo(1f, tween(2800, easing = LinearEasing))
            example++
        }
    }
    val (question, choices) = examples[example.mod(examples.size)]
    val touched by remember { derivedStateOf { at.value > 0.56f } }
    val unit = height / 252
    // Les tailles suivent celle du dessin, pas les réglages de texte.
    CompositionLocalProvider(LocalReadingPrefs provides LocalReadingPrefs.current.drawn()) { Surface(shape = RoundedCornerShape(26.dp), color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), shadowElevation = 2.dp, modifier = Modifier.clearAndSetSemantics {}) {
        Column(Modifier.padding(unit * 12), verticalArrangement = Arrangement.spacedBy(unit * 8)) {
            Box(Modifier.size(unit * 212, unit * 104).clip(RoundedCornerShape(unit * 20)).background(boardBrush()), contentAlignment = Alignment.Center) {
                if (round.game == SpeedGame.SOUND) Script(question.right.ar!!, exactly(unit * 46), color = Color.White)
                else Speaker(unit * 46) { (at.value / 0.42f).takeIf { it <= 1f } ?: 1f }
            }
            choices.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(unit * 8)) {
                    row.forEach { answer ->
                        val right = answer == question.right
                        val lit = right && touched
                        Box(
                            Modifier.size(unit * 102, unit * 54).answerAnimation(if (lit) ChoiceState.CORRECT else ChoiceState.IDLE)
                                .background(if (lit) AppTheme.colors.correct else scheme.background, RoundedCornerShape(unit * 14))
                                .drawBehind { if (right) finger((at.value - 0.40f) / 0.26f) },
                            contentAlignment = Alignment.Center,
                        ) {
                            val ink = if (lit) Color.White else scheme.onSurface
                            if (round.game == SpeedGame.SOUND) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(unit * 6)) {
                                    SpeakerGlyph(unit * 18, body = if (lit) Color.White else Brand.Emerald, waves = AppTheme.colors.gold)
                                    Text(answer.latin.orEmpty(), style = MaterialTheme.typography.titleMedium.copy(fontSize = exactly(unit * 19)), color = ink, maxLines = 1)
                                }
                            } else Script(answer.ar!!, exactly(unit * if (round.game == SpeedGame.WORD) 21 else 29), color = ink)
                        }
                    }
                }
            }
        }
    } }
}

/** Le doigt qui touche une case : un rond d'or qui se referme sur elle. */
private fun DrawScope.finger(t: Float) {
    if (t !in 0f..1f) return
    val center = Offset(size.width * 0.72f, size.height * 0.74f)
    val r = size.height * (0.52f - 0.24f * t.coerceAtMost(0.7f) / 0.7f)
    drawCircle(Brand.Gold.copy(alpha = 0.30f), r, center)
    drawCircle(Brand.Gold, r, center, style = Stroke(size.height * 0.05f))
}

// ---------------------------------------------------------------- le jeu

@Composable
private fun boardBrush(): Brush = Brush.linearGradient(listOf(Brand.Emerald, Brand.EmeraldDeep))

@Composable
private fun Play(vm: SpeedViewModel, round: SpeedRound, reading: Reading) {
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    // Change chaque fois que la question se fait entendre : le haut-parleur envoie une onde.
    var heard by remember { mutableIntStateOf(0) }
    val hear: () -> Unit = {
        reading.play(vm.turn.right.sound!!)
        heard++
    }
    LaunchedEffect(vm.played) { if (vm.fresh) sounds.play(SoundEffects.Effect.START) }
    LaunchedEffect(vm.played, vm.index) {
        if (round.game == SpeedGame.SOUND) return@LaunchedEffect
        // La toute première laisse d'abord le sablier se retourner : son bruit couvrirait la lettre.
        if (vm.index == 0) delay(START_MS)
        hear()
    }
    LaunchedEffect(vm.played, vm.index, vm.chosen) {
        val chosen = vm.chosen ?: return@LaunchedEffect
        val right = chosen == vm.turn.right
        if (round.game == SpeedGame.SOUND) reading.play(vm.turn.right.sound!!) else if (!right) {
            delay(320)
            hear()
        }
        delay(if (right) RIGHT_MS else WRONG_MS - if (round.game == SpeedGame.SOUND) 0 else 320)
        vm.next()
    }
    val choose = { answer: SpeedAnswer ->
        when (vm.answer(answer)) {
            // De bonne réponse en bonne réponse, le coup de bois monte un peu.
            true -> {
                sounds.play(SoundEffects.Effect.PAIR, pitch = 1f + 0.045f * (vm.marks.takeLastWhile { it }.size - 1).coerceAtMost(9))
                haptics.tick()
            }
            false -> {
                sounds.play(SoundEffects.Effect.WRONG)
                haptics.error()
            }
            null -> Unit
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), contentAlignment = Alignment.Center) {
        val card = ((maxHeight - 150.dp - 26.dp) / 2).coerceIn(76.dp, 166.dp)
        Column(Modifier.widthIn(max = 520.dp)) {
            Board(vm, round, heard, onHear = hear.takeIf { round.game != SpeedGame.SOUND }, Modifier.weight(1f).fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            Answers(vm, round.game, card, reading, choose)
        }
    }
}

/** Le tableau : ce qu'on entend, ou ce qu'on voit, et la manche qui s'écrit. */
@Composable
private fun Board(vm: SpeedViewModel, round: SpeedRound, heard: Int, onHear: (() -> Unit)?, modifier: Modifier) {
    val wave = remember { Animatable(1f) }
    LaunchedEffect(heard) {
        if (heard == 0) return@LaunchedEffect
        wave.snapTo(0f)
        wave.animateTo(1f, tween(1000, easing = LinearEasing))
    }
    Column(
        modifier.clip(RoundedCornerShape(28.dp)).background(boardBrush()).then(if (onHear != null) Modifier.clickable(onClick = onHear) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val room = maxHeight
            if (onHear != null) Speaker((room * 0.42f).coerceIn(56.dp, 124.dp), description = stringResource(R.string.listen)) { wave.value }
            else AnimatedContent(
                vm.index,
                // La page avance dans le sens de l'écriture : la lettre suivante vient de la gauche.
                transitionSpec = { (slideInHorizontally(tween(200, easing = FastOutSlowInEasing)) { -it / 5 } + fadeIn(tween(150))) togetherWith (slideOutHorizontally(tween(160)) { it / 5 } + fadeOut(tween(110))) },
                label = "lettre",
            ) { index ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Script(vm.session.turns[index].right.ar!!, exactly((room * 0.46f).coerceIn(52.dp, 168.dp)), color = Color.White) }
            }
        }
        RoundLine(vm.marks, round.questions.size, Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp).fillMaxWidth().height(16.dp))
    }
}

/** Un haut-parleur blanc cassé, posé sur le tableau ; [wave], de 0 à 1 : l'onde qui part quand il parle. */
@Composable
private fun Speaker(size: Dp, description: String? = null, wave: () -> Float) {
    Box(
        Modifier.size(size).drawBehind {
            val t = wave()
            if (t < 1f) for (k in 0..1) {
                val at = ((t - k * 0.22f) / 0.78f).coerceIn(0f, 1f)
                if (at > 0f) drawCircle(Brand.GoldPale.copy(alpha = 0.55f * (1f - at)), this.size.minDimension / 2 * (1f + 0.75f * at), style = Stroke(3.dp.toPx() * (1f - at * 0.6f)))
            }
        }.background(IVORY, CircleShape),
        contentAlignment = Alignment.Center,
    ) { SpeakerGlyph(size * 0.54f, body = Brand.Emerald, waves = Brand.GoldDeep, description = description) }
}

private val IVORY = Color(0xFFFBF7EC)

/**
 * La manche, écrite de droite à gauche : un point d'or par bonne réponse, un trait entre deux qui se suivent, une croix pour une erreur, un point pâle pour ce qui n'a pas de réponse.
 * [until] : jusqu'où elle est écrite (l'écran du score la réécrit).
 */
@Composable
private fun RoundLine(marks: List<Boolean>, count: Int, modifier: Modifier = Modifier, until: () -> Float = { count.toFloat() }) {
    // La dernière réponse s'écrit sous les yeux : le trait avance, puis le point se pose.
    val last = remember { Animatable(1f) }
    LaunchedEffect(marks.size) {
        if (marks.isEmpty()) return@LaunchedEffect
        last.snapTo(0f)
        last.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
    }
    Canvas(modifier) {
        val radius = 5.6.dp.toPx()
        val step = (size.width - 2 * radius) / (count - 1)
        fun at(i: Int) = Offset(size.width - radius - i * step, center.y)
        for (i in 0 until count) {
            val drawn = until() - i
            val right = marks.getOrNull(i)?.takeIf { drawn > 0f }
            val grown = if (i == marks.lastIndex) last.value else 1f
            if (right == true && marks.getOrNull(i - 1) == true) {
                val from = at(i - 1)
                drawLine(Brand.Gold, from, Offset(from.x - step * grown.coerceAtMost(1f), from.y), 3.4.dp.toPx())
            }
            if (right == null) calamDot(at(i), 2.7.dp.toPx(), Color.White.copy(alpha = 0.34f))
        }
        for (i in 0 until count) {
            val right = marks.getOrNull(i)?.takeIf { until() - i > 0f } ?: continue
            val grown = if (i == marks.lastIndex) last.value else 1f
            if (right) calamDot(at(i), radius * grown, Brand.Gold) else {
                val r = 3.5.dp.toPx() * grown
                val c = at(i)
                drawLine(Color.White, Offset(c.x - r, c.y - r), Offset(c.x + r, c.y + r), 2.4.dp.toPx(), StrokeCap.Round)
                drawLine(Color.White, Offset(c.x - r, c.y + r), Offset(c.x + r, c.y - r), 2.4.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

/** Ce qu'il y a dans une case, et de quelle question : le contenu change, la case reste. */
private data class Shown(val index: Int, val answer: SpeedAnswer)

/** Les quatre cases. Au départ, elles montent l'une après l'autre ; ensuite, seul leur contenu change. */
@Composable
private fun Answers(vm: SpeedViewModel, game: SpeedGame, height: Dp, reading: Reading, onChoose: (SpeedAnswer) -> Unit) {
    val turn = vm.turn
    val chosen = vm.chosen
    val size = remember(turn) { sizeOf(turn.choices.mapNotNull { it.ar }, height) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        turn.choices.indices.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { i ->
                    val answer = turn.choices[i]
                    val state = when {
                        chosen == null -> ChoiceState.IDLE
                        answer == turn.right -> ChoiceState.CORRECT
                        answer == chosen -> ChoiceState.WRONG
                        else -> ChoiceState.DISABLED
                    }
                    val enter = remember(vm.played) { Animatable(0f) }
                    LaunchedEffect(vm.played) {
                        delay(40L * i)
                        enter.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
                    }
                    AnswerCard(state, Modifier.weight(1f).height(height).graphicsLayer {
                        translationY = (1f - enter.value) * 90.dp.toPx()
                        alpha = enter.value.coerceIn(0f, 1f)
                    }, onClick = { onChoose(answer) }) {
                        AnimatedContent(
                            Shown(vm.index, answer),
                            transitionSpec = { (fadeIn(tween(140)) + scaleIn(tween(180), initialScale = 0.82f)) togetherWith fadeOut(tween(70)) },
                            contentAlignment = Alignment.Center,
                            label = "réponse",
                        ) { (index, shown) ->
                            // Ce qui s'en va garde l'encre qu'il avait : la question suivante est déjà là.
                            val held = remember { arrayOf(state) }
                            if (index == vm.index) held[0] = state
                            if (game == SpeedGame.SOUND) SoundAnswer(shown, held[0]) { reading.play(shown.sound!!) }
                            else Script(shown.ar!!, exactly(size), color = held[0].ink())
                        }
                    }
                }
            }
        }
    }
}

/** Une taille de texte à la mesure de sa case, qui ne grandit pas avec le réglage du téléphone : elle en déborderait. */
@Composable
private fun exactly(size: Dp): TextUnit = with(LocalDensity.current) { size.toSp() }

/** La taille de l'arabe dans les cases : une lettre remplit la sienne, un mot un peu moins. */
private fun sizeOf(options: List<String>, height: Dp): Dp {
    val wide = when (options.maxOfOrNull { it.length } ?: 1) {
        in 0..4 -> 64.dp
        in 5..7 -> 48.dp
        in 8..10 -> 42.dp
        else -> 36.dp
    }
    return minOf(wide, height * 0.44f)
}

/** Une case : verte quand c'est juste, rouge quand on s'est trompé ; les autres s'effacent. */
@Composable
private fun AnswerCard(state: ChoiceState, modifier: Modifier, onClick: () -> Unit, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val colors = AppTheme.colors
    val lit = state == ChoiceState.CORRECT || state == ChoiceState.WRONG
    // La couleur de la réponse tombe d'un coup, sous le doigt ; elle s'en va en fondu.
    val target = if (state == ChoiceState.CORRECT) colors.correct else if (state == ChoiceState.WRONG) colors.wrong else scheme.surface
    val fading by animateColorAsState(target, if (lit) snap() else tween(160), label = "case")
    Surface(
        onClick = onClick,
        // Elle reste au contact du doigt : répondre deux fois ne fait rien, mais une case éteinte clignoterait.
        modifier = modifier.answerAnimation(state),
        shape = RoundedCornerShape(22.dp),
        color = if (lit) target else fading,
        border = BorderStroke(1.5.dp, if (lit) Color.Transparent else scheme.outline),
    ) { Box(contentAlignment = Alignment.Center) { content() } }
}

/** L'encre de ce qu'il y a dans une case. */
@Composable
private fun ChoiceState.ink(): Color = when (this) {
    ChoiceState.CORRECT, ChoiceState.WRONG -> Color.White
    ChoiceState.DISABLED -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    else -> MaterialTheme.colorScheme.onSurface
}

/** Un son à choisir : son haut-parleur pour l'écouter, et comment un Français l'écrirait, pour aller vite. */
@Composable
private fun SoundAnswer(answer: SpeedAnswer, state: ChoiceState, onListen: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val lit = state == ChoiceState.CORRECT || state == ChoiceState.WRONG
    val faded = state == ChoiceState.DISABLED
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Surface(onClick = onListen, shape = CircleShape, color = if (lit) Color.White.copy(alpha = 0.22f) else Brand.Emerald.copy(alpha = if (faded) 0.35f else 1f)) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { SpeakerGlyph(24.dp, body = Color.White, waves = Brand.Gold, description = stringResource(R.string.listen)) }
        }
        // Un gros texte grandit un peu, pas au point de sortir de la case.
        val zoom = LocalDensity.current.fontScale.coerceAtMost(1.25f)
        LatinName(answer.latin.orEmpty(), Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.headlineSmall.copy(color = state.ink(), fontSize = exactly(25.dp * zoom), lineHeight = exactly(30.dp * zoom)))
        Phonetic(answer.ipa, size = exactly(14.dp * zoom), color = if (lit) Color.White else scheme.onSurfaceVariant.copy(alpha = if (faded) 0.35f else 1f))
    }
}

// ---------------------------------------------------------------- le coin : le temps et la série

/** Le sablier et les secondes qui restent. On le retourne au départ ; dans les dernières secondes, le sable rougit et le nombre bat. */
@Composable
private fun Countdown(vm: SpeedViewModel) {
    val sounds = LocalAppContainer.current.sounds
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val seconds by remember(vm) { derivedStateOf { ((vm.remaining + 999) / 1000).toInt() } }
    val late = seconds <= LAST_SECONDS
    val flip = remember(vm.played) { Animatable(if (vm.fresh) 0f else 1f) }
    LaunchedEffect(vm.played) { flip.animateTo(1f, tween(620, easing = FastOutSlowInEasing)) }
    val beat = remember { Animatable(1f) }
    LaunchedEffect(seconds) {
        if (!late || seconds == 0) return@LaunchedEffect
        if (seconds <= HEARD_SECONDS) sounds.play(SoundEffects.Effect.TICK)
        beat.snapTo(1.24f)
        beat.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }
    val fall by rememberInfiniteTransition(label = "sable").animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "grains")
    val sand by animateColorAsState(if (late) colors.fire else colors.gold, tween(400), label = "sable")
    val description = stringResource(R.string.speed_seconds, seconds)
    Row(Modifier.padding(end = 10.dp).clearAndSetSemantics { contentDescription = description }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Hourglass(
            40.dp, HourglassFrame, if (colors.dark) Color.White.copy(alpha = 0.10f) else scheme.surface, sand = { sand },
            spent = { if (flip.value < 1f) 1f else 1f - vm.remaining / SpeedSession.LIMIT_MS.toFloat() },
            turn = { if (flip.value < 1f) 180f * flip.value else 0f },
            fall = { if (flip.value < 1f) null else fall },
        )
        Box(Modifier.widthIn(min = 36.dp).scale(beat.value), contentAlignment = Alignment.Center) {
            Text("$seconds", style = MaterialTheme.typography.headlineSmall, color = if (late) colors.text(colors.fire) else scheme.onBackground)
        }
    }
}

/** La flamme et le nombre de bonnes réponses d'affilée. */
@Composable
private fun Streak(count: Int) {
    AnimatedVisibility(count >= STREAK_FROM, enter = scaleIn(spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)) + fadeIn(), exit = scaleOut(tween(120)) + fadeOut(tween(120))) {
        val pop = remember { Animatable(1f) }
        LaunchedEffect(count) {
            pop.snapTo(1.25f)
            pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
        }
        val shown = remember { mutableIntStateOf(count) }
        // En s'éteignant, elle garde son dernier nombre.
        if (count >= STREAK_FROM) shown.intValue = count
        Row(Modifier.scale(pop.value), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            LouraIcon(LouraIcon.FLAME, size = 28.dp)
            Text("${shown.intValue}", style = MaterialTheme.typography.titleLarge)
        }
    }
}

// ---------------------------------------------------------------- le score

/** La manche est finie : le score, ce qu'il faut réentendre, et rejouer si l'on veut. */
@Composable
private fun End(vm: SpeedViewModel, lesson: ReadingLesson, round: SpeedRound, reading: Reading, best: Int?, onClose: () -> Unit, onNextLesson: (String) -> Unit) {
    val container = LocalAppContainer.current
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val haptics = rememberHaptics()
    val session = remember { vm.session }
    val count = session.turns.size
    val record = best != null && session.score > best
    val toPass = round.game.toPass
    // Une manche validée le reste, même si l'on fait moins bien ensuite.
    val before = best != null && best >= toPass
    // La manche parfaite, le record battu, et la première fois qu'on la valide.
    val feast = session.score == count || record || (session.passed && !before)
    val written = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        container.sounds.play(if (session.timeUp) SoundEffects.Effect.TIME else SoundEffects.Effect.COMPLETE)
        haptics.success()
        delay(260)
        written.animateTo(count.toFloat(), tween(900, easing = FastOutSlowInEasing))
        if (session.timeUp && feast) container.sounds.play(SoundEffects.Effect.COMPLETE)
    }
    val progress = rememberProgress(reading.course)
    var today by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        container.progress.idle()
        today = lessonsToday(container, reading.course)
        container.badges.evaluate()
    }
    val next = progress?.let { reading.course.next(it.done + lesson.id) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            CentredScroll(Modifier.weight(1f)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column(
                        Modifier.widthIn(max = 520.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(boardBrush()).padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            if (session.timeUp) stringResource(R.string.speed_time_up) else stringResource(R.string.speed_done_in, ((session.elapsed + 500) / 1000).toInt()),
                            style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.86f), textAlign = TextAlign.Center,
                        )
                        Score(session, count, written = { written.value })
                        if (session.passed) Passed { session.answers.take(written.value.toInt()).count { it } >= toPass }
                        else if (!before) Text(stringResource(R.string.speed_to_pass, toPass), Modifier.padding(bottom = 14.dp), style = MaterialTheme.typography.bodyLarge, color = Color.White, textAlign = TextAlign.Center)
                        if (record) {
                            Text(
                                stringResource(R.string.speed_new_best),
                                Modifier.padding(bottom = 16.dp).drawBehind { calamStroke(0f, size.width - size.height * CALAM_LEAN, Brand.Gold) }.padding(horizontal = 22.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.titleLarge, color = Brand.EmeraldDeep,
                            )
                        } else if (best != null) {
                            Text(stringResource(R.string.speed_best, best, count), Modifier.padding(bottom = 14.dp), style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.86f))
                        }
                        RoundLine(session.answers, count, Modifier.fillMaxWidth().height(16.dp), until = { written.value })
                        if (session.bestStreak >= STREAK_FROM) Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LouraIcon(LouraIcon.FLAME, size = 24.dp)
                            Text(stringResource(R.string.speed_streak, session.bestStreak), style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                    if (session.missed.isNotEmpty()) Missed(session, round, reading)
                }
            }
            // Rejouer d'abord, tant que la manche n'est pas validée ; ensuite, la suite.
            val onward: Pair<Int, () -> Unit> = if (next != null && today < ENOUGH_FOR_TODAY) R.string.reading_end_next to { onNextLesson(next.id) } else R.string.speed_finish to onClose
            val again = !session.passed && !before
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                LouraButton(stringResource(if (again) R.string.speed_again else onward.first), onClick = if (again) vm::start else onward.second, modifier = Modifier.fillMaxWidth())
                QuietButton(onClick = if (again) onward.second else vm::start) { Text(stringResource(if (again) onward.first else R.string.speed_again)) }
            }
        }
        if (feast) Confetti(listOf(scheme.primary, colors.gold, colors.dialogue, colors.grammar, colors.correct, scheme.secondary), Modifier.fillMaxSize(), count = if (session.score == count) 150 else 70)
    }
}

/** « Manche validée » : la coche arrive quand le score, qui monte, atteint ce qu'il faut ; sa place est gardée. */
@Composable
private fun Passed(reached: () -> Boolean) {
    val there by remember { derivedStateOf(reached) }
    val pop by animateFloatAsState(if (there) 1f else 0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium), label = "validée")
    Row(
        Modifier.padding(bottom = 14.dp).graphicsLayer { scaleX = 0.6f + 0.4f * pop; scaleY = 0.6f + 0.4f * pop; alpha = pop.coerceIn(0f, 1f) },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CheckMark(28.dp, Color.White, Brand.Emerald)
        Text(stringResource(R.string.speed_passed), style = MaterialTheme.typography.titleLarge, color = Color.White)
    }
}

/** Le nombre de bonnes réponses, qui monte pendant que la manche se réécrit. */
@Composable
private fun Score(session: SpeedSession, count: Int, written: () -> Float) {
    val shown by remember { derivedStateOf { session.answers.take(written().toInt()).count { it } } }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("$shown", Modifier.alignByBaseline(), style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 84.sp, lineHeight = 96.sp), color = Brand.GoldPale)
        Text(stringResource(R.string.speed_out_of, count), Modifier.alignByBaseline(), style = MaterialTheme.typography.headlineSmall, color = Color.White)
    }
}

/** Ce qu'on a manqué : on le touche pour l'entendre. */
@Composable
private fun Missed(session: SpeedSession, round: SpeedRound, reading: Reading) {
    Text(stringResource(R.string.speed_missed), style = MaterialTheme.typography.titleLarge)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            session.missed.forEach { q ->
                val scheme = MaterialTheme.colorScheme
                Surface(onClick = { reading.play(q.right.sound!!) }, shape = TileShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
                    Row(Modifier.heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Script(q.right.ar!!, if (q.right.ar!!.length > 6) 30.sp else 38.sp)
                        if (round.game == SpeedGame.SOUND) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LatinName(q.right.latin.orEmpty(), style = MaterialTheme.typography.titleMedium)
                            Phonetic(q.right.ipa, size = 13.sp)
                        }
                        SpeakerGlyph(22.dp, body = Brand.Emerald, waves = AppTheme.colors.gold, description = stringResource(R.string.listen))
                    }
                }
            }
        }
    }
}
