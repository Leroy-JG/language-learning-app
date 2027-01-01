package io.github.leroyjg.arabe.reading

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * L'app vérifie elle-même une lettre écrite à main levée (docs/alphabet.md § 9), sans bibliothèque ni réseau, et elle tranche toujours : juste, ou faux (demandes de l'utilisateur, 28 et
 * 30 décembre). « J'avais bon » laisse le dernier mot à l'élève.
 *
 * Le dessin est suivi à côté du geste de la lettre, dans l'ordre, chaque partie pouvant être plus longue ou plus courte que sur le modèle : une main a ses proportions, et le trait qui
 * relie deux lettres a la longueur qu'on veut. Ce qui compte : les mêmes parties, dans la même direction, à peu près à la même place ; et les points.
 */

/** Un point du doigt, dans les unités des lettres : la ligne où l'on écrit est à 0, vers le bas ([Ruling]). */
data class InkPoint(val x: Float, val y: Float)

/** Ce que l'app pense d'une lettre écrite à main levée. */
sealed interface InkVerdict {
    /** C'est bien elle ; [tip] : un conseil de tenue, s'il y en a un. */
    data class Right(val tip: InkTip? = null) : InkVerdict

    /**
     * Ce n'est pas elle, et l'app sait dire pourquoi. [other] : la lettre écrite à sa place ; [form] : la forme de la même lettre écrite à sa place ; [dots] : combien de points manquent,
     * sont de trop ou sont mal placés.
     */
    data class Wrong(val fault: InkFault, val other: Letter? = null, val form: LetterForm? = null, val dots: Int = 0) : InkVerdict
}

/** Ce que l'app a lu. [shift] : de combien déplacer le modèle, vers la droite, pour qu'il se pose sur la lettre dessinée, même au bout d'un long trait de liaison. */
class InkReading(val verdict: InkVerdict, val shift: Float? = null)

enum class InkFault { OTHER_LETTER, OTHER_FORM, MISSING_DOT, EXTRA_DOT, DOTS_ABOVE, DOTS_INSIDE, DOTS_BELOW, MISSING_PART, EXTRA_PART, SHAPE }

/** La lettre est la bonne, mais mal posée sur ses lignes. */
enum class InkTip { ON_THE_LINE, BELOW_THE_LINE, TALLER, SMALLER }

/** Lit une lettre écrite au doigt. */
class Handwriting(course: ReadingCourse) {
    private class Box(val left: Double, val top: Double, val right: Double, val bottom: Double) {
        val width get() = right - left
        val height get() = bottom - top
        val x get() = (left + right) / 2
        val y get() = (top + bottom) / 2
        val size get() = max(width, height)
    }

    /** Un tracé : [POINTS] points à égale distance le long des traits, dans l'ordre où on les fait, avec la direction du trait ([u], [v]) en chacun. Centré, et de taille 1. */
    private class Path(val x: DoubleArray, val y: DoubleArray, val u: DoubleArray, val v: DoubleArray, val center: InkPoint, val size: Double)

    /** Une forme du cours, et ses dessins justes : celui qu'on trace, et celui de la police quand il est autre. */
    private inner class Form(val letter: Letter, val form: LetterForm, shape: LetterShape) {
        val place = form.trace.substringAfter('.')
        val models = listOfNotNull(shape, shape.printed).map { Model(it, place) }
        val dots = shape.dots.size

        /** Où sont ses points, ou sa marque (une hamza, un madda, le signe du kāf) : du haut (0) au bas (1) du corps ; nul s'il n'y en a pas. */
        val zone: Double? = models[0].let { m -> (m.mark?.y ?: shape.dots.takeIf { it.isNotEmpty() }?.map { it[1] }?.average())?.let { (it - m.box.top) / m.box.height } }
        val mark get() = models[0].mark
    }

    private inner class Model(val shape: LetterShape, val place: String) {
        private val all = shape.strokes.map { s -> s.map { InkPoint(it[0].toFloat(), it[1].toFloat()) } }
        private val main = all.maxBy(::length)

        /** Une petite marque à part. Comme un point, elle compte par sa présence et sa place : au doigt, son dessin n'est qu'une tache. */
        val mark: Box? = all.filter { it !== main }.map(::box).firstOrNull { it.size < MARK_SIZE }
        val strokes = all.filter { it === main || box(it).size >= MARK_SIZE }
        val box: Box = box(strokes.flatten())

        /**
         * Par où elle s'attache : à la lettre d'après, à gauche ; à celle d'avant, à droite. Et jusqu'où ce trait court sur la ligne : avec le bas de la boucle qui le suit, puis sans lui.
         * Une boucle faite dans l'autre sens l'allonge ou le raccourcit.
         */
        val joints: List<Map<Int, Pair<Double, Double>>> = listOf(strokes).plus(reversals(strokes)).map { s ->
            listOf(LEFT to (place == "debut" || place == "milieu"), RIGHT to (place == "milieu" || place == "fin")).filter { it.second }.associate { (side, _) ->
                val path = ending(s, side, null)!!.path
                val run = reach(path, side)
                side to (run to min(run, loops(path).firstOrNull()?.let { far(path)[it.first] } ?: run))
            }
        }.fold(emptyList()) { out, map -> if (out.any { o -> o.all { (side, runs) -> abs(runs.first - map.getValue(side).first) < 40 } }) out else out + map }

        private val lines = smooth(strokes)

        /** Le geste de l'app. */
        val gesture = path(lines)!!

        /** Les autres façons d'arriver au même dessin : une boucle dans l'autre sens, une dent ajoutée après coup, un retour qu'on ne fait pas, deux traits dans l'autre ordre. */
        val gestures: List<Path> by lazy { (variants(strokes) + listOfNotNull(turned())).mapNotNull { path(smooth(it)) } }

        /** Entre ses deux liaisons, tout le corps dans l'autre sens : la boucle du haut de `ـهـ` avant celle du bas. */
        private fun turned(): List<List<InkPoint>>? {
            if (place != "milieu") return null
            val far = far(main)
            val from = far.indexOfFirst { it >= joints[0].getValue(RIGHT).second }
            val to = far.indexOfLast { it <= far.last() - joints[0].getValue(LEFT).second }
            return if (from in 1..to - 2) strokes.map { s -> if (s === main) s.take(from) + s.subList(from, to + 1).asReversed() + s.drop(to + 1) else s } else null
        }

        /** Le dessin seul, sans ce qui repasse sur de l'encre déjà posée, une boucle commencée n'importe où. */
        val drawings: List<Path> by lazy { (listOf(strokes) + restarts(strokes, attached = place == "milieu" || place == "fin")).mapNotNull { path(once(smooth(it))) } }
    }

