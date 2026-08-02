package com.smartcaffe.smartcaffe.feature.report.presentation.monthly

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smartcaffe.smartcaffe.core.navigation.Screen
import com.smartcaffe.smartcaffe.core.ui.components.EmptyScreen
import com.smartcaffe.smartcaffe.core.ui.components.ErrorScreen
import com.smartcaffe.smartcaffe.core.ui.components.LoadingScreen
import com.smartcaffe.smartcaffe.core.ui.components.SmartCafeTopBar
import com.smartcaffe.smartcaffe.core.ui.components.TrendLineChart
import com.smartcaffe.smartcaffe.core.ui.components.VerticalBarChart
import com.smartcaffe.smartcaffe.feature.report.domain.model.MonthlyReport
import com.smartcaffe.smartcaffe.feature.report.presentation.components.ChartTypeToggleHeader
import com.smartcaffe.smartcaffe.feature.report.presentation.components.ReportDateHeaderCard
import com.smartcaffe.smartcaffe.feature.report.presentation.components.ReportExportCard
import com.smartcaffe.smartcaffe.feature.report.presentation.components.ReportHeroMetricsGrid
import com.smartcaffe.smartcaffe.feature.report.presentation.components.ReportSegmentedTab
import com.smartcaffe.smartcaffe.feature.report.presentation.components.TopProductRankItem
import com.smartcaffe.smartcaffe.feature.report.presentation.components.buildMonthlyReportShareText
import com.smartcaffe.smartcaffe.feature.report.presentation.components.shareReportText

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MonthlyReportScreen(
    navController: NavController,
    viewModel: MonthlyReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { SmartCafeTopBar("Laporan Penjualan") }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            ReportSegmentedTab(
                isDailySelected = false,
                onSelectDaily = {
                    navController.navigate(Screen.ReportDaily.route) {
                        popUpTo(Screen.ReportMonthly.route) { inclusive = true }
                    }
                },
                onSelectMonthly = { }
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    uiState.isLoading && uiState.report == null -> LoadingScreen()
                    uiState.errorMessage != null && uiState.report == null -> ErrorScreen(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.loadReport() }
                    )
                    uiState.report == null -> EmptyScreen("Belum ada laporan")
                    else -> MonthlyReportContent(
                        report = uiState.report!!,
                        selectedMonth = uiState.selectedMonth,
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = viewModel::refreshReport,
                        onPreviousMonth = viewModel::goToPreviousMonth,
                        onNextMonth = viewModel::goToNextMonth
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MonthlyReportContent(
    report: MonthlyReport,
    selectedMonth: String,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val formattedMonthDisplay = rememberFormattedMonth(selectedMonth)
    var isLineChart by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 120.dp)
    ) {
        // Styled Month Navigation Header
        item {
            ReportDateHeaderCard(
                displayDate = formattedMonthDisplay,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Hero Metric Cards Grid (4 KPI Cards)
        item {
            ReportHeroMetricsGrid(metrics = report.metrics)
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Interactive Fluctuation Chart Section with Line/Bar Toggle
        item {
            ChartTypeToggleHeader(
                title = "Trend Penjualan Harian",
                isLineChart = isLineChart,
                onToggleChartType = { isLineChart = it }
            )

            if (report.chartData.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        "Belum ada data grafik penjualan pada bulan ini",
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                if (isLineChart) {
                    TrendLineChart(dataList = report.chartData)
                } else {
                    VerticalBarChart(dataList = report.chartData)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Ranked Top Selling Products List
        item {
            Text(
                text = "Produk Terlaris Bulan Ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        if (report.topProducts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        "Tidak ada produk terjual pada bulan ini",
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val totalVolume = report.topProducts.sumOf { it.quantity }
            itemsIndexed(report.topProducts) { index, product ->
                TopProductRankItem(
                    rank = index + 1,
                    product = product,
                    totalVolume = totalVolume
                )
            }
        }

        // Export / Share Footer Card
        item {
            Spacer(modifier = Modifier.height(16.dp))
            ReportExportCard(
                onShareReport = {
                    val shareText = buildMonthlyReportShareText(
                        displayMonth = formattedMonthDisplay,
                        report = report
                    )
                    shareReportText(
                        context = context,
                        title = "Bagikan Laporan Penjualan Bulanan",
                        text = shareText
                    )
                }
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun rememberFormattedMonth(rawMonth: String): String {
    return remember(rawMonth) {
        if (rawMonth.isBlank()) return@remember ""
        try {
            val monthPart = rawMonth.take(7)
            val parsed = java.time.YearMonth.parse(monthPart, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"))
            parsed.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale("id", "ID")))
        } catch (e: Exception) {
            rawMonth
        }
    }
}