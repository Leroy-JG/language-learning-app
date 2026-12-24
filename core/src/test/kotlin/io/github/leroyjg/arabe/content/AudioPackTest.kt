package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.tools.AudioPackWriter
import io.github.leroyjg.arabe.tools.part
import java.io.File
import java.io.RandomAccessFile
import java.nio.file.Files
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Les sons rangés dans un seul fichier reviennent exactement comme ils étaient. */
class AudioPackTest {
    private val audio = File(TestContent.dir.parentFile, Audio.DIR)

    private fun <T> withPack(sounds: Map<String, File>, block: (AudioPack, AudioPackWriter.Report) -> T): T {
        val out = Files.createTempFile("sons", ".sons").toFile()
        try {
            val report = AudioPackWriter.write(sounds, out)
            return RandomAccessFile(out, "r").use { file -> block(AudioPack(file::part), report) }
        } finally {
            out.delete()
        }
    }

    @Test
    fun `tous les sons de l'app reviennent à l'octet près`() {
        val sounds = AudioPackWriter.files(audio)
        assertTrue(sounds.size > 28_000, "${sounds.size} sons")
        withPack(sounds) { pack, report ->
            assertEquals(sounds.size, pack.size)
            assertEquals(emptyList(), AudioPackWriter.differences(pack, sounds))
            assertTrue(report.after < report.before * 0.85, "le rangement doit alléger : ${report.before} -> ${report.after}")
        }
    }

    @Test
    fun `un son absent est absent`() {
        val sounds = AudioPackWriter.files(audio).entries.take(50).associate { it.key to it.value }
        withPack(sounds) { pack, _ ->
            sounds.keys.forEach { path ->
                assertTrue(path in pack)
                // Le même son, quel que soit le format demandé (l'app calcule des noms en .mp3).
                assertTrue(Audio.stem(path) + ".mp3" in pack)
                val absent = path.replaceRange(6, 7, if (path[6] == 'f') "0" else "f")
                assertFalse(absent in pack)
                assertNull(pack.load(absent))
            }
            assertFalse("audio/ffffffffffffffffffff.mp3" in pack)
            assertFalse("audio/00000000000000000000.mp3" in pack)
        }
        withPack(emptyMap()) { pack, _ -> assertFalse("audio/00000000000000000000.mp3" in pack) }
    }

    @Test
    fun `un fichier d'une autre forme est gardé tel quel`() {
        val dir = Files.createTempDirectory("sons").toFile()
        try {
            val random = Random(7)
            val voice = AudioPackWriter.files(audio).values.first().readBytes()
            val files = mapOf(
                // Un MP3, un enregistrement manuel, des fichiers coupés ou modifiés, du hasard, un fichier vide.
                "0123456789abcdef0123.mp3" to "ID3".encodeToByteArray() + random.nextBytes(4_000),
                "manual/bonjour.mp3" to random.nextBytes(900),
                "1123456789abcdef0123.webm" to voice.copyOf(voice.size - 1),
                "2123456789abcdef0123.webm" to voice.copyOf(voice.size / 2),
                "3123456789abcdef0123.webm" to voice.copyOf().also { it[230] = 'X'.code.toByte() },
                "4123456789abcdef0123.webm" to voice + 0,
                "5123456789abcdef0123.webm" to random.nextBytes(3_000),
                "6123456789abcdef0123.webm" to ByteArray(0),
                "7123456789abcdef0123.webm" to ByteArray(2_000),
            )
            files.forEach { (name, bytes) -> File(dir, name).apply { parentFile.mkdirs() }.writeBytes(bytes) }
            val sounds = AudioPackWriter.files(dir)
            assertEquals(files.keys.map { "audio/$it" }.toSet(), sounds.keys)
            withPack(sounds) { pack, report ->
                assertEquals(files.size, report.asIs)
                files.forEach { (name, bytes) -> assertContentEquals(bytes, pack.load("audio/$name"), name) }
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `des paquets au hasard reviennent tels quels`() {
        val random = Random(42)
        repeat(400) { n ->
            val count = if (n % 40 == 0) random.nextInt(245, 1_100) else random.nextInt(1, 90)
            val sound = OpusWebm.Sound(
                track = random.nextBytes(OpusWebm.TRACK),
                fullRate = random.nextBoolean(),
                padding = if (random.nextInt(5) == 0) null else random.nextInt(0, 480),
                packets = List(count) { random.nextBytes(random.nextInt(1, 257)).also { p -> p[0] = if (random.nextInt(9) == 0) -40 else 104 } },
            )
            val file = OpusWebm.write(sound)
            val record = AudioPack.pack(file)
            assertContentEquals(file, AudioPack.unpack(record))
            assertTrue(record.size < file.size, "$n : ${record.size} pour ${file.size}")
        }
    }

    @Test
    fun `un fichier qui n'est pas celui des sons est refusé`() {
        assertFailsWith<IllegalArgumentException> { AudioPack { _, size -> ByteArray(size) } }
    }
}
