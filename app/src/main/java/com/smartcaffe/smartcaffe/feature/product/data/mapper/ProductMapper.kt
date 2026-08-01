package com.smartcaffe.smartcaffe.feature.product.data.mapper

import com.smartcaffe.smartcaffe.feature.product.data.dto.PaginationMetaDto
import com.smartcaffe.smartcaffe.feature.product.data.dto.ProductDto
import com.smartcaffe.smartcaffe.feature.product.domain.model.PaginationMeta
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product

fun ProductDto.toDomain(): Product = Product(
    id = id ?: "",
    name = name ?: "",
    categoryName = categoryName ?: "",
    categoryId = categoryId ?: "",
    price = price ?: 0.0,
    description = description,
    imageUrl = imageUrl,
    isActive = isActive ?: true,
    stock = stock ?: 0
)

fun PaginationMetaDto.toDomain(): PaginationMeta = PaginationMeta(
    total = total,
    perPage = perPage,
    page = page,
    totalPages = totalPages
)