package io.github.leroyjg.arabe.ui.text

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.ui.theme.NotoNaskh

/** Ce que tout l'arabe de l'app gagne en taille, en points : la taille « Normale » d'avant était trop petite (31 décembre). */
private const val ARABIC_EXTRA = 2f

/** L'arabe dans une phrase en français : un cinquième plus grand qu'elle, pour que ses voyelles se lisent. */
private const val INLINE_ARABIC = 1.2f

/** Préférences de lecture de l'arabe (réglages de l'app). */
data class ReadingPrefs(
    val hideHarakat: Boolean = false,
    val arabicScale: Float = 1f,
    val showTranslit: Boolean = true,
    val autoPlay: Boolean = true,
    private val arabicExtra: Float = ARABIC_EXTRA,
) {
    /** La taille à laquelle s'affiche un texte arabe demandé en [size] : les points en plus, puis le réglage « Taille de l'arabe ». */
    fun arabicSize(size: TextUnit): TextUnit = (size.value + arabicExtra).sp * arabicScale

    /** Dans un dessin, l'arabe garde exactement la taille demandée, celle de sa case. */
    fun drawn(): ReadingPrefs = copy(arabicScale = 1f, arabicExtra = 0f)

    /** Sans les points en plus, là où il n'y a pas la place : un tableau étroit. */
    fun compact(): ReadingPrefs = copy(arabicExtra = 0f)
}

val LocalReadingPrefs = staticCompositionLocalOf { ReadingPrefs() }

/** Masque les harakat si le réglage est actif, sauf pour un signe montré seul sur ◌. */
fun displayArabic(text: String, hideHarakat: Boolean): String =
    if (hideHarakat && ArabicScript.CIRCLE !in text) ArabicScript.withoutHarakat(text) else ArabicScript.nfc(text)

/**
 * Texte arabe seul : police Naskh, sens de droite à gauche, interligne large pour que les harakat
 * ne soient jamais coupées. [size] : voir [ReadingPrefs.arabicSize]. Le début d'une ligne est à droite : pour
 * aligner à droite, c'est donc `TextAlign.Start` (`TextAlign.End` colle les lignes à gauche).
 */
@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 26.sp,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Center,
    fontWeight: FontWeight = FontWeight.Normal,
    keepHarakat: Boolean = false,
) {
    val prefs = LocalReadingPrefs.current
    Text(
        text = displayArabic(text, prefs.hideHarakat && !keepHarakat),
        modifier = modifier,
        color = if (color == Color.Unspecified) LocalContentColor.current else color,
        style = arabicStyle(prefs.arabicSize(size)).copy(textAlign = textAlign, fontWeight = fontWeight),
    )
}

