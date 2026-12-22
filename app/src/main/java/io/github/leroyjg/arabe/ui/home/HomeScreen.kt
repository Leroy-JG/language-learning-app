@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.leroyjg.arabe.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.content.Chapter
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Level
import io.github.leroyjg.arabe.content.isGraded
import io.github.leroyjg.arabe.data.studyTotals
import io.github.leroyjg.arabe.engine.ActivityStats
import io.github.leroyjg.arabe.engine.CourseProgress
import io.github.leroyjg.arabe.engine.TimeEstimate
import io.github.leroyjg.arabe.ui.CourseBadge
import io.github.leroyjg.arabe.ui.IconImages
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.WithContent
import io.github.leroyjg.arabe.ui.keepOpenedOnTop
import io.github.leroyjg.arabe.ui.lamLogo
import io.github.leroyjg.arabe.ui.icon
import io.github.leroyjg.arabe.ui.label
import io.github.leroyjg.arabe.ui.badges.BadgesButton
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.OneLineText
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme
import java.time.LocalDate

private fun levelOf(course: Course, activity: Activity?): Level? =
    activity?.let { a -> course.chapter(a.chapterId)?.let { course.levelOf(it) } }

/**
 * Onglet « Apprendre » : le tome choisi, sa progression, et ses chapitres en accordéon.
 * Rien n'est verrouillé : chaque leçon s'ouvre quand on veut.
 */
