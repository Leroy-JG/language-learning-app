package io.github.leroyjg.arabe.reading

/** Les deux sens d'une carte : voir une forme et dire son son, ou entendre un son et retrouver ce qui l'écrit. */
enum class CardSide { SEE, HEAR }

/** Une carte de Réviser les lettres. */
data class ReadingCard(
    val key: String,
    val side: CardSide,
    /** La lettre et sa forme (sens « voir »), ou la lettre seule (sens « entendre »). */
    val letter: Letter? = null,
    val form: LetterForm? = null,
    val sign: Sign? = null,
) {
    /** Deux cartes de la même famille ne tombent jamais le même jour : la première donnerait la réponse de la seconde. */
    val family: String get() = letter?.id ?: sign!!.id
}

/** Toutes les cartes du cours, et la leçon qui ouvre chacune. */
class ReadingDeck(course: ReadingCourse) {
    val cards: Map<String, ReadingCard> = buildMap {
        for (letter in course.letters) {
            for (form in letter.forms) {
                val key = "$SEE${letter.id}.${form.id}"
                put(key, ReadingCard(key, CardSide.SEE, letter = letter, form = form))
            }
            val key = "$HEAR${letter.id}"
            put(key, ReadingCard(key, CardSide.HEAR, letter = letter))
        }
        for (sign in course.signs) {
            put("$SEE${sign.id}", ReadingCard("$SEE${sign.id}", CardSide.SEE, sign = sign))
            if (sign.ear) put("$HEAR${sign.id}", ReadingCard("$HEAR${sign.id}", CardSide.HEAR, sign = sign))
        }
    }

    fun card(key: String): ReadingCard? = cards[key]

    companion object {
        const val PREFIX = "lire:"
        const val SEE = "lire:voir:"
        const val HEAR = "lire:ouir:"
    }
}
