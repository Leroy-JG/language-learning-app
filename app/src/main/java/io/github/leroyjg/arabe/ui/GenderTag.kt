package io.github.leroyjg.arabe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.content.Gender
import io.github.leroyjg.arabe.ui.text.ArabicText

/** Genre grammatical d'un nom, discret, sous la traduction : le mot français, puis le mot arabe. */
@Composable
fun GenderTag(gender: Gender, modifier: Modifier = Modifier) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val label = stringResource(if (gender == Gender.MASCULINE) R.string.gender_masculine else R.string.gender_feminine)
    val arabic = if (gender == Gender.MASCULINE) "مُذَكَّرٌ" else "مُؤَنَّثٌ"
    Row(
        modifier.clearAndSetSemantics { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = muted)
        CalamDot(MaterialTheme.colorScheme.outline)
        ArabicText(arabic, size = 17.sp, color = muted)
    }
}
