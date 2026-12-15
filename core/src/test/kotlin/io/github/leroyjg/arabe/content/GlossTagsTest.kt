package io.github.leroyjg.arabe.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GlossTagsTest {
    @Test
    fun `analyses justes acceptées`() {
        for (tags in listOf("n m acc", "v passe 1 sg", "v present 3 m sg acc", "v present passif 3 f sg nom", "pron 3 m sg", "prep", "adj f pl gen", "v imp 2 m pl")) {
            assertEquals(emptyList(), GlossTag.problems(tags), tags)
        }
    }

    @Test
    fun `analyses fausses refusées`() {
        assertTrue(GlossTag.problems("n m xyz").single().startsWith("code inconnu"))
        assertTrue(GlossTag.problems("m n acc").isNotEmpty(), "la nature d'abord")
        assertTrue(GlossTag.problems("n m f acc").isNotEmpty(), "deux genres")
        assertTrue(GlossTag.problems("v passe").isNotEmpty(), "verbe sans personne")
        assertTrue(GlossTag.problems("v passe 3 m sg acc").isNotEmpty(), "le passé n'a pas de cas")
        assertTrue(GlossTag.problems("v present 3 m sg gen").isNotEmpty(), "verbe au génitif")
        assertTrue(GlossTag.problems("n m jus").isNotEmpty(), "nom au jussif")
        assertTrue(GlossTag.problems("n passe").isNotEmpty(), "nom au passé")
        assertNull(GlossTag.parse("n ?"))
    }

    @Test
    fun `mot prononcé sans sa ponctuation`() {
        assertEquals("نَعَمْ", GlossTag.spoken("نَعَمْ،"))
        assertEquals("مَسْجِدٌ", GlossTag.spoken("مَسْجِدٌ؟"))
        assertEquals("بَيْتٌ", GlossTag.spoken("بَيْتٌ."))
    }
}
