package com.smartcaffe.smartcaffe.feature.dashboard.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.DashboardData
import com.smartcaffe.smartcaffe.feature.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

class GetDashboardUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository
) {
    suspend operator fun invoke(): ApiResult<DashboardData> {
        return dashboardRepository.getDashboard()
    }
}