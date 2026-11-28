package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.replaceOnce
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** L'analyse d'une phrase (`analysis`) : un écran valide passe, chaque erreur injectée est signalée. */
class AnalysisValidatorTest {
    private fun analysis(vararg overrides: Pair<String, String>): String {
        var s = """
          { "id": "medine-t1.l01.analyse#1", "type": "analysis",
            "words": ["جَاءَ", "مُوسَى"], "fr": "Moïse est venu.",
            "targets": [ { "word": 1, "fr": "Moïse : sujet du verbe, au nominatif.", "steps": [
              { "ask": { "ar": "الْوَظِيفَةُ", "fr": "la fonction" },
                "choices": [ { "ar": "مَفْعُولٌ بِهِ", "fr": "complément d'objet" }, { "ar": "فَاعِلٌ", "fr": "sujet du verbe" } ], "answer": 1 },
              { "ask": { "ar": "الْإِعْرَابُ", "fr": "le cas" }, "lead": "وَعَلَامَةُ رَفْعِهِ",
                "choices": [ { "ar": "الضَّمَّةُ", "fr": "la damma" }, { "ar": "الْفَتْحَةُ", "fr": "la fatha" }, { "ar": "الْكَسْرَةُ", "fr": "la kasra" } ], "answer": 0 }
            ] } ] }
        """.trimIndent()
        for ((old, new) in overrides) {
            require(old in s) { "« $old » introuvable" }
            s = s.replace(old, new)
        }
        return s
    }

    private fun errorsWith(screen: String, activityType: String = "grammar"): List<String> {
        val copy = TestContent.copy()
        try {
            File(copy, "ar/medine-t1/l01/chapter.json").replaceOnce("\"activities\": [\"quiz\"]", "\"activities\": [\"analyse\", \"quiz\"]")
            File(copy, "ar/medine-t1/l01/analyse.json").writeText(
                """{ "id": "medine-t1.l01.analyse", "type": "$activityType", "title": "Analyse", "icon": "star", "screens": [ $screen ] }""",
            )
            return Validator(FileContentSource(copy)).validate("ar").errors.map { it.message }
        } finally {
            copy.deleteRecursively()
        }
    }

    private fun assertError(expected: String, errors: List<String>) =
        assertTrue(errors.any { expected in it }, "« $expected » attendu, erreurs obtenues :\n" + errors.joinToString("\n"))

    @Test
    fun `une analyse valide passe`() {
        val errors = errorsWith(analysis())
        assertTrue(errors.isEmpty(), errors.joinToString("\n"))
    }

    @Test
    fun `une réponse hors bornes est refusée`() =
        assertError("answer hors bornes", errorsWith(analysis("\"answer\": 1" to "\"answer\": 5")))

    @Test
    fun `un mot à analyser hors de la phrase est refusé`() =
        assertError("word hors bornes", errorsWith(analysis("\"word\": 1" to "\"word\": 4")))

    @Test
    fun `un mot de la phrase avec une espace est refusé`() =
        assertError("sans espace", errorsWith(analysis("\"جَاءَ\"" to "\"جَاءَ مُوسَى\"")))

    @Test
    fun `une pastille non vocalisée est refusée`() =
        assertError("non vocalisé", errorsWith(analysis("\"الضَّمَّةُ\"" to "\"الضمة\"")))

    @Test
    fun `deux pastilles identiques sont refusées`() =
        assertError("pastilles en double", errorsWith(analysis("\"الْفَتْحَةُ\"" to "\"الضَّمَّةُ\"")))

    @Test
    fun `le français donné à une partie des pastilles seulement est refusé`() =
        assertError("toutes les pastilles de l'étape ou à aucune", errorsWith(analysis("{ \"ar\": \"الْكَسْرَةُ\", \"fr\": \"la kasra\" }" to "{ \"ar\": \"الْكَسْرَةُ\" }")))

    @Test
    fun `un mot à une seule étape est refusé`() {
        val oneStep = """
          { "id": "medine-t1.l01.analyse#1", "type": "analysis",
            "words": ["جَاءَ", "مُوسَى"], "fr": "Moïse est venu.",
            "targets": [ { "word": 1, "fr": "Moïse : sujet du verbe.", "steps": [
              { "ask": { "ar": "الْوَظِيفَةُ" }, "choices": [ { "ar": "فَاعِلٌ" }, { "ar": "مَفْعُولٌ بِهِ" } ], "answer": 0 }
            ] } ] }
        """.trimIndent()
        assertError("2 à 5 étapes", errorsWith(oneStep))
    }

    @Test
    fun `une analyse est refusée dans un défi noté`() =
        assertError("ne contient que des écrans question ou multi", errorsWith(analysis(), activityType = "test"))
}
