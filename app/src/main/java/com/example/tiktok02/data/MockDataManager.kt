package com.example.tiktok02.data

import com.example.tiktok02.model.ExperienceItem
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Mock 数据管理类
 * 提供模拟数据和数据刷新功能
 */
object MockDataManager {
    
    // 网络图片资源（使用 Picsum 作为示例）
    private val imageUrls = listOf(
        "https://picsum.photos/400/600?random=1",
        "https://picsum.photos/400/700?random=2",
        "https://picsum.photos/400/550?random=3",
        "https://picsum.photos/400/650?random=4",
        "https://picsum.photos/400/500?random=5",
        "https://picsum.photos/400/750?random=6",
        "https://picsum.photos/400/580?random=7",
        "https://picsum.photos/400/620?random=8",
        "https://picsum.photos/400/680?random=9",
        "https://picsum.photos/400/560?random=10"
    )
    
    private val userAvatars = listOf(
        "https://picsum.photos/seed/avatar1/100/100",
        "https://picsum.photos/seed/avatar2/100/100",
        "https://picsum.photos/seed/avatar3/100/100",
        "https://picsum.photos/seed/avatar4/100/100",
        "https://picsum.photos/seed/avatar5/100/100"
    )
    
    private val userNames = listOf(
        "小明同学", "摄影爱好者", "旅行日记", "美食探店", "设计师小李",
        "健身达人", "读书笔记", "科技前沿", "艺术家", "音乐人"
    )
    
    private val titles = listOf(
        "分享一个超实用的生活小技巧",
        "今天拍到的绝美风景",
        "这个方法让我效率提升了3倍",
        "推荐给大家的私藏好物",
        "学会这招，轻松搞定难题",
        "记录美好的一天",
        "不容错过的精彩瞬间",
        "超详细教程来了",
        "分享我的心得体会",
        "这个发现太惊喜了"
    )
    
    private var currentId = 0
    private var imageUrlSeed = System.currentTimeMillis()
    
    /**
     * 生成初始数据
     */
    fun generateInitialData(count: Int = 20): List<ExperienceItem> {
        return List(count) { index ->
            createExperienceItem(index)
        }
    }
    
    /**
     * 模拟下拉刷新，获取最新数据
     */
    suspend fun refreshData(count: Int = 10): List<ExperienceItem> {
        delay(1000) // 模拟网络延迟
        currentId = 0 // 重置ID
        imageUrlSeed = System.currentTimeMillis() // 更新图片种子，确保刷新后获取新图片
        return List(count) { index ->
            createExperienceItem(index)
        }
    }
    
    /**
     * 模拟上拉加载更多数据
     */
    suspend fun loadMoreData(count: Int = 10): List<ExperienceItem> {
        delay(1000) // 模拟网络延迟
        val startId = currentId
        return List(count) { index ->
            createExperienceItem(startId + index)
        }
    }
    
    /**
     * 创建单个经验项
     */
    private fun createExperienceItem(index: Int): ExperienceItem {
        val id = currentId++
        val randomSeed = imageUrlSeed + id
        return ExperienceItem(
            id = "exp_$id",
            imageUrl = "https://picsum.photos/400/${(500..750).random()}?random=$randomSeed",
            title = titles[index % titles.size],
            userAvatar = "https://picsum.photos/seed/avatar${(randomSeed % 100)}/100/100",
            userName = userNames[index % userNames.size],
            likeCount = (100..9999).random(),
            isLiked = false,
            imageHeight = (180..320).random()
        )
    }
}