@Composable
fun LearnScreen(onOpenActivity: (String) -> Unit, onOpenBadges: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithContent { ready ->
            val container = LocalAppContainer.current
            val completed by container.progress.completed.collectAsStateWithLifecycle(initialValue = null)
            val done = completed
            if (done == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithContent
            }
            val course = ready.course
            val progress = remember(course, done) { CourseProgress(course, done) }
            // Régularité : série de jours, objectif du jour (calculés à partir de l'historique daté).
            val lessonEntries by container.progress.lessonEntries.collectAsStateWithLifecycle(initialValue = null)
            val lessonStats = remember(lessonEntries) { lessonEntries?.let { ActivityStats(it, LocalDate.now()) } }
            // Temps d'étude (compté en silence pendant les séances), montré dans « Ma régularité ».
            val studyDays by container.studyTime.days.collectAsStateWithLifecycle()
            val study = remember(studyDays) { studyTotals(studyDays) }
            var showStats by rememberSaveable { mutableStateOf(false) }
            // Leçon dont la fenêtre de présentation est ouverte (null = aucune).
            var sheetId by rememberSaveable { mutableStateOf<String?>(null) }
            // Le tome choisi à la main est retenu d'un lancement de l'app à l'autre.
            var chosenLevel by rememberSaveable { mutableStateOf(container.settings.current.chosenLevel) }
            // Sans choix à la main : le cours de la leçon à reprendre (celle qui suit la plus avancée des leçons faites).
            val level = course.levels.firstOrNull { it.id == chosenLevel }
                ?: levelOf(course, progress.resume ?: progress.furthest)
                ?: course.levels.first()
            // La leçon à reprendre dans ce tome : celle qui suit la plus avancée des leçons faites (les leçons sautées
            // restent ouvertes, mais on ne ramène pas en arrière) ; null quand la dernière leçon du tome est faite.
            val next = progress.resumeIn(level)
            val nextChapter = next?.chapterId

            // Une seule carte ouverte à la fois ; au départ, celle de la leçon à reprendre.
            var openId by rememberSaveable(level.id) { mutableStateOf(nextChapter) }
            val listState = rememberLazyListState()
            var scrolledFor by rememberSaveable { mutableStateOf<String?>(null) }
            LaunchedEffect(level.id) {
                if (scrolledFor != level.id) {
                    scrolledFor = level.id
                    val index = level.chapters.indexOfFirst { it.id == nextChapter }
                    // Leçon à reprendre en tête d'un chapitre : le chapitre terminé juste avant reste visible en haut,
                    // la carte ouverte juste dessous ; sinon, la carte ouverte en haut.
                    val startsChapter = index > 0 && level.chapters[index].activities.firstOrNull() == next
                    val top = if (startsChapter) index - 1 else index
                    // Toujours, même vers le haut : la liste est la même d'un cours à l'autre et garderait sinon la
                    // place du cours précédent (on arrivait à la fin d'un cours jamais commencé).
                    listState.scrollToItem(top.coerceAtLeast(0))
                }
            }
            val tracker = remember { NextTracker() }
            val scope = rememberCoroutineScope()

            Column(Modifier.fillMaxSize()) {
                // Le tome est validé quand son examen final est réussi.
                val validated = level.chapters.any { chapter ->
                    chapter.activities.any { it.file.type == ActivityType.EXAM && progress.isCompleted(it) }
                }
                LevelHeader(
                    course = course,
                    level = level,
                    fraction = progress.fraction(level),
                    fractionOf = { progress.fraction(it) },
                    validated = validated,
                    lessonStats = lessonStats,
                    onOpenStats = { showStats = true },
                    onBadges = onOpenBadges,
                    onChoose = { id ->
                        chosenLevel = id
                        container.settings.update { s -> s.copy(chosenLevel = id) }
                    },
                )
                Box(Modifier.fillMaxSize()) {
                    val bottomZone = with(LocalDensity.current) { 96.dp.toPx() }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().onGloballyPositioned { coordinates ->
                            val bounds = coordinates.boundsInWindow()
                            tracker.viewportTop = bounds.top
                            tracker.viewportBottom = bounds.bottom - bottomZone
                        },
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (level.chapters.isEmpty()) {
                            item(key = "bientot") { LevelSoon() }
                        }
                        itemsIndexed(level.chapters, key = { _, it -> it.id }) { index, chapter ->
                            ChapterCard(
                                chapter = chapter,
                                progress = progress,
                                next = next,
                                tracker = tracker,
                                expanded = chapter.id == openId,
                                onToggle = {
                                    if (chapter.id == openId) {
                                        openId = null
                                    } else {
                                        openId = chapter.id
                                        listState.keepOpenedOnTop(index, chapter.id, scope)
                                    }
                                },
                                onOpenActivity = { sheetId = it },
                            )
                        }
                    }
                    // Bouton « Leçon suivante » : seulement quand la leçon à reprendre n'est pas à l'écran (appel qualifié :
                    // dans une Column, la variante ColumnScope.AnimatedVisibility serait choisie et refusée ici).
                    androidx.compose.animation.AnimatedVisibility(
                        visible = next != null && !tracker.visible && sheetId == null,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp, start = 24.dp, end = 24.dp),
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                    ) {
                        next?.let { NextLessonButton(it, onClick = { sheetId = it.id }) }
                    }
                }
            }
            val sheetActivity = sheetId?.let { course.activity(it) }
            val sheetChapter = sheetActivity?.let { course.chapter(it.chapterId) }
            if (sheetActivity != null && sheetChapter != null) {
                LessonSheet(
                    activity = sheetActivity,
                    chapter = sheetChapter,
                    completed = progress.isCompleted(sheetActivity),
                    onStart = {
                        sheetId = null
                        onOpenActivity(sheetActivity.id)
                    },
                    onDismiss = { sheetId = null },
                )
            }
            if (showStats && lessonStats != null) {
                StatsDialog(lessons = lessonStats, reviews = null, study = study, onDismiss = { showStats = false })
            }
        }
    }
}

// ---------------------------------------------------------------- bouton « Leçon suivante »

/**
 * Dit si la leçon à reprendre est à l'écran : sa ligne rapporte sa position à chaque mise en page (défilement
 * compris) ; le bouton flottant ne s'affiche que quand elle n'est pas visible (carte fermée, liste défilée ailleurs).
 */
private class NextTracker {
    var viewportTop = 0f
    var viewportBottom = Float.MAX_VALUE
    private var owner: Any? = null
    var visible by mutableStateOf(false)
        private set

