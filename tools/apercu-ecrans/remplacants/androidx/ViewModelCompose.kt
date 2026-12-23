@file:Suppress("unused", "PackageDirectoryMismatch", "UNUSED_PARAMETER")
package androidx.lifecycle.viewmodel.compose

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel

val labViewModels = mutableMapOf<String, ViewModel>()
@Suppress("UNCHECKED_CAST")
@Composable fun <T : ViewModel> viewModel(key: String? = null, initializer: () -> T): T = labViewModels.getOrPut(key ?: "x") { initializer() } as T
