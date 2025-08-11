package com.example.track.listener

import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

/**
 * RecyclerView 曝光监听
 */
open class RecyclerViewExposer constructor(
    builder: Builder
) : AbsViewExposer<RecyclerView, RecyclerViewExposer.OnRecyclerViewExposeListener, RecyclerViewExposer>(
    builder
) {
    override val tag: String = "RecyclerViewExposer"
    private var mScrollState: Int? = null
    private var lastStartIndex = -1
    private var lastEndIndex = -1
    protected var delayRunnableList = mutableMapOf<Int, RcyDelayExposeRunnable>()
    private var mCurrentAdapter: RecyclerView.Adapter<*>? = null
    private var itemViewExposeTime = builder.itemViewExposeTime
    private var itemViewExposeProportion = builder.itemViewExposeProportion

    class Builder : AbsViewExposer.Builder<Builder, RecyclerViewExposer>() {
        override var exposeTime: Long = 0
        override var exposeProportion: Double = 0.0
        var itemViewExposeTime: Long = DEFAULT_EXPOSE_TIME
        var itemViewExposeProportion: Double = DEFAULT_EXPOSE_PROPORTION

        /**
         * 子视图曝光曝光时间
         */
        fun itemViewExposeTime(itemViewExposeTime: Long): Builder {
            this.itemViewExposeTime = itemViewExposeTime
            return this
        }

        /**
         * 子视图曝光曝光比例
         */
        fun itemViewExposeProportion(itemViewExposeProportion: Double): Builder {
            this.itemViewExposeProportion = itemViewExposeProportion
            return this
        }

        override fun build(): RecyclerViewExposer {
            return RecyclerViewExposer(this)
        }
    }

    interface OnRecyclerViewExposeListener : OnViewExposeListener<RecyclerView> {

        /**
         * RecyclerView ItemView 检查曝光
         * @param recyclerView RecyclerView
         * @param position 索引
         * @param exposedToUser 是否曝光给用户（此处的曝光不包括时间，仅为满足曝光面积）,true：曝光，false未曝光
         */
        fun onItemViewCheckedExpose(
            recyclerView: RecyclerView,
            position: Int,
            exposedToUser: Boolean
        ) {

        }

        /**
         * RecyclerView ItemView 开始曝光
         * @param recyclerView RecyclerView
         * @param position 索引
         */
        fun onItemViewBeginExpose(recyclerView: RecyclerView, position: Int) {

        }

        /**
         * RecyclerView ItemView 真实曝光
         * @param recyclerView RecyclerView
         * @param position 索引
         * @param exposeTime 已曝光时长(单位:毫秒)
         */
        fun onItemViewExposed(recyclerView: RecyclerView, position: Int, exposeTime: Long)

        /**
         * RecyclerView ItemView 取消曝光
         * @param recyclerView RecyclerView
         * @param position 索引
         */
        fun onItemViewCancelExpose(recyclerView: RecyclerView, position: Int) {

        }

        /**
         * RecyclerView 开始曝光
         * @param view RecyclerView
         */
        override fun onViewBeginExpose(view: RecyclerView) {

        }

        /**
         * RecyclerView 真实曝光
         * @param view RecyclerView
         * @param exposeTime 已曝光时长(单位:毫秒)
         */
        override fun onViewExposed(view: RecyclerView, exposeTime: Long) {

        }

        /**
         * RecyclerView 取消曝光
         * @param view RecyclerView
         */
        override fun onViewCancelExpose(view: RecyclerView) {

        }
    }

    abstract class RcyDelayExposeRunnable(
        recyclerView: RecyclerView,
        val position: Int
    ) : DelayExposeRunnable<RecyclerView>(recyclerView) {
        override fun toString(): String {
            return "position=${position}, exposeTime=${exposeTime()} ms"
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        addOnScrollListener()
        registerAdapterDataObserver(view?.adapter)
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        removeOnScrollListener()
        unregisterAdapterDataObserver()
    }

    private var adapterDataObserver: RecyclerView.AdapterDataObserver? = null
    private var scrollListener: RecyclerView.OnScrollListener? = null

    private fun createOnScrollListener(): RecyclerView.OnScrollListener {
        return object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                mScrollState = newState
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    checkItemViewExpose()
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager
                var offset = 0
                if (layoutManager is LinearLayoutManager) {
                    offset = if (layoutManager.orientation == LinearLayoutManager.HORIZONTAL) {
                        abs(dx)
                    } else {
                        abs(dy)
                    }
                }
                if (mScrollState == RecyclerView.SCROLL_STATE_SETTLING && offset > 50) {
                    return
                }
                checkItemViewExpose(true)
            }
        }
    }

    private fun createAdapterDataObserver(): RecyclerView.AdapterDataObserver {
        return object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
                logD("onItemRangeRemoved, positionStart=${positionStart},itemCount=${itemCount}")
                (positionStart until positionStart + itemCount).forEach { i ->
                    logD("onItemRangeRemoved, position=${i}")
                    delayRunnableList.remove(i)
                }
            }

            override fun onChanged() {
                super.onChanged()
                logD("onChanged")
                onItemViewCancelExpose()
                checkViewExpose()
            }

            override fun onItemRangeChanged(positionStart: Int, itemCount: Int) {
                super.onItemRangeChanged(positionStart, itemCount)
                logD("onItemRangeChanged, positionStart=${positionStart},itemCount=${itemCount}")

                val etx = positionStart + itemCount
                if ((positionStart in lastStartIndex..lastEndIndex) ||
                    (etx in lastStartIndex..lastEndIndex)
                ) {
                    onItemViewCancelExpose()
                    this@RecyclerViewExposer.view?.let {
                        onItemViewRangExpose(it, positionStart, etx)
                    }
                }
            }
        }
    }

    override fun startListener(
        view: RecyclerView,
        listener: OnRecyclerViewExposeListener
    ): RecyclerViewExposer {
        try {
            super.startListener(view, listener)
            addOnScrollListener()
            val adapter = view.adapter
            if (adapter == null) {
                logW("启动监听过早，adapter 还未设置！")
            } else {
                registerAdapterDataObserver(adapter)
            }
        } catch (e: Exception) {
            logE("startListener error!", e)
        }
        return this
    }


    override fun stopListener() {
        try {
            super.stopListener()
            lastStartIndex = -1
            lastEndIndex = -1
            removeOnScrollListener()
            unregisterAdapterDataObserver()
        } catch (e: Exception) {
            logE("stopListener error!", e)
        }
    }

    private fun addOnScrollListener() {
        removeOnScrollListener()
        view?.let {
            createOnScrollListener().apply {
                scrollListener = this
                it.addOnScrollListener(this)
            }
        }

    }

    private fun removeOnScrollListener() {
        scrollListener?.let {
            view?.removeOnScrollListener(it)
            scrollListener = null
        }
    }

    fun registerAdapterDataObserver(adapter: RecyclerView.Adapter<*>?) {
        if (mCurrentAdapter == adapter) {
            return
        }
        unregisterAdapterDataObserver()
        adapter?.let {
            createAdapterDataObserver().apply {
                it.registerAdapterDataObserver(this)
                adapterDataObserver = this
            }
        }
        mCurrentAdapter = adapter
    }

    private fun unregisterAdapterDataObserver() {
        mCurrentAdapter?.let { finalAdapter ->
            adapterDataObserver?.let {
                finalAdapter.unregisterAdapterDataObserver(it)
                adapterDataObserver = null
            }
        }
        this.mCurrentAdapter = null
    }

    /**
     * 检查 RecyclerView 是否曝光, 如果曝光同时检查子视图
     */
    override fun checkViewExpose(): Boolean {
        if (super.checkViewExpose()) {
            checkItemViewExpose()
            return true
        }
        return false
    }

    /**
     * RecyclerView 取消曝光
     */
    override fun onViewCancelExpose() {
        super.onViewCancelExpose()
        onItemViewCancelExpose()
    }

    /**
     * RecyclerView ItemView 取消曝光
     */
    fun onItemViewCancelExpose() {
        if (delayRunnableList.isNotEmpty() || lastStartIndex > -1 || lastEndIndex > -1) {
            logD("onItemViewCancelExpose")
            delayRunnableList.iterator().let { iterator ->
                val recyclerView = view
                if (recyclerView != null) {
                    while (iterator.hasNext()) {
                        val kv = iterator.next()
                        onItemViewCancelExpose(recyclerView, kv.key, kv.value)
                        iterator.remove()
                    }
                } else {
                    delayRunnableList.forEach {
                        removeCallbacks(it.value)
                    }
                    delayRunnableList.clear()
                }
            }
            lastStartIndex = -1
            lastEndIndex = -1
        }
    }

    /**
     * 检测 RecyclerView ItemView 是否曝光
     * @param filter 是否过滤，手动触发无须过滤
     */
    fun checkItemViewExpose(filter: Boolean = false) {
        try {
            view?.let { rcv ->
                val rvLayoutManager = rcv.layoutManager ?: return
                if (rvLayoutManager is LinearLayoutManager) {
                    val startIndex = rvLayoutManager.findFirstVisibleItemPosition()
                    val endIndex = rvLayoutManager.findLastVisibleItemPosition()

                    if (startIndex == -1 || endIndex == -1) {
                        logD("checkItemViewExpose, 无任何曝光对象!")
                        return
                    }

                    if (filter && this.lastStartIndex == startIndex && this.lastEndIndex == endIndex) {
                        return
                    }
//                    printInfo("checkItemViewExpose, ${startIndex}…${endIndex},last(${lastStartIndex}…${lastEndIndex})")
                    val visibleItemCount = endIndex - startIndex + 1
                    if (visibleItemCount == 0) {
                        return
                    }
                    if (onItemViewRangExpose(rcv, startIndex, endIndex)) {
                        this.lastStartIndex = startIndex
                        this.lastEndIndex = endIndex
                    }
                }
            }

        } catch (e: Exception) {
            logE("checkItemViewExpose error!", e)
        }
    }


    /**
     * RecyclerView ItemView 批量曝光
     */
    open fun onItemViewRangExpose(
        recyclerView: RecyclerView,
        startIndex: Int,
        endIndex: Int
    ): Boolean {
//        printInfo("onItemViewRangExpose, ${startIndex}...${endIndex}")
        delayRunnableList.filter {
            // 筛选出不在可视区域的曝光Runnable
            if (it.key < startIndex || it.key > endIndex) {
                return@filter true
            }

            return@filter false
        }.map {
            // 取出key(position)
            return@map it.key
        }.let {
            if (it.isNotEmpty()) {
                onItemViewCancelRangExpose(recyclerView, it)
            }
        }

        return (startIndex..endIndex).filter {
            if (onItemViewCheckedExpose(recyclerView, it)) {
                if (!delayRunnableList.containsKey(it)) {
                    return@filter true
                }
            } else {
                onItemViewCancelExpose(recyclerView, it)
            }
            return@filter false
        }.also {
            if (it.isNotEmpty()) {
                onItemViewRangBeginExpose(recyclerView, it)
            }
        }.isNotEmpty()

    }

    open fun onItemViewCheckedExpose(recyclerView: RecyclerView, position: Int): Boolean {
        val itemView = recyclerView.layoutManager?.findViewByPosition(position)
        val exposedToUser = itemView?.isExposeToUser(itemViewExposeProportion) ?: false
        exposeListener?.onItemViewCheckedExpose(recyclerView, position, exposedToUser)
        return exposedToUser
    }

    /**
     * RecyclerView ItemView 批量开始曝光
     */
    open fun onItemViewRangBeginExpose(recyclerView: RecyclerView, list: List<Int>) {
        logD("onItemViewRangBeginExpose, ${list.joinToString()}")
        list.forEach {
            onItemViewBeginExpose(recyclerView, it)
        }
    }

    /**
     * RecyclerView ItemView 单个开始曝光
     */
    open fun onItemViewBeginExpose(recyclerView: RecyclerView, position: Int) {
        val runnable = object : RcyDelayExposeRunnable(recyclerView, position) {
            override fun onExpose(view: RecyclerView, exposeTime: Long) {
                if (onItemViewCheckedExpose(view, this.position)) {
                    onItemViewExposed(view, this.position, exposeTime)
                } else {
                    onItemViewCancelExpose(view, this.position)
                }
            }
        }
        delayRunnableList[position] = runnable
        exposeListener?.onItemViewBeginExpose(recyclerView, position)
        postDelayed(runnable, itemViewExposeTime)
    }

    /**
     * RecyclerView ItemView 单个真实曝光
     */
    open fun onItemViewExposed(recyclerView: RecyclerView, position: Int, exposeTime: Long) {
        logD("onItemViewExposed, position=${position}, exposeTime=${exposeTime}ms")
        exposeListener?.onItemViewExposed(recyclerView, position, exposeTime)
    }


    /**
     * RecyclerView ItemView 批量取消曝光
     */
    open fun onItemViewCancelRangExpose(recyclerView: RecyclerView, list: List<Int>) {
        logD("onItemViewCancelRangExpose, ${list.joinToString()}")
        list.forEach {
            onItemViewCancelExpose(recyclerView, it)
        }
    }

    /**
     * RecyclerView ItemView 单个取消曝光
     */
    open fun onItemViewCancelExpose(
        recyclerView: RecyclerView,
        position: Int,
        runnable: RcyDelayExposeRunnable? = null
    ) {
        // 从列表移除
        (runnable ?: delayRunnableList.remove(position))?.let {
            logD("onItemViewCancelExpose, position=${position}")
            removeCallbacks(it)
            exposeListener?.onItemViewCancelExpose(recyclerView, position)
        }
    }
}

/**
 * 创建埋点构造器
 */
fun RecyclerView.createExposerBuilder(): RecyclerViewExposer.Builder {
    return RecyclerViewExposer.Builder()
}
