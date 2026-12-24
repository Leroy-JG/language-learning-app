package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.engine.ExerciseFactory
import io.github.leroyjg.arabe.review.ReviewPlanner
import io.github.leroyjg.arabe.review.ReviewScheduler
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Les mots de même sens : l'un et l'autre sont justes, et ils ne sont jamais proposés ensemble. */
class MeaningsTest {
    private val course = TestContent.course
    private val meanings = course.meanings
    private val factory = ExerciseFactory(course, CourseIndex(course))

    private fun word(ar: String): Item = course.itemsById.values.first { it.ar == ar && it.kind == ItemKind.WORD }

    private fun ask(ar: String) = factory.typing(TypingScreen(id = "x", ask = TypingAsk.FR, item = word(ar).id))

    @Test
    fun `un autre mot de meme traduction est juste aussi`() {
        for ((asked, written) in listOf("جَنَّةٌ" to "حَدِيقَةٌ", "حَدِيقَةٌ" to "جَنَّةٌ", "جَلَسَ" to "قَعَدَ", "أَمَامَ" to "قُدَّامَ", "مَشَى" to "سَارَ", "سَارَ" to "مَشَى")) {
            val result = ask(asked).check(written)
            assertEquals(AnswerMatcher.Verdict.CORRECT_WITH_REMARK, result.verdict, "$asked demandé, $written écrit")
            assertTrue(AnswerMatcher.Remark.OTHER_WORD in result.remarks)
            // La correction montre le mot demandé : c'est lui qu'on apprend.
            assertEquals(asked, result.expected)
        }
    }

    /** « le jeûne » : صَوْمٌ, le mot du dictionnaire, et الصَّوْمُ, avec l'article comme en français. */
    @Test
    fun `un mot traduit avec le la ou les accepte aussi l'article`() {
        for ((asked, written) in listOf("صَوْمٌ" to "الصَّوْمُ", "رَغْبَةٌ" to "الرغبة", "عَطَشٌ" to "الْعَطَشُ", "إِلْحَاقٌ" to "الإلحاق")) {
            assertTrue(ask(asked).check(written).accepted, "$asked demandé, $written écrit")
        }
        // Un pays n'a pas d'article en arabe, et « un livre » n'est pas « le livre ».
        assertFalse(ask("فَرَنْسَا").check("الفرنسا").accepted)
        assertFalse(ask("كِتَابٌ").check("الْكِتَابُ").accepted)
    }

    @Test
    fun `le mot demande est juste sans remarque et un mot sans rapport reste faux`() {
        assertEquals(AnswerMatcher.Verdict.CORRECT, ask("جَنَّةٌ").check("جنة").verdict)
        assertEquals(AnswerMatcher.Verdict.WRONG, ask("جَنَّةٌ").check("كتاب").verdict)
    }

    @Test
    fun `dans une dictee seul le mot entendu est juste`() {
        val prepared = factory.typing(TypingScreen(id = "x", ask = TypingAsk.AUDIO, item = word("جَنَّةٌ").id))
        assertEquals(AnswerMatcher.Verdict.WRONG, prepared.check("حَدِيقَةٌ").verdict)
    }

    /** Tous les mots du cours : celui qui partage exactement la même traduction est toujours accepté. */
    @Test
    fun `aucun mot de meme traduction n'est refuse dans tout le cours`() {
        val groups = course.itemsById.values.filter { it.review }.groupBy { it.fr.trim() }.filter { it.value.size > 1 }
        assertTrue(groups.size > 20)
        for ((fr, words) in groups) for (a in words) for (b in words) {
            if (a.id == b.id) continue
            val prepared = factory.typing(TypingScreen(id = "x", ask = TypingAsk.FR, item = a.id))
            assertTrue(prepared.check(b.ar).accepted, "« $fr » : ${b.ar} refusé quand ${a.ar} est demandé")
        }
    }

    @Test
    fun `des mots de sens voisin se reconnaissent`() {
        for ((a, b) in listOf("إِزَاءَ" to "تِلْقَاءَ", "حِذَاءَ" to "إِزَاءَ", "عَدَا" to "خَلَا", "صَارَ" to "أَصْبَحَ", "قَمْحٌ" to "بُرٌّ", "لَبِثَ" to "مَكَثَ", "طَفِقَ" to "شَرَعَ", "خَشْيَةٌ" to "رَهْبَةٌ", "أَنْبَأَ" to "خَبَّرَ")) {
            assertTrue(meanings.close(word(a), word(b)), "$a et $b")
        }
    }

