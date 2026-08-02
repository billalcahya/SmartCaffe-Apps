package com.smartcaffe.smartcaffe.feature.transaction.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CartItem
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CreateTransactionResponse
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.TransactionListResult

interface TransactionRepository {
    suspend fun getTransactions(page: Int = 1): ApiResult<TransactionListResult>

    suspend fun getTransactionDetail(id: String): ApiResult<Transaction>

    suspend fun createTransaction(
        items: List<CartItem>,
        paymentMethod: String = "cash",
        notes: String? = null
    ): ApiResult<CreateTransactionResponse>

    suspend fun voidTransaction(id: String): ApiResult<Unit>
}