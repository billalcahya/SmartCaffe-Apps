package com.smartcaffe.smartcaffe.feature.inventory.data.dto

import com.google.gson.annotations.SerializedName

data class RawMaterialDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName(value = "quantity", alternate = ["current_stock", "stock"]) val quantity: Double? = null,
    @SerializedName(value = "low_stock_threshold", alternate = ["min_stock"]) val minStock: Double? = null,
    @SerializedName("is_low_stock") val isLowStock: Boolean? = null,
    @SerializedName(value = "updated_at", alternate = ["last_updated"]) val updatedAt: String? = null
)

data class CreateRawMaterialRequestDto(
    @SerializedName("name") val name: String,
    @SerializedName("unit") val unit: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("low_stock_threshold") val lowStockThreshold: Double
)

data class UpdateRawMaterialRequestDto(
    @SerializedName("name") val name: String?,
    @SerializedName("unit") val unit: String?,
    @SerializedName("quantity") val quantity: Double?,
    @SerializedName("low_stock_threshold") val lowStockThreshold: Double?
)
