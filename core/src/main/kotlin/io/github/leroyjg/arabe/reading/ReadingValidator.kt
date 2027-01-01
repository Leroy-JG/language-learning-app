package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.Icons

/**
 * Contrôle du cours « L'alphabet arabe » : ids uniques, renvois justes, sons et dessins présents, et surtout rien à lire qui n'ait déjà
 * été appris. [hasAudio] : ce son est-il dans l'app (chemin d'un fichier) ? [wordAudio] : ce mot est-il enregistré ?
 */
class ReadingValidator(private val course: ReadingCourse, private val hasAudio: (String) -> Boolean, private val wordAudio: (String) -> Boolean) {
    private val issues = mutableListOf<ContentIssue>()
    private val known = mutableSetOf<String>()

    private fun issue(where: String, message: String) {
        issues += ContentIssue("lire/$where", message)
    }

    fun validate(): List<ContentIssue> {
        unique("lettres.json", course.letters.map { it.id } + course.signs.map { it.id })
        course.letters.forEach(::letter)
        course.signs.forEach(::sign)
        if (course.alphabet.map { it.rank } != (1..ReadingCourse.LETTERS_IN_ALPHABET).toList()) issue("lettres.json", "il faut les 28 lettres, chacune à sa place")
        course.sounds.forEach { (key, names) ->
            if (names.isEmpty()) issue("sons.json", "$key : aucun son")
            names.filterNot { hasAudio(ReadingSounds.path(it)) }.forEach { issue("sons.json", "$key : le son $it manque") }
        }
        unique("chapitres", course.chapters.map { it.id } + course.lessons.map { it.id })
        unique("écrans", course.lessons.flatMap { l -> l.screens.map { it.id } + l.round?.questions.orEmpty().map { it.id } })
        course.chapters.forEachIndexed { i, c -> if (c.number != i + 1) issue(c.id, "numéro ${c.number}, attendu ${i + 1}") }
        val taught = course.lessons.flatMap { it.introduces }
        unique("introduces", taught)
        (course.letters.map { it.id } + course.signs.map { it.id } - taught.toSet()).forEach { issue("chapitres", "$it n'est montré dans aucune leçon") }
        val unlocked = course.lessons.flatMap { it.cards }
        unique("cartes", unlocked)
        (course.deck.cards.keys - unlocked.toSet()).forEach { issue("cartes", "$it n'entre dans Réviser à la fin d'aucune leçon") }
        course.lessons.forEach(::lesson)
        return issues
    }

    private fun unique(where: String, ids: List<String>) =
        ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach { issue(where, "id en double : $it") }

    private fun letter(l: Letter) {
        val where = "lettres.json ${l.id}"
        if (l.forms.isEmpty()) issue(where, "aucune forme")
        if (l.syllables.isEmpty()) issue(where, "aucune syllabe")
        unique(where, l.forms.map { it.id })
        if (l.mouth != null && l.mouth !in course.mouth.letters) issue(where, "schéma inconnu : ${l.mouth}")
        if ((l.mouth == null) != (l.gesture == null)) issue(where, "un schéma va avec un geste")
        if ((l.rank == null) != (l.id in ReadingCourse.EXTRA_LETTERS) || (l.rank == null) != (l.aside != null)) issue(where, "sa place dans l'alphabet, ou ce qu'elle est")
        l.aside?.let { text(where, it) }
        phonetic(where, l.ipa)
        for (f in l.forms) {
            if (course.shapes[f.trace]?.strokes.isNullOrEmpty()) issue(where, "tracé inconnu : ${f.trace}")
            f.sound?.let { sound(where, it) }
            if (f.word != null) {
                if ("${f.word}#${l.id}.${f.id}" !in course.words) issue(where, "mot sans dessin : ${f.word}")
                if (!wordAudio(f.word)) issue(where, "mot sans son : ${f.word}")
            }
        }
        sound(where, l.nameSound)
        (l.syllables + listOfNotNull(l.vowel)).forEach {
            sound(where, it)
            // « na » pour `ا` : l'élève prendrait le « n » pour le son de la lettre.
            if ((ReadingScript.needs(it).filter { id -> course.letter(id) != null } - l.id - if (l.id == "lamalif") setOf("lam", "alif") else emptySet()).isNotEmpty()) issue(where, "$it fait entendre une autre lettre")
        }
        l.words.forEach { w ->
            if (!wordAudio(w)) issue(where, "mot sans son : $w")
            if (firstSound(w) != l.id) issue(where, "$w ne commence pas par ${l.ar}")
        }
        (l.near + l.look).filter { course.letter(it) == null || it == l.id }.forEach { issue(where, "lettre voisine inconnue : $it") }
    }

