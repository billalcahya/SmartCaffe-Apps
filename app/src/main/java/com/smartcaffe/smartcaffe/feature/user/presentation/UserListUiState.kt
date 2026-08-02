package com.smartcaffe.smartcaffe.feature.user.presentation

import com.smartcaffe.smartcaffe.feature.user.domain.model.User

data class UserListUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val filterRole: String? = null,  // null = all, "admin", "kasir"
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,

    // Dialog state
    val showCreateDialog: Boolean = false,
    val formName: String = "",
    val formEmail: String = "",
    val formPassword: String = "",
    val formRole: String = "kasir",
    val isSaving: Boolean = false,
    val roleOptions: List<String> = listOf("admin", "kasir")
)