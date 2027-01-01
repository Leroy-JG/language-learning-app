package lab

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.lifecycle.viewmodel.compose.labViewModels
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.reading.*
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Memory
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.ui.reading.*
import java.io.File
import kotlin.random.Random

/** Contrôle automatique de « L'alphabet arabe » : chaque écran de chaque leçon, puis chaque carte de Réviser aux trois étapes. */
@OptIn(ExperimentalTestApi::class)
object ScanLire {
    fun run(w: Int, h: Int, fs: Float, arScale: Float, shard: Int, shards: Int, dark: Boolean, file: String) {
        container.settings.update { it.copy(welcomeSeen = true, arabicScale = arScale, autoPlay = false, world = World.READING) }
        val course = Lire.course
        val out = mutableListOf<Finding>()
        val t0 = System.nanoTime()
        var count = 0
        course.lessons.filterIndexed { i, _ -> i % shards == shard }.forEach { lesson ->
            guarded(lesson.id, out) {
                labViewModels.clear()
                phone(w, h, 1f, fs, dark, content = { ReadingLessonScreen(lesson.id, {}, {}) }) {
                    if (lesson.round != null) {
                        count += round(lesson, out)
                        return@phone
                    }
                    val vm = labViewModels["lire-${lesson.id}"] as ReadingLessonViewModel
                    for (screen in lesson.screens) {
                        pump(300)
                        inspect(screen.id, "question", out)
                        count++
                        if (screen is ReadingExercise) {
                            runOnUiThread { vm.answer(false) }
                            pump(900)
                            inspect(screen.id, "correction", out)
                            visible(screen.id, h, out)
                        }
                        runOnUiThread { vm.next() }
                    }
                }
            }
        }
        val planner = ReadingPlanner(course, container.review.scheduler)
        val done = course.lessons.map { it.id }.toSet()
        val today = container.review.today()
        for ((name, stability) in listOf("nouvelle" to 1.0, "encours" to 5.0, "sue" to 14.0)) {
            // Une carte par séance : le planificateur n'en prend jamais deux de la même lettre.
            course.deck.cards.keys.filterIndexed { i, _ -> i % shards == shard }.forEach { key ->
                guarded("$key-$name", out) {
                    val card = ReviewCard(key, CardKind.READING, Memory(stability, 6.0), today - 40, today, 3, 0, Grade.GOOD)
                    val question = planner.session(listOf(card), done, today, Random(1)).firstOrNull()
                    if (question == null) out += Finding("sans-question", key, name, "", "")
                    else {
                        labViewModels.clear()
                        labViewModels["lire-revision"] = LettersSession(listOf(question), container.review) { _, _, _ -> }
                        phone(w, h, 1f, fs, dark, content = { LettersReviewScreen({}) }) {
                            pump(300)
                            inspect(key, "carte $name", out)
                            count++
                            if (question is SayQuestion) {
                                tap("Voir", substring = false)
                                inspect(key, "dos $name", out)
                            }
                        }
                    }
                }
            }
        }
        File(outDir, file).writeText(out.joinToString("\n") { f -> listOf(f.kind, f.id, f.phase, f.text.replace('\n', ' ').replace('\t', ' '), f.detail).joinToString("\t") })
        println("lire $shard/$shards : $count écrans en ${(System.nanoTime() - t0) / 1_000_000_000} s, ${out.groupingBy { it.kind }.eachCount()}")
    }

    /** Une manche : sa page d'ouverture, ses vingt questions avant et après une erreur, et le score avec tout à réentendre. */
    private fun SkikoComposeUiTest.round(lesson: ReadingLesson, out: MutableList<Finding>): Int {
        val vm = labViewModels["manche-${lesson.id}"] as SpeedViewModel
        pump(900)
        inspect(lesson.id, "but du jeu", out)
        runOnUiThread { vm.start() }
        pump(900)
        while (vm.phase == SpeedPhase.PLAY) {
            val id = vm.turn.question.id
            pump(300)
            inspect(id, "question", out)
            runOnUiThread { vm.answer(vm.turn.choices.first { it != vm.turn.right }) }
            pump(300)
            inspect(id, "correction", out)
            runOnUiThread { vm.next() }
        }
        pump(1800)
        inspect(lesson.id, "score", out)
        return vm.marks.size + 2
    }

    private fun SkikoComposeUiTest.visible(id: String, h: Int, out: MutableList<Finding>) {
        val b = onAllNodes(hasText("Continuer")).fetchSemanticsNodes(atLeastOneRootRequired = false)
        if (b.isEmpty()) out += Finding("sans-continuer", id, "correction", "", "") else b.forEach { if (it.positionInRoot.y + it.size.height > h + 1) out += Finding("continuer-dehors", id, "correction", "", "y=${it.positionInRoot.y}") }
    }

    private fun guarded(id: String, out: MutableList<Finding>, block: () -> Unit) = try { block() } catch (e: Throwable) {
        out += Finding("PLANTAGE", id, "", e.toString().take(300), e.stackTrace.filter { "leroyjg" in it.className }.take(4).joinToString(" < "))
        Unit
    }
}
