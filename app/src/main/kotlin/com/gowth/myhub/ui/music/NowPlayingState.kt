package com.gowth.myhub.ui.music

data class NowPlayingState(
    val title: String = "Emerald Forest Focus",
    val artist: String = "MyHub Binaural",
    val isPlaying: Boolean = true,
    val progress: Float = 0.35f,
    val currentPositionMs: Long = 84_000L,
    val durationMs: Long = 240_000L,
    val isVisible: Boolean = true
)
