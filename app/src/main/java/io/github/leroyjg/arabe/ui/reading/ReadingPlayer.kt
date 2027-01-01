package io.github.leroyjg.arabe.ui.reading

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.data.SessionFacts
import io.github.leroyjg.arabe.reading.AskScreen
import io.github.leroyjg.arabe.reading.BuildScreen
import io.github.leroyjg.arabe.reading.FormsScreen
import io.github.leroyjg.arabe.reading.InkVerdict
import io.github.leroyjg.arabe.reading.LetterScreen
import io.github.leroyjg.arabe.reading.ListenScreen
import io.github.leroyjg.arabe.reading.MouthScreen
import io.github.leroyjg.arabe.reading.NoteScreen
import io.github.leroyjg.arabe.reading.ReadScreen
import io.github.leroyjg.arabe.reading.ReadingExercise
import io.github.leroyjg.arabe.reading.ReadingLesson
import io.github.leroyjg.arabe.reading.ReadingScreen
import io.github.leroyjg.arabe.reading.ReadingSession
import io.github.leroyjg.arabe.reading.SameScreen
import io.github.leroyjg.arabe.reading.SeeScreen
import io.github.leroyjg.arabe.reading.TraceScreen
import io.github.leroyjg.arabe.reading.WordScreen
import io.github.leroyjg.arabe.reading.WriteScreen
import io.github.leroyjg.arabe.ui.AppIcons
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.activity.SpeakerGlyph
import io.github.leroyjg.arabe.ui.activity.rememberReadingTimer
import io.github.leroyjg.arabe.ui.report.ReportProblemDialog
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand

/** Ce qui reste d'une leçon terminée. */
class LessonResult(val score: Double, val firstTryCorrect: Int, val exerciseCount: Int, val bestStreak: Int)

/** Une leçon de « L'alphabet arabe » en cours ; elle survit à la rotation de l'écran. */
class ReadingLessonViewModel(lesson: ReadingLesson, private val onFinished: (LessonResult) -> Unit) : ViewModel() {
    private val session = ReadingSession(lesson.screens)

    /** Change à chaque écran, même quand le même revient. */
    var turn by mutableIntStateOf(0)
        private set
    var screen by mutableStateOf<ReadingScreen?>(session.current)
        private set

    /** Nul tant qu'on n'a pas répondu. */
    var correct by mutableStateOf<Boolean?>(null)
        private set

    /** Combien d'erreurs avant de réussir, dans un jeu où l'on se corrige en route (toucher les cases, relier, ranger). */
    var slips by mutableIntStateOf(0)
        private set
    var result by mutableStateOf<LessonResult?>(null)
        private set
    val progress: Float get() = if (turn >= 0) session.progress else 0f
    val isRetry: Boolean get() = session.isRetry

    fun answer(right: Boolean, slips: Int = 0) {
        if (correct != null) return
        this.slips = slips
        correct = right
        session.answered(right)
    }

    /** Des lettres écrites à la main ; ratées, [again] reviendra à la fin. */
    fun drawn(from: ReadingScreen, right: Boolean, again: ReadingScreen) {
        if (screen !== from) return
        session.answered(right, again)
        next()
    }

    fun next() {
        session.next()
        correct = null
        turn++
        screen = session.current
        if (session.finished && result == null) {
            result = LessonResult(session.score, session.firstTryCorrect, session.exerciseCount, session.bestStreak).also(onFinished)
        }
    }
}

/** Une leçon, écran par écran. */
@Composable
fun ReadingLessonScreen(lessonId: String, onClose: () -> Unit, onNextLesson: (String) -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithReading { reading ->
            val container = LocalAppContainer.current
            val lesson = reading.course.lesson(lessonId)
            if (lesson == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.activity_not_found)) }
                return@WithReading
            }
            lesson.round?.let { round ->
                SpeedRoundScreen(lesson, round, reading, onClose, onNextLesson)
                return@WithReading
            }
            val vm: ReadingLessonViewModel = viewModel(key = "lire-$lessonId") {
                ReadingLessonViewModel(lesson) { r ->
                    val finishedAt = container.progress.record(
                        activityId = lesson.id,
                        score = r.score,
                        firstTryCorrect = r.firstTryCorrect,
                        exerciseCount = r.exerciseCount,
                        xp = 0,
                        passed = true,
                    )
                    container.review.afterReadingLesson(reading.course, lesson)
                    container.badges.afterSession(SessionFacts(SessionFacts.Kind.LESSON, finishedAt, r.bestStreak))
                }
            }
            DisposableEffect(vm.turn) { onDispose { reading.stop() } }
            if (vm.result != null) {
                LessonEnd(reading, lesson, rememberProgress(reading.course)?.done.orEmpty() + lesson.id, onClose, onNextLesson)
                return@WithReading
            }
            LessonPlayer(vm, reading, remember(lessonId) { reading.course.metUpTo(lessonId) }, onClose)
        }
    }
}

