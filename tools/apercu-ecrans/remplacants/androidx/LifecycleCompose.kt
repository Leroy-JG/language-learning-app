@file:Suppress("unused", "PackageDirectoryMismatch")
package androidx.lifecycle.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

@Composable fun <T> StateFlow<T>.collectAsStateWithLifecycle(): State<T> = collectAsState()
@Composable fun <T> Flow<T>.collectAsStateWithLifecycle(initialValue: T): State<T> = collectAsState(initialValue)
interface LifecyclePauseOrDisposeEffectResult { fun run() }
class LifecycleResumePauseEffectScope { inline fun onPauseOrDispose(crossinline f: () -> Unit) = object : LifecyclePauseOrDisposeEffectResult { override fun run() = f() } }
@Composable fun LifecycleResumeEffect(key1: Any?, effects: LifecycleResumePauseEffectScope.() -> LifecyclePauseOrDisposeEffectResult) {
    DisposableEffect(key1) { val r = LifecycleResumePauseEffectScope().effects(); onDispose { r.run() } }
}
