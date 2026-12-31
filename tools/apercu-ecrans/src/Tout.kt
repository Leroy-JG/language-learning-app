package lab

import androidx.compose.ui.test.*
import androidx.lifecycle.viewmodel.compose.labViewModels
import io.github.leroyjg.arabe.data.learnerToday
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.data.toCard
import io.github.leroyjg.arabe.data.toEntity
import io.github.leroyjg.arabe.ui.activity.PlayerViewModel
import io.github.leroyjg.arabe.ui.activity.ReviewKind
import io.github.leroyjg.arabe.ui.activity.ReviewPlanHolder
import io.github.leroyjg.arabe.ui.activity.ReviewSessionScreen
import io.github.leroyjg.arabe.ui.activity.SessionKind
import io.github.leroyjg.arabe.ui.review.DailyReview
import java.time.LocalDate
import kotlin.random.Random
import kotlinx.coroutines.runBlocking

/*
 * « Tout réviser » : la séance qui mélange vocabulaire, grammaire et conjugaison, jouée en entier par l'app elle-même.
 */

/** Un élève : les premiers chapitres des tomes 1 et 2 sont faits, avec des souvenirs plus ou moins solides et en retard. */
fun seedAll(t1: Int = 23, t2: Int = 12, share: Double = 0.35, solid: Boolean = false, seed: Int = 5) {
    runBlocking { Fakes.progress.deleteAll(); Fakes.review.deleteCards(); Fakes.review.deleteLogs() }
    container.dailyReview.clear()
    labViewModels.clear()
    val random = Random(seed)
    val sch = container.review.scheduler
    val today = container.review.today()
    val cards = mutableListOf<ReviewCard>()
    for ((id, n) in listOf("medine-t1" to t1, "medine-t2" to t2)) {
        seedLessons(level(id), n, learnerToday().minusDays(2))
        level(id).chapters.take(n).forEach { ch ->
            fun card(key: String, kind: CardKind): ReviewCard {
                var c = sch.create(key, kind, listOf(Grade.AGAIN, Grade.HARD, Grade.GOOD, Grade.GOOD).random(random), today - random.nextLong(20, 60))
                if (solid) {
                    // Un élève régulier : des souvenirs solides, dus depuis un jour ou deux au plus.
                    repeat(random.nextInt(1, 5)) { c = sch.review(c, Grade.GOOD, c.dueDay) }
                    val shift = if (random.nextDouble() < share) today - random.nextLong(0, 3) - c.dueDay else today + 6 - c.dueDay
                    return c.copy(lastReviewDay = c.lastReviewDay + shift, dueDay = c.dueDay + shift)
                }
                repeat(random.nextInt(0, 4)) { if (c.dueDay < today) c = sch.review(c, Grade.GOOD, c.dueDay) }
                return if (random.nextDouble() < share) c.copy(dueDay = today - random.nextLong(0, 4)) else c.copy(dueDay = today + 5)
            }
            ch.items.filter { it.review }.forEach { cards += card(it.id, CardKind.ITEM) }
            ch.activities.filter { it.isGrammarTopic }.forEach { cards += card(it.id, CardKind.GRAMMAR) }
        }
    }
    runBlocking { Fakes.review.upsertCards(cards.map { it.toEntity() }) }
}

private fun kindOf(key: String) = when {
    key.startsWith("conj:") -> CardKind.CONJUGATION
    key.startsWith("w:") || key.startsWith("p:") -> CardKind.ITEM
    else -> CardKind.GRAMMAR
}

private fun player() = labViewModels["revision-tout"] as PlayerViewModel

private fun letter(vm: PlayerViewModel): Char = when ((vm.kind as SessionKind.FullReview).modules[vm.screen?.id]) {
    CardKind.ITEM -> 'v'; CardKind.GRAMMAR -> 'G'; CardKind.CONJUGATION -> 'c'; CardKind.READING, null -> '?'
}

/** Répond à la question affichée ([wrong] : faux), puis passe à la suivante. */
private fun play(vm: PlayerViewModel, wrong: Boolean) {
    if (vm.prepared != null) { if (wrong && !vm.isRetry) answerWrong(vm) else answerRight(vm) }
    vm.next()
}

@OptIn(ExperimentalTestApi::class)
private fun SkikoComposeUiTest.openAll() {
    tap("Réviser", substring = false)
    // La conjugaison du jour se calcule en arrière-plan.
    repeat(20) { Thread.sleep(100); pump(100) }
}

