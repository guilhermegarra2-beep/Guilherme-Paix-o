package com.example.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log

class RadioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentUrl: String? = null
    
    var onStateChange: ((PlayerState) -> Unit)? = null
    
    enum class PlayerState {
        IDLE,
        LOADING,
        PLAYING,
        PAUSED,
        ERROR
    }
    
    private var state = PlayerState.IDLE
        set(value) {
            field = value
            onStateChange?.invoke(value)
        }

    fun play(url: String) {
        if (currentUrl == url && mediaPlayer != null) {
            if (!mediaPlayer!!.isPlaying) {
                try {
                    mediaPlayer!!.start()
                    state = PlayerState.PLAYING
                } catch (e: Exception) {
                    Log.e("RadioPlayer", "Error starting player", e)
                    state = PlayerState.ERROR
                }
            }
            return
        }
        
        stop()
        currentUrl = url
        state = PlayerState.LOADING
        
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context, Uri.parse(url))
                setOnPreparedListener {
                    start()
                    state = PlayerState.PLAYING
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("RadioPlayer", "MediaPlayer error: what=$what, extra=$extra")
                    state = PlayerState.ERROR
                    true
                }
                setOnCompletionListener {
                    state = PlayerState.IDLE
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e("RadioPlayer", "Error playing URL: $url", e)
            state = PlayerState.ERROR
        }
    }

    fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            state = PlayerState.PAUSED
        }
    }

    fun resume() {
        if (mediaPlayer != null && !mediaPlayer!!.isPlaying) {
            mediaPlayer?.start()
            state = PlayerState.PLAYING
        }
    }

    fun stop() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (e: Exception) {
                Log.e("RadioPlayer", "Error stopping player", e)
            }
            it.release()
        }
        mediaPlayer = null
        currentUrl = null
        state = PlayerState.IDLE
    }

    fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying == true
    }

    fun setVolume(volume: Float) {
        mediaPlayer?.setVolume(volume, volume)
    }

    fun getCurrentState(): PlayerState = state
}