    private val forms: Map<String, Form> = course.letters.flatMap { l -> l.forms.mapNotNull { f -> course.shapes[f.trace]?.let { f.trace to Form(l, f, it) } } }.toMap()

    /** Est-ce bien la forme [key] ? [known] : les lettres déjà vues, les seules qu'on puisse nommer. */
    fun check(key: String, drawing: List<List<InkPoint>>, known: Set<String>): InkVerdict = read(key, drawing, known).verdict

    fun read(key: String, drawing: List<List<InkPoint>>, known: Set<String>): InkReading {
        val target = forms.getValue(key)
        val drawn = look(target, drawing) ?: return InkReading(InkVerdict.Wrong(InkFault.SHAPE))
        return InkReading(judge(target, drawn, known), drawn.match.shift.toFloat())
    }

    private fun judge(target: Form, drawn: Drawn, known: Set<String>): InkVerdict {
        val own = drawn.match
        val right = signed(target, drawn)

        /** De toutes ces formes, celle qui ressemble le plus au dessin, si elle lui ressemble plus que la bonne. */
        fun rival(margin: Double, accept: (Form) -> Boolean): Form? = forms.values.filter { accept(it) && signed(it, drawn) && tall(it.models[0], drawn.frame) }.mapNotNull { f -> quick(f, drawn.body)?.let { f to it } }
            .minByOrNull { it.second.gap }?.takeIf { (_, m) -> m.score < GOOD && m.gap < own.gap + if (right) -margin else margin }?.first
        // La même lettre sous une autre forme, ou une autre lettre à la même place.
        rival(0.012) { it.letter.id == target.letter.id && !alike(it, target) }?.let { return InkVerdict.Wrong(InkFault.OTHER_FORM, form = it.form) }
        rival(0.02) { it.letter.id != target.letter.id && it.place == target.place }?.let {
            if (it.letter.id in known) return InkVerdict.Wrong(InkFault.OTHER_LETTER, other = it.letter)
            if (right) return InkVerdict.Wrong(InkFault.SHAPE)
        }
        if (right && tall(own.model, drawn.frame) && own.score < GOOD) return InkVerdict.Right(tip(own.model, drawn.frame))
        if (!right && own.score < GOOD + 0.06) {
            val count = count(drawn.small, target.dots)
            return when {
                target.mark != null -> InkVerdict.Wrong(if (drawn.small.isEmpty()) InkFault.MISSING_PART else InkFault.SHAPE)
                count < target.dots -> InkVerdict.Wrong(InkFault.MISSING_DOT, dots = target.dots - count)
                count > target.dots -> InkVerdict.Wrong(InkFault.EXTRA_DOT, dots = count - target.dots)
                target.zone == null || drawn.small.any { box(it).height > 130 } -> InkVerdict.Wrong(InkFault.SHAPE)
                else -> InkVerdict.Wrong(SIDES.getValue(side(target.zone)), dots = target.dots)
            }
        }
        return InkVerdict.Wrong(if (own.score > LOST) InkFault.SHAPE else if (own.lack >= 4) InkFault.MISSING_PART else if (own.lack <= -4) InkFault.EXTRA_PART else InkFault.SHAPE)
    }

    /** `ا`, `ل`, `ك`, `ط` montent haut : c'est ce qui les distingue d'une dent. */
    private fun tall(model: Model, drawn: Box): Boolean = model.box.top > TALL || drawn.top < -400 || drawn.height > 0.62 * model.box.height

    private val alike = mutableMapOf<Set<String>, Boolean>()

    /** Deux formes d'une lettre au même dessin : `ط` seul ou au début d'un mot. */
    private fun alike(a: Form, b: Form): Boolean = a === b || alike.getOrPut(setOf(a.form.trace, b.form.trace)) {
        val one = quick(a, b.models[0].strokes)?.gap ?: 1.0
        val two = quick(b, a.models[0].strokes)?.gap ?: 1.0
        max(one, two) < 0.032 && a.zone?.let(::side) == b.zone?.let(::side) && (a.mark == null) == (b.mark == null)
    }

    // ---------------------------------------------------------------- le dessin

    /** Le dessin, partagé entre le corps et les petits traits (des points, une marque) ; [match] : la forme attendue, suivie à côté ; [frame] : la place du corps, sans trop de liaison. */
    private inner class Drawn(val body: List<List<InkPoint>>, val small: List<List<InkPoint>>, val match: Match) {
        val frame: Box = box(joined(body, match.model, match.model.joints[0]).flatten())
    }

