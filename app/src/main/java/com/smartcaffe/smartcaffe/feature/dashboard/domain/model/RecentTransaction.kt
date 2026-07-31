package com.smartcaffe.smartcaffe.feature.dashboard.domain.model

data class RecentTransaction(
    val id: Int,
    val totalAmount: Double,
    val itemCount: Int,
    val createdAt: String
)