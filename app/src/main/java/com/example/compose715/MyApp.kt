package com.example.compose715

import android.app.Application
import android.os.Debug
import android.util.Log
import java.io.File

class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        dumpHeap()
    }

    // 在Application类中
    private fun dumpHeap() {
        Log.i("MyApp", "----dumpHeap")
        val file = File(externalCacheDir, "oom_heap.hprof")
        Debug.dumpHprofData(file.absolutePath)
    }
}