    private fun look(target: Form, drawing: List<List<InkPoint>>): Drawn? {
        val strokes = drawing.filter { it.isNotEmpty() }
        val main = strokes.maxByOrNull(::length) ?: return null
        if (box(main).size < 60) return null
        // Une hamza se pose tout près de sa lettre, un madda est long : dans ces lettres-là, tout ce qui n'est pas le corps est une marque.
        val slight = strokes.filter { s -> s !== main && box(s).let { it.size < (if (target.mark != null) 520 else 380) && it.height < 270 } && length(s) < (if (target.mark != null) 700 else 420) }
        val large = strokes.filter { s -> slight.none { it === s } }
        // Un petit trait qui part du corps, ou y arrive, n'est pas un point.
        val small = slight.filter { s -> target.mark != null || box(s).size < 90 || large.none { touches(s, it) } }
        fun body(small: List<List<InkPoint>>) = strokes.filter { s -> small.none { it === s } }
        val body = body(small)
        val first = Drawn(body, small, full(target, body) ?: return null)
        // Trop de petits traits : l'un d'eux est peut-être une partie du corps, écrite petite (le bras du kāf, un trait de liaison à part).
        if (count(small, target.dots) <= target.dots || target.mark != null && small.size == 1) return first
        val moved = small.filter { box(it).size > 60 }.mapNotNull { s -> small.filter { it !== s }.let { rest -> full(target, body(rest))?.let { Drawn(body(rest), rest, it) } } }
        return moved.filter { signed(target, it) && it.match.score < max(GOOD, first.match.score) }.minByOrNull { it.match.score } ?: first
    }

    private fun touches(mark: List<InkPoint>, main: List<InkPoint>): Boolean =
        listOf(mark.first(), mark.last()).any { end -> even(main, 15.0).any { hypot((it.x - end.x).toDouble(), (it.y - end.y).toDouble()) < 28 } }

    // ---------------------------------------------------------------- les points et les marques

    /** Les petits traits dessinés peuvent-ils être ceux de cette forme : le bon nombre de points, ou sa marque, du bon côté ? */
    private fun signed(form: Form, drawn: Drawn): Boolean {
        val zone = if (drawn.small.isEmpty()) null else (drawn.small.map { box(it).y }.average() - drawn.frame.top) / max(drawn.frame.height, 60.0)
        val placed = form.zone == null || zone != null && (side(zone) == side(form.zone) || abs(zone - form.zone) < 0.45)
        // Un point est petit : une hamza n'en est pas un.
        val mark = form.mark ?: return count(drawn.small, form.dots) == form.dots && placed && drawn.small.none { box(it).height > 130 && length(it) > 300 }
        if (!placed || drawn.small.size !in 1..3 || drawn.small.maxOf { box(it).size } < 70) return false
        // Un madda est couché, une hamza se tient droite.
        val written = box(drawn.small.flatten())
        val flat = written.width / max(written.height, 20.0)
        return if (mark.width > 2 * mark.height) flat > 1.3 else flat < 2.6
    }

    /** Combien de points ; un petit tiret en vaut deux et un petit chapeau trois, comme on les écrit à la main, si c'est ce qu'on attend. */
    private fun count(dots: List<List<InkPoint>>, expected: Int): Int = when {
        expected == 2 && dots.size == 1 && box(dots[0]).width > 95 -> 2
        expected < 2 && dots.size == 1 && box(dots[0]).width > 190 -> 2
        expected == 3 && dots.size == 1 && box(dots[0]).size > 120 -> 3
        expected == 3 && dots.size == 2 && dots.maxOf { box(it).width } > 95 -> 3
        else -> dots.size
    }

    /** Où sont les points : au-dessus du corps, dedans ou dessous. */
    private fun side(zone: Double): Int = if (zone < 0.36) 0 else if (zone < 0.85) 1 else 2

    // ---------------------------------------------------------------- la tenue sur les lignes

    private fun tip(model: Model, drawn: Box): InkTip? = when {
        drawn.height > 1.75 * model.box.height -> InkTip.SMALLER
        model.shape.goesBelow && drawn.bottom < 70 -> InkTip.BELOW_THE_LINE
        !model.shape.goesBelow && abs(drawn.bottom - model.box.bottom) > 150 -> InkTip.ON_THE_LINE
        model.box.top < TALL && drawn.height < 0.6 * model.box.height -> InkTip.TALLER
        else -> null
    }

    // ---------------------------------------------------------------- les traits de liaison

    /** Un trait, suivi depuis l'un de ses bouts ; [index] : sa place dans le dessin ; [reversed] : on le suit à l'envers. */
    private class Ending(val index: Int, val reversed: Boolean, val path: List<InkPoint>)

    /** Le bout du dessin par où la lettre s'attache de ce côté : tout au bord, et à la hauteur où [model] s'attache. */
    private fun ending(strokes: List<List<InkPoint>>, side: Int, model: Model?): Ending? {
        val here = box(strokes.flatten())
        // Les lettres du cours s'attachent toutes au même niveau, juste au-dessus de la ligne.
        val level = model?.let { (JOINT - it.box.top) / it.box.height } ?: ((JOINT - here.top) / here.height)
        return strokes.flatMapIndexed { i, s -> listOf(Ending(i, false, s), Ending(i, true, s.asReversed())) }.filter { length(it.path) > 0 }.minByOrNull {
            val end = it.path.first()
            val across = (if (side == LEFT) end.x - here.left else here.right - end.x) / max(here.width, 80.0)
            across + abs((end.y - here.top) / max(here.height, 80.0) - level)
        }
    }

    /** Jusqu'où ce trait suit la ligne depuis son bout, avant de tourner pour faire la lettre. */
    private fun reach(path: List<InkPoint>, side: Int): Double {
        val even = even(path, 10.0)
        val soft = even.indices.map { i -> even.subList(max(0, i - 3), min(even.size, i + 4)).let { near -> InkPoint(near.map { it.x }.average().toFloat(), near.map { it.y }.average().toFloat()) } }
        var turned = 0
        for (i in 0 until soft.size - 5) {
            val across = (soft[i + 5].x - soft[i].x) * side
            if (across > 0 && abs(soft[i + 5].y - soft[i].y) < 0.7 * across) turned = 0
            // Le doigt accroche parfois en se posant ou en se levant : les premiers pas ne comptent pas.
            else if (i >= 5 && ++turned == 3) return max(0.0, (soft[i - 2].x - path.first().x).toDouble() * side)
        }
        return max(0.0, (path.last().x - path.first().x).toDouble() * side)
    }

