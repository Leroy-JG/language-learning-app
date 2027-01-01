package io.github.leroyjg.arabe.ui.regularity

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Level
import io.github.leroyjg.arabe.data.ProgressRepository
import io.github.leroyjg.arabe.data.StudyRecord
import io.github.leroyjg.arabe.data.learnerToday
import io.github.leroyjg.arabe.data.toStudyDays
import io.github.leroyjg.arabe.engine.ActivityStats
import io.github.leroyjg.arabe.engine.CivilMonth
import io.github.leroyjg.arabe.engine.DayEntry
import io.github.leroyjg.arabe.engine.MINUTE_MILLIS
import io.github.leroyjg.arabe.engine.Regularity
import io.github.leroyjg.arabe.engine.RegularityDay
import io.github.leroyjg.arabe.engine.RegularityMonth
import io.github.leroyjg.arabe.engine.StudyKind
import io.github.leroyjg.arabe.engine.splitMinutes
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.ui.CalamDot
import io.github.leroyjg.arabe.ui.FigureRow
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.SectionTitle
import io.github.leroyjg.arabe.ui.WithContent
import io.github.leroyjg.arabe.ui.activity.ReviewKind
import io.github.leroyjg.arabe.ui.home.StreakIcon
import io.github.leroyjg.arabe.ui.home.durationText
import io.github.leroyjg.arabe.ui.home.studyDuration
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Tout ce que montre l'écran, calculé une fois. */
private class Facts(lessonEntries: List<DayEntry>, reviewEntries: List<DayEntry>, records: List<StudyRecord>, today: LocalDate) {
    val lessons = ActivityStats(lessonEntries, today)
    val reviews = ActivityStats(reviewEntries, today)
    private val study = records.toStudyDays()
    val totalMillis = study.sumOf { it.totalMillis }
    val regularity = Regularity(lessons.epochDays(), reviews.epochDays(), study, today.toEpochDay())

    private fun ActivityStats.epochDays(): Set<Long> = days.keys.mapTo(HashSet()) { it.toEpochDay() }
}

/**
 * L'écran « Ma régularité », ouvert par « Voir plus » dans la petite fenêtre (docs/regularite.md) : les deux séries, un mois à la fois
 * sur sa page d'écriture, le temps des leçons et de la révision, et le total depuis le début. Toucher un jour ouvre sa fiche.
 */
@Composable
fun RegularityScreen(onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val lessons by container.progress.lessonEntries.collectAsStateWithLifecycle(initialValue = null)
    val reviews by container.progress.reviewEntries.collectAsStateWithLifecycle(initialValue = null)
    val records by container.studyTime.days.collectAsStateWithLifecycle()
    // Hors du fil de l'affichage : l'historique grandit avec le temps.
    val facts by produceState<Facts?>(null, lessons, reviews, records) {
        val l = lessons ?: return@produceState
        val r = reviews ?: return@produceState
        value = withContext(Dispatchers.Default) { Facts(l, r, records, learnerToday()) }
    }
    // Le mois montré, compté en arrière depuis aujourd'hui, et le jour dont la fiche est ouverte.
    var monthsBack by rememberSaveable { mutableIntStateOf(0) }
    var openDay by rememberSaveable { mutableStateOf<Long?>(null) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) }
                Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineSmall)
            }
            facts?.let { shown ->
                val regularity = shown.regularity
                val month = remember(regularity, monthsBack) {
                    regularity.month((0 until monthsBack).fold(regularity.lastMonth) { m, _ -> m.previous() })
                }
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Streaks(shown.lessons, shown.reviews)
                    MonthCard(
                        regularity,
                        month,
                        onPrevious = if (month.month > regularity.firstMonth) ({ monthsBack++ }) else null,
                        onNext = if (monthsBack > 0) ({ monthsBack-- }) else null,
                        onOpen = { openDay = it },
                    )
                    AllTime(regularity, shown.totalMillis)
                }
                openDay?.let { day -> WithContent { ready -> DaySheet(ready.course, regularity.day(day), onDismiss = { openDay = null }) } }
            }
        }
    }
}

