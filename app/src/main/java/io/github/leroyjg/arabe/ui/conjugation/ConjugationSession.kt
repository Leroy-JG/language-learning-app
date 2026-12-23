package io.github.leroyjg.arabe.ui.conjugation

import android.content.res.Resources
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.leroyjg.arabe.AppContainer
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.PhoneSpeech
import io.github.leroyjg.arabe.conjugation.ConjugationDeck
import io.github.leroyjg.arabe.conjugation.ConjugationExercise
import io.github.leroyjg.arabe.conjugation.ConjugationExercises
import io.github.leroyjg.arabe.conjugation.ConjugationGrader
import io.github.leroyjg.arabe.conjugation.ConjugationIndex
import io.github.leroyjg.arabe.conjugation.ConjugationPlanner
import io.github.leroyjg.arabe.conjugation.ConjugationTexts
import io.github.leroyjg.arabe.conjugation.ConjugationType
import io.github.leroyjg.arabe.conjugation.ConjugationUnlock
import io.github.leroyjg.arabe.conjugation.Conjugations
import io.github.leroyjg.arabe.conjugation.Person
import io.github.leroyjg.arabe.conjugation.Tense
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Immersion
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.data.ProgressRepository
import io.github.leroyjg.arabe.data.SessionFacts
import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.GradedKey
import io.github.leroyjg.arabe.review.ReviewCard
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.WithContent
import io.github.leroyjg.arabe.ui.activity.LocalExplanationOnDemand
import io.github.leroyjg.arabe.ui.activity.LocalInstructionStyle
import io.github.leroyjg.arabe.ui.activity.NothingToReview
import io.github.leroyjg.arabe.ui.activity.Playback
import io.github.leroyjg.arabe.ui.activity.Player
import io.github.leroyjg.arabe.ui.activity.PlayerViewModel
import io.github.leroyjg.arabe.ui.activity.ReviewKind
import io.github.leroyjg.arabe.ui.activity.SessionKind
import io.github.leroyjg.arabe.ui.activity.sessionFacts
import io.github.leroyjg.arabe.ui.review.DailyReview
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Les durées proposées par « S'entraîner sur ce verbe », en minutes. */
val VERB_MINUTES = listOf(2, 5, 10)

/** Les verbes appris : les mots qui ont une carte de révision. */
internal fun learnedItems(cards: List<ReviewCard>): Set<String> =
    cards.filter { it.kind == CardKind.ITEM }.mapTo(mutableSetOf()) { it.key }

/** Une séance composée : ses exercices et ce qui note les réponses. */
class ConjugationSession(val exercises: List<ConjugationExercise>, val seconds: Int, cards: List<ReviewCard>, today: Long) {
    val byScreen: Map<String, ConjugationExercise> = exercises.associateBy { it.screen.id }

    /** Les formes conjuguées fabriquées pour la séance. */
    val items: Map<String, Item> = exercises.flatMap { it.items }.associateBy { it.id }
    private val grader = ConjugationGrader(cards, today)

    /** Les notes à enregistrer après une réponse. */
    fun answer(screen: Screen, missed: Boolean, remark: Boolean, wrongParts: Set<String>): List<GradedKey> =
        byScreen[screen.id]?.let { grader.answer(it, missed, remark, wrongParts) }.orEmpty()

    /** Ce qu'il faut retenir des exercices ratés (texte balisé). */
    fun corrections(missed: Set<String>): List<String> = exercises.filter { it.screen.id in missed }.mapNotNull { it.screen.explain }.distinct()
}

/** Ce qui compose les séances de conjugaison d'un élève : ses cartes, ses verbes et ce qu'il a déjà appris. */
class ConjugationDay(val cards: List<ReviewCard>, val today: Long, val index: ConjugationIndex, val planner: ConjugationPlanner, val exercises: ConjugationExercises) {
    fun session(made: List<ConjugationExercise>, seconds: Int = ConjugationPlanner.DAILY_SECONDS) = ConjugationSession(made, seconds, cards, today)
}

