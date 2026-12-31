@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.activity

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.arabic.FrenchReading
import io.github.leroyjg.arabe.audio.AudioPlayer
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.content.BiText
import io.github.leroyjg.arabe.content.Block
import io.github.leroyjg.arabe.content.BreakdownBlock
import io.github.leroyjg.arabe.content.CompareBlock
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.DialogueLine
import io.github.leroyjg.arabe.content.DialogueScreen
import io.github.leroyjg.arabe.content.ExampleBlock
import io.github.leroyjg.arabe.content.Exercise
import io.github.leroyjg.arabe.content.GalleryBlock
import io.github.leroyjg.arabe.content.IllustrationBlock
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.content.MatchMode
import io.github.leroyjg.arabe.content.McqMode
import io.github.leroyjg.arabe.content.NoteBlock
import io.github.leroyjg.arabe.content.NoteTone
import io.github.leroyjg.arabe.content.ParagraphBlock
import io.github.leroyjg.arabe.content.RappelBlock
import io.github.leroyjg.arabe.content.ResumeBlock
import io.github.leroyjg.arabe.content.TableBlock
import io.github.leroyjg.arabe.content.TipScreen
import io.github.leroyjg.arabe.content.Txt
import io.github.leroyjg.arabe.content.TypingAsk
import io.github.leroyjg.arabe.content.WordGroups
import io.github.leroyjg.arabe.engine.PreparedFillGap
import io.github.leroyjg.arabe.engine.PreparedMatch
import io.github.leroyjg.arabe.engine.PreparedMcq
import io.github.leroyjg.arabe.engine.PreparedMulti
import io.github.leroyjg.arabe.engine.PreparedOrder
import io.github.leroyjg.arabe.engine.PreparedQuestion
import io.github.leroyjg.arabe.engine.PreparedTrueFalse
import io.github.leroyjg.arabe.engine.PreparedTyping
import io.github.leroyjg.arabe.ui.DotItem
import io.github.leroyjg.arabe.ui.GenderTag
import io.github.leroyjg.arabe.ui.IconImages
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.OutlineButton
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.highlighted
import io.github.leroyjg.arabe.ui.text.ArabicCell
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.FitArabicText
import io.github.leroyjg.arabe.ui.text.FrenchCell
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.text.shrinkToFit
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.appSwitchColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Ce dont les écrans ont besoin pour jouer les sons. */
class Playback(val course: Course, val audio: AudioPlayer) {
    fun play(sound: Sound, slow: Boolean = false, onDone: (() -> Unit)? = null, onStopped: (() -> Unit)? = null) =
        audio.play(course, sound, slow, onDone, onStopped)
    fun playSequence(sounds: List<Sound>, onIndex: (Int?) -> Unit) = audio.playSequence(course, sounds, onIndex)
    fun stop() = audio.stop()
}

@Composable
internal fun Instruction(text: String) {
    RichText(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
}

/** Joue automatiquement un son à l'affichage de l'écran (réglage « lecture automatique »). */
@Composable
private fun AutoPlay(key: Any, playback: Playback, sound: Sound?) {
    val auto = LocalReadingPrefs.current.autoPlay
    LaunchedEffect(key) {
        if (auto && sound != null) {
            delay(250)
            playback.play(sound)
        }
    }
}

/** Arabe en grand avec ses boutons d'écoute. */
@Composable
private fun SpokenArabic(
    text: String,
    playback: Playback,
    sound: Sound = Sound.OfText(text),
    size: Int = 34,
    keepHarakat: Boolean = false,
    words: Boolean = sound.isWords(),
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ListenButtons(playback, sound, words = words)
        ArabicText(text, size = size.sp, modifier = Modifier.weight(1f, fill = false).shrinkToFit(), keepHarakat = keepHarakat)
    }
}

// ---------------------------------------------------------------- présentation

