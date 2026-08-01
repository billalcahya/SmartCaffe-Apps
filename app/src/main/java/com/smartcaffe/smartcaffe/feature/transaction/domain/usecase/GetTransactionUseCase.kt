package com.smartcaffe.smartcaffe.feature.transaction.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.TransactionListResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(page: Int = 1): ApiResult<TransactionListResult> {
        return repository.getTransactions(page)
    }
}