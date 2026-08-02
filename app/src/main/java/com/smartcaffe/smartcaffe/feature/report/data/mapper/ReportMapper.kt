package com.smartcaffe.smartcaffe.feature.report.data.mapper

import com.smartcaffe.smartcaffe.feature.report.data.dto.DailyReportDto
import com.smartcaffe.smartcaffe.feature.report.data.dto.MonthlyReportDto
import com.smartcaffe.smartcaffe.feature.report.data.dto.ReportChartDataDto
import com.smartcaffe.smartcaffe.feature.report.data.dto.ReportMetricsDto
import com.smartcaffe.smartcaffe.feature.report.domain.model.ChartData
import com.smartcaffe.smartcaffe.feature.report.domain.model.DailyReport
import com.smartcaffe.smartcaffe.feature.report.domain.model.MonthlyReport
import com.smartcaffe.smartcaffe.feature.report.domain.model.ReportMetrics
import com.smartcaffe.smartcaffe.feature.report.domain.model.TopProduct

fun DailyReportDto.toDomain(): DailyReport {
    val revenue = totalRevenue ?: 0.0
    val transactions = totalTransactions ?: 0
    val items = effectiveItemsSold ?: 0
    val avg = if (transactions > 0) revenue / transactions else 0.0

    val topProductList = effectiveProducts.map {
        TopProduct(
            name = it.productName ?: "Unknown",
            quantity = it.quantitySold ?: 0,
            revenue = it.totalRevenue ?: 0.0
        )
    }

    val chartList = effectiveProducts.map {
        ChartData(
            label = it.productName ?: "",
            revenue = it.totalRevenue ?: 0.0,
            transactions = it.quantitySold ?: 0
        )
    }

    return DailyReport(
        date = date ?: "",
        metrics = ReportMetrics(
            totalTransactions = transactions,
            totalRevenue = revenue,
            totalItemsSold = items,
            averageTransaction = avg,
            uniqueCustomers = null
        ),
        chartData = chartList,
        topProducts = topProductList
    )
}

fun MonthlyReportDto.toDomain(): MonthlyReport {
    val revenue = totalRevenue ?: 0.0
    val transactions = totalTransactions ?: 0
    val topProductList = topProducts?.map {
        TopProduct(
            name = it.productName ?: "Unknown",
            quantity = it.quantitySold ?: 0,
            revenue = it.totalRevenue ?: 0.0
        )
    } ?: emptyList()

    val items = totalItemsSold ?: topProductList.sumOf { it.quantity }
    val avg = if (transactions > 0) revenue / transactions else 0.0

    val chartList = dailyBreakdown?.map {
        ChartData(
            label = it.date ?: "",
            revenue = it.totalRevenue ?: 0.0,
            transactions = it.totalTransactions ?: 0
        )
    } ?: emptyList()

    val formattedMonth = if (year != null && month != null) {
        "$year-${month.toString().padStart(2, '0')}"
    } else {
        ""
    }

    return MonthlyReport(
        month = formattedMonth,
        metrics = ReportMetrics(
            totalTransactions = transactions,
            totalRevenue = revenue,
            totalItemsSold = items,
            averageTransaction = avg,
            uniqueCustomers = null
        ),
        chartData = chartList,
        topProducts = topProductList
    )
}

fun ReportMetricsDto.toDomain(): ReportMetrics = ReportMetrics(
    totalTransactions = totalTransactions,
    totalRevenue = totalRevenue,
    totalItemsSold = totalItemsSold,
    averageTransaction = averageTransaction,
    uniqueCustomers = uniqueCustomers
)

fun ReportChartDataDto.toDomain(): ChartData = ChartData(
    label = label,
    revenue = revenue,
    transactions = transactions
)