    private fun firstSound(word: String): String? = ReadingScript.needs(ArabicScript.nfc(word).take(1)).firstOrNull().let { if (it == "liaison") "hamza" else it }

    private fun sign(s: Sign) {
        val where = "lettres.json ${s.id}"
        if (s.samples.size < MIN_SAMPLES) issue(where, "il faut au moins $MIN_SAMPLES exemples")
        if (listOf(s.arabicName == null, s.arabicIpa == null, s.script == null, s.nameSounds.isEmpty()).toSet().size > 1) issue(where, "un nom arabe va avec sa phonétique, son écriture et son son")
        s.nameSounds.forEach { sound(where, it) }
        listOfNotNull(s.ipa, s.arabicIpa).forEach { phonetic(where, it) }
        unique(where, s.samples.map { it.ar })
        s.samples.forEach { sample ->
            sound(where, sample.ar)
            if (s.id !in ReadingScript.needs(sample.ar)) issue(where, "${sample.ar} ne contient pas ce signe")
            if (s.ear && sample.others.size < 2) issue(where, "${sample.ar} : il faut deux autres écritures")
            if (sample.ar in sample.others) issue(where, "${sample.ar} est aussi parmi les autres écritures")
            unique(where, sample.others)
        }
    }

    /** [ar] a-t-il un son dans l'app ? */
    private fun sound(where: String, ar: String) {
        if (ar !in course.sounds && !wordAudio(ar)) issue(where, "aucun son pour $ar")
    }

    private fun lesson(lesson: ReadingLesson) {
        known += lesson.introduces
        lesson.introduces.filter { course.letter(it) == null && course.sign(it) == null }.forEach { issue(lesson.id, "lettre ou signe inconnu : $it") }
        lesson.cards.forEach { key ->
            val card = course.deck.card(key)
            when {
                card == null -> issue(lesson.id, "carte inconnue : $key")
                card.family !in known -> issue(lesson.id, "carte trop tôt : $key")
            }
        }
        if ((lesson.kind == LessonKind.SPEED) != (lesson.round != null)) issue(lesson.id, "une manche a ses questions, et elle seule")
        if (lesson.round != null) {
            if (lesson.screens.isNotEmpty() || lesson.introduces.isNotEmpty() || lesson.cards.isNotEmpty()) issue(lesson.id, "une manche ne montre rien de nouveau")
            round(lesson.id, lesson.round)
            return
        }
        if (lesson.screens.size !in LESSON_SIZE) issue(lesson.id, "${lesson.screens.size} écrans")
        if (lesson.screens.none { it is ReadingExercise }) issue(lesson.id, "aucune question")
        lesson.screens.forEach { screen ->
            if (!screen.id.startsWith("${lesson.id}#")) issue(screen.id, "l'id doit commencer par ${lesson.id}#")
            screen(screen)
        }
    }

    /** Une manche : vingt questions, rien de nouveau à lire, et jamais deux réponses qu'on pourrait prendre l'une pour l'autre. */
    private fun round(where: String, round: SpeedRound) {
        if (round.questions.size != SpeedSession.QUESTIONS) issue(where, "${round.questions.size} questions")
        unique(where, round.questions.map { "${it.right.ar} ${it.right.sound}" })
        round.legend?.let { legend ->
            legend.text?.let { text(where, it) }
            legend.tiles.forEach {
                sound(where, it.sound)
                phonetic(where, it.ipa)
            }
        }
        round.questions.forEach { q ->
            if (!q.id.startsWith("$where#")) issue(q.id, "l'id doit commencer par $where#")
            val answers = listOf(q.right) + q.others
            if (answers.size < SpeedSession.CHOICES) issue(q.id, "${answers.size} réponses")
            if (q.right.sound == null || q.right.ar == null) issue(q.id, "la bonne réponse s'écrit et s'entend")
            q.right.sound?.let { sound(q.id, it) }
            answers.mapNotNull { it.ar }.forEach { readable(q.id, it) }
            if (round.game == SpeedGame.SOUND) {
                // Chaque case se lit, se fait entendre, et ne ressemble à aucune autre.
                answers.forEach { a ->
                    a.sound?.let { sound(q.id, it) } ?: issue(q.id, "une réponse sans son")
                    if (a.latin.isNullOrBlank() || a.ipa == null) issue(q.id, "une réponse sans lecture") else phonetic(q.id, a.ipa)
                }
                unique(q.id, answers.mapNotNull { it.latin })
                unique(q.id, answers.mapNotNull { it.ipa })
            } else {
                unique(q.id, answers.map { it.ar.orEmpty() })
            }
        }
    }