    /**
     * Le trait qui relie une lettre à sa voisine a la longueur qu'on veut (retour de l'utilisateur, 30 décembre) : il est ramené à celle du modèle, à l'échelle du dessin. Trop long, il est
     * raccourci par le bout ; court, prolongé ; presque absent, il manque pour de bon.
     */
    private fun joined(body: List<List<InkPoint>>, model: Model, joints: Map<Int, Pair<Double, Double>>): List<List<InkPoint>> {
        if (joints.isEmpty()) return body
        // L'échelle se mesure sans le trait de liaison : en pente, il grandirait la lettre.
        fun scale(strokes: List<List<InkPoint>>) = (box(strokes.flatten()).height / model.box.height).coerceIn(0.4, 2.5)
        return joined(body, model, joints, scale(joined(body, model, joints, scale(body))))
    }

    private fun joined(body: List<List<InkPoint>>, model: Model, joints: Map<Int, Pair<Double, Double>>, scale: Double): List<List<InkPoint>> {
        val strokes = body.toMutableList()
        for ((side, runs) in joints) {
            val end = ending(strokes, side, model) ?: continue
            val drawn = reach(end.path, side)
            // D'un seul geste, le trait court jusqu'au bout de la boucle ; fait à part, il s'arrête où l'on veut sous elle.
            val wanted = if (length(end.path) < 1.2 * drawn) drawn.coerceIn(runs.second * scale, runs.first * scale) else runs.first * scale
            val first = end.path.first()
            val path = when {
                drawn > wanted -> {
                    val from = first.x + side * (drawn - wanted)
                    val keep = end.path.indexOfFirst { (it.x - from) * side >= 0 }
                    if (keep <= 0) end.path else listOf(InkPoint(from.toFloat(), end.path[keep].y)) + end.path.drop(keep)
                }
                drawn > 0.3 * wanted -> listOf(InkPoint((first.x - side * (wanted - drawn)).toFloat(), first.y)) + end.path
                else -> continue
            }
            // Un simple trait n'est pas qu'une liaison : il reste entier, et ne ressemblera à rien.
            if (length(path) < 60) continue
            strokes[end.index] = if (end.reversed) path.asReversed() else path
        }
        return strokes
    }

    // ---------------------------------------------------------------- suivre un geste

    /**
     * Le dessin suivi à côté d'un geste. [gap] : l'écart moyen, de direction et de place ; [worst] : celui de la plus mauvaise partie (un bout oublié, une dent en trop se noient dans la
     * moyenne) ; [lack] : ce qui manque à cette partie, en points, ou ce qui y est de trop ; [shift] : de combien la lettre est écrite à droite du modèle.
     */
    private class Match(val model: Model, val gap: Double, val worst: Double, val lack: Int, val shift: Double) {
        val score get() = gap + worst / 2
    }

    /** Le meilleur rapprochement, par tous les gestes qui donnent ce dessin. */
    private fun full(form: Form, body: List<List<InkPoint>>): Match? {
        var best: Match? = null
        for (model in form.models) for (joints in model.joints.ifEmpty { listOf(emptyMap()) }) {
            val strokes = joined(body, model, joints)
            val inks = orders(smooth(chained(strokes))).mapNotNull(::path)
            // Du plus simple au plus rare : on s'arrête dès que le dessin est sûr.
            val ways = listOf({ inks to listOf(model.gesture) }, { inks to model.gestures }, { turns(once(smooth(strokes))).mapNotNull(::path) to model.drawings })
            for (way in ways) way().let { (drawn, gestures) -> best = follow(drawn, gestures, model, best) }.also { if (best.let { it != null && it.score < SURE }) return best }
        }
        return best
    }

    /** Un rapprochement rapide avec une autre forme, dans l'ordre où l'élève a écrit. */
    private fun quick(form: Form, body: List<List<InkPoint>>): Match? = form.models.mapNotNull { model ->
        val lines = smooth(joined(body, model, model.joints.firstOrNull().orEmpty()))
        follow(listOfNotNull(path(lines), path(lines.asReversed().map { it.asReversed() })), listOf(model.gesture), model, null)
    }.minByOrNull { it.gap }

    /** Le meilleur couple d'un dessin et d'un geste, s'il fait mieux que [than]. */
    private fun follow(inks: List<Path>, gestures: List<Path>, model: Model, than: Match?): Match? = gestures.fold(than) { best, gesture ->
        // Le plus petit écart moyen n'est pas toujours le meilleur : un autre geste, à peine plus loin, peut n'avoir aucune partie fausse.
        var limit = best?.let { it.gap + 0.03 } ?: Double.MAX_VALUE
        var found: Pair<Path, Walk>? = null
        for (ink in inks) {
            val (fitted, cost) = fitted(ink, gesture)
            val walk = walk(fitted, gesture, limit - cost) ?: continue
            limit = walk.gap + cost
            found = fitted to walk
        }
        val match = found?.let { (ink, walk) -> match(ink, gesture, walk, limit - walk.gap, model) }
        if (match != null && (best == null || match.score < best.score)) match else best
    }

    private fun match(fitted: Path, gesture: Path, found: Walk, cost: Double, model: Model): Match {
        var ink = fitted
        var walk = found
        // Mis au mieux sur le modèle, un peu agrandi ou penché, le dessin est suivi une nouvelle fois.
        repeat(2) {
            val settled = settled(ink, gesture, walk)
            walk = walk(settled, gesture, walk.gap)?.also { ink = settled } ?: walk
        }
        val steps = walk.ink.size
        val gaps = DoubleArray(steps) { gap(ink, walk.ink[it], gesture, walk.model[it]) }
        val span = min(WORST, steps)
        val from = (0..steps - span).maxBy { i -> (i until i + span).sumOf { gaps[it] } }
        val lack = (walk.model[from + span - 1] - walk.model[from]) - (walk.ink[from + span - 1] - walk.ink[from])
        val shift = (0 until steps).map { (fitted.center.x + fitted.x[walk.ink[it]] * fitted.size) - (gesture.center.x + gesture.x[walk.model[it]] * gesture.size) }.average()
        return Match(model, walk.gap + cost, (from until from + span).sumOf { gaps[it] } / span, lack, shift)
    }

