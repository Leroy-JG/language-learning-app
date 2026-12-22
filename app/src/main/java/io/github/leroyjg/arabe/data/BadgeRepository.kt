package io.github.leroyjg.arabe.data

import android.content.Context
import android.os.SystemClock
import android.provider.Settings.Global
import io.github.leroyjg.arabe.badges.BadgeCatalog
import io.github.leroyjg.arabe.badges.BadgeCounters
import io.github.leroyjg.arabe.badges.BadgeDef
import io.github.leroyjg.arabe.badges.BadgeEvaluator
import io.github.leroyjg.arabe.badges.BadgeInput
import io.github.leroyjg.arabe.badges.CardFacts
import io.github.leroyjg.arabe.badges.SessionRecord
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.ui.review.DailyReview
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.float
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Un morceau d'icône de badge : tracé SVG, matrice (boîte de 100), trait (0 : plein), « trou », règle pair-impair. */
class IconPart(val d: String, val matrix: FloatArray, val stroke: Float, val hole: Boolean, val evenOdd: Boolean)

/** Ce qu'une séance terminée apporte aux badges, au-delà de l'historique enregistré. */
data class SessionFacts(
    val kind: Kind,
    /** Heure de fin, telle qu'enregistrée dans l'historique. */
    val finishedAt: Long,
    val bestCombo: Int,
    /** Mots ou phrases écrits en arabe sans faute du premier coup. */
    val typingCorrect: Int,
    /** Écrans « analyse » réussis du premier coup. */
    val analysisCorrect: List<String>,
    /** Types d'exercices réussis du premier coup. */
    val typesCorrect: Set<String>,
    /** Révision de vocabulaire d'au moins 10 mots, tous écrits sans faute. */
    val allTyping: Boolean = false,
    /** Leçon ouverte depuis « Revoir la leçon » et terminée. */
    val goodReflex: Boolean = false,
) {
    enum class Kind { LESSON, VOCABULARY, GRAMMAR, CONJUGATION }
}

/**
 * Les badges : le catalogue et les icônes (fichiers de l'app), la mémoire ([BadgeStore]), et le calcul, refait au
 * lancement, après chaque séance et après les actions qui comptent (favori, rappel, recherche, partage…). Le tout
 * premier calcul attribue en silence les badges déjà mérités ; ensuite, chaque nouveau badge est annoncé.
 */
