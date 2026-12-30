package lab

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.text.TextLayoutResult
import io.github.leroyjg.arabe.content.*
import io.github.leroyjg.arabe.engine.*
import io.github.leroyjg.arabe.ui.activity.*
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import java.io.File

/** Un écran d'une leçon, seul, avec les mêmes réglages que dans l'app. */
class One(val activity: Activity, val screen: Screen) {
    val vm = PlayerViewModel(ready.course, ready.index, listOf(screen), SessionKind.Lesson(activity)) {}
}

@Composable
fun OneScreen(one: One) {
    val a = one.activity
    val prefs = LocalReadingPrefs.current
    val shown = if ((a.file.type.isGraded || a.file.keepHarakat) && prefs.hideHarakat) prefs.copy(hideHarakat = false) else prefs
    val immersion = ready.course.chapter(a.chapterId)?.file?.immersion ?: 0
    CompositionLocalProvider(
        LocalReadingPrefs provides shown,
        LocalInstructionStyle provides Immersion.styleFor(immersion),
        LocalRulesInArabic provides Immersion.rulesInArabic(immersion),
        LocalWordsInArabic provides Immersion.wordsInArabic(immersion),
        LocalExplanationOnDemand provides Immersion.explanationOnDemand(immersion),
    ) { Player(one.vm, Playback(ready.course, container.audio), {}) }
}

/** Répond faux (ou, à défaut, au hasard) pour montrer la correction. */
fun answerWrong(vm: PlayerViewModel) {
    when (val p = vm.prepared) {
        is PreparedMcq -> vm.choice = p.choices.indices.first { it != p.correctIndex }
        is PreparedQuestion -> vm.choice = (0 until p.screen.choices.size).firstOrNull { !p.check(it) } ?: 0
        is PreparedMulti -> vm.toggleMulti((p.order.indices).firstOrNull { it !in p.correctPositions } ?: 0)
        is PreparedTyping -> vm.typed = "ببب"
        is PreparedTable -> for (i in vm.tableInputs.indices) vm.tableInputs[i] = "ببب"
        is PreparedTrueFalse -> vm.trueFalseChoice = !p.screen.answer
        is PreparedFillGap -> for (i in vm.gapFill.indices) vm.gapFill[i] = p.options.last()
        is PreparedOrder -> vm.orderPicked.addAll(p.tokens.indices.reversed())
        is PreparedSpot -> vm.toggleSpot(0)
        is PreparedBuild -> vm.buildPicked.add(p.screen.let { 0 })
        is PreparedMatch -> { p.left.indices.forEach { l -> vm.tapMatch(l, null); vm.tapMatch(null, p.right.indexOfFirst { it.id == p.left[l].id }) }; return }
        is PreparedSort -> { p.cards.indices.forEach { c -> for (k in p.screen.categories.indices) { if (vm.feedback != null || vm.sortDone.size > c) break; vm.tapSort(k) } }; return }
        is PreparedMemory -> { val seen = mutableSetOf<String>(); p.cards.indices.forEach { i -> val id = p.cards[i].item.id; if (seen.add(id)) { vm.tapMemory(i); vm.tapMemory(p.cards.indices.last { p.cards[it].item.id == id }) } }; return }
        is PreparedAnalysis -> { p.steps.indices.forEach { s -> vm.tapAnalysis(0); vm.advanceAnalysis() }; return }
        null -> return
    }
    vm.check()
}

class Finding(val kind: String, val id: String, val phase: String, val text: String, val detail: String)

/** Chaque texte, avec la case touchable qui le contient (s'il y en a une). */
fun texts(root: SemanticsNode, box: SemanticsNode? = null): Sequence<Pair<SemanticsNode, SemanticsNode?>> = sequence {
    val here = if (root.config.getOrNull(SemanticsActions.OnClick) != null) root else box
    if (root.config.getOrNull(SemanticsProperties.Text) != null) yield(root to here)
    for (c in root.children) yieldAll(texts(c, here))
}

/** La place d'un élément à l'écran, telle qu'on la voit (un texte rapetissé compte à sa taille affichée). */
private fun SemanticsNode.shown(): androidx.compose.ui.geometry.Rect = layoutInfo.coordinates.let { c ->
    androidx.compose.ui.geometry.Rect(c.localToRoot(androidx.compose.ui.geometry.Offset.Zero), c.localToRoot(androidx.compose.ui.geometry.Offset(size.width.toFloat(), size.height.toFloat())))
}

