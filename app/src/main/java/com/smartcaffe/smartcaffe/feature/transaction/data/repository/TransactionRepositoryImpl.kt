package com.smartcaffe.smartcaffe.feature.transaction.data.repository

import com.google.gson.JsonParser
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.transaction.data.dto.CreateTransactionRequestDto
import com.smartcaffe.smartcaffe.feature.transaction.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.transaction.data.mapper.toRequestDto
import com.smartcaffe.smartcaffe.feature.transaction.data.remote.TransactionApiService
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CartItem
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CreateTransactionResponse
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.PaginationMeta
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.TransactionListResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionApiService: TransactionApiService
) : TransactionRepository {

    override suspend fun getTransactions(page: Int): ApiResult<TransactionListResult> {
        return withContext(Dispatchers.IO) {
            try {
                val response = transactionApiService.getTransactions(page = page)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        val transactions = body.data.map { it.toDomain() }
                        val metaDto = body.meta
                        val meta = PaginationMeta(
                            total = metaDto?.total ?: transactions.size,
                            perPage = metaDto?.limit ?: 10,
                            page = metaDto?.page ?: page,
                            totalPages = metaDto?.totalPages ?: 1
                        )
                        ApiResult.Success(TransactionListResult(transactions, meta))
                    } else {
                        ApiResult.Error(body?.message ?: "Respon tidak valid")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun getTransactionDetail(id: String): ApiResult<Transaction> {
        return withContext(Dispatchers.IO) {
            try {
                val response = transactionApiService.getTransactionById(id)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        ApiResult.Success(body.data.toDomain())
                    } else {
                        ApiResult.Error(body?.message ?: "Respon tidak valid")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}", response.code())
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun createTransaction(
        items: List<CartItem>,
        paymentMethod: String,
        notes: String?
    ): ApiResult<CreateTransactionResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = CreateTransactionRequestDto(
                    paymentMethod = paymentMethod.lowercase(),
                    items = items.map { it.toRequestDto() },
                    notes = notes
                )
                val response = transactionApiService.createTransaction(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        val dto = body.data
                        ApiResult.Success(
                            CreateTransactionResponse(
                                id = dto.id ?: "",
                                transactionNumber = dto.id ?: "",
                                totalAmount = dto.totalAmount ?: 0.0,
                                itemsCount = dto.items?.sumOf { it.quantity ?: 0 } ?: items.sumOf { it.quantity },
                                createdAt = dto.createdAt ?: ""
                            )
                        )
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal membuat transaksi")
                    }
                } else {
                    val errorMsg = try {
                        val errorStr = response.errorBody()?.string()
                        if (!errorStr.isNullOrBlank()) {
                            val jsonObj = JsonParser.parseString(errorStr).asJsonObject
                            val msg = jsonObj.get("message")?.asString
                            val errorsArr = jsonObj.getAsJsonArray("errors")
                            if (errorsArr != null && errorsArr.size() > 0) {
                                val firstErr = errorsArr.get(0).asJsonObject.get("message")?.asString
                                firstErr ?: msg ?: "Error ${response.code()}"
                            } else {
                                msg ?: "Error ${response.code()}"
                            }
                        } else {
                            "Error ${response.code()}"
                        }
                    } catch (e: Exception) {
                        "Error ${response.code()}"
                    }
                    ApiResult.Error(errorMsg, response.code())
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun voidTransaction(id: String): ApiResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = transactionApiService.voidTransaction(id)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true) {
                        ApiResult.Success(Unit)
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal membatalkan transaksi")
                    }
                } else {
                    val errorMsg = try {
                        val errorStr = response.errorBody()?.string()
                        if (!errorStr.isNullOrBlank()) {
                            val jsonObj = JsonParser.parseString(errorStr).asJsonObject
                            jsonObj.get("message")?.asString ?: "Error ${response.code()}"
                        } else {
                            "Error ${response.code()}"
                        }
                    } catch (e: Exception) {
                        "Error ${response.code()}"
                    }
                    ApiResult.Error(errorMsg, response.code())
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }
}