package io.github.leroyjg.arabe.tools

import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioPack
import java.io.DataOutputStream
import java.io.File

/** Range les sons dans un seul fichier, à la compilation de l'app (forme du fichier : [AudioPack]). */
object AudioPackWriter {
    class Report(val count: Int, val asIs: Int, val before: Long, val after: Long)

    /** Les sons du dossier [audio], par chemin (« audio/….webm ») ; s'il en existe deux formats, le préféré. */
    fun files(audio: File): Map<String, File> {
        val all = audio.walkTopDown().filter { it.isFile && it.extension in Audio.EXTENSIONS }.toList()
        return all.groupBy { "${Audio.DIR}/${it.relativeTo(audio).invariantSeparatorsPath.substringBeforeLast('.')}" }
            .map { (stem, formats) ->
                val file = formats.minBy { Audio.EXTENSIONS.indexOf(it.extension) }
                "$stem.${file.extension}" to file
            }
            .toMap()
    }

    fun write(sounds: Map<String, File>, out: File): Report {
        val sorted = sounds.map { (path, file) -> Audio.packKey(path) to file }.sortedWith { a, b -> compare(a.first, b.first) }
        sorted.zipWithNext { a, b -> require(!a.first.contentEquals(b.first)) { "deux sons ont le même nom : ${a.second}, ${b.second}" } }
        var before = 0L
        var asIs = 0
        val records = sorted.map { (_, file) ->
            val original = file.readBytes()
            before += original.size
            AudioPack.pack(original).also { if (it.size > original.size) asIs++ }
        }
        out.parentFile?.mkdirs()
        DataOutputStream(out.outputStream().buffered(1 shl 20)).use { data ->
            data.write(AudioPack.MAGIC)
            data.writeByte(AudioPack.VERSION.toInt())
            data.writeInt(records.size)
            sorted.forEach { (key, _) -> data.write(key) }
            var end = 0L
            for (record in records) {
                end += record.size
                require(end <= 0xFFFFFFFFL) { "trop de sons pour un seul fichier" }
                data.writeInt(end.toInt())
            }
            records.forEach { data.write(it) }
        }
        return Report(records.size, asIs, before, out.length())
    }

    /** Chaque son de [sounds] relu dans [pack] : la liste de ceux qui ne sont pas exactement le fichier d'origine. */
    fun differences(pack: AudioPack, sounds: Map<String, File>): List<String> =
        sounds.filterNot { (path, file) -> path in pack && pack.load(path).contentEquals(file.readBytes()) }.keys.toList()

    private fun compare(a: ByteArray, b: ByteArray): Int {
        for (i in a.indices) {
            val order = (a[i].toInt() and 0xFF) - (b[i].toInt() and 0xFF)
            if (order != 0) return order
        }
        return 0
    }
}
