package com.gowth.myhub

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.gowth.myhub.ui.navigation.MyHubApp

class MainActivity : ComponentActivity() {

    private var initialActionRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        initialActionRoute = intent?.getStringExtra("action_route")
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
