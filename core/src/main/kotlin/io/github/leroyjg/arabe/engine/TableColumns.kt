package io.github.leroyjg.arabe.engine

/**
 * Largeurs des colonnes d'un tableau (marges comprises), pour qu'aucun mot ne soit coupé en deux. [margin] : les marges
 * d'une case, gauche et droite ; [scale] : taille à donner aux textes (1 : leur taille normale). Si même en rapetissant un peu les mots ne tiennent pas côte à côte, [scrolls] est vrai : le
 * tableau est plus large que l'écran et défile sur le côté.
 */
class TableColumns private constructor(val widths: List<Float>, val margin: Float, val scale: Float, val scrolls: Boolean) {
    val total: Float get() = widths.sum()

    /** Vrai si ce tableau ne perd rien sur [other] : ni des textes plus petits, ni des marges plus étroites, ni un défilement. */
    fun asReadableAs(other: TableColumns): Boolean = !scrolls && scale >= other.scale && margin >= other.margin

    /**
     * Ce que demandent les textes à une taille donnée : pour chaque colonne, la largeur de son mot le plus long ([words])
     * et celle de son texte le plus long écrit sur une seule ligne ([lines]).
     */
    class Needs(val words: List<Float>, val lines: List<Float>) {
        init {
            require(words.isNotEmpty() && words.size == lines.size)
        }
    }

    companion object {
        /** Tailles essayées, l'une après l'autre. On s'arrête là : plus petits, les textes seraient pénibles à lire. */
        val SCALES = listOf(1f, 0.95f, 0.9f, 0.86f, 0.82f)

        /**
         * [measure] mesure les textes à une taille ; [margins] : les marges d'une case (gauche et droite), de la plus large
         * à la plus étroite, celle-ci ne servant qu'en dernier recours ; [available] : la place disponible. Toutes les
         * largeurs sont dans la même unité.
         */
        fun plan(margins: List<Float>, available: Float, measure: (scale: Float) -> Needs): TableColumns {
            var needs = measure(SCALES.first())
            fun fits(margin: Float) = needs.words.sum() + margin * needs.words.size <= available
            fun fitted(margin: Float, scale: Float) =
                TableColumns(share(needs, available - margin * needs.words.size).map { it + margin }, margin, scale, false)
            for (scale in SCALES) {
                if (scale != SCALES.first()) needs = measure(scale)
                if (fits(margins.first())) return fitted(margins.first(), scale)
            }
            margins.drop(1).firstOrNull { fits(it) }?.let { return fitted(it, SCALES.last()) }
            return TableColumns(needs.words.map { it + margins.first() }, margins.first(), SCALES.last(), true)
        }

        /** Partage [room] entre les colonnes, chacune gardant au moins son mot le plus long. */
        private fun share(needs: Needs, room: Float): List<Float> {
            val n = needs.words.size
            // Tout tient dans des colonnes égales : c'est ce qui se lit le mieux.
            if (needs.lines.all { it <= room / n }) return List(n) { room / n }
            // Tout tient sur une ligne, mais pas à largeurs égales : le reste est partagé.
            val spare = room - needs.lines.sum()
            if (spare >= 0f) return needs.lines.map { it + spare / n }
            // Il faut aller à la ligne : la place qui reste va aux colonnes qui ont le plus à écrire.
            val wishes = needs.lines.zip(needs.words) { line, word -> (line - word).coerceAtLeast(0f) }
            val left = room - needs.words.sum()
            return needs.words.mapIndexed { i, word -> word + left * wishes[i] / wishes.sum() }
        }
    }
}
