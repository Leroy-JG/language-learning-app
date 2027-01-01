@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.data.learnerToday
import io.github.leroyjg.arabe.data.studyTotals
import io.github.leroyjg.arabe.engine.ActivityStats
import io.github.leroyjg.arabe.reading.LessonKind
import io.github.leroyjg.arabe.reading.ReadingChapter
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.reading.ReadingLesson
import io.github.leroyjg.arabe.reading.ReadingPlanner
import io.github.leroyjg.arabe.reading.minutes
import io.github.leroyjg.arabe.ui.CalamDot
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.LouraFlag
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.MetaLine
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.badges.BadgesButton
import io.github.leroyjg.arabe.ui.home.StatsDialog
import io.github.leroyjg.arabe.ui.home.StatsKind
import io.github.leroyjg.arabe.ui.home.StreakCount
import io.github.leroyjg.arabe.ui.home.durationText
import io.github.leroyjg.arabe.ui.lamLogo
import io.github.leroyjg.arabe.ui.rememberLearnerDay
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.OneLineText
import io.github.leroyjg.arabe.ui.theme.AppTheme

/**
 * L'accueil de « L'alphabet arabe » grandit avec l'élève (demande de l'utilisateur, 28 décembre) : à la toute première ouverture, une seule
 * carte, sa première lettre ; après une leçon, la suivante, les lettres vues et le chapitre en cours ; après deux, le bouton qui ouvre
 * tout le parcours. Rien n'annonce ce qui vient ensuite.
 */
@Composable
fun ReadingHome(onOpenLesson: (String) -> Unit, onStartReview: () -> Unit, onOpenBadges: () -> Unit, onOpenRegularity: () -> Unit, onOpenCourses: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithReading { reading ->
            val container = LocalAppContainer.current
            val course = reading.course
            val progress = rememberProgress(course)
            val cards by container.review.cards.collectAsStateWithLifecycle(initialValue = null)
            val memory = cards
            if (progress == null || memory == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithReading
            }
            val done = progress.done
            val next = remember(done) { course.next(done) }
            val planner = remember(course) { ReadingPlanner(course, container.review.scheduler) }
            val today = rememberLearnerDay()
            val due = remember(memory, today) { planner.forToday(memory, today).size }
            var sheet by rememberSaveable { mutableStateOf<String?>(null) }
            var everything by rememberSaveable { mutableStateOf(false) }
            val chapter = next?.let { course.chapterOf(it.id) } ?: course.chapters.last()
            val lessons = course.lessonsDone(done)
            if (lessons == 0 && next != null) {
                Column(Modifier.fillMaxSize().statusBarsPadding().padding(top = 10.dp)) {
                    HomeHeader(onOpenRegularity, onOpenBadges, first = true, Modifier.padding(horizontal = 16.dp))
                    CentredScroll(Modifier.weight(1f)) { FirstCard(next, Modifier.align(Alignment.CenterHorizontally)) { onOpenLesson(next.id) } }
                }
                return@WithReading
            }

            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                HomeHeader(onOpenRegularity, onOpenBadges, first = false)
                when {
                    next == null -> FinishedCard(due, onStartReview, onOpenCourses)
                    // Revoir d'abord : quelques minutes, tant que les lettres sont fraîches.
                    due >= REVIEW_FIRST -> StepCard(
                        label = stringResource(R.string.reading_step_review_label),
                        title = pluralStringResource(R.plurals.reading_step_review, due, due),
                        meta = durationText(planner.minutes(due)),
                        action = stringResource(R.string.reading_review_start),
                        onStart = onStartReview,
                        medal = { LouraIcon(LouraIcon.LOOP, size = 46.dp) },
                    ) {
                        QuietButton(onClick = { onOpenLesson(next.id) }) { Text(stringResource(R.string.reading_step_skip)) }
                    }
                    else -> StepCard(
                        label = stringResource(R.string.reading_step_next),
                        title = next.title,
                        meta = lessonMeta(next, progress.best[next.id]),
                        action = stringResource(R.string.reading_start),
                        onStart = { onOpenLesson(next.id) },
                        medal = { LessonGlyph(next, 40) },
                    )
                }
                LettersStrip(course, done)
                if (next != null) ChapterCard(course, chapter, progress, next, onOpen = { sheet = it })
                if (lessons >= WHOLE_PATH_FROM) QuietButton(onClick = { everything = !everything }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(if (everything) R.string.reading_path_hide else R.string.reading_path_show))
                }
                AnimatedVisibility(everything) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        course.chapters.filter { it != chapter || next == null }.forEach { ChapterCard(course, it, progress, next, onOpen = { id -> sheet = id }) }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            sheet?.let { id ->
                course.lesson(id)?.let { lesson ->
                    LessonSheet(lesson, lesson.id in done, progress.best[lesson.id], onStart = {
                        sheet = null
                        onOpenLesson(id)
                    }, onDismiss = { sheet = null })
                }
            }
        }
    }
}

