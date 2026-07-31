package com.smartcaffe.smartcaffe.feature.dashboard.domain.model

data class TopProduct(
    val id: Int,
    val name: String,
    val salesCount: Int,
    val imageUrl: String?
)