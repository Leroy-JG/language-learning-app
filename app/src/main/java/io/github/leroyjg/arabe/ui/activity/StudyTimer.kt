package io.github.leroyjg.arabe.ui.activity

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.engine.StudyClock
import io.github.leroyjg.arabe.engine.StudyKind
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.ui.LocalAppContainer
import kotlinx.coroutines.delay

/** Toutes les 30 secondes, le temps compté est enregistré (rien n'est perdu si Android ferme l'app). */
private const val SAVE_EVERY_MILLIS = 30_000L

private fun now(): Long = SystemClock.elapsedRealtime()

/** À quoi compte le temps passé sur [screen] : une séance mélangée change de sorte d'un écran à l'autre. */
private fun SessionKind.studyKind(screen: Screen?): StudyKind = when (this) {
    is SessionKind.Lesson -> StudyKind.LESSONS
    SessionKind.VocabularyReview -> StudyKind.VOCABULARY
    is SessionKind.GrammarReview -> StudyKind.GRAMMAR
    SessionKind.ConjugationReview -> StudyKind.CONJUGATION
    is SessionKind.FullReview -> when (modules[screen?.id]) {
        CardKind.GRAMMAR -> StudyKind.GRAMMAR
        CardKind.CONJUGATION -> StudyKind.CONJUGATION
        CardKind.READING -> StudyKind.LETTERS
        CardKind.ITEM, null -> StudyKind.VOCABULARY
    }
}

/**
 * Compte, sans rien afficher, le temps d'étude de la séance en cours (leçon ou défi, révision du vocabulaire ou de
 * la grammaire) : seulement quand l'écran de la séance est visible, et au plus cinq minutes après le dernier geste
 * (voir [StudyClock]). Renvoie le modificateur qui repère les gestes, à poser sur l'écran de la séance ; il ne
 * consomme aucun toucher.
 */
@Composable
fun rememberStudyTimer(kind: SessionKind, screen: Screen?): Modifier = rememberStudyTimer(kind.studyKind(screen))

/** Le temps passé dans « L'alphabet arabe » : ses leçons comptent avec les leçons, ses cartes avec les révisions de vocabulaire. */
@Composable
fun rememberReadingTimer(review: Boolean = false): Modifier = rememberStudyTimer(if (review) StudyKind.LETTERS else StudyKind.LESSONS)

@Composable
private fun rememberStudyTimer(studyKind: StudyKind): Modifier {
    val store = LocalAppContainer.current.studyTime
    val clock = remember { StudyClock() }
    LifecycleResumeEffect(studyKind) {
        clock.resume(now())
        onPauseOrDispose {
            clock.pause(now())
            store.add(studyKind, clock.take(now()))
        }
    }
    LaunchedEffect(studyKind) {
        while (true) {
            delay(SAVE_EVERY_MILLIS)
            store.add(studyKind, clock.take(now()))
        }
    }
    return Modifier.pointerInput(clock) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial)
                clock.touch(now())
            }
        }
    }
}
