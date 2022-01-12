package com.um.feri.cs.pora.costumview

import android.os.Handler
import timber.log.Timber
import java.lang.Exception

class MyThread4Handler(val handler: Handler): Thread() {
    var OK = 1
    var ERROR = -1
    var stopRunning = false

    override fun run() {
        super.run()
        try {
            while (!stopRunning) {
                try {
                    val msg = handler.obtainMessage(
                        OK, "IF NEED DATA PUT HERE"
                    )
                    msg.sendToTarget()
                    sleep((1000 / 60).toLong())
                    Timber.d("runs every ${(1000 / 60).toLong()}ms")
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            val msg = handler.obtainMessage(
                ERROR, e.message
            )
            msg.sendToTarget()
        }
    }
}