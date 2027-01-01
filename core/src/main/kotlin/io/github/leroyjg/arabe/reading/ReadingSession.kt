package io.github.leroyjg.arabe.reading

/** Le déroulé d'une leçon : les écrans dans l'ordre, puis ceux qu'on a ratés, une seule fois chacun. */
class ReadingSession(private val screens: List<ReadingScreen>) {
    private val queue = screens.toMutableList()
    private val missed = linkedSetOf<String>()
    private var streak = 0

    /** Le plus de bonnes réponses d'affilée, du premier coup. */
    var bestStreak = 0
        private set

    var index = 0
        private set

    val current: ReadingScreen? get() = queue.getOrNull(index)

    /** Un écran raté, revenu après tous les autres. */
    val isRetry: Boolean get() = index >= screens.size && !finished
    val finished: Boolean get() = index >= queue.size
    val progress: Float get() = if (queue.isEmpty()) 1f else index.toFloat() / queue.size

    val exerciseCount: Int = screens.count { it.graded }
    val firstTryCorrect: Int get() = exerciseCount - missed.size

    /** Part de bonnes réponses du premier coup ; 1 pour une leçon sans question. */
    val score: Double get() = if (exerciseCount == 0) 1.0 else firstTryCorrect.toDouble() / exerciseCount

    /** Une réponse à l'écran en cours : raté, il reviendra une fois, à la fin. [again] : ce qui reviendra, s'il ne faut en refaire qu'une partie. */
    fun answered(correct: Boolean, again: ReadingScreen? = null) {
        val screen = current?.takeIf { it.graded } ?: return
        if (isRetry) return
        streak = if (correct) streak + 1 else 0
        bestStreak = maxOf(bestStreak, streak)
        if (correct) return
        missed += screen.id
        queue += again ?: screen
    }

    fun next() {
        if (!finished) index++
    }
}

/** Durée prévue d'une leçon, en minutes : ce qu'un débutant met sur chaque sorte d'écran ; une manche dure une minute. */
fun ReadingLesson.minutes(): Int = ((screens.sumOf(::seconds) + 59) / 60).coerceAtLeast(1)

private fun seconds(screen: ReadingScreen): Int = when (screen) {
    is NoteScreen -> 15
    is LetterScreen -> 20
    is MouthScreen -> 35
    is FormsScreen -> 25
    is TraceScreen -> (if (screen.memory) 12 else 18) * screen.forms.size
    is WriteScreen -> 6 * screen.times
    is WordScreen -> 30
    is ReadScreen -> 9 * screen.items.size
    is FindScreen, is BuildScreen, is MatchScreen, is OrderScreen -> 20
    is ListenScreen, is SeeScreen, is SameScreen, is AskScreen -> 12
}