/** Le style d'un texte arabe affiché en [size] (déjà passée par [ReadingPrefs.arabicSize]). */
fun arabicStyle(size: TextUnit): TextStyle = TextStyle(
    fontFamily = NotoNaskh,
    fontSize = size,
    lineHeight = size * 1.8f,
    textDirection = TextDirection.Rtl,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

private const val FSI = '\u2068' // isole un passage arabe dans une phrase française
private const val PDI = '\u2069'

private const val NBSP = '\u00A0'

private const val WORD_JOINER = '\u2060'

/**
 * Typographie française : l'espace avant « ? ! : ; » et à l'intérieur des guillemets devient
 * insécable, pour qu'un retour à la ligne ne sépare jamais la ponctuation de son mot. Le tiret d'une
 * terminaison (« -oune ») reste collé à elle.
 */
fun frenchSpacing(text: String): String = text
    .replace(Regex(" (?=[?!:;»])"), NBSP.toString())
    .replace("« ", "«$NBSP")
    .replace("«$NBSP-", "«$NBSP-$WORD_JOINER")

/** Les lettres d'une racine (`ك ت ب`) ne se séparent jamais sur deux lignes. */
private fun rootTogether(arabic: String): String {
    val letters = arabic.split(' ')
    return if (letters.size in 2..5 && letters.all { ArabicScript.lettersOnly(it).length == 1 }) letters.joinToString(NBSP.toString()) else arabic
}

/** Construit le texte affiché d'un texte français balisé (`{ar|…}`, `**gras**`) ; [arabicEm] : la taille de l'arabe, par rapport au français. */
private fun richText(text: String, hideHarakat: Boolean, arabicEm: Float): AnnotatedString {
    val parsed = Markup.parse(text)
    return buildAnnotatedString {
        for (segment in parsed.segments) {
            val weight = if (segment.bold) FontWeight.Bold else null
            if (segment.arabic) {
                append(FSI)
                // La police, puis la taille : données ensemble, l'aperçu sur ordinateur agrandirait l'arabe deux fois (pas un téléphone).
                withStyle(SpanStyle(fontFamily = NotoNaskh, fontWeight = weight)) {
                    withStyle(SpanStyle(fontSize = arabicEm.em)) { append(rootTogether(displayArabic(segment.text, hideHarakat))) }
                }
                append(PDI)
            } else if (weight != null) {
                withStyle(SpanStyle(fontWeight = weight)) { append(frenchSpacing(segment.text)) }
            } else {
                append(frenchSpacing(segment.text))
            }
        }
    }
}

/** Le texte affiché d'un texte français balisé, selon les réglages de lecture. [fontSize] : la taille du français autour de l'arabe. */
@Composable
fun rememberRichText(text: String, fontSize: TextUnit, keepHarakat: Boolean = false, prefs: ReadingPrefs = LocalReadingPrefs.current): AnnotatedString {
    val hide = prefs.hideHarakat && !keepHarakat
    // En « em » : dans une case étroite, l'arabe rapetisse avec sa phrase.
    val french = if (fontSize.isSp) fontSize else 16.sp
    val em = prefs.arabicSize(french * INLINE_ARABIC).value / french.value
    return remember(text, hide, em) { richText(text, hide, em) }
}

/** L'interligne d'une phrase en français qui contient de l'arabe : au moins 1,75 fois le français, et 1,46 fois l'arabe pour ses voyelles. */
private const val MIXED_LINE = 1.75f

/**
 * Le style d'un [RichText] : de la place pour les voyelles si [text] contient de l'arabe. [rtl] : un passage tout en arabe,
 * à lire de droite à gauche ; ses lignes partent alors de la droite.
 */
fun richTextStyle(text: AnnotatedString, style: TextStyle, textAlign: TextAlign = TextAlign.Start, rtl: Boolean = false): TextStyle {
    // La taille de l'arabe dans ce texte, par rapport au français ; zéro s'il n'y en a pas.
    val arabicEm = text.spanStyles.maxOfOrNull { if (it.item.fontSize.isEm) it.item.fontSize.value else 0f } ?: 0f
    return style.copy(
        textAlign = textAlign,
        textDirection = if (rtl) TextDirection.Rtl else TextDirection.Ltr,
        lineHeight = if (arabicEm > 0f && style.fontSize.isSp) style.fontSize * (MIXED_LINE * (arabicEm / INLINE_ARABIC).coerceAtLeast(1f)) else style.lineHeight,
        platformStyle = PlatformTextStyle(includeFontPadding = true),
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
}

/** Vrai si un texte balisé ne contient que de l'arabe (et de la ponctuation) : il se lit de droite à gauche. */
fun isArabicOnly(text: String): Boolean {
    val segments = Markup.parse(text).segments
    return segments.any { it.arabic } && segments.none { s -> !s.arabic && s.text.any { it.isLetterOrDigit() } }
}

/** Texte français pouvant contenir de l'arabe balisé : chaque passage arabe est isolé et lisible. */
@Composable
fun RichText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Start,
    keepHarakat: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
) {
    val annotated = rememberRichText(text, style.fontSize, keepHarakat)
    Text(
        text = annotated,
        modifier = modifier,
        color = if (color == Color.Unspecified) LocalContentColor.current else color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = richTextStyle(annotated, style, textAlign),
    )
}

/**
 * Place la première ligne de base du texte à [distance] du haut de sa place, qu'il contienne de
 * l'arabe ou non. Une ligne avec de l'arabe est plus haute (place pour les voyelles) : sans ce
 * réglage, le sous-titre d'un titre s'en écarterait davantage que s'il était tout en français.
 */
fun Modifier.firstBaselineAt(distance: TextUnit): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val baseline = placeable[FirstBaseline]
    val shift = if (baseline == AlignmentLine.Unspecified) 0 else distance.roundToPx() - baseline
    layout(placeable.width, (placeable.height + shift).coerceAtLeast(0)) { placeable.place(0, shift) }
}
