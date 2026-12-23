@file:Suppress("unused", "UNUSED_PARAMETER", "PackageDirectoryMismatch")
package android.content

import android.content.pm.PackageManager
import android.content.res.AssetManager
import android.content.res.Resources
import android.net.Uri
import java.io.File
import java.io.InputStream
import java.io.OutputStream

class ActivityNotFoundException : RuntimeException()

open class Context {
    val applicationContext: Context get() = this
    val assets = AssetManager()
    val resources = Resources()
    val contentResolver = ContentResolver()
    val packageManager = PackageManager()
    val packageName = "io.github.leroyjg.arabe"
    val cacheDir: File = File(System.getProperty("lab.cache", "/tmp/lab-cache"))
    val filesDir: File get() = cacheDir
    private val prefs = mutableMapOf<String, SharedPreferences>()
    @Synchronized fun getSharedPreferences(name: String, mode: Int): SharedPreferences = prefs.getOrPut(name) { SharedPreferences() }
    fun getString(id: Int, vararg args: Any?): String = resources.getString(id, *args)
    fun startActivity(intent: Intent) { throw ActivityNotFoundException() }
    fun <T> getSystemService(c: Class<T>): T? = null
    companion object { const val MODE_PRIVATE = 0 }
}

class SharedPreferences {
    private val map = java.util.concurrent.ConcurrentHashMap<String, Any>()
    val all: Map<String, *> get() = map
    fun contains(k: String) = map.containsKey(k)
    fun getBoolean(k: String, d: Boolean) = map[k] as? Boolean ?: d
    fun getInt(k: String, d: Int) = map[k] as? Int ?: d
    fun getLong(k: String, d: Long) = map[k] as? Long ?: d
    fun getFloat(k: String, d: Float) = map[k] as? Float ?: d
    fun getString(k: String, d: String?): String? = map[k] as? String ?: d
    fun edit() = Editor()
    inner class Editor {
        private val ops = mutableListOf<() -> Unit>()
        private fun put(k: String, v: Any?): Editor { ops += { if (v == null) map.remove(k) else map[k] = v }; return this }
        fun putBoolean(k: String, v: Boolean) = put(k, v)
        fun putInt(k: String, v: Int) = put(k, v)
        fun putLong(k: String, v: Long) = put(k, v)
        fun putFloat(k: String, v: Float) = put(k, v)
        fun putString(k: String, v: String?) = put(k, v)
        fun remove(k: String) = put(k, null)
        fun clear(): Editor { ops += { map.clear() }; return this }
        fun apply() { ops.forEach { it() }; ops.clear() }
        fun commit(): Boolean { apply(); return true }
    }
}

class ContentResolver {
    fun openInputStream(uri: Uri): InputStream? = null
    fun openOutputStream(uri: Uri): OutputStream? = null
}

class ClipData { companion object { fun newRawUri(label: String?, uri: Uri) = ClipData() } }

class Intent(val action: String? = null, val data: Uri? = null) {
    var clipData: ClipData? = null
    var type: String? = null
    fun setType(t: String): Intent { type = t; return this }
    fun putExtra(k: String, v: Any?): Intent = this
    fun addFlags(f: Int): Intent = this
    companion object {
        const val ACTION_SEND = "send"; const val ACTION_SENDTO = "sendto"
        const val EXTRA_STREAM = "stream"; const val EXTRA_TEXT = "text"; const val EXTRA_EMAIL = "email"; const val EXTRA_SUBJECT = "subject"
        const val FLAG_GRANT_READ_URI_PERMISSION = 1; const val FLAG_ACTIVITY_NEW_TASK = 2
        fun createChooser(i: Intent, title: CharSequence?): Intent = i
    }
}
