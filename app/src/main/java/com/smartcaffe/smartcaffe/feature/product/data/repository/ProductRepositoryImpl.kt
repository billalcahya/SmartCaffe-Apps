package com.smartcaffe.smartcaffe.feature.product.data.repository

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.core.network.BaseResponse
import com.smartcaffe.smartcaffe.feature.product.data.dto.RecipeRequestItemDto
import com.smartcaffe.smartcaffe.feature.product.data.dto.SaveRecipeRequestDto
import com.smartcaffe.smartcaffe.feature.product.data.mapper.toDomain
import com.smartcaffe.smartcaffe.feature.product.data.remote.ProductApiService
import com.smartcaffe.smartcaffe.feature.product.domain.model.PaginationMeta
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.model.ProductListResult
import com.smartcaffe.smartcaffe.feature.product.domain.model.RecipeItem
import com.smartcaffe.smartcaffe.feature.product.domain.model.toDomain
import com.smartcaffe.smartcaffe.feature.product.domain.repository.ProductRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productApiService: ProductApiService,
    @ApplicationContext private val context: Context
) : ProductRepository {

    override suspend fun getProducts(
        search: String?,
        categoryId: String?,
        page: Int,
        limit: Int
    ): ApiResult<ProductListResult> {
        return withContext(Dispatchers.IO) {
            try {
                val response = productApiService.getProducts(
                    search = search,
                    categoryId = categoryId,
                    page = page,
                    limit = limit
                )
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        val products = body.data.map { it.toDomain() }
                        val metaDto = body.meta
                        val meta = PaginationMeta(
                            total = metaDto?.total ?: products.size,
                            perPage = metaDto?.limit ?: limit,
                            page = metaDto?.page ?: page,
                            totalPages = metaDto?.totalPages ?: 1
                        )
                        ApiResult.Success(ProductListResult(products, meta))
                    } else {
                        ApiResult.Error(body?.message ?: "Respon tidak valid")
                    }
                } else {
                    ApiResult.Error(extractErrorMessage(response))
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun getProductById(id: String): ApiResult<Product> {
        return withContext(Dispatchers.IO) {
            safeApiCall {
                productApiService.getProductById(id)
            }.mapData { it.toDomain() }
        }
    }

    override suspend fun createProduct(product: Product, imageUri: Uri?): ApiResult<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val imagePart = imageUri?.toMultipartBody(context)
                val response = productApiService.createProduct(
                    name = createRequestBody(product.name),
                    categoryId = createRequestBody(product.categoryId),
                    price = createRequestBody(product.price.toString()),
                    description = if (product.description?.isNotBlank() == true)
                        createRequestBody(product.description) else null,
                    initialStock = createRequestBody(product.stock.toString()),
                    image = imagePart
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        ApiResult.Success(body.data.toDomain())
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal membuat produk")
                    }
                } else {
                    ApiResult.Error(extractErrorMessage(response))
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun updateProduct(id: String, product: Product, imageUri: Uri?): ApiResult<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val imagePart = imageUri?.toMultipartBody(context)
                val response = productApiService.updateProduct(
                    id = id,
                    name = createRequestBody(product.name),
                    categoryId = createRequestBody(product.categoryId),
                    price = createRequestBody(product.price.toString()),
                    description = if (product.description?.isNotBlank() == true)
                        createRequestBody(product.description) else null,
                    image = imagePart
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        ApiResult.Success(body.data.toDomain())
                    } else {
                        ApiResult.Error(body?.message ?: "Gagal update produk")
                    }
                } else {
                    ApiResult.Error(extractErrorMessage(response))
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    override suspend fun deleteProduct(id: String): ApiResult<Unit> {
        return withContext(Dispatchers.IO) {
            val response = safeApiCall {
                productApiService.deleteProduct(id)
            }
            when (response) {
                is ApiResult.Success -> ApiResult.Success(Unit)
                is ApiResult.Error -> ApiResult.Error(response.message)
                is ApiResult.Loading -> ApiResult.Loading
            }
        }
    }

    override suspend fun getProductRecipe(productId: String): ApiResult<List<RecipeItem>> {
        return withContext(Dispatchers.IO) {
            safeApiCall { productApiService.getProductRecipe(productId) }
                .mapData { list -> list.map { it.toDomain() } }
        }
    }

    override suspend fun saveProductRecipe(
        productId: String,
        items: List<RecipeRequestItemDto>
    ): ApiResult<List<RecipeItem>> {
        return withContext(Dispatchers.IO) {
            val req = SaveRecipeRequestDto(items = items)
            safeApiCall { productApiService.saveProductRecipe(productId, req) }
                .mapData { list -> list.map { it.toDomain() } }
        }
    }

    override suspend fun deleteProductRecipe(productId: String): ApiResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = productApiService.deleteProductRecipe(productId)
                if (response.isSuccessful && response.body()?.success == true) {
                    ApiResult.Success(Unit)
                } else {
                    ApiResult.Error(response.body()?.message ?: "Gagal menghapus resep BOM")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }
}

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
            ApiResult.Error(extractErrorMessage(response))
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

private fun extractErrorMessage(response: Response<*>): String {
    return try {
        val errorString = response.errorBody()?.string()
        if (!errorString.isNullOrBlank()) {
            val gson = Gson()
            val baseResp = gson.fromJson(errorString, BaseResponse::class.java)
            baseResp?.message ?: "Error ${response.code()}: $errorString"
        } else {
            "Error ${response.code()}"
        }
    } catch (e: Exception) {
        "Error ${response.code()}"
    }
}

private fun <T, R> ApiResult<T>.mapData(transform: (T) -> R): ApiResult<R> {
    return when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
        is ApiResult.Loading -> this
    }
}

private fun createRequestBody(text: String): RequestBody {
    return text.toRequestBody("text/plain".toMediaTypeOrNull())
}

private fun Uri.toMultipartBody(context: Context, paramName: String = "image"): MultipartBody.Part? {
    return try {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(this) ?: "image/jpeg"
        val inputStream = contentResolver.openInputStream(this) ?: return null
        val extension = when {
            mimeType.contains("png", true) -> ".png"
            mimeType.contains("webp", true) -> ".webp"
            else -> ".jpg"
        }
        val tempFile = File.createTempFile("upload_", extension, context.cacheDir)
        tempFile.outputStream().use { output ->
            inputStream.copyTo(output)
        }
        val requestBody = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
        MultipartBody.Part.createFormData(paramName, tempFile.name, requestBody)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}