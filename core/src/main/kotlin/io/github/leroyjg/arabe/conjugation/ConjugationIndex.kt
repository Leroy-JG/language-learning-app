package io.github.leroyjg.arabe.conjugation

import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.GlossTag

/** Une forme coupée pour l'affichage : ce qui marque la personne ([prefix], [suffix]) et le reste ([stem]). */
data class FormParts(val prefix: String, val stem: String, val suffix: String)

/** Le verbe d'un mot de dialogue, avec le temps et la personne de ce mot. */
data class VerbForm(val verb: VerbTable, val tense: Tense, val person: Person)

/** Les tableaux de conjugaison d'un cours, retrouvés par élément ou par mot d'un dialogue. */
class ConjugationIndex(val file: ConjugationFile) {
    /** Dans l'ordre du parcours. */
    val verbs: List<VerbTable> = file.verbs
    private val byItem: Map<String, VerbTable> = verbs.associateBy { it.item }

    fun ofItem(itemId: String): VerbTable? = byItem[itemId]

    /** (temps, personne, forme sans l'écart d'écriture) → verbes ; construit au premier mot de dialogue touché. */
    private val byCell: Map<Triple<Tense, Person, String>, Set<VerbTable>> by lazy {
        val out = HashMap<Triple<Tense, Person, String>, MutableSet<VerbTable>>()
        for (v in verbs) for (tense in Tense.entries) for (person in Person.entries) {
            for (form in v.spellings(tense, person)) out.getOrPut(Triple(tense, person, key(form))) { mutableSetOf() } += v
        }
        out
    }

    /**
     * Le verbe d'un mot cliquable, d'après son analyse ([tags]) et ses lettres : avec ou sans particule collée devant
     * (`وَ`, `سَ`…) ou pronom collé derrière. Null si le mot n'est pas un verbe à l'actif, s'il n'a pas de tableau
     * ou si deux verbes conviennent.
     */
    fun ofGloss(word: String, tags: String): VerbForm? {
        val parsed = GlossTag.parse(tags) ?: return null
        if (GlossTag.VERB !in parsed || GlossTag.PASSIVE in parsed) return null
        val tense = when {
            GlossTag.PAST in parsed -> Tense.PAST
            GlossTag.PRESENT in parsed -> Tense.PRESENT
            GlossTag.IMPERATIVE in parsed -> Tense.IMPERATIVE
            else -> return null
        }
        val persons = persons(parsed)
        for (candidate in detached(word)) {
            val found = persons.flatMap { p -> byCell[Triple(tense, p, key(candidate))].orEmpty().map { VerbForm(it, tense, p) } }
            if (found.isNotEmpty()) return found.singleOrNull()
        }
        return null
    }

    /** Toutes les places d'une forme (temps et personne), d'un seul verbe ou de plusieurs ; indicatif seulement. */
    fun placesOf(form: String): List<VerbForm> = byForm[key(form)].orEmpty()

    private val byForm: Map<String, List<VerbForm>> by lazy {
        val out = HashMap<String, MutableList<VerbForm>>()
        for (v in verbs) for (tense in Tense.entries) for (person in Person.entries) {
            val forms = listOfNotNull(v.form(tense, person)) + v.variants(tense, person)
            for (k in forms.mapTo(mutableSetOf()) { key(it) }) out.getOrPut(k) { mutableListOf() } += VerbForm(v, tense, person)
        }
        out
    }

