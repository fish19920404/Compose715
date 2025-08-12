package com.example.compose715

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import cn.wzbos.android.rudolph.annotations.Route
import kotlin.concurrent.thread


@Route(value = "/test/oom")
class TestOOMAct : FragmentActivity() {

    companion object {
        private const val TAG = "TestOOMAct"

        private var b = 10  // 伴生对象成员
    }

    private val bigObjectList = mutableListOf<ByteArray>()
    private val leakedBitmaps = mutableListOf<Bitmap>()
    private val leakedStrings = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_oom)

        findViewById<Button>(R.id.btn_test).setOnClickListener {
            simulateJavaOOM()
        }

        findViewById<Button>(R.id.btn_test1).setOnClickListener {
            simulateBitmapOOM()
        }

        findViewById<Button>(R.id.btn_test2).setOnClickListener {
            Toast.makeText(this, "gg", Toast.LENGTH_SHORT).show()
        }
    }


    private fun simulateJavaOOM() {
        try {
            while (true) {
                // 每次分配1MB内存
                bigObjectList.add(ByteArray(1024 * 1024))
                Log.d(TAG, "Allocated: ${bigObjectList.size}MB")
                updateStatus("Allocated: ${bigObjectList.size}MB")
            }
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "OOM Occurred!", e)
        }
    }

    private fun simulateBitmapOOM1() {
        val bitmapList = mutableListOf<Bitmap>()
        try {
//            val testConfigs = arrayOf(
//                Bitmap.Config.ALPHA_8,
//                Bitmap.Config.RGB_565,
//                Bitmap.Config.ARGB_8888
//            )
//            testConfigs.forEach { config ->
//                try {
//                    val bitmap = Bitmap.createBitmap(4000, 4000, config)
//                    Log.i(TAG, "Success with $config")
//                    bitmapList.add(bitmap)
//                } catch (e: OutOfMemoryError) {
//                    Log.e(TAG, "OOM with $config")
//                }
//            }

            while (true) {
                // 创建大尺寸Bitmap
                val options = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val bitmap = Bitmap.createBitmap(4000, 4000, options.inPreferredConfig)
                bitmapList.add(bitmap)
                Log.d(TAG, "Bitmap count: ${bitmapList.size}")
            }
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "Bitmap OOM!", e)
        }
    }

    private fun simulateBitmapOOM() {
        thread {
            try {
                while (true) {
                    val bitmap = Bitmap.createBitmap(4000, 4000, Bitmap.Config.ARGB_8888)
                    leakedBitmaps.add(bitmap)
                    runOnUiThread {
                        updateStatus("Bitmaps: ${leakedBitmaps.size}")
                    }
                }
            } catch (e: OutOfMemoryError) {
                runOnUiThread {
                    updateStatus("Bitmap OOM occurred!")
                }
            }
        }
    }

    private var a = 10


    private fun updateStatus(text: String) {
        findViewById<TextView>(R.id.tv_status).text = text
    }

    inner class TestClass {
        fun setA(code: Int) {
            a = code
            b = code
        }
    }

}