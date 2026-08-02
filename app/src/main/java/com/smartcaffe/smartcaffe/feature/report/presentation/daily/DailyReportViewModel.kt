package com.smartcaffe.smartcaffe.feature.report.presentation.daily

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.report.domain.usecase.GetDailyReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class DailyReportViewModel @Inject constructor(
    private val getDailyReportUseCase: GetDailyReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DailyReportUiState())
    val uiState: StateFlow<DailyReportUiState> = _uiState.asStateFlow()

    init {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        loadReport(today)
    }

    fun loadReport(date: String? = null) {
        viewModelScope.launch {
            val targetDate = date?.takeIf { it.isNotBlank() }
                ?: _uiState.value.selectedDate.takeIf { it.isNotBlank() }
                ?: LocalDate.now().format(DateTimeFormatter.ISO_DATE)

            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedDate = targetDate) }

            val result = getDailyReportUseCase(targetDate)

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoading = false,
                        report = result.data,
                        selectedDate = if (result.data.date.isNotBlank()) result.data.date else targetDate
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

            val result = getDailyReportUseCase(_uiState.value.selectedDate.ifBlank { null })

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

    fun goToPreviousDay() {
        val dateStr = _uiState.value.selectedDate.take(10)
        val currentDate = try {
            LocalDate.parse(dateStr)
        } catch (e: Exception) {
            LocalDate.now()
        }
        val previousDate = currentDate.minusDays(1).format(DateTimeFormatter.ISO_DATE)
        loadReport(previousDate)
    }

    fun goToNextDay() {
        val dateStr = _uiState.value.selectedDate.take(10)
        val currentDate = try {
            LocalDate.parse(dateStr)
        } catch (e: Exception) {
            LocalDate.now()
        }
        val nextDate = currentDate.plusDays(1).format(DateTimeFormatter.ISO_DATE)
        loadReport(nextDate)
    }
}