/** Prépare la conjugaison du jour, en arrière-plan ; [also] : un verbe à compter parmi les verbes appris. */
internal suspend fun conjugationDay(
    container: AppContainer,
    course: Course,
    index: ConjugationIndex,
    texts: ConjugationTexts,
    cards: List<ReviewCard>,
    also: String? = null,
): ConjugationDay {
    val done = container.progress.completed.first()
    val learned = learnedItems(cards) + listOfNotNull(also)
    val listening = canListen(container, course, index, learned)
    return withContext(Dispatchers.Default) {
        val today = container.review.today()
        val deck = ConjugationDeck(index, ConjugationUnlock(course, done), learned)
        val planner = ConjugationPlanner(
            deck, cards, today, typing = container.settings.current.typingInReview, listening = listening, scheduler = container.review.scheduler,
        )
        ConjugationDay(cards, today, index, planner, ConjugationExercises(course, deck, texts))
    }
}

/** L'exercice d'écoute demande que chaque forme s'entende : enregistrée dans l'app, sinon lue par le téléphone. */
private suspend fun canListen(container: AppContainer, course: Course, index: ConjugationIndex, learned: Set<String>): Boolean {
    val audio = container.audio
    val recorded = withContext(Dispatchers.Default) {
        learned.all { item -> index.ofItem(item)?.let { v -> Conjugations.spoken(v).all { audio.isRecorded(course, it) } } ?: true }
    }
    if (recorded) return true
    // La voix du téléphone met un instant à démarrer.
    withTimeoutOrNull(VOICE_WAIT_MILLIS) { snapshotFlow { audio.speechStatus }.first { it != PhoneSpeech.Status.STARTING } }
    return audio.speechStatus == PhoneSpeech.Status.READY
}

private const val VOICE_WAIT_MILLIS = 1_500L

/** Compose la séance une fois, à l'ouverture, en arrière-plan ; elle survit à la rotation de l'écran. */
class ConjugationSessionHolder(
    container: AppContainer,
    course: Course,
    texts: ConjugationTexts,
    /** L'élément du verbe à travailler ; null : la conjugaison du jour, ou la suite si [extra]. */
    verb: String?,
    extra: Boolean,
    minutes: Int?,
) : ViewModel() {
    var loading by mutableStateOf(true)
        private set
    var session by mutableStateOf<ConjugationSession?>(null)
        private set

    init {
        viewModelScope.launch {
            val index = container.content.conjugations.filterNotNull().first()
            container.review.idle()
            val day = conjugationDay(container, course, index, texts, container.review.cards.first(), also = verb)
            session = withContext(Dispatchers.Default) {
                val planner = day.planner
                val table = verb?.let(index::ofItem)
                val seconds = minutes?.let { it * 60 } ?: ConjugationPlanner.DAILY_SECONDS
                val made = if (table != null) {
                    planner.verbSession(table, day.exercises, seconds)
                } else {
                    val block = DailyReview.conjugationBlock(container.dailyReview, planner, day.today)
                    planner.session(if (extra) planner.more(block) else planner.remaining(block), day.exercises)
                }
                day.session(made, seconds)
            }
            loading = false
        }
    }
}

/**
 * Une séance de conjugaison (docs/conjugaison.md § 5) : la conjugaison du jour ([verb] et [filter] nuls), la suite
 * ([ReviewKind.EXTRA]) ou un verbe, pendant [filter] minutes. Chaque réponse est enregistrée aussitôt.
 */
