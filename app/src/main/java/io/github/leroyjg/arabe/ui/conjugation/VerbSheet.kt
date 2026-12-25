@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.leroyjg.arabe.ui.conjugation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.conjugation.ConjugationDeck
import io.github.leroyjg.arabe.conjugation.ConjugationIndex
import io.github.leroyjg.arabe.conjugation.ConjugationUnlock
import io.github.leroyjg.arabe.conjugation.Person
import io.github.leroyjg.arabe.conjugation.Tense
import io.github.leroyjg.arabe.conjugation.VerbFamily
import io.github.leroyjg.arabe.conjugation.VerbForm
import io.github.leroyjg.arabe.conjugation.VerbTable
import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.Chapter
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.activity.ListenButtons
import io.github.leroyjg.arabe.ui.activity.Playback
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.text.arabicStyle
import io.github.leroyjg.arabe.ui.theme.AppTheme

/**
 * Le tableau d'un verbe (docs/conjugaison.md) : passé, présent, impératif. Une feuille glissante, pour s'ouvrir de
 * partout (liste des verbes, carte d'un mot, bulle d'un dialogue) sans quitter l'écran. Les formes que l'élève n'a pas
 * encore apprises sont grisées. [from] : la forme touchée dans un dialogue ; elle est montrée même si sa leçon n'est
 * pas faite, puisqu'on vient de la lire. [onTrain] (dans Réviser seulement) : s'entraîner sur ce verbe, tant de minutes.
 */
@Composable
fun VerbSheet(course: Course, verb: VerbTable, onDismiss: () -> Unit, from: VerbForm? = null, onTrain: ((Int) -> Unit)? = null) {
    // Ouverte depuis une réplique (de droite à gauche), la feuille se lit quand même de gauche à droite.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            VerbTableContent(course, verb, from?.tense ?: Tense.PAST, from, onTrain)
        }
    }
}

@Composable
internal fun VerbTableContent(course: Course, verb: VerbTable, initialTense: Tense, from: VerbForm? = null, onTrain: ((Int) -> Unit)? = null) {
    val container = LocalAppContainer.current
    val completed by container.progress.completed.collectAsStateWithLifecycle(initialValue = null)
    val unlock = remember(course, completed) { ConjugationUnlock(course, completed.orEmpty()) }
    var tense by rememberSaveable(verb.item) { mutableStateOf(initialTense) }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        VerbHeader(course, verb, unlock)
        if (onTrain != null) {
            val index by container.content.conjugations.collectAsStateWithLifecycle()
            // Rien à travailler tant qu'aucune forme de ce verbe n'est apprise.
            val trainable = remember(index, unlock) {
                index?.let { ConjugationDeck(it, unlock, setOf(verb.item)).cardsOf(verb).isNotEmpty() } ?: false
            }
            if (trainable) TrainButton(onTrain)
        }
        PrimaryTabRow(selectedTabIndex = tense.ordinal, containerColor = MaterialTheme.colorScheme.surface) {
            Tense.entries.forEach { t ->
                val color = if (tense == t) AppTheme.colors.accent else MaterialTheme.colorScheme.onSurfaceVariant
                Tab(selected = tense == t, onClick = { tense = t }, text = { Text(stringResource(t.label()), color = color, fontWeight = FontWeight.Bold) })
            }
        }
        val persons = if (tense == Tense.IMPERATIVE) Person.IMPERATIVE else Person.entries
        if (tense == Tense.IMPERATIVE && verb.imperative == null) {
            Text(
                stringResource(R.string.conjugation_no_imperative),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp),
            )
            return@Column
        }
        if (completed == null) return@Column
        fun isOpen(person: Person) = unlock.isOpen(verb, tense, person) || from == VerbForm(verb, tense, person)
        val learned = persons.any { unlock.isOpen(verb, tense, it) }
        // Un temps pas encore appris : une phrase suffit, avec la forme du dialogue d'où l'on vient.
        val shown = if (learned) persons else persons.filter(::isOpen)
        if (shown.isNotEmpty()) {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.background) {
                Column {
                    shown.forEachIndexed { i, person ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        PersonRow(verb, tense, person, open = isOpen(person)) { form -> container.audio.play(course, Sound.OfText(form)) }
                    }
                }
            }
            NoteText(stringResource(R.string.conjugation_table_hint))
        }
        val missing = persons.mapNotNull { unlock.missingLesson(verb, tense, it) }.distinct()
        if (missing.isNotEmpty()) LockedNote(course, missing, if (learned) R.string.conjugation_locked_note else R.string.conjugation_locked_tense)
    }
}

/** « S'entraîner sur ce verbe » ; un appui propose la durée. */
@Composable
private fun TrainButton(onTrain: (Int) -> Unit) {
    var choosing by rememberSaveable { mutableStateOf(false) }
    if (!choosing) {
        LouraButton(stringResource(R.string.conjugation_train), onClick = { choosing = true }, modifier = Modifier.fillMaxWidth())
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.conjugation_train_how_long), style = MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VERB_MINUTES.forEach { minutes ->
                Button(onClick = { onTrain(minutes) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                    Text(stringResource(R.string.conjugation_train_minutes, minutes))
                }
            }
        }
    }
}

