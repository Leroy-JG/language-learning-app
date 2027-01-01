package io.github.leroyjg.arabe.reading

import kotlin.math.PI
import kotlin.math.abs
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
 * Des mains simulées : plus grandes ou plus petites, penchées, tremblantes, aux coins arrondis, aux bouts trop courts, aux proportions à elles (une dent courte, une boucle large), qui
 * allongent plus ou moins le trait de liaison et posent les points à côté. Et de vrais dessins, relevés sur les captures de l'utilisateur. Les seuils gardent de la marge, et « J'avais
 * bon » laisse le dernier mot à l'élève.
 */
class HandwritingTest {
    private val course get() = readingCourse
    private val reader by lazy { Handwriting(course) }
    internal val all = course.letters.map { it.id }.toSet()
    internal val keys = course.letters.flatMap { l -> l.forms.map { it.trace } }

    internal class Hand(val body: List<List<InkPoint>>, val dots: List<List<InkPoint>>) {
        val strokes get() = body + dots
    }

    private fun Random.between(a: Double, b: Double) = a + (b - a) * nextDouble()

    /** Une main à elle : certaines parties plus longues, d'autres plus courtes. Une fonction qui monte toujours, faite de quatre pentes. */
    private fun Random.uneven(from: Double, to: Double, force: Double): (Double) -> Double {
        val step = (to - from) / 4
        val slopes = List(4) { exp(between(-.45, .45) * force) }.let { s -> s.map { it * 4 / s.sum() } }
        return { v ->
            val at = (v - from) / step
            val k = at.toInt().coerceIn(0, 3)
            from + step * (slopes.take(k).sum() + slopes[k] * (at - k))
        }
    }

    /** Le trait de liaison, plus long ou plus court : de la moitié à cinq fois sa longueur, et pas tout à fait droit. */
    private fun Random.join(line: List<Pair<Double, Double>>, place: String, force: Double): List<Pair<Double, Double>> {
        fun reach(l: List<Pair<Double, Double>>): Int = l.indexOfFirst { abs(it.second - l[0].second) > 26 }.coerceAtLeast(1)
        fun stretch(l: List<Pair<Double, Double>>): List<Pair<Double, Double>> {
            val flat = reach(l)
            val long = abs(l[flat].first - l[0].first)
            val more = (max(long, 60.0) * exp(between(-.7, 1.6) * force) - long)
            val out = if (l[0].first < l[flat].first) -1 else 1
            if (more < 0) return l.drop((flat * -more / max(long, 1.0) * .8).toInt())
            val slope = between(-.12, .12)
            return List((more / 20).toInt()) { i -> (more / 20).toInt().let { n -> l[0].first + out * more * (n - i) / n to l[0].second + slope * more * (n - i) / n } } + l
        }
        var l = line
        if (place == "milieu" || place == "fin") l = stretch(l)
        if (place == "debut" || place == "milieu") l = stretch(l.reversed()).reversed()
        return l
    }

