package com.shanshan.diary.storage

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

class PhotoStore(private val context: Context) {
    private val photoDir: File
        get() = File(context.filesDir, "photos").apply { mkdirs() }

    fun newCameraFile(): File =
        File(context.cacheDir, "camera/${UUID.randomUUID()}.jpg").apply {
            parentFile?.mkdirs()
            createNewFile()
        }

    fun import(uri: Uri): String {
        val extension = context.contentResolver.getType(uri).toExtension()
        val destination = File(photoDir, "${UUID.randomUUID()}.$extension")
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "无法读取所选照片" }
            destination.outputStream().use { output -> input.copyTo(output) }
        }
        return destination.absolutePath
    }

    fun import(file: File): String {
        val destination = File(photoDir, "${UUID.randomUUID()}.jpg")
        file.inputStream().use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        }
        return destination.absolutePath
    }

    fun remove(path: String) {
        val file = File(path)
        if (file.parentFile?.canonicalFile == photoDir.canonicalFile) file.delete()
    }

    private fun String?.toExtension(): String = when (this) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        else -> "jpg"
    }
}
