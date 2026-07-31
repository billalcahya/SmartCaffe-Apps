package com.smartcaffe.smartcaffe.feature.inventory.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.AdjustStockRequestDto
import com.smartcaffe.smartcaffe.feature.inventory.data.dto.InventoryDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface InventoryApiService {

    @GET("inventory")
    suspend fun getInventory(): Response<BaseResponse<List<InventoryDto>>>

    @GET("inventory/{product_id}")
    suspend fun getInventoryByProductId(
        @Path("product_id") productId: String
    ): Response<BaseResponse<InventoryDto>>

    @PATCH("inventory/{product_id}")
    suspend fun adjustStock(
        @Path("product_id") productId: String,
        @Body request: AdjustStockRequestDto
    ): Response<BaseResponse<InventoryDto>>
}