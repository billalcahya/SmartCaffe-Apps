package com.smartcaffe.smartcaffe.feature.dashboard.data.dto

import com.google.gson.annotations.SerializedName

data class RecentTransactionDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("total_amount")
    val totalAmount: Double? = null,

    @SerializedName("item_count")
    val itemCount: Int? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)