package com.um.feri.cs.pora.customview

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.um.feri.cs.pora.customview.databinding.ActivityMainBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var clockThread: MyThread4Handler? = null
    private var tickHandler: Handler? = null
    private var clockJob: Job? = null
    private var generation = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.myClock1.speed = 500.0
        binding.myClock2.speed = 250.0
        binding.startStop.setOnClickListener {
            if (clockThread != null) {
                stopUpdates()
            } else {
                stopCoroutineUpdates()
                startUpdates()
            }
        }
        binding.startStopCoroutine.setOnClickListener {
            if (clockJob?.isActive == true) {
                stopCoroutineUpdates()
            } else {
                stopUpdates()
                startCoroutineUpdates()
            }
        }
    }

    override fun onStop() {
        stopUpdates()
        stopCoroutineUpdates()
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
                        showTick(now)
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

    private fun startCoroutineUpdates() {
        clockJob?.cancel()
        val job = lifecycleScope.launch(Dispatchers.Default) {
            Timber.d("Clock coroutine started")
            try {
                while (isActive) {
                    val now = System.currentTimeMillis()
                    withContext(Dispatchers.Main) {
                        if (!isActive || isDestroyed) return@withContext
                        showTick(now)
                    }
                    delay(FRAME_MS)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Timber.e("Clock coroutine stopped: %s", error.message)
            }
        }
        clockJob = job
        binding.startStopCoroutine.setText(R.string.stop_coroutine)
        job.invokeOnCompletion {
            runOnUiThread {
                if (clockJob !== job || isDestroyed || !::binding.isInitialized) return@runOnUiThread
                clockJob = null
                binding.startStopCoroutine.setText(R.string.start_coroutine)
            }
        }
    }

    private fun stopCoroutineUpdates() {
        val wasRunning = clockJob?.isActive == true
        clockJob?.cancel()
        clockJob = null
        if (wasRunning) Timber.d("Clock coroutine stopped")
        if (::binding.isInitialized) {
            binding.startStopCoroutine.setText(R.string.start_coroutine)
        }
    }

    private fun showTick(now: Long) {
        binding.myClock1.setUnitsOf60ByTime(now)
        binding.myClock2.setUnitsOf60ByTime(now)
    }

    companion object {
        private const val FRAME_MS = 1000L / 60L
    }
}
