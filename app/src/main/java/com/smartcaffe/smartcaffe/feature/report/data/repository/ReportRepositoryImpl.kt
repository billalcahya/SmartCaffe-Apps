package com.smartcaffe.smartcaffe.feature.report.data.repository

import com.google.gson.Gson
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.report.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.report.data.remote.ReportApiService
import com.smartcaffe.smartcaffe.feature.report.domain.model.DailyReport
import com.smartcaffe.smartcaffe.feature.report.domain.model.MonthlyReport
import com.smartcaffe.smartcaffe.feature.report.domain.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val reportApiService: ReportApiService
) : ReportRepository {

    override suspend fun getDailyReport(date: String?): ApiResult<DailyReport> {
        return withContext(Dispatchers.IO) {
            val dateParam = date?.takeIf { it.isNotBlank() }
            safeApiCall {
                reportApiService.getDailyReport(dateParam)
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun getMonthlyReport(month: String?): ApiResult<MonthlyReport> {
        return withContext(Dispatchers.IO) {
            val (yearVal, monthVal) = if (!month.isNullOrBlank()) {
                val parts = month.split("-")
                Pair(parts.getOrNull(0)?.toIntOrNull(), parts.getOrNull(1)?.toIntOrNull())
            } else {
                Pair(null, null)
            }
            safeApiCall {
                reportApiService.getMonthlyReport(yearVal, monthVal)
            }.mapData { it.toDomain() }
        }
    }
}

private suspend fun <T> safeApiCall(
    call: suspend () -> Response<BaseResponse<T>>
): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                ApiResult.Success(body.data)
            } else {
                ApiResult.Error(body?.message ?: "Respon tidak valid")
            }
        } else {
            ApiResult.Error(extractErrorMessage(response))
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

private fun extractErrorMessage(response: Response<*>): String {
    return try {
        val errorString = response.errorBody()?.string()
        if (!errorString.isNullOrBlank()) {
            val gson = Gson()
            val baseResp = gson.fromJson(errorString, BaseResponse::class.java)
            baseResp?.message ?: "Error ${response.code()}"
        } else {
            "Error ${response.code()}"
        }
    } catch (e: Exception) {
        "Error ${response.code()}"
    }
}

private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}