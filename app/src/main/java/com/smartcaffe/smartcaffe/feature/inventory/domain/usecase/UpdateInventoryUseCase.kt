package com.smartcaffe.smartcaffe.feature.inventory.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory
import com.smartcaffe.smartcaffe.feature.inventory.domain.repository.InventoryRepository
import javax.inject.Inject

class UpdateStockUseCase @Inject constructor(
    private val repository: InventoryRepository
) {
    suspend operator fun invoke(
        id: String,
        quantity: Int,
        note: String? = null
    ): ApiResult<Inventory> {
        if (quantity < 0) {
            return ApiResult.Error("Jumlah stok tidak boleh negatif")
        }

        return repository.updateStock(id, quantity, note)
    }
}