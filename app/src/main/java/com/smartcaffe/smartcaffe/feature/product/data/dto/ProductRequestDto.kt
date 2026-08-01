package com.smartcaffe.smartcaffe.feature.product.data.dto

import okhttp3.MultipartBody
import okhttp3.RequestBody

data class ProductRequestDto(
    val name: RequestBody,
    val categoryId: RequestBody,
    val price: RequestBody,
    val description: RequestBody?,
    val image: MultipartBody.Part?
)