package com.smartcaffe.smartcaffe.feature.report.data.dto

import com.google.gson.annotations.SerializedName

data class ReportMetricsDto(
    @SerializedName("total_transactions")
    val totalTransactions: Int,

    @SerializedName("total_revenue")
    val totalRevenue: Double,

    @SerializedName("total_items_sold")
    val totalItemsSold: Int,

    @SerializedName("average_transaction")
    val averageTransaction: Double,

    @SerializedName("unique_customers")
    val uniqueCustomers: Int?
)