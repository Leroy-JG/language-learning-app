package io.github.leroyjg.arabe.badges

import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.content.AnalysisScreen
import io.github.leroyjg.arabe.content.BuildScreen
import io.github.leroyjg.arabe.content.Chapter
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.FillGapScreen
import io.github.leroyjg.arabe.content.FillTableScreen
import io.github.leroyjg.arabe.content.MatchScreen
import io.github.leroyjg.arabe.content.McqScreen
import io.github.leroyjg.arabe.content.MemoryScreen
import io.github.leroyjg.arabe.content.MultiScreen
import io.github.leroyjg.arabe.content.OrderScreen
import io.github.leroyjg.arabe.content.QuestionScreen
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.content.SortScreen
import io.github.leroyjg.arabe.content.SpotScreen
import io.github.leroyjg.arabe.content.TrueFalseScreen
import io.github.leroyjg.arabe.content.TypingScreen
import io.github.leroyjg.arabe.engine.CivilDate
import io.github.leroyjg.arabe.engine.LearnerDay
import io.github.leroyjg.arabe.reading.LessonKind
import io.github.leroyjg.arabe.reading.ReadingChapter
import io.github.leroyjg.arabe.reading.ReadingCourse

/**
 * Dit quels badges sont gagnés, et depuis quel jour. Les badges de l'historique (séries, parcours, examens, moments)
 * sont retrouvés en rejouant les séances dans l'ordre, jour après jour : leur date est celle du jour où la condition a
 * été remplie. Les autres (cartes de révision, compteurs tenus par l'app) sont datés du jour du calcul.
 * Un badge déjà gagné n'est jamais réévalué ni retiré.
 *
 * [reading] : « L'alphabet arabe ». Ses leçons comptent partout où un badge parle de leçons ou de chapitres, sauf dans « tous les… », figés sur les sept
 * cours ([BadgeCatalog.perimetre]). Ses manches de 60 secondes ne sont pas des leçons : elles ont leurs propres badges.
 */
class BadgeEvaluator(private val catalog: BadgeCatalog, private val course: Course, private val reading: ReadingCourse? = null) {
    private val levels = course.levels.filter { it.id in catalog.perimetre }
    private val scopeChapters: List<Chapter> = levels.flatMap { it.chapters }
    private val scopeActivities: List<Activity> = scopeChapters.flatMap { it.activities }
    private val chapterOfActivity: Map<String, Chapter> = course.chapters.flatMap { c -> c.activities.map { it.id to c } }.toMap()
    private fun ofType(type: ActivityType) = scopeActivities.filter { it.file.type == type }.map { it.id }.toSet()
    private val scopeDialogues = ofType(ActivityType.DIALOGUE)
    private val scopeTests = ofType(ActivityType.TEST)
    private val scopeListenings = ofType(ActivityType.LISTENING)
    private val examOf: Map<String, String> = levels.mapNotNull { l ->
        l.chapters.flatMap { it.activities }.firstOrNull { it.file.type == ActivityType.EXAM }?.let { l.id to it.id }
    }.toMap()
    private val analysisTotal = scopeActivities.sumOf { a -> a.screens.count { it is AnalysisScreen } }
    private val itemTotal = scopeChapters.flatMap { it.items }.count { it.review }

    private fun type(activityId: String): ActivityType? = course.activity(activityId)?.file?.type

