package lab

import androidx.compose.ui.test.*
import androidx.lifecycle.viewmodel.compose.labViewModels
import io.github.leroyjg.arabe.ui.activity.ActivityScreen
import io.github.leroyjg.arabe.ui.activity.PlayerViewModel

/**
 * Les sons d'une leçon (choix de l'utilisateur, 24 décembre) : la correction ne se lit jamais toute seule, son haut-parleur la fait
 * entendre, et le son d'un écran s'arrête dès qu'on passe au suivant. Le lecteur d'ici ne joue rien : il note ce que l'app lui demande.
 */
@OptIn(ExperimentalTestApi::class)
fun sonsControle(lessons: List<String> = listOf("medine-t1.l01.vocab-1", "medine-t1.l02.grammar-1", "medine-t3.l03.quiz", "ajroumiya.l04.grammar-1")) {
    var bad = 0
    var answers = 0
    var speakers = 0
    val journal = container.audio.journal
    for (id in lessons) {
        val activity = ready.course.activity(id) ?: error("leçon inconnue : $id")
        labViewModels.clear()
        phone(content = { ActivityScreen(activityId = id, onClose = {}) }) {
            pump(900)
            val vm = labViewModels["lecon-$id"] as PlayerViewModel
            var i = 0
            fun check(ok: Boolean, what: String) { if (!ok) { bad++; println("  NON : ${vm.screen?.id} : $what (${journal.joinToString(" ")})") } }
            while (vm.result == null && i++ < activity.screens.size * 3) {
                pump(900)
                if (vm.prepared != null) {
                    journal.clear()
                    runOnUiThread { if (i % 3 == 1 && !vm.isRetry) answerWrong(vm) else answerRight(vm) }
                    pump(2_500)
                    answers++
                    check("joue" !in journal, "la correction se lit toute seule")
                    if (vm.feedback?.sound != null && vm.feedback?.answerAr != null) {
                        journal.clear()
                        onAllNodes(hasContentDescription("Écouter")).onLast().performClick()
                        pump(200)
                        speakers++
                        check(journal.lastOrNull() == "joue", "le haut-parleur de la correction ne joue rien")
                    }
                }
                journal.clear()
                runOnUiThread { vm.next() }
                pump(100)
                check(journal.firstOrNull() == "arrête", "le son de l'écran quitté continue")
            }
            check(vm.result != null, "la leçon ne finit pas")
        }
    }
    println("$answers réponses, $speakers haut-parleurs touchés")
    println(if (bad == 0) "tout est juste" else "$bad erreur(s)")
}
