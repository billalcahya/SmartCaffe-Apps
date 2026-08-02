package com.smartcaffe.smartcaffe.feature.inventory.domain.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.InventoryListResult

interface InventoryRepository {
    suspend fun getInventories(
        search: String? = null,
        status: String? = null,
        page: Int = 1
    ): ApiResult<InventoryListResult>

    suspend fun getInventoryById(id: String): ApiResult<Inventory>

    suspend fun updateStock(
        id: String,
        quantity: Int,
        note: String? = null
    ): ApiResult<Inventory>

    suspend fun adjustStock(
        id: String,
        adjustment: Int,
        reason: String,
        note: String? = null
    ): ApiResult<Inventory>

    // Raw Materials
    suspend fun getRawMaterials(search: String? = null): ApiResult<List<com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial>>
    suspend fun createRawMaterial(name: String, unit: String, quantity: Double, minStock: Double): ApiResult<com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial>
    suspend fun updateRawMaterial(id: String, name: String?, unit: String?, quantity: Double?, minStock: Double?): ApiResult<com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial>
    suspend fun deleteRawMaterial(id: String): ApiResult<Unit>
    suspend fun adjustRawMaterialStock(id: String, adjustment: Int, reason: String, note: String? = null): ApiResult<com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial>
}