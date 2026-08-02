package com.smartcaffe.smartcaffe.feature.report.presentation.daily

import com.smartcaffe.smartcaffe.feature.report.domain.model.DailyReport

data class DailyReportUiState(
    val isLoading: Boolean = false,
    val report: DailyReport? = null,
    val errorMessage: String? = null,
    val selectedDate: String = "",
    val isRefreshing: Boolean = false
)