package com.smartcaffe.smartcaffe.feature.report.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.report.domain.model.MonthlyReport
import com.smartcaffe.smartcaffe.feature.report.domain.repository.ReportRepository
import javax.inject.Inject

class GetMonthlyReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(month: String? = null): ApiResult<MonthlyReport> {
        return repository.getMonthlyReport(month)
    }
}