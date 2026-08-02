package com.smartcaffe.smartcaffe.feature.inventory.domain.usecase

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.InventoryListResult
import com.smartcaffe.smartcaffe.feature.inventory.domain.repository.InventoryRepository
import javax.inject.Inject

class GetInventoriesUseCase @Inject constructor(
    private val repository: InventoryRepository
) {
    suspend operator fun invoke(
        search: String? = null,
        status: String? = null,
        page: Int = 1
    ): ApiResult<InventoryListResult> {
        return repository.getInventories(search, status, page)
    }
}