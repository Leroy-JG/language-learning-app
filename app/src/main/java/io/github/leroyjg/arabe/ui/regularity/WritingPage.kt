package io.github.leroyjg.arabe.ui.regularity

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.engine.CivilDate
import io.github.leroyjg.arabe.engine.MINUTE_MILLIS
import io.github.leroyjg.arabe.engine.Regularity
import io.github.leroyjg.arabe.engine.RegularityDay
import io.github.leroyjg.arabe.engine.RegularityMonth
import io.github.leroyjg.arabe.ui.CALAM_LEAN
import io.github.leroyjg.arabe.ui.home.durationText
import io.github.leroyjg.arabe.ui.home.studyDuration
import io.github.leroyjg.arabe.ui.inkMark
import io.github.leroyjg.arabe.ui.theme.AppTheme
import java.util.Locale
import kotlin.math.roundToInt

/*
 * La page d'écriture d'un mois (docs/regularite.md) : une ligne par semaine et, chaque jour étudié, un trait de calame fait comme le lām du
 * logo, le corps vert pour les leçons et la pointe dorée pour la révision. Plus il est haut, plus on a étudié. Les jours qui se suivent
 * sont liés sur la ligne, comme les lettres d'un mot arabe ; un jour manqué la coupe.
 */

/** La place des traits, au-dessus de la ligne. */
private val StrokeArea = 58.dp
private val StrokeWidth = 11.dp

/** La fente entre le corps du trait et sa pointe. */
private val Slit = 2.2.dp

/** L'épaisseur de ce qui lie un jour au suivant. */
private val LinkHeight = 4.dp

/** Un trait plein vaut au moins ce temps-là : un mois de très courtes séances garde des traits courts. */
private const val SCALE_MIN_MILLIS = 30 * MINUTE_MILLIS

/** Ce qui reste de l'encre des jours du mois voisin. */
private const val NEIGHBOUR = 0.38f

/** La page s'écrit en moins d'une seconde : le calame suit la ligne, et les traits montent derrière lui, plusieurs jours à la fois. */
private const val WRITE_MILLIS = 900
private const val RISING_DAYS = 8f

