package com.gowth.myhub.util

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CrashHandlerTest {

    @Test
    fun testCrashReportCreationAndCleanup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        CrashHandler.clearCrashLog(context)

        val crashFile = CrashHandler.getCrashLogFile(context)
        assertFalse("Crash file should not exist initially", crashFile.exists())

        // Simulate writing a crash report
        crashFile.writeText("=== MyHub Crash Report ===\nException: java.lang.RuntimeException: Test crash")
        assertTrue("Crash file should exist after being written", crashFile.exists())

        val content = crashFile.readText()
        assertTrue(content.contains("Test crash"))

        // Cleanup
        CrashHandler.clearCrashLog(context)
        assertFalse("Crash file should be deleted after clearCrashLog", crashFile.exists())
    }
}
