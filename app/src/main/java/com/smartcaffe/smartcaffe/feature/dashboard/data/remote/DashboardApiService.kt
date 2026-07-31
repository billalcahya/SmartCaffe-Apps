package com.smartcaffe.smartcaffe.feature.dashboard.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.dashboard.data.dto.DashboardDataDto
import retrofit2.Response
import retrofit2.http.GET

interface DashboardApiService {

    @GET("dashboard")
    suspend fun getDashboard(): Response<BaseResponse<DashboardDataDto>>
}
