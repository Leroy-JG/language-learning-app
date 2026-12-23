@file:Suppress("unused", "PackageDirectoryMismatch")
package androidx.compose.ui.text.font

import lab.Lab

fun Font(resId: Int, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    androidx.compose.ui.text.platform.Font(Lab.font(resId), weight, style)
