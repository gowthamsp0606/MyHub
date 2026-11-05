package com.gowth.myhub.ui.music

import android.graphics.Bitmap

data class NowPlayingState(
    val title: String = "No Media Playing",
    val artist: String = "Start playback in any media app",
    val isPlaying: Boolean = false,
    val progress: Float = 0f,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isVisible: Boolean = false,
    val albumArt: Bitmap? = null
)
