package com.example.videocompression

import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity

class FullscreenVideoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val videoView = VideoView(this)
        setContentView(videoView)

         val uri = Uri.parse(intent.getStringExtra("video_uri"))
        videoView.setVideoURI(uri)
        videoView.setOnPreparedListener {
            videoView.start()
        }
    }
}
