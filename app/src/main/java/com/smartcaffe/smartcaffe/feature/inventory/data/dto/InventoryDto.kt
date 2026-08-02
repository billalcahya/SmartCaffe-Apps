package com.smartcaffe.smartcaffe.feature.inventory.data.dto

import com.google.gson.annotations.SerializedName

data class InventoryDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("product_id") val productId: String? = null,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName(value = "quantity", alternate = ["current_stock"]) val currentStock: Int? = null,
    @SerializedName(value = "low_stock_threshold", alternate = ["min_stock"]) val minStock: Int? = null,
    @SerializedName("max_stock") val maxStock: Int? = null,
    @SerializedName("is_low_stock") val isLowStock: Boolean? = null,
    @SerializedName(value = "updated_at", alternate = ["last_updated"]) val lastUpdated: String? = null
)