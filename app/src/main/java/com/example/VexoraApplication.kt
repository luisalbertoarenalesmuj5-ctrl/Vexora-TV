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

    override fun onCreate() {
        super.onCreate()
        com.example.ui.auth.ensureFirebaseInitialized(this)
    }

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
                    .maxSizePercent(if (isLowRam) 0.08 else 0.15)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("vexora_image_cache"))
                    .maxSizeBytes(if (isLowRam) 24L * 1024L * 1024L else 48L * 1024L * 1024L)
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
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> {
                runCatching { sharedImageLoader.memoryCache?.clear() }
                runCatching { imageHttpClient.connectionPool.evictAll() }
                com.example.data.ChannelLogoResolver.trimCaches()
            }
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> {
                runCatching { sharedImageLoader.memoryCache?.trimMemory(level) }
            }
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
                val am = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                val isLowRam = am?.isLowRamDevice == true || (am?.memoryClass ?: 256) <= 128
                if (isLowRam) {
                    app.imageLoader.memoryCache?.clear()
                    com.example.data.ChannelLogoResolver.trimCaches()
                }
            }
        }
    }
}

