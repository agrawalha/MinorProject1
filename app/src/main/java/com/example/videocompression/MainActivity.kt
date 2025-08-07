package com.example.videocompression

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.videocompression.databinding.ActivityMainBinding
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var videoUri: Uri? = null
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initially hide playerView and fullscreen
        binding.playerView.visibility = View.GONE
        binding.fullscreenButton.visibility = View.GONE

        binding.selectimage.setOnClickListener {
            pickVideo.launch("video/*")
        }

        binding.playButton.setOnClickListener {
            videoUri?.let {
                initializePlayer(it)
                binding.videoThumbnail.setImageBitmap(null)
                binding.playButton.visibility = View.GONE
                binding.fullscreenButton.visibility = View.VISIBLE
            }
        }

        binding.fullscreenButton.setOnClickListener {
            videoUri?.let {
                val intent = Intent(this, FullscreenVideoActivity::class.java)
                intent.putExtra("video_uri", it.toString())
                startActivity(intent)
            }
        }

        // Show controls on mouse/touchpad hover
        binding.playerView.setOnHoverListener { _, event ->
            if (event.action == MotionEvent.ACTION_HOVER_ENTER || event.action == MotionEvent.ACTION_HOVER_MOVE) {
                binding.playerView.showController()
                binding.fullscreenButton.visibility = View.VISIBLE
            }
            false
        }
    }

    private fun initializePlayer(uri: Uri) {
        binding.playerView.visibility = View.VISIBLE
        player = ExoPlayer.Builder(this).build().also { exoPlayer ->
            binding.playerView.player = exoPlayer
            val mediaItem = MediaItem.fromUri(uri)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    private val pickVideo = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            videoUri = uri

            // Show thumbnail from video
            Glide.with(this)
                .asBitmap()
                .load(uri)
                .frame(1000000)
                .into(binding.videoThumbnail)

            // Make play button visible
            binding.playButton.visibility = View.VISIBLE
        }
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }
}