    /** L'écart de deux points mis ensemble : leur direction, de 0 à 1, et leur distance. */
    private fun gap(ink: Path, i: Int, model: Path, j: Int): Double {
        val x = ink.x[i] - model.x[j]
        val y = ink.y[i] - model.y[j]
        return (1 - ink.u[i] * model.u[j] - ink.v[i] * model.v[j]) / 2 + sqrt(x * x + y * y)
    }

    /** Deux tracés suivis ensemble : les points mis l'un avec l'autre, pas à pas, et leur écart moyen. */
    private class Walk(val gap: Double, val ink: IntArray, val model: IntArray)

    /**
     * Suit les deux tracés du premier point au dernier, sans jamais revenir en arrière ; une partie peut être jusqu'à trois fois plus longue dans l'un que dans l'autre. Le meilleur chemin
     * (« déformation temporelle dynamique »), ou rien s'il est moins bon que [limit].
     */
    private fun walk(ink: Path, model: Path, limit: Double): Walk? {
        val n = POINTS
        val none = Double.MAX_VALUE / 4
        val gaps = DoubleArray(n * n) { gap(ink, it / n, model, it % n) }
        val sums = DoubleArray(n * n) { none }
        val from = IntArray(n * n)
        fun at(i: Int, j: Int) = if (i < 0 || j < 0) none else sums[i * n + j]
        val most = min(limit, 9.0) * 2 * n
        sums[0] = 2 * gaps[0]
        for (i in 0 until n) {
            var least = none
            for (j in 0 until n) {
                val k = i * n + j
                if (k > 0) {
                    val here = gaps[k]
                    var sum = at(i - 1, j - 1) + 2 * here
                    var step = 1
                    if (j >= 1) (at(i - 1, j - 2) + 2 * gaps[k - 1] + here).let { if (it < sum) { sum = it; step = 2 } }
                    if (i >= 1) (at(i - 2, j - 1) + 2 * gaps[k - n] + here).let { if (it < sum) { sum = it; step = 3 } }
                    if (j >= 2) (at(i - 1, j - 3) + 2 * gaps[k - 2] + gaps[k - 1] + here).let { if (it < sum) { sum = it; step = 4 } }
                    if (i >= 2) (at(i - 3, j - 1) + 2 * gaps[k - 2 * n] + gaps[k - n] + here).let { if (it < sum) { sum = it; step = 5 } }
                    sums[k] = sum
                    from[k] = step
                }
                least = min(least, sums[k])
            }
            // Un pas saute au plus deux lignes : si les trois dernières dépassent déjà la limite, la suite aussi.
            if (i >= 2 && least > most && (1..2).all { b -> (0 until n).all { sums[(i - b) * n + it] > most } }) return null
        }
        val total = sums[n * n - 1]
        if (total >= most) return null
        val a = mutableListOf<Int>()
        val b = mutableListOf<Int>()
        var i = n - 1
        var j = n - 1
        while (i >= 0 && j >= 0) {
            a += i
            b += j
            when (from[i * n + j]) {
                0 -> break
                1 -> { i--; j-- }
                2 -> { a += i; b += j - 1; i--; j -= 2 }
                3 -> { a += i - 1; b += j; i -= 2; j-- }
                4 -> { a += i; b += j - 1; a += i; b += j - 2; i--; j -= 3 }
                else -> { a += i - 1; b += j; a += i - 2; b += j; i -= 3; j-- }
            }
        }
        return Walk(total / (2 * n), a.asReversed().toIntArray(), b.asReversed().toIntArray())
    }

    /** Le dessin mis aux proportions du modèle, dans une limite, et ce que cela coûte : une main large reste juste, une lettre trois fois trop large ne l'est plus. */
    private fun fitted(ink: Path, model: Path): Pair<Path, Double> {
        // Le rapport de la largeur à la hauteur, adouci : un alif penché est bien plus large qu'un alif droit, et reste un alif.
        fun wide(f: Double) = (model.x.span() + f) / (model.y.span() + f) / ((ink.x.span() + f) / (ink.y.span() + f))
        val k = sqrt(wide(0.08).coerceIn(1 / 1.6, 1.6))
        val size = max(ink.x.span() * k, ink.y.span() / k)
        return ink.moved(k, 0.0, 0.0, 1 / k, 1 / size) to 0.15 * max(0.0, abs(ln(wide(0.2))) - 0.35)
    }

    /** Ce tracé, agrandi ou penché ; ([ax], [ay]), son point fixe, se pose en ([bx], [by]). */
    private fun Path.moved(a: Double, b: Double, c: Double, e: Double, size: Double = 1.0, ax: Double = 0.0, ay: Double = 0.0, bx: Double = 0.0, by: Double = 0.0): Path {
        val long = DoubleArray(POINTS) { max(sqrt((a * u[it] + b * v[it]).let { d -> d * d } + (c * u[it] + e * v[it]).let { d -> d * d }), 1e-9) }
        return Path(
            DoubleArray(POINTS) { (a * (x[it] - ax) + b * (y[it] - ay)) * size + bx }, DoubleArray(POINTS) { (c * (x[it] - ax) + e * (y[it] - ay)) * size + by },
            DoubleArray(POINTS) { (a * u[it] + b * v[it]) / long[it] }, DoubleArray(POINTS) { (c * u[it] + e * v[it]) / long[it] }, center, this.size,
        )
    }

