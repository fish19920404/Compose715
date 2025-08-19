package com.example.compose715

import android.app.Application
import android.content.Context
import android.os.SystemClock
import android.util.Log
import cn.wzbos.android.rudolph.Rudolph
import com.bytedance.rheatrace.RheaTrace3
import com.example.compose715.task.InitBuglyTask
import com.example.compose715.task.InitJPushTask
import com.example.compose715.task.InitShareTask
import com.example.startext.TaskManager
import com.facebook.drawee.backends.pipeline.Fresco
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

class MyApp : Application() {

    private val executor = Executors.newCachedThreadPool()
    private val latch = CountDownLatch(4)

    companion object {
        var TAG = "MyApp"
    }

    override fun onCreate() {
        super.onCreate()
        Rudolph.init(this)
        printApplicationName(this.javaClass.name)
        dumpHeap()
        Fresco.initialize(this)

        Log.i(TAG, "************************MyApplication开始执行************************")
        TaskManager.instance
            .add(InitBuglyTask()) // 默认添加，并发处理
            .add(InitJPushTask()) // 等待主线程处理完毕，再进行执行
            .add(InitShareTask())
            .start()
        Log.i(TAG, "************************MyApplication执行完毕************************")
    }

    // 在Application类中
    private fun dumpHeap() {
//        Log.i("MyApp", "----dumpHeap")
//        val file = File(externalCacheDir, "oom_heap.hprof")
//        Debug.dumpHprofData(file.absolutePath)
    }

    var attachTimeStart: Long? = null
    var attachTimeEnd: Long? = null

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
//        RheaTrace3.init(base)
//        initSdks()
//        latch.await()

//        attachTimeStart = SystemClock.uptimeMillis();
//        SystemClock.sleep(2000)
//        attachTimeEnd = SystemClock.uptimeMillis();
//        Log.d(TAG, "attachBaseContext time = " + (attachTimeEnd!! - attachTimeStart!!));
    }

    private fun initSdks() {
        initCrashSdk()
        initImageLoaderAsync()
        initVideoDecoderAsyc()
        initVideoPlayerAsync()
        initRouterAsync()
        initNetwork()
    }

    private fun initRouterAsync() {
        executor.execute {
            fibonacci(12)
            latch.countDown()
        }
    }

    private fun initVideoPlayerAsync() {
        executor.execute {
            fibonacci(15)
            latch.countDown()
        }
    }

    private fun initVideoDecoderAsyc() {
        executor.execute {
            fibonacci(14)
            latch.countDown()
        }
    }

    private fun initImageLoaderAsync() {
        executor.execute {
            fibonacci(20)
            latch.countDown()
        }
    }

    private fun initNetwork() {
        println(fibonacci(10))
    }

    private fun initCrashSdk() {
        println(fibonacci(12))
    }

    private fun fibonacci(n: Int): Int {
        RheaTrace3.captureStackTrace(false)
        if (n == 0) return 0
        return if (n == 1) 1 else fibonacci(n - 1) + fibonacci(n - 2)
    }

    private fun printApplicationName(appName: String) {
        Log.i("RheaTrace", appName)
    }
}