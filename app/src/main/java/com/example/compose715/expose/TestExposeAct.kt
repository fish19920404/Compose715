package com.example.compose715.expose

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import cn.wzbos.android.rudolph.annotations.Route

@Route(value = "/test/expose")
class TestExposeAct : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

}