@Composable
private fun PageCard(modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(16.dp), content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(padding), content = content)
    }
}

// ---------------------------------------------------------------- les deux séries

/** La série des leçons et celle des révisions côte à côte, chacune avec son record. */
@Composable
private fun Streaks(lessons: ActivityStats, reviews: ActivityStats) = PageCard {
    SectionTitle(stringResource(R.string.regularity_streaks), Modifier.padding(bottom = 6.dp))
    FigureRow(
        figures = arrayOf(
            { StreakFigure(LouraIcon.FLAME, lessons, R.string.regularity_lessons, it) },
            { StreakFigure(LouraIcon.LOOP, reviews, R.string.regularity_reviews, it) },
        ),
    )
}

@Composable
private fun StreakFigure(icon: LouraIcon, stats: ActivityStats, @StringRes name: Int, modifier: Modifier) {
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StreakIcon(icon, stats, size = 28.dp)
            Text("${stats.currentStreak}", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp))
        }
        Text(stringResource(name), style = MaterialTheme.typography.bodyMedium, color = soft)
        Text(stringResource(R.string.regularity_record, stats.bestStreak), style = MaterialTheme.typography.bodySmall, color = soft)
    }
}

// ---------------------------------------------------------------- un mois

/** Un mois : son temps, ses jours, sa page d'écriture, puis le temps des leçons et de la révision. */
@Composable
private fun MonthCard(regularity: Regularity, month: RegularityMonth, onPrevious: (() -> Unit)?, onNext: (() -> Unit)?, onOpen: (Long) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    PageCard(Modifier.animateContentSize(), PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonthArrow(R.string.regularity_previous_month, onPrevious)
            SectionTitle(monthName(month.month), Modifier.weight(1f), align = TextAlign.Center)
            MonthArrow(R.string.regularity_next_month, onNext)
        }
        val minutes = month.minutes
        if (regularity.activeDays == 0 && minutes.total == 0) {
            Text(
                stringResource(R.string.regularity_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp).padding(bottom = 10.dp),
            )
        } else {
            Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 10.dp)) {
                if (minutes.total > 0) {
                    Text(durationText(minutes.total), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.alignByBaseline())
                    Spacer(Modifier.weight(1f))
                }
                if (month.elapsedDays > 0) {
                    Text(
                        pluralStringResource(R.plurals.regularity_days, month.activeDays, month.activeDays, month.elapsedDays),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }
        }
        WritingPage(regularity, month, onOpen)
        if (minutes.total > 0) {
            HorizontalDivider(Modifier.padding(horizontal = 4.dp, vertical = 8.dp), color = scheme.outlineVariant)
            Column(Modifier.padding(horizontal = 4.dp)) {
                StudyRow(scheme.primary, R.string.regularity_lessons, minutes.lessons)
                StudyRow(AppTheme.colors.gold, R.string.regularity_reviews, minutes.reviews)
                ReviewDetail(minutes.reviews, { month.millis(it) })
            }
        }
    }
}

@Composable
private fun MonthArrow(@StringRes name: Int, onClick: (() -> Unit)?) {
    IconButton(onClick = onClick ?: {}, enabled = onClick != null) {
        Icon(
            if (name == R.string.regularity_previous_month) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(name),
        )
    }
}

