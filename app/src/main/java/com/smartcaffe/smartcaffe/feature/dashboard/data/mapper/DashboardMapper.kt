package com.smartcaffe.smartcaffe.feature.dashboard.data.mapper

import com.smartcaffe.smartcaffe.feature.dashboard.data.dto.DashboardDataDto
import com.smartcaffe.smartcaffe.feature.dashboard.data.dto.KpiCardDto
import com.smartcaffe.smartcaffe.feature.dashboard.data.dto.LowStockProductDto
import com.smartcaffe.smartcaffe.feature.dashboard.data.dto.RecentTransactionDto
import com.smartcaffe.smartcaffe.feature.dashboard.data.dto.TopProductDto
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.DashboardData
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.KpiCard
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.LowStockProduct
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.RecentTransaction
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.TopProduct

fun DashboardDataDto.toDomain(): DashboardData = DashboardData(
    kpiCards = kpiCards?.map { it.toDomain() } ?: emptyList(),
    lowStockProducts = lowStockProducts?.map { it.toDomain() } ?: emptyList(),
    topProducts = topProducts?.map { it.toDomain() } ?: emptyList(),
    recentTransactions = recentTransactions?.map { it.toDomain() } ?: emptyList()
)

fun KpiCardDto.toDomain(): KpiCard = KpiCard(
    label = label ?: "",
    value = value ?: "",
    icon = icon
)

fun LowStockProductDto.toDomain(): LowStockProduct = LowStockProduct(
    id = id?.toString() ?: "",
    name = name ?: "",
    currentStock = currentStock ?: 0,
    minStock = minStock ?: 0
)

fun TopProductDto.toDomain(): TopProduct = TopProduct(
    id = id ?: 0,
    name = name ?: "",
    salesCount = salesCount ?: 0,
    price = price ?: 0.0,
    imageUrl = imageUrl
)

fun RecentTransactionDto.toDomain(): RecentTransaction = RecentTransaction(
    id = id ?: 0,
    totalAmount = totalAmount ?: 0.0,
    itemCount = itemCount ?: 0,
    createdAt = createdAt ?: ""
)