package io.github.leroyjg.arabe.ui.reading

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.data.ProgressRepository
import io.github.leroyjg.arabe.data.ReviewRepository
import io.github.leroyjg.arabe.data.SessionFacts
import io.github.leroyjg.arabe.reading.DrawQuestion
import io.github.leroyjg.arabe.reading.PickQuestion
import io.github.leroyjg.arabe.reading.ReadingCard
import io.github.leroyjg.arabe.reading.ReadingPlanner
import io.github.leroyjg.arabe.reading.ReadingQuestion
import io.github.leroyjg.arabe.reading.ReadingStage
import io.github.leroyjg.arabe.reading.SayQuestion
import io.github.leroyjg.arabe.reading.Sign
import io.github.leroyjg.arabe.reading.showsName
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.GradedKey
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.LouraTrophy
import io.github.leroyjg.arabe.ui.OutlineButton
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.activity.ChoiceCard
import io.github.leroyjg.arabe.ui.activity.ChoiceState
import io.github.leroyjg.arabe.ui.activity.EvenRow
import io.github.leroyjg.arabe.ui.activity.rememberReadingTimer
import io.github.leroyjg.arabe.ui.report.ReportProblemDialog
import io.github.leroyjg.arabe.ui.text.shrinkToFit
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlin.random.Random

/** Une séance de Réviser les lettres. Une carte ratée revient une fois, à la fin, sans être notée de nouveau. */
class LettersSession(questions: List<ReadingQuestion>, private val review: ReviewRepository, private val onFinished: (right: Int, total: Int, bestStreak: Int) -> Unit) : ViewModel() {
    private val queue = questions.toMutableList()
    private val total = questions.size
    private val graded = mutableSetOf<String>()
    private var right = 0
    private var streak = 0
    private var bestStreak = 0

    var turn by mutableIntStateOf(0)
        private set
    val question: ReadingQuestion? get() = if (turn >= 0) queue.getOrNull(turn) else null
    val progress: Float get() = if (queue.isEmpty()) 1f else turn.toFloat() / queue.size
    val score: Pair<Int, Int> get() = right to total

    /** La réponse à la carte en cours. [hinted] : l'élève s'est aidé du schéma. */
    fun answer(known: Boolean, hinted: Boolean = false) {
        val q = question ?: return
        if (q.card.key in graded) return
        graded += q.card.key
        if (known) right++ else queue += q
        streak = if (known) streak + 1 else 0
        bestStreak = maxOf(bestStreak, streak)
        review.afterReview(listOf(GradedKey(q.card.key, CardKind.READING, if (!known) Grade.AGAIN else if (hinted) Grade.HARD else Grade.GOOD)))
    }

    fun next() {
        turn++
        if (turn == queue.size) onFinished(right, total, bestStreak)
    }
}

@Composable
fun LettersReviewScreen(onClose: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithReading { reading ->
            val container = LocalAppContainer.current
            val completed by container.progress.completed.collectAsStateWithLifecycle(initialValue = null)
            val cards by container.review.cards.collectAsStateWithLifecycle(initialValue = null)
            val done = completed
            val memory = cards
            if (done == null || memory == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithReading
            }
            // Composée une fois, à l'ouverture : les cartes notées en route ne la changent pas.
            val session: LettersSession = viewModel(key = "lire-revision") {
                val planner = ReadingPlanner(reading.course, container.review.scheduler)
                LettersSession(planner.session(memory, done, container.review.today(), Random(System.nanoTime())), container.review) { right, total, bestStreak ->
                    val finishedAt = container.progress.record(ProgressRepository.REVIEW_PREFIX + "lire", if (total == 0) 1.0 else right.toDouble() / total, right, total, xp = 0, passed = true)
                    container.badges.afterSession(SessionFacts(SessionFacts.Kind.LETTERS, finishedAt, bestStreak))
                }
            }
            DisposableEffect(session.turn) { onDispose { reading.stop() } }
            val question = session.question
            if (question == null) {
                SessionEnd(session, onClose)
                return@WithReading
            }
            SessionPlayer(session, question, reading, remember(done) { reading.course.lessons.filter { it.id in done }.flatMap { it.introduces }.toSet() }, onClose)
        }
    }
}

@Composable
private fun SessionPlayer(session: LettersSession, question: ReadingQuestion, reading: Reading, met: Set<String>, onClose: () -> Unit) {
    var confirmQuit by rememberSaveable { mutableStateOf(false) }
    var report by rememberSaveable { mutableStateOf(false) }
    BackHandler { confirmQuit = true }
    if (confirmQuit) QuitDialog(R.string.quit_message_review, onStay = { confirmQuit = false }, onQuit = onClose)
    if (report) ReportProblemDialog(screenId = question.card.key, onDismiss = { report = false })
    Column(Modifier.fillMaxSize().then(rememberReadingTimer(review = true)).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        SessionTopBar(session.progress, onClose = { confirmQuit = true }, onReport = { report = true })
        key(session.turn) {
            when (question) {
                is SayQuestion -> SayCard(question, session, reading)
                is PickQuestion -> PickCard(question, session, reading)
                is DrawQuestion -> DrawCard(question, session, reading, met)
            }
        }
    }
}

