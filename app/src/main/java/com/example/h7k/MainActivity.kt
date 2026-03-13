package com.example.h7k

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var mService: RandomNumberService? = null
    private var mBound = false
    private lateinit var tvNumber: TextView
    private val handler = Handler(Looper.getMainLooper())

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as RandomNumberService.MyBinder
            mService = binder.getService()
            mBound = true
            startUpdateLoop()
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            mBound = false
            mService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvNumber = findViewById(R.id.tvRandomNumber)
        val btnBind = findViewById<Button>(R.id.btnBind)
        val btnUnbind = findViewById<Button>(R.id.btnUnbind)

        btnBind.setOnClickListener {
            if (!mBound) {
                val intent = Intent(this, RandomNumberService::class.java)
                bindService(intent, connection, Context.BIND_AUTO_CREATE)
            }
        }

        btnUnbind.setOnClickListener {
            if (mBound) {
                unbindService(connection)
                mBound = false
                mService = null
                tvNumber.text = "—"
            }
        }
    }

    private fun startUpdateLoop() {
        handler.post(object : Runnable {
            override fun run() {
                if (mBound && mService != null) {
                    val num = mService?.getRandomNumber()
                    tvNumber.text = num.toString()
                    handler.postDelayed(this, 1000)
                }
            }
        })
    }

    override fun onStop() {
        super.onStop()
        if (mBound) {
            unbindService(connection)
            mBound = false
        }
    }
}