package io.github.leroyjg.arabe.reading

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * L'app vérifie elle-même une lettre écrite à main levée (demande de l'utilisateur, 28 décembre ; docs/alphabet.md § 9). Pas de
 * bibliothèque ni de réseau : le dessin est comparé aux 112 formes du cours, par leur forme, leurs points et leur place sur les lignes.
 * Elle tranche toujours (demande de l'utilisateur, 30 décembre) : juste, ou faux. « J'avais bon » laisse le dernier mot à l'élève.
 */

/** Un point du doigt, dans les unités des lettres : la ligne où l'on écrit est à 0, vers le bas ([Ruling]). */
data class InkPoint(val x: Float, val y: Float)

/** Ce que l'app pense d'une lettre écrite à main levée. */
sealed interface InkVerdict {
    /** C'est bien elle ; [tip] : un conseil de tenue, s'il y en a un. */
    data class Right(val tip: InkTip? = null) : InkVerdict

    /** Ce n'est pas elle, et l'app sait dire pourquoi. [other] : la lettre écrite à sa place ; [dots] : combien de points manquent, sont de trop ou sont mal placés. */
    data class Wrong(val fault: InkFault, val other: Letter? = null, val dots: Int = 0) : InkVerdict
}

enum class InkFault { OTHER_LETTER, MISSING_DOT, EXTRA_DOT, DOTS_ABOVE, DOTS_INSIDE, DOTS_BELOW, MISSING_PART, EXTRA_PART, SHAPE }

/** La lettre est la bonne, mais mal posée sur ses lignes. */
enum class InkTip { ON_THE_LINE, BELOW_THE_LINE, TALLER, SMALLER }

/** Lit une lettre écrite au doigt. */
class Handwriting(course: ReadingCourse) {
    private class Sample(val x: DoubleArray, val y: DoubleArray, val angle: DoubleArray)
    private class Box(val left: Double, val top: Double, val right: Double, val bottom: Double) {
        val width get() = right - left
        val height get() = bottom - top
        val x get() = (left + right) / 2
        val y get() = (top + bottom) / 2
        val size get() = max(width, height)
    }

    private inner class Form(val key: String, val letter: Letter, val shape: LetterShape) {
        val place = key.substringAfter('.')
        val strokes = shape.strokes.map { s -> s.map { InkPoint(it[0].toFloat(), it[1].toFloat()) } }
        val main = strokes.maxBy(::length)
        val box = box(strokes.flatten())

        /** Les petites marques du corps : une hamza, le signe du kāf. */
        val marks = strokes.filter { it !== main && box(it).size < MARK_SIZE }.map(::box)

        /** Les traits qui, écrits un peu petits, passeraient pour des points : ces marques, et le bras du kāf attaché. */
        val slight = strokes.filter { it !== main }.map(::box).filter { it.size < 540 && it.height < 385 }
        val dots = shape.dots.size
        val raw = sample(strokes)!!
        val model = normal(raw)
        val dotZone: Double? = if (shape.dots.isEmpty()) null else (shape.dots.map { it[1] }.average() - box.top) / box.height
    }

    private val forms: Map<String, Form> = course.letters.flatMap { l -> l.forms.mapNotNull { f -> course.shapes[f.trace]?.let { Form(f.trace, l, it) } } }.associateBy { it.key }

    /** Les corps qui se confondent quand ils sont seuls : la dent de `ب`, `ن`, `ت`, `ي`. Leurs points les distinguent. */
    private val sameBody = mutableMapOf<Pair<String, String>, Boolean>()

    private fun same(a: Form, b: Form): Boolean = sameBody.getOrPut(a.key to b.key) {
        a.place == b.place && near(a.model, b.model) < if (a.place == "debut" || a.place == "milieu") 0.085 else 0.02
    }

    /** Est-ce bien la forme [key] ? [known] : les lettres déjà vues, les seules qu'on puisse nommer. */
    fun check(key: String, drawing: List<List<InkPoint>>, known: Set<String>): InkVerdict {
        val target = forms.getValue(key)
        val strokes = drawing.filter { it.isNotEmpty() }
        val main = strokes.maxByOrNull(::length) ?: return InkVerdict.Wrong(InkFault.SHAPE)
        if (box(main).size < 60) return InkVerdict.Wrong(InkFault.SHAPE)
        val (body, dots) = split(strokes, main, target)
        val raw = sample(body) ?: return InkVerdict.Wrong(InkFault.SHAPE)
        val ink = normal(raw)
        val rivals = Rivals(ink, raw, forms.values.filter { it.place == target.place })
        val own = rivals.cost(target)
        val nearest = rivals.best { !same(it, target) }!!.second
        val (missing, extra) = rivals.leftover(target)
        val frame = box(body.flatten())
        val zone = if (dots.isEmpty()) null else (dots.map { box(it).y }.average() - frame.top) / max(frame.height, 60.0)
        val count = count(dots, target.dots)
        val dotsRight = count == target.dots && (target.dots == 0 || side(zone!!) == side(target.dotZone!!) || abs(zone - target.dotZone) < 0.45)
        if (own < GOOD && own < nearest + 0.03 && missing < PART && extra < PART && dotsRight) return InkVerdict.Right(tip(target, frame))
        // Une autre lettre, écrite pour de bon : le même corps qu'elle, et ses points.
        val other = rivals.best { f -> f !== target && f.dots == count(dots, f.dots) && (zone == null || f.dotZone != null && side(zone) == side(f.dotZone)) }
        if (other != null && other.second < OTHER && other.second < own - if (dotsRight) 0.05 else -0.02) {
            val named = other.first.letter.takeIf { it.id in known && it.id != target.letter.id }
            if (named != null) return InkVerdict.Wrong(InkFault.OTHER_LETTER, named)
            if (dotsRight) return InkVerdict.Wrong(InkFault.SHAPE)
        }
        if (!dotsRight && own < GOOD + 0.05 && missing < PART + 0.05 && extra < PART + 0.05) {
            return when {
                count < target.dots -> InkVerdict.Wrong(InkFault.MISSING_DOT, dots = target.dots - count)
                count > target.dots -> InkVerdict.Wrong(InkFault.EXTRA_DOT, dots = count - target.dots)
                else -> InkVerdict.Wrong(SIDES.getValue(side(target.dotZone!!)), dots = target.dots)
            }
        }
        return InkVerdict.Wrong(if (missing >= PART && extra < PART) InkFault.MISSING_PART else if (extra >= PART && missing < PART) InkFault.EXTRA_PART else InkFault.SHAPE)
    }

    // ---------------------------------------------------------------- les points

    /** Le corps, et les points. Un petit trait est un point, sauf si la lettre attendue a une marque à cet endroit. */
    private fun split(strokes: List<List<InkPoint>>, main: List<InkPoint>, target: Form): Pair<List<List<InkPoint>>, List<List<InkPoint>>> {
        val small = strokes.filter { it !== main && box(it).size < 380 && box(it).height < 270 && length(it) < 700 }.toMutableList()
        val body = strokes.filter { s -> small.none { it === s } }.toMutableList()
        if (target.slight.isNotEmpty() && small.isNotEmpty()) {
            val here = box(main)
            val there = box(target.main)
            fun Box.x(b: Box) = (b.x - left) / max(width, 80.0)
            fun Box.y(b: Box) = (b.y - top) / max(height, 80.0)
            for (mark in target.slight) {
                if (small.size <= target.dots || body.size >= target.strokes.size) break
                val found = small.minBy { s -> box(s).let { hypot(here.x(it) - there.x(mark), here.y(it) - there.y(mark)) + if (it.size > 60) 0.0 else 0.5 } }
                small.removeAll { it === found }
                body += found
            }
        }
        return body to small
    }

    /** Combien de points ; un petit tiret en vaut deux et un petit chapeau trois, comme on les écrit à la main, si c'est ce qu'on attend. */
    private fun count(dots: List<List<InkPoint>>, expected: Int): Int = when {
        expected == 2 && dots.size == 1 && box(dots[0]).width > 95 -> 2
        expected == 3 && dots.size == 1 && box(dots[0]).size > 120 -> 3
        expected == 3 && dots.size == 2 && dots.maxOf { box(it).width } > 95 -> 3
        else -> dots.size
    }

    /** Où sont les points : au-dessus du corps, dedans ou dessous. */
    private fun side(zone: Double): Int = if (zone < 0.36) 0 else if (zone < 0.85) 1 else 2

    // ---------------------------------------------------------------- la tenue sur les lignes

    private fun tip(target: Form, drawn: Box): InkTip? {
        val wanted = box(target.strokes.filter { it === target.main || box(it).size >= MARK_SIZE }.flatten())
        return when {
            drawn.height > 1.75 * target.box.height -> InkTip.SMALLER
            target.shape.goesBelow && drawn.bottom < 70 -> InkTip.BELOW_THE_LINE
            !target.shape.goesBelow && target.marks.none { it.y > 0 } && (drawn.bottom > 150 || drawn.bottom < -150) -> InkTip.ON_THE_LINE
            wanted.top < Ruling.TOP * 0.9 && drawn.height < 0.6 * target.box.height -> InkTip.TALLER
            else -> null
        }
    }

    // ---------------------------------------------------------------- la forme

    /**
     * Les écarts du dessin à chaque forme de la même place. Le calcul exact est long : chaque forme a d'abord un minorant, vite obtenu, et
     * l'on ne calcule que celles qui peuvent encore être la meilleure.
     */
    private inner class Rivals(private val ink: Sample, private val raw: Sample, forms: List<Form>) {
        private val fits = forms.associateWith { fit(ink, raw, it) }
        private val floors = forms.associateWith { f -> fits.getValue(f).let { max(half(it.first, f.model, 0.25), half(f.model, it.first, 0.25)) + it.second } }
        private val exact = mutableMapOf<Form, Double>()

        /** De combien le dessin s'écarte de [form] : 0, le modèle même. */
        fun cost(form: Form): Double = exact.getOrPut(form) { fits.getValue(form).let { pair(it.first, form.model) + it.second } }

        /** Ce qui manque au dessin, et ce qui y est de trop ([leftover]). */
        fun leftover(form: Form): Pair<Double, Double> = leftover(fits.getValue(form).first, form.model)

        fun best(accept: (Form) -> Boolean): Pair<Form, Double>? {
            var found: Pair<Form, Double>? = null
            for ((form, floor) in floors.entries.filter { accept(it.key) }.sortedBy { it.value }) {
                if (found != null && floor >= found.second) break
                val cost = cost(form)
                if (found == null || cost < found.second) found = form to cost
            }
            return found
        }
    }

    /** Le dessin mis aux proportions de [form], et ce que cela coûte. Sa taille compte peu, sa place sur les lignes un peu plus. */
    private fun fit(ink: Sample, raw: Sample, form: Form): Pair<Sample, Double> {
        // Les proportions du dessin se rapprochent de celles du modèle, dans une limite : une main large reste juste.
        val f = 0.08
        val wide = (form.model.x.span() + f) / (form.model.y.span() + f) / ((ink.x.span() + f) / (ink.y.span() + f))
        val stretch = wide.coerceIn(1 / 1.5, 1.5)
        val k = sqrt(stretch)
        val x = DoubleArray(POINTS) { ink.x[it] * k }
        val y = DoubleArray(POINTS) { ink.y[it] / k }
        val size = max(max(x.span(), y.span()), 1e-6)
        val fitted = Sample(
            DoubleArray(POINTS) { x[it] / size },
            DoubleArray(POINTS) { y[it] / size },
            DoubleArray(POINTS) { atan2(sin(ink.angle[it]) / k, cos(ink.angle[it]) * k) },
        )
        val height = (abs(raw.y.min() - form.raw.y.min()) + abs(raw.y.max() - form.raw.y.max())) / (-2 * Ruling.BODY)
        return fitted to 0.04 * abs(ln(stretch)) + 0.15 * min(1.0, height)
    }

    /** L'écart moyen quand chaque point du dessin est mis avec un point du modèle, au mieux (méthode hongroise). */
    private fun pair(a: Sample, b: Sample): Double {
        val n = POINTS
        val u = DoubleArray(n + 1)
        val v = DoubleArray(n + 1)
        val match = IntArray(n + 1)
        val way = IntArray(n + 1)
        for (i in 1..n) {
            match[0] = i
            var j0 = 0
            val low = DoubleArray(n + 1) { Double.MAX_VALUE }
            val used = BooleanArray(n + 1)
            do {
                used[j0] = true
                val i0 = match[j0]
                var delta = Double.MAX_VALUE
                var j1 = 0
                for (j in 1..n) if (!used[j]) {
                    val gap = gap(a, i0 - 1, b, j - 1, 0.25) - u[i0] - v[j]
                    if (gap < low[j]) {
                        low[j] = gap
                        way[j] = j0
                    }
                    if (low[j] < delta) {
                        delta = low[j]
                        j1 = j
                    }
                }
                for (j in 0..n) if (used[j]) {
                    u[match[j]] += delta
                    v[j] -= delta
                } else low[j] -= delta
                j0 = j1
            } while (match[j0] != 0)
            do {
                val j1 = way[j0]
                match[j0] = match[j1]
                j0 = j1
            } while (j0 != 0)
        }
        return (1..n).sumOf { gap(a, match[it] - 1, b, it - 1, 0.25) } / n
    }

    /**
     * Ce qui manque et ce qui dépasse : le dessin se pose au mieux sur le modèle, puis on regarde les endroits les plus loin de l'autre, un septième du
     * tracé. L'écart moyen ne suffit pas : un bout oublié, ou une dent en trop, s'y noie.
     */
    private fun leftover(ink: Sample, model: Sample): Pair<Double, Double> {
        var best = ink
        var least = Double.MAX_VALUE
        for ((x, y) in STARTS) {
            var dx = x
            var dy = y
            repeat(6) {
                // Chaque point de l'un tire vers le plus proche de l'autre ; les plus lointains, qui n'ont peut-être pas de pendant, ne tirent pas.
                val pulls = List(2 * POINTS) { n ->
                    val i = if (n < POINTS) n else (0 until POINTS).minBy { hypot(ink.x[it] + dx - model.x[n - POINTS], ink.y[it] + dy - model.y[n - POINTS]) }
                    val j = if (n >= POINTS) n - POINTS else (0 until POINTS).minBy { hypot(ink.x[n] + dx - model.x[it], ink.y[n] + dy - model.y[it]) }
                    doubleArrayOf(hypot(ink.x[i] + dx - model.x[j], ink.y[i] + dy - model.y[j]), model.x[j] - ink.x[i], model.y[j] - ink.y[i])
                }.sortedBy { it[0] }.take(2 * POINTS * 4 / 5)
                dx = pulls.sumOf { it[1] } / pulls.size
                dy = pulls.sumOf { it[2] } / pulls.size
            }
            val placed = Sample(DoubleArray(POINTS) { ink.x[it] + dx }, DoubleArray(POINTS) { ink.y[it] + dy }, ink.angle)
            val cost = half(placed, model, 0.12) + half(model, placed, 0.12)
            if (cost < least) {
                least = cost
                best = placed
            }
        }
        fun far(p: Sample, q: Sample) = List(POINTS) { i -> (0 until POINTS).minOf { gap(p, i, q, it, 0.12) } }.sortedDescending().take(POINTS / 7 + 1).average()
        return far(model, best) to far(best, model)
    }

    /** L'écart de deux modèles entre eux, au point le plus proche. */
    private fun near(a: Sample, b: Sample): Double = (half(a, b, 0.16) + half(b, a, 0.16)) / 2

    private fun half(p: Sample, q: Sample, turn: Double): Double {
        var sum = 0.0
        for (i in 0 until POINTS) {
            var best = Double.MAX_VALUE
            for (j in 0 until POINTS) best = min(best, gap(p, i, q, j, turn))
            sum += best
        }
        return sum / POINTS
    }

    /** La distance, et la différence de direction : le sens du trait, lui, ne compte pas. */
    private fun gap(a: Sample, i: Int, b: Sample, j: Int, turn: Double): Double = hypot(a.x[i] - b.x[j], a.y[i] - b.y[j]) + turn * abs(sin(a.angle[i] - b.angle[j]))

    /** [POINTS] points à égale distance le long des traits ; nul si le dessin est trop court. */
    private fun sample(strokes: List<List<InkPoint>>): Sample? {
        val total = strokes.sumOf(::length)
        if (total < 1) return null
        val x = mutableListOf<Double>()
        val y = mutableListOf<Double>()
        val angle = mutableListOf<Double>()
        val step = total / POINTS
        var rest = step / 2
        for (s in strokes) for (i in 1 until s.size) {
            val dx = (s[i].x - s[i - 1].x).toDouble()
            val dy = (s[i].y - s[i - 1].y).toDouble()
            val d = hypot(dx, dy)
            if (d == 0.0) continue
            while (rest <= d) {
                x += s[i - 1].x + dx * rest / d
                y += s[i - 1].y + dy * rest / d
                angle += atan2(dy, dx)
                rest += step
            }
            rest -= d
        }
        if (x.size < POINTS) return null
        return Sample(x.take(POINTS).toDoubleArray(), y.take(POINTS).toDoubleArray(), angle.take(POINTS).toDoubleArray())
    }

    /** Centré, et de taille 1. */
    private fun normal(s: Sample): Sample {
        val size = max(max(s.x.span(), s.y.span()), 1.0)
        val cx = (s.x.min() + s.x.max()) / 2
        val cy = (s.y.min() + s.y.max()) / 2
        return Sample(DoubleArray(POINTS) { (s.x[it] - cx) / size }, DoubleArray(POINTS) { (s.y[it] - cy) / size }, s.angle)
    }

    private fun DoubleArray.span(): Double = max() - min()
    private fun box(s: List<InkPoint>) = Box(s.minOf { it.x }.toDouble(), s.minOf { it.y }.toDouble(), s.maxOf { it.x }.toDouble(), s.maxOf { it.y }.toDouble())
    private fun length(s: List<InkPoint>): Double = (1 until s.size).sumOf { hypot((s[it].x - s[it - 1].x).toDouble(), (s[it].y - s[it - 1].y).toDouble()) }

    private companion object {
        const val POINTS = 48

        /** En dessous, le corps est bien celui de la lettre ; en dessous de [OTHER], on ose nommer une autre lettre. Au-delà de [PART], une partie manque, ou est de trop. */
        const val GOOD = 0.21
        const val OTHER = 0.17
        const val PART = 0.19

        /** D'où essayer de poser le dessin sur le modèle : au centre, ou un peu à côté, quand une partie manque. */
        val STARTS = listOf(0.0 to 0.0, 0.18 to 0.0, -0.18 to 0.0, 0.0 to 0.18, 0.0 to -0.18)
        const val MARK_SIZE = 330.0
        val SIDES = mapOf(0 to InkFault.DOTS_ABOVE, 1 to InkFault.DOTS_INSIDE, 2 to InkFault.DOTS_BELOW)
    }
}
