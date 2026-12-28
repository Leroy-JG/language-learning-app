package lab

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.leroyjg.arabe.AppContainer
import io.github.leroyjg.arabe.data.ContentState
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.ReadingPrefs
import io.github.leroyjg.arabe.ui.theme.ArabeTheme
import java.io.File
import javax.imageio.ImageIO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

val ctx = android.content.Context()
val container by lazy { AppContainer(ctx) }
val ready: ContentState.Ready by lazy { runBlocking { container.content.state.first { it != ContentState.Loading } as ContentState.Ready } }
val outDir = File(System.getProperty("lab.dir"), "out").apply { mkdirs() }

@OptIn(ExperimentalTestApi::class)
fun phone(w: Int = 411, h: Int = 891, density: Float = 2f, fontScale: Float = 1f, dark: Boolean = false, content: @Composable () -> Unit, block: SkikoComposeUiTest.() -> Unit) {
    ready
    runSkikoComposeUiTest(size = Size(w * density, h * density), density = Density(density, fontScale)) {
        mainClock.autoAdvance = false
        setContent {
            val settings by container.settings.state.collectAsState()
            CompositionLocalProvider(LocalContext provides ctx) {
                ArabeTheme(darkTheme = dark) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Ltr,
                        LocalAppContainer provides container,
                        LocalReadingPrefs provides ReadingPrefs(hideHarakat = !settings.showHarakat, arabicScale = settings.arabicScale, showTranslit = settings.showTranslit, autoPlay = settings.autoPlay),
                    ) {
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { content() } }
                    }
                }
            }
        }
        pump(700)
        block()
    }
}

/** Avance l'horloge de l'app de [ms] millisecondes (animations comprises), sans attendre la fin des animations sans fin. */
@OptIn(ExperimentalTestApi::class)
fun SkikoComposeUiTest.pump(ms: Long = 700) {
    mainClock.autoAdvance = false
    var left = ms
    while (left > 0) { mainClock.advanceTimeBy(minOf(left, 100)); left -= 100 }
}

@OptIn(ExperimentalTestApi::class)
fun SkikoComposeUiTest.shot(name: String) {
    pump(500)
    save(captureToImage(), name)
}

fun save(image: ImageBitmap, name: String) {
    ImageIO.write(image.toAwtImage(), "png", File(outDir, "$name.png"))
    println("image $name")
}

fun main(args: Array<String>) {
    val t = System.nanoTime()
    ready
    println("cours chargés en ${(System.nanoTime() - t) / 1_000_000} ms")
    if (args.firstOrNull() == "controle") {
        val a = args.drop(1)
        Scan.run(a[0].toInt(), a[1].toInt(), a[2].toFloat(), a[3].toFloat(), a[4].toInt(), a[5].toInt(), a[6].toInt(), a[7] == "1", a[8])
    } else if (args.firstOrNull() == "controle-lire") {
        val a = args.drop(1)
        ScanLire.run(a[0].toInt(), a[1].toInt(), a[2].toFloat(), a[3].toFloat(), a[4].toInt(), a[5].toInt(), a[6] == "1", a[7])
    } else {
        args.forEach { Scenes.run(it) }
    }
    kotlin.system.exitProcess(0)
}
