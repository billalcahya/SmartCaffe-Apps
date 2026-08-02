package com.smartcaffe.smartcaffe.feature.inventory.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.AdjustStockRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.CreateRawMaterialRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.InventoryDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.RawMaterialDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.UpdateRawMaterialRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.UpdateStockRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface InventoryApiService {

    @GET("inventory")
    suspend fun getInventories(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<BaseResponse<List<InventoryDto>>>

    @GET("inventory/{id}")
    suspend fun getInventoryById(
        @Path("id") id: String
    ): Response<BaseResponse<InventoryDto>>

    @PATCH("inventory/{id}/stock")
    suspend fun updateStock(
        @Path("id") id: String,
        @Body request: UpdateStockRequestDto
    ): Response<BaseResponse<InventoryDto>>

    @PATCH("inventory/{id}/adjust")
    suspend fun adjustStock(
        @Path("id") id: String,
        @Body request: AdjustStockRequestDto
    ): Response<BaseResponse<InventoryDto>>

    // Raw Materials (Bahan Baku) Endpoints
    @GET("raw-materials")
    suspend fun getRawMaterials(
        @Query("search") search: String? = null
    ): Response<BaseResponse<List<RawMaterialDto>>>

    @POST("raw-materials")
    suspend fun createRawMaterial(
        @Body request: CreateRawMaterialRequestDto
    ): Response<BaseResponse<RawMaterialDto>>

    @PUT("raw-materials/{id}")
    suspend fun updateRawMaterial(
        @Path("id") id: String,
        @Body request: UpdateRawMaterialRequestDto
    ): Response<BaseResponse<RawMaterialDto>>

    @DELETE("raw-materials/{id}")
    suspend fun deleteRawMaterial(
        @Path("id") id: String
    ): Response<BaseResponse<Unit>>

    @PATCH("raw-materials/{id}/adjust")
    suspend fun adjustRawMaterialStock(
        @Path("id") id: String,
        @Body request: AdjustStockRequestDto
    ): Response<BaseResponse<RawMaterialDto>>
}

data class InventoryListResponseDto(
    val inventories: List<InventoryDto> = emptyList(),
    val meta: PaginationMetaDto = PaginationMetaDto()
)

data class PaginationMetaDto(
    val total: Int = 0,
    val perPage: Int = 20,
    val page: Int = 1,
    val totalPages: Int = 1
)