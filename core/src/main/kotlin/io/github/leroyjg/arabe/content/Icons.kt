package io.github.leroyjg.arabe.content

/**
 * Icônes que le contenu peut utiliser (`icon` d'un élément, `context.icon` d'un exercice).
 * Chaque nom a une image dans l'app (un test le vérifie).
 */
object Icons {
    val NAMES: Set<String> = setOf(
        "house", "mosque", "door", "book", "pen", "key", "bed", "chair", "shirt", "star",
        "doctor", "boy", "man", "student", "teacher", "dog", "cat", "rooster", "donkey", "horse", "camel",
        "rock", "milk", "moon", "sun", "water", "bread", "meal", "meat", "fish", "flower",
        "eye", "mouth", "hand",
        "books", "pointing", "question", "speech", "shop", "telescope", "puzzle",
        "school", "bath", "toilet", "kitchen", "university", "watch", "kaaba",
        "japan", "france", "china", "india", "philippines", "africa",
        "car", "bag", "notebook", "girl", "elder", "road",
        "bicycle", "spoon", "window", "ear", "nose", "leg", "cow", "farmer", "tea", "hen", "pot",
        "duck", "egg", "tree",
        "airplane", "hotel", "mountain", "sea",
        "circle_red", "circle_green", "circle_blue", "circle_black", "circle_white", "circle_yellow", "cup",
    )

    /** Dessins des astuces (bloc `illustration`), plus larges qu'une image de mot. Chaque nom a son dessin dans l'app (même test). */
    val ILLUSTRATIONS: Set<String> = setOf("tomes", "sarf", "ajroumiya", "petra", "traces", "voyage")

    /**
     * Images qu'on peut prendre l'une pour l'autre : devant un médecin, « un homme » est juste aussi ; le thé est servi
     * dans une tasse. Leurs mots ne se trouvent jamais ensemble dans une question « Qu'est-ce que c'est ? ».
     */
    private val ALIKE: List<Set<String>> = listOf(
        setOf("man", "doctor", "teacher", "farmer", "elder"),
        setOf("man", "boy", "student"),
        setOf("tea", "cup"),
        setOf("sea", "water"),
        setOf("school", "university"),
    )

    /** Images que deux mots de même sens peuvent se partager : une maison et une demeure, une rue et une route. */
    val SHARED: Set<String> = setOf("house", "road")

    /** Les images [a] et [b] peuvent-elles se confondre (ou sont-elles la même) ? */
    fun alike(a: String, b: String): Boolean = a == b || ALIKE.any { a in it && b in it }
}
