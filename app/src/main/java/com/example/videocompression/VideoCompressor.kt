import com.arthenica.ffmpegkit.FFmpegKit
import android.util.Log

fun compressVideo(inputPath: String, outputPath: String, onComplete: (Boolean) -> Unit) {
    val command = "-y -i \"$inputPath\" -vcodec libx264 -crf 28 \"$outputPath\""

    FFmpegKit.executeAsync(command) { session ->
        val returnCode = session.returnCode
        if (returnCode.isValueSuccess) {
            Log.d("FFmpeg", "Compression successful")
            onComplete(true)
        } else {
            Log.e("FFmpeg", "Compression failed: ${session.failStackTrace}")
            onComplete(false)
        }
    }
}