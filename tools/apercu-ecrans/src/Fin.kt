package lab

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import io.github.leroyjg.arabe.content.*
import io.github.leroyjg.arabe.engine.*
import io.github.leroyjg.arabe.ui.activity.*

fun answerRight(vm: PlayerViewModel) {
    when (val p = vm.prepared) {
        is PreparedMcq -> vm.choice = p.correctIndex
        is PreparedQuestion -> vm.choice = p.correctPosition
        is PreparedMulti -> p.correctPositions.forEach { vm.toggleMulti(it) }
        is PreparedTyping -> vm.typed = p.answers.first()
        is PreparedTable -> p.writable.forEachIndexed { i, w -> vm.tableInputs[i] = w.answers.first() }
        is PreparedTrueFalse -> vm.trueFalseChoice = p.screen.answer
        is PreparedFillGap -> p.screen.gaps.forEachIndexed { i, g -> vm.gapFill[i] = p.options.first { it in g.answers } }
        is PreparedOrder -> { val rest = p.tokens.indices.toMutableList(); p.screen.answers.first().forEach { t -> val k = rest.first { p.tokens[it] == t }; rest.remove(k); vm.orderPicked.add(k) } }
        is PreparedSpot -> p.screen.answers.forEach { if (it !in vm.spotSelected) vm.spotSelected.add(it) }
        is PreparedMatch, is PreparedSort, is PreparedMemory, is PreparedAnalysis -> { rightGame(vm); return }
        is PreparedBuild -> { rightBuild(vm, p) }
        null -> return
    }
    vm.check()
}

fun rightGame(vm: PlayerViewModel) {
    when (val p = vm.prepared) {
        is PreparedMatch -> p.left.indices.forEach { l -> vm.tapMatch(l, null); vm.tapMatch(null, p.right.indexOfFirst { it.id == p.left[l].id }) }
        is PreparedSort -> p.cards.indices.forEach { c -> vm.tapSort(p.screen.categories.indices.first { p.check(c, it) }) }
        is PreparedMemory -> { val seen = mutableSetOf<String>(); p.cards.indices.forEach { i -> val id = p.cards[i].item.id; if (seen.add(id)) { vm.tapMemory(i); vm.tapMemory(p.cards.indices.last { p.cards[it].item.id == id }) } } }
        is PreparedAnalysis -> p.steps.indices.forEach { s -> vm.tapAnalysis(p.correctPosition(s)); vm.advanceAnalysis() }
        else -> {}
    }
}

fun rightBuild(vm: PlayerViewModel, p: PreparedBuild) {
    fun rec(pick: List<Int>, made: String): List<Int>? {
        if (made == p.letters) return pick
        for (i in p.tiles.indices) if (i !in pick && p.letters.startsWith(made + p.tiles[i])) rec(pick + i, made + p.tiles[i])?.let { return it }
        return null
    }
    rec(emptyList(), "")?.let { vm.buildPicked.addAll(it) }
}

/** Chaque exercice, répondu juste : l'app dit-elle bien « juste » ? */
fun toutJuste() {
    var n = 0; val bad = mutableListOf<String>()
    for (a in ready.course.activities) for (s in a.screens) {
        if (s !is Exercise) continue
        n++
        val vm = One(a, s).vm
        val r = runCatching { answerRight(vm) }
        val v = vm.feedback?.verdict
        if (r.isFailure || v != io.github.leroyjg.arabe.arabic.AnswerMatcher.Verdict.CORRECT) bad += "${s.id} ${s::class.simpleName} $v ${r.exceptionOrNull() ?: ""}"
    }
    println("exercices $n, pas « juste » : ${bad.size}"); bad.take(40).forEach(::println)
}

/** Joue toute une leçon ; [wrongFirst] : faux la première fois, juste ensuite. */
@OptIn(ExperimentalTestApi::class)
fun finLecon(id: String, wrongFirst: Boolean, tag: String, w: Int = 411, h: Int = 830, dark: Boolean = false) {
    val a = ready.course.activity(id)!!
    val vm = PlayerViewModel(ready.course, ready.index, a.screens, SessionKind.Lesson(a)) {}
    phone(w, h, 2f, dark = dark, content = { Player(vm, Playback(ready.course, container.audio), {}) }) {
        var guard = 0
        while (vm.result == null && guard < 400) {
            runOnUiThread { if (vm.prepared != null) { if (wrongFirst && !vm.isRetry) answerWrong(vm) else answerRight(vm) }; vm.next() }
            guard++
        }
        println("$id : ${guard} écrans joués, score ${vm.result?.score}, réussi ${vm.result?.passed}")
        pump(2500); shot(tag)
    }
}
