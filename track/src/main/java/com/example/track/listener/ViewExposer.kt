package com.example.track.listener

import android.content.Context
import android.graphics.Rect
import android.util.DisplayMetrics
import android.view.View
import android.view.WindowManager

open class ViewExposer(
    builder: Builder
) : AbsViewExposer<View, ViewExposer.OnViewExposeListener, ViewExposer>(builder) {

    override val tag: String = "ViewExposer"

    interface OnViewExposeListener : AbsViewExposer.OnViewExposeListener<View>

    class Builder : AbsViewExposer.Builder<Builder, ViewExposer>() {
        override fun build(): ViewExposer {
            return ViewExposer(this)
        }
    }
}

/**
 * 创建埋点构造器
 */
fun View.createExposerBuilder(
): ViewExposer.Builder {
    return ViewExposer.Builder()
}

/**
 * 检查View是否达到曝光比例条件
 * @param proportion 曝光比例 0-1 (默认：50%)
 * @return 曝光:true，不曝光:false
 */
fun View.isExposeToUser(proportion: Double = 0.5): Boolean {
    if (this.width == 0 || this.height == 0) {
        return false
    }

    if (this.visibility != View.VISIBLE) {
        return false
    }
    val rect = Rect()
    val isVisible = this.getGlobalVisibleRect(rect)

    if (!isVisible) {
        return false
    }

    if (proportion <= 0) {
        return true
    }

    val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val dm = DisplayMetrics()
    wm.defaultDisplay.getRealMetrics(dm)
    val screenWidth = dm.widthPixels
    val screenHeight = dm.heightPixels

    // 计算是否相交
    if (!rect.intersect(0, 0, screenWidth, screenHeight)) {
        return false
    }

    // 视图可见面积
    val visibleArea = rect.width() * rect.height()
    // 视图总计面积
    val totalArea = this.width * this.height
    // 计算曝光比例
    val exposeProportion = visibleArea.toDouble() / totalArea.toDouble()
    return exposeProportion >= proportion
}


