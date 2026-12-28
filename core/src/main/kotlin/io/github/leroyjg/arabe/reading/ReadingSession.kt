package io.github.leroyjg.arabe.reading

/** Le déroulé d'une leçon : les écrans dans l'ordre, puis ceux qu'on a ratés, une seule fois chacun. */
class ReadingSession(private val screens: List<ReadingScreen>) {
    private val queue = screens.toMutableList()
    private val missed = linkedSetOf<String>()
    private val retried = mutableSetOf<String>()

    var index = 0
        private set

    val current: ReadingScreen? get() = queue.getOrNull(index)
    val isRetry: Boolean get() = current?.id in retried
    val finished: Boolean get() = index >= queue.size
    val progress: Float get() = if (queue.isEmpty()) 1f else index.toFloat() / queue.size

    val exerciseCount: Int = screens.count { it is ReadingExercise }
    val firstTryCorrect: Int get() = exerciseCount - missed.size

    /** Part de bonnes réponses du premier coup ; 1 pour une leçon sans question. */
    val score: Double get() = if (exerciseCount == 0) 1.0 else firstTryCorrect.toDouble() / exerciseCount

    /** Une réponse à l'écran en cours : raté, il reviendra une fois, à la fin. */
    fun answered(correct: Boolean) {
        val screen = current as? ReadingExercise ?: return
        if (correct || screen.id in retried) return
        missed += screen.id
        retried += screen.id
        queue += screen
    }

    fun next() {
        if (!finished) index++
    }
}
