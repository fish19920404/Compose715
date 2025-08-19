package com.example.compose715.task

import android.util.Log
import com.example.startext.task.ITask
import com.example.startext.task.Task

class InitJPushTask : Task() {

    override fun dependentArr(): MutableList<Class<out ITask>> {
        val tasks = mutableListOf<Class<out ITask>>()
        tasks.add(InitShareTask::class.java)
        return tasks
    }

    override fun run() {
        try {
            Thread.sleep(1500)
            Log.i(TAG,"InitJPushTask运行完毕，它所在的线程是：" + Thread.currentThread().name)
        } catch (ex: InterruptedException) {
            ex.printStackTrace()
        }
    }
}