package lab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.content.Level
import io.github.leroyjg.arabe.data.ActivityResultEntity
import io.github.leroyjg.arabe.data.StudyRecord
import io.github.leroyjg.arabe.review.*
import io.github.leroyjg.arabe.data.toEntity
import io.github.leroyjg.arabe.ui.main.MainScreen
import androidx.lifecycle.viewmodel.compose.labViewModels
import io.github.leroyjg.arabe.data.learnerToday
import io.github.leroyjg.arabe.ui.activity.ActivityScreen
import io.github.leroyjg.arabe.ui.regularity.RegularityScreen
import io.github.leroyjg.arabe.ui.review.FullReviewScreen
import java.time.LocalDate
import kotlinx.coroutines.runBlocking

fun welcome() = container.settings.update { it.copy(welcomeSeen = true, greetedDay = container.review.today()) }

/** Marque comme réussies toutes les leçons des [n] premiers chapitres du cours [level]. */
fun seedLessons(level: Level, n: Int, day: LocalDate = learnerToday().minusDays(1)) {
    val rows = level.chapters.take(n).flatMap { it.activities }.mapIndexed { i, a ->
        ActivityResultEntity(activityId = a.id, finishedAt = System.currentTimeMillis() - 86_400_000L + i, localDate = day.toString(), score = 1.0, firstTryCorrect = 5, exerciseCount = 5, xp = 10, passed = true)
    }
    runBlocking { Fakes.progress.insertAll(rows) }
}

fun plain(marked: String) = io.github.leroyjg.arabe.arabic.Markup.parse(marked).segments.joinToString("") { it.text }

fun level(id: String) = ready.course.levels.first { it.id == id }

@OptIn(ExperimentalTestApi::class)
fun SkikoComposeUiTest.tap(text: String, substring: Boolean = true, index: Int = 0) {
    onAllNodes(hasText(text, substring = substring) or hasContentDescription(text, substring = substring))[index].performClick()
    // La souris de l'essai s'en va : sur un téléphone, rien ne reste grisé après un appui.
    onAllNodes(isRoot())[0].performMouseInput { moveTo(androidx.compose.ui.geometry.Offset(1f, 1f)) }
    pump(900)
}

@OptIn(ExperimentalTestApi::class)
fun SkikoComposeUiTest.dump(prefix: String = "") {
    onAllNodes(isRoot()).fetchSemanticsNodes().forEach { root ->
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode, d: Int) {
            val t = n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString("|") { it.text }
            val c = n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.joinToString("|")
            if (t != null || c != null) println(prefix + " ".repeat(d) + (t ?: "") + (c?.let { " [$it]" } ?: "") + " " + n.boundsInRoot)
            n.children.forEach { walk(it, d + 1) }
        }
        walk(root, 0)
    }
}

/** Cartes de révision variées pour les [n] premiers chapitres du tome 1 : faibles, moyennes, fortes. */
fun seedCards(n: Int = 8, levelId: String = "medine-t1") {
    val sch = container.review.scheduler
    val today = container.review.today()
    val cards = mutableListOf<ReviewCard>()
    level(levelId).chapters.take(n).forEachIndexed { c, ch ->
        ch.items.filter { it.review }.forEachIndexed { i, it0 ->
            val grade = when (i % 5) { 0 -> Grade.AGAIN; 1 -> Grade.HARD; 2 -> Grade.GOOD; else -> Grade.EASY }
            var card = sch.create(it0.id, CardKind.ITEM, grade, today - 12 + c)
            if (i % 5 > 2) card = sch.review(card, Grade.EASY, today - 2)
            cards += card
        }
        ch.activities.filter { it.isGrammarTopic }.forEachIndexed { i, a ->
            cards += sch.create(a.id, CardKind.GRAMMAR, if (i % 3 == 0) Grade.AGAIN else Grade.GOOD, today - 10 + c)
        }
    }
    runBlocking { Fakes.review.upsertCards(cards.map { it.toEntity() }) }
}

