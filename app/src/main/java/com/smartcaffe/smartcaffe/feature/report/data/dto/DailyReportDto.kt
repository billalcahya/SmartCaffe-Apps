package com.smartcaffe.smartcaffe.feature.report.data.dto

import com.google.gson.annotations.SerializedName

data class ProductReportBreakdownDto(
    @SerializedName("product_id") val productId: String? = null,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("quantity_sold") val quantitySold: Int? = null,
    @SerializedName("total_revenue") val totalRevenue: Double? = null
)

data class DailyReportDto(
    @SerializedName("date") val date: String? = null,
    @SerializedName("total_revenue") val totalRevenue: Double? = null,
    @SerializedName("total_transactions") val totalTransactions: Int? = null,
    @SerializedName("items_sold") val itemsSold: Int? = null,
    @SerializedName("products_breakdown") val productsBreakdown: List<ProductReportBreakdownDto>? = null
)