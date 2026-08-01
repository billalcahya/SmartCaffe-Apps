package com.smartcaffe.smartcaffe.feature.transaction.domain.model

data class CartItem(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val price: Double = 0.0
) {
    val subtotal: Double get() = price * quantity
}