/** Contrôle automatique d'un écran affiché. */
@OptIn(ExperimentalTestApi::class)
fun SkikoComposeUiTest.inspect(id: String, phase: String, out: MutableList<Finding>) {
    val roots = onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
    for (root in roots) {
        val w = root.size.width
        fun sideways(n: SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange)?.let { r -> if (r.maxValue() > 1f && phase == "question") out += Finding("tableau-defile", id, phase, "", "de ${r.maxValue()}") }
            n.children.forEach(::sideways)
        }
        sideways(root)
        for ((n, box) in texts(root)) {
            val res = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(res)
            val l = res.firstOrNull() ?: continue
            val t = l.layoutInput.text.text
            if (l.multiParagraph.didExceedMaxLines) out += Finding("abrege", id, phase, t, "max=${l.layoutInput.maxLines}")
            if (l.multiParagraph.height > n.size.height + 2f) out += Finding("coupe-en-bas", id, phase, t, "texte=${l.multiParagraph.height} place=${n.size.height}")
            val widest = (0 until l.lineCount).maxOfOrNull { l.getLineRight(it) - l.getLineLeft(it) } ?: 0f
            if (widest > n.size.width + 2f) out += Finding("trop-large", id, phase, t, "texte=$widest place=${n.size.width}")
            if (box != null) {
                val p = n.shown(); val q = box.shown()
                val dx = maxOf(q.left - p.left, p.right - q.right); val dy = maxOf(q.top - p.top, p.bottom - q.bottom)
                if (dx > 2f) out += Finding("deborde-cote", id, phase, t, "de $dx")
                // Un signe montré seul (« ◌َ ») : sa ligne dépasse, mais elle est vide (Mixed, Exercises.kt).
                if (dy > 2f && !t.startsWith('\u25cc')) out += Finding("deborde-haut-bas", id, phase, t, "de $dy sur ${box.size.height}")
            }
            for (i in 0 until l.lineCount - 1) {
                val e = l.getLineEnd(i)
                if (e in 1 until t.length) {
                    val a = t[e - 1]; val b = t[e]
                    fun letter(c: Char) = c.isLetter() || c.isDigit() || Character.getType(c) == Character.NON_SPACING_MARK.toInt()
                    if (letter(a) && letter(b)) out += Finding("mot-coupe", id, phase, t, "…${t.substring(maxOf(0, e - 8), e)}/${t.substring(e, minOf(t.length, e + 8))}…")
                }
            }
            val place = n.shown()
            if (place.left < -1f || place.right > w + 1f) out += Finding("hors-ecran", id, phase, t, "x=${place.left} l=${place.width} ecran=$w")
        }
    }
}

@OptIn(ExperimentalTestApi::class)
object Scan {
    /** scan largeur hauteur echelleTexte echelleArabe morceau nbMorceaux pas sombre fichier */
    fun run(w: Int, h: Int, fs: Float, arScale: Float, shard: Int, shards: Int, step: Int, dark: Boolean, file: String) {
        container.settings.update { it.copy(welcomeSeen = true, arabicScale = arScale, autoPlay = false) }
        val all = ready.course.activities.flatMap { a -> a.screens.map { a to it } }.let { l -> System.getProperty("lab.ids")?.let { f -> val ids = File(f).readLines().toSet(); l.filter { it.second.id in ids } } ?: l }.filterIndexed { i, _ -> i % step == 0 }.filterIndexed { i, _ -> i % shards == shard }
        val out = mutableListOf<Finding>()
        var i = 0
        val t0 = System.nanoTime()
        while (i < all.size) {
            try {
                var current by mutableStateOf<One?>(null)
                phone(w, h, 1f, fs, dark, content = { val c = current; if (c != null) key(c.screen.id) { OneScreen(c) } }) {
                    var n = 0
                    while (i < all.size && n < 400) {
                        val (a, s) = all[i]
                        val one = One(a, s)
                        val t1 = System.nanoTime()
                        current = one
                        pump(100)
                        inspect(s.id, "question", out)
                        if (one.vm.prepared != null) {
                            runOnUiThread { answerWrong(one.vm) }
                            pump(700)
                            inspect(s.id, "correction", out)
                            // Le bouton « Continuer » est-il à l'écran ?
                            val b = onAllNodes(hasText("Continuer")).fetchSemanticsNodes(atLeastOneRootRequired = false)
                            if (b.isEmpty()) out += Finding("sans-continuer", s.id, "correction", "", "feedback=${one.vm.feedback != null}")
                            else b.forEach { if (it.positionInRoot.y + it.size.height > h + 1) out += Finding("continuer-dehors", s.id, "correction", "", "y=${it.positionInRoot.y} h=${it.size.height}") }
                        }
                        val ms = (System.nanoTime() - t1) / 1_000_000
                        if (ms > 3000) println("lent : ${s.id} $ms ms")
                        i++; n++
                    }
                }
            } catch (e: Throwable) {
                out += Finding("PLANTAGE", all[i].second.id, "", e.toString().take(300), e.stackTrace.filter { "leroyjg" in it.className }.take(4).joinToString(" < "))
                i++
            }
        }
        File(outDir, file).writeText(out.joinToString("\n") { f -> listOf(f.kind, f.id, f.phase, f.text.replace('\n', ' ').replace('\t', ' '), f.detail).joinToString("\t") })
        println("morceau $shard/$shards : ${all.size} écrans en ${(System.nanoTime() - t0) / 1_000_000_000} s, ${out.groupingBy { it.kind }.eachCount()}")
    }
}
