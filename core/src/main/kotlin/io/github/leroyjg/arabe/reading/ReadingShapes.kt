package io.github.leroyjg.arabe.reading

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.hypot

/**
 * Le dessin d'une forme de lettre, tiré de la police de l'app (`tools/lire/traces.py`) : son contour, puis ses traits dans l'ordre et
 * dans le sens où on l'écrit à la main. Unités de la police, vers le bas ; la ligne d'écriture est à 0.
 */
@Serializable
data class LetterShape(
    @SerialName("contour") val outline: String,
    /** Gauche, haut, largeur, hauteur. */
    @SerialName("cadre") val frame: List<Int>,
    /** Chaque trait : des points `[x, y, demi-épaisseur]`. */
    @SerialName("traits") val strokes: List<List<List<Int>>>,
    /** Les points de la lettre `[x, y, taille]`, posés après les traits. */
    @SerialName("points") val dots: List<List<Int>> = emptyList(),
    /** Le dessin de la police, quand la main fait autrement (la boucle de `ـمـ` et de `ـم`) ; les deux sont justes. */
    @SerialName("imprime") val printed: LetterShape? = null,
) {
    /** Son corps passe sous la ligne d'écriture (`ن`, `ر`, `ج`…). Une hamza posée sous un alif ne compte pas, ni la boucle qu'on fait à la main sous `ـمـ`. */
    val goesBelow: Boolean
        get() = printed?.goesBelow ?: strokes.any { s -> s.maxOf { it[1] } > Ruling.TAILS / 3 && s.maxOf { it[1] } - s.minOf { it[1] } > -Ruling.BODY * 0.6f }
}

/**
 * Les lignes d'un cahier d'écriture arabe, dans les unités des lettres (docs/alphabet.md § 8). Elles sont mesurées sur elles : un alif monte
 * de deux interlignes, le corps des petites lettres en occupe un, les queues descendent jusqu'à la ligne du bas.
 */
object Ruling {
    /** Le haut de `ا`, `ل`, `ك`, `ط`. */
    const val TOP = -671f

    /** Le haut du corps de `ر`, `س`, `ح`, `م`, `و`. */
    const val BODY = -340f

    /** La ligne où l'on écrit. */
    const val BASE = 0f

    /** Le bas de `ن`, `ق`, `ي`, `ج`, `ع`. */
    const val TAILS = 280f
    val LINES = listOf(TOP, BODY, BASE, TAILS)
}

/** Un mot dessiné lettre par lettre, pour en colorer sans casser la liaison : une seule, ou une sur deux dans un mot à écrire. */
@Serializable
data class WordShape(
    @SerialName("cadre") val frame: List<Int>,
    /** Le contour de tout le mot, sans la lettre mise en avant. */
    @SerialName("reste") val rest: String,
    /** Le contour de la lettre mise en avant, ses points compris. */
    @SerialName("lettre") val letter: String,
    /** Les voyelles et les autres signes, à part dans un mot à écrire. */
    @SerialName("signes") val signs: String = "",
)

/** La bouche en coupe (`tools/lire/bouche.py`). */
@Serializable
data class Mouth(
    @SerialName("cadre") val frame: List<Int>,
    @SerialName("fixe") val fixed: Map<String, String>,
    @SerialName("langues") val tongues: Map<String, List<List<Int>>>,
    @SerialName("epiglotte") val epiglottis: Map<String, List<List<Int>>>,
    @SerialName("air") val air: Map<String, List<List<Int>>>,
    @SerialName("lettres") val letters: Map<String, MouthPosition>,
) {
    fun epiglottisFor(tongue: String): List<List<Int>> = epiglottis[tongue] ?: epiglottis.getValue(REST)

    companion object {
        const val REST = "repos"
    }
}

@Serializable
data class MouthPosition(
    @SerialName("langue") val tongue: String,
    @SerialName("air") val air: String,
    @SerialName("geste") val gesture: MouthGesture,
    /** La gorge vibre ; nul quand on n'en dit rien (les anciens et l'usage actuel ne s'accordent pas). */
    @SerialName("voix") val voiced: Boolean? = null,
    /** Où ça se passe : `[x, y, rayon]`. */
    val zones: List<List<Int>>,
    @SerialName("mot") val place: String,
)

@Serializable
enum class MouthGesture {
    /** L'air passe en frottant. */
    @SerialName("souffle") BREATH,

    /** L'air est bloqué, puis lâché. */
    @SerialName("arret") STOP,

    /** La pointe de la langue bat. */
    @SerialName("tape") TAP,
}

/** Un point du chemin d'un trait, avec la largeur de la plume à cet endroit. */
data class PenPoint(val x: Float, val y: Float, val radius: Float)

/** Un trait mesuré : sa longueur, et la place de la plume à chaque distance du départ. */
class PenPath(points: List<List<Int>>) {
    val points: List<PenPoint> = points.map { PenPoint(it[0].toFloat(), it[1].toFloat(), it[2].toFloat()) }

    private val at = FloatArray(points.size)
    val length: Float

