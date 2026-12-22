package io.github.leroyjg.arabe.conjugation

import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.BuildScreen
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Exercise
import io.github.leroyjg.arabe.content.FillGapScreen
import io.github.leroyjg.arabe.content.FillTableScreen
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.content.ItemKind
import io.github.leroyjg.arabe.content.MatchMode
import io.github.leroyjg.arabe.content.MatchScreen
import io.github.leroyjg.arabe.content.MemoryMode
import io.github.leroyjg.arabe.content.MemoryScreen
import io.github.leroyjg.arabe.content.QuestionScreen
import io.github.leroyjg.arabe.content.SortCard
import io.github.leroyjg.arabe.content.SortScreen
import io.github.leroyjg.arabe.content.SpotScreen
import io.github.leroyjg.arabe.content.Statement
import io.github.leroyjg.arabe.content.TableCell
import io.github.leroyjg.arabe.content.TableRow
import io.github.leroyjg.arabe.content.TrueFalseScreen
import io.github.leroyjg.arabe.content.Txt
import io.github.leroyjg.arabe.content.TypingAsk
import io.github.leroyjg.arabe.content.TypingScreen
import io.github.leroyjg.arabe.content.isGraded
import kotlin.random.Random

/** Les exercices de conjugaison (docs/conjugaison.md § 4). */
enum class ConjugationType { WHO, LISTEN, TRUE_FALSE, SORT, CONJUGATE, MATCH, SENTENCE, PRESENT, BUILD, TYPING, TABLE, SPOT, MEMORY }

/**
 * Un exercice prêt à jouer. [cards] : pour chaque partie qui compte (une paire, une ligne ; « » pour l'écran entier), la
 * clé de la carte qu'elle fait réviser. [items] : les éléments fabriqués pour l'écran (formes conjuguées).
 */
data class ConjugationExercise(
    val type: ConjugationType,
    val screen: Exercise,
    val cards: Map<String, String>,
    val items: List<Item> = emptyList(),
    /** Le verbe de l'exercice (son élément), pour varier au fil de la séance. */
    val verb: String? = null,
)

/** Les textes français des exercices, fournis par l'app (`strings.xml`). Les formes arabes y sont en `{ar|…}`. */
interface ConjugationTexts {
    /** « tu (une femme) » */
    fun person(person: Person): String

    /** « Présent » */
    fun tense(tense: Tense): String

    /** « Présent, « tu (une femme) » » */
    fun cell(tense: Tense, person: Person): String

    /** La consigne d'un exercice ; [present] : l'exercice porte sur le présent du verbe. */
    fun instruction(type: ConjugationType, present: Boolean = false): String

    /** « {ar|تَكْتُبُ} : présent, « tu (un homme) » ou « elle ». » */
    fun whose(form: String, tense: Tense, persons: List<Person>): String

    /** « {ar|نَكْتُبُ} se dit avec « nous ». » */
    fun formStatement(form: String, person: Person): String

    /** « Le présent de {ar|جَلَسَ} est {ar|يَجْلِسُ}. » */
    fun presentStatement(past: String, present: String): String

    /** « Avec « nous », on dit {ar|نَكْتُبُ}. » */
    fun rightForm(person: Person, form: String): String

    /** « on dit aussi {ar|…} » */
    fun also(forms: List<String>): String
}

/** Une phrase déjà publiée dans une leçon, dont le verbe est le trou (exercice « La phrase du cours »). */
class ConjugationSentence(val activityId: String, val screen: FillGapScreen, val form: VerbForm)

