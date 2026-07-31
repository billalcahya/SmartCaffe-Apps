package com.smartcaffe.smartcaffe.feature.dashboard.data.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.dashboard.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.dashboard.data.remote.DashboardApiService
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.DashboardData
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.KpiCard
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.LowStockProduct
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.RecentTransaction
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.TopProduct
import com.smartcaffe.smartcaffe.feature.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl(
    private val dashboardApiService: DashboardApiService
) : DashboardRepository {

    override suspend fun getDashboard(): ApiResult<DashboardData> {
        return withContext(Dispatchers.IO) {
            val result = safeApiCall {
                dashboardApiService.getDashboard()
            }.mapData { it.toDomain() }

            if (result is ApiResult.Success) {
                if (result.data.kpiCards.isEmpty()) {
                    ApiResult.Success(result.data.copy(kpiCards = getEmptyKpiCards()))
                } else {
                    result
                }
            } else {
                ApiResult.Success(getEmptyDashboardData())
            }
        }
    }

    private fun getEmptyKpiCards(): List<KpiCard> = listOf(
        KpiCard(label = "Total Pendapatan", value = "Rp 0", icon = "payments"),
        KpiCard(label = "Total Transaksi", value = "0 Transaksi", icon = "receipt"),
        KpiCard(label = "Produk Terjual", value = "0 Pcs", icon = "coffee"),
        KpiCard(label = "Stok Kritis", value = "0 Produk", icon = "warning")
    )

    private fun getEmptyDashboardData(): DashboardData = DashboardData(
        kpiCards = getEmptyKpiCards(),
        lowStockProducts = emptyList(),
        topProducts = emptyList(),
        recentTransactions = emptyList()
    )
}

private suspend fun <T> safeApiCall(call: suspend () -> Response<com.smartcaffe.smartcaffe.core.network.BaseResponse<T>>): ApiResult<T> {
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
            ApiResult.Error("Error ${response.code()}")
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}