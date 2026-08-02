package com.smartcaffe.smartcaffe.feature.report.data.dto

import com.google.gson.annotations.SerializedName

data class DailyBreakdownDto(
    @SerializedName("date") val date: String? = null,
    @SerializedName("total_revenue") val totalRevenue: Double? = null,
    @SerializedName("total_transactions") val totalTransactions: Int? = null
)

data class MonthlyReportDto(
    @SerializedName("year") val year: Int? = null,
    @SerializedName("month") val month: Int? = null,
    @SerializedName("total_revenue") val totalRevenue: Double? = null,
    @SerializedName("total_transactions") val totalTransactions: Int? = null,
    @SerializedName("total_items_sold") val totalItemsSold: Int? = null,
    @SerializedName("daily_breakdown") val dailyBreakdown: List<DailyBreakdownDto>? = null,
    @SerializedName("top_products") val topProducts: List<ProductReportBreakdownDto>? = null
)