    /** L'élève doit pouvoir lire [ar] à ce point du parcours. */
    private fun readable(where: String, ar: String) {
        val missing = ReadingScript.needs(ar) - known
        if (missing.isNotEmpty()) issue(where, "$ar demande ce qu'on n'a pas encore vu : ${missing.joinToString()}")
    }

    private fun text(where: String, value: String) {
        if (Markup.parse(value).segments.isEmpty()) issue(where, "texte vide")
        if (ARABIC.containsMatchIn(Regex("\\{ar\\|[^}]*\\}").replace(value, ""))) issue(where, "arabe sans balise {ar|…} : $value")
    }

    /** Seulement les symboles que la police de la phonétique sait écrire. */
    private fun phonetic(where: String, value: String) {
        if (value.isBlank() || value.any { it !in IPA }) issue(where, "phonétique : $value")
    }

    /** Les mots que montre ce dessin sont-ils dessinés ? */
    private fun drawn(figure: FigureBlock): Boolean = when (figure.name) {
        "mot" -> figure.ar in course.words
        "suite" -> figure.ar.orEmpty().split(' ').let { w -> w.size == 3 && w.drop(1).all { "$it>${w[0]}" in course.words } }
        else -> true
    }

    /** Une lecture en lettres latines (« bâ ») a toujours sa phonétique. */
    private fun reading(where: String, label: String?, ipa: String?) {
        if (label != null && label.startsWith("«") && ipa == null) issue(where, "$label n'a pas de phonétique")
        ipa?.let { phonetic(where, it) }
    }

    private fun choices(where: String, choices: List<String>) {
        if (choices.size !in 2..4) issue(where, "${choices.size} choix")
        unique(where, choices)
    }

