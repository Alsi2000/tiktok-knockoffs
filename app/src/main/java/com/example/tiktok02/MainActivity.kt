package com.example.tiktok02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import coil.ImageLoader
import coil.compose.LocalImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.tiktok02.ui.screen.ExperienceScreen
import com.example.tiktok02.ui.theme.Tiktok02Theme
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val imageLoader = ImageLoader.Builder(this)
                .memoryCache {
                    MemoryCache.Builder(this)
                        .maxSizePercent(0.25) // 使用可用内存的25%作为图片内存缓存
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(cacheDir, "image_cache")) // 应用缓存目录下的图片磁盘缓存
                        .maxSizeBytes(256L * 1024 * 1024) // 256MB磁盘缓存
                        .build()
                }
                .respectCacheHeaders(false) // 即使服务端未设置缓存头也进行缓存
                .crossfade(true)
                .allowHardware(true)
                .build()

            CompositionLocalProvider(LocalImageLoader provides imageLoader) {
                Tiktok02Theme {
                    ExperienceScreen()
                }
            }
        }
    }
}