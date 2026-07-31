package com.smartcaffe.smartcaffe.feature.report.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.report.data.dto.DailyReportDto
import com.smartcaffe.smartcaffe.feature.report.data.dto.MonthlyReportDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ReportApiService {

    @GET("reports/daily")
    suspend fun getDailyReport(
        @Query("date") date: String
    ): Response<BaseResponse<DailyReportDto>>

    @GET("reports/monthly")
    suspend fun getMonthlyReport(
        @Query("year") year: Int,
        @Query("month") month: Int
    ): Response<BaseResponse<MonthlyReportDto>>
}