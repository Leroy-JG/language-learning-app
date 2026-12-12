package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.replaceOnce
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Le chargement en parallèle (celui de l'app) donne exactement le même cours que le chargement simple. */
class ConcurrentLoadTest {
    /** Tout ce qui compte du cours chargé, dans l'ordre : tomes, chapitres, éléments, activités et écrans. */
    private fun shape(course: Course): List<String> = course.levels.flatMap { level ->
        listOf("tome ${level.id}") + level.chapters.flatMap { chapter ->
            listOf("chapitre ${chapter.id} ${chapter.file}") +
                chapter.items.map { "élément $it" } +
                chapter.activities.map { "activité ${it.code} ${it.sectionIndex} ${it.file}" }
        }
    }

    // Hors des fonctions de test : le nom accentué d'un test ne doit pas finir dans le nom d'une classe de lambda.
    private fun loadInParallel(dir: File): LoadResult = runBlocking { ContentLoader(FileContentSource(dir)).loadConcurrently("ar") }

    @Test
    fun `même cours que le chargement simple`() {
        val simple = ContentLoader(FileContentSource(TestContent.dir)).load("ar")
        val parallel = loadInParallel(TestContent.dir)
        assertTrue(parallel.issues.isEmpty(), parallel.issues.joinToString("\n"))
        assertEquals(shape(simple.course!!), shape(parallel.course!!))
    }

    @Test
    fun `mêmes erreurs, dans le même ordre`() {
        val copy = TestContent.copy()
        try {
            File(copy, "ar/medine-t1/l02/items.json").writeText("[")
            File(copy, "ar/medine-t2/l05/chapter.json").writeText("{")
            File(copy, "ar/medine-t3/l04/grammar-1.json").delete()
            File(copy, "ar/medine-t1/l01/chapter.json").replaceOnce("\"id\"", "\"inconnu\": 1, \"id\"")
            val simple = ContentLoader(FileContentSource(copy)).load("ar")
            val parallel = loadInParallel(copy)
            assertEquals(4, simple.issues.size, simple.issues.joinToString("\n"))
            assertEquals(simple.issues, parallel.issues)
            assertEquals(shape(simple.course!!), shape(parallel.course!!))
        } finally {
            copy.deleteRecursively()
        }
    }
}
