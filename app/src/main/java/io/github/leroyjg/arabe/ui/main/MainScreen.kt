package io.github.leroyjg.arabe.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.data.ContentState
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.home.LearnScreen
import io.github.leroyjg.arabe.ui.reading.LettersReviewTab
import io.github.leroyjg.arabe.ui.reading.ReadingHome
import io.github.leroyjg.arabe.ui.reading.WorldChoiceScreen
import io.github.leroyjg.arabe.ui.review.ReviewScreen
import io.github.leroyjg.arabe.ui.settings.SettingsScreen
import io.github.leroyjg.arabe.ui.theme.AppTheme

private enum class Tab(val label: Int, val icon: LouraIcon) {
    LEARN(R.string.tab_learn, LouraIcon.BOOK),
    REVIEW(R.string.tab_review, LouraIcon.LOOP),
    SETTINGS(R.string.tab_settings, LouraIcon.SLIDERS),
}

/** Écran principal : trois onglets en bas (Apprendre, Réviser, Paramètres), pour les cours ou pour « Lire l'arabe » ([World]). */
@Composable
fun MainScreen(
    onOpenActivity: (String) -> Unit,
    onStartAll: () -> Unit,
    onStartVocabulary: (String?) -> Unit,
    onStartGrammar: (String?) -> Unit,
    onStartConjugation: (String?, String?) -> Unit,
    onOpenBadges: () -> Unit,
    onOpenRegularity: () -> Unit,
    onOpenReadingLesson: (String) -> Unit,
    onStartLetters: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(Tab.LEARN.ordinal) }
    // Chaque onglet garde son état (défilement, sections ouvertes) quand on passe à un autre.
    val states = rememberSaveableStateHolder()
    BackHandler(enabled = tab != Tab.LEARN.ordinal) { tab = Tab.LEARN.ordinal }

    // Leçons terminées avant l'arrivée des révisions : leurs mots entrent dans la mémoire une fois.
    val container = LocalAppContainer.current
    val content by container.content.state.collectAsStateWithLifecycle()
    LaunchedEffect(content) {
        (content as? ContentState.Ready)?.let {
            container.review.backfill(it.course, container.progress.dao)
            // Les badges : premier calcul (rattrapage en silence la toute première fois).
            container.badges.attach(it.course)
        }
    }

    val settings by container.settings.state.collectAsStateWithLifecycle()
    // Badge « Rendez-vous » : un rappel activé.
    LaunchedEffect(settings.reminderEnabled, settings.reviewReminderEnabled) { container.badges.evaluate() }
    // La question du départ : sais-tu lire l'arabe ? Jamais posée à qui a déjà fait une leçon.
    val completed by container.progress.completed.collectAsStateWithLifecycle(initialValue = null)
    val world = settings.world
    if (world == null) {
        val done = completed ?: return
        if (done.isEmpty()) {
            WorldChoiceScreen(onChoose = { chosen -> container.settings.update { it.copy(world = chosen) } })
        } else {
            LaunchedEffect(Unit) { container.settings.update { it.copy(world = World.COURSES) } }
        }
        return
    }
    val reading = world == World.READING
    if (!reading && !settings.welcomeSeen) {
        WelcomeDialog(onDone = { container.settings.update { it.copy(welcomeSeen = true) } })
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { t -> TabItem(t, selected = tab == t.ordinal, onClick = { tab = t.ordinal }) }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            // Chaque monde garde ses propres onglets.
            states.SaveableStateProvider("$world $tab") {
                when (Tab.entries[tab]) {
                    Tab.LEARN -> if (reading) ReadingHome(
                        onOpenLesson = onOpenReadingLesson,
                        onStartReview = onStartLetters,
                        onOpenRegularity = onOpenRegularity,
                        onOpenCourses = { container.settings.update { it.copy(world = World.COURSES) } },
                    ) else LearnScreen(onOpenActivity = onOpenActivity, onOpenBadges = onOpenBadges, onOpenRegularity = onOpenRegularity)
                    Tab.REVIEW -> if (reading) LettersReviewTab(
                        onStart = onStartLetters,
                        onGoLearn = { tab = Tab.LEARN.ordinal },
                        onOpenRegularity = onOpenRegularity,
                    ) else ReviewScreen(
                        onStartAll = onStartAll,
                        onStartVocabulary = onStartVocabulary,
                        onStartGrammar = onStartGrammar,
                        onStartConjugation = onStartConjugation,
                        onOpenActivity = onOpenActivity,
                        onOpenRegularity = onOpenRegularity,
                        onGoLearn = { tab = Tab.LEARN.ordinal },
                    )
                    Tab.SETTINGS -> SettingsScreen(onSwitchWorld = { tab = Tab.LEARN.ordinal })
                }
            }
        }
    }
}

/** Un onglet ; ouvert, son icône prend ses couleurs. */
@Composable
private fun RowScope.TabItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier.weight(1f)
            .heightIn(min = 80.dp)
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        // Fermé : d'une seule teinte, opaque pour que les formes qui se croisent ne se voient pas.
        LouraIcon(tab.icon, size = 27.dp, tint = if (selected) Color.Unspecified else lerp(scheme.onSurfaceVariant, scheme.surface, 0.3f))
        Text(
            stringResource(tab.label),
            // Les gros caractères du téléphone sont suivis jusqu'où trois mots tiennent côte à côte.
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp * (1.4f / LocalDensity.current.fontScale).coerceAtMost(1f), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
            color = if (selected) AppTheme.colors.accent else scheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
