package com.example.tiktok02.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.Coil
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.example.tiktok02.data.MockDataManager
import com.example.tiktok02.model.ExperienceItem
import com.example.tiktok02.ui.components.StaggeredGridLayout
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ExperienceScreen(modifier: Modifier = Modifier) {
    var items by remember { mutableStateOf(MockDataManager.generateInitialData()) }
    var isRefreshing by remember { mutableStateOf(false) }
    var prefetchItems by remember { mutableStateOf<List<ExperienceItem>>(emptyList()) }
    var isPrefetching by remember { mutableStateOf(false) }
    val prefetchedUrls = remember { mutableSetOf<String>() }
    val context = LocalContext.current
    val imageLoader = Coil.imageLoader(context)
    val coroutineScope = rememberCoroutineScope()
    var isLoadingMore by remember { mutableStateOf(false) }
    var columnCount by remember { mutableStateOf(2) }
    
    // 下拉刷新处理
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            coroutineScope.launch {
                isRefreshing = true
                try {
                    val newItems = MockDataManager.refreshData()
                    items = newItems
                    // 刷新后清空预取缓存
                    prefetchItems = emptyList()
                    prefetchedUrls.clear()
                } finally {
                    isRefreshing = false
                }
            }
        }
    )
    
    // 预加载数据与图片
    fun prefetchNextBatch() {
        if (isPrefetching || prefetchItems.isNotEmpty()) return
        coroutineScope.launch {
            isPrefetching = true
            try {
                val next = MockDataManager.loadMoreData()
                prefetchItems = next
                // 预加载图片（主图与头像）
                next.forEach { item ->
                    listOf(item.imageUrl, item.userAvatar).forEach { url ->
                        if (prefetchedUrls.add(url)) {
                            imageLoader.enqueue(
                                ImageRequest.Builder(context)
                                    .data(url)
                                    .build()
                            )
                        }
                    }
                }
            } finally {
                isPrefetching = false
            }
        }
    }

    // 加载更多处理（优先使用已预取的数据）
    val handleLoadMore = {
        if (!isLoadingMore && !isRefreshing) {
            coroutineScope.launch {
                isLoadingMore = true
                try {
                    if (prefetchItems.isNotEmpty()) {
                        items = items + prefetchItems
                        prefetchItems = emptyList()
                        // 追加后继续预取下一批
                        prefetchNextBatch()
                    } else {
                        val moreItems = MockDataManager.loadMoreData()
                        items = items + moreItems
                    }
                } finally {
                    isLoadingMore = false
                }
            }
        }
    }
    
    // 点赞处理
    val handleLikeClick: (ExperienceItem) -> Unit = { item ->
        items = items.map {
            if (it.id == item.id) {
                it.copy(
                    isLiked = !it.isLiked,
                    likeCount = if (it.isLiked) it.likeCount - 1 else it.likeCount + 1
                )
            } else {
                it
            }
        }
    }

    // 视口变化时的侦察与图片预载（对已存在列表中下一屏内容）
    val handleViewportChanged: (Int?, Int) -> Unit = { lastIndex, total ->
        if (lastIndex != null) {
            // 快到临界点时预取下一批数据（只拿不渲染）
            if (lastIndex >= total - 8) {
                prefetchNextBatch()
            }
            // 对列表中即将出现的下一些条目进行图片预载
            val start = lastIndex + 1
            val end = minOf(lastIndex + 6, items.lastIndex)
            for (i in start..end) {
                val it = items[i]
                listOf(it.imageUrl, it.userAvatar).forEach { url ->
                    if (prefetchedUrls.add(url)) {
                        imageLoader.enqueue(
                            ImageRequest.Builder(context)
                                .data(url)
                                .build()
                        )
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            // 顶部导航栏
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 4.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(48.dp))
                    
                    Text(
                        text = "经验",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    // 布局切换按钮
                    IconButton(
                        onClick = {
                            columnCount = if (columnCount == 2) 1 else 2
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (columnCount == 2) Icons.Filled.ViewAgenda else Icons.Filled.ViewModule,
                            contentDescription = if (columnCount == 2) "切换到单列" else "切换到双列",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        containerColor = Color(0xFFF5F5F5)
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullRefresh(pullRefreshState)
        ) {
            // 瀑布流内容
            StaggeredGridLayout(
                items = items,
                onLikeClick = handleLikeClick,
                columnCount = columnCount,
                onLoadMore = handleLoadMore,
                onViewportChanged = handleViewportChanged
            )
            
            // 下拉刷新指示器
            PullRefreshIndicator(
                refreshing = isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                backgroundColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary
            )
            
            // 加载更多指示器
            if (isLoadingMore) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
