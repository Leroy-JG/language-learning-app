@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.AppContainer
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.data.learnerToday
import io.github.leroyjg.arabe.reading.LessonKind
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.reading.ReadingLesson
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.LouraFlag
import io.github.leroyjg.arabe.ui.LouraTrophy
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.activity.Confetti
import io.github.leroyjg.arabe.ui.theme.AppTheme

/** Au bout de combien de leçons dans la journée on propose de s'arrêter : la mémoire a besoin d'une nuit. */
internal const val ENOUGH_FOR_TODAY = 3

/** Où en est l'élève : ses leçons finies et ses manches validées ([ReadingCourse.done]), et le plus de bonnes réponses qu'il ait eues à chacune. */
internal class ReadingProgress(val done: Set<String>, val best: Map<String, Int>)

/** Null tant que la base n'a pas répondu. */
@Composable
internal fun rememberProgress(course: ReadingCourse): ReadingProgress? {
    val progress = LocalAppContainer.current.progress
    val completed by progress.completed.collectAsStateWithLifecycle(initialValue = null)
    val bests by progress.bests.collectAsStateWithLifecycle(initialValue = null)
    return remember(course, completed, bests) {
        val finished = completed
        val best = bests
        if (finished == null || best == null) null else ReadingProgress(course.done(finished, best), best)
    }
}

/** Les leçons faites aujourd'hui ; les manches n'y comptent pas : une minute de jeu ne fatigue pas. */
internal suspend fun lessonsToday(container: AppContainer, course: ReadingCourse): Int =
    container.progress.activitiesOn(learnerToday().toEpochDay()).distinct().count { id -> course.lesson(id)?.let { it.round == null } == true }

/**
 * La fin d'une leçon : ce qu'on a vu de plus, où l'on en est, et le pas suivant. Après trois leçons dans la journée, le grand bouton est
 * « À demain » : rien à expliquer.
 */
@Composable
fun LessonEnd(reading: Reading, lesson: ReadingLesson, completed: Set<String>, onClose: () -> Unit, onNextLesson: (String) -> Unit) {
    val container = LocalAppContainer.current
    val scheme = MaterialTheme.colorScheme
    val colors = AppTheme.colors
    val course = reading.course
    val haptics = rememberHaptics()
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        container.sounds.play(SoundEffects.Effect.COMPLETE)
        haptics.success()
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow))
    }
    var today by remember { mutableStateOf(1) }
    LaunchedEffect(Unit) {
        container.progress.idle()
        today = lessonsToday(container, course)
        // La série de jours et le nombre de leçons comptent pour les badges, dans ce monde comme dans l'autre.
        container.badges.evaluate()
    }
    val next = course.next(completed)
    val chapter = course.chapterOf(lesson.id)!!
    val chapterDone = lesson.kind == LessonKind.REVIEW && course.finished(chapter, completed)
    val learned = lesson.introduces.filter { course.letter(it) != null || course.sign(it) != null }
    val known = course.knownLetters(completed).size

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().fullScreen().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
        ) {
            if (chapterDone) LouraTrophy(Modifier.scale(pop.value), size = 128.dp) else LouraFlag(Modifier.scale(pop.value), size = 104.dp)
            Text(
                if (next == null) stringResource(R.string.reading_finished) else if (chapterDone) stringResource(R.string.reading_end_chapter, chapter.number) else stringResource(R.string.reading_end),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.text(colors.correct),
                textAlign = TextAlign.Center,
            )
            if (chapterDone) Prose(stringResource(R.string.reading_end_chapter_text, chapter.goal.replaceFirstChar { it.lowercase() }), style = MaterialTheme.typography.titleMedium)
            if (learned.isNotEmpty()) {
                Text(stringResource(R.string.reading_end_learned), style = MaterialTheme.typography.titleMedium)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        learned.forEach { id ->
                            val letter = course.letter(id)
                            if (letter != null) SoundTile(reading, letter.ar, Modifier.widthIn(min = 96.dp), label = letter.name, ipa = letter.ipa, sound = letter.nameSound)
                            else course.sign(id)!!.let { s -> s.samples.first().ar.let { SoundTile(reading, it, Modifier.widthIn(min = 96.dp), label = s.arabicName ?: s.name, ipa = s.arabicIpa ?: s.ipa, sound = s.nameSounds.firstOrNull() ?: it) } }
                        }
                    }
                }
            }
            if (known > 0) Text(pluralStringResource(R.plurals.reading_letters_seen, known, known), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
            val pause = today >= ENOUGH_FOR_TODAY && next != null
            Spacer(Modifier.height(6.dp))
            when {
                next == null -> LouraButton(stringResource(R.string.continue_), onClick = onClose, modifier = Modifier.fillMaxWidth())
                pause -> {
                    LouraButton(stringResource(R.string.reading_end_stop), onClick = onClose, modifier = Modifier.fillMaxWidth())
                    QuietButton(onClick = { onNextLesson(next.id) }) { Text(stringResource(R.string.reading_end_more)) }
                }
                else -> {
                    LouraButton(stringResource(R.string.reading_end_next), onClick = { onNextLesson(next.id) }, modifier = Modifier.fillMaxWidth())
                    QuietButton(onClick = onClose) { Text(stringResource(R.string.reading_end_enough)) }
                }
            }
        }
        if (chapterDone || learned.isNotEmpty()) {
            Confetti(listOf(scheme.primary, colors.gold, colors.dialogue, colors.grammar, colors.correct, scheme.secondary), Modifier.fillMaxSize(), count = if (chapterDone) 150 else 70)
        }
    }
}