    companion object {
        private const val FATHA = '\u064E'
        private const val DAMMA = '\u064F'
        private const val KASRA = '\u0650'
        private const val SUKUN = '\u0652'
        private val PROCLITICS = listOf("", "وَ", "فَ", "سَ", "لِ", "لَ", "أَ", "وَسَ", "فَسَ", "وَلِ", "فَلِ", "وَلْ", "فَلْ", "أَفَ", "أَوَ")
        private val OBJECTS = listOf("", "هُ", "هِ", "هَا", "هُمَا", "هُمْ", "هُمُ", "هِمْ", "هُنَّ", "كَ", "كِ", "كُمَا", "كُمْ", "كُمُ", "كُنَّ", "نِي", "نَا")
            .map(Conjugations::canonical)

        /** Clé de comparaison : marques dans le même ordre, alif de liaison avec ou sans sa voyelle. */
        fun key(s: String): String {
            val c = Conjugations.canonical(s)
            return if (c.startsWith('ا') && c.length > 1 && isMark(c[1])) c.removeRange(1, 2) else c
        }

        private fun isMark(c: Char) = c in '\u064B'..'\u0652' || c == '\u0670'

        /** Le mot, puis le mot sans ses particules et pronoms collés. */
        private fun detached(word: String): Sequence<String> = sequence {
            val w = Conjugations.canonical(word)
            for (suffix in OBJECTS) for (prefix in PROCLITICS) {
                if (!w.startsWith(prefix) || !w.endsWith(suffix) || w.length < prefix.length + suffix.length + 3) continue
                val rest = w.substring(prefix.length, w.length - suffix.length)
                yield(rest)
                if (suffix.isEmpty()) continue
                if (rest.endsWith("و")) {
                    yield(rest + "ا") // كَتَبُوهُ → كَتَبُوا
                    if (rest.endsWith("تُمُو")) yield(rest.dropLast(2) + SUKUN) // كَتَبْتُمُوهُ → كَتَبْتُمْ
                }
                if (rest.endsWith("ا")) yield(rest.dropLast(1) + "ى") // رَمَاهُ → رَمَى
                if (rest.endsWith("آ")) yield(rest.dropLast(1) + "أَى") // رَآهُ → رَأَى
            }
        }

        private fun persons(tags: List<GlossTag>): List<Person> {
            val f = GlossTag.FEMININE in tags
            val m = GlossTag.MASCULINE in tags
            val dual = GlossTag.DUAL in tags
            val plural = GlossTag.PLURAL in tags
            fun pick(masculine: Person, feminine: Person) = when {
                f -> listOf(feminine)
                m -> listOf(masculine)
                else -> listOf(masculine, feminine)
            }
            return when {
                GlossTag.FIRST in tags -> listOf(if (plural || dual) Person.NAHNU else Person.ANA)
                GlossTag.SECOND in tags -> if (dual) listOf(Person.ANTUMA) else if (plural) pick(Person.ANTUM, Person.ANTUNNA) else pick(Person.ANTA, Person.ANTI)
                GlossTag.THIRD in tags -> if (dual) pick(Person.HUMA, Person.HUMA_F) else if (plural) pick(Person.HUM, Person.HUNNA) else pick(Person.HUWA, Person.HIYA)
                else -> emptyList()
            }
        }

        /** La forme du tableau et ses autres écritures dans une phrase (présent à l'accusatif et au jussif, kasra de liaison). */
        private fun VerbTable.spellings(tense: Tense, person: Person): Set<String> {
            val forms = (listOfNotNull(form(tense, person)) + variants(tense, person)).map(Conjugations::canonical)
            val out = forms.toMutableSet()
            for (f in forms) {
                if (tense == Tense.PRESENT) {
                    when {
                        f.endsWith("ونَ") && (person == Person.ANTUM || person == Person.HUM) -> out += f.dropLast(2) + "ا"
                        f.endsWith("وْنَ") && (person == Person.ANTUM || person == Person.HUM) -> out += f.dropLast(2) + "ا"
                        f.endsWith("نَ") && person == Person.ANTI -> out += f.dropLast(2)
                        f.endsWith("نِ") -> out += f.dropLast(2)
                        f.endsWith(DAMMA) -> listOf(FATHA, SUKUN, KASRA).forEach { out += f.dropLast(1) + it }
                        f.endsWith("و") || f.endsWith("ي") -> { out += f + FATHA; out += f.dropLast(1) }
                        f.endsWith("ى") -> out += f.dropLast(1)
                    }
                }
                if (f.endsWith(SUKUN)) out += f.dropLast(1) + KASRA // ذَهَبَتِ الْبِنْتُ
                if (f.endsWith("مْ")) out += f.dropLast(1) + DAMMA // رَأَيْتُمُ الْهِلَالَ
            }
            // Le jussif d'un verbe creux ou doublé (يَقُلْ, يَرْدُدْ) a le radical de « elles » (يَقُلْنَ).
            val hunna = present.getOrNull(Person.HUNNA.ordinal)?.let(Conjugations::canonical)
            val stem = when {
                hunna == null -> null
                hunna.endsWith("${SUKUN}نَ") -> hunna.drop(2).dropLast(2)
                hunna.endsWith("ن\u0651$FATHA") -> hunna.drop(2).dropLast(2) + SUKUN // يَكُنَّ → يَكُنْ
                else -> null
            }
            if (tense == Tense.PRESENT && stem != null && person in SHORT_JUSSIVE) {
                val own = Conjugations.canonical(present[person.ordinal])
                val jussive = own.take(2) + stem
                out += jussive
                out += jussive.dropLast(1) + KASRA
            }
            return out
        }

        private val SHORT_JUSSIVE = setOf(Person.ANA, Person.NAHNU, Person.ANTA, Person.HUWA, Person.HIYA)

        private val PAST_ENDINGS = mapOf(
            Person.ANA to "ت", Person.NAHNU to "نا", Person.ANTA to "ت", Person.ANTI to "ت", Person.ANTUMA to "تما", Person.ANTUM to "تم",
            Person.ANTUNNA to "تن", Person.HIYA to "ت", Person.HUMA to "ا", Person.HUMA_F to "تا", Person.HUM to "وا", Person.HUNNA to "ن",
        )
        private val PRESENT_ENDINGS = mapOf(
            Person.ANTI to "ين", Person.ANTUMA to "ان", Person.HUMA to "ان", Person.HUMA_F to "ان", Person.ANTUM to "ون",
            Person.HUM to "ون", Person.ANTUNNA to "ن", Person.HUNNA to "ن",
        )
        private val IMPERATIVE_ENDINGS = mapOf(Person.ANTI to "ي", Person.ANTUMA to "ا", Person.ANTUM to "وا", Person.ANTUNNA to "ن")

        /** Coupe [form] : la lettre du présent (`أَ`, `نَ`, `تَ`, `يَ`), le radical et la terminaison de la personne. */
        fun parts(form: String, tense: Tense, person: Person): FormParts {
            val letters = mutableListOf<String>()
            for (c in form) if (isMark(c) && letters.isNotEmpty()) letters[letters.lastIndex] += c else letters += c.toString()
            val start = if (tense == Tense.PRESENT) 1 else 0
            val ending = when (tense) {
                Tense.PAST -> PAST_ENDINGS
                Tense.PRESENT -> PRESENT_ENDINGS
                Tense.IMPERATIVE -> IMPERATIVE_ENDINGS
            }[person].orEmpty()
            // « آ » réunit la hamza du verbe et l'alif du duel (قَرَآ).
            val matches = letters.size - ending.length > start &&
                ending.indices.all { i -> letters[letters.size - ending.length + i][0].let { it == ending[i] || (it == 'آ' && ending[i] == 'ا') } }
            val end = if (matches) letters.size - ending.length else letters.size
            return FormParts(
                letters.subList(0, start).joinToString(""),
                letters.subList(start, end).joinToString(""),
                letters.subList(end, letters.size).joinToString(""),
            )
        }
    }
}

