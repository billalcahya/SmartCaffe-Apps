package com.smartcaffe.smartcaffe.feature.report.domain.model

data class ReportMetrics(
    val totalTransactions: Int,
    val totalRevenue: Double,
    val totalItemsSold: Int,
    val averageTransaction: Double,
    val uniqueCustomers: Int? = null
)

data class ChartData(
    val label: String,
    val revenue: Double,
    val transactions: Int
)

data class TopProduct(
    val name: String,
    val quantity: Int,
    val revenue: Double
)

data class DailyReport(
    val date: String,
    val metrics: ReportMetrics,
    val chartData: List<ChartData>,
    val topProducts: List<TopProduct>
)

data class MonthlyReport(
    val month: String,
    val metrics: ReportMetrics,
    val chartData: List<ChartData>,
    val topProducts: List<TopProduct>
)