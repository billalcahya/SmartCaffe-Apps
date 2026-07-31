package com.smartcaffe.smartcaffe.feature.transaction.data.dto

import com.google.gson.annotations.SerializedName

data class TransactionDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("total_amount") val totalAmount: Double? = null,
    @SerializedName("payment_method") val paymentMethod: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("items") val items: List<TransactionItemDto>? = null,
    @SerializedName("created_at") val createdAt: String? = null
)