/**
 * Ce que l'élève a déjà appris à conjuguer (docs/conjugaison.md § 3) : une forme s'ouvre avec la leçon qui l'enseigne,
 * ou dès que l'élève est allé plus loin dans le parcours (rien n'est obligatoire dans l'app).
 */
class ConjugationUnlock(course: Course, completed: Set<String>) {
    private val order: Map<String, Int> = course.activities.withIndex().associate { (i, a) -> a.id to i }
    private val activities: Map<String, Activity> = course.activities.associateBy { it.id }
    private val furthest: Int = completed.maxOfOrNull { order[it] ?: -1 } ?: -1

    fun reached(activityId: String): Boolean = furthest >= (order[activityId] ?: 0)

    /** Les noms des familles (`الْأَجْوَفُ`…) ne s'affichent qu'une fois présentés. */
    val familiesKnown: Boolean get() = reached(FAMILIES)

    fun isOpen(verb: VerbTable, tense: Tense, person: Person): Boolean = lessons(verb, tense, person).all(::reached)

    /** La leçon qui ouvrira une forme encore grisée (la dernière qui manque) ; null si elle est ouverte. */
    fun missingLesson(verb: VerbTable, tense: Tense, person: Person): Activity? =
        lessons(verb, tense, person).filterNot(::reached).maxByOrNull { order[it] ?: 0 }?.let { activities[it] }

