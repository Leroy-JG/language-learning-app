package io.github.leroyjg.arabe.reading

import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TraceFollowerTest {
    private val shapes: Map<String, LetterShape> by lazy {
        val traced = readingCourse.letters.flatMap { l -> l.forms.map { it.trace } }.toSet()
        readingCourse.shapes.filterKeys { it in traced }
    }

    /** Un doigt qui suit [path] à [step] près, avec un tremblement de [shake]. */
    private fun follow(f: TraceFollower, path: PenPath, step: Float, shake: Float) {
        assertTrue(f.down(path.points.first().x, path.points.first().y))
        val stroke = f.stroke
        var s = 0f
        while (s <= path.length + step && f.stroke == stroke) {
            val p = path.point(s)
            f.move(p.x + shake * sin(s / 37), p.y + shake * cos(s / 53))
            s += step
        }
        f.up()
    }

    @Test
    fun `un doigt un peu tremblant termine toutes les lettres`() {
        for ((key, shape) in shapes) for (tolerance in TOLERANCES) for (step in listOf(6f, 20f)) {
            val f = TraceFollower(shape, tolerance)
            f.paths.forEachIndexed { i, path ->
                follow(f, path, step, shake = tolerance * 0.23f)
                assertEquals(i + 1, f.stroke, "$key : trait $i arrêté à ${f.reached.toInt()} sur ${path.length.toInt()} (pas de $step, écart $tolerance)")
            }
            assertTrue(f.strokesDone, key)
            assertEquals(f.dots.isEmpty(), f.done, key)
            f.dots.forEach { assertTrue(f.down(it.x + 12, it.y - 12), "$key : point") }
            assertTrue(f.done, key)
        }
    }

    @Test
    fun `à l'envers, l'encre n'avance pas jusqu'au bout`() {
        for ((key, shape) in shapes) for (tolerance in TOLERANCES) {
            val f = TraceFollower(shape, tolerance)
            val path = f.paths.first()
            // Trop court, ou qui revient sur lui-même : l'envers et l'endroit se confondent.
            val end = path.points.last()
            val start = path.points.first()
            if (kotlin.math.hypot(end.x - start.x, end.y - start.y) < 260) continue
            assertFalse(f.down(end.x, end.y), "$key : on ne part pas de la fin")
            var s = path.length
            while (s >= 0) {
                val p = path.point(s)
                f.move(p.x, p.y)
                s -= 10
            }
            assertEquals(0, f.stroke, key)
            assertEquals(0f, f.reached, key)
        }
    }

    @Test
    fun `un doigt parti ailleurs arrête l'encre, puis reprend où elle s'est arrêtée`() {
        val shape = shapes.getValue("ب.seule")
        val f = TraceFollower(shape, TOLERANCE)
        val path = f.paths.single()
        f.down(path.points.first().x, path.points.first().y)
        var s = 0f
        while (s < path.length / 2) {
            path.point(s).let { f.move(it.x, it.y) }
            s += 10
        }
        val half = f.reached
        assertTrue(half > path.length / 3)
        f.move(path.point(half).x, path.point(half).y - 400)
        assertEquals(half, f.reached)
        f.up()
        assertFalse(f.down(path.points.first().x, path.points.first().y), "reprendre au début ne sert à rien")
        assertTrue(f.down(path.point(half).x, path.point(half).y))
        while (s <= path.length + 10) {
            path.point(s).let { f.move(it.x, it.y) }
            s += 10
        }
        assertTrue(f.strokesDone)
        assertFalse(f.done, "il reste le point")
        assertFalse(f.down(0f, 0f))
        assertTrue(f.down(f.dots.single().x, f.dots.single().y))
        assertTrue(f.done)
    }

    @Test
    fun `on ne saute pas une dent`() {
        // Le sīn : un demi-tour en haut de chaque dent ; en ligne droite sous les dents, l'encre s'arrête au premier.
        val f = TraceFollower(shapes.getValue("س.debut"), TOLERANCE)
        val path = f.paths.single()
        assertTrue(path.turns.size >= 2, "${path.turns}")
        val a = path.points.first()
        val b = path.points.last()
        f.down(a.x, a.y)
        for (i in 0..200) f.move(a.x + (b.x - a.x) * i / 200, a.y + (b.y - a.y) * i / 200)
        assertFalse(f.strokesDone)
    }

    @Test
    fun `la plume est à sa place à chaque distance`() {
        val path = PenPath(listOf(listOf(0, 0, 20), listOf(100, 0, 40), listOf(100, 100, 40)))
        assertEquals(200f, path.length)
        assertEquals(PenPoint(50f, 0f, 30f), path.point(50f))
        assertEquals(PenPoint(100f, 50f, 40f), path.point(150f))
        assertEquals(PenPoint(0f, 0f, 20f), path.point(-5f))
        assertEquals(PenPoint(100f, 100f, 40f), path.point(999f))
        assertEquals(emptyList(), path.turns)
        assertEquals(listOf(100f), PenPath(listOf(listOf(0, 0, 20), listOf(100, 0, 20), listOf(0, 5, 20))).turns.map { kotlin.math.round(it) })
    }

    private companion object {
        /** L'écart permis dans l'app : 25 dp, à l'échelle d'une lettre en grand. */
        const val TOLERANCE = 25f / 0.46f

        /** Le même, pour une petite hamza vue de près et pour la lettre la plus haute. */
        val TOLERANCES = listOf(25f / 0.72f, TOLERANCE, 25f / 0.26f)
    }
}
