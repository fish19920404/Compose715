package com.example.track.listener

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import java.util.UUID

abstract class AbsViewExposer<T : View, E : AbsViewExposer.OnViewExposeListener<T>, R : AbsViewExposer<T, E, R>>(
    builder: Builder<*, *>
) : DefaultLifecycleObserver {
    companion object {
        const val DEFAULT_EXPOSE_TIME = 500L        // 默认曝光时间
        const val DEFAULT_EXPOSE_PROPORTION = 0.5   // 默认曝光比例
    }

    open val tag = "AbsViewExposer"
    protected var view: T? = null
    private val name: String? = builder.name
    private val exposeTime: Long = builder.exposeTime
    private val exposeProportion: Double = builder.exposeProportion
    private val debug: Boolean = builder.debug
    protected var exposing = false //是否处于曝光中


    private val handler = Handler(Looper.getMainLooper())
    private val exposeId: String = UUID.randomUUID().toString().replace("-", "")
    private val logPrefix by lazy { if (!name.isNullOrBlank()) "[${exposeId}_${name}]" else exposeId }
    private var runnable: DelayExposeRunnable<T>? = null
    var exposeListener: E? = null


    @Suppress("UNCHECKED_CAST")
    abstract class Builder<B : Builder<B, R>, R : AbsViewExposer<*, *, *>> {
        open var exposeTime: Long = DEFAULT_EXPOSE_TIME
        open var exposeProportion: Double = DEFAULT_EXPOSE_PROPORTION
        var name: String? = null
        var debug: Boolean = false

        /**
         * 曝光时间 (默认值：500ms)
         */
        fun exposeTime(exposeTime: Long): B {
            this.exposeTime = exposeTime
            return this as B
        }

        /**
         * 曝光比例间 (默认值：DEFAULT_EXPOSE_PROPORTION)
         */
        fun exposeProportion(exposeProportion: Double): B {
            this.exposeProportion = exposeProportion
            return this as B
        }

        /**
         * 曝光器名称（通常用于调试）
         */
        fun name(name: String?): B {
            this.name = name
            return this as B
        }

        /**
         * 调试开关
         */
        fun debug(debug: Boolean): B {
            this.debug = debug
            return this as B
        }

        abstract fun build(): R
    }

    interface OnViewExposeListener<V> {
        /**
         * 开始曝光
         */
        fun onViewBeginExpose(view: V) {

        }

        /**
         * 正式曝光
         */
        fun onViewExposed(view: V, exposeTime: Long)

        /**
         * 取消曝光
         */
        fun onViewCancelExpose(view: V) {

        }

    }

    fun logD(message: String) {
        if (debug) {
            Log.d(tag, "$logPrefix $message")
        }
    }

    fun logW(message: String) {
        Log.w(tag, "$logPrefix $message")
    }

    fun logE(message: String, throwable: Throwable) {
        Log.e(tag, "$logPrefix $message", throwable)
    }

    private var onGlobalLayoutListener: OnGlobalLayoutListener? = null


    override fun onResume(owner: LifecycleOwner) {
        logD("onResume")
        checkViewExpose()
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        logD("onPause")
        exposing = false
        onViewCancelExpose()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        stopListener()
    }

    /**
     * 开始监听
     */
    open fun startListener(view: T, listener: E): AbsViewExposer<T, E, R> {
        try {
            logD("startListener")
            this.view = view
            this.exposeListener = listener
            val ctx = view.context
            if (ctx is LifecycleOwner) {
                ctx.lifecycle.removeObserver(this)
                ctx.lifecycle.addObserver(this)
            }
            checkViewExpose()
        } catch (e: Exception) {
            logE("startListener error!", e)
        }
        return this
    }


    /**
     * 停止监听
     */
    open fun stopListener() {
        try {
            logD("stopListener")
            val ctx = view?.context
            if (ctx is LifecycleOwner) {
                ctx.lifecycle.removeObserver(this)
            }
            onViewCancelExpose()
            logD("stopListener,stopped!")
        } catch (e: Exception) {
            logE("stopListener error!", e)
        }
    }


    /**
     * 检测是否曝光
     */
    open fun checkViewExpose(): Boolean {
        return try {
            val isVisibleToUser = view?.isExposeToUser(exposeProportion) == true
            if (isVisibleToUser) {
                onViewBeginExpose()
            } else {
                onViewCancelExpose()
            }
            isVisibleToUser
        } catch (e: Exception) {
            logE("checkViewExpose error!", e)
            false
        }
    }


    /**
     * 开始曝光
     */
    open fun onViewBeginExpose() {
        if (!exposing) {
            logD("onViewBeginExpose")
            view?.let { v ->
                runnable = object : DelayExposeRunnable<T>(v) {
                    override fun onExpose(view: T, exposeTime: Long) {
                        if (view.isExposeToUser(exposeProportion)) {
                            onViewExposed(view, exposeTime)
                        } else {
                            onViewCancelExpose()
                        }
                    }
                }.also {
                    postDelayed(it, exposeTime)
                }
                exposeListener?.onViewBeginExpose(v)
            }
            exposing = true
        }
    }

    fun postDelayed(runnable: DelayExposeRunnable<T>, time: Long) {
        if (time > 0) {
            handler.postDelayed(runnable, time)
        } else {
            handler.post(runnable)
        }
    }

    fun removeCallbacks(runnable: DelayExposeRunnable<T>) {
        handler.removeCallbacksAndMessages(runnable)
    }

    /**
     * 成功曝光
     */
    fun onViewExposed(view: T, exposeTime: Long) {
        logD("onViewExposed, ${exposeTime}ms")
        exposeListener?.onViewExposed(view, exposeTime)
    }

    /**
     * 取消曝光
     */
    open fun onViewCancelExpose() {
        if (exposing) {
            logD("onViewCancelExpose")
            runnable?.let {
                handler.removeCallbacksAndMessages(it)
                runnable = null
            }
            view?.let {
                exposeListener?.onViewCancelExpose(it)
            }
            exposing = false
        }

    }


    abstract class DelayExposeRunnable<T : View>(
        private val view: T,
    ) : Runnable {
        private val beginExposeTime = System.currentTimeMillis()
        fun exposeTime(): Long {
            return System.currentTimeMillis() - beginExposeTime
        }

        override fun run() {
            onExpose(view, exposeTime())
        }

        override fun toString(): String {
            return "exposeTime=${exposeTime()}ms"
        }

        abstract fun onExpose(
            view: T,
            exposeTime: Long
        )
    }


}