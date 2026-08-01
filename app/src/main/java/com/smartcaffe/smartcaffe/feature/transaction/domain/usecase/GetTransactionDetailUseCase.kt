package com.smartcaffe.smartcaffe.feature.transaction.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction
import com.smartcaffe.smartcaffe.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionDetailUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(id: String): ApiResult<Transaction> {
        return repository.getTransactionDetail(id)
    }
}