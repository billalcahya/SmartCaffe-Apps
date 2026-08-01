package com.smartcaffe.smartcaffe.feature.transaction.data.mapper

import com.smartcaffe.smartcaffe.feature.transaction.data.dto.CartItemDto
import com.smartcaffe.smartcaffe.feature.transaction.data.dto.TransactionDto
import com.smartcaffe.smartcaffe.feature.transaction.data.dto.TransactionItemDto
import com.smartcaffe.smartcaffe.feature.transaction.data.dto.TransactionItemRequestDto
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CartItem
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.TransactionItem

fun TransactionDto.toDomain(): Transaction {
    val rawItems = items ?: transactionItems
    val itemsList = rawItems?.map { it.toDomain() } ?: emptyList()
    val calculatedTotalItems = if (itemsList.isNotEmpty()) {
        itemsList.sumOf { it.quantity }
    } else {
        totalItems ?: itemsCount ?: 1
    }
    return Transaction(
        id = id ?: "",
        transactionNumber = id ?: "",
        items = itemsList,
        totalItems = calculatedTotalItems,
        totalAmount = totalAmount ?: 0.0,
        paymentMethod = paymentMethod,
        status = status,
        createdAt = createdAt ?: ""
    )
}

fun TransactionItemDto.toDomain(): TransactionItem = TransactionItem(
    id = id ?: "",
    productId = productId ?: "",
    productName = productName ?: name ?: "Produk",
    quantity = quantity ?: qty ?: 1,
    price = price ?: 0.0,
    subtotal = subtotal ?: ((price ?: 0.0) * (quantity ?: qty ?: 1))
)

fun CartItem.toRequestDto(): TransactionItemRequestDto = TransactionItemRequestDto(
    productId = productId,
    quantity = quantity
)