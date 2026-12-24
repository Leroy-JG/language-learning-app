package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.arabic.ArabicScript

/**
 * Les mots de même sens. Deux mots arabes peuvent se traduire par le même mot français (« un jardin » : حَدِيقَةٌ et
 * جَنَّةٌ). Quand l'app demande un mot par sa traduction, l'autre est juste aussi : il doit être accepté, et les deux ne
 * doivent jamais se trouver dans les choix d'une même question.
 */
class Meanings(private val course: Course) {
    private val items: List<Item> by lazy { course.itemsById.values.toList() }
    private val byFrench: Map<String, List<Item>> by lazy { items.groupBy { whole(it.fr) } }
    private val senses: Map<String, Set<String>> by lazy { items.associate { it.id to sensesOf(it) } }

    /**
     * Les autres mots justes quand on demande [item] par sa traduction : ceux du cours qui ont exactement la même
     * traduction, et ses synonymes déclarés (le `مُرَادِف` du professeur). Pas l'inverse : un synonyme vaut pour un seul
     * sens. نَابٌ (« une canine ») a pour synonyme سِنٌّ, « une dent », mais la carte de سِنٌّ dit « un âge ».
     * Sans doublon, et jamais [item] lui-même.
     */
    fun alsoRight(item: Item): List<String> {
        val own = ArabicScript.lettersOnly(item.ar)
        return (byFrench[whole(item.fr)].orEmpty().map { it.ar } + item.synonyms)
            .distinctBy { ArabicScript.lettersOnly(it) }
            .filter { ArabicScript.lettersOnly(it) != own }
    }

    /**
     * [a] et [b] pourraient-ils être justes tous les deux à la même question ? Oui s'ils sont synonymes, si l'un déclare
     * l'autre comme voisin ([Item.near]), s'ils ont un synonyme en commun (« la crainte » et « la frayeur » : خَوْفٌ), ou si
     * leurs traductions ont un sens en commun (« en face de, vis-à-vis de » et « en face de, en direction de »). Deux formes
     * que la traduction distingue (masculin ou féminin, un ou plusieurs, proche ou loin) ne se confondent pas.
     */
    fun close(a: Item, b: Item): Boolean {
        if (a.id == b.id) return true
        if (b.id in a.near || a.id in b.near) return true
        if (synonyms(a, b) || synonyms(b, a) || shareSynonym(a, b)) return true
        if (whole(a.fr) == whole(b.fr)) return true
        val common = senses[a.id].orEmpty().any { it in senses[b.id].orEmpty() }
        return common && !distinguished(a.fr, b.fr)
    }

    private fun synonyms(a: Item, b: Item): Boolean {
        if (a.synonyms.isEmpty()) return false
        val letters = ArabicScript.lettersOnly(b.ar)
        return a.synonyms.any { ArabicScript.lettersOnly(it) == letters }
    }

    private fun shareSynonym(a: Item, b: Item): Boolean {
        if (a.synonyms.isEmpty() || b.synonyms.isEmpty()) return false
        val letters = a.synonyms.map { ArabicScript.lettersOnly(it) }.toSet()
        return b.synonyms.any { ArabicScript.lettersOnly(it) in letters }
    }

    /** Les sens d'un mot : sa traduction, sans les parenthèses, coupée aux virgules. Une phrase n'est pas coupée. */
    private fun sensesOf(item: Item): Set<String> {
        if (item.kind != ItemKind.WORD) return setOf(whole(item.fr))
        return item.fr.lowercase().replace('\u2019', '\'')
            .replace(PARENTHESES, " ")
            .replace(ARABIC, " ")
            .split(SEPARATORS)
            .map { part -> part.trim().replace(ARTICLE, "").trim(' ', '.', '!', '?', '«', '»', '\u00A0', '…') }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    /** Les deux traductions disent-elles des choses contraires (« à un homme » et « à une femme », « un » et « une élève ») ? */
    private fun distinguished(a: String, b: String): Boolean {
        val x = a.lowercase()
        val y = b.lowercase()
        if (x.startsWith("un ") && y.startsWith("une ") || x.startsWith("une ") && y.startsWith("un ")) return true
        return MARKS.any { group ->
            val inA = group.indexOfFirst { mark -> mark.containsMatchIn(x) }
            val inB = group.indexOfFirst { mark -> mark.containsMatchIn(y) }
            inA != inB && (inA >= 0 && inB >= 0 || group === GENDER)
        }
    }

    private companion object {
        val PARENTHESES = Regex("""\([^)]*\)""")
        val ARABIC = Regex("""\{ar\|[^}]*\}""")
        val SEPARATORS = Regex("""[,;/]| ou """)
        val ARTICLE = Regex("""^(un |une |le |la |les |des |du |de la |de l'|l')""")

        /** Le féminin d'abord : une traduction qui ne dit rien est au masculin (« vert », « vert (au féminin) »). */
        val GENDER = listOf(Regex("""féminin|femme|\bfille"""))
        val NUMBER = listOf(Regex("""\bdeux\b|duel"""), Regex("""plusieurs|pluriel"""), Regex("""\bun seul|\bà un |\bà une |singulier"""))
        val PLACE = listOf(Regex("""\bproches?\b"""), Regex("""\bloin\b"""))
        val MARKS = listOf(GENDER, NUMBER, PLACE)

        fun whole(fr: String): String = fr.lowercase().replace('\u2019', '\'').replace(Regex("""\s+"""), " ").trim()
    }
}
