package com.smartcaffe.smartcaffe.feature.transaction.domain.model

data class Transaction(
    val id: String = "",
    val transactionNumber: String = "",
    val items: List<TransactionItem> = emptyList(),
    val totalItems: Int = 0,
    val totalAmount: Double = 0.0,
    val paymentMethod: String? = null,
    val status: String? = null,
    val createdAt: String = ""
)

data class CreateTransactionResponse(
    val id: String = "",
    val transactionNumber: String = "",
    val totalAmount: Double = 0.0,
    val itemsCount: Int = 0,
    val createdAt: String = ""
)

data class PaginationMeta(
    val total: Int = 0,
    val perPage: Int = 10,
    val page: Int = 1,
    val totalPages: Int = 1
)

data class TransactionListResult(
    val transactions: List<Transaction> = emptyList(),
    val meta: PaginationMeta = PaginationMeta()
)