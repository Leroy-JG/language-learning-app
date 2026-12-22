@file:Suppress("unused", "PackageDirectoryMismatch", "UNUSED_PARAMETER")
package androidx.activity.result.contract

import android.net.Uri

open class ActivityResultContract<I, O>
object ActivityResultContracts {
    class CreateDocument(mime: String) : ActivityResultContract<String, Uri?>()
    class OpenDocument : ActivityResultContract<Array<String>, Uri?>()
    class RequestPermission : ActivityResultContract<String, Boolean>()
}
