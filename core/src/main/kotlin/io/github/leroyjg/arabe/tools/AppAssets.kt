package io.github.leroyjg.arabe.tools

import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioPack
import io.github.leroyjg.arabe.content.ContentPack
import java.io.File
import java.io.RandomAccessFile
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

/**
 * Les fichiers embarqués dans l'APK (docs/poids.md) : ceux de `app/src/main/assets`, tels quels, sauf les sons et les textes
 * des cours, rangés chacun dans un seul fichier ([AudioPack], [ContentPack]).
 */
object AppAssets {
    /**
     * Prépare dans [out] les fichiers à embarquer. Chaque son et chaque texte est relu ensuite dans le fichier rangé : s'il en
     * manque un, ou si un seul octet a changé, rien n'est livré.
     */
    fun prepare(assets: File, out: File) {
        out.deleteRecursively()
        others(assets).forEach { (path, file) -> file.copyTo(File(out, path)) }
        val sounds = AudioPackWriter.files(File(assets, Audio.DIR))
        val packed = File(out, Audio.PACK)
        val report = AudioPackWriter.write(sounds, packed)
        val texts = ContentPackWriter.files(File(assets, CONTENT))
        val lessons = File(out, ContentPack.PATH)
        ContentPackWriter.write(texts, lessons)
        val problems = checkSounds(packed, sounds) + checkTexts(lessons, texts)
        check(problems.isEmpty()) { problems.joinToString("\n") }
        println("Cours : ${texts.size} fichiers relus à l'identique, ${megabytes(texts.values.sumOf { it.length() })} rangés en ${megabytes(lessons.length())}")
        println("Sons : ${report.count} fichiers relus à l'identique, ${megabytes(report.before)} rangés en ${megabytes(report.after)}")
        if (report.asIs > 0) println("  ${report.asIs} son(s) d'une autre forme, gardés tels quels")
    }

    /** Contrôle un APK : il doit contenir exactement les fichiers de [assets]. Rend la liste des problèmes. */
    fun check(apk: File, assets: File): List<String> = ZipFile(apk).use { zip ->
        val problems = mutableListOf<String>()
        val embedded = zip.entries().asSequence().filter { it.name.startsWith(ROOT) && !it.isDirectory }.associateBy { it.name.removePrefix(ROOT) }

        val expected = others(assets)
        for ((path, file) in expected) {
            val entry = embedded[path]
            when {
                entry == null -> problems += "absent de l'APK : $path"
                !zip.getInputStream(entry).use { it.readBytes() }.contentEquals(file.readBytes()) -> problems += "différent dans l'APK : $path"
            }
        }
        // « dexopt » : le profil de démarrage, ajouté par les outils d'Android.
        (embedded.keys - expected.keys - Audio.PACK - ContentPack.PATH).filterNot { it.startsWith("dexopt/") }.forEach { problems += "en trop dans l'APK : $it" }

        fun checkPacked(path: String, check: (File) -> List<String>) {
            val entry = embedded[path]
            if (entry == null) {
                problems += "absent de l'APK : $path"
                return
            }
            // Compressé, il ne pourrait pas être lu par morceaux : l'app n'aurait plus un seul son, ou plus un seul cours.
            if (entry.method != ZipEntry.STORED) problems += "compressé dans l'APK : $path"
            val copy = File.createTempFile("range", null)
            try {
                zip.getInputStream(entry).use { input -> copy.outputStream().use { input.copyTo(it) } }
                problems += check(copy)
            } finally {
                copy.delete()
            }
        }
        val sounds = AudioPackWriter.files(File(assets, Audio.DIR))
        val texts = ContentPackWriter.files(File(assets, CONTENT))
        checkPacked(Audio.PACK) { checkSounds(it, sounds) }
        checkPacked(ContentPack.PATH) { checkTexts(it, texts) }
        if (problems.isEmpty()) {
            println("APK de ${megabytes(apk.length())} : ${sounds.size} sons, ${texts.size} textes de cours et ${expected.size} autres fichiers, tous identiques à ceux du dépôt")
        }
        problems
    }

    /** Tout ce qui est embarqué tel quel, par chemin. */
    private fun others(assets: File): Map<String, File> = assets.walkTopDown()
        .onEnter { it != File(assets, Audio.DIR) && it != File(assets, CONTENT) }
        .filter { it.isFile }
        .associateBy { it.relativeTo(assets).invariantSeparatorsPath }

    private fun checkTexts(packed: File, texts: Map<String, File>): List<String> = RandomAccessFile(packed, "r").use { file ->
        val pack = ContentPack(file::part)
        val extra = (pack.files - texts.keys).map { "texte en trop : $it" }
        extra + ContentPackWriter.differences(pack, texts).map { "texte différent de l'original : $it" }
    }

    private fun checkSounds(packed: File, sounds: Map<String, File>): List<String> = RandomAccessFile(packed, "r").use { file ->
        val pack = AudioPack(file::part)
        val count = if (pack.size == sounds.size) emptyList() else listOf("${pack.size} sons rangés au lieu de ${sounds.size}")
        count + AudioPackWriter.differences(pack, sounds).map { "son différent de l'original : $it" }
    }

    private const val ROOT = "assets/"

    /** Dossier des textes des cours. */
    private const val CONTENT = "content"

    private fun megabytes(bytes: Long): String = "%.1f Mo".format(java.util.Locale.FRENCH, bytes / 1_000_000.0)
}

/** [size] octets à partir de [offset]. */
internal fun RandomAccessFile.part(offset: Long, size: Int): ByteArray = ByteArray(size).also {
    seek(offset)
    readFully(it)
}
