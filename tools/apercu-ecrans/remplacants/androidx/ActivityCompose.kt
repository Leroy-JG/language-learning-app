@file:Suppress("unused", "PackageDirectoryMismatch", "UNUSED_PARAMETER")
package androidx.activity.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) {}
class ManagedActivityResultLauncher<I, O> { fun launch(input: I) {} }
@Composable fun <I, O> rememberLauncherForActivityResult(contract: androidx.activity.result.contract.ActivityResultContract<I, O>, onResult: (O) -> Unit): ManagedActivityResultLauncher<I, O> = remember { ManagedActivityResultLauncher() }
