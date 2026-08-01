package com.smartcaffe.smartcaffe.feature.product.data.dto

import com.google.gson.annotations.SerializedName

data class ProductListResponseDto(
    @SerializedName("products")
    val products: List<ProductDto>,

    @SerializedName("meta")
    val meta: PaginationMetaDto
)

data class PaginationMetaDto(
    @SerializedName("total")
    val total: Int,

    @SerializedName("per_page")
    val perPage: Int,

    @SerializedName("page")
    val page: Int,

    @SerializedName("total_pages")
    val totalPages: Int
)