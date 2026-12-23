@file:Suppress("unused", "PackageDirectoryMismatch")
package androidx.lifecycle

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

open class ViewModel { val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined); open fun onCleared() {} }
val ViewModel.viewModelScope: CoroutineScope get() = scope
