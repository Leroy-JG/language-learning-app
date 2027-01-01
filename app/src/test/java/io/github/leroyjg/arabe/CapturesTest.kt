package io.github.leroyjg.arabe

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.engine.PreparedMulti
import io.github.leroyjg.arabe.engine.PreparedQuestion
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.leroyjg.arabe.conjugation.ConjugationCard
import io.github.leroyjg.arabe.conjugation.ConjugationDeck
import io.github.leroyjg.arabe.conjugation.ConjugationExercises
import io.github.leroyjg.arabe.conjugation.ConjugationType
import io.github.leroyjg.arabe.conjugation.ConjugationUnlock
import io.github.leroyjg.arabe.conjugation.Person
import io.github.leroyjg.arabe.conjugation.Tense
import io.github.leroyjg.arabe.conjugation.VerbFamily
import io.github.leroyjg.arabe.content.QuestionScreen
import io.github.leroyjg.arabe.content.SpotScreen
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import io.github.leroyjg.arabe.review.Memory
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.ui.activity.Player
import io.github.leroyjg.arabe.ui.activity.PlayerViewModel
import io.github.leroyjg.arabe.ui.activity.SessionKind
import io.github.leroyjg.arabe.ui.conjugation.AppConjugationTexts
import io.github.leroyjg.arabe.ui.conjugation.ConjugationSessionScreen
import io.github.leroyjg.arabe.content.DialogueScreen
import io.github.leroyjg.arabe.content.TranscriptScreen
import io.github.leroyjg.arabe.data.ActivityResultEntity
import io.github.leroyjg.arabe.data.ContentState
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.data.toEntity
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.activity.ActivityScreen
import io.github.leroyjg.arabe.ui.activity.DialogueContent
import io.github.leroyjg.arabe.ui.activity.Playback
import io.github.leroyjg.arabe.ui.activity.TranscriptContent
import io.github.leroyjg.arabe.ui.conjugation.ConjugationTab
import io.github.leroyjg.arabe.ui.conjugation.VerbTableContent
import io.github.leroyjg.arabe.ui.conjugation.rememberConjugationProgress
import io.github.leroyjg.arabe.ui.theme.ArabeTheme
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures d'écran de l'app entière (Robolectric, sans téléphone), pour vérifier l'interface sans pouvoir la
 * compiler ici. Lancé seulement avec `-Pcaptures=true` (voir app/build.gradle.kts) ; les images vont dans
 * `app/build/captures/` et la CI les recopie dans son journal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