class BadgeRepository(
    private val context: Context,
    private val progress: ProgressRepository,
    private val review: ReviewRepository,
    private val settings: SettingsRepository,
    private val daily: DailyReviewStore,
    val store: BadgeStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Mutex()

    @Volatile
    private var course: Course? = null

    val catalog: BadgeCatalog by lazy {
        BadgeCatalog.parse(context.assets.open("badges/catalogue.json").bufferedReader().use { it.readText() })
    }

    val icons: Map<String, List<IconPart>> by lazy {
        val root = Json.parseToJsonElement(context.assets.open("badges/icones.json").bufferedReader().use { it.readText() }).jsonObject
        root.mapValues { (_, parts) ->
            parts.jsonArray.map { part ->
                val o = part.jsonObject
                IconPart(
                    d = o.getValue("d").jsonPrimitive.content,
                    matrix = o.getValue("m").jsonArray.map { it.jsonPrimitive.float }.toFloatArray(),
                    stroke = o["w"]?.jsonPrimitive?.float ?: 0f,
                    hole = o["trou"]?.jsonPrimitive?.boolean == true,
                    evenOdd = o["pair"]?.jsonPrimitive?.boolean == true,
                )
            }
        }
    }

    fun badge(id: String): BadgeDef? = catalog.badge(id)

    /** Le contenu est chargé : premier calcul (rattrapage en silence la toute première fois). */
    fun attach(course: Course) {
        this.course = course
        evaluate()
    }

    /** Recalcule les badges (après un changement de favoris ou de rappel, par exemple). */
    fun evaluate() {
        scope.launch { lock.withLock { evaluateNow() } }
    }

    /** Une action comptée par les badges (recherche, partage, signalement…). */
    fun mark(change: (BadgeCounters) -> BadgeCounters) {
        scope.launch {
            lock.withLock {
                store.updateCounters(change)
                evaluateNow()
            }
        }
    }

    /** Fin d'une séance : anti-triche, compteurs, missions du jour, puis calcul. */
    fun afterSession(facts: SessionFacts) {
        scope.launch {
            lock.withLock {
                progress.idle()
                review.idle()
                val automatic = runCatching { Global.getInt(context.contentResolver, Global.AUTO_TIME, 1) == 1 }.getOrDefault(true)
                val trusted = store.clockTrusted(System.currentTimeMillis(), SystemClock.elapsedRealtime(), automatic)
                val today = LocalDate.now().toEpochDay()
                val missions = if (trusted && (facts.kind == SessionFacts.Kind.VOCABULARY || facts.kind == SessionFacts.Kind.GRAMMAR)) missionsOf(facts.kind, today) else Missions()
                store.updateCounters { c ->
                    c.copy(
                        bestCombo = maxOf(c.bestCombo, facts.bestCombo),
                        typingCorrect = c.typingCorrect + facts.typingCorrect,
                        analysisDone = c.analysisDone + facts.analysisCorrect,
                        exerciseTypes = c.exerciseTypes + facts.typesCorrect,
                        typingPerfectSession = c.typingPerfectSession || facts.allTyping,
                        goodReflex = c.goodReflex || facts.goodReflex,
                        suspects = if (trusted) c.suspects else c.suspects + facts.finishedAt,
                        missionDays = if (missions.vocabulary) c.missionDays + today else c.missionDays,
                        perfectMissionDays = if (missions.perfect) c.perfectMissionDays + today else c.perfectMissionDays,
                        grammarMissionDays = if (missions.grammar) c.grammarMissionDays + today else c.grammarMissionDays,
                    )
                }
                evaluateNow()
            }
        }
    }

    private class Missions(val vocabulary: Boolean = false, val perfect: Boolean = false, val grammar: Boolean = false)

    /** Le bloc du jour est-il fini (et, en vocabulaire, sans aucune erreur sur au moins 20 mots) ? */
    private suspend fun missionsOf(kind: SessionFacts.Kind, today: Long): Missions {
        val course = course ?: return Missions()
        val cards = review.dao.allCards().mapNotNull { it.toCard() }
        val scheduler = review.scheduler
        val planner = ReviewPlanner(course, scheduler)
        return if (kind == SessionFacts.Kind.VOCABULARY) {
            val block = DailyReview.vocabularyBlock(daily, planner, cards, today, settings.current.typingInReview).toSet()
            val done = block.isNotEmpty() && planner.itemCards(cards).none { it.key in block && scheduler.isDue(it, today) }
            val sessions = progress.dao.all().filter {
                it.activityId == ProgressRepository.REVIEW_PREFIX + VOCABULARY && it.localDate == LocalDate.ofEpochDay(today).toString()
            }
            val perfect = done && sessions.sumOf { it.exerciseCount } >= PERFECT_MISSION_WORDS && sessions.all { it.firstTryCorrect >= it.exerciseCount }
            Missions(vocabulary = done, perfect = perfect)
        } else {
            val block = DailyReview.grammarBlock(daily, planner, cards, today).toSet()
            Missions(grammar = block.isNotEmpty() && planner.grammarCards(cards).none { it.key in block && scheduler.isDue(it, today) })
        }
    }

    private suspend fun evaluateNow() {
        val course = course ?: return
        val zone = ZoneId.systemDefault()
        val sessions = progress.dao.all().mapNotNull { row ->
            val day = runCatching { LocalDate.parse(row.localDate).toEpochDay() }.getOrNull() ?: return@mapNotNull null
            val time = Instant.ofEpochMilli(row.finishedAt).atZone(zone)
            SessionRecord(
                activityId = row.activityId,
                finishedAt = row.finishedAt,
                day = day,
                minute = time.hour * 60 + time.minute,
                score = row.score,
                firstTryCorrect = row.firstTryCorrect,
                exerciseCount = row.exerciseCount,
                passed = row.passed,
            )
        }
        val today = LocalDate.now().toEpochDay()
        val cards = review.dao.allCards().mapNotNull { it.toCard() }
        val logs = review.dao.allLogs().map { CardFacts.Companion.Log(it.cardKey, it.day, it.grade, it.source) }
        val s = settings.current
        val facts = CardFacts.of(
            course, catalog.perimetre, review.scheduler, cards, logs, today,
            saved = review.dao.allSaved().count { course.item(it.itemId) != null },
            reminder = s.reminderEnabled || s.reviewReminderEnabled,
        )
        val firstRun = store.firstRun
        val known = store.snapshot().known
        val fresh = BadgeEvaluator(catalog, course).evaluate(BadgeInput(sessions, store.counters(), facts, today), store.earned.value)
        // Premier calcul : tout en silence. Ensuite, un badge ajouté au catalogue depuis le dernier calcul l'est aussi.
        val announce = if (firstRun) emptyList() else fresh.keys.filter { it in known }
        store.record(fresh, announce, catalog.badges.map { it.id }.toSet())
    }

    companion object {
        private const val VOCABULARY = "vocabulaire"
        private const val PERFECT_MISSION_WORDS = 20
    }
}
