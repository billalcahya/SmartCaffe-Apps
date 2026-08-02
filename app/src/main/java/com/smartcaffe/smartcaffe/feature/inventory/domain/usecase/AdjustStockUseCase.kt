package com.smartcaffe.smartcaffe.feature.inventory.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory
import com.smartcaffe.smartcaffe.feature.inventory.domain.repository.InventoryRepository
import javax.inject.Inject

class AdjustStockUseCase @Inject constructor(
    private val repository: InventoryRepository
) {
    suspend operator fun invoke(
        id: String,
        adjustment: Int,
        reason: String,
        note: String? = null
    ): ApiResult<Inventory> {
        if (reason.isBlank()) {
            return ApiResult.Error("Alasan adjustment harus diisi")
        }

        if (adjustment == 0) {
            return ApiResult.Error("Adjustment tidak boleh 0")
        }

        return repository.adjustStock(id, adjustment, reason, note)
    }
}