package com.smartcaffe.smartcaffe.feature.product.data.remote

import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.product.data.dto.ProductDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductApiService {

    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null,
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortOrder") sortOrder: String? = null
    ): Response<BaseResponse<List<ProductDto>>>

    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") id: String
    ): Response<BaseResponse<ProductDto>>

    @Multipart
    @POST("products")
    suspend fun createProduct(
        @Part("name") name: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("price") price: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("initial_stock") initialStock: RequestBody?,
        @Part image: MultipartBody.Part?
    ): Response<BaseResponse<ProductDto>>

    @Multipart
    @PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: String,
        @Part("name") name: RequestBody?,
        @Part("category_id") categoryId: RequestBody?,
        @Part("price") price: RequestBody?,
        @Part("description") description: RequestBody?,
        @Part image: MultipartBody.Part?
    ): Response<BaseResponse<ProductDto>>

    @DELETE("products/{id}")
    suspend fun deleteProduct(
        @Path("id") id: String
    ): Response<BaseResponse<ProductDto>>

    // Recipe BOM Endpoints
    @GET("products/{productId}/recipe")
    suspend fun getProductRecipe(
        @Path("productId") productId: String
    ): Response<BaseResponse<List<com.smartcaffe.smartcaffe.feature.product.data.dto.RecipeItemDto>>>

    @POST("products/{productId}/recipe")
    suspend fun saveProductRecipe(
        @Path("productId") productId: String,
        @Body request: com.smartcaffe.smartcaffe.feature.product.data.dto.SaveRecipeRequestDto
    ): Response<BaseResponse<List<com.smartcaffe.smartcaffe.feature.product.data.dto.RecipeItemDto>>>

    @DELETE("products/{productId}/recipe")
    suspend fun deleteProductRecipe(
        @Path("productId") productId: String
    ): Response<BaseResponse<Unit>>
}