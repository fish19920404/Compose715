package com.example.compose715.task

import android.util.Log
import com.example.startext.task.Task

class InitShareTask : Task() {

    override fun run() {
        try {
            Thread.sleep(3000)
            Log.i(TAG, "InitShareTask运行完毕，它所在的线程是：" + Thread.currentThread().name)
        } catch (ex: InterruptedException) {
            ex.printStackTrace()
        }
    }
}