    companion object {
        const val FAMILIES = "medine-t2.l26.grammar-1"

        /** Les leçons qui enseignent une forme : celle de la personne, puis celle de la famille du verbe. */
        fun lessons(verb: VerbTable, tense: Tense, person: Person): List<String> {
            val base = when (tense) {
                Tense.PAST -> when (person) {
                    Person.HUWA -> null
                    Person.HIYA -> "medine-t1.l12.grammar-2"
                    else -> "medine-t2.l02.grammar-4"
                }
                Tense.PRESENT -> "medine-t2.l11.grammar-4"
                Tense.IMPERATIVE -> "medine-t2.l14.grammar-2"
            }
            val family = when (weakness(verb)) {
                VerbFamily.MITHAL -> when (tense) {
                    Tense.PAST -> null
                    Tense.PRESENT -> "medine-t2.l26.grammar-2"
                    Tense.IMPERATIVE -> "medine-t2.l26.grammar-3"
                }
                VerbFamily.AJWAF -> when (tense) {
                    Tense.PAST -> "medine-t2.l27.grammar-5".takeIf { person in BEFORE_CONSONANT }
                    Tense.PRESENT -> "medine-t2.l27.grammar-3"
                    Tense.IMPERATIVE -> "medine-t2.l27.grammar-4"
                }
                VerbFamily.NAQIS -> when (tense) {
                    Tense.PAST -> "medine-t2.l28.grammar-4".takeIf { person != Person.HUWA }
                    Tense.PRESENT -> "medine-t2.l28.grammar-5"
                    Tense.IMPERATIVE -> "medine-t2.l28.grammar-6"
                }
                VerbFamily.MUDAAF -> when (tense) {
                    Tense.PAST -> "medine-t2.l29.grammar-2".takeIf { person in BEFORE_CONSONANT }
                    Tense.PRESENT -> "medine-t2.l29.grammar-3"
                    Tense.IMPERATIVE -> "medine-t2.l29.grammar-5"
                }
                else -> null
            }
            return listOfNotNull(base, family)
        }

        private val BEFORE_CONSONANT =
            setOf(Person.ANA, Person.NAHNU, Person.ANTA, Person.ANTI, Person.ANTUMA, Person.ANTUM, Person.ANTUNNA, Person.HUNNA)

        /**
         * La famille dont la conjugaison change les lettres du verbe. Un verbe augmenté peut avoir une lettre faible et
         * se conjuguer comme un verbe sain (`حَاوَلَ`, `عَيَّنَ`) : null.
         */
        fun weakness(verb: VerbTable): VerbFamily? {
            val huwa = Conjugations.canonical(verb.past[Person.HUWA.ordinal])
            val bare = huwa.filterNot { it in '\u064B'..'\u0652' }
            return when {
                verb.family == VerbFamily.NAQIS || verb.family == VerbFamily.LAFIF_MAQRUN || verb.family == VerbFamily.LAFIF_MAFRUQ -> VerbFamily.NAQIS
                huwa.takeLast(2).contains('\u0651') -> VerbFamily.MUDAAF
                verb.family == VerbFamily.AJWAF && bare.getOrNull(bare.length - 2) == 'ا' -> VerbFamily.AJWAF
                verb.family == VerbFamily.MITHAL && verb.measure == "I" && verb.root[0] !in verb.present[Person.HUWA.ordinal].drop(1) -> VerbFamily.MITHAL
                else -> null
            }
        }
    }
}
