@file:Suppress("unused", "PackageDirectoryMismatch")
package android.content.res

import io.github.leroyjg.arabe.content.ContentPack
import io.github.leroyjg.arabe.tools.ContentPackWriter
import lab.Lab
import java.io.Closeable
import java.io.File
import java.io.FileDescriptor
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.InputStream

class AssetManager {
    private val root = File(Lab.APP, "app/src/main/assets")
    fun open(path: String): InputStream = File(root, path).let { if (it.isFile) it.inputStream() else throw FileNotFoundException(path) }
    fun list(path: String): Array<String>? = File(root, path).list()

    /** Les textes des cours, rangés dans un seul fichier comme dans l'APK (docs/poids.md) ; fait une fois par lancement. */
    private val lessons: File by lazy {
        File.createTempFile("cours", null).also {
            it.deleteOnExit()
            ContentPackWriter.write(ContentPackWriter.files(File(root, "content")), it)
        }
    }

    fun openFd(path: String): AssetFileDescriptor = if (path == ContentPack.PATH) AssetFileDescriptor(lessons) else throw FileNotFoundException(path)
}

class AssetFileDescriptor(file: File) : Closeable {
    private val input = FileInputStream(file)
    val fileDescriptor: FileDescriptor get() = input.fd
    val startOffset = 0L
    override fun close() = input.close()
}

class Resources {
    fun getString(id: Int, vararg args: Any?): String = Lab.string(id, args)
    fun getQuantityString(id: Int, count: Int, vararg args: Any?): String = Lab.plural(id, count, args)
    fun getStringArray(id: Int): Array<String> = Lab.array(id)
}
