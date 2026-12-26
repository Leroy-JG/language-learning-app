package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.conjugation.Conjugations
import io.github.leroyjg.arabe.tools.ContentPackWriter
import io.github.leroyjg.arabe.tools.part
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.RandomAccessFile
import java.nio.file.Files
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Les cours rangés dans un seul fichier (ceux de l'app) sont exactement ceux du dépôt. */
class ContentPackTest {
    private fun <T> withPack(content: File, only: String = "", block: (ContentPack, File) -> T): T {
        val out = Files.createTempFile("cours", ".cours").toFile()
        try {
            ContentPackWriter.write(ContentPackWriter.files(content).filterKeys { it.startsWith(only) }, out)
            return RandomAccessFile(out, "r").use { file -> block(ContentPack { offset, size -> synchronized(file) { file.part(offset, size) } }, out) }
        } finally {
            out.delete()
        }
    }

    // Hors des fonctions de test : le nom accentué d'un test ne doit pas finir dans le nom d'une classe de lambda.
    private fun loadInParallel(source: ContentSource): LoadResult = runBlocking { ContentLoader(source).loadConcurrently("ar") }

    @Test
    fun `chaque texte revient tel quel`() {
        val files = ContentPackWriter.files(TestContent.dir)
        withPack(TestContent.dir) { pack, out ->
            assertEquals(files.keys, pack.files)
            assertEquals(emptyList(), ContentPackWriter.differences(pack, files))
            assertTrue(out.length() < 4_000_000, "${out.length()} octets")
            assertNull(pack.read("ar/medine-t1/l01/absent.json"))
            assertNull(pack.folder("ar/medine-t1/l01").read("ar/medine-t1/l01/absent.json"))
            assertEquals(FileContentSource(TestContent.dir).list("ar/medine-t1/l01"), pack.list("ar/medine-t1/l01"))
            assertEquals(FileContentSource(TestContent.dir).list("ar"), pack.list("ar"))
            assertNull(pack.list("ar/absent"))
        }
    }

    @Test
    fun `même cours et mêmes conjugaisons que dans le dépôt`() {
        withPack(TestContent.dir) { pack, _ ->
            val loaded = loadInParallel(pack)
            assertEquals(emptyList(), loaded.issues)
            assertEquals(shape(TestContent.course), shape(loaded.course!!))
            val issues = mutableListOf<ContentIssue>()
            val expected = Conjugations.load(FileContentSource(TestContent.dir), "ar", issues)
            assertEquals(expected, Conjugations.load(pack, "ar", issues))
            assertEquals(emptyList(), issues)
        }
    }

    @Test
    fun `mêmes erreurs que dans le dépôt`() {
        val copy = TestContent.copy()
        try {
            File(copy, "ar/medine-t1/l02/items.json").writeText("[")
            File(copy, "ar/medine-t2/l05/chapter.json").delete()
            File(copy, "ar/medine-t3/l04/grammar-1.json").delete()
            val expected = ContentLoader(FileContentSource(copy)).load("ar")
            withPack(copy) { pack, _ ->
                val loaded = loadInParallel(pack)
                assertEquals(3, loaded.issues.size)
                assertEquals(expected.issues, loaded.issues)
                assertEquals(shape(expected.course!!), shape(loaded.course!!))
            }
        } finally {
            copy.deleteRecursively()
        }
    }

    private fun texts(pack: ContentPack): Map<String, String?> =
        pack.files.groupBy { it.substringBeforeLast('/') }.flatMap { (folder, files) ->
            val chapter = pack.folder(folder)
            files.map { it to chapter.read(it) }
        }.toMap()

    @Test
    fun `un fichier abîmé est refusé`() {
        assertFailsWith<IllegalArgumentException> { ContentPack { _, size -> ByteArray(size) } }
        withPack(TestContent.dir, only = "ar/medine-t1/l0") { pack, out ->
            val expected = texts(pack)
            val original = out.readBytes()
            val random = Random(3)
            // Un octet changé, n'importe où après le sommaire : l'app s'en aperçoit au lieu de lire un texte faux. Seule exception,
            // un bit de remplissage à la fin d'un groupe compressé : il ne sert à rien, le texte lu reste le bon.
            val refused = (1..60).count {
                val bytes = original.copyOf()
                val at = random.nextInt(bytes.size / 10, bytes.size)
                bytes[at] = (bytes[at].toInt() xor (1 shl random.nextInt(8))).toByte()
                val read = runCatching { texts(ContentPack { offset, size -> bytes.copyOfRange(offset.toInt(), offset.toInt() + size) }) }
                assertTrue(read.isFailure || read.getOrThrow() == expected, "octet $at : texte faux")
                read.isFailure
            }
            assertTrue(refused >= 55, "$refused fichiers abîmés refusés sur 60")
        }
    }
}
