package com.example.videocompression

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var pickVideoButton: Button
    private lateinit var resultTextView: TextView
    private lateinit var outputFilePath: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        pickVideoButton = findViewById(R.id.selectButton)
        resultTextView = findViewById(R.id.resultTextView)

        val outputDir = getExternalFilesDir(null)
        val outputFile = File(outputDir, "compressed_video.mp4")
        outputFilePath = outputFile.absolutePath

        pickVideoButton.setOnClickListener {
            pickVideoLauncher.launch("video/*")
        }
    }

    private val pickVideoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { compressVideo(it) }
    }

    private fun compressVideo(uri: Uri) {
        val inputPath = FileUtils.getPathFromUri(this, uri)
        if (inputPath == null) {
            resultTextView.text = "Cannot get file path"
            return
        }

        val command = "-y -i \"$inputPath\" -vcodec libx264 -crf 28 \"$outputFilePath\""
        resultTextView.text = "Compressing..."

        FFmpegKit.executeAsync(command) { session ->
            val returnCode = session.returnCode
            runOnUiThread {
                if (ReturnCode.isSuccess(returnCode)) {
                    val outputFile = File(outputFilePath)
                    val downloadUri = moveToDownloads(this, outputFile)

                    if (downloadUri != null) {
                        resultTextView.text = "Compression successful.\nSaved to Downloads:\n$downloadUri"
                    } else {
                        resultTextView.text = "Compression succeeded but failed to move to Downloads."
                    }
                } else {
                    resultTextView.text = "Compression failed:\n${session.failStackTrace}"
                }
            }
        }
    }

    private fun moveToDownloads(context: Activity, file: File): Uri? {
        return try {
            val downloadsFolder = Environment.DIRECTORY_DOWNLOADS
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, "compressed_video.mp4")
                put(MediaStore.Downloads.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Downloads.RELATIVE_PATH, downloadsFolder)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
            }

            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let {
                val outputStream: OutputStream? = context.contentResolver.openOutputStream(it)
                val inputStream = file.inputStream()
                inputStream.copyTo(outputStream!!)
                outputStream.close()
                inputStream.close()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    context.contentResolver.update(it, values, null, null)
                }
            }
            uri
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
