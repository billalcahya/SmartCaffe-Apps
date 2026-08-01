package com.smartcaffe.smartcaffe.feature.dashboard.data.dto

import com.google.gson.annotations.SerializedName

data class TopProductDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("sales_count")
    val salesCount: Int? = null,

    @SerializedName("price")
    val price: Double? = null,

    @SerializedName("image_url")
    val imageUrl: String? = null
)