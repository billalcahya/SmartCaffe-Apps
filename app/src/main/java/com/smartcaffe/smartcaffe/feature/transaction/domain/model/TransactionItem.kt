package com.smartcaffe.smartcaffe.feature.transaction.domain.model

data class TransactionItem(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val price: Double = 0.0,
    val subtotal: Double = 0.0
)