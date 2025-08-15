package com.example.compose715.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.compose715.R

class ItemAdapter(private var items: List<String>, private var listener: OnItemClickListener?) :
    RecyclerView.Adapter<ItemAdapter.ViewHolder>() {

    interface OnItemClickListener {
        fun onItemClick(desc: String, position: Int)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(R.id.tv_item)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_test_tv_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (position >= 0 && position < items.size) {
            holder.textView.text = items[position]
            holder.itemView.setOnClickListener {
                // 处理点击事件
                listener?.onItemClick(items[position], position)
            }
        }
    }

    override fun getItemCount() = items.size

    // 提供清理 listener 的方法，避免内存泄漏
    fun clearListener() {
        listener = null
    }
}