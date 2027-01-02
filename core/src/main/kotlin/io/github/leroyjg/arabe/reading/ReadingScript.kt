package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.arabic.ArabicScript

/**
 * Ce qu'il faut savoir pour lire un mot : ses lettres et ses signes, sous les ids du cours. Sert à garantir qu'aucun écran ne demande
 * de lire une lettre ou un signe pas encore vu.
 */
object ReadingScript {
    private const val FATHA = '\u064e'
    private const val DAMMA = '\u064f'
    private const val KASRA = '\u0650'
    private const val SUKUN = '\u0652'
    private const val SHADDA = '\u0651'
    private const val TANWIN_AN = '\u064b'
    private const val TANWIN_UN = '\u064c'
    private const val TANWIN_IN = '\u064d'
    private const val DAGGER = '\u0670'
    private const val TATWEEL = '\u0640'
    private const val JOINER = '\u200d'

    /** Un `ه` rond, que la police dessine sans le nouer. */
    private const val ROUND_HA = '\u06d5'
    private val MARKS = setOf(FATHA, DAMMA, KASRA, SUKUN, SHADDA, TANWIN_AN, TANWIN_UN, TANWIN_IN, DAGGER)

    /** Le nom d'Allah, seul ou après « li » : il a son écriture à lui. */
    private val ALLAH = setOf("الله", "لله")

    private val LETTERS = mapOf(
        'ا' to "alif", 'ب' to "ba", 'ت' to "ta", 'ث' to "tha", 'ج' to "jim", 'ح' to "hha", 'خ' to "kha", 'د' to "dal", 'ذ' to "dhal", 'ر' to "ra",
        'ز' to "zay", 'س' to "sin", 'ش' to "shin", 'ص' to "sad", 'ض' to "dad", 'ط' to "tta", 'ظ' to "zza", 'ع' to "ayn", 'غ' to "ghayn", 'ف' to "fa",
        'ق' to "qaf", 'ك' to "kaf", 'ل' to "lam", 'م' to "mim", 'ن' to "nun", 'ه' to "ha", 'و' to "waw", 'ي' to "ya", 'ء' to "hamza", 'أ' to "hamza",
        'إ' to "hamza", 'آ' to "hamza", 'ؤ' to "hamza", 'ئ' to "hamza", 'ة' to "tamarbuta", 'ى' to "maqsura",
    )

    private class Unit(val letter: Char, val marks: MutableSet<Char> = mutableSetOf()) {
        val bare: Boolean get() = marks.isEmpty()
    }

    private fun units(word: String): List<Unit> {
        val out = mutableListOf<Unit>()
        for (c in ArabicScript.nfc(word)) when {
            c == TATWEEL || c == JOINER || c == ArabicScript.CIRCLE -> Unit
            // Un signe montré seul (« ◌َ ») : aucune lettre ne le porte.
            c in MARKS -> (out.lastOrNull() ?: Unit(ArabicScript.CIRCLE).also { out += it }).marks.add(c)
            else -> out += Unit(c)
        }
        return out
    }

    /** Combien de lettres dans [ar], signes et trait d'attache non compris. */
    fun letters(ar: String): Int = ArabicScript.lettersOnly(ar).length

    /** [ar] porte-t-il au moins un signe ? Sans aucun, on ne peut pas le lire à voix haute. */
    fun hasMarks(ar: String): Boolean = ar.any { it in MARKS }

    /**
     * Ce qu'on affiche. Tout seul, `ه` se dessine dans la police de l'app comme une boucle nouée, faite pour les abréviations ; à la fin
     * d'un mot, comme à la main, il est rond. On montre toujours le rond, celui qu'on apprend à tracer.
     */
    fun display(ar: String): String {
        if ('ه' !in ar) return ar
        val out = StringBuilder(ar)
        for (i in ar.indices) {
            if (ar[i] != 'ه') continue
            val before = ar.getOrNull(i - 1)
            val after = (i + 1 until ar.length).firstOrNull { ar[it] !in MARKS }?.let { ar[it] }
            val alone = (before == null || before == ' ') && (after == null || after == ' ')
            if (alone) out[i] = ROUND_HA
        }
        return out.toString()
    }

