@file:Suppress("unused", "UNUSED_PARAMETER", "PackageDirectoryMismatch")
package android.graphics

import androidx.compose.ui.graphics.ImageBitmap
import java.io.InputStream
import java.io.OutputStream

class Bitmap(val image: ImageBitmap) {
    enum class CompressFormat { PNG }
    fun compress(f: CompressFormat, q: Int, o: OutputStream): Boolean = true
}
object BitmapFactory { fun decodeStream(s: InputStream): Bitmap? = Bitmap(androidx.compose.ui.res.loadImageBitmap(s)) }