fun seedReviewDays(vararg ago: Long) {
    val rows = ago.map { d -> ActivityResultEntity(activityId = "revision:vocabulaire", finishedAt = 0, localDate = learnerToday().minusDays(d).toString(), score = 1.0, firstTryCorrect = 9, exerciseCount = 10, xp = 0, passed = true) }
    runBlocking { Fakes.progress.insertAll(rows) }
}

fun find(id: String): Pair<io.github.leroyjg.arabe.content.Activity, io.github.leroyjg.arabe.content.Screen> =
    ready.course.activities.firstNotNullOf { a -> a.screens.firstOrNull { it.id == id }?.let { a to it } }

/** L'app ; « Tout réviser » et « Voir plus » (Ma régularité) ouvrent vraiment leur écran (la navigation d'Android n'existe pas ici). */
val main: @androidx.compose.runtime.Composable () -> Unit = {
    var all by remember { mutableStateOf(false) }
    var regularity by remember { mutableStateOf(false) }
    if (all) FullReviewScreen(onClose = { all = false; labViewModels.clear() }, onOpenLesson = {})
    else if (regularity) RegularityScreen(onBack = { regularity = false })
    else MainScreen({}, { all = true }, {}, {}, { _, _ -> }, {}, { regularity = true }, {}, {})
}

/**
 * Plus de deux mois d'étude jusqu'à aujourd'hui, toujours les mêmes : quelques jours manqués, des jours de leçons ou de révision seuls,
 * une leçon commencée sans être finie, et le temps compté seulement depuis 40 jours.
 */
fun seedRegularity(days: Int = 70) {
    val lessons = level("medine-t1").chapters.flatMap { it.activities }.iterator()
    val today = learnerToday()
    val rows = mutableListOf<ActivityResultEntity>()
    val times = mutableListOf<StudyRecord>()
    fun done(id: String, day: LocalDate) { rows += ActivityResultEntity(activityId = id, finishedAt = 0, localDate = day.toString(), score = 1.0, firstTryCorrect = 5, exerciseCount = 5, xp = 10, passed = true) }
    for (ago in days downTo 0) {
        val day = today.minusDays(ago.toLong())
        val r = (ago * 37 + 11) % 17
        if (ago in listOf(12, 14, 31, 44, 45)) continue
        val lesson = if (r == 3) 0 else 9 + r * 2
        val words = if (r == 5) 0 else 5 + r % 7
        val rules = if (r % 3 == 0) 0 else 3 + r % 4
        val verbs = if (r % 2 == 0) 0 else 2 + r % 4
        if (ago == 20) { // une leçon commencée, pas finie
            times += StudyRecord(day.toString(), 4 * 60_000L, 0, 0)
            continue
        }
        repeat(if (lesson == 0) 0 else 1 + lesson / 11) { if (lessons.hasNext()) done(lessons.next().id, day) }
        if (words > 0) done("revision:vocabulaire", day)
        if (words > 0 && rules > 0) done("revision:grammaire", day)
        if (words > 0 && verbs > 0) done("revision:conjugaison", day)
        // Des secondes en plus : les minutes affichées doivent quand même s'additionner juste.
        fun ms(minutes: Int) = if (minutes == 0) 0L else minutes * 60_000L + (ago * 7919L + minutes * 1231L) % 60_000L
        if (ago < 40) times += StudyRecord(day.toString(), ms(lesson), ms(words), if (words > 0) ms(rules) else 0, if (words > 0) ms(verbs) else 0)
    }
    runBlocking { Fakes.progress.insertAll(rows) }
    container.studyTime.replaceAll(times)
}