    /** Badges nouvellement gagnés (identifiant → jour), en plus de ceux de [earned]. */
    fun evaluate(input: BadgeInput, earned: Map<String, Long>): Map<String, Long> {
        val won = earned.toMutableMap()
        val fresh = linkedMapOf<String, Long>()
        val pending = catalog.badges.filter { it.id !in won }
        val history = pending.filter { it.code in HISTORY }
        val now = pending.filter { it.code !in HISTORY && it.code !in META }

        // 1. L'historique, rejoué jour après jour.
        val state = Replay()
        val sessions = input.sessions
            .map { if (it.finishedAt in input.counters.suspects) it.copy(trusted = false) else it }
            .sortedBy { it.finishedAt }
        var remaining = history
        for ((day, ofDay) in sessions.groupBy { it.day }.toSortedMap()) {
            ofDay.forEach { state.add(it) }
            state.endOfDay(day)
            // Gagnés ensemble, ils s'annoncent dans cet ordre : « Le début de l'aventure », ceux de l'alphabet, au plus près de ce qu'on vient de faire, puis les autres.
            val met = remaining.filter { historyMet(it, state) }.sortedBy { if (it.code == "debut") 0 else if (it.lieu == BadgeDef.ALPHABET) 1 else 2 }
            met.forEach { fresh[it.id] = day; won[it.id] = day }
            remaining = remaining - met.toSet()
        }

        // 2. Les cartes, les favoris, les réglages et les compteurs : datés d'aujourd'hui.
        for (def in now) {
            if (nowMet(def, input)) {
                fresh[def.id] = input.today
                won[def.id] = input.today
            }
        }

        // 3. La collection, en dernier (elle compte les autres badges).
        var changed = true
        while (changed) {
            changed = false
            for (def in catalog.badges.filter { it.code in META && it.id !in won }) {
                if (metaMet(def, won.keys)) {
                    fresh[def.id] = input.today
                    won[def.id] = input.today
                    changed = true
                }
            }
        }
        return fresh
    }

    /** Valeur d'une famille, et total visé (seuil -1 : tout le périmètre). */
    private fun reached(def: BadgeDef, value: Int, total: Int): Boolean =
        if (def.seuil < 0) total > 0 && value >= total else value >= def.seuil

    private fun historyMet(def: BadgeDef, s: Replay): Boolean = when (def.code) {
        "serie-lecons" -> s.lessons.best >= def.seuil
        "serie-revisions" -> s.reviews.best >= def.seuil
        "deux-ailes" -> s.both.best >= def.seuil
        "jours-etude" -> s.studyDays >= def.seuil
        "chapitres" -> if (def.seuil < 0) reached(def, s.chaptersDone(scopeChapters), scopeChapters.size) else s.chaptersDone(course.chapters) + s.letterChapters().size >= def.seuil
        "lecons" -> s.lessonsPassed >= def.seuil
        "dialogues" -> if (def.seuil < 0) reached(def, s.passedCount(scopeDialogues), scopeDialogues.size) else s.passedOfType(ActivityType.DIALOGUE) >= def.seuil
        "defis" -> if (def.seuil < 0) reached(def, s.passedCount(scopeTests), scopeTests.size) else s.passedOfType(ActivityType.TEST) >= def.seuil
        "sans-faute" -> s.perfectLessons >= def.seuil
        "explorateur" -> levels.isNotEmpty() && s.startedLevels.containsAll(levels.map { it.id })
        "cours-termine" -> levels.firstOrNull { it.id == def.param }?.let { l ->
            val all = l.chapters.flatMap { it.activities }.filter { it.file.type != ActivityType.EXAM }
            all.isNotEmpty() && all.all { it.id in s.passedFirstDay }
        } == true
        "cours-valide" -> valid(def.param, s)
        "medine" -> MEDINE.all { valid(it, s) }
        "au-dela" -> BONUS.all { valid(it, s) }
        "tout-loura" -> levels.isNotEmpty() && levels.all { valid(it.id, s) }
        "grand-saut" -> s.examAttempted
        "defi-parfait" -> s.perfectTest
        "premier-coup" -> s.examFirstTry
        "perseverance" -> s.examAfterFailures
        "note" -> s.bestExamMark >= (def.param?.toDouble() ?: 20.0) - EPSILON
        "grand-chelem" -> examOf.isNotEmpty() && examOf.values.all { (s.examBest[it] ?: 0.0) >= 20.0 - EPSILON }
        "en-progres" -> s.progressed
        "consignes-arabe" -> s.arabicInstructions
        "tout-en-arabe" -> scopeChapters.any { it.file.immersion >= ARABIC_ONLY && s.isDone(it) }
        "debut" -> s.lessonsPassed > 0
        "premiere-revision" -> s.reviewDone
        "premiere-ecoute" -> s.passedOfType(ActivityType.LISTENING) > 0
        "on-se-releve" -> s.recovered
        "encore-une-fois" -> s.redone
        "week-end" -> s.weekendLessons
        "journee-remplie" -> s.chapterInOneDay
        "ecoute-parfaite" -> s.perfectListening
        "oreille-attentive" -> scopeListenings.isNotEmpty() && s.passedCount(scopeListenings) == scopeListenings.size
        "chapitre-parfait" -> course.chapters.any { c -> c.activities.isNotEmpty() && c.activities.all { it.id in s.perfect } } ||
            reading?.chapters.orEmpty().any { c -> c.lessons.all { it.id in s.perfect } }
        "bilan-parfait" -> s.perfectQuiz
        "dix-a-la-suite" -> s.perfectRunBest >= PERFECT_RUN
        "leve-tot" -> s.earlyBird
        "oiseau-de-nuit" -> s.nightOwl
        "content-de-te-revoir" -> s.cameBack
        "jour-rare" -> s.leapDay
        "anciennete" -> s.span >= (def.param?.toLong() ?: Long.MAX_VALUE)
        "accroche-toi" -> s.heldOn
        "retour-en-force" -> s.strongReturn
        "quatre-saisons" -> s.seasons.size >= SEASONS
        "rituel" -> s.ritual
        "fidele-week-ends" -> s.fullWeekendsBest >= FULL_WEEKENDS
        "douze-mois" -> s.monthRunBest >= MONTHS
        "lire-chapitre" -> s.letterChapters().any { it.number == def.count }
        "lire-lettres" -> (reading?.knownLetters(s.passedFirstDay.keys)?.size ?: 0) >= def.count
        "lire-lecons" -> (reading?.lessonsDone(s.passedFirstDay.keys) ?: 0) >= def.count
        "lire-manches" -> reading?.lessons.orEmpty().count { it.round != null && it.id in s.passedFirstDay } >= def.count
        "lire-manche-parfaite" -> s.perfectRound
        else -> false
    }

