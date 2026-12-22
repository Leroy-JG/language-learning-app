@file:Suppress("unused", "PackageDirectoryMismatch")
package android.net

class Uri(val text: String) {
    override fun toString() = text
    companion object { fun parse(s: String) = Uri(s); fun encode(s: String): String = java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20") }
}
