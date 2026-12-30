@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.reading.AskScreen
import io.github.leroyjg.arabe.reading.BuildScreen
import io.github.leroyjg.arabe.reading.FindScreen
import io.github.leroyjg.arabe.reading.Letter
import io.github.leroyjg.arabe.reading.ListenScreen
import io.github.leroyjg.arabe.reading.MatchScreen
import io.github.leroyjg.arabe.reading.OrderScreen
import io.github.leroyjg.arabe.reading.ReadingExercise
import io.github.leroyjg.arabe.reading.SameScreen
import io.github.leroyjg.arabe.reading.SeeScreen
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.activity.ChoiceCard
import io.github.leroyjg.arabe.ui.activity.ChoiceState
import io.github.leroyjg.arabe.ui.activity.EvenRow
import io.github.leroyjg.arabe.ui.activity.SpeakerGlyph
import io.github.leroyjg.arabe.ui.activity.TokenChip
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand
import kotlinx.coroutines.delay
import kotlin.random.Random

/* Les écrans où l'on répond. Un appui suffit pour choisir ; les jeux à plusieurs gestes se corrigent au fur et à mesure. */

/**
 * Ce qu'un exercice dit au lecteur : répondu (juste ou non) ; fini, dans un jeu où l'on se corrige en route, avec tant d'erreurs ; ou prêt à être
 * vérifié (bouton « Vérifier »).
 */
class Answering(val answered: Boolean, val onAnswer: (Boolean) -> Unit, val onFinished: (mistakes: Int) -> Unit, val onReady: ((() -> Unit)?) -> Unit)

@Composable
fun ExerciseContent(screen: ReadingExercise, reading: Reading, turn: Any, answering: Answering) {
    when (screen) {
        is ListenScreen -> ListenContent(screen, reading, turn, answering)
        is SeeScreen -> SeeContent(screen, reading, answering)
        is SameScreen -> SameContent(screen, reading, turn, answering)
        is AskScreen -> AskContent(screen, reading, turn, answering)
        is FindScreen -> FindContent(screen, reading, turn, answering)
        is BuildScreen -> BuildContent(screen, reading, turn, answering)
        is MatchScreen -> MatchContent(screen, answering)
        is OrderScreen -> OrderContent(screen, answering)
    }
}

/** L'état d'un choix : avant de répondre, puis le juste en vert, le mauvais choisi en rouge, les autres effacés. */
private fun stateOf(option: String, answer: String, chosen: String?, answered: Boolean): ChoiceState = when {
    !answered -> if (option == chosen) ChoiceState.SELECTED else ChoiceState.IDLE
    option == answer -> ChoiceState.CORRECT
    option == chosen -> ChoiceState.WRONG
    else -> ChoiceState.DISABLED
}

/** Les choix, mélangés une fois pour toutes. */
@Composable
private fun shuffled(turn: Any, options: List<String>): List<String> = remember(turn) { options.shuffled(Random(System.nanoTime())) }

/** La taille d'un texte arabe dans une case : une syllabe en très grand, une phrase plus petite. */
private fun sizeFor(options: List<String>): TextUnit = when (options.maxOf { it.length }) {
    in 0..4 -> 50.sp
    in 5..9 -> 38.sp
    in 10..13 -> 32.sp
    else -> 27.sp
}

/** Combien de cases par ligne : trois choix courts tiennent côte à côte, un long texte prend toute la largeur. */
private fun columnsFor(options: List<String>): Int = when {
    options.any { it.length > 13 } -> 1
    options.size == 3 -> if (options.all { it.length <= 5 }) 3 else 1
    else -> 2
}

