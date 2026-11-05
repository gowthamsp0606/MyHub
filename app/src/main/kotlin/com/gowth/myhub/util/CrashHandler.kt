package com.gowth.myhub.util

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashHandler {

    private const val TAG = "CrashHandler"
    private const val CRASH_LOG_FILE = "crash_log.txt"

    private var isInstalled = false
    private var defaultHandler: Thread.UncaughtExceptionHandler? = null

    @Synchronized
    fun install(context: Context) {
        if (isInstalled) return
        val currentHandler = Thread.getDefaultUncaughtExceptionHandler()
        if (currentHandler is CrashUncaughtExceptionHandler) {
            isInstalled = true
            return
        }

        val appContext = context.applicationContext
        defaultHandler = currentHandler
        isInstalled = true

        Thread.setDefaultUncaughtExceptionHandler(CrashUncaughtExceptionHandler(appContext, defaultHandler))
    }

    private class CrashUncaughtExceptionHandler(
        private val context: Context,
        private val nextHandler: Thread.UncaughtExceptionHandler?
    ) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread: Thread, throwable: Throwable) {
            try {
                saveCrashReport(context, thread, throwable)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save crash report", e)
            } finally {
                nextHandler?.uncaughtException(thread, throwable)
            }
        }
    }

    fun getCrashLogFile(context: Context): File {
        return File(context.filesDir, CRASH_LOG_FILE)
    }

    fun clearCrashLog(context: Context) {
        try {
            val file = getCrashLogFile(context)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing crash log", e)
        }
    }

    private fun saveCrashReport(context: Context, thread: Thread, throwable: Throwable) {
        val sw = StringWriter()
        val pw = PrintWriter(sw)
        throwable.printStackTrace(pw)
        val stackTrace = sw.toString()

        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
        val timestamp = timeFormat.format(Date())

        val report = buildString {
            appendLine("=== MyHub Crash Report ===")
            appendLine("Timestamp: $timestamp")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
            appendLine("Android OS: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("Fingerprint: ${Build.FINGERPRINT}")
            @Suppress("DEPRECATION")
            appendLine("Thread: ${thread.name} [ID ${thread.id}]")
            appendLine("Exception: ${throwable.javaClass.name}")
            appendLine("Message: ${throwable.message ?: "No message"}")
            appendLine()
            appendLine("--- Stack Trace ---")
            appendLine(stackTrace)
            appendLine("==========================")
        }

        val file = getCrashLogFile(context)
        file.writeText(report)
        Log.e(TAG, "Crash report recorded to ${file.absolutePath}")
    }
}
