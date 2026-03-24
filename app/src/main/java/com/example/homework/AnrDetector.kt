package com.example.homework

import android.os.Handler
import android.os.Looper
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean

class AnrDetector(
    private val timeoutMs: Long = 2000L,
    private val checkIntervalMs: Long = 5000L,
    private val listener: AnrListener? = null,
) {
    private val mainHandler: Handler = Handler(Looper.getMainLooper())
    @Volatile
    private var isRunning = false
    @Volatile
    private var alreadyReported = false
    private val responded = AtomicBoolean(false)
    private var monitorThread: Thread? = null


    fun start() {
        if (isRunning) {
            return
        }
        isRunning = true
        monitorThread = Thread {
            try {
                while (isRunning) {
                    responded.set(false)
                    Log.d("ANRDetector", "ping sent")
                    mainHandler.post {
                        responded.set(true)
                        Log.d("ANRDetector", "ping handled")
                    }
                    Thread.sleep(timeoutMs)
                    if (!responded.get()) {
                        Log.e("ANRDetector", "ANR detected")
                        if (!alreadyReported) {
                            alreadyReported = true
                            listener?.onAnrDetected(timeoutMs)
                        }
                    } else {
                        if (alreadyReported) {
                            Log.d("ANRDetector", "main thread recovered")
                        }
                        alreadyReported = false
                    }
                    Thread.sleep(checkIntervalMs)
                }
            } catch (e: InterruptedException) {
                Log.d("ANRDetector", "Monitor thread interrupted", e)
            }
            Log.d("ANRDetector", "Monitor thread finished")
        }
        monitorThread?.start()
    }

    fun stop() {
        isRunning = false
        monitorThread?.interrupt()
        monitorThread = null
    }

}

interface AnrListener {
    fun onAnrDetected(durationMs: Long)
}