@Composable
private fun VerbHeader(course: Course, verb: VerbTable, unlock: ConjugationUnlock) {
    val container = LocalAppContainer.current
    val scheme = MaterialTheme.colorScheme
    val item = course.item(verb.item) ?: return
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ListenButtons(Playback(course, container.audio), Sound.OfItem(item))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            RichText(item.fr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            if (unlock.familiesKnown) {
                RichText(stringResource(verb.family.label()), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            course.chapter(verb.chapter)?.let { chapter ->
                Text(place(course, chapter), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            ArabicText(item.ar, size = 32.sp, color = AppTheme.colors.wordVerb, keepHarakat = true)
            if (unlock.isOpen(verb, Tense.PRESENT, Person.HUWA)) {
                ArabicText(verb.present[Person.HUWA.ordinal], size = 21.sp, color = scheme.onSurfaceVariant, keepHarakat = true)
            }
        }
    }
}

/** Une ligne du tableau : la personne en français, la forme (à toucher pour l'entendre), le pronom arabe. */
@Composable
private fun PersonRow(verb: VerbTable, tense: Tense, person: Person, open: Boolean, onPlay: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val form = verb.form(tense, person) ?: return
    Row(
        Modifier.fillMaxWidth()
            .then(if (open) Modifier.clickable { onPlay(form) } else Modifier.background(scheme.surfaceVariant.copy(alpha = 0.5f)))
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(person.label()),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (open) {
            Column(horizontalAlignment = Alignment.End) {
                FormText(form, tense, person)
                val others = verb.otherForms(tense, person)
                if (others.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.conjugation_also), style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                        ArabicText(others.joinToString(" ، "), size = 16.sp, color = scheme.onSurfaceVariant, keepHarakat = true)
                    }
                }
            }
        } else {
            Text(
                stringResource(R.string.conjugation_locked),
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = scheme.onSurfaceVariant,
            )
        }
        ArabicText(
            person.pronoun,
            size = 18.sp,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Start, // le début d'un texte arabe : à droite
            keepHarakat = true,
            modifier = Modifier.padding(start = 12.dp).widthIn(min = 58.dp),
        )
    }
}

/** La forme, avec ce qui marque la personne en couleur. Toujours vocalisée : sans voyelles, كتبت vaut quatre personnes. */
@Composable
private fun FormText(form: String, tense: Tense, person: Person) {
    val accent = SpanStyle(color = AppTheme.colors.wordVerb)
    val text = remember(form, tense, person, accent) {
        val parts = ConjugationIndex.parts(form, tense, person)
        buildAnnotatedString {
            withStyle(accent) { append(parts.prefix) }
            append(parts.stem)
            withStyle(accent) { append(parts.suffix) }
        }
    }
    Text(text, style = arabicStyle(23.sp * LocalReadingPrefs.current.arabicScale), color = MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun NoteText(text: String) {
    RichText(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Dit quelle leçon ouvrira les formes grisées (la dernière, s'il en faut plusieurs). */
@Composable
private fun LockedNote(course: Course, missing: List<Activity>, @StringRes text: Int) {
    val lesson = missing.maxByOrNull { course.activities.indexOf(it) } ?: return
    val chapter = course.chapter(lesson.chapterId) ?: return
    NoteText(stringResource(text, lesson.file.title, place(course, chapter)))
}

/** « Tome de Médine 2 · Chapitre 11 ». */
@Composable
private fun place(course: Course, chapter: Chapter): String =
    Markup.plainText(course.levelOf(chapter).file.title) + " · " +
        (chapter.file.label ?: stringResource(R.string.chapter_label, chapter.file.number))

/** Les autres formes justes à montrer ; pas les simples écritures de la hamza (`قَرَؤُوا`, `قَرَءُوا`). */
private fun VerbTable.otherForms(tense: Tense, person: Person): List<String> {
    fun withoutSeat(s: String) = s.replace('ؤ', 'ء').replace('أ', 'ء')
    val form = form(tense, person) ?: return emptyList()
    return variants(tense, person).filter { withoutSeat(it) != withoutSeat(form) }
}

@StringRes
internal fun Tense.label(): Int = when (this) {
    Tense.PAST -> R.string.conjugation_past
    Tense.PRESENT -> R.string.conjugation_present
    Tense.IMPERATIVE -> R.string.conjugation_imperative
}

@StringRes
internal fun Person.label(): Int = when (this) {
    Person.ANA -> R.string.person_ana
    Person.NAHNU -> R.string.person_nahnu
    Person.ANTA -> R.string.person_anta
    Person.ANTI -> R.string.person_anti
    Person.ANTUMA -> R.string.person_antuma
    Person.ANTUM -> R.string.person_antum
    Person.ANTUNNA -> R.string.person_antunna
    Person.HUWA -> R.string.person_huwa
    Person.HIYA -> R.string.person_hiya
    Person.HUMA -> R.string.person_huma
    Person.HUMA_F -> R.string.person_huma_f
    Person.HUM -> R.string.person_hum
    Person.HUNNA -> R.string.person_hunna
}

@StringRes
private fun VerbFamily.label(): Int = when (this) {
    VerbFamily.SALIM -> R.string.family_salim
    VerbFamily.MAHMUZ -> R.string.family_mahmuz
    VerbFamily.MUDAAF -> R.string.family_mudaaf
    VerbFamily.MITHAL -> R.string.family_mithal
    VerbFamily.AJWAF -> R.string.family_ajwaf
    VerbFamily.NAQIS -> R.string.family_naqis
    VerbFamily.LAFIF_MAQRUN, VerbFamily.LAFIF_MAFRUQ -> R.string.family_lafif
}
