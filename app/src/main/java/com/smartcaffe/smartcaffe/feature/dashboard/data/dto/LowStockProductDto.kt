package com.smartcaffe.smartcaffe.feature.dashboard.data.dto

import com.google.gson.annotations.SerializedName

data class LowStockProductDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("current_stock")
    val currentStock: Int? = null,

    @SerializedName("min_stock")
    val minStock: Int? = null
)