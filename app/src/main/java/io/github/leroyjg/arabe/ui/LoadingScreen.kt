package io.github.leroyjg.arabe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.ui.theme.Baloo2
import io.github.leroyjg.arabe.ui.theme.Brand

/**
 * Écran d'ouverture, affiché pendant le chargement des cours : fond vert de Loura, logo (le lām
 * blanc au bec doré) et, juste dessous, le nom de l'app : le tout centré sur l'écran.
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Brand.Emerald, Brand.EmeraldDeep)))) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val logoHeight = 150.dp
            Canvas(Modifier.width(logoHeight * (LamLogo.WIDTH / LamLogo.HEIGHT)).height(logoHeight)) {
                lamLogo(center, size.height, Color.White, nibColor = Brand.Gold)
            }
            // Le nom juste sous le logo : l'ensemble forme un bloc, centré sur l'écran.
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.app_name),
                color = Color.White,
                fontFamily = Baloo2,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 44.sp,
            )
        }
    }
}
