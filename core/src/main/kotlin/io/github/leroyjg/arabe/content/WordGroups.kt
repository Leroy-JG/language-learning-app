package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.arabic.ArabicScript

/**
 * Ce que l'app fait entendre est-il un mot ou un groupe de mots (« le livre de Zayd »), ou une phrase ? La tortue, qui répète
 * au ralenti, n'accompagne que les mots et les groupes de mots (demande de l'utilisateur, 25 décembre).
 *
 * Dans le doute, la réponse est non : mieux vaut une tortue de moins qu'une tortue à côté d'une phrase.
 */
object WordGroups {
    /** Au-delà, ce n'est plus un petit groupe de mots. */
    private const val MAX_WORDS = 4

    /** Ce qui finit une phrase (ou annonce une suite). */
    private const val ENDS = ".؟?!…:"

    /** Une traduction qui commence comme une phrase : un sujet, une question, un ordre, une négation. */
    private val SENTENCE = Regex("""^(il|elle|ils|elles|je|tu|nous|vous|on|personne|ne|nul|que|combien|es-tu|garde-toi|gardez-vous)\b|^(j|n|qu|si c|jusqu'à ce qu)['’]|^sans [^,]*,""")

    /** Une fiche de vocabulaire : un mot, toujours ; une expression (`phrase`), si elle est courte et n'est pas ponctuée comme une phrase. */
    fun of(item: Item): Boolean = item.kind == ItemKind.WORD || item.ar.trim().last() !in ENDS && item.ar.trim().split(' ').size <= MAX_WORDS

    /** Un texte arabe et sa traduction, si l'on en a une : sans elle, seul un mot seul est sûr. */
    fun of(ar: String, fr: String? = null): Boolean {
        val text = ar.trim()
        if (text.isEmpty() || text.last() in ENDS) return false
        val words = text.split(' ').filter { ArabicScript.lettersOnly(it).isNotEmpty() }
        if (words.size <= 1 || isVerbPair(words)) return true
        if (fr == null || words.size > MAX_WORDS) return false
        val start = fr.trim().first()
        return start.isLowerCase() && fr.trim().last() !in ENDS && !SENTENCE.containsMatchIn(fr.trim())
    }

    /** Un verbe au passé puis au présent (`كَتَبَ يَكْتُبُ`) : les deux formes d'un même mot. */
    private fun isVerbPair(words: List<String>): Boolean {
        if (words.size != 2) return false
        val (past, present) = words.map { ArabicScript.lettersOnly(it) }
        return present.length > 2 && present[0] == 'ي' && present[1] == past[0]
    }
}
