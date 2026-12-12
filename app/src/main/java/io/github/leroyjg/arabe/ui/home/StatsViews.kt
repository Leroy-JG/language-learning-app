package io.github.leroyjg.arabe.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.engine.ActivityStats
import io.github.leroyjg.arabe.engine.StudyKind
import io.github.leroyjg.arabe.engine.StudyTotals
import io.github.leroyjg.arabe.ui.theme.AppTheme
import java.time.LocalDate

/** Nombre de semaines du calendrier d'activité. */
private const val CALENDAR_WEEKS = 12

/**
 * Pastille de l'en-tête : la série de jours (🔥) et, autour, l'anneau de l'objectif du jour.
 * La flamme est pâle tant que rien n'a été fait aujourd'hui.
 */
@Composable
fun StreakChip(stats: ActivityStats, goal: Int, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val pill = RoundedCornerShape(50)
    val description = stringResource(R.string.stats_chip_description)
    Row(
        Modifier.clip(pill)
            .background(scheme.secondaryContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
            .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        GoalRing(fraction = stats.goalFraction(goal), size = 26f) {
            Text("🔥", fontSize = 13.sp, modifier = Modifier.alpha(if (stats.activeToday) 1f else 0.45f))
        }
        Text(
            "${stats.currentStreak}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = scheme.onSecondaryContainer,
        )
    }
}

/** Anneau de progression (objectif du jour) avec un contenu au centre. */
@Composable
private fun GoalRing(fraction: Float, size: Float, content: @Composable () -> Unit) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), spring(stiffness = 120f), label = "objectif")
    val track = MaterialTheme.colorScheme.surfaceVariant
    val fill = MaterialTheme.colorScheme.primary
    Box(Modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size.dp)) {
            val stroke = 3.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(track, 0f, 360f, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke))
            if (animated > 0f) {
                drawArc(
                    fill,
                    -90f,
                    360f * animated,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        content()
    }
}

/** Fenêtre « Ma régularité » : série, objectif du jour, chiffres, temps d'étude et calendrier des dernières semaines. */
@Composable
fun StatsDialog(stats: ActivityStats, study: StudyTotals, goal: Int, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineSmall)
                StreakSummary(stats)
                TodayGoal(stats, goal)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberTile(stringResource(R.string.stats_best_streak), "${stats.bestStreak}", Modifier.weight(1f))
                    NumberTile(stringResource(R.string.stats_active_days), "${stats.activeDays}", Modifier.weight(1f))
                    NumberTile(stringResource(R.string.stats_total_xp), "${stats.totalXp}", Modifier.weight(1f))
                }
                StudyTimeSection(study)
                Text(
                    stringResource(R.string.stats_calendar, CALENDAR_WEEKS),
                    style = MaterialTheme.typography.titleSmall,
                )
                ActivityCalendar(stats, goal)
                CalendarLegend()
                Text(
                    stringResource(R.string.stats_goal_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text(stringResource(R.string.close)) }
            }
        }
    }
}

/**
 * Temps d'étude (le « temps de jeu ») : le total, aujourd'hui et cette semaine, puis la part des leçons et de chaque
 * révision. Il est compté sans rien afficher pendant les séances.
 */
@Composable
private fun StudyTimeSection(study: StudyTotals) {
    val scheme = MaterialTheme.colorScheme
    val colors = AppTheme.colors
    Column(
        Modifier.fillMaxWidth().background(scheme.surfaceVariant, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("⏳", fontSize = 24.sp)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.study_time_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.study_time_recent, studyDuration(study.todayMillis), studyDuration(study.weekMillis)),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            Text(studyDuration(study.totalMillis), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        }
        if (study.totalMillis < 60_000) {
            Text(stringResource(R.string.study_time_empty), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        } else {
            StudyTimeRow(stringResource(R.string.study_time_lessons), study.millis(StudyKind.LESSONS), study.totalMillis, scheme.primary)
            StudyTimeRow(stringResource(R.string.study_time_vocabulary), study.millis(StudyKind.VOCABULARY), study.totalMillis, colors.vocabulary)
            StudyTimeRow(stringResource(R.string.study_time_grammar), study.millis(StudyKind.GRAMMAR), study.totalMillis, colors.grammar)
        }
    }
}

/** Une ligne du temps d'étude : la sorte, sa durée et sa part du total. */
@Composable
private fun StudyTimeRow(label: String, millis: Long, totalMillis: Long, color: Color) {
    val fraction = if (totalMillis > 0) (millis.toFloat() / totalMillis).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).background(color, RoundedCornerShape(50)))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(studyDuration(millis), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = color,
            trackColor = MaterialTheme.colorScheme.surface,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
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
private fun StreakSummary(stats: ActivityStats) {
    val streak = stats.currentStreak
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("🔥", fontSize = 34.sp, modifier = Modifier.alpha(if (stats.activeToday) 1f else 0.45f))
        Column {
            Text(
                if (streak > 0) pluralStringResource(R.plurals.stats_streak_days, streak, streak) else stringResource(R.string.stats_no_streak),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            val hint = when {
                stats.activeToday -> null
                streak > 0 -> stringResource(R.string.stats_keep_streak)
                else -> stringResource(R.string.stats_start_streak)
            }
            hint?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TodayGoal(stats: ActivityStats, goal: Int) {
    val fraction = stats.goalFraction(goal)
    val animated by animateFloatAsState(fraction, spring(stiffness = 120f), label = "objectif du jour")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            if (fraction >= 1f) stringResource(R.string.stats_goal_reached) else stringResource(R.string.stats_today, stats.todayXp, goal),
            style = MaterialTheme.typography.titleSmall,
            color = if (fraction >= 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier.fillMaxWidth().height(10.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun NumberTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)).padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

/** Couleur d'une case du calendrier selon l'XP du jour. */
@Composable
private fun dayColor(xp: Int, goal: Int, active: Boolean): Color {
    val scheme = MaterialTheme.colorScheme
    return when {
        !active -> scheme.surfaceVariant
        xp >= goal -> scheme.primary
        else -> scheme.primary.copy(alpha = 0.4f)
    }
}

/** Une colonne par semaine (du lundi au dimanche), la plus récente à droite. */
@Composable
private fun ActivityCalendar(stats: ActivityStats, goal: Int) {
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
                        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            weeks.forEach { week ->
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    week.forEach { day -> CalendarCell(day, today, stats, goal, cell) }
                }
            }
        }
    }
}

@Composable
private fun CalendarCell(day: LocalDate, today: LocalDate, stats: ActivityStats, goal: Int, cell: androidx.compose.ui.unit.Dp) {
    val shape = RoundedCornerShape(4.dp)
    if (day.isAfter(today)) {
        Spacer(Modifier.size(cell))
        return
    }
    val total = stats.days[day]
    var modifier = Modifier.size(cell).clip(shape).background(dayColor(total?.xp ?: 0, goal, total != null))
    if (day == today) modifier = modifier.border(1.5.dp, MaterialTheme.colorScheme.onSurface, shape)
    Box(modifier)
}

@Composable
private fun CalendarLegend() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LegendItem(dayColor(0, 1, false), stringResource(R.string.stats_legend_none))
        Spacer(Modifier.width(4.dp))
        LegendItem(dayColor(0, 1, true), stringResource(R.string.stats_legend_some))
        Spacer(Modifier.width(4.dp))
        LegendItem(dayColor(1, 1, true), stringResource(R.string.stats_legend_goal))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
