package com.smartcaffe.smartcaffe.feature.transaction.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CartItem
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CreateTransactionResponse
import com.smartcaffe.smartcaffe.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class CreateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(
        items: List<CartItem>,
        paymentMethod: String = "cash",
        notes: String? = null
    ): ApiResult<CreateTransactionResponse> {
        if (items.isEmpty()) {
            return ApiResult.Error("Keranjang belanja kosong")
        }
        return repository.createTransaction(items, paymentMethod.lowercase(), notes)
    }
}