package com.gowth.myhub

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.gowth.myhub.ui.crash.CrashRecoveryScreen
import com.gowth.myhub.ui.navigation.MyHubApp
import com.gowth.myhub.util.CrashHandler

class MainActivity : ComponentActivity() {

    private var initialActionRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            installSplashScreen()
        } catch (e: Exception) {
            Log.e("MainActivity", "Splash screen installation failed", e)
        }
        super.onCreate(savedInstanceState)

        val crashFile = CrashHandler.getCrashLogFile(this)
        if (crashFile.exists() && crashFile.length() > 0) {
            val errorText = try {
                crashFile.readText()
            } catch (e: Exception) {
                "Unable to read crash log: ${e.message}"
            }
            enableEdgeToEdge()
            setContent {
                CrashRecoveryScreen(
                    errorText = errorText,
                    onDismiss = {
                        CrashHandler.clearCrashLog(this)
                        recreate()
                    }
                )
            }
            return
        }

        initialActionRoute = intent?.getStringExtra("action_route")
            ?: when (intent?.getStringExtra("EXTRA_QUICK_ACTION")) {
                "task" -> "new_task"
                "note" -> "new_note"
                else -> null
            }
        enableEdgeToEdge()
        setContent {
            MyHubApp(initialActionRoute = initialActionRoute)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        initialActionRoute = intent.getStringExtra("action_route")
    }
}
