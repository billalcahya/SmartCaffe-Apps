package com.smartcaffe.smartcaffe.feature.report.presentation.monthly

import com.smartcaffe.smartcaffe.feature.report.domain.model.MonthlyReport

data class MonthlyReportUiState(
    val isLoading: Boolean = false,
    val report: MonthlyReport? = null,
    val errorMessage: String? = null,
    val selectedMonth: String = "",
    val isRefreshing: Boolean = false
)