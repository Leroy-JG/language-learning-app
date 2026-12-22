package io.github.leroyjg.arabe.ui.conjugation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.conjugation.ConjugationIndex
import io.github.leroyjg.arabe.conjugation.ConjugationUnlock
import io.github.leroyjg.arabe.conjugation.Person
import io.github.leroyjg.arabe.conjugation.Tense
import io.github.leroyjg.arabe.conjugation.VerbTable
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.review.EmptyState
import io.github.leroyjg.arabe.ui.review.normalize
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme

/** Un verbe de la liste, préparé pour la recherche ; [forms] : toutes ses formes, sans voyelles. */
private class VerbEntry(val verb: VerbTable, val item: Item) {
    val frSearch: String = normalize(Markup.plainText(item.fr))
    val arSearch: String = ArabicScript.lettersOnly(item.ar)
    val forms: Set<String> by lazy {
        (verb.past + verb.present + verb.imperative.orEmpty() + verb.variants.values.flatten()).mapTo(mutableSetOf(), ArabicScript::lettersOnly)
    }
}

/** Onglet « Conjugaison » de Réviser : les verbes déjà appris (leur carte de révision existe) et leurs tableaux. */
@Composable
fun ConjugationTab(
    course: Course,
    index: ConjugationIndex?,
    learned: Set<String>,
    searching: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    onOpen: (VerbTable) -> Unit,
    onGoLearn: () -> Unit,
) {
    val completed by LocalAppContainer.current.progress.completed.collectAsStateWithLifecycle(initialValue = null)
    val done = completed
    if (index == null || done == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val entries = remember(index, learned) {
        index.verbs.filter { it.item in learned }.mapNotNull { v -> course.item(v.item)?.let { VerbEntry(v, it) } }
    }
    if (entries.isEmpty()) {
        EmptyState(text = stringResource(R.string.conjugation_empty), action = stringResource(R.string.review_go_learn), onAction = onGoLearn)
        return
    }
    val unlock = remember(course, done) { ConjugationUnlock(course, done) }
    val needle = normalize(query)
    val arabicNeedle = ArabicScript.lettersOnly(query)
    val shown = if (query.isBlank()) {
        entries
    } else {
        entries.filter { e ->
            (needle.isNotEmpty() && e.frSearch.contains(needle)) ||
                (arabicNeedle.isNotEmpty() && (e.arSearch.contains(arabicNeedle) || arabicNeedle in e.forms))
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (searching) {
            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQuery,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.conjugation_search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    shape = RoundedCornerShape(16.dp),
                )
            }
        }
        item(key = "title") {
            Column(Modifier.padding(start = 4.dp, top = 4.dp)) {
                Text(pluralStringResource(R.plurals.conjugation_verb_count, shown.size, shown.size), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(if (shown.isEmpty()) R.string.review_search_none else R.string.conjugation_list_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(shown, key = { it.verb.item }) { entry -> VerbRow(entry, unlock, onClick = { onOpen(entry.verb) }) }
    }
}

@Composable
private fun VerbRow(entry: VerbEntry, unlock: ConjugationUnlock, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val verb = entry.verb
    // Les temps dont l'élève connaît au moins une personne.
    val tenses = Tense.entries.filter { t ->
        val persons = if (t == Tense.IMPERATIVE) Person.IMPERATIVE else Person.entries
        persons.any { verb.form(t, it) != null && unlock.isOpen(verb, t, it) }
    }.map { stringResource(it.label()) }
    Surface(shape = RoundedCornerShape(18.dp), color = scheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                RichText(entry.item.fr, style = MaterialTheme.typography.bodyLarge, maxLines = 2)
                Text(tenses.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(12.dp))
            ArabicText(entry.item.ar, size = 25.sp, color = AppTheme.colors.wordVerb)
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}
