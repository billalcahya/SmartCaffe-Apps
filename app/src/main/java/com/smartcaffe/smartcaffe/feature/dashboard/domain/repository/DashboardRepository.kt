package com.smartcaffe.smartcaffe.feature.dashboard.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.DashboardData

interface DashboardRepository {
    suspend fun getDashboard(): ApiResult<DashboardData>
}