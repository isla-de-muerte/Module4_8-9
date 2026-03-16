package com.example.module4_8_9.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import java.io.File

object FileUtils {

    fun copyPickedUriToInternalFile(
        context: Context,
        sourceUri: Uri,
        fileName: String = "picked_input.jpg"
    ): File {
        val outputFile = File(context.filesDir, fileName)
        context.contentResolver.openInputStream(sourceUri).use { input ->
            requireNotNull(input) { "Не удалось открыть выбранный файл" }
            outputFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return outputFile
    }

    fun tempFile(context: Context, name: String): File = File(context.filesDir, name)
}