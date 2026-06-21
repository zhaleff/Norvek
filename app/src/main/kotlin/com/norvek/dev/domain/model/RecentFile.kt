package com.norvek.dev.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class RecentFile(
    val uri: String,
    val name: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val currentPage: Int = 0,
    val pageCount: Int = 0
)
