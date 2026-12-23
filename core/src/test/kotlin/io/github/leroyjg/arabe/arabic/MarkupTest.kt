package io.github.leroyjg.arabe.arabic

import io.github.leroyjg.arabe.arabic.Markup.Segment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MarkupTest {

    @Test
    fun `texte français avec arabe et gras`() {
        val p = Markup.parse("{ar|هٰذَا} est un **nom démonstratif** ({ar|اِسْمُ إِشَارَةٍ}).")
        assertEquals(emptyList(), p.errors)
        assertEquals(
            listOf(
                Segment("هٰذَا", arabic = true, bold = false),
                Segment(" est un ", arabic = false, bold = false),
                Segment("nom démonstratif", arabic = false, bold = true),
                Segment(" (", arabic = false, bold = false),
                Segment("اِسْمُ إِشَارَةٍ", arabic = true, bold = false),
                Segment(").", arabic = false, bold = false),
            ),
            p.segments,
        )
    }

    @Test
    fun `arabe en gras`() {
        val p = Markup.parse("**{ar|ذٰلِكَ}**")
        assertEquals(listOf(Segment("ذٰلِكَ", arabic = true, bold = true)), p.segments)
    }

    @Test
    fun `des passages arabes qui se suivent se lisent de droite a gauche`() {
        assertEquals(
            listOf(
                Segment("la racine ", arabic = false, bold = false),
                Segment("ك ت ب", arabic = true, bold = false),
                Segment(".", arabic = false, bold = false),
            ),
            Markup.parse("la racine {ar|ك} {ar|ت} {ar|ب}.").segments,
        )
        assertEquals(listOf(Segment("اِسْمِي\u00A0مُنِيرٌ", arabic = true, bold = false)), Markup.parse("{ar|اِسْمِي}\u00A0{ar|مُنِيرٌ}").segments)
    }

    @Test
    fun `une virgule, un signe ou du gras separent les passages arabes`() {
        fun arabic(text: String) = Markup.parse(text).segments.filter { it.arabic }.map { it.text }
        assertEquals(listOf("ك", "ت"), arabic("{ar|ك}, {ar|ت}"))
        assertEquals(listOf("لِ", "كَ"), arabic("{ar|لِ} + {ar|كَ}"))
        assertEquals(listOf("كَتَبَ", "يَكْتُبُ"), arabic("{ar|كَتَبَ} → {ar|يَكْتُبُ}"))
        assertEquals(listOf("ذٰلِكَ", "هٰذَا"), arabic("**{ar|ذٰلِكَ}** {ar|هٰذَا}"))
        assertEquals(listOf("ك", "ت"), Markup.parse("{ar|ك} {ar|ت}", joinArabic = false).segments.filter { it.arabic }.map { it.text })
    }

    @Test
    fun `erreurs de balisage`() {
        assertTrue(Markup.parse("{ar|هٰذَا").errors.isNotEmpty())
        assertTrue(Markup.parse("{ar|}").errors.isNotEmpty())
        assertTrue(Markup.parse("un } isolé").errors.isNotEmpty())
        assertTrue(Markup.parse("**gras").errors.isNotEmpty())
        assertTrue(Markup.parse("arabe هٰذَا nu").errors.isNotEmpty())
        assertTrue(Markup.parse("{fr|bonjour}").errors.isNotEmpty())
    }
}
