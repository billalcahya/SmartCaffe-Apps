package com.smartcaffe.smartcaffe.feature.dashboard.domain.model

data class TopProduct(
    val id: Int,
    val name: String,
    val salesCount: Int,
    val price: Double = 0.0,
    val imageUrl: String? = null
)