/** À partir de combien de cartes la révision passe avant la leçon. */
private const val REVIEW_FIRST = 4

/** Après combien de leçons on peut ouvrir tout le parcours, ou toutes les lettres dans Réviser. */
internal const val WHOLE_PATH_FROM = 2

/** Le tout premier pas, seul à l'écran : une lettre, en grand. */
@Composable
private fun FirstCard(lesson: ReadingLesson, modifier: Modifier = Modifier, onStart: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(2.dp, AppTheme.colors.gold), shadowElevation = 3.dp, modifier = modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Medal(172.dp) { LessonGlyph(lesson, 92, middle = 0.1f) }
            Text(stringResource(R.string.reading_step_first), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
            MetaLine(durationText(lesson.minutes()), style = MaterialTheme.typography.bodyLarge)
            LouraButton(stringResource(R.string.reading_start), onClick = onStart, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        }
    }
}

/** Le rond vert pâle d'une étape. */
@Composable
private fun Medal(size: Dp, content: @Composable () -> Unit) =
    Box(Modifier.size(size).background(MaterialTheme.colorScheme.primary.copy(alpha = if (AppTheme.colors.dark) 0.34f else 0.13f), CircleShape), contentAlignment = Alignment.Center) { content() }

/** Le titre, la série de jours et les badges, comme dans les cours. [first] : la toute première ouverture, où les badges attendent d'en avoir un. */
@Composable
private fun HomeHeader(onOpenRegularity: () -> Unit, onOpenBadges: () -> Unit, first: Boolean, modifier: Modifier = Modifier) {
    val container = LocalAppContainer.current
    val earned by container.badges.store.earned.collectAsStateWithLifecycle()
    val entries by container.progress.lessonEntries.collectAsStateWithLifecycle(initialValue = null)
    val stats = remember(entries) { entries?.let { ActivityStats(it, learnerToday()) } }
    var open by rememberSaveable { mutableStateOf(false) }
    Row(modifier.fillMaxWidth().padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        // Toujours sur une ligne : sur un petit écran, le nom rapetisse un peu.
        OneLineText(stringResource(R.string.reading_title), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f).padding(end = 6.dp))
        if (stats != null) StreakCount(LouraIcon.FLAME, stats, R.string.stats_chip_lessons, onClick = { open = true })
        if (!first || earned.isNotEmpty()) BadgesButton(onClick = onOpenBadges)
    }
    if (open && stats != null) {
        val days by container.studyTime.days.collectAsStateWithLifecycle()
        StatsDialog(StatsKind.LESSONS, stats, remember(days) { studyTotals(days) }, onMore = {
            open = false
            onOpenRegularity()
        }, onDismiss = { open = false })
    }
}

/** La prochaine étape : ce qu'on va faire, combien de temps, et un seul bouton. */
@Composable
private fun StepCard(label: String, title: String, meta: String?, action: String, onStart: () -> Unit, medal: @Composable () -> Unit, more: @Composable () -> Unit = {}) {
    val scheme = MaterialTheme.colorScheme
    Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(2.dp, AppTheme.colors.gold), shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Medal(84.dp, medal)
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
                    Prose(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 28.sp), align = TextAlign.Start)
                    if (meta != null) MetaLine(meta)
                }
            }
            LouraButton(action, onClick = onStart, modifier = Modifier.fillMaxWidth())
            more()
        }
    }
}

/**
 * Ce qu'on dit d'une leçon sous son titre : sa durée ; d'une manche, son record (son titre dit déjà les 60 secondes). Jamais combien de questions elle a : l'élève ne l'apprend qu'en répondant
 * à toutes (demande de l'utilisateur, 1er janvier).
 */
@Composable
private fun lessonMeta(lesson: ReadingLesson, best: Int?): String? = if (lesson.round == null) durationText(lesson.minutes()) else best?.let { pluralStringResource(R.plurals.speed_best, it, it) }

