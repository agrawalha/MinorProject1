package com.example.videocompression

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object VideoCompressor {

    fun compressVideo(context: Context, inputUri: Uri, onComplete: (Boolean, Uri?) -> Unit) {
        val inputPath = FileUtils.getPathFromUri(context, inputUri) ?: return onComplete(false, null)
        val tempOutputFile = File(context.getExternalFilesDir(null), "compressed_video.mp4")
        val tempOutputPath = tempOutputFile.absolutePath

        val cmd = "-y -i $inputPath -vcodec libx264 -crf 28 $tempOutputPath"

        FFmpegKit.executeAsync(cmd) { session ->
            val returnCode = session.returnCode

            if (ReturnCode.isSuccess(returnCode)) {
                val downloadUri = moveToDownloads(context, tempOutputFile)

                if (downloadUri != null) {
                    Toast.makeText(context, "Saved to Downloads!", Toast.LENGTH_LONG).show()
                    Log.d("DownloadURI", "Download link: $downloadUri")
                    onComplete(true, downloadUri)
                } else {
                    Toast.makeText(context, "Failed to move to Downloads", Toast.LENGTH_SHORT).show()
                    onComplete(false, null)
                }

            } else {
                Log.e("VideoCompressor", "Compression failed: ${session.failStackTrace}")
                onComplete(false, null)
            }
        }
    }

    private fun moveToDownloads(context: Context, sourceFile: File): Uri? {
        return try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val destinationFile = File(downloadsDir, sourceFile.name)

            sourceFile.inputStream().use { input ->
                FileOutputStream(destinationFile).use { output ->
                    input.copyTo(output)
                }
            }

            Uri.fromFile(destinationFile)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
}