    /** Le dessin posé au mieux sur le modèle, point sur point : déplacé, un peu agrandi, un peu penché. */
    private fun settled(ink: Path, model: Path, walk: Walk): Path {
        val n = walk.ink.size
        val ax = walk.ink.sumOf { ink.x[it] } / n
        val ay = walk.ink.sumOf { ink.y[it] } / n
        val bx = walk.model.sumOf { model.x[it] } / n
        val by = walk.model.sumOf { model.y[it] } / n
        // Moindres carrés, retenus : sans bonne raison, le dessin garde sa forme.
        val hold = 0.028 * n
        var xx = hold; var xy = 0.0; var yy = hold
        var ux = hold; var uy = 0.0; var vx = 0.0; var vy = hold
        for (k in 0 until n) {
            val px = ink.x[walk.ink[k]] - ax
            val py = ink.y[walk.ink[k]] - ay
            val qx = model.x[walk.model[k]] - bx
            val qy = model.y[walk.model[k]] - by
            xx += px * px; xy += px * py; yy += py * py
            ux += px * qx; uy += py * qx; vx += px * qy; vy += py * qy
        }
        val d = xx * yy - xy * xy
        val a = (yy * ux - xy * uy) / d
        val b = (xx * uy - xy * ux) / d
        val c = (yy * vx - xy * vy) / d
        val e = (xx * vy - xy * vx) / d
        return ink.moved(a, b, c, e, 1.0, ax, ay, bx, by)
    }

    // ---------------------------------------------------------------- les gestes

    /** Tous les ordres et tous les sens où l'on a pu faire ces traits, trois au plus. */
    private fun <T> orders(strokes: List<List<T>>): List<List<List<T>>> =
        if (strokes.isEmpty()) listOf(emptyList())
        else strokes.indices.flatMap { i -> orders(strokes.filterIndexed { j, _ -> j != i }).flatMap { rest -> listOf(listOf(strokes[i]) + rest, listOf(strokes[i].asReversed()) + rest) } }

    /** Les ordres les plus naturels de ces morceaux : tous, s'il y en a peu ; sinon celui du dessin, dans un sens ou dans l'autre. */
    private fun turns(pieces: List<List<InkPoint>>): List<List<List<InkPoint>>> = when {
        pieces.size < 3 -> orders(pieces)
        pieces.size == 3 -> listOf(listOf(0, 1, 2), listOf(0, 2, 1), listOf(1, 0, 2), listOf(1, 2, 0), listOf(2, 0, 1), listOf(2, 1, 0)).map { o -> o.map { pieces[it] } }
        else -> listOf(pieces)
    }.let { l -> if (pieces.size < 3) l else l + l.map { o -> o.asReversed().map { it.asReversed() } } }

    /** Trois traits au plus : ceux qui se suivent de plus près n'en font qu'un, le doigt s'est levé en route. */
    private fun chained(strokes: List<List<InkPoint>>): List<List<InkPoint>> {
        val left = strokes.toMutableList()
        while (left.size > 3) {
            val (a, b) = left.indices.flatMap { i -> left.indices.filter { it != i }.flatMap { j -> listOf(left[i], left[i].asReversed()).flatMap { p -> listOf(left[j], left[j].asReversed()).map { Triple(p to it, i, j) } } } }
                .minBy { (pair, _, _) -> hypot((pair.first.last().x - pair.second.first().x).toDouble(), (pair.first.last().y - pair.second.first().y).toDouble()) }
                .let { (pair, i, j) -> pair to setOf(i, j) }
            val rest = left.filterIndexed { i, _ -> i !in b }
            left.clear()
            left += rest
            left += listOf(a.first + a.second)
        }
        return left
    }

    /** Les boucles d'un trait : il repasse au même endroit après avoir fait le tour d'une vraie surface. */
    private fun loops(s: List<InkPoint>): List<IntRange> {
        val size = box(s).size
        val far = far(s)
        val out = mutableListOf<IntRange>()
        var i = 0
        while (i < s.size - 4) {
            val end = (i + 4 until s.size).lastOrNull { j ->
                hypot((s[i].x - s[j].x).toDouble(), (s[i].y - s[j].y).toDouble()) < max(30.0, 0.06 * size) && far[j] - far[i] > 0.35 * size && area(s.subList(i, j + 1)) > 0.012 * size * size
            }
            if (end == null) i++
            else {
                out += i..end
                i = end
            }
        }
        return out
    }

    private fun area(s: List<InkPoint>): Double = abs(s.indices.sumOf { i -> s[(i + 1) % s.size].let { b -> (s[i].x * b.y - b.x * s[i].y).toDouble() } }) / 2

    /** Les endroits où la plume revient sur ses pas : le début du chemin doublé, le demi-tour, la fin. */
    private fun returns(s: List<InkPoint>): List<Triple<Int, Int, Int>> = (2 until s.size - 2).mapNotNull { c ->
        val ux = (s[c].x - s[c - 1].x).toDouble()
        val uy = (s[c].y - s[c - 1].y).toDouble()
        val vx = (s[c + 1].x - s[c].x).toDouble()
        val vy = (s[c + 1].y - s[c].y).toDouble()
        if ((ux * vx + uy * vy) / max(hypot(ux, uy) * hypot(vx, vy), 1e-6) > -0.5) return@mapNotNull null
        var k = 1
        while (c - k - 1 >= 0 && c + k + 1 < s.size && (c + 1 until min(s.size, c + k + 4)).minOf { hypot((s[c - k - 1].x - s[it].x).toDouble(), (s[c - k - 1].y - s[it].y).toDouble()) } < 26) k++
        if (k >= 2) Triple(c - k, c, c + k) else null
    }

    /** Les mêmes traits, une boucle, ou deux, faites dans l'autre sens. */
    private fun reversals(strokes: List<List<InkPoint>>): List<List<List<InkPoint>>> {
        val main = strokes.maxBy(::length)
        val loops = loops(main).take(2)
        return (1 until (1 shl loops.size)).map { turned ->
            val s = main.toMutableList()
            loops.forEachIndexed { n, r -> if (turned shr n and 1 == 1) main.slice(r).asReversed().forEachIndexed { i, p -> s[r.first + i] = p } }
            strokes.map { if (it === main) s else it }
        }
    }

