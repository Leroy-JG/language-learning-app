package io.github.leroyjg.arabe.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.engine.ActivityStats
import io.github.leroyjg.arabe.engine.StudyTotals
import io.github.leroyjg.arabe.ui.Figure
import io.github.leroyjg.arabe.ui.FigureRow
import io.github.leroyjg.arabe.ui.HeaderCount
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.QuietButton
import java.time.LocalDate

/** Nombre de semaines du calendrier d'activité. */
private const val CALENDAR_WEEKS = 12

/**
 * Une série de jours : celle des leçons (la flamme) en tête d'Apprendre, celle des révisions (la boucle) en tête de Réviser.
 * L'icône est pâle tant que rien n'a été fait aujourd'hui.
 */
@Composable
fun StreakCount(icon: LouraIcon, stats: ActivityStats, @StringRes description: Int, onClick: () -> Unit) {
    HeaderCount(stats.currentStreak, stringResource(description), onClick) {
        LouraIcon(icon, Modifier.alpha(if (stats.activeToday) 1f else PALE), size = 24.dp)
    }
}

/** Opacité de l'icône d'une série tant que rien n'a été fait aujourd'hui. */
private const val PALE = 0.4f

/**
 * Fenêtre « Ma régularité » : la série des leçons et le temps d'étude (depuis Apprendre), ou la série des révisions
 * (depuis Réviser), chacune avec son calendrier.
 */
@Composable
fun StatsDialog(lessons: ActivityStats?, reviews: ActivityStats?, study: StudyTotals?, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineSmall)
                lessons?.let { StreakBlock(LouraIcon.FLAME, it, R.string.stats_done_lessons, R.string.stats_keep_lessons, R.string.stats_start_lessons) }
                reviews?.let { StreakBlock(LouraIcon.LOOP, it, R.string.stats_done_reviews, R.string.stats_keep_reviews, R.string.stats_start_reviews) }
                study?.let { StudyTimeSection(it) }
                QuietButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text(stringResource(R.string.close)) }
            }
        }
    }
}

/** Une série : les jours d'affilée, la meilleure série, les jours d'étude et le calendrier des dernières semaines. */
@Composable
private fun StreakBlock(icon: LouraIcon, stats: ActivityStats, @StringRes done: Int, @StringRes keep: Int, @StringRes start: Int) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StreakSummary(icon, stats, stringResource(if (stats.activeToday) done else if (stats.currentStreak > 0) keep else start))
        val best = stringResource(R.string.stats_best_streak)
        val days = stringResource(R.string.stats_active_days)
        FigureRow(
            figures = arrayOf(
                { Figure("${stats.bestStreak}", best, it) },
                { Figure("${stats.activeDays}", days, it) },
            ),
        )
        Text(stringResource(R.string.stats_calendar, CALENDAR_WEEKS), style = MaterialTheme.typography.titleSmall)
        ActivityCalendar(stats)
        CalendarLegend()
    }
}

/**
 * Temps d'étude (le « temps de jeu ») : le total, aujourd'hui et cette semaine. Il est compté sans rien afficher
 * pendant les séances.
 */
@Composable
private fun StudyTimeSection(study: StudyTotals) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider(Modifier.padding(bottom = 6.dp), color = scheme.outlineVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LouraIcon(LouraIcon.CLOCK, size = 30.dp)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.study_time_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.study_time_recent, studyDuration(study.todayMillis), studyDuration(study.weekMillis)),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            Text(studyDuration(study.totalMillis), style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** Une durée en minutes (« 25 min », « 3 h », « 12 h 05 »), arrondie à la minute inférieure. */
@Composable
fun studyDuration(millis: Long): String {
    val minutes = (millis / 60_000).toInt()
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> stringResource(R.string.time_minutes, rest)
        rest == 0 -> stringResource(R.string.time_hours, hours)
        else -> stringResource(R.string.time_hours_minutes, hours, rest)
    }
}

@Composable
private fun StreakSummary(icon: LouraIcon, stats: ActivityStats, hint: String) {
    val streak = stats.currentStreak
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LouraIcon(icon, Modifier.alpha(if (stats.activeToday) 1f else PALE), size = 48.dp)
        Column {
            Text(
                if (streak > 0) pluralStringResource(R.plurals.stats_streak_days, streak, streak) else stringResource(R.string.stats_no_streak),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Couleur d'une case du calendrier : verte si une séance a été faite ce jour-là. */
@Composable
private fun dayColor(active: Boolean): Color =
    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)

/** Une colonne par semaine (du lundi au dimanche), la plus récente à droite. */
@Composable
private fun ActivityCalendar(stats: ActivityStats) {
    val weeks = remember(stats) { stats.calendar(CALENDAR_WEEKS) }
    val labels = stringResource(R.string.stats_weekdays).split(' ')
    val today = stats.today
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val labelWidth = 16.dp
        val gap = 3.dp
        val cell = ((maxWidth - labelWidth - gap * CALENDAR_WEEKS) / CALENDAR_WEEKS).coerceAtMost(22.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Column(Modifier.width(labelWidth), verticalArrangement = Arrangement.spacedBy(gap)) {
                labels.forEach { label ->
                    Box(Modifier.height(cell), contentAlignment = Alignment.CenterStart) {
                        // Interligne à la mesure de la lettre : celui du texte courant la ferait dépasser de sa case.
                        Text(label, fontSize = 10.sp, lineHeight = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            weeks.forEach { week ->
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    week.forEach { day -> CalendarCell(day, today, stats, cell) }
                }
            }
        }
    }
}

@Composable
private fun CalendarCell(day: LocalDate, today: LocalDate, stats: ActivityStats, cell: androidx.compose.ui.unit.Dp) {
    val shape = RoundedCornerShape(4.dp)
    if (day.isAfter(today)) {
        Spacer(Modifier.size(cell))
        return
    }
    var modifier = Modifier.size(cell).clip(shape).background(dayColor(day in stats.days))
    if (day == today) modifier = modifier.border(1.5.dp, MaterialTheme.colorScheme.onSurface, shape)
    Box(modifier)
}

@Composable
private fun CalendarLegend() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LegendItem(dayColor(false), stringResource(R.string.stats_legend_none))
        Spacer(Modifier.width(4.dp))
        LegendItem(dayColor(true), stringResource(R.string.stats_legend_done))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
