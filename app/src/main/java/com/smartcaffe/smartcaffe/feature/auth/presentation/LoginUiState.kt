package com.smartcaffe.smartcaffe.feature.auth.presentation

data class LoginUiState(
    val isLoading: Boolean = false,
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false
)