package com.example.videocompression

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

object FileUtils {
    fun getPathFromUri(context: Context, uri: Uri): String? {
        val returnCursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
        val nameIndex = returnCursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        returnCursor?.moveToFirst()

        val name = nameIndex?.let { returnCursor.getString(it) }
        val file = File(context.cacheDir, name ?: "temp_file")

        try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            returnCursor?.close()
        }

        return file.absolutePath
    }
}
