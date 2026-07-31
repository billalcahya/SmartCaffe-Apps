package com.smartcaffe.smartcaffe.feature.inventory.data.dto

import com.google.gson.annotations.SerializedName

data class InventoryDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("product_id") val productId: String? = null,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("current_stock") val currentStock: Int? = null,
    @SerializedName("min_stock") val minStock: Int? = null
)

data class AdjustStockRequestDto(
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("operation") val operation: String  // "add" or "set"
)