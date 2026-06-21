package com.norvek.dev.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Annotation(
    val id: String,
    val fileUri: String,
    val fileName: String,
    val quote: String,
    val page: Int,
    val colorHex: String = "PRIMARY",
    val timestamp: Long = System.currentTimeMillis()
)
