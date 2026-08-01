package com.smartcaffe.smartcaffe.feature.transaction.data.dto

import com.google.gson.annotations.SerializedName

data class CartItemDto(
    @SerializedName("product_id")
    val productId: Int,

    @SerializedName("product_name")
    val productName: String,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("price")
    val price: Double,

    @SerializedName("subtotal")
    val subtotal: Double
)