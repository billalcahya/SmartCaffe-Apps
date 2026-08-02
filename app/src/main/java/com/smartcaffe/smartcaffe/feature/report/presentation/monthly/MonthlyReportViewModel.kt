package com.smartcaffe.smartcaffe.feature.report.presentation.monthly

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.report.domain.usecase.GetMonthlyReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class MonthlyReportViewModel @Inject constructor(
    private val getMonthlyReportUseCase: GetMonthlyReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MonthlyReportUiState())
    val uiState: StateFlow<MonthlyReportUiState> = _uiState.asStateFlow()

    init {
        val currentMonth = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
        loadReport(currentMonth)
    }

    fun loadReport(month: String? = null) {
        viewModelScope.launch {
            val targetMonth = month?.takeIf { it.isNotBlank() }
                ?: _uiState.value.selectedMonth.takeIf { it.isNotBlank() }
                ?: YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))

            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedMonth = targetMonth) }

            val result = getMonthlyReportUseCase(targetMonth)

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoading = false,
                        report = result.data,
                        selectedMonth = if (result.data.month.isNotBlank()) result.data.month else targetMonth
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

    fun refreshReport() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }

            val result = getMonthlyReportUseCase(_uiState.value.selectedMonth.ifBlank { null })

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isRefreshing = false,
                        report = result.data
                    )
                    is ApiResult.Error -> state.copy(
                        isRefreshing = false,
                        errorMessage = result.message
                    )
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    fun goToPreviousMonth() {
        val monthStr = _uiState.value.selectedMonth.take(7)
        val currentMonth = try {
            YearMonth.parse(monthStr, DateTimeFormatter.ofPattern("yyyy-MM"))
        } catch (e: Exception) {
            YearMonth.now()
        }
        val previousMonth = currentMonth.minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"))
        loadReport(previousMonth)
    }

    fun goToNextMonth() {
        val monthStr = _uiState.value.selectedMonth.take(7)
        val currentMonth = try {
            YearMonth.parse(monthStr, DateTimeFormatter.ofPattern("yyyy-MM"))
        } catch (e: Exception) {
            YearMonth.now()
        }
        val nextMonth = currentMonth.plusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"))
        loadReport(nextMonth)
    }
}