    /** Distances où la plume repart en arrière (le haut d'une dent) : on y va jusqu'au bout avant de revenir. */
    val turns: List<Float>

    init {
        val p = this.points
        for (i in 1 until p.size) at[i] = at[i - 1] + hypot(p[i].x - p[i - 1].x, p[i].y - p[i - 1].y)
        length = at.lastOrNull() ?: 0f
        turns = (1 until p.size - 1).filter { i ->
            val ax = p[i].x - p[i - 1].x
            val ay = p[i].y - p[i - 1].y
            val bx = p[i + 1].x - p[i].x
            val by = p[i + 1].y - p[i].y
            val d = hypot(ax, ay) * hypot(bx, by)
            d > 0f && (ax * bx + ay * by) / d < TURN_COSINE
        }.map { at[it] }
    }

    /** La plume à la distance [s] du départ. */
    fun point(s: Float): PenPoint {
        val p = points
        if (s <= 0f || p.size < 2) return p.first()
        if (s >= length) return p.last()
        var i = at.toList().binarySearch(s)
        if (i >= 0) return p[i]
        i = -i - 1
        val t = (s - at[i - 1]) / (at[i] - at[i - 1])
        val a = p[i - 1]
        val b = p[i]
        return PenPoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.radius + (b.radius - a.radius) * t)
    }

    /** Le cadre du trait, encre comprise : gauche, haut, largeur, hauteur. */
    val frame: List<Float> by lazy {
        val left = this.points.minOf { it.x - it.radius }
        val top = this.points.minOf { it.y - it.radius }
        listOf(left, top, this.points.maxOf { it.x + it.radius } - left, this.points.maxOf { it.y + it.radius } - top)
    }

    /** Le premier demi-tour après [s], ou la fin du trait. */
    fun nextStop(s: Float): Float = turns.firstOrNull { it > s + 0.5f } ?: length

    private companion object {
        const val TURN_COSINE = -0.35f
    }
}

/**
 * Suit le doigt le long d'une lettre : l'encre n'avance que dans le bon sens, d'un trait au suivant. Rien n'est compté faux : un doigt
 * qui s'écarte arrête l'encre, et il suffit de revenir là où elle s'est arrêtée. [tolerance] : l'écart permis, en unités du dessin (elle
 * change quand le dessin s'agrandit : le doigt, lui, garde sa taille).
 */
class TraceFollower(shape: LetterShape, var tolerance: Float) {
    val paths: List<PenPath> = shape.strokes.map { PenPath(it) }
    val dots: List<PenPoint> = shape.dots.map { PenPoint(it[0].toFloat(), it[1].toFloat(), it[2].toFloat()) }

    /** Le trait en cours ; égal au nombre de traits quand il ne reste que les points. */
    var stroke: Int = 0
        private set

    /** Jusqu'où l'encre est allée sur ce trait. */
    var reached: Float = 0f
        private set
    val placed: MutableSet<Int> = mutableSetOf()

    private var following = false

    val strokesDone: Boolean get() = stroke >= paths.size
    val done: Boolean get() = strokesDone && placed.size == dots.size

    /** Où poser le doigt maintenant ; nul quand les traits sont finis. */
    val next: PenPoint? get() = paths.getOrNull(stroke)?.point(reached)

    /** Le doigt se pose. Rend vrai s'il est au bon endroit. */
    fun down(x: Float, y: Float): Boolean {
        if (strokesDone) {
            val i = dots.indices.filter { it !in placed }.minByOrNull { hypot(dots[it].x - x, dots[it].y - y) } ?: return false
            val near = hypot(dots[i].x - x, dots[i].y - y) <= tolerance * DOT_REACH
            if (near) placed += i
            return near
        }
        val p = paths[stroke].point(reached)
        following = hypot(p.x - x, p.y - y) <= tolerance * START_REACH
        if (following) move(x, y)
        return following
    }

    /** Le doigt avance. Rend vrai si l'encre a avancé. */
    fun move(x: Float, y: Float): Boolean {
        if (!following || strokesDone) return false
        val path = paths[stroke]
        // On ne franchit un demi-tour qu'une fois arrivé tout près de lui : sinon on sauterait la dent.
        val stop = path.nextStop(reached)
        val limit = minOf(reached + tolerance * LOOK_AHEAD, if (stop - reached <= tolerance * TURN_REACH) path.length else stop)
        var best = -1f
        var bestGap = tolerance
        var s = reached
        while (s <= limit) {
            val p = path.point(s)
            val gap = hypot(p.x - x, p.y - y)
            if (gap < bestGap) {
                bestGap = gap
                best = s
            }
            s += STEP
        }
        if (best <= reached) return false
        reached = best
        if (path.length - reached <= tolerance * END_REACH) {
            stroke++
            reached = 0f
            following = false
        }
        return true
    }

    fun up() {
        following = false
    }

    private companion object {
        const val STEP = 4f
        const val START_REACH = 1.25f
        const val DOT_REACH = 1.5f
        const val LOOK_AHEAD = 1.8f
        const val TURN_REACH = 0.6f
        const val END_REACH = 0.55f
    }
}
