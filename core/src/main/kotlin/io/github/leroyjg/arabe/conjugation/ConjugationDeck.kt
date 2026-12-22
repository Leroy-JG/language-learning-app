package io.github.leroyjg.arabe.conjugation

/**
 * Ce qu'on révise en conjugaison (docs/conjugaison.md § 3) : la règle, pas chaque forme par cœur. La clé d'une carte ne
 * change jamais : la progression est enregistrée avec elle.
 */
sealed interface ConjugationCard {
    val key: String

    /** Une terminaison : famille de verbe, temps et personne ; un verbe différent à chaque passage. */
    data class Ending(val family: VerbFamily, val tense: Tense, val person: Person) : ConjugationCard {
        override val key: String get() = "$PREFIX${family.name.lowercase()}:${tense.key}:${person.key}"
    }

    /** Le présent d'un verbe de trois lettres (la voyelle du milieu ne se devine pas) ; [item] : l'élément du verbe. */
    data class Present(val item: String) : ConjugationCard {
        override val key: String get() = PREFIX + item
    }

    companion object {
        const val PREFIX = "conj:"
        private const val ITEM_PREFIX = "w:"

        fun parse(key: String): ConjugationCard? {
            if (!key.startsWith(PREFIX)) return null
            val rest = key.removePrefix(PREFIX)
            if (rest.startsWith(ITEM_PREFIX)) return Present(rest)
            val parts = rest.split(':')
            if (parts.size != 3) return null
            return Ending(
                VerbFamily.entries.firstOrNull { it.name.lowercase() == parts[0] } ?: return null,
                Tense.entries.firstOrNull { it.key == parts[1] } ?: return null,
                Person.entries.firstOrNull { it.key == parts[2] } ?: return null,
            )
        }
    }
}

/**
 * Les cartes que l'élève peut travailler : ses verbes ([learned] : éléments déjà vus dans une leçon) et les formes que
 * ses leçons ont ouvertes ([unlock]).
 */
class ConjugationDeck(val index: ConjugationIndex, val unlock: ConjugationUnlock, learned: Set<String>) {
    /** Les verbes appris, dans l'ordre du parcours. */
    val verbs: List<VerbTable> = index.verbs.filter { it.item in learned }

    /** Les verbes dont on travaille les terminaisons : leur mesure est enseignée, leur conjugaison suit une règle. */
    private val regular: List<VerbTable> = verbs.filter { v -> (MEASURE_LESSONS[v.measure]?.let(unlock::reached) ?: true) && !isIrregular(v) }

    private val byEnding: Map<ConjugationCard.Ending, List<VerbTable>> = buildMap<ConjugationCard.Ending, MutableList<VerbTable>> {
        for (v in regular) for (card in endingsOf(v)) getOrPut(card) { mutableListOf() } += v
    }

    /** Les verbes à qui l'on peut demander cette terminaison. */
    fun verbsFor(card: ConjugationCard.Ending): List<VerbTable> = byEnding[card].orEmpty()

    /** Le verbe d'une carte « présent », si l'exercice existe pour lui et si le présent est déjà enseigné. */
    fun verbOf(card: ConjugationCard.Present): VerbTable? =
        index.ofItem(card.item)?.takeIf { it in verbSet && it.wrongPresents.isNotEmpty() && unlock.isOpen(it, Tense.PRESENT, Person.HUWA) }

    private val verbSet = verbs.toSet()

    fun isAvailable(card: ConjugationCard): Boolean = when (card) {
        is ConjugationCard.Ending -> card in byEnding
        is ConjugationCard.Present -> verbOf(card) != null
    }

    /** Les cartes « terminaison », dans l'ordre où elles se présentent : la famille, le temps, puis la personne. */
    val endings: List<ConjugationCard.Ending> = byEnding.keys.sortedWith(
        compareBy({ FAMILY_ORDER.indexOf(it.family) }, { it.tense.ordinal }, { PERSON_ORDER.indexOf(it.person) }),
    )

