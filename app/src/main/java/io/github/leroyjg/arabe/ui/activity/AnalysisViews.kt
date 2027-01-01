package io.github.leroyjg.arabe.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.content.AnalysisChip
import io.github.leroyjg.arabe.content.AnalysisScreen
import io.github.leroyjg.arabe.engine.PreparedAnalysis
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.text.shrinkToFit
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlinx.coroutines.delay

/**
 * Analyse d'une phrase (`إِعْرَابٌ`, cours Al-Ajroumiya) : la phrase s'affiche mot par mot, le mot analysé est mis en
 * valeur, et la formule du professeur se construit sous la phrase au fil des réponses. Une étape = une question et
 * quelques pastilles ; la correction est immédiate (une seule tentative) puis l'étape suivante apparaît d'elle-même.
 * Quand un mot est fini, sa formule complète est lue, et un bouton « Traduire » en donne le français.
 */
@Composable
fun AnalysisContent(p: PreparedAnalysis, vm: PlayerViewModel, playback: Playback) {
    val screen = p.screen
    val scheme = MaterialTheme.colorScheme
    val sounds = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    val autoPlay = LocalReadingPrefs.current.autoPlay
    val finished = vm.feedback != null
    val step = vm.analysisStep
    val pick = vm.analysisPick
    val pickWrong = pick != null && vm.analysisWrong.getOrNull(step) == true
    // Nombre d'étapes dont la réponse est déjà montrée dans la formule (l'étape en cours comprise, une fois touchée).
    val answered = step + if (pick != null) 1 else 0
    // Première étape de chaque mot, puis fin de la dernière.
    val starts = screen.targets.runningFold(0) { acc, target -> acc + target.steps.size }
    val completedTargets = screen.targets.indices.count { answered >= starts[it + 1] }
    val currentTarget = if (step < p.steps.size) p.steps[step].target else screen.targets.lastIndex

    // La phrase se fait entendre à l'ouverture (si la lecture automatique est activée).
    LaunchedEffect(vm.turn) {
        if (autoPlay) {
            delay(250)
            playback.play(Sound.OfText(screen.sentence))
        }
    }
    // Un mot terminé : sa formule complète est lue.
    LaunchedEffect(vm.turn, completedTargets) {
        if (autoPlay && completedTargets > 0) {
            delay(350)
            playback.play(Sound.OfText(screen.formula(screen.targets[completedTargets - 1])))
        }
    }
    // Une pastille touchée : bruitage, puis, le temps de voir la correction, l'étape suivante.
    LaunchedEffect(pick) {
        if (pick == null) return@LaunchedEffect
        if (pickWrong) {
            sounds.play(SoundEffects.Effect.WRONG)
            haptics.error()
        } else if (step < p.steps.size - 1) {
            sounds.play(SoundEffects.Effect.PAIR)
            haptics.tick()
        }
        delay(if (pickWrong) 1700 else 750)
        vm.advanceAnalysis()
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(screen.instruction, R.string.instruction_analysis, R.string.consigne_ar_analysis, screen.instructionAr)
        ContextView(screen, playback)
        ListenButtons(playback, Sound.OfText(screen.sentence), words = false)
        SentenceWords(screen, answered, starts, currentTarget, finished)
        if (finished) {
            RichText(
                screen.fr,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        screen.targets.forEachIndexed { t, target ->
            if (answered >= starts[t] && (t <= currentTarget || finished)) {
                val revealed = (answered - starts[t]).coerceIn(0, target.steps.size)
                val complete = revealed == target.steps.size
                FormulaCard(
                    screen = screen,
                    t = t,
                    turn = vm.turn,
                    revealed = revealed,
                    wrongFlags = vm.analysisWrong,
                    firstStep = starts[t],
                    pendingLead = if (!complete) target.steps[revealed].lead else null,
                    playback = playback,
                )
            }
        }
        if (!finished && step < p.steps.size) {
            StepQuestion(p, vm, step, pick, pickWrong)
        }
    }
}

/** La phrase, mot par mot : le mot analysé est mis en valeur, ceux déjà analysés passent au vert. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceWords(screen: AnalysisScreen, answered: Int, starts: List<Int>, currentTarget: Int, finished: Boolean) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            screen.words.forEachIndexed { i, word ->
                val t = screen.targets.indexOfFirst { it.word == i }
                val state = when {
                    t < 0 -> ChoiceState.IDLE
                    answered >= starts[t + 1] -> ChoiceState.CORRECT
                    !finished && t == currentTarget -> ChoiceState.SELECTED
                    else -> ChoiceState.IDLE
                }
                TokenChip(onClick = null, state = state) {
                    ArabicText(word, size = 28.sp, keepHarakat = true)
                }
            }
        }
    }
}

/** La formule d'un mot, construite jusqu'à la dernière étape répondue ; une fois finie, elle s'écoute et se traduit. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormulaCard(
    screen: AnalysisScreen,
    t: Int,
    turn: Int,
    revealed: Int,
    wrongFlags: List<Boolean>,
    firstStep: Int,
    pendingLead: String?,
    playback: Playback,
) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val target = screen.targets[t]
    val complete = revealed == target.steps.size
    var translated by remember(turn, t) { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth()
            .background(scheme.surfaceContainerLow, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                ArabicText("${screen.words[target.word]} :", size = 24.sp, fontWeight = FontWeight.Bold, keepHarakat = true)
                for (s in 0 until revealed) {
                    val stepContent = target.steps[s]
                    stepContent.lead?.let {
                        ArabicText(it, size = 22.sp, color = scheme.onSurfaceVariant, keepHarakat = true)
                    }
                    // En vert (en blanc la nuit) quand l'élève a trouvé, en couleur de remarque quand la réponse lui a été montrée.
                    val wrong = wrongFlags.getOrNull(firstStep + s) == true
                    ArabicText(
                        stepContent.choices[stepContent.answer].ar,
                        size = 22.sp,
                        color = if (wrong) colors.remark else colors.text(colors.correct),
                        fontWeight = FontWeight.Bold,
                        keepHarakat = true,
                    )
                }
                if (!complete) {
                    pendingLead?.let { ArabicText(it, size = 22.sp, color = scheme.onSurfaceVariant, keepHarakat = true) }
                    ArabicText("…", size = 22.sp, color = scheme.onSurfaceVariant, keepHarakat = true)
                }
            }
        }
        if (complete) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ListenButtons(playback, Sound.OfText(screen.formula(target)), size = 36.dp, words = false)
                QuietButton(onClick = { translated = !translated }) {
                    Text(stringResource(if (translated) R.string.analysis_hide_translation else R.string.analysis_translate))
                }
            }
            if (translated) {
                RichText(
                    target.fr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** La question de l'étape en cours et ses pastilles, deux par ligne. */
@Composable
private fun StepQuestion(p: PreparedAnalysis, vm: PlayerViewModel, step: Int, pick: Int?, pickWrong: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val entry = p.steps[step]
    val count = entry.step.choices.size
    val correct = p.correctPosition(step)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(R.string.analysis_step_count, step + 1, p.steps.size),
            style = MaterialTheme.typography.labelLarge,
            color = scheme.onSurfaceVariant,
        )
        ChipLabel(entry.step.ask, size = 26.sp, color = AppTheme.colors.accent, bold = true)
        (0 until count).chunked(2).forEach { positions ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                positions.forEach { position ->
                    val state = when {
                        pick == null -> ChoiceState.IDLE
                        position == pick -> if (pickWrong) ChoiceState.WRONG else ChoiceState.CORRECT
                        // Après une erreur, la bonne pastille est montrée.
                        pickWrong && position == correct -> ChoiceState.CORRECT
                        else -> ChoiceState.DISABLED
                    }
                    Box(Modifier.weight(1f)) {
                        ChoiceCard(state = state, onClick = { vm.tapAnalysis(position) }) {
                            ChipLabel(p.chipAt(step, position), size = 22.sp)
                        }
                    }
                }
                if (positions.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Une pastille : l'arabe vocalisé, et le français en petit dessous quand il y en a. */
@Composable
private fun ChipLabel(chip: AnalysisChip, size: TextUnit, color: Color = Color.Unspecified, bold: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ArabicText(
            chip.ar,
            modifier = Modifier.shrinkToFit(),
            size = size,
            color = color,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            keepHarakat = true,
        )
        chip.fr?.let {
            RichText(
                it,
                modifier = Modifier.shrinkToFit(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
