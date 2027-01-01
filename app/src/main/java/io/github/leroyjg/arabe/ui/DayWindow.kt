package io.github.leroyjg.arabe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.leroyjg.arabe.review.ReviewCard
import kotlinx.coroutines.delay

/*
 * La fenêtre du jour, dans les deux mondes (« L'alphabet arabe » : `ReadingWindows.kt` ; les cours : `ui/review/DayReview.kt`) : à la première
 * ouverture de chaque journée, ce qu'il y a à revoir.
 */

/** La journée de l'élève (de 3 h à 3 h, `LearnerDay`), relue à chaque retour : l'app peut rester ouverte d'un jour à l'autre. */
@Composable
fun rememberLearnerDay(): Long {
    val container = LocalAppContainer.current
    var today by remember { mutableLongStateOf(container.review.today()) }
    LifecycleResumeEffect(Unit) {
        today = container.review.today()
        onPauseOrDispose { }
    }
    return today
}

/** Quelque chose a déjà été appris ou révisé dans la journée [today] : ce n'est plus la première ouverture. */
fun workedToday(cards: List<ReviewCard>, today: Long): Boolean = cards.any { it.lastReviewDay >= today }

/**
 * Ouvre la fenêtre du jour une seule fois par journée, quel que soit le monde ouvert : s'il y a quelque chose à revoir ([due]) et si rien
 * n'a encore été fait aujourd'hui.
 */
@Composable
fun rememberDayWindow(cards: List<ReviewCard>, today: Long, due: Boolean): MutableState<Boolean> {
    val settings = LocalAppContainer.current.settings
    val open = rememberSaveable { mutableStateOf(false) }
    val worked = remember(cards, today) { workedToday(cards, today) }
    LaunchedEffect(today, due, worked) {
        if (!due || worked || settings.current.greetedDay == today) return@LaunchedEffect
        delay(OPENING_MILLIS)
        open.value = true
        settings.update { it.copy(greetedDay = today) }
    }
    return open
}

/** Le temps que l'accueil s'affiche, avant la fenêtre. */
private const val OPENING_MILLIS = 600L

/** Une petite fenêtre : une page de cahier en haut, puis le texte et les boutons. */
@Composable
fun PageWindow(onDismiss: () -> Unit, page: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = scheme.surface, modifier = Modifier.widthIn(max = 420.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth().background(scheme.background)) { page() }
                Column(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content,
                )
            }
        }
    }
}
