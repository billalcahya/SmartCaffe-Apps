package com.smartcaffe.smartcaffe.feature.transaction.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.transaction.data.dto.CreateTransactionRequestDto
import com.smartcaffe.smartcaffe.feature.transaction.data.dto.TransactionDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApiService {

    @POST("transactions")
    suspend fun createTransaction(
        @Body request: CreateTransactionRequestDto
    ): Response<BaseResponse<TransactionDto>>

    @GET("transactions")
    suspend fun getTransactions(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<BaseResponse<List<TransactionDto>>>

    @GET("transactions/{id}")
    suspend fun getTransactionById(
        @Path("id") id: String
    ): Response<BaseResponse<TransactionDto>>

    @PATCH("transactions/{id}/void")
    suspend fun voidTransaction(
        @Path("id") id: String
    ): Response<BaseResponse<Unit>>
}