@Composable
private fun LessonPlayer(vm: ReadingLessonViewModel, reading: Reading, known: Set<String>, onClose: () -> Unit) {
    val touches = rememberReadingTimer()
    var confirmQuit by rememberSaveable { mutableStateOf(false) }
    var report by rememberSaveable { mutableStateOf(false) }
    BackHandler { confirmQuit = true }
    if (confirmQuit) QuitDialog(R.string.reading_quit, onStay = { confirmQuit = false }, onQuit = onClose)
    if (report) ReportProblemDialog(screenId = vm.screen?.id, onDismiss = { report = false })
    val screen = vm.screen ?: return
    // Un écran qui montre est prêt tout de suite, sauf le tracé et la lecture ; un exercice à vérifier donne son geste.
    var ready by remember(vm.turn) { mutableStateOf(screen !is TraceScreen && screen !is WriteScreen && screen !is WordScreen && screen !is ReadScreen) }
    var check by remember(vm.turn) { mutableStateOf<(() -> Unit)?>(null) }
    var step by remember(vm.turn) { mutableStateOf<TraceStep?>(null) }
    Column(Modifier.fillMaxSize().then(touches).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        SessionTopBar(vm.progress, onClose = { confirmQuit = true }, onReport = { report = true })
        key(vm.turn) {
            CentredScroll(Modifier.weight(1f)) {
                if (vm.isRetry) {
                    Text(stringResource(R.string.retry_badge), style = MaterialTheme.typography.labelMedium, color = AppTheme.colors.text(AppTheme.colors.remark), modifier = Modifier.padding(bottom = 8.dp))
                }
                when (screen) {
                    is NoteScreen -> NoteContent(screen, reading)
                    is LetterScreen -> LetterContent(screen, reading, vm.turn)
                    is MouthScreen -> MouthContent(screen, reading, vm.turn)
                    is FormsScreen -> FormsContent(screen, reading)
                    is TraceScreen -> TraceContent(screen, reading, vm.turn, known, onReady = { ready = true }, onTraced = { missed -> vm.drawn(screen, missed.isEmpty(), screen.copy(forms = missed)) }, onStep = { step = it })
                    is WriteScreen -> WriteContent(screen, reading, vm.turn, onStep = { step = it }, onWritten = vm::next)
                    is WordScreen -> WordContent(screen, reading, vm.turn, above = if (vm.isRetry) 26.dp else 0.dp, onStep = { step = it }) { right -> vm.drawn(screen, right, screen) }
                    is ReadScreen -> ReadContent(screen, reading, onReady = { ready = true })
                    is ReadingExercise -> ExerciseContent(screen, reading, vm.turn, Answering(vm.correct != null, { vm.answer(it) }, { vm.answer(it == 0, slips = it) }) { check = it })
                }
            }
        }
        LessonBottom(vm, screen, reading, ready, check, step)
    }
}

/** Le bas de l'écran : « Continuer », « Vérifier », ou la correction. */
@Composable
private fun LessonBottom(vm: ReadingLessonViewModel, screen: ReadingScreen, reading: Reading, ready: Boolean, check: (() -> Unit)?, step: TraceStep?) {
    val correct = vm.correct
    AnswerFeel(correct?.let { it || vm.slips > 0 })
    val praise = stringArrayResource(R.array.praise)
    val ink = step?.verdict
    if (ink != null) {
        val right = ink is InkVerdict.Right
        Correction(tone(right), title = if (right) praise[vm.turn.mod(praise.size)] else stringResource(R.string.feedback_wrong), onContinue = step.run) { InkDetail(ink, step.mine) }
        return
    }
    if (correct != null) {
        Correction(
            if (vm.slips > 0) Tone.SLIPPED else tone(correct),
            title = when {
                correct -> praise[vm.turn.mod(praise.size)]
                vm.slips > 0 -> pluralStringResource(R.plurals.feedback_match_mistakes, vm.slips, vm.slips)
                else -> stringResource(R.string.feedback_wrong)
            },
            onContinue = vm::next,
        ) { CorrectionDetail(screen as ReadingExercise, reading, correct) }
        return
    }
    val exercise = screen is ReadingExercise
    // Choisir suffit pour répondre : pas de bouton tant qu'il n'y a rien à vérifier.
    if (exercise && screen !is SeeScreen && screen !is BuildScreen) return
    step?.judge?.let { judge ->
        JudgeButtons(stringResource(R.string.no), stringResource(R.string.yes), onNo = { judge(false) }, onYes = { judge(true) }, question = stringResource(R.string.reading_word_right))
        return
    }
    val label = step?.label ?: if (exercise || (screen is TraceScreen && screen.memory)) R.string.check else if (screen is WordScreen) R.string.reading_compare else R.string.continue_
    val act = if (exercise) check else if (step != null) step.run.takeIf { step.ready } else vm::next.takeIf { ready }
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
        LouraButton(stringResource(label), onClick = { act?.invoke() }, modifier = Modifier.fillMaxWidth(), enabled = act != null)
    }
}

