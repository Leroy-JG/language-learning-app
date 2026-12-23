package io.github.leroyjg.arabe.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.review.Mastery

/** Police arabe embarquée : rendu identique sur tous les téléphones. */
val NotoNaskh = FontFamily(
    Font(R.font.noto_naskh_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_bold, FontWeight.Bold),
)

/**
 * Police de tous les textes en français (et du nom « Loura ») : Baloo 2, ronde et chaleureuse
 * (SIL Open Font License 1.1, limitée aux alphabets latins). L'arabe garde [NotoNaskh] ; un
 * caractère absent de Baloo 2 (✓, ≠…) est pris dans la police du téléphone.
 */
val Baloo2 = FontFamily(
    Font(R.font.baloo2_regular, FontWeight.Normal),
    Font(R.font.baloo2_medium, FontWeight.Medium),
    Font(R.font.baloo2_semibold, FontWeight.SemiBold),
    Font(R.font.baloo2_bold, FontWeight.Bold),
    Font(R.font.baloo2_extrabold, FontWeight.ExtraBold),
)

/** Couleurs de la marque, identiques en thème clair et sombre (bandeaux en dégradé). */
object Brand {
    val Emerald = Color(0xFF0B7A4B)
    val EmeraldDeep = Color(0xFF064A2E)
    val Gold = Color(0xFFE5BE5C)
    val GoldPale = Color(0xFFF3D98B)
    val GoldDeep = Color(0xFFC9971C)
}

/**
 * Couleurs propres à l'app, en plus de celles de Material. Ce qui est vraiment une couleur (vert, rouge, or, encres…) n'est écrit
 * qu'une fois : ce sont les mêmes de jour et de nuit (demande de l'utilisateur, 23 décembre). Seuls changent les fonds, et les
 * textes : posés sur le noir, ils sont blancs ([text]).
 */
@Immutable
data class AppColors(
    val dark: Boolean,
    val correctContainer: Color,
    val wrongContainer: Color,
    val remarkContainer: Color,
    /** Les surligneurs des encadrés : « Pour retenir », « Attention », « Le savais-tu ? » ; la nuit, l'encre pleine sous un titre blanc. */
    val markerMemo: Color,
    val markerWarning: Color,
    val markerCulture: Color,
    val correct: Color = Color(0xFF12864E),
    val wrong: Color = Color(0xFFC0392B),
    val remark: Color = Color(0xFFB26A00),
    // Chaque sorte de leçon a l'encre d'un vieux manuscrit : émeraude, lapis, or, vermillon, brun, garance.
    val vocabulary: Color = Color(0xFF0B7A4B),
    val grammar: Color = Color(0xFF1F4F82),
    val practice: Color = Color(0xFFA87412),
    val dialogue: Color = Color(0xFFB5482A),
    val review: Color = Color(0xFF6B5236),
    val quiz: Color = Color(0xFFA87412),
    val listening: Color = Color(0xFF8C2F45),
    val weak: Color = Color(0xFFD0503F),
    val medium: Color = Color(0xFFE0A526),
    val strong: Color = Color(0xFF12864E),
    /** Les trois parties du discours des mots cliquables : nom, verbe, particule. */
    val wordNoun: Color = Color(0xFF2563C9),
    val wordVerb: Color = Color(0xFFC2510F),
    val wordParticle: Color = Color(0xFF7B4FB0),
    /** L'or et le feu des icônes ([io.github.leroyjg.arabe.ui.LouraIcon]). */
    val gold: Color = Color(0xFFDDA62F),
    val fire: Color = Color(0xFFE0752A),
) {
    fun forType(type: ActivityType): Color = when (type) {
        ActivityType.VOCABULARY -> vocabulary
        ActivityType.GRAMMAR -> grammar
        ActivityType.PRACTICE -> practice
        ActivityType.DIALOGUE -> dialogue
        ActivityType.REVIEW -> review
        ActivityType.QUIZ, ActivityType.TEST, ActivityType.EXAM -> quiz
        ActivityType.LISTENING -> listening
    }

    fun forMastery(mastery: Mastery): Color = when (mastery) {
        Mastery.WEAK -> weak
        Mastery.MEDIUM -> medium
        Mastery.STRONG -> strong
    }

    /** La couleur d'un petit texte de couleur [ink] : elle-même sur un fond clair, blanc la nuit (trop foncée pour y être lue). */
    fun text(ink: Color): Color = if (dark) NightText else ink

    /** Un texte de la couleur de l'app : un lien, un bouton discret, l'onglet ouvert. */
    val accent: Color get() = text(Brand.Emerald)
}

/** Le blanc des textes mis en avant sur le fond sombre. */
private val NightText = Color(0xFFF2F5F2)

// Palette : vert émeraude (couleur associée à l'arabe) et or, sur un fond ivoire.

private val LightAppColors = AppColors(
    dark = false,
    correctContainer = Color(0xFFD6F2E2), wrongContainer = Color(0xFFFBE3E0), remarkContainer = Color(0xFFFCEFD6),
    markerMemo = Color(0xFFF7D978), markerWarning = Color(0xFFF3BFAC), markerCulture = Color(0xFFBDD3EA),
)

