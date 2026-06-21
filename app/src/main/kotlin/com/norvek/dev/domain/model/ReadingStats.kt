package com.norvek.dev.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ReadingStats(
    val pagesToday: Int = 0,
    val streakDays: Int = 0,
    val avgPagesPerDay: Float = 0f,
    val weeklyPages: List<Int> = List(7) { 0 },
    val weeklyChangePercent: Int = 0,
    val lastReadDate: String = ""
)