    private fun valid(levelId: String?, s: Replay): Boolean = examOf[levelId]?.let { it in s.passedFirstDay } == true

    private fun nowMet(def: BadgeDef, input: BadgeInput): Boolean {
        val c = input.counters
        val f = input.facts
        return when (def.code) {
            "missions" -> (c.missionDays + c.lettersMissionDays).size >= def.seuil
            "double-mission" -> c.missionDays.any { it in c.grammarMissionDays }
            "revision-parfaite" -> c.perfectMissionDays.isNotEmpty()
            "combo" -> c.bestCombo >= (def.param?.toInt() ?: Int.MAX_VALUE)
            "ecriture" -> c.typingCorrect >= def.seuil
            "analyse" -> reached(def, c.analysisDone.size, analysisTotal)
            "touche-a-tout" -> c.exerciseTypes.containsAll(EXERCISE_TYPES)
            "bout-des-doigts" -> c.typingPerfectSession
            "curieux" -> c.searched
            "fier" -> c.shared
            "merci" -> c.reported
            "bon-reflexe" -> c.goodReflex
            "mots-solides" -> f.strongWords >= def.seuil
            "grammaire-solide" -> f.strongGrammar >= def.seuil
            "mots-decouverts" -> reached(def, f.discovered, itemTotal)
            "reconquete" -> f.reconquered >= def.seuil
            "cartes" -> f.reviews >= def.seuil
            "ca-revient" -> f.comeBack
            "matn" -> f.matnStrong
            "premier-favori" -> f.saved >= 1
            "coup-de-coeur" -> f.saved >= FAVORITES
            "rendez-vous" -> f.reminder
            "lire-acquises" -> c.strongLetters.size >= def.count
            else -> false
        }
    }

    private fun metaMet(def: BadgeDef, won: Set<String>): Boolean = when (def.code) {
        "collection" -> {
            val counted = won.count { id -> catalog.badge(id)?.code !in META }
            if (def.seuil >= 0) {
                counted >= def.seuil
            } else {
                // « Tous les autres » : tous les badges visibles, hors collection, et hors de « L'alphabet arabe », arrivé après (docs/badges.md, § 6 quater).
                catalog.badges.filter { !it.secret && it.code !in META && it.lieu != BadgeDef.ALPHABET }.all { it.id in won }
            }
        }
        "famille-complete" -> catalog.badges.filter { it.famille != null && it.code !in META }.groupBy { it.famille }.values.any { family ->
            family.filter { it.niveau <= BadgeCatalog.NIVEAU_DIAMANT }.let { visible -> visible.isNotEmpty() && visible.all { it.id in won } }
        }
        else -> false
    }

