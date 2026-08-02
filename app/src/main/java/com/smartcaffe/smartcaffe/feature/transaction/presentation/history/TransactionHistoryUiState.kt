package com.smartcaffe.smartcaffe.feature.transaction.presentation.history

import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction

data class TransactionHistoryUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val transactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val selectedPaymentFilter: String = "Semua",
    val selectedStatusFilter: String = "Semua",
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 1
) {
    val filteredTransactions: List<Transaction>
        get() = transactions.filter { tx ->
            val matchesSearch = searchQuery.isBlank() ||
                    tx.transactionNumber.contains(searchQuery, ignoreCase = true) ||
                    tx.id.contains(searchQuery, ignoreCase = true)

            val matchesPayment = selectedPaymentFilter == "Semua" ||
                    tx.paymentMethod.equals(selectedPaymentFilter, ignoreCase = true)

            val matchesStatus = when (selectedStatusFilter) {
                "Sukses" -> tx.status?.lowercase() !in listOf("void", "voided", "cancelled", "dibatalkan")
                "Void" -> tx.status?.lowercase() in listOf("void", "voided", "cancelled", "dibatalkan")
                else -> true
            }

            matchesSearch && matchesPayment && matchesStatus
        }

    val filteredTotalAmount: Double
        get() = filteredTransactions.filter { 
            it.status?.lowercase() !in listOf("void", "voided", "cancelled", "dibatalkan") 
        }.sumOf { it.totalAmount }
}