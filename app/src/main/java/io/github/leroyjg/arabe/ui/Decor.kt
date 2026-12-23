package io.github.leroyjg.arabe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.ui.theme.AppTheme

/** Icônes de la barre de navigation (tracés dessinés pour l'app). */
object AppIcons {
    /** Livre ouvert : « Apprendre ». */
    val Book: ImageVector by lazy {
        icon(
            "book",
            "M11,6.2C9.4,5 7.3,4.5 4.8,4.5C3.9,4.5 3,4.6 2.2,4.8C1.8,4.9 1.5,5.2 1.5,5.6V18.6C1.5,19.1 2,19.5 2.5,19.4" +
                "C3.2,19.3 4,19.2 4.8,19.2C7.1,19.2 9.2,19.8 11,20.9Z" +
                "M13,6.2C14.6,5 16.7,4.5 19.2,4.5C20.1,4.5 21,4.6 21.8,4.8C22.2,4.9 22.5,5.2 22.5,5.6V18.6C22.5,19.1 22,19.5 21.5,19.4" +
                "C20.8,19.3 20,19.2 19.2,19.2C16.9,19.2 14.8,19.8 13,20.9Z",
        )
    }

    /** Barres qui montent : « Réviser ». */
    val Chart: ImageVector by lazy {
        icon("chart", "M3,13h4.5v8H3Z M9.75,8.5h4.5V21h-4.5Z M16.5,3h4.5v18h-4.5Z")
    }

    /** Drapeau (tracé « outlined flag » de Material Icons, licence Apache 2.0) : « Signaler un problème ». */
    val Flag: ImageVector by lazy {
        icon("flag", "M14,6l-1,-2H5v17h2v-7h5l1,2h7V6h-6zM18,14h-4l-1,-2H7V6h5l1,2h5v6z")
    }

    private fun icon(name: String, path: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
            .addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black))
            .build()
}

/**
 * Le logo de Loura : un lām gras au bec doré, coupé en biais comme la pointe d'un calame.
 * Deux tracés (le corps et le bec, séparés par une fine fente), dans une boîte de
 * [WIDTH] × [HEIGHT] unités recadrée sur la forme elle-même : centrer cette boîte centre le lām.
 * Tracés calculés par `tools/logo_lam.js` (même dessin que l'icône `ic_launcher_foreground.xml`).
 */
object LamLogo {
    const val WIDTH = 125.4f
    const val HEIGHT = 168.2f

    val body: Path by lazy { PathParser().parsePathString(BODY).toPath() }
    val nib: Path by lazy { PathParser().parsePathString(NIB).toPath() }

    private const val BODY =
        "M89.7 41.8L91.9 68.5L92.9 83.7L93.4 96.4L93.4 101.8L93.3 106.1L93 108.9L92.4 112.4L91.9 114.7" +
        "L90.9 117.3L89.8 119.6L88.4 121.9L86.8 123.8L85.1 125.2L82.9 126.7L79.9 128.1L76.9 129.2L73.3 130" +
        "L69.2 130.7L64.6 131.2L57.7 131.6L51.9 131.7L47.4 131.5L43.8 131.2L39.8 130.6L36.7 129.9L33.6 129" +
        "L30.7 127.7L27.9 126.2L25.7 124.8L23 122.6L21 120.6L19.1 118.3L17.3 115.7L15.7 112.8L14.6 110.4" +
        "L13.4 107L12.5 103.9L11.9 100.6L11.6 97.2L11.6 93.8L11.9 90.7L12.4 87.5L13.2 84.7L14.4 81.2L16 77.6" +
        "L16.3 76.6L16.4 75.6L16.2 74.5L15.8 73.6L15.1 72.8L14.2 72.2L13.2 71.9L12.2 71.8L11.1 72L10.2 72.5" +
        "L9.4 73.2L8.8 74L6.8 78.4L5.3 81.9L4 85.5L2.2 91.5L0.9 97.6L0.1 103.9L0 110L0.2 114.6L0.5 118" +
        "L1.3 122.4L2 125.7L3.3 130L4.5 133.2L5.9 136.3L7.5 139.3L10 143.2L12.1 146L14.3 148.6L16.8 151.2" +
        "L19.4 153.5L22.3 155.8L25.3 157.9L28.4 159.8L32.8 162L36.3 163.5L39.9 164.8L43.6 165.9L47.4 166.8" +
        "L51.4 167.4L55.4 167.9L59.4 168.2L63.2 168.2L67.1 168.1L72.1 167.6L75.8 167L80.7 166L84.4 165" +
        "L88 163.8L91.5 162.4L94.9 160.7L97.2 159.5L100.4 157.4L102.5 155.9L105.6 153.5L107.5 151.7" +
        "L110.2 148.9L111.9 146.9L113.6 144.8L115.8 141.5L117.1 139.1L118.9 135.5L120 133L121.4 129.2" +
        "L122.2 126.5L123.3 122.5L124.3 116.9L125.1 109.5L125.4 103.4L125.3 94.5L125 84.5L124.3 72.8" +
        "L120.8 28.2Z"
    private const val NIB = "M87.7 13.7L89.4 37L120.4 23.4L119 0Z"
}

/**
 * Dessine le logo (lām) centré sur [center], haut de [height] pixels. Sans [strokeWidth] : formes
 * pleines (corps en [color], bec en [nibColor]) ; avec : contour seul, d'épaisseur [strokeWidth]
 * pixels, pour le filigrane des cartes.
 */
fun DrawScope.lamLogo(
    center: Offset,
    height: Float,
    color: Color,
    strokeWidth: Float? = null,
    nibColor: Color = color,
) {
    val factor = height / LamLogo.HEIGHT
    withTransform({
        translate(center.x - LamLogo.WIDTH * factor / 2, center.y - height / 2)
        scale(factor, factor, pivot = Offset.Zero)
    }) {
        val style: DrawStyle = if (strokeWidth == null) Fill else Stroke(width = strokeWidth / factor, join = StrokeJoin.Round)
        drawPath(LamLogo.body, color, style = style)
        drawPath(LamLogo.nib, nibColor, style = style)
    }
}

/** Trois barres de maîtrise, à la Busuu : rouge (à travailler), jaune (à revoir), vert (acquis). */
@Composable
fun MasteryBars(mastery: Mastery?, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val filled = when (mastery) {
        null -> 0
        Mastery.WEAK -> 1
        Mastery.MEDIUM -> 2
        Mastery.STRONG -> 3
    }
    val color = mastery?.let { colors.forMastery(it) } ?: Color.Transparent
    val empty = MaterialTheme.colorScheme.outline
    val label = stringResource(
        when (mastery) {
            null -> R.string.review_not_studied
            Mastery.WEAK -> R.string.mastery_weak
            Mastery.MEDIUM -> R.string.mastery_medium
            Mastery.STRONG -> R.string.mastery_strong
        },
    )
    Row(
        modifier.semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(9, 14, 19).forEachIndexed { i, h ->
            Box(
                Modifier.width(5.dp).height(h.dp).background(if (i < filled) color else empty, RoundedCornerShape(2.dp)),
            )
        }
    }
}
