package com.smartcaffe.smartcaffe.feature.transaction.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.transaction.domain.usecase.GetTransactionDetailUseCase
import com.smartcaffe.smartcaffe.feature.transaction.domain.usecase.VoidTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    private val getTransactionDetailUseCase: GetTransactionDetailUseCase,
    private val voidTransactionUseCase: VoidTransactionUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val transactionId: String? = savedStateHandle.get<String>("id")

    private val _uiState = MutableStateFlow(TransactionDetailUiState())
    val uiState: StateFlow<TransactionDetailUiState> = _uiState.asStateFlow()

    init {
        transactionId?.let { loadTransactionDetail(it) }
    }

    fun loadTransactionDetail(id: String = transactionId ?: "") {
        if (id.isBlank()) {
            _uiState.update { it.copy(errorMessage = "ID Transaksi tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = getTransactionDetailUseCase(id)

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoading = false,
                        transaction = result.data,
                        errorMessage = null
                    )
                    is ApiResult.Error -> state.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    fun voidTransaction() {
        val targetId = transactionId ?: _uiState.value.transaction?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVoiding = true, voidErrorMessage = null, voidSuccessMessage = null) }

            val result = voidTransactionUseCase(targetId)

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isVoiding = false,
                            voidSuccessMessage = "Transaksi berhasil dibatalkan (void)",
                            transaction = it.transaction?.copy(status = "void")
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isVoiding = false,
                            voidErrorMessage = result.message
                        )
                    }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun clearVoidMessages() {
        _uiState.update { it.copy(voidSuccessMessage = null, voidErrorMessage = null) }
    }
}