/** « Leçons » ou « Révision », et son temps (rien, s'il n'a pas été compté). */
@Composable
private fun StudyRow(ink: Color, @StringRes name: Int, minutes: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        CalamDot(ink, size = 11.dp)
        Spacer(Modifier.width(9.dp))
        Text(stringResource(name), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (minutes > 0) Text(durationText(minutes), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
    }
}

/** Le détail de la révision : son temps ([minutes]) partagé entre le vocabulaire, la grammaire et la conjugaison. [done] : à nommer même sans temps compté. */
@Composable
private fun ReviewDetail(minutes: Int, millis: (StudyKind) -> Long, done: Set<StudyKind> = emptySet()) {
    val parts = splitMinutes(minutes, StudyKind.REVIEWS.map(millis))
    StudyKind.REVIEWS.forEachIndexed { i, kind ->
        if (parts[i] > 0 || kind in done) DetailRow(stringResource(kind.label()), parts[i].takeIf { it > 0 }?.let { durationText(it) })
    }
}

@StringRes
private fun StudyKind.label(): Int = when (this) {
    StudyKind.LESSONS -> R.string.regularity_lessons
    StudyKind.VOCABULARY -> R.string.review_vocabulary
    StudyKind.GRAMMAR -> R.string.review_grammar
    StudyKind.CONJUGATION -> R.string.review_conjugation
    StudyKind.LETTERS -> R.string.review_letters
}

/** La marge des lignes de détail : sous le mot, pas sous le point de calame. */
private val DetailStart = 20.dp

@Composable
private fun DetailRow(name: String, value: String?) {
    val style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp)
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().padding(start = DetailStart, top = 2.dp, bottom = 2.dp)) {
        Text(name, style = style, color = soft, modifier = Modifier.weight(1f))
        if (value != null) Text(value, style = style.copy(fontWeight = FontWeight.SemiBold), color = soft)
    }
}

// ---------------------------------------------------------------- depuis le début

/** Ce que tout l'historique additionne : le temps, les jours et la plus longue journée. */
@Composable
private fun AllTime(regularity: Regularity, totalMillis: Long) {
    if (regularity.activeDays == 0) return
    PageCard {
        SectionTitle(stringResource(R.string.regularity_all_time), Modifier.padding(bottom = 4.dp))
        if (totalMillis >= MINUTE_MILLIS) TotalRow(R.string.study_time_title, studyDuration(totalMillis))
        TotalRow(R.string.stats_active_days, "${regularity.activeDays}")
        regularity.longestDay?.let { day ->
            TotalRow(R.string.regularity_longest_day, stringResource(R.string.regularity_longest_day_value, studyDuration(day.totalMillis), dateName(day.epochDay)))
        }
    }
}

@Composable
private fun TotalRow(@StringRes name: Int, value: String) {
    val style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp)
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // En gros caractères, c'est la valeur qui passe à la ligne, pas le nom.
        Text(stringResource(name), style = style)
        Text(value, style = style.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

// ---------------------------------------------------------------- la fiche d'un jour

/** La fiche d'un jour, qui monte du bas : le temps, les leçons terminées et ce qui a été révisé. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DaySheet(course: Course, day: RegularityDay, onDismiss: () -> Unit) {
    val progress = LocalAppContainer.current.progress
    // Ouverte une fois la liste lue : elle ne change pas de hauteur sous les yeux.
    val done by produceState<List<String>?>(null, day.epochDay) { value = progress.activitiesOn(day.epochDay) }
    val ids = done ?: return
    val scheme = MaterialTheme.colorScheme
    val minutes = day.minutes
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = scheme.surface) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp)
                Text(dayName(day.epochDay).replaceFirstChar { it.titlecase(Locale.FRENCH) }, style = style, modifier = Modifier.weight(1f).alignByBaseline())
                if (minutes.total > 0) Text(durationText(minutes.total), style = style, modifier = Modifier.alignByBaseline())
            }
            HorizontalDivider(Modifier.padding(top = 8.dp, bottom = 10.dp), color = scheme.outlineVariant)
            if (day.hasLessons) {
                StudyRow(scheme.primary, R.string.regularity_lessons, minutes.lessons)
                LessonsDone(course, ids)
            }
            if (day.hasReviews) {
                StudyRow(AppTheme.colors.gold, R.string.regularity_reviews, minutes.reviews)
                ReviewDetail(minutes.reviews, { day.study?.millis(it) ?: 0 }, done = ids.mapNotNullTo(HashSet()) { reviewKind(it) })
            }
        }
    }
}

/** Les leçons terminées ce jour-là, sous le nom de leur chapitre. */
@Composable
private fun LessonsDone(course: Course, ids: List<String>) {
    val chapters = remember(course, ids) { ids.distinct().mapNotNull { course.activity(it) }.groupBy { it.chapterId } }
    val style: TextStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp)
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    chapters.forEach { (id, lessons) ->
        val chapter = course.chapter(id) ?: return@forEach
        val label = chapter.file.label ?: stringResource(R.string.chapter_label, chapter.file.number)
        Column(Modifier.padding(start = DetailStart, bottom = 8.dp)) {
            Text(
                stringResource(R.string.regularity_chapter, courseName(course.levelOf(chapter)), label.replaceFirstChar { it.lowercase(Locale.FRENCH) }),
                style = style.copy(fontWeight = FontWeight.SemiBold),
                color = soft,
            )
            // Un défi porte le nom de son chapitre : une fois suffit.
            lessons.filter { it.file.title != label }.forEach { RichText(it.file.title, style = style, color = soft) }
        }
    }
    LettersDone(ids, style, soft)
}

