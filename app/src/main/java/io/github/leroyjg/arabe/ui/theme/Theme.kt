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

/** Couleurs propres à l'app, en plus de celles de Material. */
@Immutable
data class AppColors(
    val correct: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val remark: Color,
    val remarkContainer: Color,
    val vocabulary: Color,
    val grammar: Color,
    val practice: Color,
    val dialogue: Color,
    val review: Color,
    val quiz: Color,
    val listening: Color,
    val weak: Color,
    val medium: Color,
    val strong: Color,
    /** Les trois parties du discours des mots cliquables : nom, verbe, particule. */
    val wordNoun: Color,
    val wordVerb: Color,
    val wordParticle: Color,
    /** L'or et le feu des icônes ([io.github.leroyjg.arabe.ui.LouraIcon]). */
    val gold: Color,
    val fire: Color,
    /** Les surligneurs des encadrés : « Pour retenir », « Attention », « Le savais-tu ? ». */
    val markerMemo: Color,
    val markerWarning: Color,
    val markerCulture: Color,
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
}

// Palette : vert émeraude (couleur associée à l'arabe) et or, sur un fond ivoire. Chaque sorte de leçon a l'encre d'un vieux
// manuscrit : émeraude (vocabulaire), lapis (grammaire), or (exercices, bilan), vermillon (dialogue), brun (révision), garance (écoute).

private val LightAppColors = AppColors(
    correct = Color(0xFF12864E), correctContainer = Color(0xFFD6F2E2),
    wrong = Color(0xFFC0392B), wrongContainer = Color(0xFFFBE3E0),
    remark = Color(0xFFB26A00), remarkContainer = Color(0xFFFCEFD6),
    vocabulary = Color(0xFF0B7A4B), grammar = Color(0xFF1F4F82), practice = Color(0xFFA87412), dialogue = Color(0xFFB5482A),
    review = Color(0xFF6B5236), quiz = Color(0xFFA87412), listening = Color(0xFF8C2F45),
    weak = Color(0xFFD0503F), medium = Color(0xFFE0A526), strong = Color(0xFF12864E),
    wordNoun = Color(0xFF2563C9), wordVerb = Color(0xFFC2510F), wordParticle = Color(0xFF7B4FB0),
    gold = Color(0xFFDDA62F), fire = Color(0xFFE0752A),
    markerMemo = Color(0xFFF7D978), markerWarning = Color(0xFFF3BFAC), markerCulture = Color(0xFFBDD3EA),
)

private val DarkAppColors = AppColors(
    correct = Color(0xFF4FD08A), correctContainer = Color(0xFF173A27),
    wrong = Color(0xFFF08A80), wrongContainer = Color(0xFF3E1A17),
    remark = Color(0xFFF2B54A), remarkContainer = Color(0xFF3D2C0E),
    vocabulary = Color(0xFF5ED3A0), grammar = Color(0xFF93BAE8), practice = Color(0xFFE5BE5C), dialogue = Color(0xFFF09670),
    review = Color(0xFFD0B08C), quiz = Color(0xFFE5BE5C), listening = Color(0xFFEE90A6),
    weak = Color(0xFFE8776A), medium = Color(0xFFE8BC50), strong = Color(0xFF4FD08A),
    wordNoun = Color(0xFF8DB6F5), wordVerb = Color(0xFFF5A06B), wordParticle = Color(0xFFC3A4EC),
    gold = Color(0xFFE5BE5C), fire = Color(0xFFF08A44),
    markerMemo = Color(0xFF6B5417), markerWarning = Color(0xFF73301F), markerCulture = Color(0xFF264A73),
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
    inversePrimary = Color(0xFF5ED3A0),
    outline = Color(0xFFCBC7BB),
    outlineVariant = Color(0xFFE3DFD4),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF5ED3A0),
    onPrimary = Color(0xFF003822),
    primaryContainer = Color(0xFF0F5236),
    onPrimaryContainer = Color(0xFFC9F2DD),
    secondary = Color(0xFFE5BE5C),
    onSecondary = Color(0xFF3D2A00),
    secondaryContainer = Color(0xFF5A4310),
    onSecondaryContainer = Color(0xFFF8E6B8),
    tertiary = Color(0xFF93BAE8),
    onTertiary = Color(0xFF0C2A49),
    tertiaryContainer = Color(0xFF264A73),
    onTertiaryContainer = Color(0xFFD6E3F2),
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
