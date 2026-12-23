@file:Suppress("unused", "UNUSED_PARAMETER", "PackageDirectoryMismatch")
package android.os

object SystemClock { fun elapsedRealtime(): Long = System.nanoTime() / 1_000_000; fun uptimeMillis(): Long = elapsedRealtime() }
object Build {
    const val MANUFACTURER = "Lab"; const val MODEL = "Lab"
    object VERSION { const val SDK_INT = 35; const val RELEASE = "15" }
    object VERSION_CODES { const val TIRAMISU = 33; const val S = 31 }
}
