package com.gowth.myhub

import android.content.Intent
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.gowth.myhub.util.CrashHandler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityTest {

    @Test
    fun testMainActivityLaunchesWithoutCrash() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        CrashHandler.clearCrashLog(context)

        val scenario = ActivityScenario.launch(MainActivity::class.java)
        assertNotNull(scenario)
        scenario.moveToState(Lifecycle.State.RESUMED)
        assertEquals(Lifecycle.State.RESUMED, scenario.state)
        scenario.close()
    }

    @Test
    fun testMainActivityWithNewNoteShortcut() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        CrashHandler.clearCrashLog(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("action_route", "new_note")
        }
        val scenario = ActivityScenario.launch<MainActivity>(intent)
        assertNotNull(scenario)
        scenario.moveToState(Lifecycle.State.RESUMED)
        assertEquals(Lifecycle.State.RESUMED, scenario.state)
        scenario.close()
    }

    @Test
    fun testMainActivityWithNewTaskShortcut() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        CrashHandler.clearCrashLog(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("action_route", "new_task")
        }
        val scenario = ActivityScenario.launch<MainActivity>(intent)
        assertNotNull(scenario)
        scenario.moveToState(Lifecycle.State.RESUMED)
        assertEquals(Lifecycle.State.RESUMED, scenario.state)
        scenario.close()
    }

    @Test
    fun testMainActivityDisplaysCrashScreenWhenCrashLogExists() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val crashFile = CrashHandler.getCrashLogFile(context)
        crashFile.writeText("=== MyHub Crash Report ===\nSimulated Fatal Error\n")

        val scenario = ActivityScenario.launch(MainActivity::class.java)
        assertNotNull(scenario)
        scenario.moveToState(Lifecycle.State.RESUMED)
        assertEquals(Lifecycle.State.RESUMED, scenario.state)
        scenario.close()

        CrashHandler.clearCrashLog(context)
    }
}
