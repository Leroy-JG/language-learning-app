package io.github.leroyjg.arabe.content

/** Réglage de l'utilisateur pour la langue des consignes (écran Paramètres). */
enum class InstructionSetting {
    /** Selon le palier d'immersion du chapitre. */
    AUTO,

    /** Toujours en français. */
    FRENCH,

    /** Toujours en arabe (avec le français en aide). */
    ARABIC,
}

/** Comment s'affiche la consigne par défaut d'un exercice. */
enum class InstructionStyle {
    /** Français seul. */
    FRENCH,

    /** Arabe en grand, le français juste dessous. */
    BOTH,

    /** Arabe seul ; le français s'ouvre sur un appui. */
    ARABIC,
}

/**
 * Immersion progressive en arabe (voir docs/plan-immersion-arabe-t3.md). Chaque chapitre porte un
 * palier de 0 à 4 (`immersion` dans `chapter.json`) :
 * 0 = comme avant (tout en français), 1 = consigne arabe puis français, 2 à 4 = consigne arabe,
 * français sur un appui. Les paliers 2 à 4 se distinguent par ce que le contenu du chapitre met en
 * arabe (consignes écrites à la main, questions, résumés), pas par l'affichage des consignes par défaut.
 */
object Immersion {
    const val MIN = 0
    const val MAX = 4

    fun styleFor(level: Int, setting: InstructionSetting): InstructionStyle = when (setting) {
        InstructionSetting.FRENCH -> InstructionStyle.FRENCH
        InstructionSetting.ARABIC -> InstructionStyle.ARABIC
        InstructionSetting.AUTO -> when {
            level <= 0 -> InstructionStyle.FRENCH
            level == 1 -> InstructionStyle.BOTH
            else -> InstructionStyle.ARABIC
        }
    }
}
