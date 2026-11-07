package com.gowth.myhub.music

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MediaTrackInfo(
    val title: String,
    val artist: String,
    val albumArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val packageName: String = ""
)

object MusicManager {
    private val _currentTrack = MutableStateFlow<MediaTrackInfo?>(null)
    val currentTrack: StateFlow<MediaTrackInfo?> = _currentTrack.asStateFlow()

    private var activeController: MediaController? = null

    fun setActiveController(controller: MediaController?) {
        activeController = controller
        updateFromController(controller)
    }

    fun updateFromController(controller: MediaController?) {
        if (controller == null) {
            _currentTrack.value = null
            return
        }
        val metadata = controller.metadata
        val state = controller.playbackState

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Unknown Title"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_AUTHOR)
            ?: "Unknown Artist"
        val artBitmap = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val isPlaying = state?.state == PlaybackState.STATE_PLAYING
        val position = state?.position ?: 0L

        _currentTrack.value = MediaTrackInfo(
            title = title,
            artist = artist,
            albumArt = artBitmap,
            isPlaying = isPlaying,
            positionMs = position,
            durationMs = if (duration > 0) duration else 0L,
            packageName = controller.packageName ?: ""
        )
    }

    fun setTrackInfo(info: MediaTrackInfo?) {
        _currentTrack.value = info
    }

    fun play() {
        if (activeController != null) {
            try {
                activeController?.transportControls?.play()
            } catch (_: Exception) {}
        } else {
            AmbientSoundManager.play()
        }
    }

    fun pause() {
        if (activeController != null) {
            try {
                activeController?.transportControls?.pause()
            } catch (_: Exception) {}
        } else {
            AmbientSoundManager.pause()
        }
    }

    fun togglePlayPause() {
        if (_currentTrack.value?.isPlaying == true) {
            pause()
        } else {
            play()
        }
    }

    fun skipNext() {
        if (activeController != null) {
            try {
                activeController?.transportControls?.skipToNext()
            } catch (_: Exception) {}
        } else {
            AmbientSoundManager.skipNext()
        }
    }

    fun skipPrevious() {
        if (activeController != null) {
            try {
                activeController?.transportControls?.skipToPrevious()
            } catch (_: Exception) {}
        } else {
            AmbientSoundManager.skipPrevious()
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            activeController?.transportControls?.seekTo(positionMs)
        } catch (_: Exception) {}
    }

    fun isNotificationAccessGranted(context: Context): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledPackages.contains(context.packageName)
    }

    fun openNotificationAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }
}
