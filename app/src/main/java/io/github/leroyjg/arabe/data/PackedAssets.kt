package io.github.leroyjg.arabe.data

import android.content.res.AssetManager
import java.io.EOFException
import java.io.FileInputStream
import java.nio.ByteBuffer

/**
 * Lit [size] octets du fichier [path] de l'APK à partir de [offset], sans lire le reste. Ce fichier doit être rangé dans
 * l'APK sans compression (`noCompress` dans app/build.gradle.kts, contrôlé par la CI). Plusieurs fils peuvent lire en même temps.
 */
fun AssetManager.readPart(path: String, offset: Long, size: Int): ByteArray = openFd(path).use { file ->
    val bytes = ByteBuffer.allocate(size)
    val channel = FileInputStream(file.fileDescriptor).channel
    while (bytes.hasRemaining()) {
        // La position est toujours donnée : celle du fichier est partagée avec tout ce qui lit l'APK.
        if (channel.read(bytes, file.startOffset + offset + bytes.position()) < 0) throw EOFException(path)
    }
    bytes.array()
}