@OptIn(ExperimentalRoborazziApi::class)
class CapturesTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app get() = compose.activity.application as ArabeApp

    /** Fait défiler jusqu'à [matcher] la première zone défilante qui le contient (l'écran peut en avoir plusieurs). */
    private fun scrollTo(matcher: SemanticsMatcher) {
        val count = compose.onAllNodes(hasScrollAction()).fetchSemanticsNodes().size
        for (i in 0 until count) {
            if (runCatching { compose.onAllNodes(hasScrollAction())[i].performScrollToNode(matcher) }.isSuccess) return
        }
        error("Introuvable dans les $count zones défilantes : ${matcher.description}")
    }

    /** Remplace l'écran de l'app par [content], avec le thème et le conteneur de l'app. */
    private fun show(content: @Composable () -> Unit) {
        compose.runOnUiThread {
            compose.activity.setContent {
                ArabeTheme(darkTheme = false) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, LocalAppContainer provides app.container) {
                        content()
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        captureScreenRoboImage("build/captures/$name.png")
    }

    @Test
    fun captures() {
        runBlocking { app.container.progress.dao.insertAll(history(LocalDate.now())) }

        // Le message d'accueil du premier lancement, puis on le ferme.
        val welcome = hasText(app.getString(R.string.welcome_ok))
        compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(welcome).fetchSemanticsNodes().isNotEmpty() }
        capture("00-accueil")
        compose.onNode(welcome).performClick()

        // L'en-tête montre la pastille 🔥 dès que le cours et l'historique sont chargés (la série fictive de 5 jours est
        // celle des révisions : elle se voit dans Réviser).
        val chip = hasContentDescription(app.getString(R.string.stats_chip_lessons))
        compose.waitUntil(timeoutMillis = 120_000) { compose.onAllNodes(chip).fetchSemanticsNodes().isNotEmpty() }
        capture("01-apprendre")

        compose.onNode(chip).performClick()
        capture("02-regularite")
        compose.onNode(hasText(app.getString(R.string.stats_more))).performClick()
        compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(hasText(app.getString(R.string.regularity_streaks))).fetchSemanticsNodes().isNotEmpty() }
        capture("02b-regularite-ecran")
        compose.onNode(hasContentDescription(app.getString(R.string.back))).performClick()

        compose.onNode(hasText(app.getString(R.string.tab_review)) and isSelectable()).performClick()
        capture("03-reviser")
        runCatching {
            // Le badge de la première révision s'affiche par-dessus : on le ferme.
            runCatching { compose.onNode(hasContentDescription(app.getString(R.string.close))).performClick() }
            compose.onNode(hasText(app.getString(R.string.review_conjugation))).performClick()
            capture("03b-reviser-conjugaison")
        }.onFailure { println("Capture de l'onglet Conjugaison : $it") }

        compose.onNode(hasText(app.getString(R.string.tab_settings)) and isSelectable()).performClick()
        compose.waitForIdle()
        // Jusqu'à la section « Rappel et temps d'étude » (si l'écran a plusieurs zones défilantes, on capture le haut).
        runCatching { compose.onNode(hasScrollAction()).performScrollToNode(hasText(app.getString(R.string.settings_reminder))) }
        capture("04-parametres")

        // Le haut des Paramètres (« Signaler un problème »), sa fenêtre, puis l'export de la progression.
        runCatching {
            val report = hasText(app.getString(R.string.report_card_hint))
            scrollTo(report)
            capture("04b-parametres-signaler")
            compose.onNode(report).performClick()
            capture("04c-signaler")
            compose.onNode(hasText(app.getString(R.string.close))).performClick()
            compose.waitForIdle()
            scrollTo(hasText(app.getString(R.string.settings_export)))
            capture("04d-sauvegarde")
        }.onFailure { println("Captures des Paramètres : $it") }

        // Le parcours du tome 4, chapitre 12, jusqu'à la partie « Compréhension orale ».
        runCatching {
            compose.onNode(hasText(app.getString(R.string.tab_learn)) and isSelectable()).performClick()
            compose.waitForIdle()
            // L'onglet attend l'historique, lu en arrière-plan.
            val choose = hasContentDescription(app.getString(R.string.level_choose))
            compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(choose).fetchSemanticsNodes().isNotEmpty() }
            compose.onNode(choose).performClick()
            compose.waitForIdle()
            compose.onNode(hasText("Tome de Médine 4")).performClick()
            compose.waitForIdle()
            val chapter = hasText(app.getString(R.string.chapter_label, 12))
            scrollTo(chapter)
            compose.onNode(chapter).performClick()
            compose.waitForIdle()
            val lesson = hasText("Pourquoi apprendre", substring = true)
            scrollTo(lesson)
            compose.onNode(lesson).performScrollTo()
            capture("05-parcours-ecoute")
        }.onFailure { println("Capture du parcours : $it") }

        // La compréhension orale elle-même, ouverte directement : le lecteur, une question avec son petit lecteur, la correction.
        runCatching {
            show { ActivityScreen(activityId = "medine-t4.l12.ecoute", onClose = {}) }
            val format = hasText(app.getString(R.string.listening_format_podcast))
            compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(format).fetchSemanticsNodes().isNotEmpty() }
            capture("06-ecoute")
            compose.onNode(hasText(app.getString(R.string.continue_))).performClick()
            capture("07-ecoute-question")
            compose.onNode(hasText("لِلْقُرْآنِ", substring = true)).performClick()
            compose.onNode(hasText(app.getString(R.string.check))).performClick()
            capture("08-ecoute-correction")
        }.onFailure {
            println("Captures de l'écoute : $it")
            runCatching { capture("06-ecoute-echec") }
        }

        // La transcription de la fin d'une écoute (tome 3, chapitre 8, avec un mot nouveau), affichée seule.
        runCatching {
            val ready = app.container.content.state.value as ContentState.Ready
            val transcript = ready.course.activity("medine-t3.l08.ecoute")!!.screens.last() as TranscriptScreen
            val playback = Playback(ready.course, app.container.audio)
            show {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.verticalScroll(rememberScrollState()).statusBarsPadding().padding(20.dp)) {
                        TranscriptContent(transcript, playback)
                    }
                }
            }
            capture("09-ecoute-texte")
            compose.onNode(hasScrollAction()).performScrollToNode(hasText(app.getString(R.string.transcript_glossary)))
            capture("10-ecoute-texte-fin")
        }.onFailure { println("Captures de la transcription : $it") }

        // Un dialogue du tome 2 et ses mots cliquables (docs/dialogues.md) : la réplique, la bulle d'un mot, sa légende.
        runCatching {
            val ready = app.container.content.state.value as ContentState.Ready
            val dialogue = ready.course.activity("medine-t2.l01.dialogue-1")!!.screens.first() as DialogueScreen
            val playback = Playback(ready.course, app.container.audio)
            show {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.verticalScroll(rememberScrollState()).statusBarsPadding().padding(20.dp)) {
                        DialogueContent(dialogue, playback)
                    }
                }
            }
            capture("11-dialogue-mots")
            compose.onNode(hasText("سَاعَتَكَ")).performScrollTo().performClick()
            compose.waitForIdle()
            capture("12-dialogue-bulle")
            compose.onNode(hasText(app.getString(R.string.gloss_show_legend))).performClick()
            compose.waitForIdle()
            capture("13-dialogue-legende")
            // La bulle d'un verbe et son lien vers la conjugaison.
            show {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.verticalScroll(rememberScrollState()).statusBarsPadding().padding(20.dp)) {
                        DialogueContent(dialogue, playback)
                    }
                }
            }
            compose.waitUntil(timeoutMillis = 30_000) { app.container.content.conjugations.value != null }
            compose.onNode(hasText("أُحِبُّكَ")).performScrollTo().performClick()
            compose.waitForIdle()
            capture("13b-dialogue-verbe")
            compose.onNode(hasText(app.getString(R.string.conjugation_open))).performClick()
            compose.waitForIdle()
            capture("13c-dialogue-tableau")
        }.onFailure { println("Captures du dialogue : $it") }

        // Les tableaux de conjugaison : un verbe sain à mi-parcours (présent ouvert, impératif grisé), un verbe à deux formes.
        runCatching {
            val ready = app.container.content.state.value as ContentState.Ready
            compose.waitUntil(timeoutMillis = 30_000) { app.container.content.conjugations.value != null }
            val index = app.container.content.conjugations.value!!
            fun table(item: String, tense: Tense) = show {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.statusBarsPadding().padding(top = 20.dp)) { VerbTableContent(ready.course, index.ofItem(item)!!, tense) }
                }
            }
            table("w:kataba", Tense.PRESENT)
            capture("14-conjugaison-grisee")
            runBlocking { app.container.progress.dao.insertAll(listOf(done("medine-t2.l11.grammar-4"))) }
            table("w:kataba", Tense.PRESENT)
            // La leçon ajoutée arrive un instant plus tard dans l'écran.
            fun waitFor(text: String) = compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }
            waitFor("تَكْتُبِينَ")
            capture("15-conjugaison-present")
            compose.onNode(hasText(app.getString(R.string.conjugation_imperative))).performClick()
            capture("16-conjugaison-imperatif")
            // Un verbe creux avant la leçon de sa famille : une partie des formes seulement.
            table("w:qala", Tense.PAST)
            waitFor("قَالُوا")
            capture("16b-conjugaison-creux")
            runBlocking { app.container.progress.dao.insertAll(listOf(done("medine-t3.l01.grammar-1"))) }
            table("w:radda", Tense.IMPERATIVE)
            // Il arrive que l'écran déjà affiché ne soit pas prévenu de la leçon ajoutée par le test : on le photographie,
            // puis on le rouvre, comme le ferait l'élève. S'il manque encore la forme, c'est un vrai défaut.
            runCatching { waitFor("رُدِّي") }.onFailure {
                capture("17-attente-expiree")
                println("Capture 17 : forme absente au premier affichage, on rouvre la feuille ; leçons en base : " +
                    runBlocking { app.container.progress.completed.first() }.filter { "medine-t" in it })
                show { Box(Modifier.fillMaxSize()) }
                compose.waitForIdle()
                table("w:radda", Tense.IMPERATIVE)
                waitFor("رُدِّي")
            }
            capture("17-conjugaison-double")
            // La fiche d'un verbe ouverte depuis Réviser : « S'entraîner sur ce verbe » et ses trois durées.
            show {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.statusBarsPadding().padding(top = 20.dp)) {
                        VerbTableContent(ready.course, index.ofItem("w:kataba")!!, Tense.PRESENT, onTrain = {})
                    }
                }
            }
            val train = app.getString(R.string.conjugation_train)
            waitFor(train)
            capture("17b-conjugaison-entrainer")
            compose.onNode(hasText(train)).performClick()
            capture("17c-conjugaison-duree")
            table("w:qaraa", Tense.PAST)
            waitFor("قَرَأْتُ")
            capture("18-conjugaison-hamza")
            // Quarante verbes appris ; quelques terminaisons solides, moyennes ou fragiles, pour les pastilles.
            val today = LocalDate.now().toEpochDay()
            val words = index.verbs.take(40).map { ReviewCard(it.item, CardKind.ITEM, Memory(10.0, 5.0), today - 2, today + 5, 2, 0, Grade.GOOD) }
            val studied = Person.entries.mapIndexed { i, p ->
                val key = ConjugationCard.Ending(VerbFamily.SALIM, Tense.PAST, p).key
                ReviewCard(key, CardKind.CONJUGATION, Memory(if (i < 4) 2.0 else 40.0, 5.0), today - 3, today + (if (i < 4) -1 else 9), 2, 0, Grade.GOOD)
            }
            val cards = words + studied
            show {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val progress = rememberConjugationProgress(ready.course, index, cards, today, typing = true)
                    ConjugationTab(
                        ready.course, index, cards, progress, others = emptyList(), searching = false, query = "",
                        onQuery = {}, onOpen = {}, onStart = {}, onStartAll = {}, onGoLearn = {},
                    )
                }
            }
            waitFor("كَتَبَ")
            capture("19-conjugaison-verbes")
        }.onFailure { println("Captures de la conjugaison : $it") }

        // Les treize exercices de conjugaison (docs/conjugaison.md § 4), tous affichés avant la réponse.
        val ready = app.container.content.state.value as ContentState.Ready
        val deck = ConjugationDeck(
            app.container.content.conjugations.value!!,
            ConjugationUnlock(ready.course, setOf(ready.course.activities.last { it.id.startsWith("medine-t4") }.id)),
            app.container.content.conjugations.value!!.verbs.mapTo(mutableSetOf()) { it.item },
        )
        val made = ConjugationExercises(ready.course, deck, AppConjugationTexts(app.resources), Random(11))
        val nahnu = ConjugationCard.Ending(VerbFamily.SALIM, Tense.PRESENT, Person.NAHNU)
        val several = listOf(Person.ANA, Person.ANTI, Person.HUM, Person.NAHNU).map { nahnu.copy(person = it) }
        val kataba = deck.index.ofItem("w:kataba")!!
        for (type in ConjugationType.entries) runCatching {
            val exercise = when (type) {
                ConjugationType.SORT -> made.sort("x")
                ConjugationType.MEMORY -> made.memory("x", kataba)
                ConjugationType.MATCH, ConjugationType.TABLE, ConjugationType.SPOT -> made.group(type, several, "x", kataba)
                ConjugationType.PRESENT -> made.single(type, ConjugationCard.Present("w:jalasa"), "x")
                ConjugationType.SENTENCE -> deck.endings.firstNotNullOf { made.single(type, it, "x") }
                else -> made.single(type, nahnu, "x", kataba)
            }!!
            val vm = PlayerViewModel(
                ready.course, ready.index, listOf(exercise.screen), SessionKind.ConjugationReview,
                extraItems = exercise.items.associateBy { it.id },
            ) {}
            show {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Player(vm, Playback(ready.course, app.container.audio), onClose = {}, corrections = { listOfNotNull(exercise.screen.explain) })
                }
            }
            val name = "2${'a' + type.ordinal}-conjugaison-${type.name.lowercase()}"
            capture(name)
            // Une réponse fausse, sa correction, puis le bilan.
            if (type == ConjugationType.CONJUGATE) {
                val wrong = (exercise.screen as QuestionScreen).choices[1].ar!!
                compose.onNode(hasText(wrong)).performClick()
                compose.onNode(hasText(app.getString(R.string.check))).performClick()
                capture("$name-correction")
            }
            if (type == ConjugationType.SPOT) {
                val spot = exercise.screen as SpotScreen
                compose.onNode(hasText(spot.words[spot.answers[0]])).performClick()
                compose.onNode(hasText(app.getString(R.string.check))).performClick()
                capture("$name-correction")
            }
        }.onFailure { println("Capture de l'exercice $type : $it") }

        // Une vraie séance, composée par l'app.
        runCatching {
            show { ConjugationSessionScreen(verb = "w:kataba", filter = "2", onClose = {}) }
            val check = hasText(app.getString(R.string.check))
            compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(check).fetchSemanticsNodes().isNotEmpty() }
            capture("2z-conjugaison-seance")
        }.onFailure { println("Capture de la séance de conjugaison : $it") }
    }

    /** « L'alphabet arabe » dans la vraie app : la question du départ, l'accueil, puis la première leçon jusqu'au tracé. */
    @Test
    fun lireLArabe() {
        val no = hasText(app.getString(R.string.world_no))
        compose.waitUntil(timeoutMillis = 60_000) { compose.onAllNodes(no).fetchSemanticsNodes().isNotEmpty() }
        capture("3a-lire-choix")
        compose.onNode(no).performClick()
        val start = hasText(app.getString(R.string.reading_start))
        compose.waitUntil(timeoutMillis = 60_000) { compose.onAllNodes(start).fetchSemanticsNodes().isNotEmpty() }
        capture("3b-lire-accueil")
        compose.onNode(start).performClick()
        val next = hasText(app.getString(R.string.continue_))
        repeat(3) { i ->
            compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(next).fetchSemanticsNodes().isNotEmpty() }
            capture("3c-lire-lecon-$i")
            compose.onNode(next).performClick()
            compose.waitForIdle()
        }
        compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(hasText(app.getString(R.string.reading_trace))).fetchSemanticsNodes().isNotEmpty() }
        capture("3d-lire-trace")
    }

    /** « Tout réviser » dans la vraie app : le bouton, la fiche qui monte, la séance, puis on quitte et l'on retrouve Réviser. */
    @Test
    fun toutReviser() {
        compose.waitUntil(timeoutMillis = 60_000) { app.container.content.state.value is ContentState.Ready && app.container.content.conjugations.value != null }
        app.container.settings.update { it.copy(welcomeSeen = true, world = World.COURSES) }
        val ready = app.container.content.state.value as ContentState.Ready
        val today = LocalDate.now().toEpochDay()
        // Le tome 1 est fait ; vingt mots et trois points de grammaire sont à revoir aujourd'hui.
        val chapters = ready.course.levels.first { it.id == "medine-t1" }.chapters
        val lessons = chapters.flatMap { it.activities }.map { a ->
            ActivityResultEntity(
                activityId = a.id, finishedAt = System.currentTimeMillis() - 86_400_000L, localDate = LocalDate.now().minusDays(1).toString(),
                score = 1.0, firstTryCorrect = 5, exerciseCount = 5, xp = 50, passed = true,
            )
        }
        fun card(key: String, kind: CardKind, due: Boolean) =
            ReviewCard(key, kind, Memory(10.0, 5.0), today - 11, if (due) today - 1 else today + 9, 3, 0, Grade.GOOD).toEntity()
        val words = chapters.flatMap { it.items }.filter { it.review }.mapIndexed { i, item -> card(item.id, CardKind.ITEM, due = i < 20) }
        val points = chapters.flatMap { it.activities }.filter { it.isGrammarTopic }.mapIndexed { i, a -> card(a.id, CardKind.GRAMMAR, due = i < 3) }
        runBlocking {
            app.container.progress.dao.insertAll(lessons)
            app.container.review.dao.upsertCards(words + points)
        }
        fun waitFor(text: String) = compose.waitUntil(timeoutMillis = 60_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }
        /** Les badges que cet historique inventé vient de donner s'affichent par-dessus : on les ferme avant l'image. */
        fun clean(name: String) {
            compose.waitForIdle()
            compose.runOnUiThread { app.container.badges.store.let { store -> store.pending.value.toList().forEach(store::dismiss) } }
            capture(name)
        }
        val all = app.getString(R.string.review_all)
        val start = app.getString(R.string.review_all_start)
        compose.waitForIdle()
        compose.onNode(hasText(app.getString(R.string.tab_review)) and isSelectable()).performClick()
        waitFor(all)
        clean("33-tout-reviser")
        compose.onNode(hasText(all)).performClick()
        waitFor(start)
        waitFor(app.getString(R.string.review_grammar))
        clean("34-tout-fiche")
        compose.onNode(hasText(start)).performClick()
        waitFor(app.getString(R.string.check))
        clean("35-tout-question")
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        waitFor(app.getString(R.string.quit_confirm))
        clean("36-tout-quitter")
        compose.onNode(hasText(app.getString(R.string.quit_confirm))).performClick()
        waitFor(all)
        clean("37-tout-retour")
    }

    /** Répond à la question affichée ; [right] : juste ou faux. */
    private fun answer(vm: PlayerViewModel, right: Boolean) = compose.runOnUiThread {
        when (val p = vm.prepared) {
            is PreparedQuestion -> vm.choice = p.order.indices.first { (it == p.correctPosition) == right }
            is PreparedMulti -> {
                val picked = if (right) p.correctPositions else p.order.indices.toSet() - p.correctPositions + p.correctPositions.drop(1)
                picked.forEach { vm.toggleMulti(it) }
            }
            else -> error("Pas une question : ${vm.screen}")
        }
    }

    /**
     * Un examen passé en entier dans l'app, avec ses vrais boutons : tout faux, « Retenter le défi », puis tout juste.
     * Les questions changent d'ordre à chaque démarrage, pas quand l'écran tourne ; la note et l'enregistrement sont justes.
     */
    @Test
    fun examens() {
        compose.waitUntil(timeoutMillis = 60_000) { app.container.content.state.value is ContentState.Ready }
        val ready = app.container.content.state.value as ContentState.Ready
        val exams = ready.course.activities.filter { it.file.type == ActivityType.EXAM }
        val exam = exams.first()
        val questions = exam.screens.map { it.id }
        val check = app.getString(R.string.check)
        val next = app.getString(R.string.continue_)
        fun open() = show { ActivityScreen(exam.id, onClose = {}) }
        fun model(): PlayerViewModel = ViewModelProvider(
            compose.activity.viewModelStore,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T = error("La séance n'existe pas")
            },
        )["lecon-${exam.id}", PlayerViewModel::class.java]

        fun play(right: Boolean, turnAt: Int? = null): List<String> {
            var vm = model()
            val order = mutableListOf<String>()
            while (vm.result == null) {
                if (order.size == turnAt) {
                    val before = vm.screen?.id
                    compose.activityRule.scenario.recreate()
                    open()
                    compose.waitForIdle()
                    assertSame(vm, model(), "la séance survit à la rotation")
                    vm = model()
                    assertEquals(before, vm.screen?.id, "la même question après la rotation")
                }
                order += vm.screen!!.id
                answer(vm, right)
                compose.waitForIdle()
                compose.onNode(hasText(check)).performClick()
                compose.waitForIdle()
                assertEquals(right, vm.feedback?.verdict == AnswerMatcher.Verdict.CORRECT, order.last())
                compose.onNode(hasText(next)).performClick()
                compose.waitForIdle()
            }
            return order
        }

        open()
        compose.waitUntil(timeoutMillis = 30_000) { compose.onAllNodes(hasText(check)).fetchSemanticsNodes().isNotEmpty() }
        capture("30-examen-question")
        val first = play(right = false, turnAt = 5)
        assertEquals(questions.toSet(), first.toSet())
        assertEquals(questions.size, first.size, "chaque question une seule fois")
        assertNotEquals(questions, first)
        assertEquals(0.0, model().result!!.mark)
        compose.onNode(hasText(app.getString(R.string.end_exam_failed))).assertExists()
        capture("31-examen-rate")

        compose.onNode(hasText(app.getString(R.string.end_retry_test))).performScrollTo().performClick()
        compose.waitForIdle()
        assertNull(model().result)
        assertEquals(0f, model().progress, "on repart de zéro")
        val second = play(right = true)
        assertEquals(questions.toSet(), second.toSet())
        assertNotEquals(first, second, "un nouvel ordre")
        assertEquals(20.0, model().result!!.mark)
        compose.onNode(hasText(app.getString(R.string.end_exam_passed))).assertExists()
        capture("32-examen-reussi")

        fun saved() = runBlocking { app.container.progress.dao.all() }.filter { it.activityId == exam.id }
        compose.waitUntil(timeoutMillis = 30_000) { saved().size == 2 }
        assertEquals(listOf(false to 0.0, true to 1.0), saved().map { it.passed to it.score })
        assertTrue(saved().all { it.exerciseCount == questions.size })

        // Les six autres, sans l'affichage : du début à la note.
        for (other in exams.drop(1)) {
            val orders = List(2) {
                lateinit var vm: PlayerViewModel
                val seen = mutableListOf<String>()
                compose.runOnUiThread { vm = PlayerViewModel(ready.course, ready.index, other.screens, SessionKind.Lesson(other)) {} }
                while (vm.result == null) {
                    seen += vm.screen!!.id
                    answer(vm, right = true)
                    compose.runOnUiThread { vm.check(); vm.next() }
                }
                assertEquals(20.0, vm.result!!.mark, other.id)
                assertEquals(other.screens.map { it.id }.toSet(), seen.toSet(), other.id)
                assertEquals(other.screens.size, seen.size, other.id)
                seen
            }
            assertNotEquals(orders[0], orders[1], other.id)
        }
        println("EXAMENS : ${exams.size} passés en entier, sans erreur")
    }

    /** Une leçon terminée aujourd'hui. */
    private fun done(activityId: String): ActivityResultEntity = history(LocalDate.now()).first().copy(activityId = activityId)

    /** Un historique fictif : une série de 5 jours jusqu'à aujourd'hui, et quelques jours épars avant. */
    private fun history(today: LocalDate): List<ActivityResultEntity> {
        val days = mapOf(0 to 60, 1 to 120, 2 to 80, 3 to 150, 4 to 100, 6 to 40, 7 to 110, 9 to 70, 13 to 30, 20 to 100, 21 to 90, 22 to 130, 30 to 50, 45 to 100)
        return days.map { (ago, xp) ->
            val date = today.minusDays(ago.toLong())
            ActivityResultEntity(
                activityId = "revision:vocabulaire",
                finishedAt = date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                localDate = date.toString(),
                score = 1.0,
                firstTryCorrect = xp / 10,
                exerciseCount = xp / 10,
                xp = xp,
                passed = true,
            )
        }
    }
}