    /** Une série de jours consécutifs : la série en cours et la meilleure. */
    private class Run {
        var last = Long.MIN_VALUE
        var current = 0
        var best = 0

        fun add(day: Long) {
            if (day == last) return
            current = if (day == last + 1) current + 1 else 1
            last = day
            if (current > best) best = current
        }
    }

    /** L'historique rejoué : mis à jour séance après séance, puis à la fin de chaque jour. */
    private inner class Replay {
        val lessons = Run()
        val reviews = Run()
        val both = Run()
        var studyDays = 0
        private var firstDay: Long? = null
        private var lastStudyDay: Long? = null
        var span = 0L

        // Le jour en cours (séances à l'heure fiable seulement).
        private var dayLesson = false
        private var dayReview = false
        private var dayTrusted = false
        private var dayFirstMinute: Int? = null

        val passedFirstDay = mutableMapOf<String, Long>()
        private val passedTrusted = mutableMapOf<String, Boolean>()
        private val attempts = mutableMapOf<String, MutableList<Boolean>>()
        private val bestMark = mutableMapOf<String, Double>()
        val examBest = mutableMapOf<String, Double>()
        val perfect = mutableSetOf<String>()
        val startedLevels = mutableSetOf<String>()

        /** Les leçons différentes terminées, et celles sans aucune faute ; une manche de 60 secondes n'en est pas une. */
        var lessonsPassed = 0
        var perfectLessons = 0
        var perfectRound = false

        var reviewDone = false
        var examAttempted = false
        var examFirstTry = false
        var examAfterFailures = false
        var bestExamMark = 0.0
        var perfectTest = false
        var perfectQuiz = false
        var perfectListening = false
        var progressed = false
        var arabicInstructions = false
        var recovered = false
        var redone = false
        var heldOn = false
        private var perfectRun = 0
        var perfectRunBest = 0
        var earlyBird = false
        var nightOwl = false
        var leapDay = false
        var cameBack = false
        private var returnRun = 0
        var strongReturn = false
        val seasons = mutableSetOf<Int>()
        private val months = mutableSetOf<Int>()
        var monthRunBest = 0
        var weekendLessons = false
        private val lessonDays = mutableSetOf<Long>()
        private val studyDaySet = mutableSetOf<Long>()
        private var fullWeekendRun = 0
        private var lastFullSunday = Long.MIN_VALUE
        var fullWeekendsBest = 0
        private val ritualDays = ArrayDeque<Pair<Long, Int>>()
        var ritual = false
        var chapterInOneDay = false

        fun add(s: SessionRecord) {
            if (s.trusted) {
                dayTrusted = true
                if (dayFirstMinute == null) dayFirstMinute = LearnerDay.minutesSinceStart(s.minute)
                if (s.isReview) dayReview = true else dayLesson = true
                if (s.minute in EARLY) earlyBird = true
                if (s.minute in NIGHT) nightOwl = true
            }
            if (s.isReview) {
                reviewDone = true
                return
            }
            val id = s.activityId
            val type = type(id)
            val letters = reading?.lesson(id)
            if (type == null && letters == null) return
            val round = letters?.round
            // Une manche est validée par son score : jusqu'au 1er janvier, l'app enregistrait comme réussie toute manche jouée.
            val passed = if (round == null) s.passed else s.firstTryCorrect >= round.game.toPass
            chapterOfActivity[id]?.let { startedLevels += it.levelId }
            val previous = attempts.getOrPut(id) { mutableListOf() }
            if (round == null && previous.any { it }) redone = true
            if (passed && previous.any { !it }) recovered = true
            val mark = s.score * 20
            if (type == ActivityType.TEST || type == ActivityType.EXAM) {
                bestMark[id]?.let { if (mark >= it + PROGRESS_POINTS - EPSILON) progressed = true }
                bestMark[id] = maxOf(bestMark[id] ?: 0.0, mark)
            }
            if (type == ActivityType.EXAM) {
                examAttempted = true
                if (s.passed && id !in passedFirstDay) {
                    if (previous.isEmpty()) examFirstTry = true
                    if (previous.count { !it } >= 2) examAfterFailures = true
                }
                if (s.passed) {
                    examBest[id] = maxOf(examBest[id] ?: 0.0, mark)
                    bestExamMark = maxOf(bestExamMark, mark)
                }
            }
            previous += passed
            if (passed) {
                if (id !in passedFirstDay) {
                    passedFirstDay[id] = s.day
                    passedTrusted[id] = s.trusted
                    if (round == null) lessonsPassed++
                }
                if (s.perfect) {
                    if (perfect.add(id) && round == null) perfectLessons++
                    if (round != null) perfectRound = true
                    // « Bilan du chapitre N » : la dernière leçon de chaque chapitre de l'alphabet.
                    if (letters?.kind == LessonKind.REVIEW) perfectQuiz = true
                    when (type) {
                        ActivityType.TEST -> perfectTest = true
                        ActivityType.QUIZ -> perfectQuiz = true
                        ActivityType.LISTENING -> perfectListening = true
                        else -> Unit
                    }
                }
                if (round == null && s.exerciseCount - s.firstTryCorrect >= HELD_ON_ERRORS) heldOn = true
                if ((chapterOfActivity[id]?.file?.immersion ?: 0) >= 1) arabicInstructions = true
            }
            if (round == null && s.exerciseCount > 0) {
                perfectRun = if (s.perfect && s.passed) perfectRun + 1 else 0
                perfectRunBest = maxOf(perfectRunBest, perfectRun)
            }
            if (!chapterInOneDay) {
                val whole = chapterOfActivity[id]?.activities?.map { it.id } ?: reading?.chapterOf(id)?.lessons?.map { it.id }.orEmpty()
                chapterInOneDay = whole.isNotEmpty() && whole.all { passedTrusted[it] == true } && whole.map { passedFirstDay[it] }.toSet().size == 1
            }
        }

        fun endOfDay(day: Long) {
            if (dayTrusted) {
                studyDays++
                val first = firstDay ?: day.also { firstDay = it }
                span = day - first
                val before = lastStudyDay
                if (before != null && day - before >= COME_BACK_GAP) {
                    cameBack = true
                    returnRun = 1
                } else if (before != null && day == before + 1 && returnRun > 0) {
                    returnRun++
                    if (returnRun >= RETURN_RUN) strongReturn = true
                } else if (before != null) {
                    returnRun = 0
                }
                lastStudyDay = day
                studyDaySet += day
                if (dayLesson) {
                    lessons.add(day)
                    lessonDays += day
                }
                if (dayReview) reviews.add(day)
                if (dayLesson && dayReview) both.add(day)
                val date = CivilDate.of(day)
                if (date.month == 2 && date.day == 29) leapDay = true
                seasons += (date.month % 12) / 3
                val monthIndex = date.year * 12 + date.month - 1
                months += monthIndex
                var run = 0
                while (monthIndex - run in months) run++
                monthRunBest = maxOf(monthRunBest, run)
                val weekDay = CivilDate.dayOfWeek(day)
                if (weekDay == SUNDAY && dayLesson && (day - 1) in lessonDays) weekendLessons = true
                if (weekDay == SUNDAY && (day - 1) in studyDaySet) {
                    fullWeekendRun = if (lastFullSunday == day - 7) fullWeekendRun + 1 else 1
                    lastFullSunday = day
                    fullWeekendsBest = maxOf(fullWeekendsBest, fullWeekendRun)
                }
                val minute = dayFirstMinute
                if (minute != null) {
                    if (ritualDays.lastOrNull()?.first != day - 1) ritualDays.clear()
                    ritualDays.addLast(day to minute)
                    if (ritualDays.size > RITUAL_DAYS) ritualDays.removeFirst()
                    if (ritualDays.size == RITUAL_DAYS) {
                        val m = ritualDays.map { it.second }
                        if (m.max() - m.min() <= RITUAL_MINUTES) ritual = true
                    }
                }
            }
            dayLesson = false
            dayReview = false
            dayTrusted = false
            dayFirstMinute = null
        }

        fun isDone(chapter: Chapter): Boolean = chapter.activities.isNotEmpty() && chapter.activities.all { it.id in passedFirstDay }

        fun chaptersDone(chapters: List<Chapter>): Int = chapters.count { isDone(it) }

        /** Les chapitres finis de « L'alphabet arabe » ; les manches n'y comptent pas, comme sur son écran. */
        fun letterChapters(): List<ReadingChapter> = reading?.let { r -> r.chapters.filter { r.finished(it, passedFirstDay.keys) } }.orEmpty()

        fun passedCount(ids: Set<String>): Int = ids.count { it in passedFirstDay }

        fun passedOfType(type: ActivityType): Int = passedFirstDay.keys.count { type(it) == type }
    }

