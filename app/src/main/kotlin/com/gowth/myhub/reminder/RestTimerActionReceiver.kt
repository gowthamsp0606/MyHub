package com.gowth.myhub.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class RestTimerActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            RestTimerManager.ACTION_CANCEL_REST_TIMER -> {
                RestTimerManager.cancelRestTimer(context)
            }
            RestTimerManager.ACTION_ADD_REST_TIME -> {
                RestTimerManager.addTime(context, 30)
            }
        }
    }
}