    /** Un voisin (« un docteur » et « un médecin ») n'est jamais proposé à côté, mais il ne vaut pas la bonne réponse. */
    @Test
    fun `un mot voisin est ecarte des choix sans etre accepte`() {
        for ((a, b) in listOf("دُكْتُورٌ" to "طَبِيبٌ", "عَمِلَ" to "فَعَلَ", "نَصَرَ" to "سَاعَدَ", "عِلَاجٌ" to "دَوَاءٌ", "حَدَّثَ" to "خَبَّرَ")) {
            assertTrue(meanings.close(word(a), word(b)) && meanings.close(word(b), word(a)), "$a et $b")
            assertEquals(AnswerMatcher.Verdict.WRONG, ask(a).check(b).verdict, "$a demandé, $b écrit")
            assertEquals(AnswerMatcher.Verdict.WRONG, ask(b).check(a).verdict, "$b demandé, $a écrit")
        }
    }

    /** Un synonyme vaut pour un seul sens : نَابٌ « une canine » est un سِنٌّ « une dent », dont la carte dit « un âge ». */
    @Test
    fun `un mot qui cite le mot demande comme synonyme n'est pas accepte pour autant`() {
        for ((asked, written) in listOf("سِنٌّ" to "نَابٌ", "فِعْلٌ" to "عَمِلَ", "قَبْلَ" to "تَقَبَّلَ", "كَاتَبَ" to "مُؤَلِّفٌ", "ظَنٌّ" to "حَسِبَ")) {
            assertEquals(AnswerMatcher.Verdict.WRONG, ask(asked).check(written).verdict, "$asked demandé, $written écrit")
        }
    }

    @Test
    fun `deux formes que la traduction distingue ne se confondent pas`() {
        for ((a, b) in listOf("أَنْتُمْ" to "أَنْتُنَّ", "ذَانِكَ" to "تَانِكَ", "أَخْضَرُ" to "خَضْرَاءُ", "اللَّذَانِ" to "الَّذِينَ", "تِلْمِيذٌ" to "تِلْمِيذَةٌ", "كِتَابٌ" to "قَلَمٌ")) {
            assertFalse(meanings.close(word(a), word(b)), "$a et $b")
        }
    }

    /** Réviser : jamais deux bonnes réponses dans les choix d'une même question, pour aucun mot du cours. */
    @Test
    fun `une question de revision n'a qu'une bonne reponse`() {
        val planner = ReviewPlanner(course, ReviewScheduler(), Random(7))
        for (item in course.itemsById.values.filter { it.review }) {
            repeat(3) {
                val others = planner.distractors(item, 3)
                assertTrue(others.size >= 2, "pas assez de choix pour ${item.ar}")
                for (d in others) {
                    assertFalse(meanings.close(item, d), "« ${item.fr} » : ${item.ar} et ${d.ar}")
                    assertFalse(ArabicScript.lettersOnly(item.ar) == ArabicScript.lettersOnly(d.ar))
                    val x = item.icon
                    val y = d.icon
                    if (x != null && y != null) assertFalse(Icons.alike(x, y), "même image : ${item.ar} et ${d.ar}")
                }
            }
        }
    }

    /** Dans les leçons, les choix écrits à la main ne contiennent pas non plus une autre bonne réponse. */
    @Test
    fun `les questions a choix des lecons n'ont qu'une bonne reponse`() {
        val doubtful = mutableListOf<String>()
        for (activity in course.activities) for (screen in activity.screens) {
            if (screen !is McqScreen || screen.mode == McqMode.AUDIO_AR || screen.id in CHECKED) continue
            val target = course.item(screen.item) ?: continue
            for (d in screen.distractors.orEmpty().mapNotNull { course.item(it) }) {
                if (meanings.close(target, d)) doubtful += "${screen.id} : ${target.ar} « ${target.fr} » / ${d.ar} « ${d.fr} »"
            }
        }
        assertEquals(emptyList(), doubtful, "Choix de sens voisin : changer le choix, ou l'ajouter à CHECKED après l'avoir relu")
    }

    private companion object {
        /** Questions relues une par une : le choix de sens voisin y est bien faux. */
        val CHECKED = setOf(
            // « plus grand, plus gros, plus âgé » (أَكْبَرُ) n'est pas « plus grand (de taille), plus long » (أَطْوَلُ).
            "medine-t2.l03.grammar-5#6",
            // « de la terre, de la poussière » (تُرَابٌ) n'est pas « une terre (la Terre, le sol) » (أَرْضٌ).
            "medine-t2.l09.quiz#2",
            // « sur le côté » (اِضْطَجَعَ) n'est pas « sur le dos » (اِسْتَلْقَى).
            "medine-t4.l08.vocab-1#8",
        )
    }
}
