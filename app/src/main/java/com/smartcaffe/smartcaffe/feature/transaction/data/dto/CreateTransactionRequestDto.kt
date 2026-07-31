package com.smartcaffe.smartcaffe.feature.transaction.data.dto

import com.google.gson.annotations.SerializedName

data class TransactionItemRequestDto(
    @SerializedName("product_id") val productId: String,
    @SerializedName("quantity") val quantity: Int
)

data class CreateTransactionRequestDto(
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("items") val items: List<TransactionItemRequestDto>,
    @SerializedName("notes") val notes: String? = null
)