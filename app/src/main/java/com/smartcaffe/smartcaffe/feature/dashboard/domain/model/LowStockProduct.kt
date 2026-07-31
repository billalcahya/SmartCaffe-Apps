package com.smartcaffe.smartcaffe.feature.dashboard.domain.model

data class LowStockProduct(
    val id: Int,
    val name: String,
    val currentStock: Int,
    val minStock: Int
)