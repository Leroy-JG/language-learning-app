package io.github.leroyjg.arabe.content

private val VOWEL_WORDS = Regex("voyelle|kasra|fat[hḥ]a|[dḍ]amma|souko[uū]n|chadda|[hḥ]arak[aā]t|tanw[iī]n", RegexOption.IGNORE_CASE)

private fun mentionsVowels(vararg texts: String?): Boolean = texts.any { it != null && VOWEL_WORDS.containsMatchIn(it) }

/**
 * Un écran dont la réponse dépend des voyelles ne doit jamais les perdre, même quand l'élève a choisi de les masquer
 * (réglage « Afficher les voyelles ») : « quelle voyelle porte la 2ᵉ lettre ? », « une kasra / une damma », une saisie
 * ou un tableau aux voyelles obligatoires (`harakat`). Sans elles, deux formes qui ne diffèrent que par une voyelle
 * (`فَعِلَ` / `فَعُلَ`) s'écrivent pareil et l'exercice n'a plus de réponse.
 *
 * Le critère est le texte français de l'écran (consigne, énoncé, aide, choix) ou le champ `harakat`. Une activité entière
 * peut aussi le demander avec [ActivityFile.keepHarakat].
 */
fun Screen.needsHarakat(): Boolean = when (this) {
    is FillTableScreen -> harakat || mentionsVowels(instruction, hint)
    // Les marques de l'iʿrāb sont des voyelles : l'analyse ne les perd jamais.
    is AnalysisScreen -> true
    is TypingScreen -> harakat || mentionsVowels(instruction, hint)
    is QuestionScreen -> mentionsVowels(instruction, prompt.fr, hint, *choices.map { it.fr }.toTypedArray())
    is MultiScreen -> mentionsVowels(instruction, prompt.fr, hint, *choices.map { it.fr }.toTypedArray())
    is TrueFalseScreen -> mentionsVowels(instruction, statement.fr)
    is SortScreen -> mentionsVowels(instruction, *categories.map { it.fr }.toTypedArray())
    is SpotScreen -> mentionsVowels(instruction, fr)
    is FillGapScreen -> mentionsVowels(instruction, fr)
    is OrderScreen -> mentionsVowels(instruction, fr)
    is McqScreen -> mentionsVowels(instruction)
    is MatchScreen -> mentionsVowels(instruction)
    else -> false
}
