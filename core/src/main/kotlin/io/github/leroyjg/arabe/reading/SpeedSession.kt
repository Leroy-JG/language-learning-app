package io.github.leroyjg.arabe.reading

import kotlin.random.Random

/** Une question telle qu'on la pose cette fois-ci : la bonne réponse et trois autres, à des places tirées au sort. */
class SpeedTurn(val question: SpeedQuestion, val choices: List<SpeedAnswer>) {
    val right: SpeedAnswer get() = question.right
}

/**
 * Une manche en cours : vingt questions, soixante secondes. L'ordre des questions, les trois autres réponses et leur place changent à chaque partie : on apprend
 * les lettres, pas la manche. L'app fait avancer le temps ([tick]) ; une fois parti, il ne s'arrête plus, sauf quand l'app n'est plus à l'écran.
 */
class SpeedSession(private val round: SpeedRound, random: Random) {
    val turns: List<SpeedTurn> = apart(round.questions.shuffled(random)).map { SpeedTurn(it, choices(it, random)) }

    private val marks = mutableListOf<Boolean>()

    /** Les réponses données, dans l'ordre : juste ou non. */
    val answers: List<Boolean> get() = marks

    /** Le temps écoulé, en millisecondes. */
    var elapsed = 0L
        private set

    val remaining: Long get() = LIMIT_MS - elapsed
    val timeUp: Boolean get() = elapsed >= LIMIT_MS
    val finished: Boolean get() = timeUp || marks.size == turns.size

    /** La question posée ; nulle quand la manche est finie. */
    val current: SpeedTurn? get() = if (finished) null else turns[marks.size]

    val score: Int get() = marks.count { it }

    /** La manche est-elle validée ([SpeedGame.toPass]) ? */
    val passed: Boolean get() = score >= round.game.toPass

    /** Combien de bonnes réponses d'affilée, jusqu'à la dernière. */
    val streak: Int get() = marks.takeLastWhile { it }.size

    /** La plus longue suite de bonnes réponses de la manche. */
    val bestStreak: Int get() = marks.runningFold(0) { run, right -> if (right) run + 1 else 0 }.max()

    /** Les questions manquées, dans l'ordre : à réentendre à la fin. */
    val missed: List<SpeedQuestion> get() = marks.indices.filter { !marks[it] }.map { turns[it].question }

    /** Le temps passe. Un trop grand saut (l'app revient à l'écran) ne compte presque pas. */
    fun tick(ms: Long) {
        if (!finished) elapsed = (elapsed + ms.coerceIn(0, MAX_STEP_MS)).coerceAtMost(LIMIT_MS)
    }

    /** Répond à la question posée ; rend vrai si c'est juste, et null s'il n'y a plus rien à quoi répondre. */
    fun answer(choice: SpeedAnswer): Boolean? {
        val turn = current ?: return null
        return (choice == turn.right).also { marks += it }
    }

    companion object {
        const val LIMIT_MS = 60_000L
        const val QUESTIONS = 20
        const val CHOICES = 4
        private const val MAX_STEP_MS = 100L

        /** L'une des deux réponses les plus trompeuses, toujours ; les deux autres au hasard. */
        private fun choices(question: SpeedQuestion, random: Random): List<SpeedAnswer> {
            val closest = question.others.take(2).random(random)
            return (listOf(question.right, closest) + (question.others - closest).shuffled(random).take(CHOICES - 2)).shuffled(random)
        }

        /** La même lettre deux fois de suite donnerait la réponse : on l'éloigne, tant qu'une autre question peut prendre sa place. */
        private fun apart(questions: List<SpeedQuestion>): List<SpeedQuestion> {
            val left = questions.toMutableList()
            val out = mutableListOf<SpeedQuestion>()
            while (left.isNotEmpty()) {
                val before = out.lastOrNull()?.let(::letter)
                val counts = left.groupingBy(::letter).eachCount()
                // Une lettre qui prendrait plus de la moitié de ce qui reste doit passer maintenant, sinon ses questions finiraient côte à côte.
                val urgent = left.firstOrNull { letter(it) != before && counts.getValue(letter(it)) * 2 > left.size }
                out += (urgent ?: left.firstOrNull { letter(it) != before } ?: left.first()).also { left -= it }
            }
            return out
        }

        /** La lettre d'une question : la première de ce qu'elle montre. */
        private fun letter(question: SpeedQuestion): String =
            ReadingScript.needs(question.right.ar ?: question.right.sound.orEmpty()).firstOrNull().orEmpty()
    }
}