@OptIn(ExperimentalTestApi::class)
object Scenes {
    /** nom[:option…] ; options : w360, h740, f1.3 (texte), a1.3 (arabe), nuit, faux, d1 (densité), y500 (défilement), sv (sans voyelles). */
    fun run(spec: String) {
        welcome()
        val parts = spec.split(':')
        val name = parts[0]
        val o = parts.drop(1)
        fun num(k: String, d: Float) = o.firstOrNull { it.startsWith(k) && it.drop(1).toFloatOrNull() != null }?.drop(1)?.toFloat() ?: d
        val w = num("w", 411f).toInt(); val h = num("h", 891f).toInt(); val f = num("f", 1f); val d = num("d", 2f)
        val dark = "nuit" in o
        container.settings.update { it.copy(arabicScale = num("a", 1f), showHarakat = "sv" !in o) }
        val tag = spec.replace(Regex("[^A-Za-z0-9.-]+"), "_")
        if (name.startsWith("lire")) {
            Lire.run(name, o, w, h, d, f, dark, tag)
            return
        }
        if (name.contains('#')) {
            val (a, s) = find(name)
            val one = One(a, s)
            phone(w, h, d, f, dark, content = { OneScreen(one) }) {
                if ("faux" in o) { runOnUiThread { answerWrong(one.vm) }; pump(900) }
                if ("juste" in o) { runOnUiThread { answerRight(one.vm) }; pump(900) }
                shot(tag)
            }
            return
        }
        // Les cours, sans la question du premier lancement (« lire-choix » la montre).
        if (name != "bienvenue") container.settings.update { it.copy(world = World.COURSES) }
        when (name) {
            "tout-juste" -> toutJuste()
            "fin-quiz-0" -> finLecon("medine-t1.l01.quiz", true, tag, dark = dark)
            "fin-quiz" -> finLecon("medine-t1.l01.quiz", false, tag, dark = dark)
            "fin-lecon" -> finLecon("medine-t1.l04.vocab-1", false, tag, dark = dark)
            "fin-lecon-0" -> finLecon("medine-t1.l04.vocab-1", true, tag, dark = dark)
            "accueil" -> phone(w, h, d, f, dark, content = main) { shot(tag) }
            // Trois leçons faites dans le premier chapitre : leçon faite, leçon proposée, leçons à venir.
            "chemin" -> {
                val rows = level("medine-t1").chapters.first().activities.take(3).mapIndexed { i, a -> ActivityResultEntity(activityId = a.id, finishedAt = System.currentTimeMillis() - 86_400_000L + i, localDate = learnerToday().toString(), score = 1.0, firstTryCorrect = 5, exerciseCount = 5, xp = 10, passed = true) }
                runBlocking { Fakes.progress.insertAll(rows) }
                phone(w, h, d, f, dark, content = main) { shot(tag) }
            }
            // Le premier chapitre terminé, toutes les cartes fermées.
            "termine" -> { seedLessons(level("medine-t1"), 1); phone(w, h, d, f, dark, content = main) { pump(1500); tap("Fermer le chapitre"); pump(1500); shot(tag) } }
            "accueil-plein" -> { seedLessons(level("medine-t1"), 14); phone(w, h, d, f, dark, content = main) { shot(tag) } }
            "changer" -> {
                seedLessons(level("medine-t1"), 14)
                phone(content = main) {
                    shot("changer-1-avant")
                    tap("Tome de Médine 1")
                    shot("changer-2-menu")
                    tap("Morphologie 1")
                    shot("changer-3-apres")
                }
            }
            "vide" -> phone(w, h, d, f, dark, content = main) {
                tap("Réviser"); shot("$tag-1")
                tap("Rechercher un mot"); shot("$tag-2")
            }
            // La fiche d'un verbe : son tableau de conjugaison.
            "verbe" -> { seedCards(); phone(w, h, d, f, dark, content = main) { tap("Réviser"); tap("Conjugaison"); pump(1500); tap("il est sorti"); pump(1500); shot(tag) } }
            // « Tout réviser » : la fiche, deux questions, puis la fin (une réponse sur sept est fausse).
            // Quelque chose a déjà été appris aujourd'hui : pas de fenêtre.
            "jour-fait" -> {
                seedAll()
                runBlocking {
                    val card = container.review.dao.allCards().first()
                    Fakes.review.upsertCards(listOf(card.copy(lastReviewDay = container.review.today(), dueDay = container.review.today() + 3)))
                }
                container.settings.update { it.copy(greetedDay = -1L) }
                phone(w, h, d, f, dark, content = main) {
                    pump(1500); Thread.sleep(2500); pump(1500)
                    check(onAllNodes(hasText("Révisons ce qu", substring = true)).fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()) { "la fenêtre s'ouvre alors que la journée a déjà commencé" }
                    println("déjà travaillé aujourd'hui : pas de fenêtre")
                }
            }
            // La première ouverture de la journée : la fenêtre du jour (« jour:n6 » : les six premiers chapitres du tome 1 seulement).
            "jour" -> {
                val n = o.firstOrNull { it.startsWith("n") && it.drop(1).toIntOrNull() != null }?.drop(1)?.toInt()
                if (n == null) seedAll() else seedAll(t1 = n, t2 = 0)
                container.settings.update { it.copy(greetedDay = -1L) }
                phone(w, h, d, f, dark, content = main) {
                    pump(1500); Thread.sleep(2500); pump(1500); shot("$tag-1")
                    fun window() = onAllNodes(hasText("Révisons ce qu", substring = true)).fetchSemanticsNodes(atLeastOneRootRequired = false).size
                    check(window() == 1) { "la fenêtre du jour ne s'ouvre pas" }
                    if ("lancer" in o) {
                        onAllNodes(hasText("Réviser")).onLast().performClick(); pump(600); Thread.sleep(2500); pump(1500); shot("$tag-2-seance")
                        check(labViewModels["revision-tout"] != null) { "« Réviser » ne lance pas la séance" }
                    } else {
                        // Sur un tout petit écran aux gros caractères, les boutons sont plus bas dans la fenêtre.
                        onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(durationMillis = 300) }; pump(900); shot("$tag-bas")
                        tap("Plus tard"); pump(900); Thread.sleep(500); pump(900)
                        check(window() == 0) { "la fenêtre ne se ferme pas, ou revient" }
                        tap("Réviser"); pump(1500); tap("Tout réviser"); pump(1500); shot("$tag-2-fiche")
                    }
                    println("fenêtre du jour : ouverte une fois, tout va bien")
                }
            }
            "tout" -> { seedAll(); toutReviser(w, h, d, f, dark, tag) }
            // La même séance pour plusieurs élèves, sans image : chaque réponse est-elle notée au bon endroit ?
            "tout-controle" -> toutControle()
            "mots-controle" -> motsControle()
            "sons" -> sonsControle()
            // Réviser quand les mots du jour (et la grammaire) sont déjà faits : le bandeau dit ce qui reste.
            "reste-1" -> toutReste(setOf(CardKind.ITEM), w, h, d, f, dark, tag)
            "reste-2" -> toutReste(setOf(CardKind.ITEM, CardKind.GRAMMAR), w, h, d, f, dark, tag)
            // Un des trois chiffres de Réviser touché : la liste ne montre plus que ces mots.
            "reviser-filtre" -> { seedCards(); phone(w, h, d, f, dark, content = main) { tap("Réviser"); tap("À revoir"); shot(tag) } }
            "reviser" -> {
                seedCards(); seedReviewDays(0, 1, 2)
                phone(w, h, d, f, dark, content = main) {
                    tap("Réviser"); shot("$tag-1-mots")
                    tap("Grammaire"); shot("$tag-2-grammaire")
                    tap("Conjugaison"); pump(1500); shot("$tag-3-conjugaison")
                }
            }
            "mots" -> {
                seedCards(); seedReviewDays(0, 1, 2)
                phone(w, h, d, f, dark, content = main) {
                    tap("Réviser"); pump(600)
                    shot("$tag-0")
                    tap("un nom (sorte de mot)"); shot("$tag-1-ouvert")
                    tap("Rechercher un mot"); pump(400)
                    onAllNodes(hasSetTextAction())[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetText) { it(androidx.compose.ui.text.AnnotatedString("livre")) }; pump(600); shot("$tag-2-recherche")
                                    }
            }
            "loupe" -> {
                seedCards(); seedReviewDays(0, 1, 2)
                phone(w, h, d, f, dark, content = main) {
                    tap("Réviser"); pump(600)
                    for ((i, t) in listOf("Vocabulaire" to "Rechercher un mot", "Grammaire" to "Rechercher une règle", "Conjugaison" to "Rechercher un verbe").withIndex()) {
                        tap(t.first); pump(900)
                        tap(t.second); pump(900)
                        val field = onAllNodes(hasSetTextAction()).fetchSemanticsNodes(atLeastOneRootRequired = false)
                        println("${t.first} : champ ${if (field.isEmpty()) "absent de l'écran" else "${field[0].boundsInRoot} (hauteur réelle ${field[0].size.height}, position ${field[0].positionInRoot.y})"}")
                        shot("$tag-$i")
                    }
                }
            }
            "accordeon" -> {
                phone(w, h, d, f, dark, content = main) {
                    pump(800); shot("$tag-0")
                    fun top(t: String) = onAllNodes(hasText(t, substring = true)).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()?.positionInRoot?.y
                    var n = 0
                    while ((top("Chapitre 2") ?: 9999f) > h * d * 0.62f && n < 40) { onAllNodes(hasScrollAction()).onLast().performTouchInput { swipe(center, center.copy(y = center.y - 260f), 200) }; pump(700); n++ }
                    println("avant : Chapitre 2 à y=${top("Chapitre 2")} après $n gestes"); shot("$tag-1")
                    onAllNodes(hasText("Chapitre 2", substring = true))[0].performClick()
                    val ys = (0..34).map { mainClock.advanceTimeByFrame(); top("Chapitre 2")?.toInt() }
                    println("image par image : $ys"); pump(1500)
                    println("après : Chapitre 2 à y=${top("Chapitre 2")}"); shot("$tag-2")
                }
            }
            "accordeon-gram" -> {
                seedCards(6); seedCards(4, "medine-t2"); seedReviewDays(0, 1, 2)
                phone(w, h, d, f, dark, content = main) {
                    tap("Réviser"); pump(600); tap("Grammaire"); pump(900); shot("$tag-0")
                    fun top(t: String) = onAllNodes(hasText(t, substring = true)).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()?.positionInRoot?.y
                    tap("Tome de Médine 1"); pump(1200); shot("$tag-1")
                    var n = 0
                    while ((top("Tome de Médine 2") ?: 9999f) > h * d * 0.62f && n < 60) { onAllNodes(hasScrollAction()).onLast().performTouchInput { swipe(center, center.copy(y = center.y - 400f), 200) }; pump(500); n++ }
                    println("avant : Tome 2 à y=${top("Tome de Médine 2")} après $n gestes"); shot("$tag-2")
                    tap("Tome de Médine 2"); pump(1500)
                    println("après : Tome 2 à y=${top("Tome de Médine 2")}"); shot("$tag-3")
                }
            }
            "bulle" -> {
                val (a, sc) = find("medine-t2.l25.dialogue-1#1")
                val one = One(a, sc)
                phone(w, h, d, f, dark, content = { OneScreen(one) }) {
                    val words = onAllNodes(hasClickAction() and hasText("", substring = true), useUnmergedTree = false).fetchSemanticsNodes()
                    val list = words.filter { n -> n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.firstOrNull()?.text?.any { it in '\u0600'..'\u06ff' } == true && n.boundsInRoot.height > 10 && n.size.width < 300 }
                    println("mots cliquables visibles : ${list.size}")
                    val left = list.minByOrNull { it.positionInRoot.x }!!; val right = list.maxByOrNull { it.positionInRoot.x + it.size.width }!!; val low = list.maxByOrNull { it.boundsInRoot.bottom }!!
                    for ((i, n) in listOf(left, right, low).withIndex()) {
                        val c = n.boundsInRoot.center
                        onAllNodes(isRoot())[0].performTouchInput { click(c) }; pump(700); shot("$tag-$i")
                        onAllNodes(isRoot()).onLast().performTouchInput { click(androidx.compose.ui.geometry.Offset(5f, 5f)) }; pump(500)
                    }
                }
            }
            // La petite fenêtre « Ma régularité », depuis Apprendre puis depuis Réviser.
            "stats" -> {
                seedRegularity()
                phone(w, h, d, f, dark, content = main) {
                    tap("Ta série"); shot("$tag-1-lecons")
                    tap("Fermer", substring = false); tap("Réviser"); pump(600)
                    tap("Ta série"); shot("$tag-2-revisions")
                }
            }
            // L'écran « Ma régularité » : le mois, le bas de l'écran, la fiche d'un jour, puis les mois d'avant.
            "regularite" -> {
                seedRegularity()
                phone(w, h, d, f, dark, content = main) {
                    tap("Ta série"); tap("Voir plus"); pump(1500); shot("$tag-1-mois")
                    val day = learnerToday().minusDays(1).dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH) + " " + learnerToday().minusDays(1).dayOfMonth
                    tap(day); pump(1200); shot("$tag-2-jour")
                    onAllNodes(isRoot()).onLast().performTouchInput { click(androidx.compose.ui.geometry.Offset(5f, 5f)) }; pump(1200)
                    onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(durationMillis = 300) }; pump(1200); shot("$tag-3-bas")
                    onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeDown(durationMillis = 300) }; pump(1200)
                    tap("Mois précédent"); pump(1500); shot("$tag-4-avant")
                    tap("Mois précédent"); pump(1500); shot("$tag-5-debut")
                }
            }
            // La page en train de s'écrire.
            "regularite-ecrit" -> { seedRegularity(); phone(w, h, d, f, dark, content = main) { tap("Ta série"); onAllNodes(hasText("Voir plus"))[0].performClick(); pump(100); Thread.sleep(300); shot(tag) } }
            "regularite-vide" -> phone(w, h, d, f, dark, content = main) { tap("Ta série"); shot("$tag-1-fenetre"); tap("Voir plus"); pump(1500); shot("$tag-2-ecran") }
            "feuille" -> { seedLessons(level("medine-t1"), 2); phone(w, h, d, f, dark, content = main) { tap(plain(level("medine-t1").chapters[2].activities.first().file.title), substring = false); pump(1500); shot(tag) } }
            // Le bouton « Leçon suivante », visible quand la leçon à reprendre n'est plus à l'écran.
            "suivante" -> { seedLessons(level("medine-t1"), 2); phone(w, h, d, f, dark, content = main) { repeat(2) { onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(durationMillis = 300) }; pump(900) }; shot(tag) } }
            "badge" -> { seedLessons(level("medine-t1"), 14); container.badges.attach(ready.course); Thread.sleep(1500); phone(w, h, d, f, dark, content = { io.github.leroyjg.arabe.ui.badges.BadgesScreen(onBack = {}) }) { tap("Chapitre parfait"); shot(tag) } }
            "reglages-bas" -> phone(w, h, d, f, dark, content = main) {
                tap("Paramètres")
                for (k in 1..5) { onAllNodes(hasScrollAction()).onLast().performTouchInput { swipeUp(durationMillis = 300) }; pump(1200); shot("$tag-$k") }
            }
            "reglages" -> phone(w, h, d, f, dark, content = main) { tap("Paramètres"); shot(tag) }
            "badges" -> { seedLessons(level("medine-t1"), 14); phone(w, h, d, f, dark, content = { io.github.leroyjg.arabe.ui.badges.BadgesScreen(onBack = {}) }) { shot(tag) } }
            "bienvenue" -> phone(w, h, d, f, dark, content = { main(); io.github.leroyjg.arabe.ui.main.WelcomeDialog {} }) { shot(tag) }
            "signaler" -> phone(w, h, d, f, dark, content = { main(); io.github.leroyjg.arabe.ui.report.ReportProblemDialog("medine-t1.l01.vocab-1#2") {} }) { shot(tag) }
            "liste" -> { // liste:<niveau>.<chapitre> : les leçons d'un chapitre ouvert, en longueur
                val (lv, ch) = o.first { it.contains('.') }.split('.')
                val l = level(lv); val k = l.chapters.indexOfFirst { it.id == "$lv.$ch" }
                seedLessons(l, k); container.settings.update { it.copy() }
                ctx.getSharedPreferences("accueil", 0).edit().putString("tome", lv).apply()
                phone(w, h, d, f, dark, content = main) {
                    if (lv != "medine-t1") { tap("Choisir le tome"); tap(plain(l.file.title).substringAfter("• ").trim()); pump(900) }
                    shot(tag)
                }
            }
            else -> error("scène inconnue : $name")
        }
    }
}
