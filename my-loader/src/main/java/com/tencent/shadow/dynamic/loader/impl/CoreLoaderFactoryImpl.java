package com.tencent.shadow.dynamic.loader.impl;

import android.content.Context;

import androidx.annotation.NonNull;

import com.tencent.shadow.core.loader.ShadowPluginLoader;
import com.tencent.shadow.sample.loader.SamplePluginLoader;

public class CoreLoaderFactoryImpl implements CoreLoaderFactory {

    @NonNull
    @Override
    public ShadowPluginLoader build(@NonNull Context context) {
        return new SamplePluginLoader(context);
    }
}