@Composable
fun WritingPage(regularity: Regularity, month: RegularityMonth, onOpen: (Long) -> Unit, modifier: Modifier = Modifier) {
    val written = remember(month.month) { Animatable(0f) }
    LaunchedEffect(month.month) { written.animateTo(1f, tween(WRITE_MILLIS, easing = LinearEasing)) }
    // La place du temps de la semaine suit la taille des caractères du téléphone.
    val end = with(LocalDensity.current) { 52.sp.toDp() }
    Column(modifier) {
        Row(Modifier.padding(bottom = 2.dp)) {
            stringResource(R.string.stats_weekdays).split(' ').forEach { letter ->
                Text(
                    letter,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.width(end))
        }
        month.weeks.forEachIndexed { i, week -> WritingLine(regularity, month, week, first = i * 7, { written.value }, end, onOpen) }
    }
}

/** Une semaine : ses traits sur la ligne, le numéro des jours dessous et le temps de la semaine au bout. */
@Composable
private fun WritingLine(
    regularity: Regularity,
    month: RegularityMonth,
    week: List<RegularityDay>,
    /** La place du lundi dans la page, pour l'écrire à son tour. */
    first: Int,
    written: () -> Float,
    end: Dp,
    onOpen: (Long) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val inks = Inks(scheme.primary, AppTheme.colors.gold, scheme.surface)
    val rule = scheme.outline
    val scale = maxOf(month.longestMillis, SCALE_MIN_MILLIS)
    val count = month.weeks.size * 7
    Row(Modifier.fillMaxWidth()) {
        Row(
            Modifier.weight(1f).drawBehind {
                val y = (StrokeArea + LinkHeight / 2).toPx()
                drawLine(rule, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx())
                // Des cases d'un nombre entier de points : deux jours liés se touchent sans couture.
                fun edge(i: Int) = (size.width * i / week.size).roundToInt().toFloat()
                week.forEachIndexed { i, day ->
                    if (day.isEmpty) return@forEachIndexed
                    // Où en est le calame, en jours depuis le début de cette case.
                    val pen = written() * (count + RISING_DAYS + 1) - first - i
                    if (pen <= 0f) return@forEachIndexed
                    val left = edge(i)
                    val cell = edge(i + 1) - left
                    val neighbour = day !in month
                    drawLink(regularity, day, left, cell, pen.coerceAtMost(1f), inks.of(day.hasLessons, neighbour))
                    val toRise = 1f - ((pen - 0.5f) / RISING_DAYS).coerceIn(0f, 1f)
                    drawDay(day, left + (cell - StrokeWidth.toPx()) / 2, scale, 1f - toRise * toRise, inks.of(true, neighbour), inks.of(false, neighbour))
                }
            },
        ) {
            week.forEach { day -> DayCell(day, day in month, regularity.today, onOpen, Modifier.weight(1f)) }
        }
        Box(Modifier.width(end).height(StrokeArea + LinkHeight), contentAlignment = Alignment.BottomEnd) {
            val total = week.sumOf { it.totalMillis }
            if (total >= MINUTE_MILLIS) {
                Text(
                    studyDuration(total),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/** Les encres de la page, sur le papier [paper] : plus pâles pour un jour du mois voisin. */
private class Inks(private val lessons: Color, private val reviews: Color, private val paper: Color) {
    fun of(lesson: Boolean, neighbour: Boolean): Color {
        val ink = if (lesson) lessons else reviews
        return if (neighbour) lerp(paper, ink, NEIGHBOUR) else ink
    }
}

/**
 * Ce qui pose le trait sur la ligne ; jusqu'aux bords de la case si la veille ou le lendemain comptent aussi. [written] : la part de la case
 * que le calame a déjà parcourue.
 */
private fun DrawScope.drawLink(regularity: Regularity, day: RegularityDay, left: Float, cell: Float, written: Float, ink: Color) {
    val width = StrokeWidth.toPx()
    val foot = left + (cell - width) / 2
    val from = if (day.counts && regularity.day(day.epochDay - 1).counts) left else foot
    val to = if (day.counts && regularity.day(day.epochDay + 1).counts) left + cell else foot + width
    val end = minOf(to, left + cell * written)
    if (end > from) drawRect(ink, Offset(from, StrokeArea.toPx()), Size(end - from, LinkHeight.toPx()))
}

/**
 * Le trait d'un jour, à partir de [x] : le corps ([lessons]), une fente, la pointe ([reviews]). [scale] : le temps d'un trait plein ;
 * [risen] : la part de sa hauteur déjà montée.
 */
private fun DrawScope.drawDay(day: RegularityDay, x: Float, scale: Long, risen: Float, lessons: Color, reviews: Color) {
    if (risen <= 0f) return
    val lean = StrokeWidth.toPx() * CALAM_LEAN
    val both = day.hasLessons && day.hasReviews
    val slit = if (both) Slit.toPx() else 0f
    val full = StrokeArea.toPx() - lean - slit
    // Un jour d'avant le compteur de temps a un petit trait, le même pour tous ; un jour compté en a toujours un qui se voit.
    fun height(shown: Boolean, millis: Long, unknown: Dp, least: Float): Float = when {
        !shown -> 0f
        day.study == null -> unknown.toPx()
        else -> maxOf(full * millis / scale, least)
    }
    val short = lean + 3.dp.toPx()
    var body = height(day.hasLessons, day.lessonMillis, 15.dp, short)
    var nib = height(day.hasReviews, day.reviewMillis, if (both) 6.dp else 9.dp, if (both) 3.5.dp.toPx() else short)
    val fit = (full / (body + nib)).coerceAtMost(1f) * risen
    body *= fit
    nib *= fit

    val base = StrokeArea.toPx()
    if (day.hasLessons) drawSlab(x, base, body, lean, flat = true, lessons)
    if (day.hasReviews) drawSlab(x, if (both) base - body - slit else base, nib, lean, flat = !both, reviews)
}

/** Un morceau de trait, coupé en biais en haut comme le bec du logo, et en bas aussi s'il n'est pas posé sur la ligne ([flat]). */
private fun DrawScope.drawSlab(x: Float, bottom: Float, height: Float, lean: Float, flat: Boolean, ink: Color) {
    val right = x + StrokeWidth.toPx()
    val top = bottom - height
    val path = Path().apply {
        moveTo(x, if (flat) bottom else bottom + lean)
        lineTo(right, bottom)
        lineTo(right, top)
        lineTo(x, if (flat) minOf(top + lean, bottom) else top + lean)
        close()
    }
    drawPath(path, ink)
}

/** La case d'un jour, avec son numéro sous la ligne ; s'il a quelque chose à montrer, la toucher ouvre sa fiche. */
@Composable
private fun DayCell(day: RegularityDay, inMonth: Boolean, today: Long, onOpen: (Long) -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val isToday = day.epochDay == today
    val open = if (day.isEmpty) {
        Modifier
    } else {
        val description = dayDescription(day)
        Modifier.clickable { onOpen(day.epochDay) }.semantics { contentDescription = description }
    }
    Column(
        modifier.clip(RoundedCornerShape(11.dp)).then(open).padding(top = StrokeArea + LinkHeight + 3.dp, bottom = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val alpha = if (!inMonth) NEIGHBOUR else if (day.epochDay > today) 0.55f else 1f
        Text(
            "${CivilDate.of(day.epochDay).day}",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium),
            color = (if (isToday) scheme.onSurface else scheme.onSurfaceVariant).copy(alpha = alpha),
            maxLines = 1,
            modifier = if (isToday) Modifier.inkMark(AppTheme.colors.markerMemo) else Modifier,
        )
    }
}

/** Ce que dit un lecteur d'écran sur un jour : « mardi 22 décembre : leçons 27 min, révision 19 min ». */
@Composable
private fun dayDescription(day: RegularityDay): String {
    val minutes = day.minutes
    val parts = mutableListOf<String>()
    if (day.hasLessons) parts += timedPart(R.string.regularity_lessons, minutes.lessons)
    if (day.hasReviews) parts += timedPart(R.string.regularity_reviews, minutes.reviews)
    return stringResource(R.string.regularity_day_description, dayName(day.epochDay), parts.joinToString(", "))
}

@Composable
private fun timedPart(@StringRes name: Int, minutes: Int): String {
    val label = stringResource(name).lowercase(Locale.FRENCH)
    return if (minutes > 0) "$label ${durationText(minutes)}" else label
}
