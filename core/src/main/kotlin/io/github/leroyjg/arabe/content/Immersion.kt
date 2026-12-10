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
 * Immersion progressive en arabe (voir docs/plan-immersion-arabe-t3.md et docs/plan-immersion-arabe-t4.md).
 * Chaque chapitre porte un palier de 0 à 7 (`immersion` dans `chapter.json`) :
 * 0 = comme avant (tout en français), 1 = consigne arabe puis français, 2 à 7 = consigne arabe,
 * français sur un appui. Les paliers 2 à 4 se distinguent par ce que le contenu du chapitre met en
 * arabe (consignes écrites à la main, questions, résumés), pas par l'affichage des consignes par défaut.
 *
 * Le palier 5 (tome 4, « les règles en arabe ») ajoute les **rappels de règles** en arabe : un bloc
 * `rappel` d'astuce s'ouvre en arabe, le français derrière le bouton « FR » ([rulesInArabic]). Les
 * paliers 6 (les mots en arabe) et 7 (le français seulement si besoin) viennent aux étapes B et C du plan.
 *
 * Le palier 6 (étape B, « les mots en arabe ») montre sur la carte d'un mot, avant la traduction française,
 * ses synonymes, ses contraires et son pluriel en arabe ([wordsInArabic]).
 *
 * Le palier 7 (étape C, « le français seulement si besoin ») ajoute la **correction** : la réponse juste
 * reste affichée en arabe, et l'explication française s'ouvre sur un bouton « Pourquoi ? »
 * ([explanationOnDemand]). Les autres blocs qui ont un équivalent arabe (consignes, rappels, résumés,
 * énoncés des questions) gardent leur français derrière « FR » depuis les paliers précédents.
 */
object Immersion {
    const val MIN = 0
    const val MAX = 7

    /** Premier palier où les rappels de règles (blocs `rappel`) s'ouvrent en arabe. */
    const val RULES_IN_ARABIC_FROM = 5

    /** Premier palier où la carte d'un mot montre d'abord l'arabe (synonymes, contraires, pluriel), puis le français. */
    const val WORDS_IN_ARABIC_FROM = 6

    fun styleFor(level: Int, setting: InstructionSetting): InstructionStyle = when (setting) {
        InstructionSetting.FRENCH -> InstructionStyle.FRENCH
        InstructionSetting.ARABIC -> InstructionStyle.ARABIC
        InstructionSetting.AUTO -> when {
            level <= 0 -> InstructionStyle.FRENCH
            level == 1 -> InstructionStyle.BOTH
            else -> InstructionStyle.ARABIC
        }
    }

    /** Les rappels de règles s'ouvrent-ils en arabe (le français sur un appui) ou en français ? */
    fun rulesInArabic(level: Int, setting: InstructionSetting): Boolean = when (setting) {
        InstructionSetting.FRENCH -> false
        InstructionSetting.ARABIC -> true
        InstructionSetting.AUTO -> level >= RULES_IN_ARABIC_FROM
    }

    /** Premier palier où l'explication d'une correction (en français) s'ouvre sur un bouton « Pourquoi ? ». */
    const val EXPLANATION_ON_DEMAND_FROM = 7

    /** La carte d'un mot montre-t-elle d'abord ses synonymes, contraires et pluriel en arabe, puis le français ? */
    fun wordsInArabic(level: Int, setting: InstructionSetting): Boolean = when (setting) {
        InstructionSetting.FRENCH -> false
        InstructionSetting.ARABIC -> true
        InstructionSetting.AUTO -> level >= WORDS_IN_ARABIC_FROM
    }

    /**
     * Palier du chapitre où un mot (ou une phrase) est présenté. Une séance de vocabulaire mélange des mots de
     * plusieurs chapitres : chaque exercice y suit le palier du chapitre d'origine de son mot (0 si le mot est
     * inconnu).
     */
    fun levelOfItem(course: Course, itemId: String): Int =
        (course.chapterOfItem(itemId)?.file?.immersion ?: MIN).coerceIn(MIN, MAX)

    /** L'explication d'une correction s'ouvre-t-elle sur un bouton « Pourquoi ? » (au lieu d'être affichée d'office) ? */
    fun explanationOnDemand(level: Int, setting: InstructionSetting): Boolean = when (setting) {
        InstructionSetting.FRENCH -> false
        InstructionSetting.ARABIC -> true
        InstructionSetting.AUTO -> level >= EXPLANATION_ON_DEMAND_FROM
    }
}
