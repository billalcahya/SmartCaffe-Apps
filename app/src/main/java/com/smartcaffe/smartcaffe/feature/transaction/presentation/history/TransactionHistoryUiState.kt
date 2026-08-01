package com.smartcaffe.smartcaffe.feature.transaction.presentation.history

import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction

data class TransactionHistoryUiState(
    val isLoading: Boolean = false,
    val transactions: List<Transaction> = emptyList(),
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false
)