# tiktok-knockoffs
An imitation of the tiktok experience interface

# 经验分享 - 瀑布流体验应用
一个基于 Jetpack Compose 开发的现代化 Android 应用，展示高性能的瀑布流布局和优秀的用户体验。

## 📱 应用特色

- **智能瀑布流**：双列/单列动态切换，真正的错落布局
- **流畅交互**：下拉刷新、无限滚动、即时点赞反馈
- **智能预加载**：数据与图片双重预加载，滑动无卡顿
- **高性能图片**：内存+磁盘二级缓存，快速加载与显示

## 🏗 项目结构

```
app/src/main/java/com/example/tiktok02/
├── model/
│   └── ExperienceItem.kt          # 数据模型
├── data/
│   └── MockDataManager.kt         # 数据管理层
├── ui/
│   ├── components/
│   │   ├── ExperienceCard.kt      # 经验卡片组件
│   │   └── StaggeredGridLayout.kt # 瀑布流布局组件
│   ├── screen/
│   │   └── ExperienceScreen.kt    # 主界面屏幕
│   └── theme/
│       └── Theme.kt               # 主题配置
└── MainActivity.kt                # 应用入口
```

## 🔧 核心实现

### 1. 智能瀑布流布局

解决布局跳动问题，基于图片真实尺寸动态计算高度：

```kotlin
// ExperienceCard.kt
var aspectRatio by remember { mutableStateOf(0.75f) }
SubcomposeAsyncImage(
    modifier = Modifier.aspectRatio(aspectRatio),
    success = { 
        val size = it.painter.intrinsicSize
        if (size.width > 0 && size.height > 0) {
            aspectRatio = size.width / size.height
        }
    }
)
```

### 2. 预加载系统

实现流畅的无限滚动体验：

```kotlin
// ExperienceScreen.kt
fun prefetchNextBatch() {
    coroutineScope.launch {
        val next = MockDataManager.loadMoreData()
        prefetchItems = next
        // 预加载图片
        next.forEach { item ->
            imageLoader.enqueue(
                ImageRequest.Builder(context).data(item.imageUrl).build()
            )
        }
    }
}
```

### 3. 图片缓存配置

全局统一的图片缓存策略：

```kotlin
// MainActivity.kt
val imageLoader = ImageLoader.Builder(this)
    .memoryCache {
        MemoryCache.Builder(this)
            .maxSizePercent(0.25)
            .build()
    }
    .diskCache {
        DiskCache.Builder()
            .directory(File(cacheDir, "image_cache"))
            .maxSizeBytes(256L * 1024 * 1024)
            .build()
    }
    .respectCacheHeaders(false)
    .build()
```

## 🛠 快速开始

### 环境要求
- Android Studio Flamingo 及以上
- JDK 11
- Android SDK 33

### 构建步骤
1. 克隆项目到本地
2. 使用 Android Studio 打开
3. 等待 Gradle 同步完成
4. 连接设备或启动模拟器
5. 点击运行按钮构建安装

### 主要依赖
```kotlin
// UI框架
implementation(platform(libs.androidx.compose.bom))
implementation(libs.androidx.compose.ui)
implementation(libs.androidx.compose.material3)

// 图片加载
implementation("io.coil-kt:coil-compose:2.5.0")

// 扩展图标
implementation("androidx.compose.material:material-icons-extended:1.5.4")
```

## 📝 使用说明

1. **浏览内容**：上下滑动查看瀑布流内容
2. **刷新数据**：下拉列表刷新最新内容
3. **点赞互动**：点击心形图标点赞/取消
4. **切换布局**：点击顶部按钮切换单列/双列模式
5. **加载更多**：滚动到底部自动加载更多内容

## 🎯 功能特性

- ✅ 真正的瀑布流布局
- ✅ 下拉刷新与无限滚动
- ✅ 即时点赞交互
- ✅ 动态布局切换
- ✅ 智能图片缓存
- ✅ 数据图片预加载
- ✅ 流畅的滑动体验

**开发者**: [Alsi2000]  
**版本**: 1.0
