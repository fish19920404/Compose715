package com.example.compose715

import Article
import WanRetrofitClient
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import cn.wzbos.android.rudolph.Rudolph
import cn.wzbos.android.rudolph.annotations.Extra
import cn.wzbos.android.rudolph.annotations.Route
import com.example.compose715.expose.TestExposeAct
import com.example.compose715.expose.TestExposeActRouter
import com.example.compose715.product.ProductDetailActivity
import com.example.compose715.product.ProductDetailActivityRouter
import com.example.compose715.test.TestCenterAct
import com.example.compose715.test.TestCenterActRouter
import com.example.compose715.wan.ArticleModule
import com.facebook.drawee.view.SimpleDraweeView
import com.tencent.shadow.dynamic.host.EnterCallback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Route(value = "/test/main")
class TestMainAct : FragmentActivity() {

    companion object {
        val TAG = "TestMainAct"
    }

    @Extra("index")
    var index: Int = 0

    @Extra("name")
    var name: String? = null

    var articleVM = ArticleModule(null)
    lateinit var textView: android.widget.TextView
    lateinit var imagePic: ImageView
    lateinit var imagePic1: SimpleDraweeView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Rudolph.bind(this)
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

        findViewById<Button>(R.id.btn_center).setOnClickListener {
            TestCenterActRouter.builder().build().execute()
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
                    Greeting("Compose Android")
                }
            }
        )
        imagePic = findViewById(R.id.iv_pic)
        imagePic1 = findViewById(R.id.my_image_view)

        val uri =
            Uri.parse("https://akim-oss.aikucun.com/akim-member-aggr-file/6a1786beb19a4a1cc1537921b529be161adb8524_1754543552692_35.png")

        imagePic1.setImageURI("https://akim-oss.aikucun.com/akim-member-aggr-file/6a1786beb19a4a1cc1537921b529be161adb8524_1754543552692_35.png")

        findViewById<Button>(R.id.btn_test1).setOnClickListener {
            Toast.makeText(this, "btn_test1", Toast.LENGTH_SHORT).show()
//            TestOOMActRouter.builder().build().execute()
            ProductDetailActivityRouter.builder().build().execute()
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

        findViewById<Button>(R.id.btn_test11).setOnClickListener {
//            TestExposeActRouter.builder().build().execute()

            // 跳转到插件
            var pluginManager = PluginApp.getPluginManager()
            val bundle = Bundle().apply {
                putString("plugin_path", "/data/local/tmp/plugin-debug.zip")
                putString("part_key", "my-plugin")
                putString("activity_class_name", "启动的插件Activity路径")
                putBundle("extra_to_plugin_bundle", Bundle())
            }
            pluginManager.enter(this, 110, Bundle(), object : EnterCallback {

                override fun onShowLoadingView(p0: View?) {
                    Log.i(TAG, "onShowLoadingView")
                }

                override fun onCloseLoadingView() {
                    Log.i(TAG, "onCloseLoadingView")
                }

                override fun onEnterComplete() {
                    Log.i(TAG, "onEnterComplete")
                }

            })
        }

        findViewById<Button>(R.id.btn_test2).setOnClickListener {
            TestOOMActRouter.builder().build().execute()
        }

        findViewById<Button>(R.id.btn_test2).setOnClickListener {
            Log.i(TAG, "测试结果---- ---- ${Thread.currentThread().name}")
            lifecycleScope.launch {
                var firstArticle: Article? = null
                withContext(Dispatchers.IO) {
                    Log.i(TAG, "测试结果 222222---- ${Thread.currentThread().name}")
                    val res = WanRetrofitClient.wanApiService.getArticleList(1)
                    res.data?.datas?.get(0)?.let { it1 ->
                        Log.i(TAG, "测试结果 result---- $it1")
                        firstArticle = it1
                    }
                }
                // 确保在主线程中更新UI和LiveData
                Log.i(TAG, "测试结果 33333---- ${Thread.currentThread().name}")
                firstArticle?.let {
                    articleVM.setCurrent(it)
                }
                textView = findViewById(R.id.tv_desc_ext)
                textView.text = articleVM.firstArticle.value?.title
            }
        }
    }
}