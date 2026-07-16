package com.example.dtrepro
import com.example.dtrepro.tree.App

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect

class MainActivity : ComponentActivity() {

    private var evCount = 0L
    private var sampleCount = 0L
    private var windowStart = 0L

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        // Per-ACTION_DOWN field dump — compare physical device vs emulator/scrcpy/adb.
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
            Log.i("DTDOWN", "downTime=${ev.downTime} eventTime=${ev.eventTime} source=0x${ev.source.toString(16)} tool=${ev.getToolType(0)} deviceId=${ev.deviceId} pointerCount=${ev.pointerCount} x=${ev.x} y=${ev.y} pressure=${ev.pressure} size=${ev.size} touchMajor=${ev.getTouchMajor(0)} touchMinor=${ev.getTouchMinor(0)} historySize=${ev.historySize}")
        }
        val now = SystemClock.uptimeMillis()
        if (windowStart == 0L) windowStart = now
        evCount++
        sampleCount += 1L + ev.historySize
        if (now - windowStart >= 1000L) {
            val avg = if (evCount > 0) sampleCount.toDouble() / evCount else 0.0
            Log.i("DTTOUCH", "events/s=$evCount samples/s=$sampleCount avgBatch=${"%.1f".format(avg)}")
            evCount = 0; sampleCount = 0; windowStart = now
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MainThreadWatchdog.start()
        setContent {
            LaunchedEffect(Unit) { Log.i("DTREPRO", "home_ready") }
            App()
        }
    }
}

object MainThreadWatchdog {
    private const val BEAT_MS = 16L
    private const val STALL_MS = 80L
    @Volatile private var lastBeat = 0L
    @Volatile private var started = false

    fun start() {
        if (started) return
        started = true
        val h = Handler(Looper.getMainLooper())
        val main = Looper.getMainLooper().thread
        lastBeat = SystemClock.uptimeMillis()
        val beat = object : Runnable {
            override fun run() { lastBeat = SystemClock.uptimeMillis(); h.postDelayed(this, BEAT_MS) }
        }
        h.post(beat)
        Thread({
            var trackedBeat = -1L
            var peakLag = 0L
            var dynSeen = false
            var dynFrame = ""
            while (true) {
                val now = SystemClock.uptimeMillis()
                val beatNow = lastBeat
                val lag = now - beatNow
                if (beatNow != trackedBeat) {
                    if (trackedBeat != -1L && peakLag >= STALL_MS) {
                        Log.i("DTSTALL", "dur=${peakLag}ms dyn=$dynSeen frame=${if (dynFrame.isEmpty()) "-" else dynFrame}")
                    }
                    trackedBeat = beatNow; peakLag = 0L; dynSeen = false; dynFrame = ""
                }
                if (lag > peakLag) peakLag = lag
                if (lag >= STALL_MS && !dynSeen) {
                    val c = main.stackTrace.firstOrNull {
                        it.className.startsWith("com.dynatrace") || it.className.contains("userinteraction")
                    }
                    if (c != null) { dynSeen = true; dynFrame = "${c.className}.${c.methodName}" }
                }
                try { Thread.sleep(15) } catch (_: InterruptedException) { return@Thread }
            }
        }, "dt-watchdog").apply { isDaemon = true }.start()
    }
}
