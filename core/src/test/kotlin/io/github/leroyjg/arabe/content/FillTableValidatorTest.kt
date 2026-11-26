package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.replaceOnce
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** Le tableau à remplir (`fill_table`) : un écran valide passe, chaque erreur injectée est signalée. */
class FillTableValidatorTest {
    private fun table(vararg overrides: Pair<String, String>): String {
        var s = """
          { "id": "medine-t1.l01.tableau#1", "type": "fill_table",
            "columns": ["الْمَاضِي", "الْمُضَارِعُ", "الْأَمْرُ"],
            "rows": [
              { "cells": [ { "given": "كَتَبَ" }, { "answers": ["يَكْتُبُ"] }, { "answers": ["اُكْتُبْ"] } ], "fr": "écrire" },
              { "cells": [ { "given": "ذَهَبَ" }, { "answers": ["يَذْهَبُ"] }, { "given": "اِذْهَبْ" } ] }
            ],
            "harakat": true, "hint": "Écris le présent et l'impératif." }
        """.trimIndent()
        for ((old, new) in overrides) {
            require(old in s) { "« $old » introuvable" }
            s = s.replace(old, new)
        }
        return s
    }

    /** Copie du contenu où l'activité `tableau` (type grammar) a été ajoutée au chapitre 1 du tome 1. */
    private fun errorsWith(screen: String, activityType: String = "grammar"): List<String> {
        val copy = TestContent.copy()
        try {
            File(copy, "ar/medine-t1/l01/chapter.json").replaceOnce("\"activities\": [\"quiz\"]", "\"activities\": [\"tableau\", \"quiz\"]")
            File(copy, "ar/medine-t1/l01/tableau.json").writeText(
                """{ "id": "medine-t1.l01.tableau", "type": "$activityType", "title": "Tableau", "icon": "star", "screens": [ $screen ] }""",
            )
            return Validator(FileContentSource(copy)).validate("ar").errors.map { it.message }
        } finally {
            copy.deleteRecursively()
        }
    }

    private fun assertError(expected: String, errors: List<String>) =
        assertTrue(errors.any { expected in it }, "« $expected » attendu, erreurs obtenues :\n" + errors.joinToString("\n"))

    @Test
    fun `un tableau valide passe`() {
        val errors = errorsWith(table())
        assertTrue(errors.isEmpty(), errors.joinToString("\n"))
    }

    @Test
    fun `une ligne qui n'a pas une case par colonne est refusée`() =
        assertError("une case par colonne", errorsWith(table("{ \"given\": \"اِذْهَبْ\" }" to "{ \"given\": \"اِذْهَبْ\" }, { \"given\": \"اِذْهَبْ\" }")))

    @Test
    fun `une case ni donnée ni à écrire est refusée`() =
        assertError("given OU answers", errorsWith(table("{ \"given\": \"اِذْهَبْ\" }" to "{ }")))

    @Test
    fun `une case à la fois donnée et à écrire est refusée`() =
        assertError("given OU answers", errorsWith(table("{ \"given\": \"اِذْهَبْ\" }" to "{ \"given\": \"اِذْهَبْ\", \"answers\": [\"اِذْهَبْ\"] }")))

    @Test
    fun `une réponse sans voyelles est refusée quand elles sont obligatoires`() =
        assertError("non vocalisé", errorsWith(table("\"يَذْهَبُ\"" to "\"يذهب\"")))

    @Test
    fun `deux réponses identiques sont refusées`() =
        assertError("réponses en double", errorsWith(table("[\"يَذْهَبُ\"]" to "[\"يَذْهَبُ\", \"يَذْهَبُ\"]")))

    @Test
    fun `une ligne sans case à écrire est refusée`() =
        assertError("au moins une case à écrire", errorsWith(table("{ \"answers\": [\"يَذْهَبُ\"] }" to "{ \"given\": \"يَذْهَبُ\" }")))

    @Test
    fun `une ligne sans case donnée est refusée`() =
        assertError("au moins une case donnée", errorsWith(table(
            "{ \"given\": \"ذَهَبَ\" }" to "{ \"answers\": [\"ذَهَبَ\"] }",
            "{ \"given\": \"اِذْهَبْ\" }" to "{ \"answers\": [\"اِذْهَبْ\"] }",
        )))

    @Test
    fun `un en-tête non vocalisé est refusé`() =
        assertError("non vocalisé", errorsWith(table("\"الْأَمْرُ\"" to "\"الامر\"")))

    @Test
    fun `un tableau est refusé dans un défi noté`() =
        assertError("ne contient que des écrans question ou multi", errorsWith(table(), activityType = "test"))
}
