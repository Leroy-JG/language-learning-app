package lab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText

/** Un titre, une consigne et une phrase à lire, avec les composants de l'app. */
@Composable
fun EssaiEcriture() {
    val c = MaterialTheme.colorScheme; val t = MaterialTheme.typography
    Column(Modifier.fillMaxSize().background(c.surface).padding(horizontal = 22.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Un titre", style = t.bodyMedium, color = c.onSurfaceVariant)
        RichText("Le démonstratif {ar|هٰذَا}", style = t.headlineSmall.copy(fontSize = 28.sp))
        Spacer(Modifier.height(14.dp))
        Text("Une consigne", style = t.bodyMedium, color = c.onSurfaceVariant)
        ArabicText("اِخْتَرِ الْجَوَابَ الصَّحِيحَ.", size = 30.sp, color = c.onSurfaceVariant, titre = true, textAlign = TextAlign.End, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(10.dp))
        Text("Une phrase à lire", style = t.bodyMedium, color = c.onSurfaceVariant)
        ArabicText("هٰذَا بَيْتٌ، وَذٰلِكَ مَسْجِدٌ.", size = 34.sp, textAlign = TextAlign.End, modifier = Modifier.align(Alignment.Start))
    }
}