/** Le milieu de la carte, qui défile, et le bas, toujours à l'écran. */
@Composable
private fun ColumnScope.CardLayout(bottom: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    CentredScroll(Modifier.weight(1f)) { Lesson(18, content) }
    bottom()
}

/** L'élève se juge : deux boutons, et la [question] s'il en faut une. */
@Composable
fun JudgeButtons(no: String, yes: String, onNo: () -> Unit, onYes: () -> Unit, question: String? = null) {
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (question != null) Text(question, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        // De la même hauteur, même si l'un des deux textes prend deux lignes.
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlineButton(onClick = onNo, modifier = Modifier.weight(1f).heightIn(min = 56.dp).fillMaxHeight()) { Text(no, textAlign = TextAlign.Center) }
            LouraButton(yes, onClick = onYes, modifier = Modifier.weight(1f).heightIn(min = 56.dp).fillMaxHeight(), small = true)
        }
    }
}

@Composable
private fun OneButton(text: Int, enabled: Boolean = true, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) { LouraButton(stringResource(text), onClick = onClick, modifier = Modifier.fillMaxWidth(), enabled = enabled) }
}

// ---------------------------------------------------------------- voir → dire

@Composable
private fun ColumnScope.SayCard(question: SayQuestion, session: LettersSession, reading: Reading) {
    var open by remember { mutableStateOf(false) }
    var hinted by remember { mutableStateOf(false) }
    val letter = question.card.letter
    val sounds = letter?.soundsOf(question.card.form) ?: listOf(question.ar)
    // Un signe se lit, puis son nom se dit.
    val say = { reading.playAll(if (letter?.askedByName == true) listOf(letter.nameSound) + sounds else sounds + question.card.sign?.nameSounds.orEmpty()) }
    val done = { known: Boolean ->
        session.answer(known, hinted)
        session.next()
    }
    CardLayout(
        bottom = {
            if (open) JudgeButtons(stringResource(R.string.reading_unknown), stringResource(R.string.reading_known), onNo = { done(false) }, onYes = { done(true) }) else OneButton(R.string.reading_reveal) {
                open = true
                say()
            }
        },
    ) {
        Ask(stringResource(if (letter == null) (if (question.card.sign?.arabicName != null) R.string.reading_say_sign else R.string.reading_say_aloud) else if (letter.askedByName) R.string.reading_say_name else R.string.reading_say_letter))
        Surface(shape = CardShape, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) { Script(question.ar, if (question.ar.length > 9) 48.sp else 96.sp) }
        }
        if (open) {
            Answer(question.card, reading, onListen = say)
        } else if (question.hint) {
            val mouth = letter!!.mouth!!
            if (hinted) MouthCard(reading, mouth, said = true) else QuietButton(onClick = { hinted = true }) { Text(stringResource(R.string.reading_hint)) }
        }
    }
}

/** Le dos d'une carte : le nom, la forme, le geste, le schéma, un vrai mot. */
@Composable
private fun Answer(card: ReadingCard, reading: Reading, onListen: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val letter = card.letter
    val sign = card.sign
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        MiniSpeaker(onListen)
        if (letter != null) LetterName(letter) else SignName(sign!!)
    }
    if (letter != null) {
        Prose(letter.sound, style = MaterialTheme.typography.bodyLarge)
        letter.mouth?.let { MouthCard(reading, it) }
        letter.gesture?.let { Prose(it, Modifier.widthIn(max = 420.dp), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant) }
        FormsList(letter, listOf(card.form ?: letter.forms.first()), reading)
    } else {
        Prose(sign!!.says, Modifier.widthIn(max = 420.dp), style = MaterialTheme.typography.bodyLarge)
    }
}

/**
 * Le nom arabe d'un signe, comme il se dit et comme il s'écrit ([script] : pas dans une question, son nom porte parfois ce signe), puis ce qu'il fait dire ([does]).
 * Celui qui n'a pas de nom à lui (« aï ») n'a que cela.
 */
@Composable
private fun SignName(sign: Sign, script: Boolean = true, does: Boolean = true) {
    val scheme = MaterialTheme.colorScheme
    val name = sign.arabicName
    Column {
        Prose(name ?: sign.name, Modifier.shrinkToFit(), style = MaterialTheme.typography.headlineSmall, align = TextAlign.Start)
        Phonetic(if (name == null) sign.ipa else sign.arabicIpa, size = 16.sp, align = TextAlign.Start)
        if (name != null) {
            sign.script?.takeIf { script }?.let { Script(it, 26.sp, color = AppTheme.colors.dialogue) }
            if (does) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Prose(sign.name, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant, align = TextAlign.Start)
                Phonetic(sign.ipa, size = 14.sp)
            }
        }
    }
}