/** Le chemin est fini : on sait lire. */
@Composable
private fun FinishedCard(due: Int, onStartReview: () -> Unit, onOpenCourses: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(2.dp, AppTheme.colors.gold), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LouraFlag(size = 76.dp)
            Text(stringResource(R.string.reading_finished), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            LouraButton(stringResource(R.string.reading_open_courses), onClick = onOpenCourses, modifier = Modifier.fillMaxWidth())
            if (due > 0) QuietButton(onClick = onStartReview) { Text(pluralStringResource(R.plurals.reading_step_review, due, due)) }
        }
    }
}

/** La largeur de la place d'une lettre dans l'alphabet : à places égales, les plus larges se toucheraient. */
private fun placeOf(letter: String): Float = when (letter) {
    "س", "ش", "ص", "ض" -> 1.35f
    "ا", "د", "ذ", "ر", "ز", "و" -> 0.85f
    else -> 1f
}

/** Les 28 places de l'alphabet : une lettre déjà vue est à la sienne, les autres sont encore des points. */
@Composable
private fun LettersStrip(course: ReadingCourse, done: Set<String>) {
    val scheme = MaterialTheme.colorScheme
    val known = remember(done) { course.knownLetters(done).toSet() }
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            pluralStringResource(R.plurals.reading_letters_seen, known.size, known.size),
            style = MaterialTheme.typography.titleMedium,
        )
        // Un dessin : la taille des lettres suit la largeur, pas les réglages.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, LocalReadingPrefs provides LocalReadingPrefs.current.drawn()) {
            Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
                BoxWithConstraints(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    val half = ReadingCourse.LETTERS_IN_ALPHABET / 2
                    val size = with(LocalDensity.current) { minOf(23.dp, maxWidth / half).toSp() }
                    Column {
                        course.alphabet.chunked(half).forEach { row ->
                            Row(Modifier.fillMaxWidth()) {
                                row.forEach { letter ->
                                    Box(Modifier.weight(placeOf(letter.ar)).height(42.dp), contentAlignment = Alignment.Center) {
                                        if (letter in known) Script(letter.ar, size, Modifier.centeredByLine(size * 0.2f), color = AppTheme.colors.accent) else CalamDot(scheme.outlineVariant, size = 8.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Un chapitre : son titre, ce qu'on saura faire, et ses leçons enfilées de droite à gauche comme une ligne d'écriture. */
@Composable
private fun ChapterCard(course: ReadingCourse, chapter: ReadingChapter, progress: ReadingProgress, next: ReadingLesson?, onOpen: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val done = progress.done
    val finished = course.finished(chapter, done)
    Surface(shape = CardShape, color = scheme.surface, border = if (finished) BorderStroke(3.dp, scheme.primary) else BorderStroke(1.dp, scheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.reading_chapter, chapter.number, course.chapters.size), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            Prose(chapter.title, style = MaterialTheme.typography.titleLarge, align = TextAlign.Start)
            Prose(chapter.goal, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant, align = TextAlign.Start)
            Spacer(Modifier.height(8.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                chapter.lessons.chunked(PER_LINE).forEach { line ->
                    Row(
                        Modifier.fillMaxWidth().height(NodeSize + 10.dp).drawBehind {
                            // Le trait qui relie les leçons, comme la ligne d'un mot.
                            val slot = size.width / PER_LINE
                            val from = size.width - slot / 2
                            val to = from - slot * (line.size - 1)
                            drawLine(scheme.outlineVariant, Offset(from, center.y), Offset(to, center.y), 6.dp.toPx(), StrokeCap.Round)
                            val reached = line.takeWhile { it.id in done }.size
                            if (reached > 1) drawLine(scheme.primary, Offset(from, center.y), Offset(from - slot * (reached - 1), center.y), 6.dp.toPx(), StrokeCap.Round)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (i in 0 until PER_LINE) {
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                line.getOrNull(i)?.let { lesson -> LessonNode(lesson, lesson.id in done, lesson == next, progress.best[lesson.id], NodeSize) { onOpen(lesson.id) } }
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val PER_LINE = 5
private val NodeSize = 54.dp

/**
 * Une leçon sur le chemin : ce qu'on y apprend ; un anneau vert si elle est faite, doré si c'est la prochaine. Celui d'une manche jouée, mais pas encore
 * validée, n'est vert qu'en partie : la part qu'on en a ([best], le record).
 */
@Composable
private fun LessonNode(lesson: ReadingLesson, done: Boolean, isNext: Boolean, best: Int?, size: Dp, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val title = remember(lesson) { Markup.parse(lesson.title).segments.joinToString("") { it.text } }
    val share = if (done || best == null) null else lesson.round?.let { best / it.game.toPass.toFloat() }
    Box(Modifier.size(size + 8.dp).semantics { contentDescription = title }, contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size).clip(CircleShape).background(scheme.surface).clickable(onClick = onClick)
                .drawWithContent {
                    drawContent()
                    val stroke = 4.dp.toPx()
                    if (share != null) drawArc(scheme.primary, -90f, -360f * share, false, Offset(stroke / 2, stroke / 2), Size(this.size.width - stroke, this.size.height - stroke), style = Stroke(stroke, cap = StrokeCap.Round))
                }
                .border(if (done || isNext || share != null) 4.dp else 2.dp, if (done) scheme.primary else if (isNext) AppTheme.colors.gold else scheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) { LessonGlyph(lesson, 21, faded = !done && !isNext && share == null) }
        if (done) CheckMark(20.dp, scheme.primary, scheme.onPrimary, Modifier.align(Alignment.BottomCenter).offset(y = 3.dp), ring = scheme.surface)
    }
}

/** La coche d'une leçon faite ou d'une manche validée. */
@Composable
internal fun CheckMark(size: Dp, ground: Color, mark: Color, modifier: Modifier = Modifier, ring: Color = ground) {
    Box(modifier.size(size).background(ground, CircleShape).border(2.dp, ring, CircleShape), contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = mark, modifier = Modifier.size(size * 0.6f))
    }
}

/**
 * Ce qui représente une leçon : sa lettre ou son signe ; sinon, une oreille, un livre, le sablier d'une manche ou le drapeau du bilan. Le milieu d'une
 * lettre est à [middle] au-dessus de sa ligne d'écriture, en part de sa taille : 0,2 en moyenne, 0,1 pour `ب`.
 */
@Composable
fun LessonGlyph(lesson: ReadingLesson, size: Int, faded: Boolean = false, middle: Float = 0.2f) {
    val badge = lesson.badge
    val alpha = if (faded) 0.55f else 1f
    when {
        badge != null -> {
            val letter = (if (badge.length > 3) size * 0.62f else size.toFloat()).sp
            val color = if (faded) MaterialTheme.colorScheme.onSurface else AppTheme.colors.accent
            Script(badge, letter, Modifier.centeredByLine(LocalReadingPrefs.current.arabicSize(letter) * middle), color = color.copy(alpha = alpha))
        }
        lesson.kind == LessonKind.REVIEW -> LouraFlag(size = (size * 1.25f).dp)
        else -> LouraIcon(if (lesson.kind == LessonKind.EAR) LouraIcon.HEADPHONES else if (lesson.kind == LessonKind.SPEED) LouraIcon.SANDGLASS else LouraIcon.BOOK, size = (size * 1.15f).dp, tint = if (faded) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha) else Color.Unspecified)
    }
}

/**
 * Centre une lettre par sa ligne d'écriture, posée [below] sous le milieu : Android laisse au-dessus d'un texte une marge qui le ferait tomber trop bas
 * dans son rond.
 */
internal fun Modifier.centeredByLine(below: TextUnit): Modifier = layout { text, constraints ->
    val placed = text.measure(Constraints(maxWidth = constraints.maxWidth))
    layout(placed.width, 0) { placed.place(0, below.roundToPx() - placed[FirstBaseline]) }
}

/** La petite fenêtre d'une leçon touchée sur le chemin. */
@Composable
private fun LessonSheet(lesson: ReadingLesson, done: Boolean, best: Int?, onStart: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) { LessonGlyph(lesson, 44) }
            Prose(lesson.title, Modifier.widthIn(max = 360.dp), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            val round = lesson.round
            val meta = listOfNotNull(lessonMeta(lesson, best), stringResource(R.string.lesson_done_tag).takeIf { done && round == null })
            if (meta.isNotEmpty()) MetaLine(*meta.toTypedArray())
            if (round != null) RoundStatus(round, best)
            Spacer(Modifier.height(4.dp))
            LouraButton(stringResource(R.string.lesson_start), onClick = onStart, modifier = Modifier.fillMaxWidth())
            QuietButton(onClick = onDismiss) { Text(stringResource(R.string.lesson_close)) }
        }
    }
}

/** Le lām de Loura, plein, pour les écrans de bienvenue. */
@Composable
fun LamMark(size: Dp) {
    val scheme = MaterialTheme.colorScheme
    val gold = AppTheme.colors.gold
    Canvas(Modifier.size(size)) { lamLogo(center, this.size.height, scheme.primary, nibColor = gold) }
}