    /** Lettres et signes qu'il faut connaître pour lire [text] (un mot, ou plusieurs séparés par des espaces). */
    fun needs(text: String): Set<String> {
        val words = text.split(' ').map { w -> w.filter { it !in "،؟.!؛:«»" } }.filter { it.isNotEmpty() }
        return words.flatMapIndexed { i, w -> word(w, first = i == 0) }.toSet()
    }

    private fun word(word: String, first: Boolean): Set<String> {
        val u = units(word)
        val out = mutableSetOf<String>()
        if (ArabicScript.lettersOnly(word) in ALLAH) return setOf("allah")
        if (u.size == 1 && u[0].letter == 'ا') return setOf("alif")
        // L'article, seul ou collé derrière une petite lettre (وَالْبَيْتُ).
        val article = u.indices.firstOrNull { i -> i <= 1 && u[i].letter == 'ا' && u[i].bare && i + 1 < u.size && u[i + 1].letter == 'ل' && (SUKUN in u[i + 1].marks || u[i + 1].bare) }
        for ((i, x) in u.withIndex()) {
            val before = u.getOrNull(i - 1)
            when {
                article != null && (i == article || i == article + 1) -> {
                    val sun = SHADDA in (u.getOrNull(article + 2)?.marks ?: emptySet<Char>())
                    out += if (sun) "article_soleil" else "article_lune"
                    if (!first) out += "liaison"
                }
                x.letter == ArabicScript.CIRCLE -> Unit
                x.letter == 'ا' && i == 0 -> out += "liaison"
                x.letter == 'ا' && x.bare && before != null && TANWIN_AN in before.marks -> out += "alif"
                x.letter == 'ا' && x.bare && before != null && FATHA in before.marks -> {
                    out += "alif"
                    out += "a_long"
                }
                x.letter == 'ا' && x.bare && before != null && (before.letter == 'و') -> out += "alif"
                x.letter == 'ى' && before != null && TANWIN_AN in before.marks -> out += "maqsura"
                x.letter == 'و' && x.bare && before != null && DAMMA in before.marks -> {
                    out += "waw"
                    out += "ou_long"
                }
                x.letter == 'ي' && x.bare && before != null && KASRA in before.marks -> {
                    out += "ya"
                    out += "i_long"
                }
                x.letter == 'و' && SUKUN in x.marks && before != null && FATHA in before.marks -> {
                    out += "waw"
                    out += "aw"
                }
                x.letter == 'ي' && SUKUN in x.marks && before != null && FATHA in before.marks -> {
                    out += "ya"
                    out += "ay"
                }
                else -> {
                    out += LETTERS[x.letter] ?: "?${x.letter}"
                    if (SUKUN in x.marks) out += "sukun"
                }
            }
            if (SHADDA in x.marks && !(article != null && i == article + 2)) {
                out += when {
                    KASRA in x.marks || TANWIN_IN in x.marks -> "shadda_i"
                    DAMMA in x.marks || TANWIN_UN in x.marks -> "shadda_ou"
                    else -> "shadda_a"
                }
            }
            if (FATHA in x.marks) out += "fatha"
            if (DAMMA in x.marks) out += "damma"
            if (KASRA in x.marks) out += "kasra"
            if (TANWIN_UN in x.marks) out += "tanwin_oun"
            if (TANWIN_AN in x.marks) out += "tanwin_an"
            if (TANWIN_IN in x.marks) out += "tanwin_in"
            if (DAGGER in x.marks) out += "petit_alif"
        }
        // لَا se voit comme une lettre double, mais se lit avec le lām et l'alif.
        return out
    }
}