@Composable
fun PresentContent(item: Item, playback: Playback, turn: Int, saved: Boolean, onToggleSaved: () -> Unit) {
    val prefs = LocalReadingPrefs.current
    AutoPlay(turn, playback, Sound.OfItem(item))
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            ContentIcon(item.icon, size = 132.dp, modifier = Modifier.align(Alignment.Center))
            IconButton(onClick = onToggleSaved, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(
                    if (saved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(if (saved) R.string.saved_remove else R.string.saved_add),
                    tint = if (saved) AppTheme.colors.weak else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        SpokenArabic(item.ar, playback, Sound.OfItem(item), size = 42)
        if (prefs.showTranslit && item.translit != null) {
            Text(FrenchReading.of(item.translit!!), fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        // Palier 6 (« les mots en arabe ») : l'arabe d'abord (synonymes, contraires, pluriel), puis la traduction.
        val wordsInArabic = LocalWordsInArabic.current
        if (wordsInArabic) {
            WordRelations(item, playback, arabicLabels = true)
            RichText(item.fr, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            item.gender?.let { GenderTag(it) }
        } else {
            RichText(item.fr, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            item.gender?.let { GenderTag(it) }
            WordRelations(item, playback, arabicLabels = false)
        }
        item.note?.let { note -> InfoCard { RichText(note, style = MaterialTheme.typography.bodyMedium) } }
        item.example?.let { ex ->
            InfoCard {
                Text(stringResource(R.string.example_label), style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ListenButtons(playback, Sound.OfText(ex.ar, item.voice), size = 36.dp, words = false)
                    Spacer(Modifier.width(8.dp))
                    ArabicText(ex.ar, size = 24.sp, textAlign = TextAlign.Start, modifier = Modifier.weight(1f, fill = false))
                }
                RichText(ex.fr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Le pluriel, les synonymes et les contraires d'un mot, chacun dans sa carte, avec son bouton d'écoute. */
@Composable
private fun WordRelations(item: Item, playback: Playback, arabicLabels: Boolean) {
    item.plural?.let { plural ->
        if (arabicLabels) {
            RelationCard(R.string.plural_label, R.string.relation_plural_ar, listOf(plural), item, playback, true)
        } else {
            InfoCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.plural_label), style = MaterialTheme.typography.labelLarge)
                    // Le pluriel prend toute la place qui reste : c'est lui qui va à la ligne, jamais le mot « Pluriel ».
                    ArabicText(plural, size = 24.sp, textAlign = TextAlign.Start, modifier = Modifier.weight(1f).padding(start = 12.dp).shrinkToFit())
                    Spacer(Modifier.width(8.dp))
                    ListenButtons(playback, Sound.OfText(plural, item.voice), size = 36.dp, words = true)
                }
            }
        }
    }
    if (item.synonyms.isNotEmpty()) {
        RelationCard(R.string.synonym_label, R.string.relation_synonym_ar, item.synonyms, item, playback, arabicLabels)
    }
    if (item.antonyms.isNotEmpty()) {
        RelationCard(R.string.antonym_label, R.string.relation_antonym_ar, item.antonyms, item, playback, arabicLabels)
    }
}

/** Une carte « libellé + mots arabes » : le libellé est en arabe (le français juste dessous) au palier 6. */
@Composable
private fun RelationCard(
    @StringRes labelFr: Int,
    @StringRes labelAr: Int,
    words: List<String>,
    item: Item,
    playback: Playback,
    arabicLabels: Boolean,
) {
    InfoCard {
        if (arabicLabels) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ArabicText(stringResource(labelAr), size = 20.sp)
                Text(
                    stringResource(labelFr),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Text(stringResource(labelFr), style = MaterialTheme.typography.labelLarge)
        }
        for (word in words) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ListenButtons(playback, Sound.OfText(word, item.voice), size = 36.dp, words = true)
                Spacer(Modifier.width(8.dp))
                ArabicText(word, size = 24.sp, textAlign = TextAlign.Start, modifier = Modifier.weight(1f, fill = false).shrinkToFit())
            }
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
    }
}

// ---------------------------------------------------------------- astuce

@Composable
fun TipContent(screen: TipScreen, playback: Playback) {
    val picture = (screen.blocks.firstOrNull() as? IllustrationBlock)?.let { IconImages.illustrations[it.image] }
    if (picture != null) return PictureCard(picture, screen, playback)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        RichText(screen.title, style = MaterialTheme.typography.titleLarge, keepHarakat = true)
        TipBlocks(screen.blocks, playback)
    }
}

/** Une astuce qui s'ouvre sur son dessin : une carte, l'image d'un bord à l'autre, puis le titre et le texte (« Une page d'histoire »). */
@Composable
private fun PictureCard(@DrawableRes picture: Int, screen: TipScreen, playback: Playback) {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Surface(shape = RoundedCornerShape(24.dp), color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Column {
                Image(painterResource(picture), contentDescription = null, modifier = Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth)
                Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RichText(screen.title, style = MaterialTheme.typography.titleLarge, keepHarakat = true)
                    TipBlocks(screen.blocks.drop(1), playback)
                }
            }
        }
    }
}

@Composable
private fun TipBlocks(blocks: List<Block>, playback: Playback) {
    for (block in blocks) when (block) {
        is ParagraphBlock -> RichText(block.text, style = MaterialTheme.typography.bodyLarge, keepHarakat = true)
        is ExampleBlock -> ExampleCard(block, playback)
        is TableBlock -> TipTable(block)
        is NoteBlock -> NoteBox(block)
        is CompareBlock -> CompareView(block, playback)
        is BreakdownBlock -> BreakdownView(block, playback)
        is GalleryBlock -> GalleryView(block, playback)
        is IllustrationBlock -> IllustrationView(block)
        is ResumeBlock -> ResumeView(block, playback)
        is RappelBlock -> RappelView(block, playback)
    }
}

/**
 * Rappel de règle bilingue (palier 5 et plus) : l'arabe d'abord, le français sur un appui (« FR »). Quand les
 * rappels ne sont pas en arabe (palier plus bas ou réglage « Français »), seul le français s'affiche.
 */
@Composable
private fun RappelView(block: RappelBlock, playback: Playback) {
    if (!LocalRulesInArabic.current) {
        RichText(block.fr, style = MaterialTheme.typography.bodyLarge, keepHarakat = true)
        return
    }
    var showFrench by remember(block.ar) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SpokenArabic(block.ar, playback, size = 24, words = false)
        if (showFrench) {
            RichText(
                block.fr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                keepHarakat = true,
            )
        } else {
            QuietButton(onClick = { showFrench = true }) { Text(stringResource(R.string.instruction_help_fr)) }
        }
    }
}

/** Résumé arabe de fin d'astuce : la règle en une phrase, la traduction sur un appui (« FR »). */
@Composable
private fun ResumeView(block: ResumeBlock, playback: Playback) {
    val scheme = MaterialTheme.colorScheme
    var showFrench by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.primaryContainer),
    ) {
        Column(
            Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ArabicText(stringResource(R.string.resume_title_ar), size = 20.sp, color = AppTheme.colors.accent, keepHarakat = true)
            SpokenArabic(block.ar, playback, size = 28, words = false)
            if (showFrench) {
                RichText(block.fr, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, keepHarakat = true)
            } else {
                QuietButton(onClick = { showFrench = true }) { Text(stringResource(R.string.instruction_help_fr)) }
            }
        }
    }
}