    internal fun write(key: String, r: Random, force: Double): Hand {
        val shape = course.shapes.getValue(key).let { s -> s.printed?.takeIf { r.nextBoolean() } ?: s }
        val main = shape.strokes.maxBy { it.size }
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
        val wideness = r.uneven(points.minOf { it[0] }.toDouble(), points.maxOf { it[0] }.toDouble() + 1, force)
        val tallness = r.uneven(points.minOf { it[1] }.toDouble(), points.maxOf { it[1] }.toDouble() + 1, force)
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
            var line = s.map { wideness(it[0].toDouble()) to tallness(it[1].toDouble()) }
            if (s === main) line = r.join(line, key.substringAfter('.'), force)
            repeat(r.nextInt(4)) { line = listOf(line.first()) + line.windowed(3).map { (a, b, c) -> (a.first + 2 * b.first + c.first) / 4 to (a.second + 2 * b.second + c.second) / 4 } + line.last() }
            val cut = (line.size * r.between(0.0, .08) * force).toInt()
            line = if (r.nextBoolean()) line.dropLast(cut) else line.drop(cut)
            val drawn = line.map { (x, y) -> move(x, y, true) }.map { InkPoint(it.x + r.between(-5.0, 5.0).toFloat(), it.y + r.between(-5.0, 5.0).toFloat()) }
            if (r.nextInt(4) == 0) drawn.reversed() else drawn
        }
        val dots = shape.dots.map { d ->
            val at = move(wideness(d[0].toDouble()) + r.between(-55.0, 55.0) * force, d[1] + r.between(-45.0, 45.0) * force, false)
            val wide = r.between(4.0, 34.0)
            List(6) { InkPoint((at.x + wide * cos(it * 1.1)).toFloat(), (at.y + wide * sin(it * 1.1)).toFloat()) }
        }
        return Hand(body, dots)
    }

    private fun rate(verdicts: List<InkVerdict>, test: (InkVerdict) -> Boolean) = verdicts.count(test).toDouble() / verdicts.size

    @Test
    fun `une lettre juste est reconnue, même d'une main qui tremble`() {
        val r = Random(5)
        for ((force, right) in listOf(.5 to .99, .8 to .985, 1.0 to .9)) {
            val seen = keys.flatMap { k -> List(6) { reader.check(k, write(k, r, force).strokes, all) } }
            assertTrue(rate(seen) { it is InkVerdict.Right } > right, "main $force : ${rate(seen) { it is InkVerdict.Right }}")
        }
    }

    private fun line(vararg v: Int) = v.toList().chunked(2).map { (x, y) -> InkPoint(x.toFloat(), y.toFloat()) }

    /** Dessinés au doigt par l'utilisateur le 30 décembre, « au début d'un mot » : deux lettres justes, au long trait de liaison, que l'app refusait ; et un bâ' à deux dents, qui ne va pas. */
    @Test
    fun `de vrais dessins`() {
        val seen = setOf("ba", "nun", "lam", "alif")
        val nun = line(
            225, -314, 218, -294, 210, -271, 204, -247, 200, -223, 198, -198, 200, -173, 206, -150, 217, -128, 229, -107, 239, -85, 238, -61, 220, -44, 200, -31, 178, -20, 155, -14, 130, -10, 105, -8,
            79, -6, 54, -5, 28, -5, 4, -2, -21, -2, -45, -9, -70, -10, -94, -14, -119, -18, -143, -14, -168, -13, -194, -12, -219, -10, -244, -6, -267, 1, -284, 13,
        )
        val lam = line(
            183, -447, 181, -423, 181, -397, 179, -372, 178, -346, 180, -321, 183, -296, 188, -272, 193, -248, 199, -225, 200, -200, 193, -176, 175, -158, 156, -141, 137, -123, 116, -110, 95, -99,
            72, -91, 51, -78, 28, -70, 4, -64, -19, -59, -44, -54, -69, -53, -94, -56, -120, -58, -145, -61, -167, -65,
        )
        val ba = line(
            341, -353, 348, -314, 366, -247, 379, -179, 371, -133, 358, -96, 332, -100, 281, -117, 224, -135, 167, -150, 125, -150, 96, -161, 70, -174, 63, -197, 66, -236, 58, -278, 42, -304,
            39, -340, 42, -356, 70, -382, 81, -361, 84, -309, 87, -247, 82, -200, 70, -164, 50, -131, 27, -141, -5, -159, -41, -176, -72, -187, -108, -185, -139, -187, -162, -194,
        )
        assertEquals(InkVerdict.Right(), reader.check("ن.debut", listOf(nun, line(242, -419, 246, -415)), seen))
        assertEquals(InkVerdict.Wrong(InkFault.MISSING_DOT, dots = 1), reader.check("ن.debut", listOf(nun), seen))
        assertIs<InkVerdict.Right>(reader.check("ل.debut", listOf(lam), seen))
        assertEquals(InkVerdict.Wrong(InkFault.SHAPE), reader.check("ب.debut", listOf(ba, line(94, -47, 104, -45, 123, -43)), seen))
        // Le modèle vient se poser sur la dent, pas au milieu du long trait.
        val shift = reader.read("ن.debut", listOf(nun, line(242, -419, 246, -415)), seen).shift!!
        assertTrue(shift in 10f..60f, "décalage $shift")
    }

    /** Dessiné au doigt par l'utilisateur le 1er janvier : un khâ' dont la pointe droite redescend avant le ventre, que l'app refusait (« Il y a une partie en trop »). */
    @Test
    fun `un khâ' à la pointe arrondie est juste`() {
        val head = line(
            141, -147, 145, -170, 159, -191, 177, -206, 198, -220, 219, -232, 242, -241, 266, -244, 290, -247, 314, -248, 338, -251, 362, -250, 386, -247, 410, -241, 433, -234, 452, -218, 466, -199,
            470, -175, 482, -153, 499, -135, 504, -121,
        )
        val bowl = line(
            504, -121, 494, -142, 475, -158, 451, -158, 427, -155, 404, -148, 382, -136, 362, -122, 344, -106, 325, -90, 306, -75, 288, -59, 271, -42, 254, -23, 239, -3, 226, 18, 213, 39, 201, 60,
            190, 82, 180, 103, 172, 126, 167, 150, 164, 175, 168, 199, 178, 221, 189, 242, 209, 257, 232, 264, 256, 268, 280, 265, 304, 261, 325, 247, 343, 230, 360, 212, 375, 192, 393, 180,
        )
        val dot = line(317, -365)
        // D'un seul trait ou de deux : la capture ne le dit pas.
        for (body in listOf(listOf(head + bowl), listOf(head, bowl))) {
            assertIs<InkVerdict.Right>(reader.check("خ.seule", body + listOf(dot), all))
            assertIs<InkVerdict.Right>(reader.check("ح.seule", body, all))
            assertEquals(InkVerdict.Wrong(InkFault.MISSING_DOT, dots = 1), reader.check("خ.seule", body, setOf("kha")))
            for (other in listOf("ج.seule", "ع.seule", "غ.seule", "خ.fin", "خ.debut")) assertIs<InkVerdict.Wrong>(reader.check(other, body + listOf(dot), all), other)
        }
    }

    /** Un `و` commencé en haut, comme un 9 ; un rond fermé à part ; la tête de `ـحـ` faite après le trait qui y monte : le dessin est le même. */
    @Test
    fun `un autre geste pour le même dessin est juste`() {
        fun gap(a: InkPoint, b: InkPoint) = kotlin.math.hypot(a.x - b.x, a.y - b.y)
        for (key in listOf("و.seule", "ف.seule", "ف.debut", "ق.seule", "ق.debut", "م.debut", "ه.seule", "ة.seule", "ف.milieu", "ق.milieu", "ع.milieu", "م.milieu", "م.fin")) {
            val shape = course.shapes.getValue(key)
            val s = shape.strokes[0].map { InkPoint(it[0].toFloat(), it[1].toFloat()) }
            val dots = shape.dots.map { d -> listOf(InkPoint(d[0].toFloat(), d[1].toFloat())) }
            // La boucle : du premier point où l'on repassera jusqu'à ce passage.
            val from = s.indices.first { i -> (i + 12 until s.size).any { gap(s[i], s[it]) < 30 } }
            val to = (from + 12 until s.size).last { gap(s[from], s[it]) < 30 }
            val attached = key.substringAfter('.') in setOf("milieu", "fin")
            for (loop in s.subList(from, to + 1).let { listOf(it, it.reversed()) }) for (part in listOf(4, 2)) {
                val start = loop.size / part
                val round = loop.drop(start) + loop.drop(1).take(start)
                val apart = listOfNotNull(s.take(from + 1).takeIf { attached }, round, s.drop(to).takeIf { length(it) > 60 })
                assertIs<InkVerdict.Right>(reader.check(key, apart + dots, all), "$key, un rond à part, commencé au 1/$part")
                if (!attached && length(s.drop(to)) > 60) assertIs<InkVerdict.Right>(reader.check(key, listOf(round + loop.drop(start) + s.drop(to)) + dots, all), "$key, comme un 9, au 1/$part")
            }
        }
        course.shapes.getValue("ه.milieu").strokes[0].map { InkPoint(it[0].toFloat(), it[1].toFloat()) }.let { s ->
            val up = s.take(4) + s.subList(4, s.size - 7).reversed() + s.takeLast(7)
            assertIs<InkVerdict.Right>(reader.check("ه.milieu", listOf(up), all), "ه, la boucle du haut d'abord")
        }
        for (key in listOf("ح.milieu", "ج.milieu", "خ.fin")) {
            val shape = course.shapes.getValue(key)
            val s = shape.strokes[0].map { InkPoint(it[0].toFloat(), it[1].toFloat()) }
            val tip = s.indices.minBy { i -> if (s[i].y < -200) s[i].x else 9999f }
            val up = (0 until tip).first { i -> s.drop(tip).any { gap(s[i], it) < 25 } }
            assertIs<InkVerdict.Right>(reader.check(key, listOf(s.take(up + 1), s.drop(tip)) + shape.dots.map { d -> listOf(InkPoint(d[0].toFloat(), d[1].toFloat())) }, all), key)
        }
    }

    @Test
    fun `un gribouillis, une partie oubliée ou une partie en trop sont des erreurs`() {
        val r = Random(8)
        val scrawls = keys.flatMap { k ->
            val box = write(k, r, .3).body.flatten()
            val cx = (box.minOf { it.x } + box.maxOf { it.x }) / 2
            val cy = (box.minOf { it.y } + box.maxOf { it.y }) / 2
            val wide = max(120f, (box.maxOf { it.x } - box.minOf { it.x }) / 2)
            val tall = max(120f, (box.maxOf { it.y } - box.minOf { it.y }) / 2)
            List(3) {
                val a = List(4) { r.between(0.0, 2 * PI) }
                val scrawl = List(60) { i -> (i / 10.0).let { t -> InkPoint((cx + wide * (sin(1.3 * t + a[0]) + .6 * sin(2.7 * t + a[1])) / 1.4).toFloat(), (cy + tall * (sin(1.7 * t + a[2]) + .6 * sin(3.1 * t + a[3])) / 1.4).toFloat()) } }
                reader.check(k, listOf(scrawl) + write(k, r, .3).dots, all)
            }
        }
        assertTrue(rate(scrawls) { it is InkVerdict.Right } < .01, "gribouillis acceptés : ${rate(scrawls) { it is InkVerdict.Right }}")
        // Une dent de plus, au milieu d'un trait plat ou à son bout : c'est la faute du bâ' ci-dessus.
        val teeth = keys.flatMap { k ->
            val h = write(k, r, .5)
            val points = h.body.flatten()
            val size = max(points.maxOf { it.x } - points.minOf { it.x }, points.maxOf { it.y } - points.minOf { it.y })
            val main = h.body.maxBy { it.size }
            val end = main.last()
            val tooth = List(5) { InkPoint(end.x - size * .05f * (it + 1), end.y) } + List(5) { InkPoint(end.x - size * .25f, end.y - size * .08f * (it + 1)) }
            val flat = (3 until main.size - 3).filter { i ->
                abs(main[i + 3].y - main[i - 3].y) < .5f * abs(main[i + 3].x - main[i - 3].x) && points.none { abs(it.x - main[i].x) < size * .09f && it.y < main[i].y - size * .05f }
            }
            val middle = flat.ifEmpty { null }?.random(r)?.let { at -> List(5) { InkPoint(main[at].x, main[at].y - size * .06f * (it + 1)) }.let { up -> main.take(at + 1) + up + up.reversed() + main.drop(at) } }
            listOfNotNull(main + tooth, middle).map { wrong -> reader.check(k, h.body.map { if (it === main) wrong else it } + h.dots, all) }
        }
        assertTrue(rate(teeth) { it is InkVerdict.Right } < .14, "dent en trop acceptée : ${rate(teeth) { it is InkVerdict.Right }}")
        // Le début ou la fin du trait oubliés, quand ils comptent pour plus d'un quart de la lettre. Un trait de liaison, lui, peut être court.
        val cut = keys.filter { it[0] !in "اأإآ" }.flatMap { k ->
            val h = write(k, r, .5)
            val main = h.body.maxBy(::length)
            val place = k.substringAfter('.')
            listOfNotNull(main.take(main.size * 6 / 10).takeIf { place in setOf("seule", "fin") }, main.drop(main.size * 4 / 10).takeIf { place in setOf("seule", "debut") })
                .filter { length(main) - length(it) >= .28 * h.body.sumOf(::length) }.map { kept -> reader.check(k, h.body.map { if (it === main) kept else it } + h.dots, all) }
        }
        assertTrue(cut.size > 60 && rate(cut) { it is InkVerdict.Right } < .08, "partie oubliée acceptée : ${rate(cut) { it is InkVerdict.Right }} sur ${cut.size}")
        // Un simple trait n'est jamais qu'un alif, et ne fait rien planter.
        val plain = keys.filter { it[0] !in "اأإآ" }.flatMap { k -> listOf(line(400, -60, 200, -50, 0, -40, -200, -45), line(200, -600, 200, -300, 195, -10), line(200, -30, 170, -20), line(100, -100)).map { reader.check(k, listOf(it) + write(k, r, .3).dots, all) } }
        assertEquals(0.0, rate(plain) { it is InkVerdict.Right })
    }

    private fun length(s: List<InkPoint>) = s.zipWithNext { a, b -> kotlin.math.hypot(b.x - a.x, b.y - a.y).toDouble() }.sum()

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

    /** Le cœur de la lecture : connaître chaque lettre sous toutes ses formes (demande de l'utilisateur, 30 décembre). */
    @Test
    fun `la même lettre sous une autre forme est une erreur, et l'app dit laquelle`() {
        val r = Random(9)
        // `ط` seul et au début d'un mot, au milieu et à la fin : le même dessin.
        fun twins(a: String, b: String) = a[0] in "طظ" && (a.substringAfter('.') in setOf("milieu", "fin")) == (b.substringAfter('.') in setOf("milieu", "fin"))
        val seen = keys.flatMap { k -> keys.filter { it != k && it.substringBefore('.') == k.substringBefore('.') && !twins(it, k) }.map { o -> o to reader.check(k, write(o, r, .5).strokes, all) } }
        assertTrue(seen.size > 200 && rate(seen.map { it.second }) { it is InkVerdict.Right } < .03, "acceptées : ${rate(seen.map { it.second }) { it is InkVerdict.Right }}")
        val named = seen.count { (o, v) -> v is InkVerdict.Wrong && v.form?.trace.let { it == o || it != null && twins(it, o) } }.toDouble() / seen.size
        assertTrue(named > .85, "nommées : $named")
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