    companion object {
        /** Les mesures retrouvées dans l'historique des séances (datées du jour où elles ont été remplies). */
        val HISTORY = setOf(
            "serie-lecons", "serie-revisions", "deux-ailes", "jours-etude", "chapitres", "lecons", "dialogues", "defis",
            "sans-faute", "explorateur", "cours-termine", "cours-valide", "medine", "au-dela", "tout-loura", "grand-saut",
            "defi-parfait", "premier-coup", "perseverance", "note", "grand-chelem", "en-progres", "consignes-arabe",
            "tout-en-arabe", "debut", "premiere-revision", "premiere-ecoute", "on-se-releve", "encore-une-fois", "week-end",
            "journee-remplie", "ecoute-parfaite", "oreille-attentive", "chapitre-parfait", "bilan-parfait", "dix-a-la-suite",
            "leve-tot", "oiseau-de-nuit", "content-de-te-revoir", "jour-rare", "anciennete", "accroche-toi",
            "retour-en-force", "quatre-saisons", "rituel", "fidele-week-ends", "douze-mois",
            "lire-chapitre", "lire-lettres", "lire-lecons", "lire-manches", "lire-manche-parfaite",
        )

        /** Les mesures lues dans les cartes, les favoris, les réglages et les compteurs (datées du jour du calcul). */
        val NOW = setOf(
            "missions", "double-mission", "revision-parfaite", "combo", "ecriture", "analyse", "touche-a-tout",
            "bout-des-doigts", "curieux", "fier", "merci", "bon-reflexe", "mots-solides", "grammaire-solide",
            "mots-decouverts", "reconquete", "cartes", "ca-revient", "matn", "premier-favori", "coup-de-coeur", "rendez-vous",
            "lire-acquises",
        )

        /** Les badges qui comptent les autres badges. */
        val META = setOf("collection", "famille-complete")

        /** Les types d'exercices de l'app (badge « Touche-à-tout »). */
        val EXERCISE_TYPES = setOf(
            "mcq", "match", "fill_gap", "order", "typing", "fill_table", "analysis", "true_false", "question", "multi",
            "sort", "spot", "build", "memory",
        )

        /** Le type d'un exercice, tel que l'écrit le contenu (null pour un écran sans réponse). */
        fun exerciseType(screen: Screen): String? = when (screen) {
            is McqScreen -> "mcq"
            is MatchScreen -> "match"
            is FillGapScreen -> "fill_gap"
            is OrderScreen -> "order"
            is TypingScreen -> "typing"
            is FillTableScreen -> "fill_table"
            is AnalysisScreen -> "analysis"
            is TrueFalseScreen -> "true_false"
            is QuestionScreen -> "question"
            is MultiScreen -> "multi"
            is SortScreen -> "sort"
            is SpotScreen -> "spot"
            is BuildScreen -> "build"
            is MemoryScreen -> "memory"
            else -> null
        }

        private val MEDINE = listOf("medine-t1", "medine-t2", "medine-t3", "medine-t4")
        private val BONUS = listOf("sarf-1", "ajroumiya", "sarf-2")
        private const val EPSILON = 1e-6
        private const val ARABIC_ONLY = 7
        private const val PERFECT_RUN = 10
        private const val PROGRESS_POINTS = 4.0
        private const val HELD_ON_ERRORS = 5
        private const val COME_BACK_GAP = 30L
        private const val RETURN_RUN = 7
        private const val SEASONS = 4
        private const val FULL_WEEKENDS = 4
        private const val MONTHS = 12
        private const val RITUAL_DAYS = 7
        private const val RITUAL_MINUTES = 60
        private const val SUNDAY = 7
        private const val FAVORITES = 50
        private val EARLY = 240 until 360
        private val NIGHT = 0 until 240
    }
}
