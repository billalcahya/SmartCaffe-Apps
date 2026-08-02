package com.smartcaffe.smartcaffe.feature.inventory.data.repository

import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.AdjustStockRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.CreateRawMaterialRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.UpdateRawMaterialRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.UpdateStockRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.inventory.data.remote.InventoryApiService
import com.smartcaffe.smartcaffe.feature.inventory.data.remote.PaginationMetaDto
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.InventoryListResult
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.PaginationMeta
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.toDomain
import com.smartcaffe.smartcaffe.feature.inventory.domain.repository.InventoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryRepositoryImpl @Inject constructor(
    private val inventoryApiService: InventoryApiService
) : InventoryRepository {

    override suspend fun getInventories(
        search: String?,
        status: String?,
        page: Int
    ): ApiResult<InventoryListResult> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                inventoryApiService.getInventories(
                    search = search,
                    status = status,
                    page = page
                )
            }.mapData { dtoList ->
                InventoryListResult(
                    inventories = dtoList.map { it.toDomain() },
                    meta = PaginationMeta(
                        total = dtoList.size,
                        perPage = 20,
                        page = page,
                        totalPages = 1
                    )
                )
            }
        }
    }

    override suspend fun getInventoryById(id: String): ApiResult<Inventory> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                inventoryApiService.getInventoryById(id)
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun updateStock(
        id: String,
        quantity: Int,
        note: String?
    ): ApiResult<Inventory> {
        return withContext(Dispatchers.IO) {
            try {
                val request = UpdateStockRequestDto(quantity = quantity, note = note)
                val response = inventoryApiService.updateStock(id, request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        ApiResult.Success(body.data.toDomain())
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal update stok")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun adjustStock(
        id: String,
        adjustment: Int,
        reason: String,
        note: String?
    ): ApiResult<Inventory> {
        return withContext(Dispatchers.IO) {
            try {
                val request = AdjustStockRequestDto(
                    adjustment = adjustment,
                    reason = reason,
                    note = note
                )
                val response = inventoryApiService.adjustStock(id, request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        ApiResult.Success(body.data.toDomain())
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal adjust stok")
                    }
                } else {
                    ApiResult.Error("Error ${response.code()}")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun getRawMaterials(search: String?): ApiResult<List<RawMaterial>> {
        return withContext(Dispatchers.IO) {
            safeApiCall { inventoryApiService.getRawMaterials(search) }
                .mapData { list -> list.map { it.toDomain() } }
        }
    }

    override suspend fun createRawMaterial(
        name: String,
        unit: String,
        quantity: Double,
        minStock: Double
    ): ApiResult<RawMaterial> {
        return withContext(Dispatchers.IO) {
            val req = CreateRawMaterialRequestDto(
                name = name,
                unit = unit,
                quantity = quantity,
                lowStockThreshold = minStock
            )
            safeApiCall { inventoryApiService.createRawMaterial(req) }
                .mapData { it.toDomain() }
        }
    }

    override suspend fun updateRawMaterial(
        id: String,
        name: String?,
        unit: String?,
        quantity: Double?,
        minStock: Double?
    ): ApiResult<RawMaterial> {
        return withContext(Dispatchers.IO) {
            val req = UpdateRawMaterialRequestDto(
                name = name,
                unit = unit,
                quantity = quantity,
                lowStockThreshold = minStock
            )
            safeApiCall { inventoryApiService.updateRawMaterial(id, req) }
                .mapData { it.toDomain() }
        }
    }

    override suspend fun deleteRawMaterial(id: String): ApiResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = inventoryApiService.deleteRawMaterial(id)
                if (response.isSuccessful && response.body()?.success == true) {
                    ApiResult.Success(Unit)
                } else {
                    ApiResult.Error(response.body()?.message ?: "Gagal menghapus bahan baku")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun adjustRawMaterialStock(
        id: String,
        adjustment: Int,
        reason: String,
        note: String?
    ): ApiResult<RawMaterial> {
        return withContext(Dispatchers.IO) {
            val req = AdjustStockRequestDto(adjustment = adjustment, reason = reason, note = note)
            safeApiCall { inventoryApiService.adjustRawMaterialStock(id, req) }
                .mapData { it.toDomain() }
        }
    }
}

fun PaginationMetaDto.toDomain() = PaginationMeta(
    total = total,
    perPage = perPage,
    page = page,
    totalPages = totalPages
)

private suspend fun <T> safeApiCall(
    call: suspend () -> Response<BaseResponse<T>>
): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                ApiResult.Success(body.data)
            } else {
                ApiResult.Error(body?.message ?: "Respon tidak valid")
            }
        } else {
            ApiResult.Error("Error ${response.code()}")
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}