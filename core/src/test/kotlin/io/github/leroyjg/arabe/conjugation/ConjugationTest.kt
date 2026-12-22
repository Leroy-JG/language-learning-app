package io.github.leroyjg.arabe.conjugation

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioNeed
import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.DialogueScreen
import io.github.leroyjg.arabe.content.FileContentSource
import io.github.leroyjg.arabe.content.GlossTag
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
    fun `chaque forme d'un tableau est dans la liste des audios à enregistrer`() {
        val course = TestContent.course
        val recorded = Conjugations.recorded(file, course).mapTo(mutableSetOf()) { Audio.path(course, it) }
        assertTrue(recorded.size > 15_000, "${recorded.size} formes")
        // Le chemin que cherche l'app quand on touche une forme.
        fun path(form: String) = Audio.path(course, AudioNeed(ArabicScript.nfc(form), course.file.defaultVoice))
        for (v in file.verbs) for (t in Tense.entries) for (p in Person.entries) {
            v.form(t, p)?.let { assertTrue(path(it) in recorded, "${v.item} $t $p") }
        }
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

    private val index by lazy { ConjugationIndex(file) }

    @Test
    fun `ce qui marque la personne est séparé du radical`() {
        fun parts(past: String, tense: Tense, person: Person) =
            ConjugationIndex.parts(verb(past).form(tense, person)!!, tense, person)
        assertEquals(FormParts("تَ", "كْتُبِ", "ينَ"), parts("كَتَبَ", Tense.PRESENT, Person.ANTI))
        assertEquals(FormParts("", "كَتَبَ", ""), parts("كَتَبَ", Tense.PAST, Person.HUWA))
        assertEquals(FormParts("", "كَتَبُ", "وا"), parts("كَتَبَ", Tense.PAST, Person.HUM))
        assertEquals(FormParts("", "اُكْتُبِ", "ي"), parts("كَتَبَ", Tense.IMPERATIVE, Person.ANTI))
        assertEquals(FormParts("آ", "كُلُ", ""), parts("أَكَلَ", Tense.PRESENT, Person.ANA))
        // Coupée puis recollée, chaque forme reste la même.
        for (v in file.verbs) for (t in Tense.entries) for (p in Person.entries) {
            val form = v.form(t, p) ?: continue
            val cut = ConjugationIndex.parts(form, t, p)
            assertEquals(form, cut.prefix + cut.stem + cut.suffix)
            assertTrue(cut.stem.isNotEmpty(), form)
        }
    }

    @Test
    fun `un mot de dialogue retrouve son verbe`() {
        fun past(word: String, tags: String) = index.ofGloss(word, tags)?.verb?.past?.get(Person.HUWA.ordinal)?.let(Conjugations::canonical)
        val kataba = Conjugations.canonical("كَتَبَ")
        assertEquals(kataba, past("تَكْتُبُ", "v present 2 m sg nom"))
        assertEquals(kataba, past("وَسَأَكْتُبُهَا", "v present 1 sg nom"))
        assertEquals(kataba, past("يَكْتُبُوا", "v present 3 m pl acc"))
        assertEquals(kataba, past("كَتَبُوهُ", "v passe 3 m pl"))
        assertEquals(kataba, past("اكْتُبْ", "v imp 2 m sg"))
        assertEquals(Conjugations.canonical("قَالَ"), past("يَقُلْ", "v present 3 m sg jus"))
        assertEquals(Conjugations.canonical("كَانَ"), past("يَكُنْ", "v present 3 m sg jus"))
        assertEquals(VerbForm(verb("أَحَبَّ"), Tense.PRESENT, Person.ANA), index.ofGloss("أُحِبُّكَ", "v present 1 sg"))
        assertEquals(null, past("كُتِبَ", "v passe passif 3 m sg"))
        assertEquals(null, past("كِتَابٌ", "n m sg nom"))
    }

    @Test
    fun `la plupart des verbes actifs des dialogues ont leur tableau`() {
        val lines = TestContent.course.activities.flatMap { it.screens }.filterIsInstance<DialogueScreen>().flatMap { it.lines }
        val verbs = lines.flatMap { l -> l.glosses.map { GlossTag.spoken(l.words[it.w]) to it.tags } }
            .filter { (_, tags) -> GlossTag.parse(tags).orEmpty().let { GlossTag.VERB in it && GlossTag.PASSIVE !in it } }
        val missing = verbs.filter { (w, tags) -> index.ofGloss(w, tags) == null }
        assertTrue(missing.size * 5 < verbs.size, "${missing.size} sans tableau sur ${verbs.size}")
    }

    @Test
    fun `une forme s'ouvre avec la leçon qui l'enseigne`() {
        val course = TestContent.course
        for (v in file.verbs) for (t in Tense.entries) for (p in Person.entries) {
            ConjugationUnlock.lessons(v, t, p).forEach { assertNotNull(course.activity(it), it) }
        }
        val kataba = verb("كَتَبَ")
        val start = ConjugationUnlock(course, emptySet())
        assertTrue(start.isOpen(kataba, Tense.PAST, Person.HUWA))
        assertTrue(!start.isOpen(kataba, Tense.PAST, Person.ANA))
        assertEquals("medine-t2.l02.grammar-4", start.missingLesson(kataba, Tense.PAST, Person.ANA)?.id)
        val afterPast = ConjugationUnlock(course, setOf("medine-t2.l02.grammar-4"))
        assertTrue(afterPast.isOpen(kataba, Tense.PAST, Person.ANTUMA))
        assertTrue(!afterPast.isOpen(kataba, Tense.PRESENT, Person.HUWA))
        assertTrue(afterPast.isOpen(verb("قَالَ"), Tense.PAST, Person.HUM))
        assertTrue(!afterPast.isOpen(verb("قَالَ"), Tense.PAST, Person.ANA))
        // Aller plus loin ouvre tout ce qui précède.
        val tome3 = ConjugationUnlock(course, setOf("medine-t3.l01.grammar-1"))
        assertTrue(file.verbs.all { v -> Tense.entries.all { t -> Person.entries.all { tome3.isOpen(v, t, it) } } })
        assertTrue(tome3.familiesKnown && !afterPast.familiesKnown)
    }

    @Test
    fun `la famille qui change la conjugaison`() {
        assertEquals(VerbFamily.AJWAF, ConjugationUnlock.weakness(verb("قَالَ")))
        assertEquals(VerbFamily.AJWAF, ConjugationUnlock.weakness(verb("أَرَادَ")))
        assertEquals(VerbFamily.MITHAL, ConjugationUnlock.weakness(verb("وَجَدَ")))
        assertEquals(VerbFamily.MUDAAF, ConjugationUnlock.weakness(verb("رَدَّ")))
        assertEquals(VerbFamily.NAQIS, ConjugationUnlock.weakness(verb("دَعَا")))
        assertEquals(null, ConjugationUnlock.weakness(verb("حَاوَلَ")))
        assertEquals(null, ConjugationUnlock.weakness(verb("كَتَبَ")))
    }

    @Test
    fun `une forme mal écrite est refusée`() {
        assertTrue(Conjugations.isVocalizedForm("كَتَبَ"))
        assertTrue(!Conjugations.isVocalizedForm("كتب"))
        assertTrue(!Conjugations.isVocalizedForm("kataba"))
        assertEquals(Conjugations.canonical("رَدَّ"), Conjugations.canonical("رَدَّ"))
    }
}
