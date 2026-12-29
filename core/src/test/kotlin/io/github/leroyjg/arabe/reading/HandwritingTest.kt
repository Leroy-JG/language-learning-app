package io.github.leroyjg.arabe.reading

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Des mains simulées : plus grandes ou plus petites, penchées, tremblantes, aux coins arrondis, aux bouts trop courts, qui posent les
 * points à côté. Ce ne sont pas de vraies écritures : les seuils gardent de la marge, et le doute revient à l'élève.
 */
class HandwritingTest {
    private val course get() = readingCourse
    private val reader by lazy { Handwriting(course) }
    private val all = course.letters.map { it.id }.toSet()
    private val keys = course.letters.flatMap { l -> l.forms.map { it.trace } }

    private class Hand(val body: List<List<InkPoint>>, val dots: List<List<InkPoint>>) {
        val strokes get() = body + dots
    }

    private fun Random.between(a: Double, b: Double) = a + (b - a) * nextDouble()

    private fun write(key: String, r: Random, force: Double): Hand {
        val shape = course.shapes.getValue(key)
        val points = shape.strokes.flatten()
        val cx = points.map { it[0] }.average()
        val cy = points.map { it[1] }.average()
        val size = max(points.maxOf { it[0] } - points.minOf { it[0] }, points.maxOf { it[1] } - points.minOf { it[1] }).toDouble()
        val sx = exp(r.between(-.33, .33) * force)
        val sy = exp(r.between(-.33, .33) * force)
        val turn = r.between(-9.0, 9.0) * force * PI / 180
        val lean = r.between(-.18, .18) * force
        val shake = r.between(.008, .045) * force * size
        val phase = List(4) { r.between(0.0, 2 * PI) }
        val wave = List(4) { 2 * PI * r.between(1.2, 4.0) / size }
        val ox = r.between(-90.0, 90.0) * force
        val oy = r.between(-70.0, 70.0) * force
        fun move(px: Double, py: Double, trembling: Boolean): InkPoint {
            var x = px - cx
            var y = py - cy
            if (trembling) {
                val u = x + y * .7
                val v = y - x * .4
                x += shake * (sin(wave[0] * u + phase[0]) + .6 * sin(wave[1] * v + phase[1]))
                y += shake * (sin(wave[2] * v + phase[2]) + .6 * sin(wave[3] * u + phase[3]))
            }
            x = x * sx + y * lean
            y *= sy
            return InkPoint((x * cos(turn) - y * sin(turn) + cx + ox).toFloat(), (x * sin(turn) + y * cos(turn) + cy + oy).toFloat())
        }
        val body = shape.strokes.map { s ->
            var line = s.map { it[0].toDouble() to it[1].toDouble() }
            repeat(r.nextInt(4)) { line = listOf(line.first()) + line.windowed(3).map { (a, b, c) -> (a.first + 2 * b.first + c.first) / 4 to (a.second + 2 * b.second + c.second) / 4 } + line.last() }
            val cut = (line.size * r.between(0.0, .1) * force).toInt()
            line = if (r.nextBoolean()) line.dropLast(cut) else line.drop(cut)
            val drawn = line.map { (x, y) -> move(x, y, true) }.map { InkPoint(it.x + r.between(-5.0, 5.0).toFloat(), it.y + r.between(-5.0, 5.0).toFloat()) }
            if (r.nextInt(4) == 0) drawn.reversed() else drawn
        }
        val dots = shape.dots.map { d ->
            val at = move(d[0] + r.between(-55.0, 55.0) * force, d[1] + r.between(-45.0, 45.0) * force, false)
            val wide = r.between(4.0, 34.0)
            List(6) { InkPoint((at.x + wide * cos(it * 1.1)).toFloat(), (at.y + wide * sin(it * 1.1)).toFloat()) }
        }
        return Hand(body, dots)
    }

    private fun rate(verdicts: List<InkVerdict>, test: (InkVerdict) -> Boolean) = verdicts.count(test).toDouble() / verdicts.size

    @Test
    fun `une lettre juste est reconnue, et presque jamais refusée`() {
        val r = Random(5)
        for ((force, right) in listOf(.5 to .97, .8 to .94, 1.0 to .88)) {
            val seen = keys.flatMap { k -> List(6) { reader.check(k, write(k, r, force).strokes, all) } }
            assertTrue(rate(seen) { it is InkVerdict.Right } > right, "main $force : ${rate(seen) { it is InkVerdict.Right }}")
            assertTrue(rate(seen) { it is InkVerdict.Wrong } < .004, "main $force, refusées : ${rate(seen) { it is InkVerdict.Wrong }}")
        }
    }