    fun report(token: Any, coordinates: LayoutCoordinates) {
        owner = token
        val bounds = coordinates.boundsInWindow()
        val center = (bounds.top + bounds.bottom) / 2
        // Une écriture de la même valeur ne recompose rien : on peut l'appeler à chaque image du défilement.
        visible = coordinates.isAttached && bounds.height > 0f && center > viewportTop && center < viewportBottom
    }

    fun forget(token: Any) {
        if (owner === token) {
            owner = null
            visible = false
        }
    }
}

/** Suit la position de la ligne de la leçon à reprendre (et l'oublie quand la ligne disparaît). */
@Composable
private fun Modifier.trackedBy(tracker: NextTracker): Modifier {
    val token = remember { Any() }
    DisposableEffect(tracker, token) { onDispose { tracker.forget(token) } }
    return this.onGloballyPositioned { tracker.report(token, it) }
}

/** Bouton flottant : il ouvre directement la fenêtre de présentation de la leçon à reprendre. */
@Composable
private fun NextLessonButton(activity: Activity, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = scheme.primary,
        contentColor = scheme.onPrimary,
        shadowElevation = 8.dp,
        modifier = Modifier.widthIn(max = 380.dp),
    ) {
        Row(
            Modifier.padding(start = 8.dp, end = 22.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(42.dp).background(scheme.secondary, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = scheme.onSecondary, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f, fill = false)) {
                Text(
                    stringResource(R.string.next_lesson_button),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                RichText(
                    activity.file.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onPrimary.copy(alpha = 0.88f),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * La coche de Loura : un V épais aux bouts arrondis, le trait court doré (comme le bec du lām du logo) et le trait
 * long vert, sur une pastille vert pâle.
 */
@Composable
private fun LouraCheck(modifier: Modifier = Modifier, contentDescription: String? = null) {
    val green = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    Canvas(modifier.then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)) {
        val w = size.minDimension
        drawCircle(green.copy(alpha = 0.14f), radius = w / 2)
        val stroke = w * 0.15f
        val elbow = Offset(w * 0.43f, w * 0.70f)
        drawLine(green, elbow, Offset(w * 0.78f, w * 0.30f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(w * 0.24f, w * 0.50f), elbow, strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

/** Longueur de « Tome de Médine 1 » : le nom du cours en tête d'Apprendre ne dépasse pas cette longueur. */
private const val LEVEL_TITLE_MAX = 16

/**
 * Nom court du cours pour l'en-tête : tel quel s'il tient ; sinon sans sa partie arabe (« Al-Ajroumiya »,
 * « Morphologie 1 »), puis coupé avec des points de suspension.
 */
private fun shortLevelTitle(title: String): String {
    val segments = Markup.parse(title).segments
    var plain = segments.joinToString("") { it.text }.trim()
    if (plain.length > LEVEL_TITLE_MAX && segments.any { it.arabic }) {
        plain = segments.filter { !it.arabic }.joinToString("") { it.text }.trim().trimStart('•').trim()
    }
    return if (plain.length > LEVEL_TITLE_MAX) plain.take(LEVEL_TITLE_MAX).trimEnd() + "\u2026" else plain
}

// ---------------------------------------------------------------- fenêtre de présentation d'une leçon

/**
 * Fenêtre qui s'ouvre au toucher d'une leçon : sa nature, sa durée, le chapitre auquel elle appartient
 * (une phrase dit à quoi il sert) et le bouton « Commencer ».
 */
@Composable
private fun LessonSheet(
    activity: Activity,
    chapter: Chapter,
    completed: Boolean,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scheme = MaterialTheme.colorScheme
    val typeColor = AppTheme.colors.forType(activity.file.type)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = scheme.surface) {
        // Défile si besoin : en très gros caractères, « Commencer » serait sinon hors de l'écran.
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(60.dp).clip(CircleShape).background(typeColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    val image = IconImages.of(activity.file.icon)
                    if (image != null) {
                        Image(painterResource(image), contentDescription = null, modifier = Modifier.size(38.dp))
                    } else {
                        Icon(activity.file.type.icon(), contentDescription = null, tint = typeColor, modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    TypePill(activity.file.type)
                    Spacer(Modifier.height(4.dp))
                    RichText(
                        activity.file.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 21.sp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.background(scheme.surfaceVariant, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp)) {
                    Text(
                        "\u23F1\u00A0" + durationText(TimeEstimate.minutes(activity)),
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurfaceVariant,
                    )
                }
                if (completed) {
                    Row(
                        Modifier.background(scheme.primary, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            stringResource(R.string.lesson_done_tag),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onPrimary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = scheme.outlineVariant)
            Spacer(Modifier.height(20.dp))
            Text(
                (chapter.file.label ?: stringResource(R.string.chapter_label, chapter.file.number)).uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp),
                color = scheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            RichText(
                chapter.file.title.fr,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
            )
            chapter.file.summary?.let { summary ->
                Spacer(Modifier.height(10.dp))
                Text(summary, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(28.dp))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(27.dp)) {
                Text(stringResource(R.string.lesson_start), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.lesson_close))
            }
        }
    }
}

// ---------------------------------------------------------------- en-tête

@Composable
private fun LevelHeader(
    course: Course,
    level: Level,
    fraction: Float,
    fractionOf: (Level) -> Float,
    validated: Boolean,
    lessonStats: ActivityStats?,
    onOpenStats: () -> Unit,
    onBadges: () -> Unit,
    onChoose: (String) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f, fill = false)) {
                val scheme = MaterialTheme.colorScheme
                val pill = RoundedCornerShape(50)
                Row(
                    Modifier.clip(pill)
                        .background(scheme.primary.copy(alpha = 0.09f))
                        .border(1.dp, scheme.primary.copy(alpha = 0.28f), pill)
                        .clickable { menu = true }
                        .padding(start = 6.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CourseBadge(level.id)
                    // Le nom prend la place qui reste ; il rapetisse, puis devient « Tome 1 », s'il en manque : sur un
                    // petit téléphone, le numéro du tome et la flèche du menu restent toujours visibles.
                    val name = shortLevelTitle(level.file.title)
                    OneLineText(
                        name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f, fill = false),
                        short = name.replace(" de Médine", ""),
                    )
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.level_choose),
                        tint = scheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                // Menu élargi : le titre du cours, puis l'avancement (anneau et pourcentage) et la coche du cours en cours.
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, modifier = Modifier.widthIn(min = 320.dp)) {
                    course.levels.forEach { l ->
                        Row(
                            Modifier.fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable {
                                    menu = false
                                    onChoose(l.id)
                                }
                                .padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CourseBadge(l.id)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                RichText(l.file.title, style = MaterialTheme.typography.titleMedium)
                                if (l.chapters.isEmpty()) {
                                    Text(
                                        stringResource(R.string.level_soon),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            if (l.chapters.isNotEmpty()) LevelRing(fractionOf(l)) else Spacer(Modifier.size(LevelRingSize))
                            // Emplacement fixe de la coche : les anneaux restent alignés d'une ligne à l'autre.
                            Box(Modifier.padding(start = 8.dp).size(24.dp), contentAlignment = Alignment.Center) {
                                if (l.id == level.id) Icon(Icons.Filled.Check, contentDescription = null)
                            }
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (lessonStats != null) {
                    Spacer(Modifier.width(8.dp))
                    StreakChip("🔥", lessonStats, R.string.stats_chip_lessons, onClick = onOpenStats)
                }
                // Mes badges (« Signaler un problème » reste dans chaque séance et dans Paramètres).
                BadgesButton(onClick = onBadges)
            }
        }
        if (validated) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = AppTheme.colors.correct, modifier = Modifier.size(20.dp))
                Text(
                    stringResource(if (level.file.bonus) R.string.level_validated_bonus else R.string.level_validated),
                    style = MaterialTheme.typography.titleMedium,
                    color = AppTheme.colors.correct,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        ProgressWithBadge(fraction)
    }
}

/** Durée à la minute près (« 5 min », « 1 h 05 », « 2 h »). */
@Composable
private fun durationText(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> stringResource(R.string.time_minutes, rest)
        rest == 0 -> stringResource(R.string.time_hours, hours)
        else -> stringResource(R.string.time_hours_minutes, hours, rest)
    }
}

/** Barre de progression du tome, avec le pourcentage dans une pastille au bout du remplissage. */
@Composable
private fun ProgressWithBadge(fraction: Float) {
    val green = MaterialTheme.colorScheme.primary
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), spring(stiffness = 120f), label = "tome")
    val percent = (fraction * 100).toInt()
    BoxWithConstraints(Modifier.fillMaxWidth().height(34.dp)) {
        val badgeWidth = 64.dp
        Box(
            Modifier.align(Alignment.CenterStart).fillMaxWidth().height(14.dp)
                .clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Box(
            Modifier.align(Alignment.CenterStart).fillMaxWidth(animated).height(14.dp)
                .clip(RoundedCornerShape(50)).background(green),
        )
        val x = (maxWidth * animated - badgeWidth / 2).coerceIn(0.dp, (maxWidth - badgeWidth).coerceAtLeast(0.dp))
        Box(
            Modifier.align(Alignment.CenterStart).offset(x = x).width(badgeWidth).height(30.dp)
                .background(green, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.level_progress, percent), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

/** Tome dont les chapitres ne sont pas encore publiés. */
@Composable
private fun LevelSoon() {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = scheme.surface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.fillMaxWidth()
                .drawBehind { lamLogo(Offset(size.width / 2, 56.dp.toPx()), 112.dp.toPx(), scheme.primary.copy(alpha = 0.12f), 2.dp.toPx()) }
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Spacer(Modifier.height(64.dp))
            Text(
                stringResource(R.string.level_soon_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.level_soon_body),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ---------------------------------------------------------------- chapitres

/** Carte d'un chapitre : son en-tête, et le fil de ses leçons quand elle est ouverte. */
@Composable
private fun ChapterCard(
    chapter: Chapter,
    progress: CourseProgress,
    next: Activity?,
    tracker: NextTracker,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpenActivity: (String) -> Unit,
) {
    val lessons = chapter.activities.filter { it.file.type != ActivityType.QUIZ }
    val doneCount = lessons.count { progress.isCompleted(it) }
    val chapterDone = chapter.activities.all { progress.isCompleted(it) }
    // Un chapitre « Défi » ou « Le grand défi » ne contient qu'un test noté.
    val graded = chapter.activities.isNotEmpty() && chapter.activities.all { it.file.type.isGraded }
    val scheme = MaterialTheme.colorScheme
    val star = scheme.primary.copy(alpha = 0.10f)
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = scheme.surface,
        border = BorderStroke(1.dp, if (expanded) scheme.primary.copy(alpha = 0.35f) else scheme.outlineVariant),
        shadowElevation = if (expanded) 3.dp else 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .drawBehind {
                        // Logo (lām) en contour, en filigrane dans le coin.
                        lamLogo(Offset(size.width - 44.dp.toPx(), 34.dp.toPx()), 124.dp.toPx(), star, 2.dp.toPx())
                    }
                    .padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Chapitre terminé : la coche de Loura (trait court doré, trait long vert) devant son nom.
                        if (chapterDone) {
                            LouraCheck(Modifier.size(30.dp), contentDescription = stringResource(R.string.chapter_done))
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            (chapter.file.label ?: stringResource(R.string.chapter_label, chapter.file.number)),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                    Text(
                        if (graded) {
                            stringResource(if (chapterDone) R.string.exam_or_quiz_passed else R.string.test_to_pass)
                        } else {
                            stringResource(R.string.lessons_done, doneCount, lessons.size)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (chapterDone) AppTheme.colors.correct else scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    RichText(chapter.file.title.fr, style = MaterialTheme.typography.bodyLarge)
                    ArabicText(
                        chapter.file.title.ar,
                        size = 21.sp,
                        textAlign = TextAlign.Start,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(12.dp))
                ChapterRing(fraction = progress.fraction(chapter), expanded = expanded)
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(stiffness = 380f)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = 500f)) + fadeOut(),
            ) {
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 18.dp)) {
                    HorizontalDivider(color = scheme.outlineVariant, modifier = Modifier.padding(bottom = 12.dp))
                    ChapterPath(chapter, progress, next, tracker, onOpenActivity)
                }
            }
        }
    }
}

private val LevelRingSize = 46.dp

/** Anneau d'avancement d'un cours (même dessin que celui des chapitres), avec le pourcentage au centre. */
@Composable
private fun LevelRing(fraction: Float) {
    val scheme = MaterialTheme.colorScheme
    val value = fraction.coerceIn(0f, 1f)
    val track = scheme.surfaceVariant
    val fill = scheme.primary
    Box(Modifier.size(LevelRingSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(LevelRingSize)) {
            val w = 4.5.dp.toPx()
            val inset = Offset(w / 2, w / 2)
            val arcSize = Size(size.width - w, size.height - w)
            drawArc(track, 0f, 360f, useCenter = false, topLeft = inset, size = arcSize, style = Stroke(w))
            if (value > 0f) {
                drawArc(fill, -90f, 360f * value, useCenter = false, topLeft = inset, size = arcSize, style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        // Arrondi vers le bas : « 100 % » seulement quand tout est terminé.
        Text(
            stringResource(R.string.level_percent, (value * 100).toInt()),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = scheme.onSurface,
            maxLines = 1,
        )
    }
}

/** Anneau d'avancement du chapitre, avec la flèche de l'accordéon au centre. */
@Composable
private fun ChapterRing(fraction: Float, expanded: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val animated by animateFloatAsState(fraction, spring(stiffness = 120f), label = "chapitre")
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, spring(stiffness = 400f), label = "flèche")
    val track = scheme.surfaceVariant
    val fill = scheme.primary
    Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(58.dp)) {
            val w = 6.dp.toPx()
            val inset = Offset(w / 2, w / 2)
            val arcSize = Size(size.width - w, size.height - w)
            drawArc(track, 0f, 360f, useCenter = false, topLeft = inset, size = arcSize, style = Stroke(w))
            if (animated > 0f) {
                drawArc(fill, -90f, 360f * animated, useCenter = false, topLeft = inset, size = arcSize, style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        Icon(
            Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(if (expanded) R.string.chapter_collapse else R.string.chapter_expand),
            modifier = Modifier.size(30.dp).rotate(rotation),
            tint = scheme.onSurface,
        )
    }
}

/**
 * Fil des leçons d'un chapitre, puis le bilan. Les titres des parties ne s'affichent plus (demande de l'utilisateur,
 * 16 décembre : ils n'aidaient pas) ; ils restent dans le contenu pour l'ordre et pour Réviser.
 */
@Composable
private fun ChapterPath(chapter: Chapter, progress: CourseProgress, next: Activity?, tracker: NextTracker, onOpenActivity: (String) -> Unit) {
    val lessons = chapter.activities.filter { it.file.type != ActivityType.QUIZ }
    val quizzes = chapter.activities.filter { it.file.type == ActivityType.QUIZ }
    lessons.forEachIndexed { i, activity ->
        LessonRow(
            activity = activity,
            completed = progress.isCompleted(activity),
            isNext = next == activity,
            connectorBelow = i < lessons.lastIndex,
            modifier = if (next == activity) Modifier.trackedBy(tracker) else Modifier,
            onClick = { onOpenActivity(activity.id) },
        )
    }
    quizzes.forEach { quiz ->
        Spacer(Modifier.height(10.dp))
        CheckpointCard(
            done = progress.isCompleted(quiz),
            isNext = next == quiz,
            minutes = TimeEstimate.minutes(quiz),
            modifier = if (next == quiz) Modifier.trackedBy(tracker) else Modifier,
            onClick = { onOpenActivity(quiz.id) },
        )
    }
}

private val NodeSize = 74.dp
private val ImageSize = 60.dp

@Composable
private fun LessonRow(
    activity: Activity,
    completed: Boolean,
    isNext: Boolean,
    connectorBelow: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val green = MaterialTheme.colorScheme.primary
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LessonNode(activity, completed, isNext)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TypePill(activity.file.type)
                    if (isNext) NextPill()
                }
                Spacer(Modifier.height(4.dp))
                RichText(activity.file.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 19.sp))
                Text(
                    durationText(TimeEstimate.minutes(activity)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (connectorBelow) {
            Box(
                Modifier.padding(start = NodeSize / 2 - 3.dp, top = 2.dp, bottom = 2.dp)
                    .width(6.dp).height(22.dp)
                    .background(if (completed) green else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(3.dp)),
            )
        }
    }
}

/** Image ronde de la leçon : anneau vert si terminée, doré si c'est la leçon proposée. */
@Composable
private fun LessonNode(activity: Activity, completed: Boolean, isNext: Boolean) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val typeColor = colors.forType(activity.file.type)
    val ring = when {
        completed -> scheme.primary
        isNext -> scheme.secondary
        else -> scheme.outline
    }
    Box(Modifier.size(NodeSize), contentAlignment = Alignment.Center) {
        Box(Modifier.size(NodeSize).border(5.dp, ring, CircleShape))
        Box(
            Modifier.size(ImageSize).clip(CircleShape).background(typeColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            val image = IconImages.of(activity.file.icon)
            if (image != null) {
                Image(painterResource(image), contentDescription = null, modifier = Modifier.size(40.dp))
            } else {
                Icon(activity.file.type.icon(), contentDescription = null, tint = typeColor, modifier = Modifier.size(30.dp))
            }
        }
        val badge = when {
            completed -> scheme.primary
            isNext -> scheme.secondary
            else -> null
        }
        if (badge != null) {
            Box(
                Modifier.align(Alignment.BottomCenter).offset(y = 4.dp).size(28.dp)
                    .background(badge, CircleShape)
                    .border(3.dp, scheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (completed) Icons.Filled.Check else Icons.Filled.PlayArrow,
                    contentDescription = stringResource(if (completed) R.string.lesson_done else R.string.lesson_next),
                    tint = if (completed) scheme.onPrimary else scheme.onSecondary,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun TypePill(type: ActivityType) {
    val color = AppTheme.colors.forType(type)
    Box(Modifier.background(color.copy(alpha = 0.14f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 3.dp)) {
        Text(
            stringResource(type.label()).uppercase(),
            color = color,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
        )
    }
}

@Composable
private fun NextPill() {
    Box(Modifier.background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 3.dp)) {
        Text(
            stringResource(R.string.lesson_next).uppercase(),
            color = MaterialTheme.colorScheme.onSecondary,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
        )
    }
}

/** Bilan du chapitre : le quiz final. */
@Composable
private fun CheckpointCard(done: Boolean, isNext: Boolean, minutes: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (done) colors.correctContainer else colors.remarkContainer)
            .then(if (isNext) Modifier.border(2.dp, scheme.secondary, RoundedCornerShape(22.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(70.dp)
                .border(5.dp, if (done) colors.correct else scheme.secondary, CircleShape)
                .padding(7.dp)
                .clip(CircleShape)
                .background(scheme.secondary.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(if (done) R.drawable.ui_trophy else R.drawable.ui_flag),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.checkpoint_title), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Text(
                stringResource(if (done) R.string.checkpoint_done else R.string.checkpoint_text),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                durationText(minutes),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}
