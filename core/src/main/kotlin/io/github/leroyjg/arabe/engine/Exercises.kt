package io.github.leroyjg.arabe.engine

import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.AnalysisScreen
import io.github.leroyjg.arabe.content.AnalysisStep
import io.github.leroyjg.arabe.content.AnalysisTarget
import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.BuildScreen
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.CourseIndex
import io.github.leroyjg.arabe.content.FillGapScreen
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.content.MatchScreen
import io.github.leroyjg.arabe.content.McqScreen
import io.github.leroyjg.arabe.content.Meanings
import io.github.leroyjg.arabe.content.MemoryMode
import io.github.leroyjg.arabe.content.MemoryScreen
import io.github.leroyjg.arabe.content.MultiScreen
import io.github.leroyjg.arabe.content.OrderScreen
import io.github.leroyjg.arabe.content.QuestionScreen
import io.github.leroyjg.arabe.content.SortCard
import io.github.leroyjg.arabe.content.SortScreen
import io.github.leroyjg.arabe.content.SpotScreen
import io.github.leroyjg.arabe.content.TrueFalseScreen
import io.github.leroyjg.arabe.content.FillTableScreen
import io.github.leroyjg.arabe.content.TypingAsk
import io.github.leroyjg.arabe.content.TypingScreen
import kotlin.random.Random

/** Exercice prêt à afficher : choix tirés et mélangés une fois pour toutes, et sa correction. */
sealed interface PreparedExercise

class PreparedMcq(val screen: McqScreen, val target: Item, val choices: List<Item>) : PreparedExercise {
    val correctIndex: Int = choices.indexOf(target)
    fun check(choice: Int): Boolean = choice == correctIndex
}

class PreparedMatch(val screen: MatchScreen, val left: List<Item>, val right: List<Item>) : PreparedExercise {
    fun isPair(leftItem: Item, rightItem: Item): Boolean = leftItem.id == rightItem.id
}

class PreparedFillGap(val screen: FillGapScreen, val parts: List<SentencePart>, val options: List<String>) : PreparedExercise {
    sealed interface SentencePart {
        data class Text(val text: String) : SentencePart
        data class Gap(val index: Int) : SentencePart
    }

    val gapCount: Int get() = screen.gaps.size
    val fullSentence: String get() = Audio.fillGapSentence(screen)

    /** [filled] : l'option placée dans chaque trou (null = trou vide). */
    fun check(filled: List<String?>): Boolean =
        filled.size == gapCount && filled.withIndex().all { (i, s) -> s != null && s in screen.gaps[i].answers }
}

class PreparedOrder(val screen: OrderScreen, val tokens: List<String>) : PreparedExercise {
    val fullSentence: String get() = Audio.orderSentence(screen)
    fun check(sequence: List<String>): Boolean = screen.answers.any { it == sequence }
}

/**
 * [others] : d'autres mots justes, qui ont la même traduction que celui qu'on demande (voir [Meanings]). Ils sont acceptés
 * avec une remarque ; la correction montre quand même le mot demandé, puisque c'est lui qu'on apprend.
 */
class PreparedTyping(
    val screen: TypingScreen,
    val answers: List<String>,
    val translation: String,
    val others: List<String> = emptyList(),
) : PreparedExercise {
    fun check(input: String): AnswerMatcher.Result {
        val result = AnswerMatcher.check(input, answers, strictHarakat = screen.harakat)
        if (result.accepted || others.isEmpty()) return result
        val other = AnswerMatcher.check(input, others, strictHarakat = screen.harakat)
        if (!other.accepted) return result
        return AnswerMatcher.Result(
            AnswerMatcher.Verdict.CORRECT_WITH_REMARK,
            answers.first(),
            other.remarks + AnswerMatcher.Remark.OTHER_WORD,
        )
    }
}

/**
 * Tableau à remplir : les cases à écrire sont numérotées dans l'ordre de lecture (ligne par ligne, de la première
 * colonne à la dernière). Un écran est juste seulement si toutes les cases le sont.
 */
class PreparedTable(val screen: FillTableScreen) : PreparedExercise {
    class Writable(val row: Int, val column: Int, val answers: List<String>)

    val writable: List<Writable> = screen.rows.flatMapIndexed { r, row ->
        row.cells.mapIndexedNotNull { c, cell -> cell.answers?.let { Writable(r, c, it) } }
    }

    /** Indice (dans [writable]) de la case à écrire placée en [row], [column], ou null si elle est donnée. */
    fun writableIndex(row: Int, column: Int): Int? = writable.indexOfFirst { it.row == row && it.column == column }.takeIf { it >= 0 }

    /** Correction case par case : [inputs] a une saisie par case à écrire. */
    fun check(inputs: List<String>): List<AnswerMatcher.Result> =
        writable.mapIndexed { i, w -> AnswerMatcher.check(inputs.getOrElse(i) { "" }, w.answers, strictHarakat = screen.harakat) }

