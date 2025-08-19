package com.example.compose715.task

import android.util.Log
import com.example.startext.task.Task

class InitBuglyTask: Task() {

    override fun needWait(): Boolean {
        return true
    }

    override fun run() {
        try {
            Thread.sleep(2000)
            Log.i(TAG,"InitBaiduMapTask运行完毕，它所在的线程是：" + Thread.currentThread().name)
        } catch (ex: InterruptedException) {
            ex.printStackTrace()
        }
    }
}