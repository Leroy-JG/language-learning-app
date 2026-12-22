package io.github.leroyjg.arabe.ui.activity

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.KeyboardEditing
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.NotoNaskh
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Un signe du clavier : le caractère, son image (cercle en pointillés à part) et son nom lu à voix haute. */
private class SignKey(val mark: String, @DrawableRes val image: Int, @StringRes val name: Int)

/** Les touches, dans l'ordre de droite à gauche (le clavier est posé de droite à gauche). */
private object Keys {
    val signs = listOf(
        SignKey("َ", R.drawable.kb_mark_fatha, R.string.kb_fatha),
        SignKey("ُ", R.drawable.kb_mark_damma, R.string.kb_damma),
        SignKey("ِ", R.drawable.kb_mark_kasra, R.string.kb_kasra),
        SignKey("ْ", R.drawable.kb_mark_sukun, R.string.kb_sukun),
        SignKey("ّ", R.drawable.kb_mark_shadda, R.string.kb_shadda),
        SignKey("ً", R.drawable.kb_mark_fathatan, R.string.kb_fathatan),
        SignKey("ٌ", R.drawable.kb_mark_dammatan, R.string.kb_dammatan),
        SignKey("ٍ", R.drawable.kb_mark_kasratan, R.string.kb_kasratan),
        SignKey("ٰ", R.drawable.kb_mark_dagger_alif, R.string.kb_dagger_alif),
    )
    val row1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج")
    val row2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط")
    val row3 = listOf("ذ", "ر", "ز", "و", "ة", "ى", "ظ", "د")
    val hamza = listOf("ء", "أ", "إ", "آ", "ؤ", "ئ")
    val punctuationRight = listOf("،", "؟", "!")
    val punctuationLeft = listOf(".", ":", KeyboardEditing.QUOTES)
}

/** Couleurs du clavier, en thème clair et sombre. */
private class KeyboardColors(
    val panel: Color,
    val letter: Color,
    val letterText: Color,
    val function: Color,
    val sign: Color,
    val signMark: Color,
    val signCircle: Color,
    val hamza: Color,
    val hamzaText: Color,
    val punctuation: Color,
    val punctuationText: Color,
    val shadow: Color,
)

@Composable
private fun keyboardColors(): KeyboardColors {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    return if (dark) {
        KeyboardColors(
            panel = Color(0xFF111814), letter = Color(0xFF26302B), letterText = scheme.onSurface, function = Color(0xFF34403A),
            sign = Color(0xFF2E2742), signMark = Color(0xFFCDB8F2), signCircle = Color(0xFF8C8799),
            hamza = Color(0xFF3A3020), hamzaText = Color(0xFFF2D9A0),
            punctuation = Color(0xFF1C3328), punctuationText = scheme.primary, shadow = Color(0xFF000000),
        )
    } else {
        KeyboardColors(
            panel = scheme.surfaceVariant, letter = Color.White, letterText = scheme.onSurface, function = Color(0xFFD9D5C9),
            sign = Color(0xFFEEE8F7), signMark = Color(0xFF5B3B8C), signCircle = Color(0xFFA9A496),
            hamza = Color(0xFFFFF8E6), hamzaText = Color(0xFF5A4310),
            punctuation = Color(0xFFE8F3EC), punctuationText = scheme.primary, shadow = Color(0xFFC9C4B6),
        )
    }
}

/**
 * Clavier arabe intégré aux exercices d'écriture : une ligne de signes (harakat, tanwin, alif suscrit),
 * les lettres, une ligne de hamza et, pour les phrases, la ponctuation. Il remplace le clavier du
 * téléphone : rien à installer, et les signes sont à portée de doigt. On écrit toujours à la fin du texte, et
 * « effacer » retire le dernier caractère (un appui prolongé répète l'effacement).
 */
@Composable
fun ArabicKeyboard(
    text: () -> String,
    onTextChange: (String) -> Unit,
    punctuation: Boolean,
    harakatRequired: Boolean,
    modifier: Modifier = Modifier,
    /** Hauteur d'une touche : plus basse sur un petit téléphone, pour laisser voir la question et la réponse. */
    keyHeight: Dp = KEY_HEIGHT,
) {
    val colors = keyboardColors()
    // Les lettres suivent la hauteur des touches, pas la taille de texte du téléphone : elles n'en dépassent jamais.
    val letterSize = with(LocalDensity.current) { (keyHeight * 0.52f).toSp() }
    val haptics = rememberHaptics()
    // [text] se lit au moment de l'appui, jamais depuis une copie périmée : deux appuis très rapprochés (deux doigts,
    // effacement qui se répète) partent chacun du texte à jour, sans qu'aucune lettre ne se perde.
    val current = rememberUpdatedState(text)
    val change = rememberUpdatedState(onTextChange)
    fun press(key: String) {
        haptics.tick()
        val before = current.value()
        change.value(KeyboardEditing.type(before, key))
    }
    fun delete() {
        val before = current.value()
        if (before.isEmpty()) return // rien à effacer : pas de vibration non plus pendant l'appui prolongé
        haptics.tick()
        change.value(KeyboardEditing.delete(before))
    }
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.panel, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .navigationBarsPadding()
            .padding(start = 5.dp, end = 5.dp, top = 8.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HarakatBanner(harakatRequired)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            KeyRow(height = keyHeight + 8.dp) {
                for (s in Keys.signs) SignKeyView(s, colors, onClick = { press(s.mark) })
            }
            KeyRow(keyHeight) {
                for (k in Keys.row1) LetterKey(k, colors.letter, colors.letterText, colors.shadow, letterSize, onClick = { press(k) })
            }
            KeyRow(keyHeight) {
                for (k in Keys.row2) LetterKey(k, colors.letter, colors.letterText, colors.shadow, letterSize, onClick = { press(k) })
            }
            KeyRow(keyHeight) {
                for (k in Keys.row3) LetterKey(k, colors.letter, colors.letterText, colors.shadow, letterSize, onClick = { press(k) })
                DeleteKey(colors, Modifier.weight(2.2f), onDelete = { delete() })
            }
            KeyRow(keyHeight) {
                for (k in Keys.hamza) LetterKey(k, colors.hamza, colors.hamzaText, colors.shadow, letterSize, onClick = { press(k) })
                if (!punctuation) SpaceKey(colors, Modifier.weight(2.4f), onClick = { press(KeyboardEditing.SPACE) })
            }
            if (punctuation) {
                KeyRow(keyHeight) {
                    for (k in Keys.punctuationRight) PunctuationKey(k, colors, letterSize, onClick = { press(k) })
                    SpaceKey(colors, Modifier.weight(3.6f), onClick = { press(KeyboardEditing.SPACE) })
                    for (k in Keys.punctuationLeft) PunctuationKey(k, colors, letterSize, onClick = { press(k) })
                }
            }
        }
    }
}