    /** Le verdict de l'écran entier : faux dès qu'une case est fausse, avec remarque si une case en a une. */
    fun verdict(results: List<AnswerMatcher.Result>): AnswerMatcher.Verdict = when {
        results.any { it.verdict == AnswerMatcher.Verdict.WRONG } -> AnswerMatcher.Verdict.WRONG
        results.any { it.verdict == AnswerMatcher.Verdict.CORRECT_WITH_REMARK } -> AnswerMatcher.Verdict.CORRECT_WITH_REMARK
        else -> AnswerMatcher.Verdict.CORRECT
    }
}

/**
 * Analyse d'une phrase : les étapes de tous les mots, mises à la suite (mot après mot, étape après étape), chacune avec
 * l'ordre dans lequel ses pastilles s'affichent. Une étape se corrige aussitôt, en une seule tentative.
 */
class PreparedAnalysis(val screen: AnalysisScreen, val orders: List<List<Int>>) : PreparedExercise {
    class Entry(val target: Int, val stepInTarget: Int, val step: AnalysisStep)

    /** Toutes les étapes, dans l'ordre où l'élève les rencontre. */
    val steps: List<Entry> = screen.targets.flatMapIndexed { t, target -> target.steps.mapIndexed { s, step -> Entry(t, s, step) } }

    /** Position affichée du bon choix de l'étape [stepIndex]. */
    fun correctPosition(stepIndex: Int): Int = orders[stepIndex].indexOf(steps[stepIndex].step.answer)

    /** La pastille affichée à la position [position] de l'étape [stepIndex]. */
    fun chipAt(stepIndex: Int, position: Int) = steps[stepIndex].step.choices[orders[stepIndex][position]]

    fun check(stepIndex: Int, position: Int): Boolean = orders[stepIndex].getOrNull(position) == steps[stepIndex].step.answer

    fun target(stepIndex: Int): AnalysisTarget = screen.targets[steps[stepIndex].target]

    /** Le mot de la phrase analysé à l'étape [stepIndex]. */
    fun wordIndex(stepIndex: Int): Int = target(stepIndex).word
}

class PreparedTrueFalse(val screen: TrueFalseScreen) : PreparedExercise {
    fun check(answer: Boolean): Boolean = answer == screen.answer
}

class PreparedQuestion(val screen: QuestionScreen, val order: List<Int>) : PreparedExercise {
    /** Position affichée du bon choix. */
    val correctPosition: Int = order.indexOf(screen.answer)
    fun check(position: Int): Boolean = order.getOrNull(position) == screen.answer
}

/** Question à réponses multiples : [order] donne l'index du fichier affiché à chaque position. */
class PreparedMulti(val screen: MultiScreen, val order: List<Int>) : PreparedExercise {
    /** Positions affichées des bonnes réponses. */
    val correctPositions: Set<Int> = order.indices.filter { order[it] in screen.answers }.toSet()
    fun check(selected: Collection<Int>): Boolean = selected.toSet() == correctPositions
}

/** Cartes à ranger, dans un ordre mélangé ; l'élément éventuel de chaque carte. */
class PreparedSort(val screen: SortScreen, val cards: List<SortCard>, val items: List<Item?>) : PreparedExercise {
    fun check(card: Int, category: Int): Boolean = cards[card].category == category
}

class PreparedSpot(val screen: SpotScreen) : PreparedExercise {
    val sentence: String get() = Audio.spotSentence(screen)
    fun check(selected: Collection<Int>): Boolean = selected.toSet() == screen.answers.toSet()
}

/** [tiles] : les lettres du mot et les lettres en plus, mélangées. */
class PreparedBuild(val screen: BuildScreen, val target: Item, val tiles: List<String>) : PreparedExercise {
    /** Lettres du mot, sans harakat, dans l'ordre. */
    val letters: String = screen.parts?.joinToString("") ?: Audio.buildLetters(target.ar)

    /** [picked] : indices des étiquettes touchées, dans l'ordre. */
    fun check(picked: List<Int>): Boolean = picked.joinToString("") { tiles[it] } == letters
}

/** Une carte du jeu de mémoire : l'élément et la face montrée une fois retournée. */
data class MemoryCard(val item: Item, val face: MemoryFace)

enum class MemoryFace { ARABIC, FRENCH, ICON }

class PreparedMemory(val screen: MemoryScreen, val cards: List<MemoryCard>) : PreparedExercise {
    val pairCount: Int get() = cards.size / 2
    fun isPair(a: Int, b: Int): Boolean = a != b && cards[a].item.id == cards[b].item.id
}

