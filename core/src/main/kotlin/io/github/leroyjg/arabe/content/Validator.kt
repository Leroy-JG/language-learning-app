package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.arabic.Markup

/** Résultat de la validation d'un cours (docs/content-format.md §11). */
class ValidationReport(
    val errors: List<ContentIssue>,
    val warnings: List<ContentIssue>,
    val itemCount: Int,
    val screensByType: Map<String, Int>,
    val audioNeeds: Int,
) {
    val ok: Boolean get() = errors.isEmpty()
    val screenCount: Int get() = screensByType.values.sum()
}

/**
 * Vérifie un cours complet. [audioExists] dit si un fichier audio existe (chemin relatif aux assets) ;
 * null tant qu'aucun audio n'a été généré : les audios manquants sont alors un simple avertissement.
 */
class Validator(
    private val source: ContentSource,
    private val audioExists: ((String) -> Boolean)? = null,
) {
    fun validate(courseDir: String): ValidationReport {
        val load = ContentLoader(source).load(courseDir)
        val run = Run(courseDir)
        run.errors += load.issues
        load.course?.let { run.check(it) }
        return ValidationReport(
            errors = run.errors,
            warnings = run.warnings,
            itemCount = load.course?.itemsById?.size ?: 0,
            screensByType = run.screensByType.toSortedMap(),
            audioNeeds = run.audioNeeds,
        )
    }

    private inner class Run(val courseDir: String) {
        val errors = mutableListOf<ContentIssue>()
        val warnings = mutableListOf<ContentIssue>()
        val screensByType = mutableMapOf<String, Int>()
        var audioNeeds = 0

        private val allIds = mutableSetOf<String>()

        /** Pour chaque image, le premier mot qu'elle montre exactement (voir [Item.iconExact]). */
        private val iconOwner = mutableMapOf<String, String>()
        private val arabicTexts = mutableListOf<Pair<String, String>>()

        /** Vrai pendant le contrôle d'un quiz noté : ses choix faux (phrases fautives) échappent aux contrôles globaux. */
        private var inGradedActivity = false
        private lateinit var course: Course
        private lateinit var index: CourseIndex

        fun err(where: String, message: String) {
            errors += ContentIssue(where, message)
        }

        fun warn(where: String, message: String) {
            warnings += ContentIssue(where, message)
        }

        fun check(course: Course) {
            this.course = course
            this.index = CourseIndex(course)
            checkCourse()
            for (level in course.levels) checkLevel(level)
            checkDemonstratives()
            checkAudio()
        }

        // ---------- textes ----------

        /** Texte arabe ; [vocalized] exige des harakat sur chaque mot de deux lettres ou plus. */
        fun ar(where: String, text: String, vocalized: Boolean = true, playable: Boolean = true) {
            ArabicScript.problems(text).forEach { err(where, it) }
            if (vocalized) {
                for (word in ArabicScript.nfc(text).split(' ')) {
                    if (word.count { ArabicScript.isLetter(it) } >= 2 && word.none { ArabicScript.isHarakah(it) }) {
                        err(where, "mot non vocalisé « $word » dans « $text »")
                    }
                }
            }
            if (playable && !inGradedActivity) arabicTexts += where to text
        }

        /** Texte français, éventuellement avec `{ar|…}` et `**gras**`. */
        fun fr(where: String, text: String, vocalized: Boolean = true) {
            if (text.isBlank()) err(where, "texte vide")
            val parsed = Markup.parse(text)
            parsed.errors.forEach { err(where, it) }
            parsed.segments.filter { it.arabic }.forEach { ar(where, it.text, vocalized) }
        }

        fun id(where: String, id: String) {
            if (!allIds.add(id)) err(where, "identifiant en double : $id")
        }

        // ---------- cours, niveaux, chapitres ----------

        fun checkCourse() {
            val f = course.file
            if (f.formatVersion != SUPPORTED_FORMAT_VERSION) err("course", "formatVersion ${f.formatVersion} inconnu")
            if (f.id != courseDir) err("course", "id « ${f.id} » différent du dossier « $courseDir »")
            fr("course.title", f.title)
            if (f.voices.isEmpty()) err("course", "aucune voix")
            for ((key, v) in f.voices) {
                if (!CODE.matches(key)) err("course.voices", "clé de voix mal formée : $key")
                if (v.provider !in setOf("google")) err("course.voices.$key", "fournisseur inconnu : ${v.provider}")
                if (v.name.isBlank()) err("course.voices.$key", "nom de voix vide")
                if (!RATE.matches(v.rate)) err("course.voices.$key", "vitesse mal formée : ${v.rate} (ex. -10%)")
            }
            if (f.defaultVoice !in f.voices) err("course", "defaultVoice inconnue : ${f.defaultVoice}")
            if (f.levels.isEmpty()) err("course", "aucun niveau")
            duplicates(f.levels).forEach { err("course", "niveau listé deux fois : $it") }
        }

        fun checkLevel(level: Level) {
            val f = level.file
            val w = level.dir
            if (f.id != level.dir) err(w, "id « ${f.id} » différent du dossier")
            if (!CODE.matches(f.id)) err(w, "id mal formé")
            id(w, f.id)
            fr("$w.title", f.title)
            f.description?.let { fr("$w.description", it) }
            f.source?.let { fr("$w.source", it) }
            duplicates(f.chapters).forEach { err(w, "chapitre listé deux fois : $it") }
            var lastNumber = 0
            for (chapter in level.chapters) {
                if (chapter.file.label == null) {
                    if (chapter.file.number <= lastNumber) err(chapter.id, "numéro ${chapter.file.number} non croissant")
                    lastNumber = chapter.file.number
                }
                checkChapter(level, chapter)
            }
        }

        fun checkChapter(level: Level, chapter: Chapter) {
            val f = chapter.file
            val w = "${level.id}.${chapter.dir}"
            if (f.id != w) err(w, "id attendu : $w")
            if (!CODE.matches(chapter.dir)) err(w, "dossier mal nommé")
            id(w, f.id)
            ar("$w.title.ar", f.title.ar)
            fr("$w.title.fr", f.title.fr)
            f.label?.let { fr("$w.label", it) }
            val summary = f.summary
            if (summary.isNullOrBlank()) {
                err(w, "résumé manquant (champ summary : une phrase)")
            } else {
                fr("$w.summary", summary)
                if ('\n' in summary) err(w, "summary : une seule ligne")
                if (summary.length > MAX_SUMMARY) err(w, "summary trop long (${summary.length} signes, ${MAX_SUMMARY} au plus)")
                if ('{' in summary) err(w, "summary : français seul, sans balise arabe")
                if (summary.startsWith("À écrire")) err(w, "summary : texte provisoire à remplacer")
            }
            f.description?.let { fr("$w.description", it) }
            f.source?.let { fr("$w.source", it) }
            if (f.immersion !in Immersion.MIN..Immersion.MAX) {
                err(w, "palier d'immersion ${f.immersion} hors de ${Immersion.MIN} à ${Immersion.MAX}")
            }
            if (f.sections.isEmpty()) err(w, "aucune partie")
            val codes = mutableListOf<String>()
            f.sections.forEachIndexed { i, s ->
                fr("$w.sections[$i].title", s.title)
                s.titleAr?.let {
                    if ('{' in it || '}' in it) err("$w.sections[$i]", "titleAr : arabe seul, sans balise")
                    ar("$w.sections[$i].titleAr", it, playable = false)
                }
                if (s.activities.isEmpty()) err("$w.sections[$i]", "partie sans activité")
                codes += s.activities
            }
            duplicates(codes).forEach { err(w, "activité listée deux fois : $it") }
            codes.filterNot { CODE.matches(it) }.forEach { err(w, "code d'activité mal formé : $it") }
            val dir = "$courseDir/${level.dir}/${chapter.dir}"
            source.list(dir)?.let { files ->
                val unlisted = files.filter { it.endsWith(".json") }.map { it.removeSuffix(".json") }
                    .filterNot { it == "chapter" || it == "items" || it in codes }
                if (unlisted.isNotEmpty()) err(w, "fichiers d'activité non listés : $unlisted")
            }
            val last = chapter.activities.lastOrNull()?.file?.type
            if (last != ActivityType.QUIZ && last?.isGraded != true) {
                warn(w, "la dernière activité n'est pas un quiz")
            }
            if (chapter.activities.count { it.file.type == ActivityType.LISTENING } > 1) {
                err(w, "une seule compréhension orale par chapitre")
            }
            checkItems(chapter)
            for (activity in chapter.activities) checkActivity(activity)
        }

        fun checkItems(chapter: Chapter) {
            val frSeen = mutableMapOf<String, String>()
            for (item in chapter.items) {
                val w = item.id
                if (!ITEM_ID.matches(item.id)) err(w, "id d'élément mal formé")
                val expectedPrefix = if (item.kind == ItemKind.WORD) "w:" else "p:"
                if (!item.id.startsWith(expectedPrefix)) err(w, "« kind » incohérent avec le préfixe de l'id")
                id(w, item.id)
                ar("$w.ar", item.ar)
                fr("$w.fr", item.fr)
                frSeen.put(item.fr, item.id)?.let { err(w, "traduction identique à celle de $it") }
                item.plural?.let { ar("$w.plural", it) }
                item.synonyms.forEach { ar("$w.synonyms", it) }
                item.antonyms.forEach { ar("$w.antonyms", it) }
                val related = (item.synonyms + item.antonyms).map { letters(it) }
                if (related.toSet().size != related.size) err(w, "synonyme ou contraire en double (ou à la fois synonyme et contraire)")
                if (letters(item.ar) in related) err(w, "le mot est son propre synonyme ou contraire")
                if (item.near.toSet().size != item.near.size) err(w, "mot voisin en double")
                for (other in item.near) {
                    val neighbour = course.itemsById[other]
                    when {
                        other == item.id -> err(w, "le mot est son propre voisin")
                        neighbour == null -> err(w, "mot voisin inconnu : $other")
                        letters(neighbour.ar) in related -> err(w, "$other est déjà un synonyme ou un contraire")
                    }
                }
                item.icon?.let { icon ->
                    if (icon !in Icons.NAMES) err(w, "icône inconnue : $icon")
                    if (item.iconExact && icon !in Icons.SHARED) {
                        iconOwner.put(icon, item.id)?.let {
                            err(w, "l'image « $icon » est déjà celle de $it : ajouter « iconExact: false » si elle évoque seulement ce mot")
                        }
                    }
                }
                item.note?.let { fr("$w.note", it) }
                item.example?.let {
                    ar("$w.example.ar", it.ar)
                    fr("$w.example.fr", it.fr)
                }
                item.voice?.let { if (it !in course.file.voices) err(w, "voix inconnue : $it") }
                item.tts?.let { ar("$w.tts", it) }
                item.audioFile?.let {
                    if (!MANUAL_AUDIO.matches(it)) err(w, "audioFile doit être de la forme audio/manual/<nom>.mp3")
                    else if (audioExists != null && !audioExists.invoke(it)) err(w, "enregistrement introuvable : $it")
                }
                val first = index.firstPresentation(item.id)
                if (first == null) {
                    err(w, "élément jamais présenté (aucun écran « present »)")
                } else if (course.activities[first.activity].chapterId != chapter.id) {
                    err(w, "élément présenté pour la première fois hors de son chapitre")
                }
            }
        }

        // ---------- activités et écrans ----------

        fun checkActivity(activity: Activity) {
            val f = activity.file
            val w = f.id
            if (f.id != "${activity.chapterId}.${activity.code}") err(w, "id différent du fichier ${activity.code}.json")
            id(w, f.id)
            fr("$w.title", f.title)
            f.icon?.let { if (it !in Icons.NAMES) err(w, "icône inconnue : $it") }
            f.word?.let {
                ar("$w.word", it, playable = false)
                if (!LessonArt.fits(it)) err(w, "word : un seul mot, de ${LessonArt.MAX_LETTERS} lettres au plus")
            }
            if (f.screens.isEmpty()) err(w, "aucun écran")
            if (f.screens.none { it is Exercise }) warn(w, "aucun exercice")
            if (f.type.isGraded) {
                // Un défi peut s'ouvrir sur une fiche qui l'explique (le premier) ; un examen, mélangé, n'a que des questions.
                val questions = if (f.type == ActivityType.TEST && f.screens.firstOrNull() is TipScreen) f.screens.drop(1) else f.screens
                questions.filterNot { it is QuestionScreen || it is MultiScreen }.forEach {
                    err(it.id, "un quiz noté ne contient que des écrans question ou multi (et une fiche au début d'un défi)")
                }
            }
            if (f.type == ActivityType.LISTENING) checkListeningActivity(f)
            inGradedActivity = f.type.isGraded
            for (screen in f.screens) checkScreen(activity, screen)
            inGradedActivity = false
        }

        /**
         * Compréhension orale (docs/comprehension-orale.md) : l'écoute, puis 4 à 7 questions qui la font réécouter,
         * puis sa transcription.
         */
        fun checkListeningActivity(f: ActivityFile) {
            val w = f.id
            val listening = f.screens.firstOrNull() as? ListeningScreen
            if (listening == null) {
                err(w, "une compréhension orale commence par son écran listening")
                return
            }
            if (f.screens.count { it is ListeningScreen } != 1) err(w, "une seule écoute par compréhension orale")
            val transcript = f.screens.last() as? TranscriptScreen
            if (transcript == null || f.screens.count { it is TranscriptScreen } != 1) {
                err(w, "une compréhension orale finit par la transcription de son écoute (et n'en a qu'une)")
            }
            val questions = f.screens.drop(1).dropLast(1)
            if (questions.size !in Listening.QUESTIONS) {
                err(w, "il faut ${Listening.QUESTIONS.first} à ${Listening.QUESTIONS.last} questions, et non ${questions.size}")
            }
            for (q in questions) {
                val ok = q is QuestionScreen || q is MultiScreen || (q is TypingScreen && q.ask == TypingAsk.QUESTION)
                if (!ok) err(q.id, "une compréhension orale ne pose que des questions (question, multi, typing « question »)")
                if (q is Exercise && q.context?.listening != listening.id) {
                    err(q.id, "la question doit faire réécouter l'écoute : context.listening = ${listening.id}")
                }
            }
            val seconds = Listening.estimatedSeconds(listening)
            if (seconds !in Listening.SECONDS) {
                err(
                    listening.id,
                    "durée estimée $seconds s (${Listening.words(listening)} mots) hors de " +
                        "${Listening.SECONDS.first} à ${Listening.SECONDS.last} s",
                )
            }
        }

        fun checkScreen(activity: Activity, screen: Screen) {
            val w = screen.id
            val prefix = "${activity.id}#"
            if (!screen.id.startsWith(prefix) || !CODE.matches(screen.id.removePrefix(prefix))) err(w, "id d'écran mal formé")
            id(w, screen.id)
            val pos = index.position(screen.id) ?: return
            screensByType.merge(typeName(screen), 1, Int::plus)
            if (screen is Exercise) checkCommon(screen, pos)
            when (screen) {
                is PresentScreen -> {
                    if (course.item(screen.item) == null) err(w, "élément inconnu : ${screen.item}")
                    else if (index.firstPresentation(screen.item) != pos) warn(w, "${screen.item} déjà présenté")
                }
                is TipScreen -> checkTip(w, screen, pos)
                is McqScreen -> checkMcq(w, screen, pos)
                is MatchScreen -> checkMatch(w, screen, pos)
                is FillGapScreen -> checkFillGap(w, screen)
                is OrderScreen -> checkOrder(w, screen)
                is TypingScreen -> checkTyping(w, screen, pos)
                is FillTableScreen -> checkFillTable(w, screen)
                is AnalysisScreen -> checkAnalysis(w, screen)
                is TrueFalseScreen -> {
                    fr("$w.statement.fr", screen.statement.fr)
                    screen.statement.ar?.let { ar("$w.statement.ar", it) }
                }
                is QuestionScreen -> checkQuestion(w, screen, activity.file.type)
                is MultiScreen -> checkMulti(w, screen, activity.file.type)
                is DialogueScreen -> checkDialogue(w, screen)
                is ListeningScreen -> checkListening(w, screen, activity)
                is TranscriptScreen -> checkTranscript(w, screen, activity)
                is SortScreen -> checkSort(w, screen, pos)
                is SpotScreen -> checkSpot(w, screen)
                is BuildScreen -> checkBuild(w, screen, pos)
                is MemoryScreen -> checkMemory(w, screen, pos)
            }
        }

        fun checkCommon(screen: Exercise, pos: Position) {
            val w = screen.id
            screen.instruction?.let { fr("$w.instruction", it) }
            screen.instructionAr?.let {
                if (screen.instruction == null) err(w, "instructionAr sans instruction (le français sert d'aide)")
                if ('{' in it || '}' in it) err(w, "instructionAr : arabe seul, sans balise")
                ar("$w.instructionAr", it, playable = false)
            }
            screen.explain?.let { fr("$w.explain", it) }
            val c = screen.context ?: return
            if (listOfNotNull(c.icon, c.item, c.dialogue, c.listening).size != 1) err(w, "context doit avoir exactement un champ")
            c.icon?.let { if (it !in Icons.NAMES) err(w, "icône inconnue : $it") }
            c.item?.let { presented(w, it, pos) }
            c.dialogue?.let { d ->
                val dPos = index.position(d)
                val dScreen = index.activityOf(d)?.screens?.firstOrNull { it.id == d }
                if (dPos == null || dScreen !is DialogueScreen || dPos >= pos) err(w, "dialogue inconnu ou pas encore vu : $d")
            }
            c.listening?.let { l ->
                val lPos = index.position(l)
                val lScreen = index.activityOf(l)?.screens?.firstOrNull { it.id == l }
                if (lPos == null || lScreen !is ListeningScreen || lPos >= pos || lPos.activity != pos.activity) {
                    err(w, "écoute inconnue, pas encore entendue ou d'une autre activité : $l")
                }
            }
        }

        /** L'élément existe et a été présenté avant [pos]. */
        fun presented(w: String, itemId: String, pos: Position): Item? {
            val item = course.item(itemId)
            if (item == null) {
                err(w, "élément inconnu : $itemId")
                return null
            }
            if (!index.presentedBefore(itemId, pos)) err(w, "élément pas encore présenté : $itemId")
            return item
        }

        fun checkTip(w: String, screen: TipScreen, pos: Position) {
            fr("$w.title", screen.title, vocalized = false)
            if (screen.blocks.isEmpty()) err(w, "astuce sans contenu")
            screen.blocks.forEachIndexed { i, b ->
                val bw = "$w.blocks[$i]"
                when (b) {
                    is ParagraphBlock -> fr(bw, b.text, vocalized = false)
                    is NoteBlock -> fr(bw, b.text, vocalized = false)
                    is CompareBlock -> {
                        b.title?.let { fr("$bw.title", it, vocalized = false) }
                        if (b.rows.size !in 1..6) err(bw, "il faut 1 à 6 lignes")
                        b.rows.forEachIndexed { r, row ->
                            ar("$bw.rows[$r].from.ar", row.from.ar)
                            fr("$bw.rows[$r].from.fr", row.from.fr, vocalized = false)
                            ar("$bw.rows[$r].to.ar", row.to.ar)
                            fr("$bw.rows[$r].to.fr", row.to.fr, vocalized = false)
                            row.label?.let { fr("$bw.rows[$r].label", it, vocalized = false) }
                        }
                    }
                    is BreakdownBlock -> {
                        ar("$bw.ar", b.ar)
                        fr("$bw.fr", b.fr, vocalized = false)
                        if (b.parts.size !in 2..6) err(bw, "il faut 2 à 6 morceaux")
                        b.parts.forEachIndexed { k, part ->
                            ar("$bw.parts[$k].ar", part.ar, vocalized = false)
                            fr("$bw.parts[$k].fr", part.fr, vocalized = false)
                        }
                        // Les morceaux, mis bout à bout, doivent redonner exactement le mot ou la phrase.
                        if (b.parts.joinToString("") { letters(it.ar) } != letters(b.ar)) {
                            err(bw, "les morceaux ne redonnent pas « ${b.ar} »")
                        }
                    }
                    is GalleryBlock -> {
                        b.title?.let { fr("$bw.title", it, vocalized = false) }
                        if (b.items.size !in 2..9) err(bw, "il faut 2 à 9 éléments")
                        duplicates(b.items).forEach { err(bw, "élément en double : $it") }
                        b.items.forEach { presented(bw, it, pos) }
                    }
                    is IllustrationBlock -> if (b.image !in Icons.ILLUSTRATIONS) err(bw, "illustration inconnue : ${b.image}")
                    is ExampleBlock -> {
                        ar("$bw.ar", b.ar)
                        fr("$bw.fr", b.fr, vocalized = false)
                    }
                    is ResumeBlock -> {
                        if ('{' in b.ar || '}' in b.ar) err(bw, "résumé arabe : arabe seul, sans balise")
                        ar("$bw.ar", b.ar)
                        fr("$bw.fr", b.fr, vocalized = false)
                    }
                    is RappelBlock -> {
                        if ('{' in b.ar || '}' in b.ar) err(bw, "rappel arabe : arabe seul, sans balise")
                        ar("$bw.ar", b.ar)
                        fr("$bw.fr", b.fr, vocalized = false)
                        val level = course.chapter(course.activities[pos.activity].chapterId)?.file?.immersion ?: 0
                        if (level < Immersion.RULES_IN_ARABIC_FROM) {
                            err(bw, "bloc rappel réservé aux chapitres du palier ${Immersion.RULES_IN_ARABIC_FROM} et plus (ici : $level)")
                        }
                    }
                    is TableBlock -> {
                        if (b.header.isEmpty() || b.rows.isEmpty()) err(bw, "tableau vide")
                        b.header.forEach { fr("$bw.header", it, vocalized = false) }
                        b.rows.forEach { row ->
                            if (row.size != b.header.size) err(bw, "ligne de ${row.size} cellules au lieu de ${b.header.size}")
                            row.forEach { fr("$bw.rows", it, vocalized = false) }
                        }
                    }
                }
            }
        }

        fun checkMcq(w: String, screen: McqScreen, pos: Position) {
            val target = presented(w, screen.item, pos) ?: return
            if (screen.mode == McqMode.ICON_AR && target.icon == null) err(w, "mode icon-ar sur un élément sans icône")
            val explicit = screen.distractors
            if (explicit != null) {
                if (explicit.size !in 2..3) err(w, "il faut 2 ou 3 distracteurs")
                val shown = mutableListOf(target)
                for (d in explicit) {
                    val item = presented(w, d, pos) ?: continue
                    if (shown.any { it.id == item.id || it.fr == item.fr || letters(it.ar) == letters(item.ar) }) {
                        err(w, "distracteur en double ou équivalent à la réponse : $d")
                    }
                    // En traduction, هٰذَا et ذٰلِكَ se rendent souvent tous deux par « c'est » : un choix qui ne
                    // diffère de la réponse que par le démonstratif pourrait aussi être juste.
                    val translating = screen.mode == McqMode.AR_FR || screen.mode == McqMode.FR_AR
                    if (translating && ArabicScript.distractorKey(target.ar) == ArabicScript.distractorKey(item.ar)) {
                        err(w, "distracteur qui ne diffère de la réponse que par le démonstratif : $d")
                    }
                    shown += item
                }
            } else if (index.distractorTiers(target, screen.id).sumOf { it.size } < 2) {
                err(w, "moins de 2 candidats pour les distracteurs automatiques")
            }
        }

        /** Deux synonymes côte à côte : l'élève qui les échange n'a pas tort, l'app lui dirait pourtant que c'est faux. */
        fun checkSynonyms(w: String, items: List<Item>) {
            for ((i, a) in items.withIndex()) for (b in items.drop(i + 1)) {
                if (course.meanings.synonymous(a, b)) err(w, "deux mots de même sens dans la même association : ${a.ar}, ${b.ar}")
            }
        }

        fun checkMatch(w: String, screen: MatchScreen, pos: Position) {
            if (screen.items.size !in 3..5) err(w, "il faut 3 à 5 éléments")
            duplicates(screen.items).forEach { err(w, "élément en double : $it") }
            val items = screen.items.mapNotNull { presented(w, it, pos) }
            if (items.map { letters(it.ar) }.toSet().size != items.size) err(w, "deux textes arabes identiques")
            if (items.map { it.fr }.toSet().size != items.size) err(w, "deux traductions identiques")
            if (screen.mode != MatchMode.SING_PLUR) checkSynonyms(w, items)
            if (screen.mode == MatchMode.SING_PLUR) {
                if (items.any { it.plural == null }) {
                    err(w, "sing-plur avec un élément sans pluriel")
                } else {
                    val all = items.map { letters(it.ar) } + items.map { letters(it.plural!!) }
                    if (all.toSet().size != all.size) err(w, "singuliers et pluriels pas tous différents")
                }
            }
        }

        fun checkFillGap(w: String, screen: FillGapScreen) {
            fr("$w.fr", screen.fr)
            val placeholders = PLACEHOLDER.findAll(screen.sentence).map { it.groupValues[1].toInt() }.toList()
            if (screen.gaps.isEmpty() || placeholders.sorted() != screen.gaps.indices.toList()) {
                err(w, "trous {n} incohérents avec gaps")
            }
            ar("$w.sentence", PLACEHOLDER.replace(screen.sentence, "بِ"), vocalized = false)
            screen.options.forEach { ar("$w.options", it) }
            if (screen.options.map { ArabicScript.withoutHarakat(it) }.toSet().size != screen.options.size) {
                err(w, "options identiques (au moins sans harakat)")
            }
            if (screen.options.size <= screen.gaps.size) err(w, "pas assez d'options : aucun choix possible")
            screen.gaps.forEachIndexed { i, g ->
                if (g.answers.isEmpty()) err(w, "trou $i sans réponse")
                g.answers.filterNot { it in screen.options }.forEach { err(w, "réponse absente des options : $it") }
            }
            if (screen.gaps.all { it.answers.isNotEmpty() }) ar("$w.phrase complète", Audio.fillGapSentence(screen))
        }

        fun checkOrder(w: String, screen: OrderScreen) {
            fr("$w.fr", screen.fr)
            if (screen.answers.isEmpty()) {
                err(w, "answers vide")
                return
            }
            val base = screen.answers.first()
            if (base.size < 2) err(w, "il faut au moins 2 étiquettes")
            val baseCounts = base.groupingBy { it }.eachCount()
            // Une réponse peut laisser une étiquette de côté : « elles sont sorties », avec ou sans هُنَّ devant le verbe.
            for (answer in screen.answers) {
                val counts = answer.groupingBy { it }.eachCount()
                if (counts.any { (token, n) -> n > (baseCounts[token] ?: 0) }) err(w, "une réponse emploie une étiquette absente de la première")
                if (answer.size < 2) err(w, "une réponse d'une seule étiquette")
            }
            duplicates(screen.answers.map { it.joinToString("|") }).forEach { err(w, "réponse en double") }
            val distractors = screen.distractors.orEmpty()
            for (token in base.toSet() + distractors) {
                ar("$w.étiquette", token)
                if (' ' in token) err(w, "étiquette avec espace : « $token »")
            }
            distractors.filter { it in base }.forEach { err(w, "distracteur identique à une étiquette : $it") }
            val tokens = base.toSet() + distractors
            if (tokens.map { ArabicScript.withoutHarakat(it) }.toSet().size != tokens.size) {
                err(w, "étiquettes qui ne diffèrent que par les harakat")
            }
            screen.punctuation?.let { if (it !in setOf(".", "؟", "!")) err(w, "ponctuation finale inattendue : $it") }
        }

        fun checkTyping(w: String, screen: TypingScreen, pos: Position) {
            if ((screen.item == null) == (screen.answers == null)) err(w, "il faut item OU answers")
            if ((screen.question != null) != (screen.ask == TypingAsk.QUESTION)) {
                err(w, "question présent si et seulement si ask vaut question")
            }
            screen.question?.let { ar("$w.question", it) }
            screen.item?.let {
                presented(w, it, pos)
                if (screen.fr != null) err(w, "fr inutile avec item")
            }
            screen.answers?.let { answers ->
                if (answers.isEmpty()) err(w, "answers vide")
                if (screen.fr == null) err(w, "fr obligatoire avec answers") else fr("$w.fr", screen.fr)
                answers.forEach { ar("$w.answers", it, playable = screen.ask != TypingAsk.GAP) }
                // Voyelles obligatoires : deux réponses peuvent ne différer que par leurs harakat.
                val keys = answers.map { if (screen.harakat) AnswerMatcher.prepare(it) else letters(it) }
                if (keys.toSet().size != answers.size) err(w, "réponses en double")
                if (screen.harakat && answers.any { a -> a.none { ArabicScript.isHarakah(it) } }) {
                    err(w, "voyelles obligatoires : une réponse sans harakat")
                }
            }
            if ((screen.sentence != null) != (screen.ask == TypingAsk.GAP)) {
                err(w, "sentence présent si et seulement si ask vaut gap")
            }
            screen.sentence?.let { sentence ->
                if (screen.item != null) err(w, "item impossible avec ask gap")
                if (Regex("""\{(\d+)\}""").findAll(sentence).map { it.value }.toList() != listOf("{0}")) {
                    err(w, "sentence doit contenir un seul trou {0}")
                }
                screen.answers?.forEach { a ->
                    if (a.none { ArabicScript.isLetter(it) }) err(w, "le trou doit contenir au moins une lettre : « $a »")
                    ar("$w.sentence", screen.filled(a), playable = a == screen.answers.first())
                }
            }
            screen.hint?.let { fr("$w.hint", it) }
        }

        fun checkFillTable(w: String, screen: FillTableScreen) {
            if (screen.columns.size !in 2..MAX_TABLE_COLUMNS) err(w, "il faut 2 à $MAX_TABLE_COLUMNS colonnes")
            screen.columns.forEachIndexed { i, c -> ar("$w.columns[$i]", c, playable = false) }
            if (screen.rows.size !in 1..MAX_TABLE_ROWS) err(w, "il faut 1 à $MAX_TABLE_ROWS lignes")
            if (screen.writableCount > MAX_TABLE_WRITABLE) err(w, "au plus $MAX_TABLE_WRITABLE cases à écrire")
            screen.rows.forEachIndexed { r, row ->
                val rw = "$w.rows[$r]"
                if (row.cells.size != screen.columns.size) err(rw, "il faut une case par colonne")
                if (row.cells.none { it.given != null }) err(rw, "au moins une case donnée par ligne")
                if (row.cells.none { it.answers != null }) err(rw, "au moins une case à écrire par ligne")
                row.cells.forEachIndexed { c, cell ->
                    val cw = "$rw.cells[$c]"
                    if ((cell.given == null) == (cell.answers == null)) err(cw, "il faut given OU answers")
                    cell.given?.let { ar(cw, it) }
                    cell.answers?.let { answers ->
                        if (answers.isEmpty()) err(cw, "answers vide")
                        answers.forEachIndexed { k, a ->
                            ar(cw, a, playable = k == 0)
                            if (a.none { ArabicScript.isLetter(it) }) err(cw, "la réponse doit contenir au moins une lettre : « $a »")
                        }
                        // Voyelles obligatoires : deux réponses peuvent ne différer que par leurs harakat.
                        val keys = answers.map { if (screen.harakat) AnswerMatcher.prepare(it) else letters(it) }
                        if (keys.toSet().size != answers.size) err(cw, "réponses en double")
                        if (screen.harakat && answers.any { a -> a.none { ArabicScript.isHarakah(it) } }) {
                            err(cw, "voyelles obligatoires : une réponse sans harakat")
                        }
                    }
                }
                row.fr?.let { fr("$rw.fr", it) }
            }
            screen.hint?.let { fr("$w.hint", it) }
        }

        fun checkAnalysis(w: String, screen: AnalysisScreen) {
            if (screen.words.size !in 1..MAX_ANALYSIS_WORDS) err(w, "il faut 1 à $MAX_ANALYSIS_WORDS mots")
            screen.words.forEachIndexed { i, word ->
                ar("$w.words[$i]", word, playable = false)
                if (word.none { ArabicScript.isLetter(it) } || word.any { it == ' ' }) err("$w.words[$i]", "un mot (sans espace) est attendu : « $word »")
            }
            ar("$w.sentence", screen.sentence)
            fr("$w.fr", screen.fr)
            if (screen.targets.size !in 1..MAX_ANALYSIS_TARGETS) err(w, "il faut 1 à $MAX_ANALYSIS_TARGETS mots à analyser")
            if (screen.stepCount > MAX_ANALYSIS_STEPS) err(w, "au plus $MAX_ANALYSIS_STEPS étapes en tout")
            val wordIndexes = screen.targets.map { it.word }
            if (wordIndexes.any { it !in screen.words.indices }) err(w, "word hors bornes")
            if (wordIndexes.zipWithNext().any { (a, b) -> a >= b }) err(w, "les mots à analyser sont dans l'ordre de la phrase, chacun une fois")
            screen.targets.forEachIndexed { t, target ->
                val tw = "$w.targets[$t]"
                fr("$tw.fr", target.fr)
                if (target.steps.size !in 2..MAX_ANALYSIS_STEPS_PER_TARGET) err(tw, "il faut 2 à $MAX_ANALYSIS_STEPS_PER_TARGET étapes par mot")
                target.steps.forEachIndexed { s, step ->
                    val sw = "$tw.steps[$s]"
                    checkAnalysisChip("$sw.ask", step.ask)
                    step.lead?.let { ar("$sw.lead", it, playable = false) }
                    if (step.choices.size !in 2..MAX_ANALYSIS_CHOICES) err(sw, "il faut 2 à $MAX_ANALYSIS_CHOICES pastilles")
                    step.choices.forEachIndexed { c, chip -> checkAnalysisChip("$sw.choices[$c]", chip) }
                    if (step.choices.map { AnswerMatcher.prepare(it.ar) }.toSet().size != step.choices.size) err(sw, "pastilles en double (harakat compris)")
                    if (step.choices.map { letters(it.ar) }.toSet().size != step.choices.size) {
                        warn(sw, "deux pastilles ne diffèrent que par leurs voyelles")
                    }
                    val withFr = step.choices.count { it.fr != null }
                    if (withFr != 0 && withFr != step.choices.size) err(sw, "le français est donné à toutes les pastilles de l'étape ou à aucune")
                    if (step.answer !in step.choices.indices) err(sw, "answer hors bornes")
                }
            }
            screen.targets.forEachIndexed { t, target ->
                // La formule n'existe que si les réponses et le mot sont bien désignés (sinon les erreurs ci-dessus suffisent).
                if (target.word in screen.words.indices && target.steps.all { it.answer in it.choices.indices }) {
                    ar("$w.targets[$t].formula", screen.formula(target), vocalized = true)
                }
            }
        }

        fun checkAnalysisChip(where: String, chip: AnalysisChip) {
            ar(where, chip.ar, playable = false)
            if (chip.ar.none { ArabicScript.isLetter(it) }) err(where, "la pastille doit contenir au moins une lettre : « ${chip.ar} »")
            chip.fr?.let { fr("$where.fr", it) }
        }

        fun checkQuestion(w: String, screen: QuestionScreen, type: ActivityType) {
            if (screen.listen) err(w, "listen est réservé à l'entraînement de conjugaison")
            val graded = type.isGraded
            txt("$w.prompt", screen.prompt, graded)
            checkHint(w, screen.prompt, screen.hint)
            val keys = screen.choices.mapIndexed { i, c -> txt("$w.choices[$i]", c, graded) }
            if (screen.choices.size !in 2..(if (graded) MAX_GRADED_CHOICES else 4)) {
                err(w, "il faut 2 à ${if (graded) MAX_GRADED_CHOICES else 4} choix")
            }
            if (keys.filterNotNull().toSet().size != keys.size) {
                err(w, if (graded) "choix en double" else "choix en double (au moins sans harakat)")
            }
            if (screen.answer !in screen.choices.indices) err(w, "answer hors bornes")
            checkPoints(w, screen.points, graded)
        }

        /** La traduction française d'un énoncé arabe : elle n'a de sens que si l'énoncé est en arabe. */
        fun checkHint(w: String, prompt: Txt, hint: String?) {
            if (hint == null) return
            if (prompt.ar == null) err(w, "hint seulement avec un énoncé arabe (prompt.ar)")
            fr("$w.hint", hint)
        }

        fun checkMulti(w: String, screen: MultiScreen, type: ActivityType) {
            val graded = type.isGraded
            txt("$w.prompt", screen.prompt, graded)
            checkHint(w, screen.prompt, screen.hint)
            val keys = screen.choices.mapIndexed { i, c -> txt("$w.choices[$i]", c, graded) }
            if (screen.choices.size !in 2..MAX_GRADED_CHOICES) err(w, "il faut 2 à $MAX_GRADED_CHOICES choix")
            if (keys.filterNotNull().toSet().size != keys.size) {
                err(w, if (graded) "choix en double" else "choix en double (au moins sans harakat)")
            }
            if (screen.answers.isEmpty()) err(w, "answers vide")
            if (screen.answers.toSet().size != screen.answers.size) err(w, "answers en double")
            if (screen.answers.any { it !in screen.choices.indices }) err(w, "answers hors bornes")
            checkPoints(w, screen.points, graded)
        }

        /** Les points ne servent que dans un quiz noté. */
        fun checkPoints(w: String, points: Int, graded: Boolean) {
            if (points !in 1..MAX_POINTS) err(w, "points hors de 1..$MAX_POINTS")
            if (!graded && points != 1) err(w, "points seulement dans un quiz noté (test ou exam)")
        }

        /**
         * Texte d'un choix (fr ou ar) ; renvoie une clé de comparaison. Dans un quiz noté ([strict]),
         * les voyelles sont toujours affichées : deux choix qui ne diffèrent que par elles sont permis.
         */
        fun txt(where: String, t: Txt, strict: Boolean = false): String? {
            if (listOfNotNull(t.fr, t.ar).size != 1) {
                err(where, "il faut exactement un champ fr ou ar")
                return null
            }
            return t.ar?.let {
                ar(where, it)
                "ar:" + (if (strict) ArabicScript.nfc(it) else letters(it))
            } ?: run {
                fr(where, t.fr!!)
                "fr:" + t.fr
            }
        }

        fun checkSort(w: String, screen: SortScreen, pos: Position) {
            if (screen.categories.size !in 2..3) err(w, "il faut 2 ou 3 catégories")
            val keys = screen.categories.mapIndexed { i, c -> txt("$w.categories[$i]", c) }
            if (keys.filterNotNull().toSet().size != keys.size) err(w, "catégories en double")
            if (screen.cards.size !in 3..8) err(w, "il faut 3 à 8 cartes")
            val cardKeys = screen.cards.mapIndexed { i, c ->
                val cw = "$w.cards[$i]"
                if (c.category !in screen.categories.indices) err(cw, "catégorie hors bornes")
                if (listOfNotNull(c.item, c.ar, c.fr).size != 1) {
                    err(cw, "il faut exactement un champ item, ar ou fr")
                    null
                } else {
                    c.item?.let { presented(cw, it, pos)?.let { item -> "ar:" + letters(item.ar) } }
                        ?: txt(cw, Txt(fr = c.fr, ar = c.ar))
                }
            }
            if (cardKeys.filterNotNull().toSet().size != cardKeys.size) err(w, "cartes en double")
            screen.categories.indices.filter { k -> screen.cards.none { it.category == k } }
                .forEach { err(w, "catégorie $it sans carte") }
        }

        fun checkSpot(w: String, screen: SpotScreen) {
            if (screen.labels != null) err(w, "labels est réservé à l'entraînement de conjugaison")
            fr("$w.instruction", screen.instruction)
            screen.fr?.let { fr("$w.fr", it) }
            if (screen.words.size !in 2..12) err(w, "il faut 2 à 12 mots")
            screen.words.forEach { if (' ' in it || it.isBlank()) err(w, "mot vide ou avec espace : « $it »") }
            ar("$w.words", Audio.spotSentence(screen))
            if (screen.answers.isEmpty()) err(w, "answers vide")
            duplicates(screen.answers.map { it.toString() }).forEach { err(w, "réponse en double : $it") }
            screen.answers.filterNot { it in screen.words.indices }.forEach { err(w, "réponse hors bornes : $it") }
            if (screen.answers.toSet().size >= screen.words.size) err(w, "tous les mots sont des réponses")
        }

        fun checkBuild(w: String, screen: BuildScreen, pos: Position) {
            if (screen.parts != null) err(w, "parts est réservé à l'entraînement de conjugaison")
            val item = presented(w, screen.item, pos) ?: return
            if (' ' in item.ar.trim()) err(w, "un seul mot à écrire, sans espace")
            val n = Audio.buildLetters(item.ar).length
            if (n !in 2..9) err(w, "il faut un mot de 2 à 9 lettres")
            if (screen.extra.size > 3) err(w, "3 lettres en plus au maximum")
            screen.extra.forEach { x ->
                if (x.length != 1 || !ArabicScript.isLetter(x[0])) err(w, "lettre en plus invalide : « $x »")
            }
        }

        fun checkMemory(w: String, screen: MemoryScreen, pos: Position) {
            if (screen.items.size !in 3..6) err(w, "il faut 3 à 6 éléments")
            duplicates(screen.items).forEach { err(w, "élément en double : $it") }
            val items = screen.items.mapNotNull { presented(w, it, pos) }
            if (items.map { letters(it.ar) }.toSet().size != items.size) err(w, "deux textes arabes identiques")
            if (items.map { it.fr }.toSet().size != items.size) err(w, "deux traductions identiques")
            checkSynonyms(w, items)
            if (screen.mode == MemoryMode.ICON_AR) {
                items.filter { it.icon == null }.forEach { err(w, "icon-ar avec un élément sans icône : ${it.id}") }
                if (items.mapNotNull { it.icon }.toSet().size != items.size) err(w, "deux icônes identiques")
            }
        }

        /** Deux personnages d'un même dialogue (ou d'une même écoute) n'ont jamais la même voix (décision du 15 décembre). */
        fun distinctVoices(w: String, speakers: Map<String, Speaker>) {
            speakers.values.groupBy { it.voice }.filterValues { it.size > 1 }.forEach { (voice, same) ->
                err(w, "deux personnages sur la même voix ($voice) : ${same.joinToString { it.name }} (tools/distribution_voix.py)")
            }
        }

        fun checkDialogue(w: String, screen: DialogueScreen) {
            fr("$w.title", screen.title)
            screen.intro?.let { fr("$w.intro", it) }
            if (screen.speakers.isEmpty()) err(w, "aucun locuteur")
            for ((key, sp) in screen.speakers) {
                if (sp.name.isBlank()) err(w, "locuteur $key sans nom")
                if (sp.voice !in course.file.voices) err(w, "voix inconnue : ${sp.voice}")
            }
            distinctVoices(w, screen.speakers)
            if (screen.lines.isEmpty()) err(w, "dialogue vide")
            screen.lines.forEachIndexed { i, line ->
                if (line.speaker !in screen.speakers) err("$w.lines[$i]", "locuteur inconnu : ${line.speaker}")
                ar("$w.lines[$i].ar", line.ar)
                fr("$w.lines[$i].fr", line.fr)
                checkGlosses("$w.lines[$i]", line)
            }
        }

        /** Les mots cliquables d'une réplique (docs/dialogues.md § 5). */
        fun checkGlosses(w: String, line: DialogueLine) {
            if (line.glosses.isEmpty()) return
            val words = line.words
            if (words.any { it.isEmpty() }) err(w, "espace double ou en bord de réplique : les mots cliquables seraient décalés")
            line.glosses.groupBy { it.w }.filterValues { it.size > 1 }.keys.forEach { err(w, "mot n° $it annoté deux fois") }
            line.glosses.forEach { g ->
                val gw = "$w.glosses[${g.w}]"
                val word = words.getOrNull(g.w)
                if (word == null) {
                    err(gw, "pas de mot n° ${g.w} (la réplique a ${words.size} mots)")
                } else if (GlossTag.spoken(word).isEmpty()) {
                    err(gw, "le mot n° ${g.w} n'est que de la ponctuation")
                }
                fr("$gw.fr", g.fr)
                GlossTag.problems(g.tags).forEach { err(gw, "analyse « ${g.tags} » : $it") }
                g.note?.let { fr("$gw.note", it) }
            }
        }

        fun checkListening(w: String, screen: ListeningScreen, activity: Activity) {
            if (activity.file.type != ActivityType.LISTENING) err(w, "écran listening hors d'une compréhension orale")
            fr("$w.title", screen.title)
            fr("$w.intro", screen.intro)
            if (screen.speakers.isEmpty()) err(w, "aucun locuteur")
            for ((key, sp) in screen.speakers) {
                if (sp.name.isBlank()) err(w, "locuteur $key sans nom")
                if (sp.voice !in course.file.voices) err(w, "voix inconnue : ${sp.voice}")
            }
            distinctVoices(w, screen.speakers)
            if (screen.lines.isEmpty()) err(w, "écoute vide")
            val used = screen.lines.map { it.speaker }.toSet()
            screen.speakers.keys.filterNot { it in used }.forEach { err(w, "locuteur $it qui ne parle pas") }
            screen.lines.forEachIndexed { i, line ->
                if (line.speaker !in screen.speakers) err("$w.lines[$i]", "locuteur inconnu : ${line.speaker}")
                ar("$w.lines[$i].ar", line.ar)
                fr("$w.lines[$i].fr", line.fr)
            }
        }

        fun checkTranscript(w: String, screen: TranscriptScreen, activity: Activity) {
            if (activity.file.type != ActivityType.LISTENING) err(w, "transcription hors d'une compréhension orale")
            if (activity.screens.none { it.id == screen.listening && it is ListeningScreen }) {
                err(w, "écoute inconnue dans cette activité : ${screen.listening}")
            }
            if (screen.glossary.size > Listening.MAX_GLOSSARY) err(w, "plus de ${Listening.MAX_GLOSSARY} mots nouveaux")
            duplicates(screen.glossary.map { letters(it.ar) }).forEach { err(w, "mot nouveau en double : $it") }
            screen.glossary.forEachIndexed { i, g ->
                ar("$w.glossary[$i].ar", g.ar)
                fr("$w.glossary[$i].fr", g.fr)
            }
        }

        // ---------- contrôles globaux ----------

        /**
         * Pas de هٰذَا / ذٰلِكَ directement devant un nom marqué féminin, ni de هٰذِهِ directement devant
         * un nom marqué masculin ; de même تِلْكَ (féminin de ذٰلِكَ) devant un masculin, et ذٰلِكَ ou ذَاكَ devant un féminin.
         */
        fun checkDemonstratives() {
            fun bare(s: String) = ArabicScript.lettersOnly(s)
            // Deux mots de genres différents peuvent s'écrire pareil sans harakat (رَجُلٌ « un homme », رِجْلٌ « une jambe ») :
            // on ne contrôle que les formes dont tous les éléments ont le même genre.
            val gendersByForm = course.itemsById.values.filter { it.gender != null }.groupBy({ bare(it.ar) }, { it.gender })
            val feminine = gendersByForm.filterValues { g -> g.all { it == Gender.FEMININE } }.keys
            val masculine = gendersByForm.filterValues { g -> g.all { it == Gender.MASCULINE } }.keys
            val masculineDemonstratives = setOf("هذا", "ذلك", "ذاك", "اهذا", "اذلك", "اذاك", "أهذا", "أذلك", "أذاك", "وهذا", "وذلك", "وذاك")
            val feminineDemonstratives = setOf("هذه", "اهذه", "أهذه", "وهذه", "تلك", "اتلك", "أتلك", "وتلك")
            for ((where, text) in arabicTexts) {
                val words = ArabicScript.nfc(text).split(' ').map { bare(it) }
                for ((a, b) in words.zipWithNext()) {
                    if (a in masculineDemonstratives && (b in feminine || (b.startsWith("ال") && b.drop(2) in feminine))) {
                        err(where, "démonstratif masculin devant un nom féminin : « $text »")
                    }
                    if (a in feminineDemonstratives && (b in masculine || (b.startsWith("ال") && b.drop(2) in masculine))) {
                        err(where, "démonstratif féminin devant un nom masculin : « $text »")
                    }
                }
            }
        }

        fun checkAudio() {
            // Seuls les audios de l'« option A » sont enregistrés ; un audio manquant n'est pas une erreur (la voix du
            // téléphone le remplace), mais il est signalé pour qu'on lance tools/generate_audio.py.
            val needs = Audio.recorded(course)
            audioNeeds = needs.size
            if (audioExists == null) {
                warn("audio", "aucun audio généré pour l'instant (${needs.size} attendus)")
                return
            }
            val missing = needs.map { Audio.path(course, it) }.filterNot { path -> Audio.variants(path).any { audioExists.invoke(it) } }
            if (missing.isNotEmpty()) {
                warn("audio", "${missing.size} audio(s) manquant(s), lus par la voix du téléphone (tools/generate_audio.py), ex. ${missing.take(3)}")
            }
        }

        private fun letters(s: String) = ArabicScript.lettersOnly(s)
    }

    private companion object {
        /** Nombre maximal de choix d'une question de quiz noté (« coche tous les noms… »). */
        const val MAX_GRADED_CHOICES = 12

        /** Tableau à remplir : bornes (largeur d'un téléphone, durée d'un écran). */
        const val MAX_TABLE_COLUMNS = 4
        const val MAX_TABLE_ROWS = 4
        const val MAX_TABLE_WRITABLE = 12
        const val MAX_POINTS = 20
        /** Longueur maximale du résumé d'un chapitre (une phrase). */
        const val MAX_SUMMARY = 120

        /** Analyse d'une phrase : bornes (largeur d'un téléphone, durée d'un écran). */
        const val MAX_ANALYSIS_WORDS = 8
        const val MAX_ANALYSIS_TARGETS = 4
        const val MAX_ANALYSIS_STEPS_PER_TARGET = 5
        const val MAX_ANALYSIS_STEPS = 12
        const val MAX_ANALYSIS_CHOICES = 5
        val CODE = Regex("[a-z0-9-]+")
        val ITEM_ID = Regex("[wp]:[a-z0-9-]+")
        val RATE = Regex("[+-]\\d{1,3}%")
        val MANUAL_AUDIO = Regex("audio/manual/[a-z0-9-]+\\.mp3")
        val PLACEHOLDER = Regex("\\{(\\d+)\\}")

        fun duplicates(list: List<String>): Set<String> =
            list.groupingBy { it }.eachCount().filterValues { it > 1 }.keys

        fun typeName(screen: Screen): String = when (screen) {
            is PresentScreen -> "present"
            is TipScreen -> "tip"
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
            is DialogueScreen -> "dialogue"
            is ListeningScreen -> "listening"
            is TranscriptScreen -> "transcript"
            is SortScreen -> "sort"
            is SpotScreen -> "spot"
            is BuildScreen -> "build"
            is MemoryScreen -> "memory"
        }
    }
}
