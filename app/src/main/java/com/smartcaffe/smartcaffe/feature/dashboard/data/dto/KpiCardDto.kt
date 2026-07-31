package com.smartcaffe.smartcaffe.feature.dashboard.data.dto

import com.google.gson.annotations.SerializedName

data class KpiCardDto(
    @SerializedName("label")
    val label: String? = null,

    @SerializedName("value")
    val value: String? = null,

    @SerializedName("icon")
    val icon: String? = null
)