private val DarkAppColors = AppColors(
    dark = true,
    correctContainer = Color(0xFF173A27), wrongContainer = Color(0xFF3E1A17), remarkContainer = Color(0xFF3D2C0E),
    markerMemo = Color(0xFFA87412), markerWarning = Color(0xFFB5482A), markerCulture = Color(0xFF1F4F82),
)

// Tous les rôles de couleur sont fixés : ceux qu'on oublie gardent les couleurs d'usine d'Android (lavande et rose).
private val LightScheme = lightColorScheme(
    primary = Color(0xFF0B7A4B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEBDB),
    onPrimaryContainer = Color(0xFF00391F),
    secondary = Color(0xFFB07D16),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6E7C1),
    onSecondaryContainer = Color(0xFF3D2A00),
    tertiary = Color(0xFF1F4F82),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD6E3F2),
    onTertiaryContainer = Color(0xFF0C2A49),
    error = Color(0xFFC0392B),
    onError = Color.White,
    errorContainer = Color(0xFFFBE3E0),
    onErrorContainer = Color(0xFF5E1914),
    background = Color(0xFFF6F4EE),
    onBackground = Color(0xFF1B1F1C),
    surface = Color.White,
    onSurface = Color(0xFF1B1F1C),
    surfaceVariant = Color(0xFFECE9E0),
    onSurfaceVariant = Color(0xFF5A5E57),
    surfaceContainer = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBFAF6),
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFECE9E0),
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFE3DFD4),
    inverseSurface = Color(0xFF1E2B24),
    inverseOnSurface = Color(0xFFF1F4F1),
    inversePrimary = NightText,
    outline = Color(0xFFCBC7BB),
    outlineVariant = Color(0xFFE3DFD4),
)

// La nuit : les mêmes couleurs, sur des fonds sombres et sous des textes blancs. `primary` est le vert des aplats (boutons, barres,
// interrupteurs) ; un texte vert le jour prend [AppColors.accent].
private val DarkScheme = darkColorScheme(
    primary = Color(0xFF0B7A4B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0F5236),
    onPrimaryContainer = NightText,
    secondary = Color(0xFFB07D16),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF5A4310),
    onSecondaryContainer = NightText,
    tertiary = Color(0xFF1F4F82),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF264A73),
    onTertiaryContainer = NightText,
    error = Color(0xFFC0392B),
    onError = Color.White,
    errorContainer = Color(0xFF3E1A17),
    onErrorContainer = NightText,
    background = Color(0xFF0E1411),
    onBackground = Color(0xFFE3E8E4),
    surface = Color(0xFF161E1A),
    onSurface = Color(0xFFE3E8E4),
    surfaceVariant = Color(0xFF232D28),
    onSurfaceVariant = Color(0xFFA9B5AE),
    surfaceContainer = Color(0xFF161E1A),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF121915),
    surfaceContainerHigh = Color(0xFF1C2520),
    surfaceContainerHighest = Color(0xFF26312B),
    surfaceBright = Color(0xFF2C3631),
    surfaceDim = Color(0xFF0E1411),
    inverseSurface = Color(0xFFE3E8E4),
    inverseOnSurface = Color(0xFF1B1F1C),
    inversePrimary = Color(0xFF0B7A4B),
    outline = Color(0xFF3A4640),
    outlineVariant = Color(0xFF2C3631),
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

/**
 * Couleurs des interrupteurs. Celles de Material 3 donnent à l'interrupteur éteint un rond et un
 * rail très pâles, qui ressemblent à un réglage grisé (bloqué) : ici, éteint = rond bien
 * marqué sur un rail neutre, allumé = rond blanc sur le vert de l'app. Un interrupteur réellement
 * désactivé garde l'aspect grisé de Material.
 */
@Composable
fun appSwitchColors(): SwitchColors {
    val c = MaterialTheme.colorScheme
    return SwitchDefaults.colors(
        checkedThumbColor = c.onPrimary,
        checkedTrackColor = c.primary,
        checkedBorderColor = c.primary,
        uncheckedThumbColor = c.onSurfaceVariant,
        uncheckedTrackColor = c.surfaceVariant,
        uncheckedBorderColor = c.onSurfaceVariant,
    )
}

private val AppTypography = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        titleSmall = t.titleSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        // Les espaces entre lettres de Material conviennent à Roboto : Baloo 2, déjà large, n'en a pas besoin.
        bodyLarge = t.bodyLarge.copy(fontSize = 17.sp, lineHeight = 26.sp, letterSpacing = 0.1.sp),
        bodyMedium = t.bodyMedium.copy(letterSpacing = 0.05.sp),
        bodySmall = t.bodySmall.copy(letterSpacing = 0.1.sp),
        labelMedium = t.labelMedium.copy(letterSpacing = 0.1.sp),
        labelSmall = t.labelSmall.copy(letterSpacing = 0.1.sp),
        // Hauteur de ligne fixée : Baloo 2 a de grandes marges verticales (prévues pour le
        // devanagari) qui, sans elle, grandiraient les boutons.
        labelLarge = t.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.1.sp, lineHeight = 20.sp),
    )
}.withFontFamily(Baloo2)

/** Le même jeu de styles, tous dans la police [family]. */
private fun Typography.withFontFamily(family: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

@Composable
fun ArabeTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppColors provides if (darkTheme) DarkAppColors else LightAppColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = AppTypography,
            content = content,
        )
    }
}

object AppTheme {
    val colors: AppColors
        @Composable get() = LocalAppColors.current
}
