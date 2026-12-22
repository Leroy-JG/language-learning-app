@file:Suppress("unused", "PackageDirectoryMismatch")
package androidx.compose.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import lab.Lab
import org.xml.sax.InputSource

@Composable fun stringResource(id: Int): String = Lab.string(id, emptyArray())
@Composable fun stringResource(id: Int, vararg args: Any): String = Lab.string(id, args)
@Composable fun pluralStringResource(id: Int, count: Int): String = Lab.plural(id, count, emptyArray())
@Composable fun pluralStringResource(id: Int, count: Int, vararg args: Any): String = Lab.plural(id, count, args)
@Composable fun stringArrayResource(id: Int): Array<String> = Lab.array(id)
@Composable fun painterResource(id: Int): Painter {
    val f = Lab.drawable(id)
    if (f.extension == "xml") {
        val density = LocalDensity.current
        val v = remember(id) { f.inputStream().use { loadXmlImageVector(InputSource(it), density) } }
        return rememberVectorPainter(v)
    }
    return remember(id) { BitmapPainter(f.inputStream().use { loadImageBitmap(it) }) }
}