/**
 * Une remarque : en passant (une puce), ou mise en avant sur une carte au titre surligné (« Attention », « Pour retenir »,
 * « Le savais-tu ? »).
 */
@Composable
private fun NoteBox(block: NoteBlock) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val text = @Composable { modifier: Modifier -> RichText(block.text, modifier, MaterialTheme.typography.bodyMedium, keepHarakat = true) }
    val (title, marker) = when (block.tone) {
        NoteTone.INFO -> return DotItem(content = text)
        NoteTone.WARNING -> R.string.note_warning to colors.markerWarning
        NoteTone.MEMO -> R.string.note_memo to colors.markerMemo
        NoteTone.CULTURE -> R.string.note_culture to colors.markerCulture
    }
    Surface(shape = RoundedCornerShape(18.dp), color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(title), Modifier.highlighted(marker), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            text(Modifier)
        }
    }
}

/** Formes côte à côte : avant → après, chacune écoutable. */
@Composable
private fun CompareView(block: CompareBlock, playback: Playback) {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        block.title?.let { RichText(it, style = MaterialTheme.typography.titleSmall, keepHarakat = true) }
        block.rows.forEach { row ->
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CompareSide(row.from, playback, scheme.surface, Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AppTheme.colors.accent, modifier = Modifier.padding(horizontal = 8.dp).size(20.dp))
                    CompareSide(row.to, playback, scheme.primaryContainer, Modifier.weight(1f))
                }
                row.label?.let {
                    RichText(it, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, keepHarakat = true, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun CompareSide(text: BiText, playback: Playback, background: Color, modifier: Modifier) {
    Column(
        modifier
            .background(background, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .clickable { playback.play(Sound.OfText(text.ar)) }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FitArabicText(text.ar, size = 26.sp, keepHarakat = true)
        RichText(text.fr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** Un mot ou une phrase et ses morceaux (de droite à gauche), chacun avec son sens. */
@Composable
private fun BreakdownView(block: BreakdownBlock, playback: Playback) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SpokenArabic(block.ar, playback, size = 34, words = WordGroups.of(block.ar, block.fr))
            RichText(block.fr, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            RtlFlow {
                block.parts.forEachIndexed { i, part ->
                    // Le « + » va à la ligne avec le morceau qu'il ajoute.
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (i > 0) Text("+", style = MaterialTheme.typography.titleLarge, color = scheme.onSurfaceVariant)
                        Column(
                            Modifier.background(scheme.background, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            ArabicText(part.ar, size = 28.sp, keepHarakat = true)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                RichText(part.fr, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 140.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Galerie de mots déjà vus : image, arabe et traduction ; toucher pour écouter. Les images ne s'affichent que si tous les
 * mots en ont une : une seule image au milieu des autres cases ferait un trou dans la grille.
 */
@Composable
private fun GalleryView(block: GalleryBlock, playback: Playback) {
    val items = block.items.mapNotNull { playback.course.item(it) }
    val pictures = items.all { IconImages.of(it.icon) != null }
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        block.title?.let { RichText(it, style = MaterialTheme.typography.titleSmall) }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val inner = with(LocalDensity.current) { ((maxWidth - GALLERY_GAP * (GALLERY_COLUMNS - 1)) / GALLERY_COLUMNS - GALLERY_PADDING * 2).roundToPx() - 1 }
            Column(verticalArrangement = Arrangement.spacedBy(GALLERY_GAP)) {
                items.chunked(GALLERY_COLUMNS).forEach { row ->
                    EvenRow(spacing = GALLERY_GAP, columns = GALLERY_COLUMNS) {
                        row.forEach { item ->
                            Column(
                                Modifier.background(scheme.surface, RoundedCornerShape(14.dp))
                                    .border(1.dp, scheme.outlineVariant, RoundedCornerShape(14.dp))
                                    .clickable { playback.play(Sound.OfItem(item)) }
                                    .padding(GALLERY_PADDING),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                if (pictures) ContentIcon(item.icon, size = 48.dp)
                                ArabicCell(item.ar, inner, 22.sp)
                                FrenchCell(item.fr, inner, MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val GALLERY_COLUMNS = 3
private val GALLERY_GAP = 10.dp
private val GALLERY_PADDING = 8.dp

/** Dessin d'une astuce, centré sous le texte ; décoratif : le texte dit déjà ce qu'il montre. */
@Composable
private fun IllustrationView(block: IllustrationBlock) {
    val image = IconImages.illustrations[block.image] ?: return
    Box(Modifier.fillMaxWidth().padding(top = 18.dp), contentAlignment = Alignment.Center) {
        Image(painterResource(image), contentDescription = null, modifier = Modifier.widthIn(max = ILLUSTRATION_WIDTH).fillMaxWidth(), contentScale = ContentScale.FillWidth)
    }
}

private val ILLUSTRATION_WIDTH = 280.dp

@Composable
private fun ExampleCard(block: ExampleBlock, playback: Playback) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ListenButtons(playback, Sound.OfText(block.ar), size = 38.dp, words = WordGroups.of(block.ar, block.fr))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                ArabicText(block.ar, size = 26.sp, textAlign = TextAlign.Start, keepHarakat = true)
                RichText(block.fr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, keepHarakat = true)
            }
        }
    }
}

// ---------------------------------------------------------------- contexte commun

@Composable
fun ContextView(screen: Exercise, playback: Playback) {
    val ctx = screen.context ?: return
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        ctx.icon?.let { ContentIcon(it, size = 120.dp) }
        ctx.item?.let { id ->
            playback.course.item(id)?.let { item -> SpokenArabic(item.ar, playback, Sound.OfItem(item), size = 30) }
        }
        ctx.dialogue?.let { id ->
            // Cherché une seule fois par écran : le cours compte des milliers d'écrans.
            val dialogue = remember(id) {
                playback.course.activities.firstNotNullOfOrNull { a -> a.screens.firstOrNull { it.id == id } } as? DialogueScreen
            }
            if (dialogue != null) DialogueReminder(dialogue, playback)
        }
        ctx.listening?.let { id ->
            val listening = remember(id) { findListening(playback.course, id) }
            if (listening != null) ListeningReplay(listening, playback)
        }
    }
}

@Composable
private fun DialogueReminder(dialogue: DialogueScreen, playback: Playback) {
    var showText by remember(dialogue.id) { mutableStateOf(false) }
    var playing by remember(dialogue.id) { mutableStateOf<Int?>(null) }
    DisposableEffect(dialogue.id) { onDispose { playback.stop() } }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        OutlineButton(onClick = { playLines(dialogue, playback) { playing = it } }) {
            RichText(stringResource(R.string.dialogue_replay, dialogue.title))
        }
        QuietButton(onClick = { showText = !showText }) {
            Text(stringResource(if (showText) R.string.dialogue_hide_text else R.string.dialogue_show_text))
        }
        if (showText) DialogueLines(dialogue, playback, playing, showTranslation = false) { playing = it }
    }
}

/**
 * L'illustration de la scène, en haut d'un dialogue (tomes 1 et 2, demande de l'utilisateur du 16 décembre) : une
 * bannière large et basse, `assets/scenes/<id de l'écran, « . » et « # » remplacés par « _ »>.webp`, dessinée par
 * tools/scenes_dialogues.js. Rien ne s'affiche s'il n'y a pas d'image pour cet écran.
 */
@Composable
private fun SceneBanner(screenId: String) {
    val context = LocalContext.current
    val image by produceState<ImageBitmap?>(initialValue = null, screenId) {
        value = withContext(Dispatchers.IO) {
            val path = "scenes/" + screenId.replace('.', '_').replace('#', '_') + ".webp"
            runCatching { context.assets.open(path).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
    }
    image?.let { bitmap ->
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1200f / 460f).clip(RoundedCornerShape(20.dp)),
        )
    }
}

/** Joue toutes les répliques, l'une après l'autre ; [onLine] reçoit la réplique en cours (null à la fin). */
private fun playLines(dialogue: DialogueScreen, playback: Playback, onLine: (Int?) -> Unit) {
    playback.playSequence(dialogue.lines.map { lineSound(dialogue, it) }, onLine)
}

private fun lineSound(dialogue: DialogueScreen, line: DialogueLine): Sound =
    Sound.OfText(line.ar, dialogue.speakers[line.speaker]?.voice)

// ---------------------------------------------------------------- dialogue

@Composable
fun DialogueContent(screen: DialogueScreen, playback: Playback, @StringRes playAllLabel: Int = R.string.dialogue_play_all) {
    var playing by remember(screen.id) { mutableStateOf<Int?>(null) }
    // Décochée en arrivant sur chaque dialogue (choix de l'utilisateur : on écoute et on lit d'abord en arabe).
    var translation by remember(screen.id) { mutableStateOf(false) }
    DisposableEffect(screen.id) { onDispose { playback.stop() } }
    KeepScreenOn(playing != null)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SceneBanner(screen.id)
        RichText(screen.title, style = MaterialTheme.typography.titleLarge)
        screen.intro?.let { RichText(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlineButton(onClick = {
                if (playing != null) {
                    playback.stop()
                    playing = null
                } else {
                    playLines(screen, playback) { playing = it }
                }
            }) {
                Text(stringResource(if (playing != null) R.string.dialogue_stop else playAllLabel))
            }
            // À partir du tome 2, plus de traduction entière : on comprend par les mots cliquables (docs/dialogues.md).
            if (screen.translation) {
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.dialogue_translation), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(8.dp))
                Switch(checked = translation, onCheckedChange = { translation = it }, colors = appSwitchColors())
            }
        }
        DialogueLines(screen, playback, playing, translation && screen.translation) { playing = it }
    }
}

@Composable
private fun DialogueLines(
    screen: DialogueScreen,
    playback: Playback,
    playing: Int?,
    showTranslation: Boolean,
    onPlaying: (Int?) -> Unit,
) {
    val speakerKeys = screen.speakers.keys.toList()
    val palette = listOf(MaterialTheme.colorScheme.primary, AppTheme.colors.dialogue, AppTheme.colors.grammar, AppTheme.colors.review)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        screen.lines.forEachIndexed { i, line ->
            val color = palette[speakerKeys.indexOf(line.speaker).coerceAtLeast(0) % palette.size]
            val highlighted = playing == i
            Column(
                Modifier.fillMaxWidth()
                    .background(
                        if (highlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(14.dp),
                    )
                    .clickable {
                        // D'abord le son (il interrompt la lecture en cours, qui remet la surbrillance à zéro), puis la
                        // surbrillance de la réplique touchée.
                        playback.play(lineSound(screen, line), onDone = { onPlaying(null) })
                        onPlaying(i)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    screen.speakers[line.speaker]?.name ?: line.speaker,
                    color = AppTheme.colors.text(color),
                    style = MaterialTheme.typography.labelLarge,
                )
                DialogueLineText(line, screen.speakers[line.speaker]?.voice, playback)
                if (showTranslation) RichText(line.fr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ---------------------------------------------------------------- QCM

@Composable
fun McqContent(p: PreparedMcq, vm: PlayerViewModel, playback: Playback) {
    val mode = p.screen.mode
    val promptSound = if (mode == McqMode.AR_FR || mode == McqMode.AUDIO_AR) Sound.OfItem(p.target) else null
    AutoPlay(vm.turn, playback, promptSound)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(
            p.screen.instruction,
            when (mode) {
                McqMode.AR_FR -> R.string.instruction_mcq_ar_fr
                McqMode.FR_AR -> R.string.instruction_mcq_fr_ar
                McqMode.AUDIO_AR -> R.string.instruction_mcq_audio_ar
                McqMode.ICON_AR -> R.string.instruction_mcq_icon_ar
            },
            when (mode) {
                McqMode.AR_FR -> R.string.consigne_ar_mcq_ar_fr
                McqMode.FR_AR -> R.string.consigne_ar_mcq_fr_ar
                McqMode.AUDIO_AR -> R.string.consigne_ar_mcq_audio_ar
                McqMode.ICON_AR -> R.string.consigne_ar_mcq_icon_ar
            },
            p.screen.instructionAr,
        )
        ContextView(p.screen, playback)
        when (mode) {
            McqMode.AR_FR -> SpokenArabic(p.target.ar, playback, Sound.OfItem(p.target), size = 38)
            McqMode.FR_AR -> RichText(p.target.fr, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            McqMode.AUDIO_AR -> BigPlayButton(playback, Sound.OfItem(p.target))
            McqMode.ICON_AR -> ContentIcon(p.target.icon, size = 150.dp)
        }
        Spacer(Modifier.height(4.dp))
        p.choices.forEachIndexed { i, item ->
            ChoiceCard(state = choiceState(i, vm.choice, p.correctIndex, vm.feedback != null), onClick = { vm.choice = i }) {
                if (mode == McqMode.AR_FR) RichText(item.fr, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                else ArabicText(item.ar, size = 28.sp)
            }
        }
    }
}

private fun choiceState(index: Int, selected: Int?, correct: Int, checked: Boolean): ChoiceState = when {
    !checked -> if (selected == index) ChoiceState.SELECTED else ChoiceState.IDLE
    index == correct -> ChoiceState.CORRECT
    index == selected -> ChoiceState.WRONG
    else -> ChoiceState.DISABLED
}

// ---------------------------------------------------------------- question

@Composable
fun QuestionContent(p: PreparedQuestion, vm: PlayerViewModel, playback: Playback) {
    AutoPlay(vm.turn, playback, p.screen.prompt.ar?.let { Sound.OfText(it) })
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_question, R.string.consigne_ar_question, p.screen.instructionAr)
        ContextView(p.screen, playback)
        val prompt = p.screen.prompt
        if (p.screen.listen) {
            prompt.ar?.let { BigPlayButton(playback, Sound.OfText(it)) }
        } else {
            TxtView(prompt, playback, prompt = true)
            // Conjugaison : le verbe en arabe, puis son sens et la forme demandée (aucun exercice des cours n'a les deux).
            prompt.fr?.let { fr ->
                if (prompt.ar != null) {
                    RichText(fr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        }
        p.screen.hint?.let { hint -> if (p.screen.prompt.ar != null) HintLine(hint) }
        Spacer(Modifier.height(4.dp))
        p.order.forEachIndexed { position, choiceIndex ->
            ChoiceCard(
                state = choiceState(position, vm.choice, p.correctPosition, vm.feedback != null),
                onClick = { vm.choice = position },
            ) { TxtView(p.screen.choices[choiceIndex], playback, prompt = false) }
        }
    }
}

// ---------------------------------------------------------------- réponses multiples

/** « Coche toutes les bonnes réponses » : on touche chaque réponse à cocher, puis « Vérifier ». */
@Composable
fun MultiContent(p: PreparedMulti, vm: PlayerViewModel, playback: Playback) {
    AutoPlay(vm.turn, playback, p.screen.prompt.ar?.let { Sound.OfText(it) })
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_multi, R.string.consigne_ar_multi, p.screen.instructionAr)
        ContextView(p.screen, playback)
        TxtView(p.screen.prompt, playback, prompt = true)
        p.screen.hint?.let { hint -> if (p.screen.prompt.ar != null) HintLine(hint) }
        Spacer(Modifier.height(4.dp))
        p.order.forEachIndexed { position, choiceIndex ->
            val checked = vm.feedback != null
            val selected = position in vm.multiSelected
            val state = when {
                !checked -> if (selected) ChoiceState.SELECTED else ChoiceState.IDLE
                position in p.correctPositions -> ChoiceState.CORRECT
                selected -> ChoiceState.WRONG
                else -> ChoiceState.DISABLED
            }
            ChoiceCard(state = state, onClick = { vm.toggleMulti(position) }) {
                TxtView(p.screen.choices[choiceIndex], playback, prompt = false)
            }
        }
    }
}

@Composable
private fun TxtView(t: Txt, playback: Playback, prompt: Boolean) {
    when {
        t.ar != null && prompt -> SpokenArabic(t.ar!!, playback, size = 32)
        t.ar != null -> ArabicText(t.ar!!, size = 26.sp)
        prompt -> RichText(t.fr.orEmpty(), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        else -> RichText(t.fr.orEmpty(), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------- vrai / faux

@Composable
fun TrueFalseContent(p: PreparedTrueFalse, vm: PlayerViewModel, playback: Playback) {
    val st = p.screen.statement
    AutoPlay(vm.turn, playback, st.ar?.let { Sound.OfText(it) })
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_true_false, R.string.consigne_ar_true_false, p.screen.instructionAr)
        ContextView(p.screen, playback)
        if (st.ar != null) {
            SpokenArabic(st.ar!!, playback, size = 32)
            StatementHintLine(st.fr)
        } else {
            RichText(st.fr, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (value in listOf(true, false)) {
                val state = when {
                    vm.feedback == null -> if (vm.trueFalseChoice == value) ChoiceState.SELECTED else ChoiceState.IDLE
                    value == p.screen.answer -> ChoiceState.CORRECT
                    value == vm.trueFalseChoice -> ChoiceState.WRONG
                    else -> ChoiceState.DISABLED
                }
                ChoiceCard(state, onClick = { vm.trueFalseChoice = value }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(if (value) R.string.true_ else R.string.false_), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- saisie

@Composable
fun TypingContent(p: PreparedTyping, vm: PlayerViewModel, playback: Playback) {
    val screen = p.screen
    val item = screen.item?.let { playback.course.item(it) }
    val promptSound = when (screen.ask) {
        TypingAsk.AUDIO -> item?.let { Sound.OfItem(it) } ?: Sound.OfText(p.answers.first())
        TypingAsk.QUESTION -> screen.question?.let { Sound.OfText(it) }
        TypingAsk.FR, TypingAsk.GAP -> null
    }
    AutoPlay(vm.turn, playback, promptSound)
    val active = vm.feedback == null
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(
            screen.instruction,
            when (screen.ask) {
                TypingAsk.FR -> R.string.instruction_typing_fr
                TypingAsk.AUDIO -> R.string.instruction_typing_audio
                TypingAsk.QUESTION -> R.string.instruction_typing_question
                TypingAsk.GAP -> R.string.instruction_typing_gap
            },
            when (screen.ask) {
                TypingAsk.FR -> R.string.consigne_ar_typing_fr
                TypingAsk.AUDIO -> R.string.consigne_ar_typing_audio
                TypingAsk.QUESTION -> R.string.consigne_ar_typing_question
                TypingAsk.GAP -> R.string.consigne_ar_fill_gap
            },
            screen.instructionAr,
        )
        ContextView(screen, playback)
        when (screen.ask) {
            TypingAsk.FR -> RichText(p.translation, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            TypingAsk.AUDIO -> promptSound?.let { BigPlayButton(playback, it) }
            TypingAsk.QUESTION -> screen.question?.let { q -> SpokenArabic(q, playback, size = 32, keepHarakat = screen.harakat) }
            TypingAsk.GAP -> GapSentence(screen.sentence.orEmpty(), p.translation, vm.typed, active, keepHarakat = screen.harakat)
        }
        if (screen.ask != TypingAsk.GAP) AnswerField(vm.typed, active, Modifier.keepVisible(active, vm.typed).padding(bottom = 6.dp))
        screen.hint?.let { WritingHint(it) }
    }
}

// ---------------------------------------------------------------- texte à trous

@Composable
fun FillGapContent(p: PreparedFillGap, vm: PlayerViewModel, playback: Playback) {
    val checked = vm.feedback != null
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_fill_gap, R.string.consigne_ar_fill_gap, p.screen.instructionAr)
        ContextView(p.screen, playback)
        RtlFlow {
            for (part in p.parts) when (part) {
                is PreparedFillGap.SentencePart.Text ->
                    part.text.split(' ').filter { it.isNotEmpty() }.forEach { word -> ArabicText(word, size = 28.sp) }
                is PreparedFillGap.SentencePart.Gap -> {
                    val value = vm.gapFill.getOrNull(part.index)
                    val state = when {
                        !checked -> ChoiceState.IDLE
                        value != null && value in p.screen.gaps[part.index].answers -> ChoiceState.CORRECT
                        else -> ChoiceState.WRONG
                    }
                    TokenChip(
                        onClick = if (!checked && value != null) ({ vm.gapFill[part.index] = null }) else null,
                        state = state,
                        modifier = Modifier.defaultMinSize(minWidth = 72.dp),
                    ) { ArabicText(value ?: "", size = 26.sp) }
                }
            }
        }
        RichText(p.screen.fr, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        RtlFlow {
            for (option in p.options) {
                val used = option in vm.gapFill
                TokenChip(
                    onClick = {
                        val empty = vm.gapFill.indexOfFirst { it == null }
                        if (!checked && !used && empty >= 0) vm.gapFill[empty] = option
                    },
                    state = if (used) ChoiceState.DISABLED else ChoiceState.IDLE,
                    invisible = used,
                ) { ArabicText(option, size = 26.sp) }
            }
        }
    }
}

@Composable
private fun RtlFlow(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { content() }
    }
}

// ---------------------------------------------------------------- remise en ordre

@Composable
fun OrderContent(p: PreparedOrder, vm: PlayerViewModel, playback: Playback) {
    val checked = vm.feedback != null
    val correct = vm.feedback?.verdict == AnswerMatcher.Verdict.CORRECT
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_order, R.string.consigne_ar_order, p.screen.instructionAr)
        ContextView(p.screen, playback)
        RichText(p.screen.fr, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Box(
            Modifier.fillMaxWidth()
                .defaultMinSize(minHeight = 72.dp)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            RtlFlow {
                vm.orderPicked.forEachIndexed { position, tokenIndex ->
                    TokenChip(
                        onClick = if (!checked) ({ vm.orderPicked.removeAt(position); Unit }) else null,
                        state = if (!checked) ChoiceState.SELECTED else if (correct) ChoiceState.CORRECT else ChoiceState.WRONG,
                    ) { ArabicText(p.tokens[tokenIndex], size = 26.sp) }
                }
                if (vm.orderPicked.isNotEmpty() && p.screen.punctuation != null) ArabicText(p.screen.punctuation!!, size = 26.sp)
            }
        }
        RtlFlow {
            p.tokens.forEachIndexed { i, token ->
                val used = i in vm.orderPicked
                TokenChip(
                    onClick = { if (!checked && !used) vm.orderPicked.add(i) },
                    invisible = used,
                ) { ArabicText(token, size = 26.sp) }
            }
        }
    }
}

// ---------------------------------------------------------------- association

@Composable
fun MatchContent(p: PreparedMatch, vm: PlayerViewModel, playback: Playback) {
    val mode = p.screen.mode
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    LaunchedEffect(vm.matchWrong) {
        if (vm.matchWrong != null) {
            haptics.error()
            delay(700)
            vm.matchWrong = null
        }
    }
    // Petit son à chaque paire trouvée (la dernière est saluée par le panneau de correction).
    LaunchedEffect(vm.matchDone.size) {
        if (vm.matchDone.isNotEmpty() && vm.matchDone.size < p.left.size) {
            sounds.play(SoundEffects.Effect.PAIR)
            haptics.tick()
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(p.screen.instruction, R.string.instruction_match, R.string.consigne_ar_match, p.screen.instructionAr)
        ContextView(p.screen, playback)
        // Les deux tuiles d'une ligne ont la même hauteur : les rangées restent en face l'une de l'autre.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val inner = with(LocalDensity.current) { ((maxWidth - MATCH_GAP) / 2 - MATCH_PADDING * 2).roundToPx() - 1 }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                p.left.indices.forEach { i ->
                    EvenRow(spacing = MATCH_GAP, columns = 2) {
                        val left = p.left[i]
                        MatchTile(
                            state = matchState(left, vm.matchDone, vm.matchLeft == i, vm.matchWrong?.first == i),
                            onClick = {
                                if (mode != MatchMode.SING_PLUR) playback.play(Sound.OfItem(left))
                                vm.tapMatch(left = i, right = null)
                            },
                        ) {
                            if (mode == MatchMode.AUDIO_AR) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AppTheme.colors.accent.let { SpeakerGlyph(24.dp, body = it, waves = it) }
                                    Spacer(Modifier.width(6.dp))
                                    Text("${i + 1}", style = MaterialTheme.typography.titleMedium)
                                }
                            } else {
                                ArabicCell(left.ar, inner, 24.sp)
                            }
                        }
                        val right = p.right[i]
                        MatchTile(
                            state = matchState(right, vm.matchDone, vm.matchRight == i, vm.matchWrong?.second == i),
                            onClick = {
                                if (mode == MatchMode.SING_PLUR) playback.play(Sound.OfText(right.plural!!, right.voice))
                                vm.tapMatch(left = null, right = i)
                            },
                        ) {
                            when (mode) {
                                MatchMode.AR_FR -> FrenchCell(right.fr, inner, MaterialTheme.typography.bodyLarge)
                                MatchMode.AUDIO_AR -> ArabicCell(right.ar, inner, 24.sp)
                                MatchMode.SING_PLUR -> ArabicCell(right.plural.orEmpty(), inner, 24.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val MATCH_GAP = 12.dp
private val MATCH_PADDING = 8.dp

private fun matchState(item: Item, done: List<String>, selected: Boolean, wrong: Boolean): ChoiceState = when {
    item.id in done -> ChoiceState.CORRECT
    wrong -> ChoiceState.WRONG
    selected -> ChoiceState.SELECTED
    else -> ChoiceState.IDLE
}

@Composable
private fun MatchTile(state: ChoiceState, onClick: () -> Unit, content: @Composable () -> Unit) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val (border, background) = when (state) {
        ChoiceState.CORRECT -> colors.correct to colors.correctContainer
        ChoiceState.WRONG -> colors.wrong to colors.wrongContainer
        ChoiceState.SELECTED -> scheme.secondary to scheme.secondaryContainer
        else -> scheme.outline to scheme.surface
    }
    Box(
        Modifier.answerAnimation(state)
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .background(background, RoundedCornerShape(14.dp))
            .border(if (state == ChoiceState.IDLE) 1.5.dp else 2.5.dp, border, RoundedCornerShape(14.dp))
            .then(if (state != ChoiceState.CORRECT) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(MATCH_PADDING),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Libellé d'une remarque de saisie. */
fun AnswerMatcher.Remark.label(): Int = when (this) {
    AnswerMatcher.Remark.HAMZA_ALIF -> R.string.remark_hamza_alif
    AnswerMatcher.Remark.TA_MARBUTA -> R.string.remark_ta_marbuta
    AnswerMatcher.Remark.ALIF_MAQSURA -> R.string.remark_alif_maqsura
    AnswerMatcher.Remark.HARAKAT -> R.string.remark_harakat
    AnswerMatcher.Remark.HARAKAT_REQUIRED -> R.string.remark_harakat_required
    AnswerMatcher.Remark.OTHER_WORD -> R.string.remark_other_word
}