@OptIn(ExperimentalTestApi::class)
private fun SkikoComposeUiTest.startAll() {
    tap("Tout réviser"); pump(1200)
    tap("Commencer"); pump(300)
    var n = 0
    while (labViewModels["revision-tout"] == null && n++ < 100) { Thread.sleep(50); pump(50) }
    pump(700)
}

@OptIn(ExperimentalTestApi::class)
fun toutReviser(w: Int, h: Int, d: Float, f: Float, dark: Boolean, tag: String) = phone(w, h, d, f, dark, content = main) {
    openAll(); shot("$tag-1-reviser")
    tap("Tout réviser"); pump(1200); shot("$tag-2-fiche")
    tap("Commencer"); pump(300)
    var n = 0
    while (labViewModels["revision-tout"] == null && n++ < 100) { Thread.sleep(50); pump(50) }
    pump(700)
    val vm = player()
    val shown = mutableSetOf<Char>()
    var i = 0
    while (vm.result == null && i < 600) {
        val c = letter(vm)
        // La première question de chaque sorte.
        if (vm.prepared != null && shown.add(c)) { pump(700); shot("$tag-3-$c") }
        runOnUiThread { play(vm, wrong = i % 7 == 3) }
        i++
    }
    pump(2500); shot("$tag-4-fin")
}

@OptIn(ExperimentalTestApi::class)
fun toutControle() {
    var bad = 0
    fun check(ok: Boolean, what: String) { if (!ok) { bad++; println("  NON : $what") } }
    for ((name, t1, t2, share) in listOf(Quad("débutant", 3, 0, 0.8), Quad("régulier", 23, 12, 0.2), Quad("en retard", 23, 31, 0.9))) {
        for (leaveAt in listOf(null, 30)) {
            seedAll(t1, t2, share, solid = name == "régulier")
            val review = container.review; val sch = review.scheduler; val today = review.today(); val planner = ReviewPlanner(ready.course, sch)
            fun cards() = runBlocking { review.idle(); Fakes.review.allCards().mapNotNull { it.toCard() } }
            fun left(): List<Int> { val all = cards(); val v = DailyReview.vocabularyBlock(container.dailyReview, planner, all, today, true); val g = DailyReview.grammarBlock(container.dailyReview, planner, all, today); return listOf(v, g).map { b -> all.count { it.key in b && sch.isDue(it, today) } } }
            phone(content = main) {
                openAll()
                val before = left()
                startAll()
                val vm = player(); val modules = (vm.kind as SessionKind.FullReview).modules
                val order = StringBuilder(); val missed = mutableSetOf<String>(); val seen = mutableListOf<String>()
                var i = 0
                while (vm.result == null && i < 900 && (leaveAt == null || seen.size < leaveAt)) {
                    val s = vm.screen!!; val wrong = i % 6 == 2
                    if (vm.prepared != null && !vm.isRetry) { seen += s.id; if (wrong) missed += s.id }
                    order.append(if (vm.isRetry) letter(vm).lowercaseChar() + "'" else if (vm.prepared == null) "(règle)" else letter(vm))
                    runOnUiThread { play(vm, wrong) }
                    i++
                }
                if (leaveAt != null) {
                    // On quitte pendant qu'on lit la correction d'une dernière réponse : elle compte aussi.
                    while (vm.prepared == null || vm.isRetry) runOnUiThread { play(vm, wrong = false) }
                    seen += vm.screen!!.id
                    runOnUiThread { answerRight(vm); vm.leave(); vm.next(); vm.leave() }
                }
                pump(800)
                runBlocking { container.progress.idle() }
                val rows = runBlocking { Fakes.progress.all() }.filter { it.activityId.startsWith("revision:") }
                println("$name${if (leaveAt != null) ", quitté après $leaveAt réponses" else ""} : à faire $before, ${modules.size} écrans, joués $i")
                println("  ordre : ${order.toString().take(260)}")
                println("  historique : ${rows.map { "${it.activityId.removePrefix("revision:")} ${it.firstTryCorrect}/${it.exerciseCount}" }}")
                // Un exercice à plusieurs réponses « raté » par l'essai peut être accepté : l'app fait foi.
                val counted = rows.sumOf { it.exerciseCount }
                check(counted == seen.size, "$counted exercices comptés pour ${seen.size} faits")
                val logs = runBlocking { Fakes.review.allLogs() }.filter { it.day == today }
                println("  notes : ${logs.groupBy { kindOf(it.cardKey) }.map { (k, l) -> "$k ${l.size}" }}")
                val words = seen.filter { modules[it] == CardKind.ITEM }.size
                check(logs.count { kindOf(it.cardKey) == CardKind.ITEM } == words, "un mot vu n'est pas noté")
                val after = left()
                println("  reste : mots et points $after")
                if (leaveAt == null) {
                    check(after.sum() == 0, "il reste $after")
                    check(vm.result != null, "la séance ne finit pas")
                    tap("Continuer"); repeat(20) { Thread.sleep(100); pump(100) }
                    val still = onAllNodes(hasText("Tout réviser")).fetchSemanticsNodes(atLeastOneRootRequired = false).size
                    check(still == 0, "le bouton « Tout réviser » est encore là")
                } else {
                    check(after[0] == before[0] - words, "mots restants : ${after[0]} au lieu de ${before[0] - words}")
                    check(vm.result == null, "l'écran de fin s'affiche en quittant")
                }
            }
        }
    }
    println(if (bad == 0) "tout est juste" else "$bad erreur(s)")
}

