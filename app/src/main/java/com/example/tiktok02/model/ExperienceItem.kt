package com.example.tiktok02.model

/**
 * 经验卡片数据模型
 */
data class ExperienceItem(
    val id: String,
    val imageUrl: String,
    val title: String,
    val userAvatar: String,
    val userName: String,
    var likeCount: Int,
    var isLiked: Boolean = false,
    val imageHeight: Int = (150..300).random() // 随机高度，用于瀑布流效果
)