    /** Les cartes « présent », dans l'ordre du parcours. */
    val presents: List<ConjugationCard.Present> = verbs.map { ConjugationCard.Present(it.item) }.filter { verbOf(it) != null }

    /** Les cartes d'un verbe : son présent, puis les terminaisons de sa famille déjà ouvertes. */
    fun cardsOf(verb: VerbTable): List<ConjugationCard> =
        listOfNotNull(ConjugationCard.Present(verb.item).takeIf { verbOf(it) != null }) + endingsOf(verb)

    /** Les formes d'un temps que l'élève a apprises. */
    fun openPersons(verb: VerbTable, tense: Tense): List<Person> =
        Person.entries.filter { verb.form(tense, it) != null && unlock.isOpen(verb, tense, it) }

    private fun endingsOf(verb: VerbTable): List<ConjugationCard.Ending> {
        if (isIrregular(verb)) return emptyList()
        return Tense.entries.flatMap { tense ->
            val family = familyOf(verb, tense)
            if (family == VerbFamily.MAHMUZ && !unlock.reached(HAMZA_LESSON)) return@flatMap emptyList()
            openPersons(verb, tense)
                // Le passé « il » est le mot du dictionnaire : une seule carte, dans la famille du verbe sain.
                .filterNot { family != VerbFamily.SALIM && tense == Tense.PAST && it == Person.HUWA }
                .map { ConjugationCard.Ending(family, tense, it) }
        }
    }

    companion object {
        /** La leçon des verbes à hamza (`آكُلُ`, `كُلْ`). */
        const val HAMZA_LESSON = "medine-t2.l31.grammar-1"

        /** La leçon qui présente chaque mesure augmentée. */
        val MEASURE_LESSONS: Map<String, String> = mapOf(
            "II" to "medine-t3.l16.grammar-5", "III" to "medine-t3.l16.grammar-4", "IV" to "medine-t3.l16.grammar-6",
            "V" to "medine-t4.l03.grammar-2", "VI" to "medine-t4.l04.grammar-2", "VII" to "medine-t4.l05.grammar-1",
            "VIII" to "medine-t4.l06.grammar-1", "IX" to "medine-t4.l07.grammar-1", "XI" to "medine-t4.l07.grammar-3",
            "X" to "medine-t4.l08.grammar-1", "Q" to "medine-t4.l09.grammar-1", "QII" to "medine-t4.l09.grammar-3",
            "QIV" to "medine-t4.l09.grammar-4",
        )

        /** L'ordre du tome 2 (cours 26 à 31). */
        private val FAMILY_ORDER =
            listOf(VerbFamily.SALIM, VerbFamily.MITHAL, VerbFamily.AJWAF, VerbFamily.NAQIS, VerbFamily.MUDAAF, VerbFamily.MAHMUZ)

        /** Les personnes les plus employées d'abord, le duel à la fin. */
        private val PERSON_ORDER = listOf(
            Person.HUWA, Person.HIYA, Person.ANA, Person.ANTA, Person.ANTI, Person.NAHNU, Person.HUM, Person.HUNNA, Person.ANTUM,
            Person.ANTUNNA, Person.HUMA, Person.HUMA_F, Person.ANTUMA,
        )

        /** La famille qui donne la règle de ce temps : le passé d'un verbe comme `وَصَلَ` est celui d'un verbe sain. */
        fun familyOf(verb: VerbTable, tense: Tense): VerbFamily = when (val weak = ConjugationUnlock.weakness(verb)) {
            null -> if (verb.family == VerbFamily.MAHMUZ) VerbFamily.MAHMUZ else VerbFamily.SALIM
            VerbFamily.MITHAL -> if (tense == Tense.PAST) VerbFamily.SALIM else VerbFamily.MITHAL
            else -> weak
        }

        /** `رَأَى` et `وَقَى` : un impératif d'une seule lettre (`رَ`, `قِ`), à part de toutes les règles. */
        private fun isIrregular(verb: VerbTable): Boolean =
            verb.imperative?.first()?.count { it !in '\u064B'..'\u0652' }?.let { it < 2 } ?: false
    }
}