private data class Quad(val name: String, val t1: Int, val t2: Int, val share: Double)

/** L'onglet Réviser quand une partie du jour est déjà faite ([done] : les modules finis). */
@OptIn(ExperimentalTestApi::class)
fun toutReste(done: Set<CardKind>, w: Int, h: Int, d: Float, f: Float, dark: Boolean, tag: String) {
    seedAll(solid = true, share = 0.2)
    val review = container.review; val sch = review.scheduler; val today = review.today(); val planner = ReviewPlanner(ready.course, sch)
    val all = runBlocking { Fakes.review.allCards().mapNotNull { it.toCard() } }
    val block = DailyReview.vocabularyBlock(container.dailyReview, planner, all, today, true) + DailyReview.grammarBlock(container.dailyReview, planner, all, today)
    val after = all.filter { it.key in block && it.kind in done }.map { sch.review(it, Grade.GOOD, today) }
    runBlocking { Fakes.review.upsertCards(after.map { it.toEntity() }) }
    phone(w, h, d, f, dark, content = main) {
        openAll(); shot("$tag-1")
        tap("Grammaire"); shot("$tag-2")
        tap("Conjugaison"); pump(1200); shot("$tag-3")
        if (onAllNodes(hasText("Tout réviser")).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()) { tap("Tout réviser"); pump(1200); shot("$tag-4") }
    }
}

/** « Réviser les mots » : tout ce qui reste du bloc du jour en une séance ; les autres mots et les listes, douze minutes au plus. */
@OptIn(ExperimentalTestApi::class)
fun motsControle() {
    var bad = 0
    for ((name, t1, t2, share) in listOf(Quad("débutant", 3, 0, 0.8), Quad("en retard", 23, 31, 0.9))) {
        for (filter in listOf(null, ReviewKind.EXTRA, "faible", "fort", "favoris")) {
            seedAll(t1, t2, share)
            val review = container.review; val today = review.today(); val planner = ReviewPlanner(ready.course, review.scheduler)
            val all = runBlocking { Fakes.review.allCards().mapNotNull { it.toCard() } }
            val block = DailyReview.vocabularyBlock(container.dailyReview, planner, all, today, true)
            phone(content = { ReviewSessionScreen(ReviewKind.VOCABULARY, null, filter, {}, {}) }) {
                pump(100)
                // La séance se compose en arrière-plan, au vrai rythme de l'ordinateur.
                val holder = labViewModels.values.filterIsInstance<ReviewPlanHolder>().single()
                while (holder.loading) { Thread.sleep(50); pump(50) }
                pump(500)
                val vm = labViewModels["revision-vocabulaire-null-$filter"] as? PlayerViewModel
                val byKey = all.associateBy { it.key }
                val keys = vm?.let { v -> v.screens().mapNotNull { (it as? io.github.leroyjg.arabe.content.McqScreen)?.item ?: (it as? io.github.leroyjg.arabe.content.TypingScreen)?.item } }.orEmpty()
                val minutes = keys.sumOf { planner.vocabularyCost(byKey.getValue(it), today, true) } / 60.0
                println("$name, ${filter ?: "bloc du jour"} : ${keys.size} mots, ${"%.1f".format(minutes)} min (bloc ${block.size})")
                if (minutes > 12.0 || filter == null && keys.toSet() != block.toSet()) { bad++; println("  NON") }
            }
        }
    }
    println(if (bad == 0) "TOUT VA BIEN" else "$bad PROBLÈMES")
}

/** Les écrans d'une séance (l'app ne les montre qu'un à un). */
@Suppress("UNCHECKED_CAST")
private fun PlayerViewModel.screens(): List<io.github.leroyjg.arabe.content.Screen> =
    PlayerViewModel::class.java.getDeclaredField("screens").apply { isAccessible = true }.get(this) as List<io.github.leroyjg.arabe.content.Screen>
