package com.smartcaffe.smartcaffe.feature.report.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.report.domain.model.DailyReport
import com.smartcaffe.smartcaffe.feature.report.domain.model.MonthlyReport

interface ReportRepository {
    suspend fun getDailyReport(date: String? = null): ApiResult<DailyReport>
    suspend fun getMonthlyReport(month: String? = null): ApiResult<MonthlyReport>
}