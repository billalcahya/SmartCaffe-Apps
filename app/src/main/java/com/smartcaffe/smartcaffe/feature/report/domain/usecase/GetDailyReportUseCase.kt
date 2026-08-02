package com.smartcaffe.smartcaffe.feature.report.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.report.domain.model.DailyReport
import com.smartcaffe.smartcaffe.feature.report.domain.repository.ReportRepository
import javax.inject.Inject

class GetDailyReportUseCase @Inject constructor(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(date: String? = null): ApiResult<DailyReport> {
        return repository.getDailyReport(date)
    }
}