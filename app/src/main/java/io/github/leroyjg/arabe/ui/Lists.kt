package io.github.leroyjg.arabe.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Accordéon : l'élément [index] vient d'être ouvert et celui qui l'était se referme. Quand il est au-dessus, la liste
 * remonterait d'un coup et l'on se retrouverait à la fin de ce qu'on vient d'ouvrir. L'élément touché garde donc sa
 * place, puis glisse en haut de l'écran. À appeler juste après avoir changé l'élément ouvert.
 */
fun LazyListState.keepOpenedOnTop(index: Int, key: Any, scope: CoroutineScope) {
    val from = layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }?.offset ?: 0
    requestScrollToItem(index, -from)
    scope.launch {
        // À chaque image, sa place est redemandée : le reste de la liste change de hauteur pendant ce temps.
        Animatable(from.toFloat()).animateTo(0f, tween(OPEN_MILLIS, easing = FastOutSlowInEasing)) {
            requestScrollToItem(index, -value.roundToInt())
        }
    }
}

private const val OPEN_MILLIS = 350

/**
 * Champ de recherche d'un onglet de Réviser. Il se place au-dessus de la liste, pas dedans : en tête d'une liste déjà
 * affichée, il s'ouvrirait hors de l'écran. À l'ouverture, on peut écrire tout de suite.
 */
@Composable
fun SearchField(query: String, onQuery: (String) -> Unit, hint: String, modifier: Modifier = Modifier) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        modifier = modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp).focusRequester(focus),
        singleLine = true,
        placeholder = { Text(hint) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        shape = RoundedCornerShape(16.dp),
    )
}
