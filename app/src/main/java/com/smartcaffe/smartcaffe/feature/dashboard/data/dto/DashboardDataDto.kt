package com.smartcaffe.smartcaffe.feature.dashboard.data.dto

import com.google.gson.annotations.SerializedName

data class DashboardDataDto(
    @SerializedName("kpi_cards")
    val kpiCards: List<KpiCardDto>? = null,

    @SerializedName("low_stock_products")
    val lowStockProducts: List<LowStockProductDto>? = null,

    @SerializedName("top_products")
    val topProducts: List<TopProductDto>? = null,

    @SerializedName("recent_transactions")
    val recentTransactions: List<RecentTransactionDto>? = null
)