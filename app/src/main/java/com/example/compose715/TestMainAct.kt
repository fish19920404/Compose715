package com.example.compose715

import Article
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Animatable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.res.FontResourcesParserCompat.FamilyResourceEntry
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.example.compose715.wan.ArticleModule
import com.facebook.drawee.backends.pipeline.Fresco
import com.facebook.drawee.interfaces.DraweeController
import com.facebook.drawee.interfaces.DraweeHierarchy
import com.facebook.drawee.view.SimpleDraweeView
import com.facebook.imagepipeline.common.RotationOptions
import com.facebook.imagepipeline.request.BasePostprocessor
import com.facebook.imagepipeline.request.ImageRequest
import com.facebook.imagepipeline.request.ImageRequestBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class TestMainAct : FragmentActivity() {

    companion object {
        val TAG = "TestMainAct"
    }

    var articleVM = ArticleModule(null)
    lateinit var textView: android.widget.TextView
    lateinit var imagePic: ImageView
    lateinit var imagePic1: SimpleDraweeView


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
        imagePic = findViewById(R.id.iv_pic)
        imagePic1 = findViewById(R.id.my_image_view)

        val uri =
            Uri.parse("https://akim-oss.aikucun.com/akim-member-aggr-file/6a1786beb19a4a1cc1537921b529be161adb8524_1754543552692_35.png")

        imagePic1.setImageURI("https://akim-oss.aikucun.com/akim-member-aggr-file/6a1786beb19a4a1cc1537921b529be161adb8524_1754543552692_35.png")

        findViewById<Button>(R.id.btn_test1).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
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
//            startActivity(Intent(this, TestOOMAct::class.java))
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