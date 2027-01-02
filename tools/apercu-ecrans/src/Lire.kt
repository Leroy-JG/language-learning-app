package lab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.lifecycle.viewmodel.compose.labViewModels
import io.github.leroyjg.arabe.data.ActivityResultEntity
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.data.learnerToday
import io.github.leroyjg.arabe.data.toEntity
import io.github.leroyjg.arabe.reading.DrawQuestion
import io.github.leroyjg.arabe.reading.LetterShape
import io.github.leroyjg.arabe.reading.PenPath
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.reading.ReadingExercise
import io.github.leroyjg.arabe.reading.ReadingLesson
import io.github.leroyjg.arabe.reading.TraceScreen
import io.github.leroyjg.arabe.reading.WordScreen
import io.github.leroyjg.arabe.reading.WriteScreen
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.Memory
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.ui.badges.BadgeDialog
import io.github.leroyjg.arabe.ui.badges.BadgesScreen
import io.github.leroyjg.arabe.ui.badges.NewBadgeHost
import io.github.leroyjg.arabe.ui.main.MainScreen
import io.github.leroyjg.arabe.ui.reading.LettersReviewScreen
import io.github.leroyjg.arabe.ui.reading.LettersSession
import io.github.leroyjg.arabe.ui.reading.ReadingLessonScreen
import io.github.leroyjg.arabe.ui.reading.ReadingLessonViewModel
import io.github.leroyjg.arabe.ui.reading.SpeedViewModel
import io.github.leroyjg.arabe.ui.reading.isMark
import io.github.leroyjg.arabe.ui.reading.page
import io.github.leroyjg.arabe.ui.regularity.RegularityScreen
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** Le monde « L'alphabet arabe ». */
@OptIn(ExperimentalTestApi::class)
object Lire {
    val course: ReadingCourse by lazy { ready; runBlocking { container.content.reading.first { it != null }!! } }

    /** Les [n] premières leçons faites, hier ; [days] : l'âge des cartes, [stability] : leur solidité. */
    fun seed(n: Int, days: Long = 1, stability: Double? = null, weak: Boolean = false) {
        val lessons = course.lessons.take(n)
        // Une manche se valide d'après ses bonnes réponses ; [weak] : la dernière ne l'est pas encore.
        val missed = lessons.lastOrNull { it.round != null }?.takeIf { weak }
        fun right(l: ReadingLesson) = if (l == missed) 5 else if (l.round != null) 15 else 5
        runBlocking {
            Fakes.progress.insertAll(lessons.mapIndexed { i, l -> ActivityResultEntity(activityId = l.id, finishedAt = 1L + i, localDate = learnerToday().minusDays(1L + (n - 1 - i) / 3).toString(), score = 1.0, firstTryCorrect = right(l), exerciseCount = if (l.round == null) 5 else 20, xp = 0, passed = l != missed) })
            val sch = container.review.scheduler
            val today = container.review.today()
            val cards = lessons.flatMap { it.cards }.mapIndexed { i, key ->
                if (stability == null) sch.create(key, CardKind.READING, if (i % 4 == 0) Grade.GOOD else Grade.HARD, today - days)
                else ReviewCard(key, CardKind.READING, Memory(stability, 6.0), today - 30, today, 4 + i % 3, 0, Grade.GOOD)
            }
            Fakes.review.upsertCards(cards.map { it.toEntity() })
        }
    }

    /** « loin » : une seule leçon faite bien plus loin, les autres sautées. */
    private fun jump() = runBlocking { Fakes.progress.insert(ActivityResultEntity(activityId = course.lessons[30].id, finishedAt = 900L, localDate = learnerToday().minusDays(1).toString(), score = 1.0, firstTryCorrect = 5, exerciseCount = 5, xp = 0, passed = true)) }

    private val app: @Composable () -> Unit = {
        var lesson by remember { mutableStateOf<String?>(null) }
        var letters by remember { mutableStateOf(false) }
        val open = lesson
        when {
            open != null -> ReadingLessonScreen(open, onClose = { lesson = null; labViewModels.clear() }, onNextLesson = { lesson = it })
            letters -> LettersReviewScreen(onClose = { letters = false; labViewModels.clear() })
            else -> MainScreen({}, {}, {}, {}, { _, _ -> }, {}, {}, onOpenReadingLesson = { lesson = it }, onStartLetters = { letters = true })
        }
    }

