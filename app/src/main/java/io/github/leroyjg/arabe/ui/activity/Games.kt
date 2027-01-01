package io.github.leroyjg.arabe.ui.activity

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.content.SortCard
import io.github.leroyjg.arabe.content.Txt
import io.github.leroyjg.arabe.engine.MemoryFace
import io.github.leroyjg.arabe.engine.PreparedBuild
import io.github.leroyjg.arabe.engine.PreparedMemory
import io.github.leroyjg.arabe.engine.PreparedSort
import io.github.leroyjg.arabe.engine.PreparedSpot
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.lamLogo
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.FitArabicText
import io.github.leroyjg.arabe.ui.text.FitRichText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.text.arabicStyle
import io.github.leroyjg.arabe.ui.text.displayArabic
import io.github.leroyjg.arabe.ui.text.fit
import io.github.leroyjg.arabe.ui.text.rememberRichText
import io.github.leroyjg.arabe.ui.text.richTextStyle
import io.github.leroyjg.arabe.ui.text.scaled
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlinx.coroutines.delay

// ---------------------------------------------------------------- ranger

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SortContent(p: PreparedSort, vm: PlayerViewModel, playback: Playback) {
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    val current = vm.sortDone.size
    LaunchedEffect(vm.sortWrong) {
        if (vm.sortWrong != null) {
            haptics.error()
            delay(650)
            vm.sortWrong = null
        }
    }
    // Petit son à chaque carte bien rangée (la dernière est saluée par le panneau de correction).
    LaunchedEffect(current) {
        if (current in 1 until p.cards.size) {
            sounds.play(SoundEffects.Effect.PAIR)
            haptics.tick()
        }
    }
    // Une carte en arabe se fait entendre dès qu'elle apparaît (si la lecture automatique est activée).
    val autoPlay = LocalReadingPrefs.current.autoPlay
    LaunchedEffect(current) {
        val sound = p.cards.getOrNull(current)?.let { sortSound(it, p.items[current]) }
        if (autoPlay && sound != null && vm.feedback == null) {
            delay(250)
            playback.play(sound)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_sort, R.string.consigne_ar_sort, p.screen.instructionAr)
        ContextView(p.screen, playback)
        Text(
            if (current < p.cards.size) stringResource(R.string.sort_progress, current + 1, p.cards.size)
            else stringResource(R.string.sort_done),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Une seule hauteur pour toutes les cartes, celle de la phrase la plus longue : rien n'est coupé, et les
            // catégories ne bougent pas sous le doigt d'une carte à l'autre.
            val width = maxWidth * 0.86f
            val texts = p.cards.indices.map { sortCardText(p.cards[it], p.items[it], CARD_SIZE) }
            val measurer = rememberTextMeasurer()
            val inner = with(LocalDensity.current) { (width - CARD_PADDING * 2).roundToPx() }
            // Deux lignes d'arabe au plus, quand c'est possible : une phrase plus longue s'écrit un peu plus petit.
            val tallest = with(LocalDensity.current) { (LocalReadingPrefs.current.arabicSize(CARD_SIZE) * 3.7f).roundToPx() }
            val fits = remember(texts, inner, tallest, measurer) { texts.map { (text, style) -> measurer.fit(text, style, inner, tallest) } }
            val height = with(LocalDensity.current) { fits.maxOf { it.height }.toDp() + CARD_PADDING * 2 }.coerceAtLeast(108.dp)
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    (slideInVertically(spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)) { -it / 2 } + fadeIn())
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "carte",
            ) { index ->
                val card = p.cards.getOrNull(index)
                Box(Modifier.fillMaxWidth().height(height + 12.dp), contentAlignment = Alignment.Center) {
                    if (card != null) {
                        val item = p.items[index]
                        Surface(
                            onClick = { sortSound(card, item)?.let { playback.play(it) } },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(width, height),
                        ) {
                            Box(Modifier.padding(CARD_PADDING), contentAlignment = Alignment.Center) {
                                val (text, style) = texts[index]
                                Text(text, style = style.scaled(fits[index].scale))
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            p.screen.categories.forEachIndexed { k, category ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceCard(
                        state = if (vm.sortWrong == k) ChoiceState.WRONG else ChoiceState.IDLE,
                        onClick = { vm.tapSort(k) },
                        modifier = Modifier.defaultMinSize(minHeight = 72.dp),
                        padding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    ) { CategoryLabel(category) }
                    // Les cartes déjà rangées dans cette catégorie.
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            vm.sortDone.forEachIndexed { i, chosen ->
                                if (chosen == k) {
                                    TokenChip(onClick = null, state = ChoiceState.CORRECT, padding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                                        SortedCardText(p.cards[i], p.items[i])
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

private fun sortSound(card: SortCard, item: Item?): Sound? = when {
    item != null -> Sound.OfItem(item)
    card.ar != null -> Sound.OfText(card.ar!!)
    else -> null
}

/** Taille de l'arabe sur la carte à ranger, et marge autour du texte. */
private val CARD_SIZE = 34.sp
private val CARD_PADDING = 12.dp

/** Le texte de la carte à ranger et son style, prêts à mesurer. */
@Composable
private fun sortCardText(card: SortCard, item: Item?, size: TextUnit): Pair<AnnotatedString, TextStyle> {
    val prefs = LocalReadingPrefs.current
    val arabic = item?.ar ?: card.ar
    if (arabic != null) {
        val style = arabicStyle(prefs.arabicSize(size)).copy(textAlign = TextAlign.Center, color = LocalContentColor.current)
        return AnnotatedString(displayArabic(arabic, prefs.hideHarakat)) to style
    }
    val style = MaterialTheme.typography.titleMedium.copy(color = LocalContentColor.current)
    val text = rememberRichText(card.fr.orEmpty(), style.fontSize)
    return text to richTextStyle(text, style, TextAlign.Center)
}

/** Une carte déjà rangée, en petit sous sa catégorie. */
@Composable
private fun SortedCardText(card: SortCard, item: Item?) {
    val arabic = item?.ar ?: card.ar
    if (arabic != null) FitArabicText(arabic, size = 20.sp) else FitRichText(card.fr.orEmpty(), style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun CategoryLabel(t: Txt) {
    if (t.ar != null) FitArabicText(t.ar!!, size = 28.sp) else FitRichText(t.fr.orEmpty(), style = MaterialTheme.typography.titleSmall)
}

// ---------------------------------------------------------------- repérer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpotContent(p: PreparedSpot, vm: PlayerViewModel, playback: Playback) {
    val checked = vm.feedback != null
    val answers = p.screen.answers.toSet()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ExplicitInstruction(p.screen.instruction, p.screen.instructionAr)
        ContextView(p.screen, playback)
        val labels = p.screen.labels
        if (labels != null) {
            FormsTable(p, labels, vm)
            return@Column
        }
        ListenButtons(playback, Sound.OfText(p.sentence), words = false)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                p.screen.words.forEachIndexed { i, word ->
                    val selected = i in vm.spotSelected
                    val state = when {
                        !checked -> if (selected) ChoiceState.SELECTED else ChoiceState.IDLE
                        i in answers -> ChoiceState.CORRECT
                        selected -> ChoiceState.WRONG
                        else -> ChoiceState.IDLE
                    }
                    TokenChip(
                        onClick = if (!checked) ({ vm.toggleSpot(i) }) else null,
                        state = state,
                        modifier = Modifier.answerAnimation(state),
                    ) { ArabicText(word, size = 30.sp) }
                }
            }
        }
        p.screen.fr?.let {
            RichText(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

/** Conjugaison : un petit tableau (la personne, sa forme) dont une ligne est fausse ; on la touche. */
@Composable
private fun FormsTable(p: PreparedSpot, labels: List<String>, vm: PlayerViewModel) {
    val checked = vm.feedback != null
    p.screen.fr?.let { RichText(it, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        p.screen.words.forEachIndexed { i, word ->
            val selected = i in vm.spotSelected
            val state = when {
                !checked -> if (selected) ChoiceState.SELECTED else ChoiceState.IDLE
                i in p.screen.answers -> ChoiceState.CORRECT
                selected -> ChoiceState.WRONG
                else -> ChoiceState.IDLE
            }
            ChoiceCard(state = state, onClick = { vm.toggleSpot(i) }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(labels[i], style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    ArabicText(word, size = 25.sp)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- écrire un mot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildContent(p: PreparedBuild, vm: PlayerViewModel, playback: Playback) {
    val checked = vm.feedback != null
    val correct = vm.feedback?.verdict == AnswerMatcher.Verdict.CORRECT
    val haptics = rememberHaptics()
    val eraseLabel = stringResource(R.string.build_erase)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_build, R.string.consigne_ar_build, p.screen.instructionAr)
        ContextView(p.screen, playback)
        if (p.screen.context == null) ContentIcon(p.target.icon, size = 96.dp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Une forme à assembler : l'entendre donnerait la réponse. Un mot à écrire : on l'entend, mais jamais au ralenti.
            if (p.screen.parts == null) ListenButtons(playback, Sound.OfItem(p.target), words = false)
            RichText(p.target.fr, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        }
        // Le mot en train de s'écrire : les lettres se lient d'elles-mêmes.
        val written = vm.buildPicked.joinToString("") { p.tiles[it] }
        val (border, background) = when {
            !checked -> MaterialTheme.colorScheme.outline to MaterialTheme.colorScheme.surface
            correct -> AppTheme.colors.correct to AppTheme.colors.correctContainer
            else -> AppTheme.colors.wrong to AppTheme.colors.wrongContainer
        }
        Row(
            Modifier.fillMaxWidth()
                .defaultMinSize(minHeight = 84.dp)
                .background(background, RoundedCornerShape(16.dp))
                .border(1.5.dp, border, RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    if (!checked && vm.buildPicked.isNotEmpty()) {
                        vm.buildPicked.removeAt(vm.buildPicked.lastIndex)
                        haptics.tick()
                    }
                },
                enabled = !checked && vm.buildPicked.isNotEmpty(),
                modifier = Modifier.semantics { contentDescription = eraseLabel },
            ) {
                Icon(BackspaceIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ArabicText(written, size = 40.sp, modifier = Modifier.weight(1f).semantics { contentDescription = written })
            Spacer(Modifier.width(48.dp))
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                p.tiles.forEachIndexed { i, letter ->
                    val used = i in vm.buildPicked
                    TokenChip(
                        onClick = {
                            if (!checked && !used) {
                                vm.buildPicked.add(i)
                                haptics.tick()
                            }
                        },
                        invisible = used,
                        modifier = Modifier.defaultMinSize(minWidth = 56.dp, minHeight = 56.dp),
                    ) { ArabicText(letter, size = 30.sp) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- mémoire

@Composable
fun MemoryContent(p: PreparedMemory, vm: PlayerViewModel, playback: Playback) {
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    // Deux cartes qui ne vont pas ensemble se referment après un instant.
    LaunchedEffect(vm.memoryOpen.size) {
        if (vm.memoryOpen.size == 2) {
            delay(900)
            vm.closeMemory()
        }
    }
    LaunchedEffect(vm.memoryFound.size) {
        if (vm.memoryFound.isNotEmpty() && vm.memoryFound.size < p.pairCount) {
            sounds.play(SoundEffects.Effect.PAIR)
            haptics.tick()
        }
    }
    val columns = if (p.cards.size % 3 == 0) 3 else 4
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_memory, R.string.consigne_ar_memory, p.screen.instructionAr)
        ContextView(p.screen, playback)
        Text(
            stringResource(R.string.memory_progress, vm.memoryFound.size, p.pairCount),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val ratio = memoryRatio(p, (maxWidth - MEMORY_GAP * (columns - 1)) / columns)
            Column(verticalArrangement = Arrangement.spacedBy(MEMORY_GAP)) {
                p.cards.indices.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(MEMORY_GAP)) {
                        row.forEach { i ->
                            val card = p.cards[i]
                            val found = card.item.id in vm.memoryFound
                            MemoryTile(
                                faceUp = found || i in vm.memoryOpen,
                                found = found,
                                onClick = {
                                    // Pas de son pour une troisième carte touchée pendant que deux sont ouvertes : elle ne se retourne pas.
                                    val accepted = vm.feedback == null && vm.memoryOpen.size < 2
                                    if (accepted && card.face == MemoryFace.ARABIC && !found && i !in vm.memoryOpen) {
                                        playback.play(Sound.OfItem(card.item))
                                    }
                                    haptics.tick()
                                    vm.tapMemory(i)
                                },
                                modifier = Modifier.weight(1f).aspectRatio(ratio),
                            ) {
                                when (card.face) {
                                    MemoryFace.ARABIC -> FitArabicText(card.item.ar, size = 22.sp)
                                    MemoryFace.FRENCH -> FitRichText(card.item.fr, style = MaterialTheme.typography.bodyMedium)
                                    MemoryFace.ICON -> ContentIcon(card.item.icon, size = 52.dp)
                                }
                            }
                        }
                        // Dernière ligne incomplète : garde la largeur des cartes.
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private val MEMORY_GAP = 8.dp
private val MEMORY_PADDING_SIDE = 3.dp
private val MEMORY_PADDING_TOP = 5.dp

/** Largeur sur hauteur d'une carte ; la seconde pour les textes longs, qui devraient sinon s'écrire trop petit. */
private const val MEMORY_RATIO = 0.82f
private const val MEMORY_RATIO_TALL = 0.62f

/** Sous cette échelle, une traduction est trop petite dans une carte ordinaire. */
private const val MEMORY_SMALL = 0.9f

@Composable
private fun memoryRatio(p: PreparedMemory, width: Dp): Float {
    val style = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val texts = p.cards.filter { it.face == MemoryFace.FRENCH }.map { rememberRichText(it.item.fr, style.fontSize) }
    val inner = with(LocalDensity.current) {
        IntSize((width - MEMORY_PADDING_SIDE * 2).roundToPx(), (width / MEMORY_RATIO - MEMORY_PADDING_TOP * 2).roundToPx())
    }
    return remember(texts, style, inner, measurer) {
        if (texts.any { measurer.fit(it, style, inner.width, inner.height).scale < MEMORY_SMALL }) MEMORY_RATIO_TALL else MEMORY_RATIO
    }
}

@Composable
private fun MemoryTile(
    faceUp: Boolean,
    found: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val rotation by animateFloatAsState(
        if (faceUp) 180f else 0f,
        spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "retournement",
    )
    val scheme = MaterialTheme.colorScheme
    val colors = AppTheme.colors
    val starColor = scheme.onPrimary.copy(alpha = 0.35f)
    val hidden = stringResource(R.string.memory_card_hidden)
    Box(
        modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(enabled = !faceUp, onClick = onClick),
    ) {
        if (rotation <= 90f) {
            // Dos de la carte : couleur de l'app et logo (lām) en contour.
            Box(
                Modifier.fillMaxSize()
                    .background(scheme.primary, RoundedCornerShape(14.dp))
                    .drawBehind {
                        lamLogo(Offset(size.width / 2, size.height / 2), size.minDimension * 0.62f, starColor, 2.dp.toPx())
                    }
                    .semantics { contentDescription = hidden },
            )
        } else {
            // Face : retournée à nouveau pour ne pas être lue à l'envers.
            Box(
                Modifier.fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .background(if (found) colors.correctContainer else scheme.surface, RoundedCornerShape(14.dp))
                    .border(if (found) 2.5.dp else 1.5.dp, if (found) colors.correct else scheme.secondary, RoundedCornerShape(14.dp))
                    .padding(horizontal = MEMORY_PADDING_SIDE, vertical = MEMORY_PADDING_TOP),
                contentAlignment = Alignment.Center,
            ) { content() }
        }
    }
}
