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

fun TransactionItemDto.toDomain(): TransactionItem {
    val q = quantity ?: qty ?: 1
    val p = if (price != null && price > 0) price else if (subtotal != null && q > 0) subtotal / q else 0.0
    val sub = subtotal ?: (p * q)
    return TransactionItem(
        id = id ?: "",
        productId = productId ?: "",
        productName = productName ?: name ?: "Produk",
        quantity = q,
        price = p,
        subtotal = sub
    )
}

fun CartItem.toRequestDto(): TransactionItemRequestDto = TransactionItemRequestDto(
    productId = productId,
    quantity = quantity
)