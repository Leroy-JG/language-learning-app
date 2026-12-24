package io.github.leroyjg.arabe.tools

import io.github.leroyjg.arabe.content.ContentPack
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream

/** Range les textes des cours dans un seul fichier, à la compilation de l'app (forme du fichier : [ContentPack]). */
object ContentPackWriter {
    /** Les fichiers du dossier [content], par chemin. */
    fun files(content: File): Map<String, File> =
        content.walkTopDown().filter { it.isFile }.associateBy { it.relativeTo(content).invariantSeparatorsPath }

    fun write(files: Map<String, File>, out: File) {
        val summary = StringBuilder()
        val packed = groups(files).map { (folder, names) ->
            val bytes = names.map { name -> files.getValue("$folder/$name").readBytes() }
            val group = deflate(bytes)
            summary.append(folder).append('\t').append(group.size).append('\t').append(bytes.sumOf { it.size })
            names.forEachIndexed { i, name -> summary.append('\t').append(name).append('\t').append(bytes[i].size) }
            summary.append('\n')
            group
        }
        val plain = summary.toString().encodeToByteArray()
        val head = deflate(listOf(plain))
        out.parentFile?.mkdirs()
        DataOutputStream(out.outputStream().buffered()).use { data ->
            data.write(ContentPack.MAGIC)
            data.writeByte(ContentPack.VERSION.toInt())
            data.writeInt(head.size)
            data.writeInt(plain.size)
            data.write(head)
            packed.forEach { data.write(it) }
        }
    }

    /** Un chapitre (un dossier avec son `chapter.json`) forme un groupe ; ailleurs, chaque fichier est seul. */
    private fun groups(files: Map<String, File>): List<Pair<String, List<String>>> {
        val folders = files.keys.groupBy({ it.substringBeforeLast('/', "") }, { it.substringAfterLast('/') }).toSortedMap()
        return folders.flatMap { (folder, names) ->
            require(folder.isNotEmpty()) { "un fichier de cours hors de tout dossier : $names" }
            // Le chapitre d'abord, ses éléments ensuite, puis ses activités : l'ordre dans lequel l'app les lit.
            if ("chapter.json" in names) listOf(folder to names.sortedBy { listOf("chapter.json", "items.json", it).indexOf(it).toString() + it })
            else names.sorted().map { folder to listOf(it) }
        }
    }

    private fun deflate(parts: List<ByteArray>): ByteArray {
        val deflater = Deflater(Deflater.BEST_COMPRESSION)
        val out = ByteArrayOutputStream()
        DeflaterOutputStream(out, deflater).use { stream -> parts.forEach { stream.write(it) } }
        deflater.end()
        return out.toByteArray()
    }

    /** Les fichiers de [files] qui ne reviennent pas exactement de [pack]. */
    fun differences(pack: ContentPack, files: Map<String, File>): List<String> =
        files.filterNot { (path, file) -> pack.read(path)?.encodeToByteArray().contentEquals(file.readBytes()) }.keys.toList()
}
