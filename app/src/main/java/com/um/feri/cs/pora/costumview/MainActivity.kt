package com.um.feri.cs.pora.costumview

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.um.feri.cs.pora.costumview.databinding.ActivityMainBinding
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var updatedTime: Long = 0
    private var thread4Handler: MyThread4Handler? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.myClock1.speed = 500.0 //ms one turn
        binding.myClock2.speed = 250.0
    }

    fun setUpdatedTime(updatedTime1: Long) {
        updatedTime = updatedTime1
        binding.myClock1.setUnitsOf60ByTime(updatedTime)
        binding.myClock2.setUnitsOf60ByTime(updatedTime)
    }

    //Handler / Thread way dealing with asynchronous task
    fun startStopClickH(v: View) { //on klik na gumbu
        if (thread4Handler == null) {
            val handler = object : Handler(Looper.getMainLooper()) {
                override fun handleMessage(msg: Message) {
                    super.handleMessage(msg)
                    setUpdatedTime(System.currentTimeMillis())
                    Timber.d(msg.what.toString() + " RUNS ON MAIN THREAD " + msg.obj)
                }
            }
            thread4Handler = MyThread4Handler(handler)
            thread4Handler!!.start()
        } else {
            thread4Handler!!.stopRunning = true
            thread4Handler = null
        }
    }
}
