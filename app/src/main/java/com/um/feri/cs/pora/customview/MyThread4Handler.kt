package com.um.feri.cs.pora.customview

import android.os.Handler
import timber.log.Timber

class MyThread4Handler(private val handler: Handler) : Thread("clock-tick") {
    @Volatile
    private var stopRunning = false

    override fun run() {
        Timber.d("Clock thread started")
        try {
            while (!stopRunning && !isInterrupted) {
                val message = handler.obtainMessage(MSG_TICK, System.currentTimeMillis())
                if (stopRunning || !handler.sendMessage(message)) return
                sleep(FRAME_MS)
            }
        } catch (_: InterruptedException) {
            // shutdown() interrupts the sleep so the thread can exit at once.
        } catch (error: Exception) {
            if (!stopRunning) {
                handler.obtainMessage(MSG_ERROR, error.message).sendToTarget()
            }
        }
    }

    fun shutdown() {
        stopRunning = true
        interrupt()
    }

    companion object {
        const val MSG_TICK = 1
        const val MSG_ERROR = -1
        private const val FRAME_MS = 1000L / 60L
    }
}