private val KEY_HEIGHT = 50.dp

/** Bandeau au-dessus du clavier : les voyelles comptent-elles pour cette question ? */
@Composable
private fun HarakatBanner(required: Boolean) {
    val colors = AppTheme.colors
    val (fg, bg) = if (required) colors.remark to colors.remarkContainer else colors.correct to colors.correctContainer
    val label = stringResource(if (required) R.string.kb_harakat_required else R.string.kb_harakat_optional)
    val detail = stringResource(if (required) R.string.kb_harakat_required_detail else R.string.kb_harakat_optional_detail)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 2.dp)
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(if (required) "🔒" else "✓", color = fg, fontSize = 14.sp)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(label) }
                append("\u00A0: ")
                append(detail)
            },
            color = fg,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun KeyRow(height: Dp, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

/** Fond d'une touche : coins arrondis, petite ombre en bas, réaction au toucher. */
@Composable
private fun RowScope.KeySurface(
    background: Color,
    shadow: Color,
    description: String,
    modifier: Modifier = Modifier.weight(1f),
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier
            .fillMaxHeight()
            .background(shadow, shape)
            .padding(bottom = 1.5.dp)
            .clip(shape)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun RowScope.LetterKey(letter: String, background: Color, textColor: Color, shadow: Color, size: TextUnit, onClick: () -> Unit) {
    KeySurface(background, shadow, letter, onClick = onClick) { KeyText(letter, size, textColor) }
}

/** Le signe d'une touche, centré ; un interligne à sa mesure pour que rien ne soit rogné. */
@Composable
private fun KeyText(text: String, size: TextUnit, color: Color) {
    Text(text, fontFamily = NotoNaskh, fontSize = size, lineHeight = size, color = color, softWrap = false, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
private fun RowScope.PunctuationKey(key: String, colors: KeyboardColors, size: TextUnit, onClick: () -> Unit) {
    KeySurface(colors.punctuation, colors.shadow, key, onClick = onClick) {
        KeyText(key, if (key == KeyboardEditing.QUOTES) size * 0.77f else size, colors.punctuationText)
    }
}

@Composable
private fun RowScope.SignKeyView(sign: SignKey, colors: KeyboardColors, onClick: () -> Unit) {
    KeySurface(colors.sign, colors.shadow, stringResource(sign.name), onClick = onClick) {
        // Le cercle (gris) et le signe (agrandi, en couleur) partagent le même cadre : voir tools/render_keyboard_signs.js.
        Box(Modifier.fillMaxHeight().aspectRatio(50f / 64f)) {
            Image(
                painterResource(R.drawable.kb_circle),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.signCircle),
                modifier = Modifier.matchParentSize(),
            )
            Image(
                painterResource(sign.image),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.signMark),
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun RowScope.SpaceKey(colors: KeyboardColors, modifier: Modifier, onClick: () -> Unit) {
    val label = stringResource(R.string.kb_space)
    KeySurface(colors.letter, colors.shadow, label, modifier = modifier, onClick = onClick) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Effacer : un appui efface un caractère ; en restant appuyé, l'effacement se répète. */
@Composable
private fun RowScope.DeleteKey(colors: KeyboardColors, modifier: Modifier, onDelete: () -> Unit) {
    val scope = rememberCoroutineScope()
    val latest = rememberUpdatedState(onDelete)
    val shape = RoundedCornerShape(9.dp)
    val description = stringResource(R.string.kb_delete)
    Box(
        modifier
            .fillMaxHeight()
            .background(colors.shadow, shape)
            .padding(bottom = 1.5.dp)
            .clip(shape)
            .background(colors.function)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    latest.value()
                    val repeat: Job = scope.launch {
                        delay(450)
                        while (true) {
                            latest.value()
                            delay(70)
                        }
                    }
                    waitForUpOrCancellation()
                    repeat.cancel()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(BackspaceIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
    }
}

/** Icône « effacer » (forme de Material Icons, absente du paquet d'icônes de base). */
private val BackspaceIcon: ImageVector by lazy {
    ImageVector.Builder(name = "Effacer", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = addPathNodes(
                "M22,3H7C6.31,3 5.77,3.35 5.41,3.88L0,12l5.41,8.11C5.77,20.64 6.31,21 7,21h15c1.1,0 2,-0.9 2,-2V5C24,3.9 23.1,3 22,3z" +
                    "M19,15.59L17.59,17 14,13.41 10.41,17 9,15.59 12.59,12 9,8.41 10.41,7 14,10.59 17.59,7 19,8.41 15.41,12 19,15.59z",
            ),
            fill = SolidColor(Color.Black),
        )
        .build()
}
