package com.gowth.myhub.music

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.util.Log

class MusicNotificationListenerService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var componentName: ComponentName? = null
    private var currentController: MediaController? = null

    private val sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        findAndAttachActiveSession(controllers)
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            MusicManager.updateFromController(currentController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            MusicManager.updateFromController(currentController)
        }

        override fun onSessionDestroyed() {
            currentController = null
            MusicManager.setActiveController(null)
            refreshActiveSessions()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        try {
            sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            componentName = ComponentName(this, MusicNotificationListenerService::class.java)
            sessionManager?.addOnActiveSessionsChangedListener(sessionListener, componentName)
            refreshActiveSessions()
        } catch (e: Exception) {
            Log.e("MusicListener", "Failed to connect media session listener", e)
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionListener)
            currentController?.unregisterCallback(controllerCallback)
            currentController = null
            MusicManager.setActiveController(null)
        } catch (e: Exception) {
            Log.e("MusicListener", "Error disconnecting listener", e)
        }
    }

    private fun refreshActiveSessions() {
        try {
            val component = componentName ?: return
            val controllers = sessionManager?.getActiveSessions(component)
            findAndAttachActiveSession(controllers)
        } catch (e: Exception) {
            Log.e("MusicListener", "Error refreshing active sessions", e)
        }
    }

    private fun findAndAttachActiveSession(controllers: List<MediaController>?) {
        if (controllers.isNullOrEmpty()) {
            currentController?.unregisterCallback(controllerCallback)
            currentController = null
            MusicManager.setActiveController(null)
            return
        }

        // Prefer active playing session first
        val playing = controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
        val target = playing ?: controllers.firstOrNull()

        if (target != currentController) {
            currentController?.unregisterCallback(controllerCallback)
            currentController = target
            target?.registerCallback(controllerCallback)
            MusicManager.setActiveController(target)
        } else {
            MusicManager.updateFromController(target)
        }
    }
}
