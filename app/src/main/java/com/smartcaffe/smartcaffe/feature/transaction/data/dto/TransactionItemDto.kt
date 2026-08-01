package com.smartcaffe.smartcaffe.feature.transaction.data.dto

import com.google.gson.annotations.SerializedName

data class TransactionItemDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("product_id") val productId: String? = null,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("quantity") val quantity: Int? = null,
    @SerializedName("qty") val qty: Int? = null,
    @SerializedName("subtotal") val subtotal: Double? = null
)