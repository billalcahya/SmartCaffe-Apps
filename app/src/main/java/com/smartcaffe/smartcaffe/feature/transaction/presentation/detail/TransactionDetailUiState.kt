package com.smartcaffe.smartcaffe.feature.transaction.presentation.detail

import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction

data class TransactionDetailUiState(
    val isLoading: Boolean = false,
    val transaction: Transaction? = null,
    val errorMessage: String? = null,
    val isVoiding: Boolean = false,
    val voidSuccessMessage: String? = null,
    val voidErrorMessage: String? = null
)