    @Test
    fun `une autre lettre n'est jamais acceptée, et le plus souvent nommée`() {
        val r = Random(6)
        val seen = keys.flatMap { k ->
            val others = keys.filter { it != k && it.substringAfter('.') == k.substringAfter('.') }
            others.shuffled(r).take(6).map { o -> reader.check(k, write(o, r, .5).strokes, all) }
        }
        assertTrue(rate(seen) { it is InkVerdict.Right } < .004, "acceptées : ${rate(seen) { it is InkVerdict.Right }}")
        assertTrue(rate(seen) { it is InkVerdict.Wrong && it.fault == InkFault.OTHER_LETTER } > .6, "nommées : ${rate(seen) { it is InkVerdict.Wrong && it.fault == InkFault.OTHER_LETTER }}")
    }

    @Test
    fun `un point oublié, en trop ou du mauvais côté se voit`() {
        val r = Random(7)
        val dotted = keys.filter { course.shapes.getValue(it).dots.isNotEmpty() }
        val missing = dotted.flatMap { k -> List(4) { write(k, r, .5).let { h -> reader.check(k, h.body + h.dots.drop(1), all) } } }
        assertTrue(rate(missing) { it is InkVerdict.Wrong } > .94, "oubliés : ${rate(missing) { it is InkVerdict.Wrong }}")
        val extra = dotted.flatMap { k -> List(4) { write(k, r, .5).let { h -> reader.check(k, h.strokes + listOf(h.dots[0].map { InkPoint(it.x + 170, it.y) }), all) } } }
        assertTrue(rate(extra) { it is InkVerdict.Wrong } > .94, "en trop : ${rate(extra) { it is InkVerdict.Wrong }}")
        val turned = dotted.filter { it[0] != 'ج' }.flatMap { k ->
            List(4) {
                val h = write(k, r, .5)
                val y = h.body.flatten().map { it.y }
                reader.check(k, h.body + h.dots.map { d -> d.map { InkPoint(it.x, y.min() + y.max() - it.y) } }, all)
            }
        }
        assertTrue(rate(turned) { it is InkVerdict.Right } < .01, "mauvais côté : ${rate(turned) { it is InkVerdict.Right }}")
    }

    @Test
    fun `ce qui ne va pas est dit simplement`() {
        val ba = course.shapes.getValue("ب.seule")
        fun ink(s: List<List<Int>>) = s.map { InkPoint(it[0].toFloat(), it[1].toFloat()) }
        fun dot(x: Float, y: Float) = listOf(InkPoint(x, y), InkPoint(x + 8, y + 8))
        val body = ba.strokes.map(::ink)
        val (x, y) = ba.dots[0].let { it[0].toFloat() to it[1].toFloat() }
        assertEquals(InkVerdict.Right(), reader.check("ب.seule", body + listOf(dot(x, y)), all))
        assertEquals(InkVerdict.Wrong(InkFault.MISSING_DOT, dots = 1), reader.check("ب.seule", body, all))
        assertEquals("ta", assertIs<InkVerdict.Wrong>(reader.check("ب.seule", body + listOf(dot(x - 80, -390f), dot(x + 80, -390f)), all)).other?.id)
        // Une lettre pas encore vue ne se nomme pas.
        assertEquals(InkVerdict.Wrong(InkFault.EXTRA_DOT, dots = 1), reader.check("ب.seule", body + listOf(dot(x - 80, -390f), dot(x + 80, -390f)), setOf("ba")))
        assertEquals(InkVerdict.Right(InkTip.ON_THE_LINE), reader.check("ب.seule", (body + listOf(dot(x, y))).map { s -> s.map { InkPoint(it.x, it.y - 240) } }, all))
        assertIs<InkVerdict.Wrong>(reader.check("ب.seule", emptyList(), all))
        // Un petit tiret vaut deux points, comme on les écrit à la main.
        val ta = course.shapes.getValue("ت.seule")
        val dash = ta.dots.map { InkPoint(it[0].toFloat(), it[1].toFloat()) }
        assertIs<InkVerdict.Right>(reader.check("ت.seule", ta.strokes.map(::ink) + listOf(dash), all))
        assertEquals(InkVerdict.Wrong(InkFault.MISSING_DOT, dots = 2), reader.check("ت.seule", ta.strokes.map(::ink), all))
        assertEquals(InkVerdict.Wrong(InkFault.MISSING_DOT, dots = 1), reader.check("ت.seule", ta.strokes.map(::ink) + listOf(dot(dash[0].x, dash[0].y)), all))
    }

    @Test
    fun `les lettres qui passent sous la ligne sont celles des écoliers arabes`() {
        // نُصَلِّي شُرُوقَ جُمْعَةٍ : la formule qui les range toutes, avec leurs sœurs à points ou sans points.
        val below = "ن ص ض ل ي ى ش س ر ز و ؤ ق ج ح خ م ع غ".split(' ').toSet()
        for (l in course.letters) for (f in l.forms) {
            val ar = f.trace.substringBefore('.')
            val place = f.trace.substringAfter('.')
            val expected = if (ar in setOf("ر", "ز", "و", "ؤ")) true else if (ar == "ه") place == "milieu" else ar in below && place in setOf("seule", "fin")
            assertEquals(expected, course.shapes.getValue(f.trace).goesBelow, f.trace)
        }
    }
}
