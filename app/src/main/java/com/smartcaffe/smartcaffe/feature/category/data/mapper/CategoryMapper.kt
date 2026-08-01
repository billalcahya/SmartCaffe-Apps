package com.smartcaffe.smartcaffe.feature.category.data.mapper

import com.smartcaffe.smartcaffe.feature.category.data.dto.CategoryDto
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category

fun CategoryDto.toDomain(): Category = Category(
    id = id ?: mongoId ?: "",
    name = name ?: "",
    description = description,
    productCount = productCount ?: 0
)