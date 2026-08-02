package com.smartcaffe.smartcaffe.feature.category.domain.model

data class Category(
    val id: String = "",
    val name: String = "",
    val description: String? = null,
    val productCount: Int = 0,
    val iconName: String? = null
)