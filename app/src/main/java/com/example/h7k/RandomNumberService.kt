package com.example.h7k

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlin.random.Random

class RandomNumberService : Service() {

    private val mBinder = MyBinder()

    inner class MyBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    override fun onBind(intent: Intent): IBinder {
        return mBinder
    }

    fun getRandomNumber(): Int {
        return Random.nextInt(0, 101)
    }
}