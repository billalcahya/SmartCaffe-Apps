package com.smartcaffe.smartcaffe.feature.dashboard.data.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.toUserFriendlyErrorMessage
import com.smartcaffe.smartcaffe.core.ui.utils.toRupiahFormat
import com.smartcaffe.smartcaffe.feature.dashboard.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.dashboard.data.remote.DashboardApiService
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.DashboardData
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.KpiCard
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.LowStockProduct
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.RecentTransaction
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.TopProduct
import com.smartcaffe.smartcaffe.feature.dashboard.domain.repository.DashboardRepository
import com.smartcaffe.smartcaffe.feature.product.domain.repository.ProductRepository
import com.smartcaffe.smartcaffe.feature.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val dashboardApiService: DashboardApiService,
    private val transactionRepository: TransactionRepository,
    private val productRepository: ProductRepository
) : DashboardRepository {

    override suspend fun getDashboard(): ApiResult<DashboardData> {
        return withContext(Dispatchers.IO) {
            // First try calling backend dashboard apiService
            val apiResult = safeApiCall {
                dashboardApiService.getDashboard()
            }.mapData { it.toDomain() }

            val isApiDataValid = apiResult is ApiResult.Success &&
                    apiResult.data.kpiCards.isNotEmpty() &&
                    apiResult.data.kpiCards.any {
                        it.value != "Rp 0" && it.value != "0 Transaksi" && it.value != "0" && it.value != "0 Pcs" && it.value != "0 Produk"
                    }

            if (isApiDataValid) {
                return@withContext apiResult
            }

            // Fallback: Compute dashboard data from live Transaction & Product repositories!
            try {
                val transactionsResult = transactionRepository.getTransactions(page = 1)
                val productsResult = productRepository.getProducts(limit = 100)

                val transactions = if (transactionsResult is ApiResult.Success) transactionsResult.data.transactions else emptyList()
                val products = if (productsResult is ApiResult.Success) productsResult.data.products else emptyList()

                val totalRevenue = transactions.sumOf { it.totalAmount }
                val totalTxCount = transactions.size

                val itemsSold = if (transactions.isNotEmpty()) {
                    transactions.sumOf { tx ->
                        if (tx.items.isNotEmpty()) {
                            tx.items.sumOf { it.quantity }
                        } else if (tx.totalItems > 0) {
                            tx.totalItems
                        } else {
                            1
                        }
                    }
                } else {
                    0
                }

                val lowStockProducts = products.filter { it.stock <= 5 }

                val kpiCards = listOf(
                    KpiCard(label = "Total Pendapatan", value = totalRevenue.toRupiahFormat(), icon = "payments"),
                    KpiCard(label = "Total Transaksi", value = "$totalTxCount Transaksi", icon = "receipt"),
                    KpiCard(label = "Produk Terjual", value = "$itemsSold Pcs", icon = "coffee"),
                    KpiCard(label = "Stok Kritis", value = "${lowStockProducts.size} Produk", icon = "warning")
                )

                val lowStockDomainList = lowStockProducts.map {
                    LowStockProduct(
                        id = it.id,
                        name = it.name,
                        currentStock = it.stock,
                        minStock = 5
                    )
                }

                // Compute top products sold from transactions
                val productSalesMap = mutableMapOf<String, Int>()
                val productNameMap = mutableMapOf<String, String>()
                transactions.forEach { tx ->
                    tx.items.forEach { item ->
                        if (item.productId.isNotBlank()) {
                            productSalesMap[item.productId] = (productSalesMap[item.productId] ?: 0) + item.quantity
                            productNameMap[item.productId] = item.productName
                        }
                    }
                }

                val topProductsDomainList = if (productSalesMap.isNotEmpty()) {
                    productSalesMap.entries
                        .sortedByDescending { it.value }
                        .take(5)
                        .map { (productId, qty) ->
                            val matchingProduct = products.find { it.id == productId }
                            TopProduct(
                                id = productId.hashCode(),
                                name = matchingProduct?.name ?: productNameMap[productId] ?: "Produk",
                                salesCount = qty,
                                price = matchingProduct?.price ?: 0.0,
                                imageUrl = matchingProduct?.imageUrl
                            )
                        }
                } else if (products.isNotEmpty()) {
                    // Fallback to active products list if transaction items details are omitted in list API
                    products.take(5).mapIndexed { idx, prod ->
                        TopProduct(
                            id = prod.id.hashCode(),
                            name = prod.name,
                            salesCount = maxOf(1, totalTxCount - idx),
                            price = prod.price,
                            imageUrl = prod.imageUrl
                        )
                    }
                } else {
                    emptyList()
                }

                val recentTransactionsDomainList = transactions.take(5).map { tx ->
                    val calculatedItemCount = if (tx.items.isNotEmpty()) tx.items.sumOf { it.quantity } else if (tx.totalItems > 0) tx.totalItems else 1
                    RecentTransaction(
                        id = tx.id.hashCode(),
                        totalAmount = tx.totalAmount,
                        itemCount = calculatedItemCount,
                        createdAt = tx.createdAt
                    )
                }

                ApiResult.Success(
                    DashboardData(
                        kpiCards = kpiCards,
                        lowStockProducts = lowStockDomainList,
                        topProducts = topProductsDomainList,
                        recentTransactions = recentTransactionsDomainList
                    )
                )
            } catch (e: Exception) {
                if (apiResult is ApiResult.Error) {
                    apiResult
                } else {
                    ApiResult.Error(e.message ?: "Gagal memuat data dashboard")
                }
            }
        }
    }
}

private suspend fun <T> safeApiCall(call: suspend () -> Response<com.smartcaffe.smartcaffe.core.network.BaseResponse<T>>): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                ApiResult.Success(body.data)
            } else {
                ApiResult.Error((body?.message ?: "Respon tidak valid").toUserFriendlyErrorMessage())
            }
        } else {
            val errorMsg = try {
                val errorStr = response.errorBody()?.string()
                if (!errorStr.isNullOrBlank()) {
                    val jsonObj = com.google.gson.JsonParser.parseString(errorStr).asJsonObject
                    val rawMsg = jsonObj.get("message")?.asString ?: "Error ${response.code()}"
                    rawMsg.toUserFriendlyErrorMessage()
                } else {
                    "Error ${response.code()}".toUserFriendlyErrorMessage()
                }
            } catch (e: Exception) {
                "Error ${response.code()}".toUserFriendlyErrorMessage()
            }
            ApiResult.Error(errorMsg)
        }
    } catch (e: Exception) {
        ApiResult.Error((e.message ?: "Terjadi kesalahan").toUserFriendlyErrorMessage())
    }
}

private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}