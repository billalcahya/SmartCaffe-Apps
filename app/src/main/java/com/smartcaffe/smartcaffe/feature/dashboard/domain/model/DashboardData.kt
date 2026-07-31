package com.smartcaffe.smartcaffe.feature.dashboard.domain.model

data class DashboardData(
    val kpiCards: List<KpiCard>,
    val lowStockProducts: List<LowStockProduct>,
    val topProducts: List<TopProduct>,
    val recentTransactions: List<RecentTransaction>
)