/** Prépare les exercices : distracteurs, mélange des choix, découpage des phrases à trous. */
class ExerciseFactory(
    private val course: Course,
    private val index: CourseIndex,
    private val random: Random = Random.Default,
    /** Éléments fabriqués pour la séance (formes conjuguées), qui ne sont pas dans le cours. */
    private val extra: Map<String, Item> = emptyMap(),
) {
    private fun item(id: String): Item? = extra[id] ?: course.item(id)

    fun mcq(screen: McqScreen): PreparedMcq {
        val target = item(screen.item) ?: error("élément inconnu ${screen.item}")
        val distractors = screen.distractors?.mapNotNull { item(it) } ?: automaticDistractors(target, screen.id)
        return PreparedMcq(screen, target, (distractors + target).shuffled(random))
    }

    /** Deux distracteurs, pris d'abord dans la même activité, puis le chapitre, puis le niveau. */
    private fun automaticDistractors(target: Item, screenId: String, count: Int = 2): List<Item> {
        val picked = mutableListOf<Item>()
        for (tier in index.distractorTiers(target, screenId)) {
            if (picked.size >= count) break
            picked += tier.shuffled(random).take(count - picked.size)
        }
        return picked
    }

    fun match(screen: MatchScreen): PreparedMatch {
        val items = screen.items.mapNotNull { item(it) }
        val left = items.shuffled(random)
        var right = items.shuffled(random)
        // Évite que les deux colonnes soient alignées (associations trop évidentes).
        repeat(5) { if (right == left) right = items.shuffled(random) }
        return PreparedMatch(screen, left, right)
    }

    fun fillGap(screen: FillGapScreen): PreparedFillGap {
        val parts = mutableListOf<PreparedFillGap.SentencePart>()
        var last = 0
        for (m in Regex("\\{(\\d+)\\}").findAll(screen.sentence)) {
            if (m.range.first > last) parts += PreparedFillGap.SentencePart.Text(screen.sentence.substring(last, m.range.first))
            parts += PreparedFillGap.SentencePart.Gap(m.groupValues[1].toInt())
            last = m.range.last + 1
        }
        if (last < screen.sentence.length) parts += PreparedFillGap.SentencePart.Text(screen.sentence.substring(last))
        return PreparedFillGap(screen, parts, screen.options.shuffled(random))
    }

    fun order(screen: OrderScreen): PreparedOrder {
        val tokens = screen.answers.first() + screen.distractors.orEmpty()
        var shuffled = tokens.shuffled(random)
        repeat(5) { if (screen.answers.any { it == shuffled.take(it.size) }) shuffled = tokens.shuffled(random) }
        return PreparedOrder(screen, shuffled)
    }

    fun typing(screen: TypingScreen): PreparedTyping {
        val item = screen.item?.let { course.item(it) }
        val answers = item?.let { listOf(it.ar) } ?: screen.answers.orEmpty()
        val translation = item?.fr ?: screen.fr.orEmpty()
        // Seulement quand on part de la traduction : dans une dictée, un seul mot est juste, celui qu'on entend.
        val others = if (item != null && screen.ask == TypingAsk.FR) course.meanings.alsoRight(item) else emptyList()
        return PreparedTyping(screen, answers, translation, others)
    }

    fun table(screen: FillTableScreen) = PreparedTable(screen)

    fun analysis(screen: AnalysisScreen): PreparedAnalysis = PreparedAnalysis(
        screen,
        screen.targets.flatMap { t -> t.steps }.map { step ->
            val indices = step.choices.indices.toList()
            if (screen.shuffle) indices.shuffled(random) else indices
        },
    )

    fun trueFalse(screen: TrueFalseScreen) = PreparedTrueFalse(screen)

    fun sort(screen: SortScreen): PreparedSort {
        val cards = screen.cards.shuffled(random)
        return PreparedSort(screen, cards, cards.map { c -> c.item?.let { item(it) } })
    }

    fun spot(screen: SpotScreen) = PreparedSpot(screen)

    fun build(screen: BuildScreen): PreparedBuild {
        val target = item(screen.item) ?: error("élément inconnu ${screen.item}")
        val pieces = screen.parts ?: Audio.buildLetters(target.ar).map { it.toString() }
        val tiles = pieces + screen.extra
        var shuffled = tiles.shuffled(random)
        // Évite de proposer les lettres déjà dans l'ordre.
        repeat(5) { if (shuffled.joinToString("").startsWith(pieces.joinToString(""))) shuffled = tiles.shuffled(random) }
        return PreparedBuild(screen, target, shuffled)
    }

    fun memory(screen: MemoryScreen): PreparedMemory {
        val items = screen.items.mapNotNull { item(it) }
        val other = if (screen.mode == MemoryMode.ICON_AR) MemoryFace.ICON else MemoryFace.FRENCH
        val cards = items.flatMap { listOf(MemoryCard(it, MemoryFace.ARABIC), MemoryCard(it, other)) }
        return PreparedMemory(screen, cards.shuffled(random))
    }

    fun multi(screen: MultiScreen): PreparedMulti {
        val indices = screen.choices.indices.toList()
        return PreparedMulti(screen, if (screen.shuffle) indices.shuffled(random) else indices)
    }

    fun question(screen: QuestionScreen): PreparedQuestion {
        val indices = screen.choices.indices.toList()
        return PreparedQuestion(screen, if (screen.shuffle) indices.shuffled(random) else indices)
    }
}