/** Ce que la correction rappelle : la bonne réponse après une erreur, et une phrase d'explication. */
@Composable
private fun CorrectionDetail(screen: ReadingExercise, reading: Reading, correct: Boolean) {
    val (answer, sound, explain) = when (screen) {
        is ListenScreen -> Triple(screen.answer, screen.sound, screen.explain)
        is SeeScreen -> Triple(screen.ar, screen.answer, screen.explain)
        is BuildScreen -> Triple(screen.word, screen.word, screen.fr)
        is SameScreen -> Triple(null, null, screen.explain ?: stringResource(if (screen.same) R.string.reading_was_same else R.string.reading_was_different))
        is AskScreen -> Triple(screen.answer.takeIf { screen.arabic }, null, screen.explain)
        else -> Triple(null, null, null)
    }
    if (answer != null && (!correct || screen is BuildScreen)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (sound != null) MiniSpeaker { reading.play(sound) }
            Script(answer, if (answer.length > 12) 26.sp else 34.sp)
        }
    }
    if (explain != null && (screen !is SameScreen || !correct || screen.explain != null)) {
        Prose(explain, style = MaterialTheme.typography.bodyLarge, align = TextAlign.Start)
    }
}

// ---------------------------------------------------------------- partagé avec Réviser

/** La hauteur du milieu de l'écran, entre la barre du haut et le bouton du bas ([CentredScroll]). */
val LocalRoom = compositionLocalOf { 600.dp }

/** Le milieu d'un écran : il défile s'il est long ; court, il se tient au milieu, un peu plus haut que le centre. */
@Composable
fun CentredScroll(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val room = maxHeight
        CompositionLocalProvider(LocalRoom provides room) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Column(Modifier.fillMaxWidth().heightIn(min = room).padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 40.dp), verticalArrangement = Arrangement.Center, content = content)
            }
        }
    }
}

@Composable
fun MiniSpeaker(onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.background(Brand.Emerald, CircleShape).size(40.dp)) {
        SpeakerGlyph(23.dp, body = Color.White, waves = Brand.Gold, description = stringResource(R.string.listen))
    }
}

/** Le bruitage et la vibration d'une réponse. */
@Composable
fun AnswerFeel(correct: Boolean?) {
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    LaunchedEffect(correct) {
        when (correct) {
            true -> {
                sounds.play(SoundEffects.Effect.CORRECT)
                haptics.success()
            }
            false -> {
                sounds.play(SoundEffects.Effect.WRONG)
                haptics.error()
            }
            null -> Unit
        }
    }
}

@Composable
fun QuitDialog(message: Int, onStay: () -> Unit, onQuit: () -> Unit) {
    AlertDialog(
        onDismissRequest = onStay,
        title = { Text(stringResource(R.string.quit_title)) },
        text = { Text(stringResource(message)) },
        confirmButton = { QuietButton(onClick = onQuit) { Text(stringResource(R.string.quit_confirm)) } },
        dismissButton = { QuietButton(onClick = onStay) { Text(stringResource(R.string.quit_cancel)) } },
    )
}

@Composable
fun SessionTopBar(progress: Float, onClose: () -> Unit, onReport: () -> Unit) {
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
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onReport) { Icon(AppIcons.Flag, contentDescription = stringResource(R.string.report_title), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Juste, réussi après s'être corrigé en route, ou faux. */
enum class Tone { RIGHT, SLIPPED, WRONG }

fun tone(right: Boolean) = if (right) Tone.RIGHT else Tone.WRONG

/** Le panneau de correction, vert, doré ou rouge, avec son bouton. */
@Composable
fun Correction(tone: Tone, title: String, onContinue: () -> Unit, detail: @Composable () -> Unit) {
    val colors = AppTheme.colors
    val (accent, container) = when (tone) {
        Tone.RIGHT -> colors.correct to colors.correctContainer
        Tone.SLIPPED -> colors.remark to colors.remarkContainer
        Tone.WRONG -> colors.wrong to colors.wrongContainer
    }
    val pop = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(visible, enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn()) {
        Column(
            Modifier.fillMaxWidth()
                .background(container, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(34.dp).scale(pop.value).background(accent, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(if (tone == Tone.WRONG) Icons.Filled.Close else Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = colors.text(accent))
            }
            detail()
            Spacer(Modifier.height(2.dp))
            LouraButton(stringResource(R.string.continue_), onClick = onContinue, modifier = Modifier.fillMaxWidth(), color = accent, onColor = Color.White)
        }
    }
}

/** L'en-tête d'un écran plein, sous la barre d'état. */
fun Modifier.fullScreen(): Modifier = this.statusBarsPadding().navigationBarsPadding()
