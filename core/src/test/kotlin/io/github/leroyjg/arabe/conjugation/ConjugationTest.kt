package io.github.leroyjg.arabe.conjugation

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.FileContentSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ConjugationTest {
    private val file: ConjugationFile by lazy {
        val issues = mutableListOf<ContentIssue>()
        val f = Conjugations.load(FileContentSource(TestContent.dir), "ar", issues)
        assertTrue(issues.isEmpty(), issues.toString())
        assertNotNull(f)
    }

    private fun verb(past: String): VerbTable =
        file.verbs.first { Conjugations.canonical(it.past[Person.HUWA.ordinal]) == Conjugations.canonical(past) }

    @Test
    fun `les tableaux sont valides et reliés au cours`() {
        val issues = Conjugations.validate(file, TestContent.course)
        assertTrue(issues.isEmpty(), issues.take(20).joinToString("\n"))
        assertTrue(file.verbs.size > 500)
    }

    @Test
    fun `kataba au passé au présent et à l'impératif`() {
        val v = verb("كَتَبَ")
        assertEquals("كَتَبْتُ", v.form(Tense.PAST, Person.ANA))
        assertEquals("كَتَبُوا", v.form(Tense.PAST, Person.HUM))
        assertEquals("تَكْتُبِينَ", v.form(Tense.PRESENT, Person.ANTI))
        assertEquals("يَكْتُبْنَ", v.form(Tense.PRESENT, Person.HUNNA))
        assertEquals("اُكْتُبُوا", v.form(Tense.IMPERATIVE, Person.ANTUM))
        assertEquals(null, v.form(Tense.IMPERATIVE, Person.HUWA))
    }

    @Test
    fun `les familles de verbes du tome 2`() {
        assertEquals("قُلْتُ", verb("قَالَ").form(Tense.PAST, Person.ANA))
        assertEquals("قُلْ", verb("قَالَ").form(Tense.IMPERATIVE, Person.ANTA))
        assertEquals("يَجِدُ", verb("وَجَدَ").form(Tense.PRESENT, Person.HUWA))
        assertEquals("تَدْعِينَ", verb("دَعَا").form(Tense.PRESENT, Person.ANTI))
        assertEquals("نَسُوا", verb("نَسِيَ").form(Tense.PAST, Person.HUM))
        assertEquals("رَدَدْتُ", verb("رَدَّ").form(Tense.PAST, Person.ANA))
        assertEquals(listOf("اُرْدُدْ"), verb("رَدَّ").variants(Tense.IMPERATIVE, Person.ANTA))
        assertEquals("آكُلُ", verb("أَكَلَ").form(Tense.PRESENT, Person.ANA))
        assertEquals("كُلْ", verb("أَكَلَ").form(Tense.IMPERATIVE, Person.ANTA))
        assertEquals("يَسْكُنَّ", verb("سَكَنَ").form(Tense.PRESENT, Person.HUNNA))
        assertEquals(null, verb("كَادَ").imperative)
    }

    @Test
    fun `une forme mal écrite est refusée`() {
        assertTrue(Conjugations.isVocalizedForm("كَتَبَ"))
        assertTrue(!Conjugations.isVocalizedForm("كتب"))
        assertTrue(!Conjugations.isVocalizedForm("kataba"))
        assertEquals(Conjugations.canonical("رَدَّ"), Conjugations.canonical("رَدَّ"))
    }
}
