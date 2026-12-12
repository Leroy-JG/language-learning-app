package io.github.leroyjg.arabe.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.ui.theme.Brand

/**
 * Icône d'un cours (pastille ronde émeraude) : quatre livres dont celui du tome est doré pour les
 * Tomes de Médine, une pousse et ses racines pour la morphologie, le matn pour Al-Ajroumiya.
 * Dessins générés par `tools/icones_cours.js` ; `null` pour un cours qui n'a pas encore d'icône.
 */
@DrawableRes
fun courseIcon(levelId: String): Int? = when (levelId) {
    "medine-t1" -> R.drawable.course_medine_1
    "medine-t2" -> R.drawable.course_medine_2
    "medine-t3" -> R.drawable.course_medine_3
    "medine-t4" -> R.drawable.course_medine_4
    "sarf-1" -> R.drawable.course_sarf_1
    "sarf-2" -> R.drawable.course_sarf_2
    "ajroumiya" -> R.drawable.course_ajroumiya
    else -> null
}

/** Pastille d'un cours, de [size] de diamètre ; sans icône propre, le logo (lām blanc au bec doré). */
@Composable
fun CourseBadge(levelId: String, size: Dp = 30.dp, modifier: Modifier = Modifier) {
    val icon = courseIcon(levelId)
    if (icon != null) {
        Image(painterResource(icon), contentDescription = null, modifier = modifier.size(size))
    } else {
        Box(
            modifier.size(size)
                .background(Brush.linearGradient(listOf(Brand.Emerald, Brand.EmeraldDeep)), CircleShape)
                .drawBehind { lamLogo(center, this.size.height * 0.6f, Color.White, nibColor = Brand.Gold) },
        )
    }
}
