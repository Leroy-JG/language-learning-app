package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.GradedKey
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewScheduler
import kotlin.random.Random

/** Où en est une carte : plus on la connaît, moins on est aidé. */
enum class ReadingStage { NEW, LEARNING, KNOWN }

/** Une question de Réviser les lettres. */
sealed interface ReadingQuestion {
    val card: ReadingCard
    val stage: ReadingStage
}

/** Voir [ar], dire son son à voix haute, puis retourner la carte et se juger. */
data class SayQuestion(override val card: ReadingCard, override val stage: ReadingStage, val ar: String) : ReadingQuestion {
    /** Le schéma de la bouche ne se propose qu'aux cartes nouvelles, derrière un bouton : il dit la moitié de la réponse. */
    val hint: Boolean get() = stage == ReadingStage.NEW && card.letter?.mouth != null
}

/** Entendre [sounds] à la suite (« wa », puis « ouou »), puis choisir ce qui l'écrit. La bonne réponse est [answer]. */
data class PickQuestion(
    override val card: ReadingCard,
    override val stage: ReadingStage,
    val sounds: List<String>,
    val answer: String,
    val choices: List<String>,
    /** « Dans un mot » : un mot court qui commence par la lettre, joué seulement si on le demande, écrit seulement après. */
    val word: String? = null,
) : ReadingQuestion

/** Entendre, puis tracer la lettre de mémoire sous la forme demandée : seule, au début, au milieu ou à la fin d'un mot. */
data class DrawQuestion(
    override val card: ReadingCard,
    override val stage: ReadingStage,
    val sounds: List<String>,
    val form: LetterForm,
    val word: String? = null,
) : ReadingQuestion

/** Le nom de la lettre est-il encore donné ? Il disparaît à la dernière étape, sauf pour celles qui n'ont pas de son à elles. */
fun ReadingQuestion.showsName(): Boolean = stage != ReadingStage.KNOWN || card.letter?.keepsName == true

/** Compose les séances de Réviser les lettres : courtes, et jamais deux cartes d'une même lettre le même jour. */
class ReadingPlanner(private val course: ReadingCourse, private val scheduler: ReviewScheduler) {
    private val deck = course.deck

    /** Les cartes de lettres parmi toute la mémoire de l'app. */
    fun cards(all: List<ReviewCard>): List<ReviewCard> = all.filter { it.kind == CardKind.READING && deck.card(it.key) != null }

    /** Les cartes d'une leçon terminée, pas encore en mémoire : elles reviennent dès le lendemain. */
    fun unlockedBy(lesson: ReadingLesson, known: Set<String>): List<GradedKey> =
        lesson.cards.filter { it !in known && deck.card(it) != null }.map { GradedKey(it, CardKind.READING, Grade.HARD) }

    /** Les cartes à revoir : une par lettre ou signe, les plus fragiles d'abord. */
    fun due(all: List<ReviewCard>, today: Long): List<ReviewCard> {
        val cards = cards(all)
        val seenToday = cards.filter { it.reps > 1 && it.lastReviewDay == today }.map { family(it) }.toSet()
        return cards.filter { scheduler.isDue(it, today) && family(it) !in seenToday }
            .sortedWith(compareBy({ scheduler.retrievability(it, today) }, { it.key }))
            .distinctBy { family(it) }
    }

    /** Ce qu'il reste à faire aujourd'hui : cinq minutes en tout, même après une longue absence. Le reste attend demain. */
    fun forToday(all: List<ReviewCard>, today: Long): List<ReviewCard> {
        val done = cards(all).count { it.reps > 1 && it.lastReviewDay == today }
        return due(all, today).take((DAILY_CARDS - done).coerceAtLeast(0))
    }

    private fun family(card: ReviewCard): String = deck.card(card.key)!!.family

    fun stage(card: ReviewCard): ReadingStage = when {
        card.lastGrade == Grade.AGAIN || card.memory.stability < LEARNING_FROM -> ReadingStage.NEW
        card.memory.stability < KNOWN_FROM -> ReadingStage.LEARNING
        else -> ReadingStage.KNOWN
    }

    /**
     * La séance du jour, ou une séance de plus si celle du jour est faite. [completed] : les leçons faites, pour ne montrer que des
     * lettres vues.
     */
    fun session(all: List<ReviewCard>, completed: Set<String>, today: Long, random: Random): List<ReadingQuestion> {
        val known = Known(completed)
        val cards = forToday(all, today).ifEmpty { due(all, today).take(DAILY_CARDS) }
        return cards.mapNotNull { question(it, known, random) }.shuffled(random)
    }

    /** Durée prévue de la séance du jour, en minutes (au moins une). */
    fun minutes(questions: Int): Int = ((questions * AVERAGE_SECONDS + 59) / 60).coerceAtLeast(1)

    /** Ce que l'élève connaît déjà : seules ces lettres et ces signes peuvent servir de choix. */
    private inner class Known(completed: Set<String>) {
        private val lessons = course.lessons.filter { it.id in completed }
        private val ids = lessons.flatMap { it.introduces }.toSet()
        private val cards = lessons.flatMap { it.cards }.toSet()
        val letters: List<Letter> = course.letters.filter { it.id in ids }

        /** Les formes déjà vues de cette lettre : sa forme seule, au moins. */
        fun forms(letter: Letter): List<LetterForm> = letter.forms.filter { "${ReadingDeck.SEE}${letter.id}.${it.id}" in cards }.ifEmpty { letter.forms.take(1) }

        /** La même place dans le mot, si l'élève a vu [letter] sous cette forme ; sinon sa forme seule. */
        fun like(letter: Letter, form: LetterForm): String = (forms(letter).firstOrNull { it.id == form.id } ?: letter.forms.first()).show

        /** Peut-on montrer [ar] ? Toutes ses lettres et tous ses signes ont été vus. */
        fun canRead(ar: String): Boolean = ids.containsAll(ReadingScript.needs(ar))
    }