    /** Les gestes qui donnent le même dessin que ces traits (docs/alphabet.md § 9). */
    private fun variants(strokes: List<List<InkPoint>>): List<List<List<InkPoint>>> {
        val main = strokes.maxBy(::length)
        val size = box(strokes.flatten()).size
        fun with(s: List<InkPoint>, more: List<List<InkPoint>> = emptyList()) = strokes.map { if (it === main) s else it } + more
        fun without(gaps: List<Triple<Int, Int, Int>>) = main.filterIndexed { i, _ -> gaps.none { i > it.first && i < it.third } }
        val out = mutableListOf<List<List<InkPoint>>>()
        out += reversals(strokes)
        // Un petit retour à plat, à la pointe droite de ج ح خ : on s'en passe souvent. Une dent, elle, s'ajoute parfois après coup.
        val returns = returns(main)
        val flat = returns.filter { (a, c) -> abs(main[c].x - main[a].x) > 3 * abs(main[c].y - main[a].y) && abs(main[c].x - main[a].x) < 0.36 * size }
        val teeth = returns - flat.toSet()
        if (flat.isNotEmpty()) out += with(without(flat))
        flat.singleOrNull()?.let { out += with(rounded(main, it, 0.18 * size)) }
        if (teeth.size in 1..2 && strokes.size + teeth.size <= 3) {
            for (gaps in listOf(teeth, returns).distinct()) out += with(without(gaps), teeth.map { main.subList(it.first, it.second + 1) })
            // Le doigt se lève, et l'aller ou le retour manque : la tête de ـحـ, faite après le trait qui y monte.
            val tooth = teeth.singleOrNull()
            if (tooth != null) for (s in listOf(main.indices.toList(), main.indices.filter { i -> flat.none { i > it.first && i < it.third } })) {
                fun part(r: IntRange) = s.filter { it in r }.map { main[it] }
                out += with(part(0..tooth.first), listOf(part(tooth.second..main.lastIndex)))
                out += with(part(0..tooth.second), listOf(part(tooth.third..main.lastIndex)))
            }
        }
        // Deux traits faits d'un seul geste, dans l'autre ordre ou dans l'autre sens.
        if (strokes.size == 2) out += orders(strokes).filter { it != strokes }
        return out
    }

    /** La pointe droite de ج ح خ, arrondie : la tête y redescend, et le ventre part plus bas ([drop]). Bien des mains l'écrivent ainsi (dessin de l'utilisateur, 1er janvier). */
    private fun rounded(s: List<InkPoint>, tip: Triple<Int, Int, Int>, drop: Double): List<InkPoint> {
        val (from, turn) = tip
        val left = (turn until s.size).minBy { s[it].x }
        fun share(i: Int, start: Int): Double = ((s[i].x - s[start].x) / (s[turn].x - s[start].x).toDouble()).coerceIn(0.0, 1.0)
        return s.mapIndexed { i, p ->
            val part = if (i < from || i > left) 0.0 else if (i <= turn) share(i, from).let { it * it } else share(i, left)
            InkPoint(p.x, (p.y + drop * part).toFloat())
        }
    }

    /** Une boucle peut commencer n'importe où, et tourner dans les deux sens : un `و` se commence souvent en haut, comme un 9. */
    private fun restarts(strokes: List<List<InkPoint>>, attached: Boolean): List<List<List<InkPoint>>> {
        val main = strokes.maxBy(::length)
        val size = box(main).size

        // La petite pointe où la plume se pose (le haut du `ه`) ne se voit plus quand on commence ailleurs ; le trait qui attache la lettre, si.
        fun least(first: Boolean) = if (first && !attached) 0.25 else 0.05
        val others = strokes.filter { it !== main }
        return loops(main).flatMap { r ->
            val loop = main.slice(r)
            val before = main.take(r.first + 1)
            val after = main.drop(r.last)
            (0 until 8).flatMap { q ->
                val start = q * (loop.size - 1) / 8
                val turn = loop.drop(start) + loop.drop(1).take(start)
                listOf(turn, turn.asReversed()).map { listOf(before, it, after).filter { s -> length(s) > least(s === before) * size } + others }
            }
        }
    }

    // ---------------------------------------------------------------- les tracés

    /** Les traits adoucis : une main tremble, un doigt accroche. Leurs bouts ne bougent pas. */
    private fun smooth(strokes: List<List<InkPoint>>): List<List<InkPoint>> {
        val step = max(box(strokes.flatten()).size, 1.0) / 100
        return strokes.filter { it.size > 1 }.ifEmpty { strokes }.map { s ->
            val e = even(s, step)
            if (e.size < 4) e else e.indices.map { i ->
                val hold = min(1.0, min(i, e.size - 1 - i) / 7.0)
                var x = 0.0
                var y = 0.0
                for (k in SOFT.indices) e[(i + k - SOFT.size / 2).coerceIn(0, e.size - 1)].let { x += SOFT[k] * it.x; y += SOFT[k] * it.y }
                InkPoint((e[i].x * (1 - hold) + x * hold).toFloat(), (e[i].y * (1 - hold) + y * hold).toFloat())
            }
        }
    }