    fun run(name: String, o: List<String>, w: Int, h: Int, d: Float, f: Float, dark: Boolean, tag: String) {
        labViewModels.clear()
        // Les petites fenêtres ne s'ouvrent que si on les demande : « jour » (chaque nouveau jour), « intro » (Réviser, ou une lettre écrite de mémoire, la première fois).
        container.settings.update {
            it.copy(
                world = if (name == "lire-choix") null else World.READING,
                welcomeSeen = name != "lire-choix",
                lettersIntroSeen = "intro" !in o,
                mineIntroSeen = "intro" !in o,
                greetedDay = if ("jour" in o) -1L else container.review.today(),
            )
        }
        val n = o.firstOrNull { it.startsWith("n") && it.drop(1).toIntOrNull() != null }?.drop(1)?.toInt() ?: 3
        when {
            name.startsWith("lire.") -> {
                // « rouvert » : quitter la leçon sans fermer la fenêtre, puis y revenir.
                if ("rouvert" in o) { screen(name, o, w, h, d, f, dark, "$tag-avant"); labViewModels.clear() }
                screen(name, o, w, h, d, f, dark, tag)
            }
            name == "lire-choix" -> phone(w, h, d, f, dark, content = app) { shot(tag) }
            name == "lire" -> { seed(n, weak = "faible" in o); if ("loin" in o) jump(); phone(w, h, d, f, dark, content = app) { if ("bulle" in o) { tap("Réviser", substring = false); pump(600) }; shot(tag); if ("bas" in o) { tap("Voir tout le parcours"); shot("$tag-bas") }; if ("feuille" in o) { tap("secondes", index = onAllNodes(hasContentDescription("secondes", substring = true) or hasText("secondes", substring = true)).fetchSemanticsNodes().lastIndex.let { if ("premiere" in o) 0 else it }); pump(600); shot("$tag-feuille") } } }
            name == "lire-frais" -> { seed(n, days = 0); phone(w, h, d, f, dark, content = app) { shot(tag) } }
            name == "lire-reviser" -> { seed(n); phone(w, h, d, f, dark, content = app) { reviewTab(); shot(tag) } }
            name == "lire-reglages" -> phone(w, h, d, f, dark, content = app) { tap("Paramètres"); shot(tag) }
            name == "lire-fiche" -> { seed(72); phone(w, h, d, f, dark, content = app) { reviewTab(); tap(o.firstNotNullOf { course.letter(it) }.name, substring = false); pump(1800); shot(tag) } }
            name == "lire-manche" -> round(o, w, h, d, f, dark, tag)
            name == "lire-planche" -> plank(o.first { it.startsWith("lire.") }, w, h, d, f, dark)
            name == "lire-cartes" -> cards(n, o, w, h, d, f, dark, tag)
            name == "lire-badges" -> badges(n, o, w, h, d, f, dark, tag)
            name == "lire-regularite" -> { seed(n); phone(w, h, d, f, dark, content = { RegularityScreen(onBack = {}) }) { shot(tag); repeat(2) { onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(durationMillis = 300) }; pump(700) }; shot("$tag-bas") } }
            else -> println("scène inconnue : $name")
        }
    }

    /**
     * « Mes badges » après [n] leçons : `:cours` (ouvert depuis les cours), `:bas` (jusqu'au second titre), `:fin` (tout en bas) ; `:id=lire-manches-1` : la fenêtre de ce badge, à gagner
     * ou gagné ; `:neuf` : « Nouveau badge ! », par-dessus la fin de la première leçon.
     */
    private fun badges(n: Int, o: List<String>, w: Int, h: Int, d: Float, f: Float, dark: Boolean, tag: String) {
        if ("neuf" in o) {
            container.badges.attach(ready.course); Thread.sleep(1500)
            val id = course.lessons.first().id
            phone(w, h, d, f, dark, content = { ReadingLessonScreen(id, {}, {}); NewBadgeHost(onSeeAll = {}) }) {
                skip(id, course.lessons.first().screens.size); pump(1500); Thread.sleep(1500); pump(3000); shot(tag)
            }
            return
        }
        seed(n)
        container.badges.attach(ready.course); Thread.sleep(2500)
        if ("cours" in o) container.settings.update { it.copy(world = World.COURSES) }
        val id = o.firstOrNull { it.startsWith("id=") }?.drop(3)
        phone(w, h, d, f, dark, content = {
            BadgesScreen(onBack = {})
            id?.let { BadgeDialog(container.badges.badge(it)!!, container.badges.store.earned.value[it], isNew = false, onDismiss = {}, onSeeAll = null) }
        }) {
            val title = if ("cours" in o) "À gagner dans" else "À gagner dans les cours"
            if ("bas" in o) {
                var turns = 0
                while (onAllNodes(hasText(title, substring = true)).fetchSemanticsNodes().isEmpty() && turns++ < 40) {
                    onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(startY = height * 0.8f, endY = height * 0.45f, durationMillis = 1400) }; pump(400)
                }
            }
            if ("fin" in o) repeat(12) { onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(durationMillis = 90) }; pump(500) }
            shot(tag)
        }
    }

    /** L'onglet du bas, pas le bouton du même nom. */
    private fun SkikoComposeUiTest.reviewTab() { tap("Réviser", substring = false, index = onAllNodes(hasText("Réviser")).fetchSemanticsNodes().lastIndex) }

    private fun vm(id: String) = labViewModels["lire-$id"] as ReadingLessonViewModel

    private fun SkikoComposeUiTest.skip(id: String, count: Int) = runOnUiThread { repeat(count) { vm(id).let { v -> if (v.screen is ReadingExercise) v.answer(true); v.next() } } }

    /** `lire.c08.l02#02`, ou `lire.c08.l02#fin` pour l'écran de fin. */
    private fun screen(name: String, o: List<String>, w: Int, h: Int, d: Float, f: Float, dark: Boolean, tag: String) {
        val (id, at) = name.split('#')
        val lesson = course.lesson(id)!!
        val index = if (at == "fin") lesson.screens.size else lesson.screens.indexOfFirst { it.id == name }
        if (at == "fin") seed(course.lessons.indexOf(lesson))
        phone(w, h, d, f, dark, content = { ReadingLessonScreen(id, {}, {}) }) {
            skip(id, index)
            pump(if ("demo" in o) 1500 else 4500)
            // « film » : une animation, image par image, toutes les 400 ms.
            if ("film" in o) { repeat(12) { shot("$tag-%02d".format(it)); pump(400) }; return@phone }
            val form = o.firstOrNull { it.startsWith("forme") }?.drop(5)?.toIntOrNull() ?: 1
            repeat(form - 1) { finger(lesson.screens[index] as TraceScreen, 1f, it); pump(5000) }
            o.firstOrNull { it.startsWith("doigt") }?.let { finger(lesson.screens[index] as TraceScreen, it.drop(5).toFloatOrNull() ?: 1f, form - 1) }
            // « vrai » : un dessin de l'utilisateur, au long trait de liaison (HandwritingTest).
            if ("vrai" in o) {
                real(course.shapes.getValue((lesson.screens[index] as TraceScreen).forms[0]), REAL.getValue((lesson.screens[index] as TraceScreen).forms[0]))
                // La lecture du dessin se fait à côté, en vrai temps.
                tap("Vérifier"); pump(100); Thread.sleep(500); pump(1500)
            }
            // De mémoire : « ecrit », « ecrit-sans-point », ou « ecrit-ن » (une autre lettre), puis « Vérifier ».
            o.firstOrNull { it.startsWith("ecrit") }?.let { how ->
                val screen = lesson.screens[index]
                if (screen is WordScreen) {
                    word(screen.word)
                    if ("page" in o) return@let
                    tap("Comparer"); pump(1500)
                    // « encore » : « Non », la leçon continue, et le mot revient à la fin.
                    if ("encore" in o) {
                        shot("$tag-avant"); tap("Non", substring = false); pump(800)
                        skip(id, lesson.screens.size - index - 1); pump(3500)
                        println("  repris : ${vm(id).isRetry} ${(vm(id).screen as? WordScreen)?.word}")
                        word(screen.word); tap("Comparer"); pump(1200); tap("Oui", substring = false); pump(2500)
                        println("  fini : ${vm(id).result?.run { "$firstTryCorrect/$exerciseCount" }}")
                    }
                } else if (screen is WriteScreen) {
                    // « ecrit3 » : deux essais rangés, le troisième encore sous le doigt.
                    val times = how.drop(5).toIntOrNull() ?: screen.times
                    repeat(times) {
                        hand(screen.form, screen.form, true)
                        if (it < times - 1) { tap("Encore une fois"); pump(900) }
                    }
                    pump(400)
                } else {
                    val forms = (screen as TraceScreen).forms
                    fun write(form: String, other: String = form, dots: Boolean = true) { hand(form, other, dots); tap("Vérifier"); pump(1500) }
                    write(forms[0], how.drop(6).takeIf { it.length == 1 }?.let { it + forms[0].drop(1) } ?: forms[0], dots = how != "ecrit-sans-point")
                    // « encore » : les autres formes bien écrites, et la suite de la leçon ; la forme ratée revient à la fin, et l'on finit la leçon.
                    if ("encore" in o) {
                        shot("$tag-avant")
                        tap("Continuer"); pump(1500)
                        forms.drop(1).forEach { write(it); tap("Continuer"); pump(1500) }
                        skip(id, lesson.screens.size - index - 1); pump(4500)
                        println("  repris : ${vm(id).isRetry} ${(vm(id).screen as? TraceScreen)?.forms}")
                        shot("$tag-repris")
                        write(forms[0]); shot("$tag-refait")
                        tap("Continuer"); pump(2500)
                        println("  fini : ${vm(id).result?.run { "$firstTryCorrect/$exerciseCount" }}")
                    }
                }
            }
            if ("juste" in o || "faux" in o) { runOnUiThread { vm(id).answer("juste" in o) }; pump(900) }
            // Réussi, après s'être trompé en route : « erreurs1 », « erreurs3 ».
            o.firstOrNull { it.startsWith("erreurs") }?.let { runOnUiThread { vm(id).answer(false, slips = it.drop(7).toInt()) }; pump(900) }
            shot(tag)
        }
    }

    /**
     * Une manche de 60 secondes : `lire-manche:lire.c04.m01:jeu`. Où l'on s'arrête : `intro`, `depart` (les cases montent), `jeu`, `juste`, `faux`, `presse` (les dernières
     * secondes), `temps` (le temps est écoulé), `fin` (les vingt questions) ; `rate` : pas encore validée ; `record` : on avait déjà joué, moins bien ; `parfait` : tout juste ; `serie` : tout, image par image.
     */
    private fun round(o: List<String>, w: Int, h: Int, d: Float, f: Float, dark: Boolean, tag: String) {
        val lesson = course.lesson(o.first { it.startsWith("lire.") })!!
        seed(course.lessons.indexOf(lesson))
        if ("record" in o) runBlocking { Fakes.progress.insert(ActivityResultEntity(activityId = lesson.id, finishedAt = 5L, localDate = learnerToday().minusDays(1).toString(), score = 0.55, firstTryCorrect = 11, exerciseCount = 20, xp = 0, passed = true)) }
        // « badge » : le premier badge des manches s'annonce par-dessus le score, une fois celui-ci écrit.
        if ("badge" in o) { container.badges.attach(ready.course); Thread.sleep(2500) }
        phone(w, h, d, f, dark, content = { ReadingLessonScreen(lesson.id, {}, {}); if ("badge" in o) NewBadgeHost(onSeeAll = {}) }) {
            pump(if ("intro2" in o) 1500 else 900)
            if ("intro" in o || "intro2" in o) { shot(tag); return@phone }
            val vm = labViewModels["manche-${lesson.id}"] as SpeedViewModel
            fun answer(right: Boolean) = runOnUiThread { vm.answer(if (right) vm.turn.right else vm.turn.choices.first { it != vm.turn.right }) }
            fun play(marks: String) = marks.forEach { answer(it == '+'); pump(if (it == '+') 700 else 1600) }
            if ("serie" in o) {
                // Le départ, une bonne réponse, une erreur : une image toutes les 80 ms, à regarder de gauche à droite.
                var n = 0
                fun film(ms: Int) { repeat(ms / 80) { save(captureToImage(), "$tag-%02d".format(n++)); mainClock.advanceTimeBy(80) } }
                onNodeWithText("Commencer").performClick(); film(720); pump(600)
                answer(true); film(640); pump(300)
                answer(false); film(480)
                return@phone
            }
            tap("Commencer")
            pump(600)
            play(if ("parfait" in o) "+++++" else if ("rate" in o) "-+--+--+" else "+++-++++")
            if ("jeu" in o) shot(tag)
            if ("juste" in o) { answer(true); pump(300); save(captureToImage(), tag) }
            if ("faux" in o) { answer(false); pump(500); save(captureToImage(), tag) }
            if ("presse" in o) { while (vm.remaining > 7_900) pump(500); save(captureToImage(), tag) }
            if ("temps" in o) { while (vm.remaining > 0) pump(500); pump(2600); shot(tag) }
            if ("rate" in o) { play("-+---+---+-+"); pump(1900); shot(tag) }
            if ("fin" in o || "parfait" in o) { play(if ("parfait" in o) "+++++++++++++++" else "+-+++++-+++-"); pump(1900); shot(tag) }
            if ("badge" in o) { Thread.sleep(3500); pump(900); shot("$tag-badge") }
        }
    }

    /** Écrit un mot entier à main levée : chaque lettre, à la forme de sa place, de droite à gauche. */
    private fun SkikoComposeUiTest.word(word: String) {
        val pad = onNode(hasContentDescription("Zone où tracer", substring = true))
        val area = pad.fetchSemanticsNode().size.let { androidx.compose.ui.geometry.Size(it.width.toFloat(), it.height.toFloat()) }
        val shape = course.words.getValue(word)
        val at = density.page(LetterShape("", shape.frame, emptyList()), area, null, 0f)
        val letters = word.filter { it in '\u0621'..'\u064a' }.toList()
        val alone = "ادذرزوأإآؤءىة"
        var x = (shape.frame[0] + shape.frame[2]).toFloat()
        letters.forEachIndexed { i, c ->
            val before = i > 0 && letters[i - 1] !in alone
            val after = i < letters.lastIndex && c !in alone
            val key = "$c." + if (before && after) "milieu" else if (after) "debut" else if (before) "fin" else "seule"
            val form = course.shapes.getValue(key)
            val left = x - form.frame[2]
            fun on(px: Float, py: Float) = at.onScreen(px - form.frame[0] + left, py) + androidx.compose.ui.geometry.Offset(3 * density.density * kotlin.math.sin(px / 70), 3 * density.density * kotlin.math.cos(px / 60))
            form.strokes.forEach { s -> pad.performTouchInput { down(on(s[0][0].toFloat(), s[0][1].toFloat())); s.drop(1).forEach { moveTo(on(it[0].toFloat(), it[1].toFloat())) }; up() }; pump(60) }
            form.dots.forEach { d -> pad.performTouchInput { down(on(d[0].toFloat(), d[1].toFloat())); up() }; pump(60) }
            x = left + if (after) 10f else -40f
        }
    }

    private fun SkikoComposeUiTest.real(shape: LetterShape, strokes: List<List<Int>>) {
        val pad = onNode(hasContentDescription("Zone où tracer", substring = true))
        val area = pad.fetchSemanticsNode().size.let { androidx.compose.ui.geometry.Size(it.width.toFloat(), it.height.toFloat()) }
        val at = density.page(shape, area, null, 0f)
        strokes.forEach { s ->
            val points = s.chunked(2).map { (x, y) -> at.onScreen(x.toFloat(), y.toFloat()) }
            pad.performTouchInput { down(points[0]); points.drop(1).forEach { moveTo(it) }; up() }
            pump(120)
        }
    }

    private val REAL = mapOf(
        "ن.debut" to listOf(
            listOf(225, -314, 218, -294, 210, -271, 204, -247, 200, -223, 198, -198, 200, -173, 206, -150, 217, -128, 229, -107, 239, -85, 238, -61, 220, -44, 200, -31, 178, -20, 155, -14, 130, -10, 105, -8, 79, -6, 54, -5, 28, -5, 4, -2, -21, -2, -45, -9, -70, -10, -94, -14, -119, -18, -143, -14, -168, -13, -194, -12, -219, -10, -244, -6, -267, 1, -284, 13),
            listOf(242, -419, 246, -415),
        ),
        "ل.debut" to listOf(
            listOf(183, -447, 181, -423, 181, -397, 179, -372, 178, -346, 180, -321, 183, -296, 188, -272, 193, -248, 199, -225, 200, -200, 193, -176, 175, -158, 156, -141, 137, -123, 116, -110, 95, -99, 72, -91, 51, -78, 28, -70, 4, -64, -19, -59, -44, -54, -69, -53, -94, -56, -120, -58, -145, -61, -167, -65),
        ),
    )

    /** Écrit [other] à main levée sur la page de [form]. */
    private fun SkikoComposeUiTest.hand(form: String, other: String, dots: Boolean) {
        val pad = onNode(hasContentDescription("Zone où tracer", substring = true))
        val area = pad.fetchSemanticsNode().size.let { androidx.compose.ui.geometry.Size(it.width.toFloat(), it.height.toFloat()) }
        val at = density.page(course.shapes.getValue(form), area, null, 0f)
        val shape = course.shapes.getValue(other)
        val dp = density.density
        shape.strokes.map { PenPath(it) }.forEach { path ->
            pad.performTouchInput {
                fun on(s: Float) = path.point(s).let { at.onScreen(it.x, it.y) + androidx.compose.ui.geometry.Offset(4 * dp * kotlin.math.sin(s / 60), 4 * dp * kotlin.math.cos(s / 70)) }
                down(on(0f))
                var s = 0f
                while (s < path.length) { s += 16f; moveTo(on(minOf(s, path.length))) }
                up()
            }
            pump(120)
        }
        if (dots) shape.dots.forEach { d -> pad.performTouchInput { down(at.onScreen(d[0].toFloat(), d[1].toFloat())); up() }; pump(80) }
    }

    /** Un doigt un peu tremblant suit la lettre ; [part] : jusqu'où (1 : tout, points compris). */
    private fun SkikoComposeUiTest.finger(screen: TraceScreen, part: Float, form: Int) {
        val shape = course.shapes.getValue(screen.forms[form])
        val pad = onNode(hasContentDescription("Zone où tracer", substring = true))
        val box = pad.fetchSemanticsNode().size
        val dp = density.density
        val area = androidx.compose.ui.geometry.Size(box.width.toFloat(), box.height.toFloat())
        val paths = shape.strokes.map { PenPath(it) }
        var left0 = paths.sumOf { it.length.toDouble() }.toFloat() * part
        val whole = density.page(shape, area, null, 0f)
        for ((i, path) in paths.withIndex()) {
            val at0 = if (density.isMark(shape, paths, i, area)) density.page(shape, area, path, 1f) else whole
            if (left0 <= 0f) break
            val end = minOf(path.length, left0)
            left0 -= path.length
            pad.performTouchInput {
                fun at(s: Float) = path.point(s).let { at0.onScreen(it.x, it.y) + androidx.compose.ui.geometry.Offset(5 * dp * kotlin.math.sin(s / 40), 5 * dp * kotlin.math.cos(s / 55)) }
                down(at(0f))
                var s = 0f
                while (s < end) { s += 14f; moveTo(at(minOf(s, end))) }
                up()
            }
            pump(700)
        }
        if (part >= 1f) shape.dots.forEach { d -> pad.performTouchInput { down(whole.onScreen(d[0].toFloat(), d[1].toFloat())); up() }; pump(200) }
        pump(300)
    }

    /** Tous les écrans d'une leçon, l'un après l'autre. */
    private fun plank(id: String, w: Int, h: Int, d: Float, f: Float, dark: Boolean) {
        val lesson = course.lesson(id)!!
        phone(w, h, d, f, dark, content = { ReadingLessonScreen(id, {}, {}) }) {
            lesson.screens.forEach { s ->
                pump(3500)
                shot(s.id.replace('#', '-'))
                skip(id, 1)
            }
            pump(1500)
            shot("$id-fin")
        }
    }

    /** Les cartes d'une séance : la question, puis sa réponse. */
    private fun cards(n: Int, o: List<String>, w: Int, h: Int, d: Float, f: Float, dark: Boolean, tag: String) {
        seed(n, days = 3, stability = if ("bien" in o) 14.0 else if ("cours" in o) 5.0 else null)
        phone(w, h, d, f, dark, content = { LettersReviewScreen({}) }) {
            pump(600)
            val session = labViewModels["lire-revision"] as LettersSession
            var i = 0
            var drawn = 0
            while (session.question != null && i < 9) {
                pump(1600)
                val kind = session.question!!::class.simpleName!!.removeSuffix("Question").lowercase()
                // « ecrit » : seulement les cartes à tracer, une fois juste, une fois faux.
                if ("ecrit" in o) {
                    (session.question as? DrawQuestion)?.let { q ->
                        val sure = drawn++ % 2 == 0
                        // Faux : les points oubliés, ou une autre lettre quand celle-ci n'en a pas.
                        val dotted = course.shapes.getValue(q.form.trace).dots.isNotEmpty()
                        hand(q.form.trace, if (sure || dotted) q.form.trace else "ب.seule", dots = sure || !dotted)
                        tap("Vérifier"); pump(1600)
                        shot("$tag-$i-${if (sure) "juste" else "faux"}")
                    }
                } else shot("$tag-$i-$kind")
                runOnUiThread { session.answer(true); session.next() }
                i++
            }
        }
    }
}
