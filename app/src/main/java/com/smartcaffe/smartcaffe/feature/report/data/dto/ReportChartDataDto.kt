package com.smartcaffe.smartcaffe.feature.report.data.dto

import com.google.gson.annotations.SerializedName

data class ReportChartDataDto(
    @SerializedName("label")
    val label: String,  // "1", "2", "3" untuk daily; "Jan", "Feb", "Mar" untuk monthly

    @SerializedName("revenue")
    val revenue: Double,

    @SerializedName("transactions")
    val transactions: Int
)

data class TopProductDto(
    @SerializedName("name")
    val name: String,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("revenue")
    val revenue: Double
)