@Composable
fun ConjugationSessionScreen(verb: String?, filter: String?, onClose: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        WithContent { ready ->
            val container = LocalAppContainer.current
            val resources = LocalContext.current.applicationContext.resources
            val course = ready.course
            val holder: ConjugationSessionHolder = viewModel(key = "plan-conjugaison-$verb-$filter") {
                ConjugationSessionHolder(container, course, AppConjugationTexts(resources), verb, extra = filter == ReviewKind.EXTRA, minutes = filter?.toIntOrNull())
            }
            if (holder.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@WithContent
            }
            val session = holder.session
            if (session == null || session.exercises.isEmpty()) {
                NothingToReview(onClose)
                return@WithContent
            }
            val vm: PlayerViewModel = viewModel(key = "conjugaison-$verb-$filter") {
                PlayerViewModel(
                    course,
                    ready.index,
                    session.exercises.map { it.screen },
                    SessionKind.ConjugationReview,
                    onAnswered = { screen, missed, remark, wrongParts ->
                        val grades = session.answer(screen, missed, remark, wrongParts)
                        if (grades.isNotEmpty()) container.review.afterReview(grades)
                    },
                    extraItems = session.items,
                    limitMillis = session.seconds * 1000L,
                ) { r ->
                    val finishedAt = container.progress.record(
                        activityId = ProgressRepository.REVIEW_PREFIX + ReviewKind.CONJUGATION,
                        score = r.score,
                        firstTryCorrect = r.firstTryCorrect,
                        exerciseCount = r.exerciseCount,
                        xp = r.xp,
                        passed = true,
                    )
                    container.badges.afterSession(sessionFacts(SessionFacts.Kind.CONJUGATION, finishedAt, r))
                }
            }
            val settings by container.settings.state.collectAsStateWithLifecycle()
            // Sans voyelles, كتبت vaut quatre personnes : elles sont toujours affichées ici.
            CompositionLocalProvider(
                LocalReadingPrefs provides LocalReadingPrefs.current.copy(hideHarakat = false),
                LocalInstructionStyle provides Immersion.styleFor(Immersion.MIN, settings.instructionSetting),
                LocalExplanationOnDemand provides Immersion.explanationOnDemand(Immersion.MIN, settings.instructionSetting),
            ) {
                Player(
                    vm,
                    Playback(course, container.audio),
                    onClose,
                    quitMessage = R.string.quit_message_review,
                    corrections = { result -> session.corrections(result.missedScreens) },
                )
            }
        }
    }
}

/** Les textes des exercices, pris dans `strings.xml`. */
class AppConjugationTexts(private val resources: Resources) : ConjugationTexts {
    override fun person(person: Person): String = resources.getString(person.label())

    override fun tense(tense: Tense): String = resources.getString(tense.label())

    override fun cell(tense: Tense, person: Person): String = resources.getString(R.string.conjugation_cell, tense(tense), person(person))

    override fun instruction(type: ConjugationType, present: Boolean): String = resources.getString(
        when (type) {
            ConjugationType.WHO -> R.string.conjugation_ask_who
            ConjugationType.LISTEN -> R.string.conjugation_ask_listen
            ConjugationType.TRUE_FALSE -> R.string.conjugation_ask_true_false
            ConjugationType.SORT -> R.string.conjugation_ask_sort
            ConjugationType.CONJUGATE, ConjugationType.SENTENCE -> R.string.conjugation_ask_conjugate
            ConjugationType.MATCH -> R.string.conjugation_ask_match
            ConjugationType.PRESENT -> R.string.conjugation_ask_present
            ConjugationType.BUILD -> R.string.conjugation_ask_build
            ConjugationType.TYPING -> if (present) R.string.conjugation_ask_typing_present else R.string.conjugation_ask_typing
            ConjugationType.TABLE -> R.string.conjugation_ask_table
            ConjugationType.SPOT -> R.string.conjugation_ask_spot
            ConjugationType.MEMORY -> R.string.conjugation_ask_memory
        },
    )

    override fun whose(form: String, tense: Tense, persons: List<Person>): String {
        val names = persons.joinToString(", ") { resources.getString(R.string.conjugation_person_quoted, person(it)) }
        return resources.getString(R.string.conjugation_whose, form, tense(tense).lowercase(), names)
    }

    override fun formStatement(form: String, person: Person): String = resources.getString(R.string.conjugation_form_statement, form, person(person))

    override fun presentStatement(past: String, present: String): String = resources.getString(R.string.conjugation_present_statement, past, present)

    override fun rightForm(person: Person, form: String): String = resources.getString(R.string.conjugation_right_form, person(person), form)

    override fun also(forms: List<String>): String =
        resources.getString(R.string.conjugation_also_sentence, forms.joinToString(", ") { "{ar|$it}" })
}
