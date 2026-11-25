package io.github.leroyjg.arabe.arabic

/**
 * Ce que fait chaque touche du clavier arabe intégré : la saisie se fait toujours à la fin du texte.
 *
 * - une lettre s'ajoute ;
 * - un signe se pose sur la dernière lettre : la shadda s'ajoute (une seule fois) ; une voyelle,
 *   un tanwin, le sukūn ou l'alif suscrit remplace le signe de ce type déjà posé ; sans lettre avant,
 *   le signe est ignoré ;
 * - l'espace ne se double pas et n'ouvre pas le texte ;
 * - la ponctuation se colle au mot qui précède ; « et » s'ouvrent et se ferment à tour de rôle.
 */
object KeyboardEditing {
    const val SPACE = " "
    const val QUOTES = "« »"
    const val MAX_LENGTH = 300

    private val PUNCTUATION = setOf("،", "؟", "!", ".", ":", "؛")

    fun type(text: String, key: String): String {
        if (text.length >= MAX_LENGTH) return text
        return when {
            key == SPACE -> if (text.isEmpty() || text.endsWith(' ')) text else "$text "
            key == QUOTES -> quote(text)
            key in PUNCTUATION -> text.trimEnd() + key
            key.length == 1 && ArabicScript.isMark(key[0]) -> mark(text, key[0])
            else -> text + key
        }
    }

    fun delete(text: String): String = if (text.isEmpty()) text else text.dropLast(1)

    private fun mark(text: String, mark: Char): String {
        // La dernière lettre et les signes qui la suivent.
        var start = text.length
        while (start > 0 && ArabicScript.isMark(text[start - 1])) start--
        if (start == 0 || !ArabicScript.isLetter(text[start - 1])) return text
        val marks = text.substring(start)
        val kept = if (mark == ArabicScript.SHADDA) {
            if (ArabicScript.SHADDA in marks) return text
            marks
        } else {
            marks.filter { it == ArabicScript.SHADDA }
        }
        return text.substring(0, start) + kept + mark
    }

    private fun quote(text: String): String {
        val open = text.count { it == '«' } > text.count { it == '»' }
        return if (open) text.trimEnd() + "»" else text + "«"
    }
}