    /** Un seul tracé pour tous ces traits, à la suite ; nul s'il est trop court pour être lu. */
    private fun path(lines: List<List<InkPoint>>): Path? {
        val box = box(lines.flatten())
        val size = max(box.size, 1.0)
        val fars = lines.map(::far)
        val total = fars.sumOf { it.last() }
        if (total < 60) return null
        val x = DoubleArray(POINTS)
        val y = DoubleArray(POINTS)
        val u = DoubleArray(POINTS)
        val v = DoubleArray(POINTS)
        var line = 0
        var before = 0.0
        for (n in 0 until POINTS) {
            val t = (n + 0.5) * total / POINTS
            while (line < lines.size - 1 && t >= before + fars[line].last()) before += fars[line++].last()
            val s = lines[line]
            val far = fars[line]
            fun at(d: Double): InkPoint {
                val i = far.binary(d.coerceIn(0.0, far.last())).coerceIn(1, s.size - 1)
                val k = ((d.coerceIn(0.0, far.last()) - far[i - 1]) / max(far[i] - far[i - 1], 1e-9)).toFloat()
                return InkPoint(s[i - 1].x + (s[i].x - s[i - 1].x) * k, s[i - 1].y + (s[i].y - s[i - 1].y) * k)
            }
            val here = at(t - before)
            val back = at(t - before - 0.02 * size)
            val next = at(t - before + 0.02 * size)
            x[n] = here.x.toDouble()
            y[n] = here.y.toDouble()
            val long = max(hypot((next.x - back.x).toDouble(), (next.y - back.y).toDouble()), 1e-9)
            u[n] = (next.x - back.x) / long
            v[n] = (next.y - back.y) / long
        }
        val cx = (x.min() + x.max()) / 2
        val cy = (y.min() + y.max()) / 2
        val whole = max(max(x.span(), y.span()), 1.0)
        return Path(DoubleArray(POINTS) { (x[it] - cx) / whole }, DoubleArray(POINTS) { (y[it] - cy) / whole }, u, v, InkPoint(cx.toFloat(), cy.toFloat()), whole)
    }

    /** Les mêmes traits, sans ce qui repasse sur de l'encre déjà posée : le haut d'une dent, une boucle qu'on ferme deux fois. */
    private fun once(lines: List<List<InkPoint>>): List<List<InkPoint>> {
        val size = max(box(lines.flatten()).size, 1.0)
        val again = 0.065 * size
        val out = mutableListOf<MutableList<InkPoint>>()
        val kept = mutableListOf<Triple<InkPoint, Double, Double>>()
        var walked = 0.0
        for (line in lines) {
            val even = even(line, size / 50)
            var piece = mutableListOf<InkPoint>()
            even.forEachIndexed { i, p ->
                val a = even[max(0, i - 1)]
                val b = even[min(even.size - 1, i + 1)]
                val turn = atan2((b.y - a.y).toDouble(), (b.x - a.x).toDouble())
                walked += size / 50
                if (kept.any { (q, angle, far) -> walked - far > 3 * again && hypot((q.x - p.x).toDouble(), (q.y - p.y).toDouble()) < again && abs(sin(angle - turn)) < 0.5 }) {
                    if (piece.isNotEmpty()) out += piece
                    piece = mutableListOf()
                } else {
                    piece += p
                    kept += Triple(p, turn, walked)
                }
            }
            if (piece.isNotEmpty()) out += piece
            walked += 3 * again
        }
        return out.filter { length(it) > 0.06 * size }.ifEmpty { lines }
    }

    /** Un point tous les [step] le long d'un trait, ses deux bouts compris. */
    private fun even(s: List<InkPoint>, step: Double): List<InkPoint> {
        val far = far(s)
        val n = max(1, (far.last() / step).roundToInt())
        var i = 1
        return if (s.size < 2) listOf(s[0], s[0]) else List(n + 1) { k ->
            val d = far.last() * k / n
            while (i < s.size - 1 && far[i] < d) i++
            val part = ((d - far[i - 1]) / max(far[i] - far[i - 1], 1e-9)).coerceIn(0.0, 1.0).toFloat()
            InkPoint(s[i - 1].x + (s[i].x - s[i - 1].x) * part, s[i - 1].y + (s[i].y - s[i - 1].y) * part)
        }
    }

    /** La distance de chaque point au départ, le long du trait. */
    private fun far(s: List<InkPoint>): DoubleArray {
        val out = DoubleArray(s.size)
        for (i in 1 until s.size) out[i] = out[i - 1] + hypot((s[i].x - s[i - 1].x).toDouble(), (s[i].y - s[i - 1].y).toDouble())
        return out
    }

    /** Le premier rang où la distance atteint [d]. */
    private fun DoubleArray.binary(d: Double): Int {
        var low = 0
        var high = size - 1
        while (low < high) ((low + high) / 2).let { if (this[it] < d) low = it + 1 else high = it }
        return low
    }

    private fun DoubleArray.span(): Double = max() - min()
    private fun box(s: List<InkPoint>) = Box(s.minOf { it.x }.toDouble(), s.minOf { it.y }.toDouble(), s.maxOf { it.x }.toDouble(), s.maxOf { it.y }.toDouble())
    private fun length(s: List<InkPoint>): Double = far(s).last()

    private companion object {
        const val POINTS = 64

        /** Les deux côtés où une lettre s'attache : le sens où l'on entre dans la lettre depuis ce bout. */
        const val LEFT = 1
        const val RIGHT = -1

        /** La hauteur où s'attachent toutes les lettres du cours. */
        const val JOINT = -37.0

        /** En dessous, c'est bien elle ; en dessous de [SURE], inutile de chercher un autre geste ; au-delà de [LOST], on ne sait plus dire quelle partie ne va pas. */
        const val GOOD = 0.2
        const val SURE = 0.12
        const val LOST = 0.5

        /** La plus mauvaise partie : un septième du tracé. */
        const val WORST = 9

        /** `ا`, `ل`, `ك`, `ط` montent jusqu'à la ligne du haut. */
        const val TALL = Ruling.TOP * 0.9
        const val MARK_SIZE = 330.0

        /** Une moyenne en cloche sur 21 points. */
        val SOFT = List(21) { exp(-(it - 10) * (it - 10) / 24.5) }.let { s -> s.map { it / s.sum() }.toDoubleArray() }
        val SIDES = mapOf(0 to InkFault.DOTS_ABOVE, 1 to InkFault.DOTS_INSIDE, 2 to InkFault.DOTS_BELOW)
    }
}
