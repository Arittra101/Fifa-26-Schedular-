package com.example.fifa26schedular

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import com.example.fifa26schedular.core.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class Fifa26Application : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@Fifa26Application)
            modules(appModule)
        }
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .components { add(SvgDecoder.Factory()) }
            .build()
}
