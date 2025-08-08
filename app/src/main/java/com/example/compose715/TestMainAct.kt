package com.example.compose715

import android.R.attr.button
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import android.widget.Button
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.FragmentActivity


class TestMainAct : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btn_test).setOnClickListener {
//            startActivity(Intent(this, MainActivity::class.java))
            try {
                // 休眠6秒，超过ANR阈值(5秒)
                Thread.sleep(10000)
//                Toast.makeText(this, "ANR", Toast.LENGTH_SHORT).show()
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }

        val frameLayout = FrameLayout(this)
        addContentView(
            frameLayout,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        frameLayout.addView(
            ComposeView(this).apply {
                setContent {
                    Greeting("Android")
                }
            }
        )


        findViewById<Button>(R.id.btn_test1).setOnClickListener {
//            startActivity(Intent(this, MainActivity::class.java))
            Toast.makeText(this, "btn_test1", Toast.LENGTH_SHORT).show()
//            val latch = CountDownLatch(1)
//
//            // 启动后台线程
//            thread {
//                Thread.sleep(10000) // 后台线程休眠10秒
//                latch.countDown()
//            }
//
//            // 主线程等待后台线程完成(错误做法)
//            latch.await() // 这
        }

        findViewById<Button>(R.id.btn_test2).setOnClickListener {
            startActivity(Intent(this, TestOOMAct::class.java))
        }
    }
}