// ---------------------------------------------------------------- entendre → retrouver

/** Ce qu'on entend, et ce qui aide encore : le nom, puis plus rien ; le schéma pour une carte nouvelle ; « Dans un mot » à la fin. */
@Composable
private fun Heard(question: ReadingQuestion, sounds: List<String>, word: String?, reading: Reading, answered: Boolean, showMouth: Boolean, ready: Boolean = true) {
    val letter = question.card.letter
    val named = question.showsName()
    val heard = listOfNotNull(letter?.takeIf { named }?.nameSound) + sounds
    PlayOnArrival(question, reading, heard, ready)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        BigSpeaker { if (heard.size > 1) reading.playAll(heard) else reading.play(heard.single()) }
        if (named || answered) {
            if (letter != null) LetterName(letter) else SignName(question.card.sign!!, script = answered, does = answered || question.stage == ReadingStage.NEW)
        }
    }
    if (word != null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuietButton(onClick = { reading.play(word) }) { Text(stringResource(R.string.reading_in_word)) }
            // Écrit, le mot donnerait la réponse : il n'apparaît qu'ensuite.
            if (answered) Script(word, 28.sp)
        }
    }
    val mouth = letter?.mouth
    if (mouth != null && (showMouth || answered)) MouthCard(reading, mouth, Modifier.widthIn(max = 300.dp), said = true)
}

@Composable
private fun ColumnScope.PickCard(question: PickQuestion, session: LettersSession, reading: Reading) {
    val options = remember { question.choices.shuffled(Random(System.nanoTime())) }
    var chosen by remember { mutableStateOf<String?>(null) }
    val right = chosen?.let { it == question.answer }
    AnswerFeel(right)
    val praise = stringArrayResource(R.array.praise)
    CardLayout(
        bottom = {
            if (right != null) Correction(tone(right), if (right) praise[session.turn.mod(praise.size)] else stringResource(R.string.feedback_wrong), onContinue = session::next) {
                val says = question.card.sign?.says ?: question.card.letter?.gesture ?: question.card.letter!!.sound
                Prose(says, style = MaterialTheme.typography.bodyLarge, align = TextAlign.Start)
            }
        },
    ) {
        Ask(stringResource(if (question.card.letter != null) R.string.reading_find_letter else R.string.reading_find_sign))
        Heard(question, question.sounds, question.word, reading, answered = right != null, showMouth = question.stage == ReadingStage.NEW)
        val size = if (options.any { it.length > 6 }) 32.sp else 48.sp
        Column(Modifier.widthIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            options.chunked(2).forEach { row ->
                EvenRow(12.dp, columns = 2) {
                    row.forEach { option ->
                        val state = when {
                            right == null -> ChoiceState.IDLE
                            option == question.answer -> ChoiceState.CORRECT
                            option == chosen -> ChoiceState.WRONG
                            else -> ChoiceState.DISABLED
                        }
                        ChoiceCard(state, onClick = {
                            chosen = option
                            session.answer(option == question.answer)
                        }) { Script(option, size) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.DrawCard(question: DrawQuestion, session: LettersSession, reading: Reading, met: Set<String>) {
    val state = remember { DrawingState() }
    val form = question.form
    val check = rememberInkCheck(state, form.trace, reading, met)
    val done = { known: Boolean ->
        session.answer(known)
        session.next()
    }
    val verdict = state.verdict
    val right = verdict.isRight()
    AnswerFeel(right)
    val praise = stringArrayResource(R.array.praise)
    val ready = mineIntroRead()
    CardLayout(
        bottom = {
            when {
                !state.compared -> OneButton(R.string.check, enabled = !state.empty, onClick = check)
                right == null -> Unit
                // Si l'app se trompe, l'élève a le dernier mot.
                else -> Correction(tone(right), if (right) praise[session.turn.mod(praise.size)] else stringResource(R.string.feedback_wrong), onContinue = { done(right) }) {
                    InkDetail(verdict!!, onMine = { done(true) }.takeIf { !right })
                }
            }
        },
    ) {
        Ask(stringResource(R.string.reading_draw_letter))
        Heard(question, question.sounds, question.word, reading, answered = state.compared, showMouth = false, ready = ready)
        // Sous quelle forme l'écrire : une lettre n'en a jamais une seule.
        Prose(form.place, style = MaterialTheme.typography.titleMedium)
        MemoryCard(state, reading.course.shapes.getValue(form.trace))
    }
}

// ---------------------------------------------------------------- la fin

@Composable
private fun SessionEnd(session: LettersSession, onClose: () -> Unit) {
    val (right, total) = session.score
    Column(
        Modifier.fillMaxSize().fullScreen().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
    ) {
        LouraTrophy(size = 120.dp)
        Text(stringResource(R.string.end_review_title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        if (total > 0) Text(stringResource(R.string.reading_review_score, right, total), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        LouraButton(stringResource(R.string.continue_), onClick = onClose, modifier = Modifier.fillMaxWidth())
    }
}
