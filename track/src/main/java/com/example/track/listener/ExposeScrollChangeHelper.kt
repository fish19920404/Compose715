package com.example.track.listener

import android.os.Handler
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver

class ExposeScrollChangeHelper(scrollView: ViewGroup) :
    ViewTreeObserver.OnScrollChangedListener {

    private val rootView: ViewGroup? = scrollView.getChildAt(0) as ViewGroup?
    private val views = linkedSetOf<View>()
    private val exposeViews = linkedSetOf<View>()
    private var lastChildCount = 0

    init {
        //当视图树的布局发生改变或者View在视图树的可见状态发生改变时会调用的接口
        scrollView.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                val width = rootView?.width ?: 0
                val height = rootView?.height ?: 0
                if (width > 0 && height > 0 && (rootView?.childCount ?: 0) > 0) {
                    scrollView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    checkViewSize()
                }
            }
        })

        //当视图树的一些组件发生滚动时会调用的接口
        scrollView.viewTreeObserver.addOnScrollChangedListener(this)
    }

    override fun onScrollChanged() {
        Handler().postDelayed(runnable, 500)

    }

    private val runnable = Runnable {
        checkViewExpose()
    }

    private fun checkViewExpose() {
        views.forEach {
            val exposeView = it as ExposeViewListener
            if (it.isExposeToUser()) {
                if (!exposeViews.contains(it)) {
                    exposeViews.add(it)
                    exposeView.onVisibleChange(true)
                }
            } else {
                exposeViews.remove(it)
                exposeView.onVisibleChange(false)
            }

        }
    }

    private fun checkViewSize() {
        rootView?.apply {
            lastChildCount = childCount
            getChildExpose(rootView)
        }
    }

    private fun getChildExpose(view: View?) {
        view?.let {
            if (it is ExposeViewListener) {
                views.add(it)
            }
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) {
                    val child = view.getChildAt(i)
                    if (child is ExposeViewListener) {
                        views.add(child)
                    }
                    if (child is ViewGroup) {
                        getChildExpose(child)
                    }
                }
            }
        }
    }

}