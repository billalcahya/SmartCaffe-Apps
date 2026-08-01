package com.smartcaffe.smartcaffe.feature.transaction.data.dto

import com.google.gson.annotations.SerializedName

data class CreateTransactionResponseDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("transaction_number")
    val transactionNumber: String,

    @SerializedName("total_amount")
    val totalAmount: Double,

    @SerializedName("items_count")
    val itemsCount: Int,

    @SerializedName("created_at")
    val createdAt: String
)