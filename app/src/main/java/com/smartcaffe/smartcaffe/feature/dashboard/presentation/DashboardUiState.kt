package com.smartcaffe.smartcaffe.feature.dashboard.presentation

import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.DashboardData

data class DashboardUiState(
    val isLoading: Boolean = false,
    val dashboardData: DashboardData? = null,
    val errorMessage: String? = null,
    val isRefreshing: Boolean = false
)