package com.example.compose715.test

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cn.wzbos.android.rudolph.annotations.Route
import com.example.compose715.R
import com.example.compose715.TestMainAct.Companion.TAG
import com.example.compose715.adapter.ItemAdapter
import com.example.compose715.adapter.ItemAdapter.OnItemClickListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Route(value = "/test/center")
class TestCenterAct : FragmentActivity() {

    private val rvResult: TextView by lazy {
        findViewById(R.id.tv_result_show)
    }

    private fun createDataList(): List<String> {
        val dataList = mutableListOf<String>()
        dataList.add("协程测试0")
        return dataList
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_center)

        findViewById<RecyclerView>(R.id.rv_test_center).let {
            it.layoutManager = LinearLayoutManager(this)
            it.adapter = ItemAdapter(createDataList(), object : OnItemClickListener {
                override fun onItemClick(desc: String, position: Int) {
                    Toast.makeText(this@TestCenterAct, desc, Toast.LENGTH_SHORT).show()
                    if (position == 0) {
                        lifecycleScope.launch(Dispatchers.IO) {
                            val res = WanRetrofitClient.wanApiService.getArticleList(1)
                            withContext(Dispatchers.Main) {
                                rvResult.text = res.data?.datas?.get(0)?.title
                            }
                        }
                    }
                }
            })
            it.addItemDecoration(DividerItemDecoration(this, LinearLayoutManager.VERTICAL))
        }
    }
}