package io.github.leroyjg.arabe.arabic

/**
 * Une prononciation en lettres latines, écrite pour qu'un Français la lise juste : `kitābun` devient « kitāboune » ; « kitābun » se lirait
 * « kitab-un », comme le chiffre. Le contenu garde l'écriture savante du champ `translit`, que `tools/controle_translit.py` compare à l'arabe.
 *
 * Les règles sont celles de « L'alphabet arabe » (docs/alphabet.md § 2 et § 12) :
 * - la ḍamma est « ou » ; une voyelle longue porte une barre, sur le « u » seul pour « oū » ;
 * - `ẓ` est « ḍḥ », un point sous chacune des deux lettres de son son ; `ḍ` puis `ḥ`, deux lettres, se séparent : « yaḍ·ḥakou » ;
 * - un « n » qui ferme une syllabe s'entend toujours : « bine-toune », « ane-ta » ; un « t » au bout d'un mot aussi : « qoultoum », « laïssate » ;
 * - un « s » seul entre deux voyelles se lirait « z » : il s'écrit « ss » (« madrassatoune »), et un « s » doublé, « s-s » (« kas-sara ») ;
 * - `sh` et `j` sont « ch » et « dj » ; `ay` et `aw` qui ferment une syllabe sont « aï » et « aou » : « baïtoune », « saïyāratoune », « yaoumoune ».
 */
object FrenchReading {
    private const val SHORT = "aiu"
    private const val LONG = "āīū"
    private const val AFTER_NASAL = "aiāī"
    private const val S = "sṣ"

    fun of(translit: String): String = buildString {
        var i = 0
        while (i < translit.length) {
            val c = translit[i]
            val before = translit.getOrNull(i - 1)?.lowercaseChar()
            val next = translit.getOrNull(i + 1)?.lowercaseChar()
            val small = c.lowercaseChar()
            val sound = when {
                small == 'ū' -> "oū"
                small == 'u' -> "ou"
                small == 'ẓ' -> "ḍḥ"
                small == 'ḍ' && next == 'ḥ' -> "ḍ·"
                small == 's' && next == 'h' -> "ch"
                small in S && next == small -> "$small-$small"
                small in S && sounds(before) && (isVowel(next) || !isLetter(next) && next != '-' && next != '·') -> "$small$small"
                small == 'j' && next == 'j' -> "ddj"
                small == 'j' -> "dj"
                small == 'y' && before == 'a' && !isVowel(next) -> "ï"
                small == 'w' && before == 'a' && closes(next, small) -> "ou"
                small == 'n' && sounds(before) && !isLetter(next) -> "ne"
                small == 'n' && before != null && before in AFTER_NASAL && closes(next, small) -> "ne-"
                small == 't' && isVowel(before) && !isLetter(next) && next != '-' -> "te"
                else -> c.toString()
            }
            append(if (c.isUpperCase()) sound.replaceFirstChar { it.uppercaseChar() } else sound)
            i += if (sound == "ch" || sound == "ddj" || small in S && '-' in sound) 2 else 1
        }
    }

    /** Vrai si la consonne [c], suivie de [next], ferme sa syllabe : pas de voyelle après elle, et elle n'est pas doublée. */
    private fun closes(next: Char?, c: Char) = !isVowel(next) && next != c

    /** Vrai après une voyelle, seule ou dans « aï », « aou ». */
    private fun sounds(c: Char?) = isVowel(c) || c == 'y' || c == 'w'

    private fun isVowel(c: Char?) = c != null && (c in SHORT || c in LONG)

    private fun isLetter(c: Char?) = c != null && c.isLetter()
}