    private fun question(memory: ReviewCard, known: Known, random: Random): ReadingQuestion? {
        val card = deck.card(memory.key) ?: return null
        val stage = stage(memory)
        return when (card.side) {
            CardSide.SEE -> SayQuestion(card, stage, card.form?.show ?: sample(card.sign!!, memory, known)?.ar ?: return null)
            CardSide.HEAR -> if (card.sign != null) hearSign(card, card.sign, memory, stage, known) else hearLetter(card, card.letter!!, memory, stage, known, random)
        }
    }

    /** Un exemple du signe, différent à chaque passage. */
    private fun sample(sign: Sign, memory: ReviewCard, known: Known): SignSample? {
        val readable = sign.samples.filter { known.canRead(it.ar) }.ifEmpty { return null }
        return readable[memory.reps % readable.size]
    }

    private fun hearSign(card: ReadingCard, sign: Sign, memory: ReviewCard, stage: ReadingStage, known: Known): ReadingQuestion? {
        val sample = sample(sign, memory, known) ?: return null
        val others = sample.others.filter { known.canRead(it) }.take(if (stage == ReadingStage.NEW && memory.reps <= 1) 1 else 3)
        // Après la toute première leçon, aucun autre signe à lui opposer : on le montre, à l'élève de le dire.
        if (others.isEmpty()) return SayQuestion(card, stage, sample.ar)
        return PickQuestion(card, stage, sounds = listOf(sample.ar), answer = sample.ar, choices = listOf(sample.ar) + others)
    }

    private fun hearLetter(card: ReadingCard, letter: Letter, memory: ReviewCard, stage: ReadingStage, known: Known, random: Random): ReadingQuestion {
        val word = if (stage == ReadingStage.KNOWN && !letter.keepsName) letter.words.takeIf { it.isNotEmpty() }?.let { it[memory.reps % it.size] } else null
        // En cours : on trace. Bien sue : une fois sur deux, on choisit parmi les sons proches.
        // Une seule lettre vue : rien parmi quoi choisir, on la trace aussi.
        val rivals = distractors(letter, stage, known, random)
        val draw = stage == ReadingStage.LEARNING || (stage == ReadingStage.KNOWN && memory.reps % 2 == 0) || rivals.isEmpty()
        val forms = known.forms(letter)
        if (draw) {
            // Une autre forme à chaque passage : une lettre se connaît sous toutes ses formes.
            val form = forms[memory.reps % forms.size]
            return DrawQuestion(card, stage, letter.soundsOf(form, memory.reps), form, word)
        }
        val count = if (stage == ReadingStage.NEW && memory.reps <= 1) 1 else 3
        val others = rivals.take(count)
        val form = if (stage == ReadingStage.NEW && memory.reps <= 1) letter.forms.first() else forms[random.nextInt(forms.size)]
        return PickQuestion(card, stage, letter.soundsOf(form, memory.reps), answer = form.show, choices = listOf(form.show) + others.map { known.like(it, form) }, word = word)
    }

    /**
     * Les autres choix, les plus trompeurs d'abord. Quand le schéma de la bouche est affiché, ce sont surtout des lettres qui en ont un :
     * il doit aider à trouver le son, pas à éliminer.
     */
    private fun distractors(letter: Letter, stage: ReadingStage, known: Known, random: Random): List<Letter> {
        val others = known.letters.filter { it.id != letter.id && !sameSound(it, letter) }
        val near = letter.near.mapNotNull { id -> others.firstOrNull { it.id == id } }
        val look = letter.look.mapNotNull { id -> others.firstOrNull { it.id == id } }
        val rest = others.filter { it !in near && it !in look && it.id !in ReadingCourse.EXTRA_LETTERS }.shuffled(random)
        val ordered = when {
            stage == ReadingStage.KNOWN -> near + look + rest
            letter.mouth != null -> near + rest.filter { it.mouth != null } + look + rest
            else -> look + near + rest
        }
        return ordered.distinctBy { it.id }
    }

    /** `ى` se dit comme `ا`, et `ة` comme `ت` : à l'oreille seule, on ne peut pas les opposer. */
    private fun sameSound(a: Letter, b: Letter): Boolean = SAME_SOUND.any { a.id in it && b.id in it }

    /** La maîtrise d'une lettre : celle de sa carte la moins sûre, parmi celles qu'elle a déjà ; nulle si elle n'en a aucune. */
    fun mastery(letterId: String, all: List<ReviewCard>, today: Long): Mastery? =
        cards(all).filter { deck.card(it.key)?.letter?.id == letterId }.minOfOrNull { scheduler.mastery(it, today) }

    /** Les lettres de l'alphabet dont la jauge est pleine ([mastery]), parmi les 28. */
    fun strongLetters(all: List<ReviewCard>, today: Long): Set<String> {
        val mine = cards(all)
        return course.alphabet.filter { mastery(it.id, mine, today) == Mastery.STRONG }.map { it.id }.toSet()
    }

    companion object {
        /** Stabilité (en jours) à partir de laquelle on trace au lieu de choisir, puis à partir de laquelle le nom disparaît. */
        const val LEARNING_FROM = 3.0
        const val KNOWN_FROM = 10.0
        /** Cinq minutes, à douze secondes la carte. */
        const val DAILY_CARDS = 25
        private const val AVERAGE_SECONDS = 12
        private val SAME_SOUND = listOf(setOf("alif", "maqsura"), setOf("ta", "tamarbuta"))
    }
}
