package com.example

import android.app.ActivityManager
import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.imageLoader
import coil.memory.MemoryCache
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class VexoraApplication : Application(), ImageLoaderFactory {

    private val imageHttpClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val imageDispatcher = Dispatcher().apply {
            maxRequests = 8
            maxRequestsPerHost = 3
        }
        OkHttpClient.Builder()
            .dispatcher(imageDispatcher)
            .dns(com.example.data.VexoraNetworkTuning.ipv4FirstDns)
            .connectionPool(com.example.data.VexoraNetworkTuning.createWifiConnectionPool(8))
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val sharedImageLoader: ImageLoader by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val isLowRam = activityManager?.isLowRamDevice == true ||
            (activityManager?.memoryClass ?: 256) <= 128

        ImageLoader.Builder(this)
            .okHttpClient(imageHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(if (isLowRam) 0.025 else 0.04)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("vexora_image_cache"))
                    .maxSizeBytes(24L * 1024L * 1024L)
                    .build()
            }
            .bitmapConfig(Bitmap.Config.RGB_565)
            .allowRgb565(true)
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }

    override fun newImageLoader(): ImageLoader = sharedImageLoader

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
            level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE
        ) {
            runCatching { sharedImageLoader.memoryCache?.clear() }
            runCatching { imageHttpClient.connectionPool.evictAll() }
            com.example.data.ChannelLogoResolver.trimCaches()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        runCatching { sharedImageLoader.memoryCache?.clear() }
        runCatching { imageHttpClient.connectionPool.evictAll() }
        com.example.data.ChannelLogoResolver.trimCaches()
    }

    companion object {
        fun trimImageMemoryCache(context: Context) {
            runCatching {
                val app = context.applicationContext
                app.imageLoader.memoryCache?.clear()
                if (app is VexoraApplication) {
                    app.imageHttpClient.connectionPool.evictAll()
                }
                com.example.data.ChannelLogoResolver.trimCaches()
            }
        }
    }
}

