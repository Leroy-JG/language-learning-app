@file:Suppress("unused", "PackageDirectoryMismatch")
package android.content.res

import lab.Lab
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStream

class AssetManager {
    private val root = File(Lab.APP, "app/src/main/assets")
    fun open(path: String): InputStream = File(root, path).let { if (it.isFile) it.inputStream() else throw FileNotFoundException(path) }
    fun list(path: String): Array<String>? = File(root, path).list()
}

class Resources {
    fun getString(id: Int, vararg args: Any?): String = Lab.string(id, args)
    fun getQuantityString(id: Int, count: Int, vararg args: Any?): String = Lab.plural(id, count, args)
    fun getStringArray(id: Int): Array<String> = Lab.array(id)
}
