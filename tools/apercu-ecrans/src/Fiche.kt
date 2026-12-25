package lab

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import io.github.leroyjg.arabe.data.ActivityResultEntity
import io.github.leroyjg.arabe.engine.PreparedMatch
import io.github.leroyjg.arabe.engine.PreparedMemory
import io.github.leroyjg.arabe.ui.activity.PlayerViewModel
import io.github.leroyjg.arabe.ui.activity.SessionKind
import java.time.LocalDate
import kotlinx.coroutines.runBlocking

/*
 * Les écrans posés de la fiche du Play Store (tools/fiche-play) : les vrais écrans de l'app, avec une progression d'élève régulier.
 * Usage : run.sh fiche:accueil:w360:h740:d4
 */

/** Une leçon par jour depuis [days] jours : la série de l'élève. */
private fun seedStreak(days: Int) {
    val lessons = level("medine-t1").chapters.first().activities.take(3)
    val rows = (0 until days).map { d ->
        val a = lessons[d % lessons.size]
        ActivityResultEntity(activityId = a.id, finishedAt = System.currentTimeMillis() - 86_400_000L * d, localDate = LocalDate.now().minusDays(d.toLong()).toString(), score = 1.0, firstTryCorrect = 5, exerciseCount = 5, xp = 10, passed = true)
    }
    runBlocking { Fakes.progress.insertAll(rows) }
}

/** Les [n] premiers chapitres du tome 1 finis, et trois leçons du suivant. */
private fun seedChapters(n: Int) {
    seedLessons(level("medine-t1"), n)
    val rows = level("medine-t1").chapters[n].activities.take(3).map { a -> ActivityResultEntity(activityId = a.id, finishedAt = System.currentTimeMillis(), localDate = LocalDate.now().toString(), score = 1.0, firstTryCorrect = 5, exerciseCount = 5, xp = 10, passed = true) }
    runBlocking { Fakes.progress.insertAll(rows) }
}

/** La leçon jouée juste jusqu'à l'écran [id] : la barre du haut avance comme pour de vrai. */
private fun playTo(id: String): PlayerViewModel {
    val (a, _) = find(id)
    val vm = PlayerViewModel(ready.course, ready.index, a.screens, SessionKind.Lesson(a)) {}
    var guard = 0
    while (vm.screen?.id != id && guard++ < 100) { if (vm.prepared != null) answerRight(vm); vm.next() }
    check(vm.screen?.id == id) { "écran $id introuvable" }
    return vm
}

@OptIn(ExperimentalTestApi::class)
object Fiche {
    fun run(o: List<String>, w: Int, h: Int, d: Float, dark: Boolean, tag: String) {
        val streak = o.firstOrNull { it.startsWith("serie") }?.removePrefix("serie")?.toInt() ?: 12
        when (val what = o.first()) {
            // Les chiffres et les promesses cités sur la fiche, comptés dans le contenu.
            "chiffres" -> {
                val lessons = ready.course.activities
                val minutes = lessons.map { io.github.leroyjg.arabe.engine.TimeEstimate.minutes(it) }.sorted()
                println("cours ${ready.course.levels.size}, leçons ${lessons.size}, durée moyenne ${"%.1f".format(minutes.average())} min, médiane ${minutes[minutes.size / 2]}, 9 sur 10 en ${minutes[minutes.size * 9 / 10]} min au plus, la plus longue ${minutes.last()}")
            }
            "accueil" -> { seedStreak(streak); o.firstOrNull { it.startsWith("faits") }?.let { seedChapters(it.removePrefix("faits").toInt()) }; phone(w, h, d, 1f, dark, content = main) { shot(tag) } }
            "cours" -> { seedStreak(streak); seedLessons(level("medine-t1"), 40); seedLessons(level("medine-t2"), 21); seedLessons(level("medine-t3"), 4); phone(w, h, d, 1f, dark, content = main) { tap("Choisir le tome"); pump(900); shot(tag) } }
            "reviser" -> {
                seedAll(t1 = 9, t2 = 0, share = 0.14, solid = true); seedStreak(streak); seedReviewDays(*(0L until streak).toList().toLongArray())
                phone(w, h, d, 1f, dark, content = main) { tap("Réviser"); shot(tag); tap("Tout réviser"); pump(900); shot("$tag-jour") }
            }
            "verbe" -> {
                listOf("medine-t1", "medine-t2").forEach { seedLessons(level(it), 40) }
                seedCards(23)
                phone(w, h, d, 1f, dark, content = main) {
                    tap("Réviser"); tap("Conjugaison"); pump(1500); tap("il est sorti"); pump(1500); shot("$tag-passe")
                    tap("Présent"); pump(900); shot("$tag-present")
                }
            }
            "badges" -> { seedLessons(level("medine-t1"), 35); seedLessons(level("medine-t2"), 20); container.badges.attach(ready.course); Thread.sleep(2500); phone(w, h, d, 1f, dark, content = { io.github.leroyjg.arabe.ui.badges.BadgesScreen(onBack = {}) }) { shot(tag) } }
            else -> {
                // fiche:<leçon>#<écran>[:juste|:faux|:moitie|:mot-<n>]
                val vm = playTo(what)
                phone(w, h, d, 1f, dark, content = { PlayedScreen(vm, find(what).first) }) {
                    pump(900)
                    if ("juste" in o) { runOnUiThread { answerRight(vm) }; pump(1200) }
                    if ("faux" in o) { runOnUiThread { answerWrong(vm) }; pump(1200) }
                    if ("moitie" in o) half(vm)
                    o.firstOrNull { it.startsWith("mot-") }?.let { touchWord(it.removePrefix("mot-").toInt()) }
                    shot(tag)
                }
            }
        }
    }

    /** Un jeu à moitié joué : quelques paires trouvées. */
    private fun SkikoComposeUiTest.half(vm: PlayerViewModel) {
        runOnUiThread {
            when (val p = vm.prepared) {
                is PreparedMatch -> p.left.indices.take(3).forEach { l -> vm.tapMatch(l, null); vm.tapMatch(null, p.right.indexOfFirst { it.id == p.left[l].id }) }
                is PreparedMemory -> {
                    val ids = p.cards.map { it.item.id }.distinct()
                    ids.take(3).forEach { id -> vm.tapMemory(p.cards.indexOfFirst { it.item.id == id }); vm.tapMemory(p.cards.indexOfLast { it.item.id == id }) }
                    vm.tapMemory(p.cards.indexOfFirst { it.item.id == ids[3] })
                }
                else -> error("rien à jouer à moitié")
            }
        }
        pump(1500)
    }

    /** Touche le [n]-ième mot arabe d'un dialogue : sa bulle s'ouvre. */
    private fun SkikoComposeUiTest.touchWord(n: Int) {
        val words = onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text?.any { it in '\u0600'..'\u06ff' } == true && node.boundsInRoot.height > 10 && node.size.width < 300 * density.density / 2
        }
        words.forEachIndexed { i, x -> println("  mot $i : ${x.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text} ${x.boundsInRoot}") }
        val c = words[n].boundsInRoot.center
        onAllNodes(isRoot())[0].performTouchInput { click(c) }; pump(900)
    }
}
