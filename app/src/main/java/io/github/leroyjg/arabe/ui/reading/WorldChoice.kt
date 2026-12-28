package io.github.leroyjg.arabe.ui.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.ui.CourseBadge
import io.github.leroyjg.arabe.ui.theme.AppTheme

/** Au tout premier lancement, une seule question : sais-tu lire l'arabe ? On pourra toujours changer d'avis dans Paramètres. */
@Composable
fun WorldChoiceScreen(onChoose: (World) -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().fullScreen().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            LamMark(84.dp)
            Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Text(stringResource(R.string.world_question), style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Choice(
                title = stringResource(R.string.world_no),
                text = stringResource(R.string.world_no_text),
                onClick = { onChoose(World.READING) },
            ) { Script("ب", 46.sp, color = AppTheme.colors.accent) }
            Choice(
                title = stringResource(R.string.world_yes),
                text = stringResource(R.string.world_yes_text),
                onClick = { onChoose(World.COURSES) },
            ) { CourseBadge("medine-t1", size = 62.dp) }
            Text(stringResource(R.string.world_later), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Choice(title: String, text: String, onClick: () -> Unit, picture: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = CardShape, color = scheme.surface, border = BorderStroke(1.5.dp, scheme.outline), shadowElevation = 2.dp, modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth()) {
        Row(Modifier.heightIn(min = 112.dp).padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(72.dp), contentAlignment = Alignment.Center) { picture() }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(text, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
            }
        }
    }
}
