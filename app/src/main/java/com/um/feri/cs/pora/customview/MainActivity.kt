package com.um.feri.cs.pora.customview

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import androidx.appcompat.app.AppCompatActivity
import com.um.feri.cs.pora.customview.databinding.ActivityMainBinding
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var clockThread: MyThread4Handler? = null
    private var tickHandler: Handler? = null
    private var generation = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.myClock1.speed = 500.0
        binding.myClock2.speed = 250.0
        binding.startStop.setOnClickListener {
            if (clockThread == null) startUpdates() else stopUpdates()
        }
    }

    override fun onStop() {
        stopUpdates()
        super.onStop()
    }

    private fun startUpdates() {
        cancelUpdates()
        val current = ++generation
        val handler = object : Handler(Looper.getMainLooper()) {
            override fun handleMessage(msg: Message) {
                if (current != generation || isDestroyed) return
                when (msg.what) {
                    MyThread4Handler.MSG_TICK -> {
                        val now = msg.obj as? Long ?: return
                        binding.myClock1.setUnitsOf60ByTime(now)
                        binding.myClock2.setUnitsOf60ByTime(now)
                    }
                    MyThread4Handler.MSG_ERROR -> Timber.e("Clock thread stopped: %s", msg.obj)
                }
            }
        }
        tickHandler = handler
        clockThread = MyThread4Handler(handler).also { it.start() }
        binding.startStop.setText(R.string.stop_clock)
    }

    private fun stopUpdates() {
        val wasRunning = clockThread != null
        cancelUpdates()
        if (wasRunning) Timber.d("Clock thread stopped")
        if (::binding.isInitialized) {
            binding.startStop.setText(R.string.start_clock)
        }
    }

    private fun cancelUpdates() {
        generation++
        clockThread?.shutdown()
        clockThread = null
        tickHandler?.removeCallbacksAndMessages(null)
        tickHandler = null
    }
}