    private fun screen(s: ReadingScreen) {
        when (s) {
            is NoteScreen -> {
                text(s.id, s.title)
                if (s.blocks.isEmpty()) issue(s.id, "note vide")
                s.blocks.forEach { b ->
                    when (b) {
                        is TextBlock -> text(s.id, b.text)
                        is ShowBlock -> b.items.forEach { i ->
                            i.label?.let { text(s.id, it) }
                            reading(s.id, i.label, i.ipa)
                            i.sound?.let { sound(s.id, it) }
                        }
                        is FigureBlock -> if (b.name !in FIGURES || !drawn(b)) issue(s.id, "dessin inconnu : ${b.name} ${b.ar.orEmpty()}")
                    }
                }
            }
            is LetterScreen -> {
                if (course.letter(s.letter) == null) issue(s.id, "lettre inconnue : ${s.letter}")
                s.syllables.forEach { sound(s.id, it); readable(s.id, it) }
                s.text?.let { text(s.id, it) }
            }
            is MouthScreen -> {
                if (s.letters.size !in 1..2 || s.letters.any { it !in course.mouth.letters && course.letter(it) == null }) issue(s.id, "lettres du schéma : ${s.letters}")
                if (s.steps.size != s.letters.size) issue(s.id, "${s.steps.size} gestes pour ${s.letters.size} lettres")
                (listOf(s.title) + s.steps + listOfNotNull(s.tryIt)).forEach { text(s.id, it) }
                s.sounds.forEach { sound(s.id, it) }
            }
            is FormsScreen -> {
                val letter = course.letter(s.letter)
                if (letter == null) issue(s.id, "lettre inconnue : ${s.letter}")
                s.forms.filter { f -> letter?.forms?.none { it.id == f } != false }.forEach { issue(s.id, "forme inconnue : $it") }
                s.text?.let { text(s.id, it) }
            }
            is TraceScreen -> s.forms.forEach { if (course.shapes[it]?.strokes.isNullOrEmpty()) issue(s.id, "tracé inconnu : $it") }
            is WordScreen -> {
                readable(s.id, s.word)
                sound(s.id, s.word)
                val shape = course.words[s.word]
                // Trop long, un mot ne tient pas sous le doigt.
                if (shape == null) issue(s.id, "mot à écrire sans dessin : ${s.word}") else if (shape.frame[2] > 2200) issue(s.id, "${s.word} est trop long pour l'écrire au doigt")
                s.fr?.let { text(s.id, it) }
            }
            is WriteScreen -> {
                if (course.shapes[s.form]?.strokes.isNullOrEmpty() || course.letter(s.letter)?.forms?.none { it.trace == s.form } != false) issue(s.id, "forme inconnue : ${s.form}")
                if (s.times !in 2..5) issue(s.id, "${s.times} fois")
            }
            is ReadScreen -> {
                if (s.items.size !in 1..5) issue(s.id, "${s.items.size} choses à lire")
                s.items.forEach { i ->
                    readable(s.id, i.ar)
                    sound(s.id, i.sound ?: i.ar)
                    i.fr?.let { text(s.id, it) }
                    if (i.icon != null && i.icon !in Icons.NAMES) issue(s.id, "image inconnue : ${i.icon}")
                }
            }
            is FindScreen -> {
                text(s.id, s.ask)
                if (s.hits.isEmpty() || s.hits.any { it !in s.cells.indices } || s.hits.toSet().size != s.hits.size) issue(s.id, "cases à trouver : ${s.hits}")
                if (s.cells.size !in 6..16 || s.hits.size >= s.cells.size) issue(s.id, "${s.cells.size} cases")
                if (s.letter != null) {
                    if (course.letter(s.letter) == null || s.letter !in known) issue(s.id, "lettre pas encore vue : ${s.letter}")
                    if (ARABIC.containsMatchIn(s.ask)) issue(s.id, "la question montre la lettre à trouver")
                    // Toutes les cases qui la contiennent, et elles seules.
                    val holds = s.cells.indices.filter { s.letter in ReadingScript.needs(s.cells[it]) || (s.letter == "alif" && "ا" in s.cells[it]) }
                    if (holds != s.hits.sorted()) issue(s.id, "cases de ${s.letter} : $holds, écrites ${s.hits}")
                }
                val right = s.hits.mapNotNull { s.cells.getOrNull(it) }.toSet()
                s.cells.filterIndexed { i, c -> i !in s.hits && c in right }.forEach { issue(s.id, "$it est à la fois juste et faux") }
            }
            is ListenScreen -> {
                sound(s.id, s.sound)
                choices(s.id, s.choices)
                s.choices.forEach { readable(s.id, it) }
                s.explain?.let { text(s.id, it) }
            }
            is SeeScreen -> {
                readable(s.id, s.ar)
                choices(s.id, s.sounds)
                s.sounds.forEach { sound(s.id, it) }
                s.explain?.let { text(s.id, it) }
            }
            is SameScreen -> {
                listOf(s.first, s.second).forEach { sound(s.id, it); readable(s.id, it) }
                s.explain?.let { text(s.id, it) }
            }
            is BuildScreen -> {
                readable(s.id, s.word)
                sound(s.id, s.word)
                if (ArabicScript.nfc(s.parts.joinToString("")) != ArabicScript.nfc(s.word)) issue(s.id, "${s.parts} ne donne pas ${s.word}")
                if (s.parts.size + s.extra.size !in 2..8) issue(s.id, "${s.parts.size + s.extra.size} morceaux")
                s.fr?.let { text(s.id, it) }
            }
            is MatchScreen -> {
                text(s.id, s.ask)
                if (s.pairs.size !in 3..5) issue(s.id, "${s.pairs.size} paires")
                s.pairs.map { it.left }.filter { it.startsWith('\u25cc') && it !in course.words }.forEach { issue(s.id, "signe sans dessin : $it") }
                unique(s.id, s.pairs.map { it.left })
                unique(s.id, s.pairs.map { it.right })
                s.pairs.forEach {
                    reading(s.id, it.left, it.leftIpa)
                    reading(s.id, it.right, it.rightIpa)
                }
            }
            is AskScreen -> {
                text(s.id, s.ask)
                choices(s.id, s.choices)
                if (s.arabic) s.choices.forEach { readable(s.id, it) } else s.choices.forEach { text(s.id, it) }
                s.sound?.let { sound(s.id, it) }
                s.explain?.let { text(s.id, it) }
                if (s.ipa.isNotEmpty() && s.ipa.size != s.choices.size) issue(s.id, "${s.ipa.size} phonétiques pour ${s.choices.size} choix")
                s.choices.filter { it.startsWith("«") && it.endsWith("»") }.forEach { reading(s.id, it, s.ipaOf(it)) }
                if (s.letter != null && (course.letter(s.letter) == null || s.ar != null || s.letter !in known || ARABIC.containsMatchIn(s.ask))) issue(s.id, "${s.letter} ne s'entend pas sans se voir")
            }
            is OrderScreen -> {
                text(s.id, s.ask)
                if (s.items.size !in 3..8) issue(s.id, "${s.items.size} choses à ranger")
                unique(s.id, s.items)
            }
        }
    }

    companion object {
        private const val MIN_SAMPLES = 3
        private val LESSON_SIZE = 6..30
        private val ARABIC = Regex("[\u0621-\u0652\u0670]")

        /** Les symboles de `res/font/phonetique.ttf` (`tools/lire/police_phonetique.py`). */
        val IPA = "abdfhijklmnqrstuwxzðħɣʃʒʔʕθˤː ,".toSet()

        /** Dessins faits dans le code de l'app ([FigureBlock]). */
        val FIGURES = setOf("sens", "attache", "orpheline", "suite", "points", "alphabet", "mot")
    }
}
