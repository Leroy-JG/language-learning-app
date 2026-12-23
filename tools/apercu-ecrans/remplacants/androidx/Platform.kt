@file:Suppress("unused", "PackageDirectoryMismatch")
package androidx.compose.ui.platform

import androidx.compose.runtime.staticCompositionLocalOf

val LocalContext = staticCompositionLocalOf<android.content.Context> { error("pas de contexte") }

val LocalView = staticCompositionLocalOf { android.view.View() }
