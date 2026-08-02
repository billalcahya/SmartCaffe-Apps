package com.smartcaffe.smartcaffe.feature.transaction.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionHistoryViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionHistoryUiState())
    val uiState: StateFlow<TransactionHistoryUiState> = _uiState.asStateFlow()

    init {
        loadTransactions()
    }

    fun loadTransactions(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(currentPage = 1, isRefreshing = true, errorMessage = null) }
            } else if (_uiState.value.transactions.isEmpty()) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val targetPage = if (refresh) 1 else _uiState.value.currentPage
            val result = getTransactionsUseCase(page = targetPage)

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        transactions = (if (refresh) result.data.transactions
                        else state.transactions + result.data.transactions).distinctBy { it.id },
                        totalPages = result.data.meta.totalPages
                    )
                    is ApiResult.Error -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        errorMessage = result.message
                    )
                    else -> state.copy(isLoading = false, isRefreshing = false, isLoadingMore = false)
                }
            }
        }
    }

    fun refreshTransactions() {
        loadTransactions(refresh = true)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onPaymentFilterSelect(filter: String) {
        _uiState.update { it.copy(selectedPaymentFilter = filter) }
    }

    fun onStatusFilterSelect(filter: String) {
        _uiState.update { it.copy(selectedStatusFilter = filter) }
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (currentState.currentPage < currentState.totalPages && !currentState.isLoadingMore && !currentState.isLoading) {
            _uiState.update { it.copy(currentPage = it.currentPage + 1, isLoadingMore = true) }
            loadTransactions(refresh = false)
        }
    }
}