/** Fabrique les exercices : une seule bonne réponse, jamais une forme juste parmi les mauvaises. */
class ConjugationExercises(
    course: Course,
    private val deck: ConjugationDeck,
    private val texts: ConjugationTexts,
    private val random: Random = Random.Default,
) {
    private val index = deck.index
    private val items: Map<String, Item> = deck.index.verbs.mapNotNull { course.item(it.item) }.associateBy { it.id }
    private val sentences: Map<ConjugationCard, List<ConjugationSentence>> by lazy {
        sentences(course, index).filter { deck.unlock.reached(it.activityId) }
            .groupBy { ConjugationCard.Ending(ConjugationDeck.familyOf(it.form.verb, it.form.tense), it.form.tense, it.form.person) }
    }

    private fun meaning(verb: VerbTable): String = items[verb.item]?.fr.orEmpty()
    private fun past(verb: VerbTable): String = verb.past[Person.HUWA.ordinal]

    /** Les personnes à qui cette forme convient aussi (même temps, tous verbes confondus) : jamais de mauvaises réponses. */
    private fun personsOf(form: String): Set<Person> = index.placesOf(form).mapTo(mutableSetOf()) { it.person }

    private fun explain(verb: VerbTable, tense: Tense, person: Person): String {
        val form = verb.form(tense, person).orEmpty()
        val persons = index.placesOf(form).filter { it.verb == verb && it.tense == tense }.map { it.person }.distinct().sorted()
        return listOfNotNull(
            texts.whose(form, tense, listOf(person) + (persons - person)),
            verb.variants(tense, person).takeIf { it.isNotEmpty() }?.let(texts::also),
        ).joinToString(" ")
    }

    /** Les personnes d'un temps, de la plus proche (formes qui se ressemblent) à la plus éloignée. */
    private fun confusions(verb: VerbTable, tense: Tense, person: Person): List<Person> {
        val form = bare(verb.form(tense, person).orEmpty())
        return deck.openPersons(verb, tense).filter { it != person }.shuffled(random).sortedBy { p ->
            val other = bare(verb.form(tense, p).orEmpty())
            form.length + other.length - 2 * (form.commonPrefixWith(other).length)
        }
    }

    /** Un exercice sur une seule carte ; null s'il n'est pas possible pour ce verbe (réponse ambiguë, pas assez de choix). */
    fun single(type: ConjugationType, card: ConjugationCard, id: String, only: VerbTable? = null, avoid: Set<String> = emptySet()): ConjugationExercise? {
        val parts = mapOf("" to card.key)
        when (card) {
            is ConjugationCard.Present -> {
                val verb = deck.verbOf(card) ?: return null
                val screen = when (type) {
                    ConjugationType.PRESENT -> present(verb, id)
                    ConjugationType.TRUE_FALSE -> presentTrueFalse(verb, id)
                    ConjugationType.TYPING -> typing(verb, Tense.PRESENT, Person.HUWA, id, strict = true)
                    else -> null
                }
                return screen?.let { ConjugationExercise(type, it, parts, verb = verb.item) }
            }
            is ConjugationCard.Ending -> {
                if (type == ConjugationType.SENTENCE) {
                    val found = sentences[card].orEmpty().filter { only == null || it.form.verb == only }.shuffled(random).firstOrNull() ?: return null
                    return ConjugationExercise(type, found.screen.copy(id = id), parts, verb = found.form.verb.item)
                }
                val verbs = if (only != null) deck.verbsFor(card).filter { it == only } else deck.verbsFor(card).shuffled(random).sortedBy { it.item in avoid }
                // Un verbe peut ne pas convenir (forme commune à trop de personnes) : on essaie les suivants.
                for (verb in verbs.take(TRIES)) {
                    val (screen, made) = when (type) {
                        ConjugationType.WHO -> who(verb, card.tense, card.person, id, listen = false) to emptyList()
                        ConjugationType.LISTEN -> who(verb, card.tense, card.person, id, listen = true) to emptyList()
                        ConjugationType.TRUE_FALSE -> trueFalse(verb, card.tense, card.person, id) to emptyList()
                        ConjugationType.CONJUGATE -> conjugate(verb, card.tense, card.person, id) to emptyList()
                        ConjugationType.TYPING -> typing(verb, card.tense, card.person, id, strict = false) to emptyList()
                        ConjugationType.BUILD -> build(verb, card.tense, card.person, id) ?: (null to emptyList())
                        else -> null to emptyList()
                    }
                    if (screen != null) return ConjugationExercise(type, screen, parts, made, verb.item)
                }
                return null
            }
        }
    }

    // ------------------------------------------------------------ niveau 1

    private fun who(verb: VerbTable, tense: Tense, person: Person, id: String, listen: Boolean): Exercise? {
        val form = verb.form(tense, person) ?: return null
        val right = personsOf(form)
        val others = confusions(verb, tense, person).filter { p ->
            // À l'oreille, une voix peut avaler la voyelle finale : les mauvaises réponses ont d'autres lettres.
            p !in right && (!listen || bare(verb.form(tense, p).orEmpty()) != bare(form))
        }.take(5).shuffled(random).take(3)
        if (others.size < 2) return null
        val choices = listOf(person) + others
        val type = if (listen) ConjugationType.LISTEN else ConjugationType.WHO
        return QuestionScreen(
            id = id,
            // Le sens va avec le verbe du dictionnaire (« il a écrit ») : jamais seul sous une autre forme, ni quand c'est elle.
            prompt = Txt(ar = form, fr = "{ar|${past(verb)}}\u00A0: ${meaning(verb)}".takeIf { !listen && !(tense == Tense.PAST && person == Person.HUWA) }),
            choices = choices.map { Txt(fr = texts.person(it)) },
            answer = 0,
            listen = listen,
            instruction = texts.instruction(type),
            explain = explain(verb, tense, person),
        )
    }

    private fun trueFalse(verb: VerbTable, tense: Tense, person: Person, id: String): Exercise? {
        val form = verb.form(tense, person) ?: return null
        val right = personsOf(form)
        val wrong = confusions(verb, tense, person).filter { it !in right }.take(4).randomOrNull(random)
        val truth = wrong == null || random.nextBoolean()
        return TrueFalseScreen(
            id = id,
            statement = Statement(fr = texts.formStatement(form, if (truth) person else wrong)),
            answer = truth,
            instruction = texts.instruction(ConjugationType.TRUE_FALSE),
            explain = explain(verb, tense, person),
        )
    }

    // ------------------------------------------------------------ niveau 2

    private fun conjugate(verb: VerbTable, tense: Tense, person: Person, id: String): Exercise? {
        val form = verb.form(tense, person) ?: return null
        val rights = rightKeys(verb, tense, person)
        val near = confusions(verb, tense, person).mapNotNull { verb.form(tense, it) }
        // Une même personne à un autre temps : au plus une des mauvaises réponses.
        val otherTense = Tense.entries.filter { it != tense && person in deck.openPersons(verb, it) }.mapNotNull { verb.form(it, person) }.shuffled(random)
        val seen = mutableSetOf<String>()
        fun fresh(f: String) = ConjugationIndex.key(f) !in rights && seen.add(ConjugationIndex.key(f))
        val far = otherTense.firstOrNull()?.takeIf(::fresh)
        val wrong = listOfNotNull(far) + near.filter(::fresh).take(5).shuffled(random).take(if (far == null) 3 else 2)
        if (wrong.size < 2) return null
        return QuestionScreen(
            id = id,
            prompt = prompt(verb, tense, person),
            choices = (listOf(form) + wrong).map { Txt(ar = it) },
            answer = 0,
            instruction = texts.instruction(ConjugationType.CONJUGATE),
            explain = explain(verb, tense, person),
        )
    }

    /** Le verbe au passé « il » et son sens, puis la forme demandée ; le passé « il » n'est pas montré quand c'est lui qu'on demande. */
    private fun prompt(verb: VerbTable, tense: Tense, person: Person): Txt {
        val fr = meaning(verb) + "\n" + texts.cell(tense, person)
        return if (tense == Tense.PAST && person == Person.HUWA) Txt(fr = fr) else Txt(ar = past(verb), fr = fr)
    }

    private fun present(verb: VerbTable, id: String): Exercise {
        val right = verb.present[Person.HUWA.ordinal]
        return QuestionScreen(
            id = id,
            prompt = Txt(ar = past(verb), fr = meaning(verb)),
            choices = (listOf(right) + verb.wrongPresents).map { Txt(ar = it) },
            answer = 0,
            instruction = texts.instruction(ConjugationType.PRESENT),
            explain = presentExplain(verb),
        )
    }

    private fun presentExplain(verb: VerbTable): String = listOfNotNull(
        texts.presentStatement(past(verb), verb.present[Person.HUWA.ordinal]),
        verb.variants(Tense.PRESENT, Person.HUWA).takeIf { it.isNotEmpty() }?.let(texts::also),
    ).joinToString(" ")

    private fun presentTrueFalse(verb: VerbTable, id: String): Exercise {
        val truth = random.nextBoolean()
        val shown = if (truth) verb.present[Person.HUWA.ordinal] else verb.wrongPresents.random(random)
        return TrueFalseScreen(
            id = id,
            statement = Statement(fr = texts.presentStatement(past(verb), shown)),
            answer = truth,
            instruction = texts.instruction(ConjugationType.TRUE_FALSE, present = true),
            explain = presentExplain(verb),
        )
    }

    // ------------------------------------------------------------ niveaux 2 et 3

    private fun build(verb: VerbTable, tense: Tense, person: Person, id: String): Pair<Exercise, List<Item>>? {
        val form = verb.form(tense, person) ?: return null
        val cut = ConjugationIndex.parts(form, tense, person)
        // سَكَنَّ, بِتُّ : la dernière lettre du verbe et la terminaison n'en font qu'une, on ne peut pas les séparer.
        if (isFused(cut.suffix)) return null
        val parts = listOf(cut.prefix, cut.stem, cut.suffix).filter { it.isNotEmpty() }
        if (parts.size < 2) return null
        val others = confusions(verb, tense, person).map { p -> ConjugationIndex.parts(verb.form(tense, p).orEmpty(), tense, p) }
        val known = parts.mapTo(mutableSetOf(), ConjugationIndex::key)
        fun fresh(list: List<String>, count: Int) = list.filter { it.isNotEmpty() && !isFused(it) && known.add(ConjugationIndex.key(it)) }.take(count)
        val extra = fresh(others.map { it.suffix }, 2) + fresh(others.map { it.prefix }, 1) + fresh(others.map { it.stem }.shuffled(random), 1)
        if (extra.isEmpty()) return null
        val rights = rightKeys(verb, tense, person)
        val tiles = parts + extra
        // Aucun autre assemblage ne doit donner une forme juste.
        val ambiguous = arrangements(tiles).any { it != form && ConjugationIndex.key(it) in rights }
        if (ambiguous) return null
        val item = Item(
            id = "$id:mot", kind = ItemKind.WORD, ar = form,
            fr = meaning(verb) + "\n" + texts.cell(tense, person), review = false,
        )
        val screen = BuildScreen(
            id = id, item = item.id, extra = extra, parts = parts,
            instruction = texts.instruction(ConjugationType.BUILD), explain = explain(verb, tense, person),
        )
        return screen to listOf(item)
    }

    private fun arrangements(tiles: List<String>): Sequence<String> = sequence {
        for (i in tiles.indices) {
            yield(tiles[i])
            for (j in tiles.indices) if (j != i) {
                yield(tiles[i] + tiles[j])
                for (k in tiles.indices) if (k != i && k != j) yield(tiles[i] + tiles[j] + tiles[k])
            }
        }
    }

    private fun typing(verb: VerbTable, tense: Tense, person: Person, id: String, strict: Boolean): Exercise? {
        val form = verb.form(tense, person) ?: return null
        val answers = listOf(form) + verb.variants(tense, person)
        val shown = if (tense == Tense.PAST && person == Person.HUWA) "" else "{ar|${past(verb)}}\u00A0: "
        return TypingScreen(
            id = id,
            ask = TypingAsk.FR,
            answers = answers,
            fr = shown + meaning(verb) + "\n" + texts.cell(tense, person),
            harakat = strict || needsVowels(verb, tense, person),
            instruction = texts.instruction(ConjugationType.TYPING, present = strict),
            explain = if (strict) presentExplain(verb) else explain(verb, tense, person),
        )
    }

    /** Sans voyelles, ce qu'on écrit vaudrait-il aussi une autre personne ou un autre temps (`كتبت`) ? */
    fun needsVowels(verb: VerbTable, tense: Tense, person: Person): Boolean {
        val rights = rightKeys(verb, tense, person)
        val letters = (listOfNotNull(verb.form(tense, person)) + verb.variants(tense, person)).mapTo(mutableSetOf(), ::bare)
        return Tense.entries.any { t ->
            Person.entries.any { p ->
                val f = verb.form(t, p)
                f != null && ConjugationIndex.key(f) !in rights && bare(f) in letters
            }
        }
    }

    // ------------------------------------------------------------ plusieurs cartes à la fois

    /**
     * Un exercice sur plusieurs personnes d'un même temps ([cards], de la même famille), complété par des personnes déjà
     * apprises qui ne comptent pas. Null s'il n'est pas possible.
     */
    fun group(type: ConjugationType, cards: List<ConjugationCard.Ending>, id: String, only: VerbTable? = null, avoid: Set<String> = emptySet()): ConjugationExercise? {
        val first = cards.firstOrNull() ?: return null
        val verbs = if (only != null) listOf(only) else deck.verbsFor(first).shuffled(random).sortedBy { it.item in avoid }
        for (verb in verbs.take(TRIES)) {
            val open = deck.openPersons(verb, first.tense)
            val wanted = cards.map { it.person }.filter { it in open }
            val made = when (type) {
                ConjugationType.MATCH -> match(verb, first, wanted, open, id)
                ConjugationType.TABLE -> table(verb, first, wanted, open, id)
                ConjugationType.SPOT -> spot(verb, first, wanted, open, id)
                else -> null
            }
            if (made != null) return made.copy(verb = verb.item)
        }
        return null
    }

    private fun cardKey(card: ConjugationCard.Ending, person: Person) = card.copy(person = person).key

    /** Au plus [count] personnes, celles demandées d'abord, dont chaque forme ne convient à aucune des autres. */
    private fun distinctPersons(verb: VerbTable, tense: Tense, wanted: List<Person>, open: List<Person>, count: Int): List<Person> {
        val out = mutableListOf<Person>()
        for (p in wanted + open.filter { it !in wanted }.shuffled(random)) {
            if (out.size == count) break
            val shared = personsOf(verb.form(tense, p).orEmpty())
            if (out.none { it in shared || p in personsOf(verb.form(tense, it).orEmpty()) }) out += p
        }
        return out
    }

    private fun pairs(verb: VerbTable, tense: Tense, persons: List<Person>, id: String): List<Item> = persons.map { p ->
        Item(id = "$id:${p.key}", kind = ItemKind.WORD, ar = verb.form(tense, p).orEmpty(), fr = texts.person(p), review = false)
    }

    private fun match(verb: VerbTable, card: ConjugationCard.Ending, wanted: List<Person>, open: List<Person>, id: String): ConjugationExercise? {
        val persons = distinctPersons(verb, card.tense, wanted, open, PAIRS)
        if (persons.size < PAIRS) return null
        val made = pairs(verb, card.tense, persons, id)
        val graded = persons.zip(made).filter { (p, _) -> p in wanted }.associate { (p, item) -> item.id to cardKey(card, p) }
        val screen = MatchScreen(id = id, mode = MatchMode.AR_FR, items = made.map { it.id }, instruction = texts.instruction(ConjugationType.MATCH))
        return ConjugationExercise(ConjugationType.MATCH, screen, graded, made)
    }

    private fun table(verb: VerbTable, card: ConjugationCard.Ending, wanted: List<Person>, open: List<Person>, id: String): ConjugationExercise? {
        // هُمَا vaut deux personnes : le pronom ne suffit pas à dire laquelle.
        val clear = { p: Person -> p != Person.HUMA && p != Person.HUMA_F && !(card.tense == Tense.PAST && p == Person.HUWA) }
        val asked = wanted.filter(clear).take(MAX_CELLS)
        if (asked.size < 2) return null
        val given = open.filter { clear(it) && it !in asked }.shuffled(random).take((ROWS - asked.size).coerceAtLeast(1))
        val rows = (asked + given).sorted()
        val screen = FillTableScreen(
            id = id,
            columns = listOf(PRONOUN_HEADER, HEADERS.getValue(card.tense)),
            rows = rows.map { p ->
                val form = verb.form(card.tense, p).orEmpty()
                val cell = if (p in asked) TableCell(answers = listOf(form) + verb.variants(card.tense, p)) else TableCell(given = form)
                TableRow(cells = listOf(TableCell(given = p.pronoun), cell))
            },
            harakat = asked.any { needsVowels(verb, card.tense, it) },
            instruction = texts.instruction(ConjugationType.TABLE) + "\n{ar|${past(verb)}}\u00A0: ${meaning(verb)}",
        )
        // Les parties d'un tableau sont les cases à écrire, numérotées de haut en bas.
        val graded = rows.filter { it in asked }.withIndex().associate { (i, p) -> "$i" to cardKey(card, p) }
        return ConjugationExercise(ConjugationType.TABLE, screen, graded)
    }

    private fun spot(verb: VerbTable, card: ConjugationCard.Ending, wanted: List<Person>, open: List<Person>, id: String): ConjugationExercise? {
        val persons = (wanted + open.filter { it !in wanted }.shuffled(random)).take(ROWS).sorted()
        if (persons.size < 4) return null
        val shown = persons.mapTo(mutableSetOf()) { ConjugationIndex.key(verb.form(card.tense, it).orEmpty()) }
        // La ligne fausse est l'une de celles que l'exercice révise ; sa forme est celle d'une personne absente du tableau si possible.
        for (person in wanted.filter { it in persons }.shuffled(random)) {
            val rights = rightKeys(verb, card.tense, person)
            val candidates = confusions(verb, card.tense, person).mapNotNull { verb.form(card.tense, it) }.filter { ConjugationIndex.key(it) !in rights }
            val wrong = candidates.filter { ConjugationIndex.key(it) !in shown }.take(3).randomOrNull(random) ?: candidates.firstOrNull() ?: continue
            val screen = SpotScreen(
                id = id,
                instruction = texts.instruction(ConjugationType.SPOT),
                words = persons.map { if (it == person) wrong else verb.form(card.tense, it).orEmpty() },
                answers = listOf(persons.indexOf(person)),
                fr = "{ar|${past(verb)}}\u00A0: ${meaning(verb)}\n${texts.tense(card.tense)}",
                labels = persons.map(texts::person),
                explain = texts.rightForm(person, verb.form(card.tense, person).orEmpty()),
            )
            val graded = persons.withIndex().filter { it.value in wanted }.associate { (i, p) -> "$i" to cardKey(card, p) }
            return ConjugationExercise(ConjugationType.SPOT, screen, graded)
        }
        return null
    }

    /** Six formes à ranger par temps. Reconnaître le temps ne prouve pas qu'on sait la personne : l'exercice ne note rien. */
    fun sort(id: String, only: VerbTable? = null): ConjugationExercise? {
        val byTense = deck.endings.groupBy { it.tense }.filterKeys { t -> only == null || deck.openPersons(only, t).isNotEmpty() }
        val tenses = Tense.entries.filter { it in byTense }
        if (tenses.size < 2) return null
        val each = SORT_CARDS / tenses.size
        val used = mutableSetOf<String>()
        val cards = tenses.flatMapIndexed { category, tense ->
            val forms = (0 until 40).asSequence().mapNotNull {
                val card = byTense.getValue(tense).random(random)
                val verb = only ?: deck.verbsFor(card).random(random)
                verb.form(tense, card.person)?.takeIf { deck.unlock.isOpen(verb, tense, card.person) }
            }.filter { f -> index.placesOf(f).all { it.tense == tense } && used.add(ConjugationIndex.key(f)) }.take(each).toList()
            forms.map { SortCard(category = category, ar = it) }
        }
        if (cards.size < SORT_CARDS) return null
        val screen = SortScreen(
            id = id, categories = tenses.map { Txt(fr = texts.tense(it)) }, cards = cards, instruction = texts.instruction(ConjugationType.SORT),
        )
        return ConjugationExercise(ConjugationType.SORT, screen, emptyMap())
    }

    /** Le Mémory de fin de séance : quatre formes et leurs personnes ; il ne note rien. */
    fun memory(id: String, only: VerbTable? = null): ConjugationExercise? {
        for (card in deck.endings.shuffled(random).take(12)) {
            val verb = only ?: deck.verbsFor(card).random(random)
            val open = deck.openPersons(verb, card.tense)
            if (open.isEmpty()) continue
            val persons = distinctPersons(verb, card.tense, emptyList(), open, PAIRS)
            if (persons.size < PAIRS) continue
            val made = pairs(verb, card.tense, persons, id)
            val screen = MemoryScreen(id = id, mode = MemoryMode.AR_FR, items = made.map { it.id }, instruction = texts.instruction(ConjugationType.MEMORY))
            return ConjugationExercise(ConjugationType.MEMORY, screen, emptyMap(), made)
        }
        return null
    }

    companion object {
        const val PAIRS = 4
        const val ROWS = 5
        const val MAX_CELLS = 4
        const val SORT_CARDS = 6
        private const val TRIES = 8

        private const val PRONOUN_HEADER = "الضَّمِيرُ"
        private val HEADERS = mapOf(Tense.PAST to "الْمَاضِي", Tense.PRESENT to "الْمُضَارِعُ", Tense.IMPERATIVE to "الْأَمْرُ")

        /** Les formes justes d'une case (la forme du tableau et ses variantes). */
        fun rightKeys(verb: VerbTable, tense: Tense, person: Person): Set<String> =
            (listOfNotNull(verb.form(tense, person)) + verb.variants(tense, person)).mapTo(mutableSetOf(), ConjugationIndex::key)

        /** Ce morceau commence-t-il par une lettre doublée (ou par un signe) ? Il est alors fondu dans celui d'avant. */
        fun isFused(part: String): Boolean {
            val marks = '\u064B'..'\u0652'
            return part.isNotEmpty() && (part[0] in marks || '\u0651' in part.drop(1).takeWhile { it in marks })
        }

        /** Les lettres telles que la correction les compare : sans voyelles, hamzas et alifs confondus. */
        fun bare(form: String): String = ArabicScript.lettersOnly(form).map { c ->
            when (c) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ؤ' -> 'و'
                'ئ', 'ى' -> 'ي'
                else -> c
            }
        }.joinToString("")

        /**
         * Les phrases des leçons où le verbe est le trou : un seul trou, des choix qui sont toutes des formes d'un même
         * verbe, une réponse qui ne vaut que pour une personne. Elles sont déjà publiées et relues.
         */
        fun sentences(course: Course, index: ConjugationIndex): List<ConjugationSentence> = course.activities
            .filterNot { it.file.type.isGraded }
            .flatMap { activity ->
                activity.screens.filterIsInstance<FillGapScreen>().mapNotNull { screen ->
                    if (screen.context != null || screen.options.size < 2) return@mapNotNull null
                    val answer = screen.gaps.singleOrNull()?.answers?.singleOrNull() ?: return@mapNotNull null
                    val verb = screen.options.map { o -> index.placesOf(o).mapTo(mutableSetOf()) { it.verb } }.reduce { a, b -> a.apply { retainAll(b) } }.singleOrNull()
                        ?: return@mapNotNull null
                    val place = index.placesOf(answer).filter { it.verb == verb }.singleOrNull() ?: return@mapNotNull null
                    ConjugationSentence(activity.id, screen, place)
                }
            }
    }
}