/** Des cases d'arabe. */
@Composable
private fun ArabicChoices(options: List<String>, answer: String, chosen: String?, answered: Boolean, onChoose: (String) -> Unit) {
    val columns = columnsFor(options)
    val size = sizeFor(options)
    Column(Modifier.widthIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.chunked(columns).forEach { row ->
            EvenRow(12.dp, columns = columns) {
                row.forEach { option ->
                    ChoiceCard(stateOf(option, answer, chosen, answered), onClick = { onChoose(option) }, padding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) { Script(option, size) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- choisir

/** Écouter, puis choisir ce qui est écrit. */
@Composable
private fun ListenContent(screen: ListenScreen, reading: Reading, turn: Any, answering: Answering) {
    PlayOnArrival(turn, reading, screen.sound)
    val options = shuffled(turn, screen.choices)
    var chosen by remember(turn) { mutableStateOf<String?>(null) }
    Lesson(24) {
        Ask(stringResource(R.string.reading_listen))
        BigSpeaker { reading.play(screen.sound) }
        ArabicChoices(options, screen.answer, chosen, answering.answered) {
            chosen = it
            answering.onAnswer(it == screen.answer)
        }
    }
}

/** Le grand haut-parleur d'une question d'écoute. */
@Composable
fun BigSpeaker(modifier: Modifier = Modifier, glyph: Dp = 50.dp, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = CircleShape, color = Brand.Emerald) {
        Box(Modifier.padding(glyph * 0.46f)) { SpeakerGlyph(glyph, body = Color.White, waves = Brand.Gold, description = stringResource(R.string.listen)) }
    }
}

/** La lettre dont parle la question : on l'entend. Son dessin donnerait la réponse, il n'arrive qu'après ; son nom aussi, sauf si [named]. */
@Composable
private fun AskedLetter(letter: Letter, reading: Reading, turn: Any, named: Boolean, answered: Boolean, drawn: Boolean) {
    PlayOnArrival(turn, reading, letter.nameSound, letter.syllables.first())
    Row(verticalAlignment = Alignment.CenterVertically) {
        BigSpeaker(glyph = 38.dp) { reading.playName(letter) }
        AnimatedVisibility(answered && drawn) { Row { Spacer(Modifier.width(22.dp)); Script(letter.ar, 62.sp) } }
        AnimatedVisibility(named || answered) { Row { Spacer(Modifier.width(18.dp)); LetterName(letter) } }
    }
}

/** Voir, puis choisir le son : chaque case se touche pour l'entendre, « Vérifier » valide la dernière touchée. */
@Composable
private fun SeeContent(screen: SeeScreen, reading: Reading, answering: Answering) {
    val options = shuffled(screen.id, screen.sounds)
    var chosen by remember(screen.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(chosen, answering.answered) {
        answering.onReady(chosen?.takeIf { !answering.answered }?.let { picked -> { answering.onAnswer(picked == screen.answer) } })
    }
    Lesson(24) {
        Ask(stringResource(R.string.reading_see))
        Script(screen.ar, if (screen.ar.length > 9) 44.sp else 84.sp)
        Column(Modifier.widthIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val columns = if (options.size == 3) 3 else 2
            options.chunked(columns).forEach { row ->
                EvenRow(12.dp, columns = columns) {
                    row.forEach { option ->
                        val number = options.indexOf(option) + 1
                        ChoiceCard(
                            stateOf(option, screen.answer, chosen, answering.answered),
                            onClick = {
                                chosen = option
                                reading.play(option)
                            },
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                SpeakerGlyph(36.dp, body = Brand.Emerald, waves = AppTheme.colors.gold, description = stringResource(R.string.listen))
                                // Une fois répondu, chaque son montre ce qui l'écrit.
                                Box(Modifier.heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
                                    if (answering.answered) Script(option, if (option.length > 9) 18.sp else 24.sp) else Text("$number", style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Deux sons : pareils ou différents ? */
@Composable
private fun SameContent(screen: SameScreen, reading: Reading, turn: Any, answering: Answering) {
    PlayOnArrival(turn, reading, screen.first, screen.second)
    var chosen by remember(turn) { mutableStateOf<Boolean?>(null) }
    Lesson(24) {
        Ask(stringResource(R.string.reading_same))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            listOf(screen.first, screen.second).forEachIndexed { i, sound ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BigSpeaker { reading.play(sound, take = i) }
                    Box(Modifier.heightIn(min = 76.dp), contentAlignment = Alignment.Center) { if (answering.answered) Script(sound, if (sound.length > 6) 30.sp else 42.sp) }
                }
            }
        }
        EvenRow(12.dp, columns = 2, modifier = Modifier.widthIn(max = 460.dp)) {
            listOf(true, false).forEach { same ->
                ChoiceCard(
                    when {
                        !answering.answered -> ChoiceState.IDLE
                        same == screen.same -> ChoiceState.CORRECT
                        same == chosen -> ChoiceState.WRONG
                        else -> ChoiceState.DISABLED
                    },
                    onClick = {
                        chosen = same
                        answering.onAnswer(same == screen.same)
                    },
                ) { Text(stringResource(if (same) R.string.reading_same_yes else R.string.reading_same_no), style = MaterialTheme.typography.titleLarge) }
            }
        }
    }
}

/** Une question à choix. */
@Composable
private fun AskContent(screen: AskScreen, reading: Reading, turn: Any, answering: Answering) {
    screen.sound?.let { PlayOnArrival(turn, reading, it) }
    val options = shuffled(turn, screen.choices)
    var chosen by remember(turn) { mutableStateOf<String?>(null) }
    val choose = { option: String ->
        chosen = option
        answering.onAnswer(option == screen.answer)
    }
    Lesson(24) {
        Ask(screen.ask)
        screen.letter?.let(reading.course::letter)?.let { AskedLetter(it, reading, turn, named = false, answered = answering.answered, drawn = true) }
        screen.ar?.let { ar ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Script(ar, if (ar.length > 9) 44.sp else 84.sp)
                screen.sound?.let { BigSpeaker { reading.play(it) } }
            }
        }
        if (screen.arabic) {
            ArabicChoices(options, screen.answer, chosen, answering.answered, choose)
        } else {
            Column(Modifier.widthIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                options.forEach { option ->
                    ChoiceCard(stateOf(option, screen.answer, chosen, answering.answered), onClick = { choose(option) }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Prose(option, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
                            Phonetic(screen.ipaOf(option))
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- les jeux qui se corrigent tout seuls

/** Le son et la vibration d'un bon ou d'un mauvais geste. */
@Composable
private fun rememberTouch(): (Boolean) -> Unit {
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    return remember(sounds, haptics) {
        { right ->
            sounds.play(if (right) SoundEffects.Effect.PAIR else SoundEffects.Effect.WRONG)
            if (right) haptics.tick() else haptics.error()
        }
    }
}

/** Toucher toutes les cases demandées. */
@Composable
private fun FindContent(screen: FindScreen, reading: Reading, turn: Any, answering: Answering) {
    val found = remember(screen.id) { mutableStateListOf<Int>() }
    val missed = remember(screen.id) { mutableStateListOf<Int>() }
    val touch = rememberTouch()
    val size = when (screen.cells.maxOf { it.length }) {
        in 0..4 -> 38.sp
        in 5..7 -> 30.sp
        else -> 25.sp
    }
    val columns = if (screen.cells.any { it.length > 7 }) 2 else 3
    Lesson(20) {
        Ask(screen.ask)
        screen.letter?.let(reading.course::letter)?.let { AskedLetter(it, reading, turn, screen.named, answering.answered, drawn = false) }
        // Tout trouvé : plus rien à compter, mais la place reste, pour que la grille ne bouge pas.
        Caption(if (found.size < screen.hits.size) stringResource(R.string.reading_find_left, screen.hits.size - found.size) else "")
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(Modifier.widthIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                screen.cells.indices.chunked(columns).forEach { row ->
                    EvenRow(10.dp, columns = columns) {
                        row.forEach { i ->
                            ChoiceCard(
                                when (i) {
                                    in found -> ChoiceState.CORRECT
                                    in missed -> ChoiceState.WRONG
                                    else -> if (answering.answered) ChoiceState.DISABLED else ChoiceState.IDLE
                                },
                                onClick = {
                                    val right = i in screen.hits
                                    touch(right)
                                    if (right) found += i else missed += i
                                    if (found.size == screen.hits.size) answering.onFinished(missed.size)
                                },
                                padding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                            ) { Script(screen.cells[i], size) }
                        }
                    }
                }
            }
        }
    }
}

/** Écrire le mot entendu : les morceaux s'attachent tout seuls. */
@Composable
private fun BuildContent(screen: BuildScreen, reading: Reading, turn: Any, answering: Answering) {
    PlayOnArrival(turn, reading, screen.word)
    val pieces = remember(turn) { (screen.parts + screen.extra).shuffled(Random(System.nanoTime())) }
    val used = remember(turn) { mutableStateListOf<Int>() }
    val scheme = MaterialTheme.colorScheme
    val written = used.joinToString("") { pieces[it] }
    LaunchedEffect(used.size, answering.answered) {
        answering.onReady(if (used.isNotEmpty() && !answering.answered) ({ answering.onAnswer(used.joinToString("") { pieces[it] } == screen.word) }) else null)
    }
    Lesson(20) {
        Ask(stringResource(R.string.reading_build))
        BigSpeaker { reading.play(screen.word) }
        Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(1.5.dp, scheme.outline), modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
            Row(Modifier.heightIn(min = 104.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { if (written.isEmpty()) Caption(stringResource(R.string.reading_build_hint)) else Script(written, 50.sp) }
                if (used.isNotEmpty() && !answering.answered) {
                    IconButton(onClick = { used.removeAt(used.lastIndex) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.reading_build_undo)) }
                }
            }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pieces.forEachIndexed { i, piece ->
                    TokenChip(onClick = if (answering.answered) null else ({ used += i }), invisible = i in used, padding = PaddingValues(horizontal = 20.dp, vertical = 2.dp)) { Script(piece, 38.sp) }
                }
            }
        }
    }
}

private val ARABIC = Regex("[\u0621-\u064a]")

/** Un nom, puis comme il s'écrit : « fatha, {ar|فَتْحَة} ». */
private val NAME_AND_SCRIPT = Regex("([^{]+), \\{ar\\|([^}]*)\\}")

/** De l'arabe seul s'écrit en grand ; un texte français reste un texte, avec sa phonétique s'il dit comment se lit de l'arabe ; un nom a son écriture dessous. */
@Composable
private fun Mixed(text: String, ipa: String?, big: TextUnit) {
    // Un signe montré seul (« ◌َ ») est tout petit : il s'écrit bien plus grand. Sa ligne, presque vide, ne compte pas : seule compte la place du signe.
    if (text.startsWith('\u25cc')) {
        val place = with(LocalDensity.current) { (big * 1.75f * LocalReadingPrefs.current.arabicScale).toDp() }
        return Box(Modifier.height(place), contentAlignment = Alignment.Center) { Script(text, big * 1.8f, Modifier.wrapContentHeight(unbounded = true)) }
    }
    if (ARABIC.containsMatchIn(text) && "{ar|" !in text) return Script(text, big)
    val (name, script) = remember(text) { NAME_AND_SCRIPT.matchEntire(text)?.destructured?.let { (n, s) -> n to s } ?: (text to null) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Prose(name, style = MaterialTheme.typography.titleMedium)
        script?.let { Script(it, 24.sp) }
        Phonetic(ipa, size = 14.sp)
    }
}

/** Relier deux à deux : à droite ce qu'on cherche, à gauche ses compagnons. */
@Composable
private fun MatchContent(screen: MatchScreen, answering: Answering) {
    val rights = remember(screen.id) { screen.pairs.map { it.right }.shuffled(Random(System.nanoTime())) }
    val ipa = remember(screen.id) { screen.pairs.associate { it.right to it.rightIpa } }
    val solved = remember(screen.id) { mutableStateListOf<String>() }
    var left by remember(screen.id) { mutableStateOf<String?>(null) }
    var right by remember(screen.id) { mutableStateOf<String?>(null) }
    var wrong by remember(screen.id) { mutableStateOf<Pair<String, String>?>(null) }
    var mistakes by remember(screen.id) { mutableIntStateOf(0) }
    val touch = rememberTouch()
    LaunchedEffect(left, right) {
        val l = left ?: return@LaunchedEffect
        val r = right ?: return@LaunchedEffect
        val ok = screen.pairs.any { it.left == l && it.right == r }
        touch(ok)
        if (ok) solved += l else {
            mistakes++
            wrong = l to r
            delay(550)
            wrong = null
        }
        left = null
        right = null
        if (solved.size == screen.pairs.size) answering.onFinished(mistakes)
    }
    val done = { r: String -> screen.pairs.first { it.right == r }.left in solved }
    Lesson(20) {
        Ask(screen.ask)
        Column(Modifier.widthIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            screen.pairs.indices.forEach { i ->
                val r = rights[i]
                val l = screen.pairs[i].left
                EvenRow(12.dp, columns = 2) {
                    ChoiceCard(pairState(done(r), wrong?.second == r, right == r), onClick = { if (wrong == null) right = r }, padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) { Mixed(r, ipa[r], 34.sp) }
                    ChoiceCard(pairState(l in solved, wrong?.first == l, left == l), onClick = { if (wrong == null) left = l }, padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) { Mixed(l, screen.pairs[i].leftIpa, 34.sp) }
                }
            }
        }
    }
}

private fun pairState(solved: Boolean, wrong: Boolean, selected: Boolean) = when {
    solved -> ChoiceState.CORRECT
    wrong -> ChoiceState.WRONG
    selected -> ChoiceState.SELECTED
    else -> ChoiceState.IDLE
}

/** Remettre dans l'ordre, de droite à gauche : une bonne lettre se range, une mauvaise tremble. */
@Composable
private fun OrderContent(screen: OrderScreen, answering: Answering) {
    val pieces = remember(screen.id) {
        generateSequence { screen.items.shuffled(Random(System.nanoTime())) }.first { it != screen.items }
    }
    var placed by remember(screen.id) { mutableIntStateOf(0) }
    var wrong by remember(screen.id) { mutableStateOf<String?>(null) }
    var mistakes by remember(screen.id) { mutableIntStateOf(0) }
    val touch = rememberTouch()
    val scheme = MaterialTheme.colorScheme
    LaunchedEffect(wrong) {
        if (wrong == null) return@LaunchedEffect
        delay(500)
        wrong = null
    }
    Lesson(24) {
        Ask(screen.ask)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(Modifier.widthIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val many = screen.items.size > 6
                FlowRow(horizontalArrangement = Arrangement.spacedBy(if (many) 5.dp else 8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    screen.items.forEachIndexed { i, item ->
                        Box(
                            Modifier.background(if (i < placed) AppTheme.colors.correctContainer else scheme.surfaceVariant, RoundedCornerShape(14.dp)).widthIn(min = if (many) 40.dp else 54.dp).heightIn(min = 72.dp).padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) { if (i < placed) Script(item, if (many) 25.sp else 32.sp) else Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant) }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pieces.forEach { item ->
                        val gone = screen.items.indexOf(item) < placed
                        TokenChip(
                            onClick = {
                                val right = item == screen.items[placed]
                                touch(right)
                                if (right) placed++ else {
                                    mistakes++
                                    wrong = item
                                }
                                if (placed == screen.items.size) answering.onFinished(mistakes)
                            },
                            state = if (wrong == item) ChoiceState.WRONG else ChoiceState.IDLE,
                            invisible = gone,
                            padding = PaddingValues(horizontal = 20.dp, vertical = 2.dp),
                        ) { Script(item, 36.sp) }
                    }
                }
            }
        }
    }
}