/** Les leçons de « L'alphabet arabe » de ce jour-là. */
@Composable
private fun LettersDone(ids: List<String>, style: TextStyle, color: Color) {
    val reading = LocalAppContainer.current.content.reading.collectAsStateWithLifecycle().value ?: return
    val lessons = remember(reading, ids) { ids.distinct().mapNotNull { reading.lesson(it) } }
    lessons.groupBy { reading.chapterOf(it.id)!! }.forEach { (chapter, done) ->
        Column(Modifier.padding(start = DetailStart, bottom = 8.dp)) {
            Text(
                stringResource(R.string.regularity_chapter, stringResource(R.string.reading_title), stringResource(R.string.chapter_label, chapter.number).replaceFirstChar { it.lowercase(Locale.FRENCH) }),
                style = style.copy(fontWeight = FontWeight.SemiBold),
                color = color,
            )
            done.forEach { RichText(it.title, style = style, color = color, keepHarakat = true) }
        }
    }
}

/** Ce qu'a fait réviser une séance de l'historique ; null pour une leçon. Une révision d'un seul point de grammaire porte l'id de ce point. */
private fun reviewKind(activityId: String): StudyKind? {
    if (!activityId.startsWith(ProgressRepository.REVIEW_PREFIX)) return null
    return when (activityId.removePrefix(ProgressRepository.REVIEW_PREFIX)) {
        ReviewKind.VOCABULARY -> StudyKind.VOCABULARY
        ReviewKind.CONJUGATION -> StudyKind.CONJUGATION
        ReadingCourse.DIR -> StudyKind.LETTERS
        else -> StudyKind.GRAMMAR
    }
}

/** Le nom d'un cours dans une phrase : « Tome 1 », « Morphologie 1 », « Al-Ajroumiya ». */
private fun courseName(level: Level): String =
    Markup.parse(level.file.title).segments.filter { !it.arabic }.joinToString("") { it.text }.replace("•", "").replace(" de Médine", "").trim()

// ---------------------------------------------------------------- les dates

/** « Décembre 2026 ». */
private fun monthName(month: CivilMonth): String =
    frenchMonth(LocalDate.ofEpochDay(month.firstDay)).replaceFirstChar { it.titlecase(Locale.FRENCH) } + " " + month.year

/** « 22 décembre », « 1er janvier ». */
@Composable
private fun dateName(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    val number = if (date.dayOfMonth == 1) stringResource(R.string.date_first) else "${date.dayOfMonth}"
    return "$number ${frenchMonth(date)}"
}

/** « mardi 22 décembre ». */
@Composable
internal fun dayName(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Locale.FRENCH) + " " + dateName(epochDay)

private fun frenchMonth(date: LocalDate): String = date.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.FRENCH)
