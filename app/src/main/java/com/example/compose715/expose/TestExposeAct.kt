package com.example.compose715.expose

import android.content.Context
import android.os.Bundle
import android.print.PrintManager
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.DividerItemDecoration
import cn.wzbos.android.rudolph.annotations.Route
import com.example.compose715.R
import com.example.track.listener.AbsViewExposer
import com.example.track.listener.RecyclerViewExposer
import com.example.track.listener.RecyclerViewExposer.OnRecyclerViewExposeListener
import com.example.track.listener.createExposerBuilder

@Route(value = "/test/expose")
class TestExposeAct : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_expose)

//        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        findViewById<RecyclerView>(R.id.recyclerView).let {
            it.layoutManager = LinearLayoutManager(this)
            it.adapter = MyAdapter((1..20).map { content -> "Item $content" })
            it.addItemDecoration(DividerItemDecoration(this, LinearLayoutManager.VERTICAL))
            it.createExposerBuilder()
                .itemViewExposeTime(3000)
                .itemViewExposeProportion(0.5)
                .build()
                .startListener(it, object : OnRecyclerViewExposeListener {
                    override fun onItemViewExposed(
                        recyclerView: RecyclerView,
                        position: Int,
                        exposeTime: Long
                    ) {
                        Log.i("TestExposeAct", "曝光onItemViewExposed: $position, $exposeTime")
                    }
                })
        }
//        recyclerView.layoutManager = LinearLayoutManager(this)
//        recyclerView.adapter = MyAdapter((1..20).map { "Item $it" })

        // 添加分割线
//        val dividerItemDecoration = DividerItemDecoration(this, LinearLayoutManager.VERTICAL)
//        recyclerView.addItemDecoration(dividerItemDecoration)
//        recyclerView.createExposerBuilder()
//            .itemViewExposeTime(3000)
//            .itemViewExposeProportion(0.5)
//            .build()
//            .startListener(recyclerView, object : OnRecyclerViewExposeListener {
//                override fun onItemViewExposed(
//                    recyclerView: RecyclerView,
//                    position: Int,
//                    exposeTime: Long
//                ) {
//                    Log.i("TestExposeAct", "曝光onItemViewExposed: $position, $exposeTime")
//                }
//            })
    }

    class MyAdapter(private val items: List<String>) :
        RecyclerView.Adapter<MyAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val textView: TextView = view.findViewById(R.id.tv_item)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.activity_test_tv_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.textView.text = items[position]
        }

        override fun getItemCount() = items.size
    }

}