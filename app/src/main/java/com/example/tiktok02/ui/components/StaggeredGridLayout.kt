package com.example.tiktok02.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
// ... existing code ...
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiktok02.model.ExperienceItem

/**
 * 瀑布流布局组件
 * 实现双列动态高度的瀑布流效果
 */
@Composable
fun StaggeredGridLayout(
    items: List<ExperienceItem>,
    onLikeClick: (ExperienceItem) -> Unit,
    modifier: Modifier = Modifier,
    columnCount: Int = 2,
    onLoadMore: () -> Unit = {},
    onViewportChanged: (Int?, Int) -> Unit = { _, _ -> }
) {
    val gridState = rememberLazyStaggeredGridState()
    
    LaunchedEffect(Unit) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index to gridState.layoutInfo.totalItemsCount }
            .collect { (lastIndex, total) ->
                onViewportChanged(lastIndex, total)
                if (lastIndex != null && lastIndex >= total - 3) {
                    onLoadMore()
                }
            }
    }
    
    LazyVerticalStaggeredGrid(
        modifier = modifier.fillMaxSize(),
        state = gridState,
        columns = StaggeredGridCells.Fixed(columnCount),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items.size) { index ->
            ExperienceCard(
                item = items[index],
                onLikeClick = onLikeClick
            )
        }
    }
}
