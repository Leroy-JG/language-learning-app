package io.github.leroyjg.arabe.arabic

/**
 * Une prononciation en lettres latines, écrite pour qu'un Français la lise juste : `kitābun` devient « kitâboune » ; « kitābun » se lirait
 * « kitab-un », comme le chiffre. Le contenu garde l'écriture savante du champ `translit`, que `tools/controle_translit.py` compare à l'arabe.
 *
 * Les règles sont celles de « Lire l'arabe » (docs/alphabet.md § 2 et § 12) :
 * - la damma est « ou » ; une voyelle longue porte un accent circonflexe ;
 * - un « n » qui ferme une syllabe s'entend toujours : « bine-toune », « ane-ta » ; un « t » au bout d'un mot aussi : « qoultoum », « laïsate » ;
 * - `sh` et `j` sont « ch » et « dj » ; `ay` et `aw` qui ferment une syllabe sont « aï » et « aou » : « baïtoune », « saïyâratoune », « yaoumoune ».
 */
object FrenchReading {
    private const val SHORT = "aiu"
    private const val LONG = "āīū"
    private const val AFTER_NASAL = "aiāī"

    fun of(translit: String): String = buildString {
        var i = 0
        while (i < translit.length) {
            val c = translit[i]
            val before = translit.getOrNull(i - 1)?.lowercaseChar()
            val next = translit.getOrNull(i + 1)?.lowercaseChar()
            val small = c.lowercaseChar()
            val sound = when {
                small == 'ā' -> "â"
                small == 'ī' -> "î"
                small == 'ū' -> "oû"
                small == 'u' -> "ou"
                small == 's' && next == 'h' -> "ch"
                small == 'j' && next == 'j' -> "ddj"
                small == 'j' -> "dj"
                small == 'y' && before == 'a' && !isVowel(next) -> "ï"
                small == 'w' && before == 'a' && closes(next, small) -> "ou"
                small == 'n' && isVowel(before) && !isLetter(next) -> "ne"
                small == 'n' && before != null && before in AFTER_NASAL && closes(next, small) -> "ne-"
                small == 't' && isVowel(before) && !isLetter(next) && next != '-' -> "te"
                else -> c.toString()
            }
            append(if (c.isUpperCase()) sound.replaceFirstChar { it.uppercaseChar() } else sound)
            i += if (sound == "ch" || sound == "ddj") 2 else 1
        }
    }

    /** Vrai si la consonne [c], suivie de [next], ferme sa syllabe : pas de voyelle après elle, et elle n'est pas doublée. */
    private fun closes(next: Char?, c: Char) = !isVowel(next) && next != c

    private fun isVowel(c: Char?) = c != null && (c in SHORT || c in LONG)

    private fun isLetter(c: Char?) = c != null && c.isLetter()
}
