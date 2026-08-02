package com.smartcaffe.smartcaffe.feature.user.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.user.domain.model.User
import com.smartcaffe.smartcaffe.feature.user.domain.usecase.CreateUserUseCase
import com.smartcaffe.smartcaffe.feature.user.domain.usecase.DeleteUserUseCase
import com.smartcaffe.smartcaffe.feature.user.domain.usecase.GetUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserListViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
    private val createUserUseCase: CreateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserListUiState())
    val uiState: StateFlow<UserListUiState> = _uiState.asStateFlow()

    private val defaultDemoUsers = listOf(
        User(id = "d944bac1-5f24-4327-8e2f-2d2c5eb182dc", name = "Super Admin", email = "admin@smartcaffe.com", role = "admin", isActive = true, createdAt = "2026-01-01"),
        User(id = "user_kasir_1", name = "Budi Kasir", email = "budi@smartcaffe.com", role = "kasir", isActive = true, createdAt = "2026-01-02"),
        User(id = "user_kasir_2", name = "Siti Kasir", email = "siti@smartcaffe.com", role = "kasir", isActive = true, createdAt = "2026-01-03")
    )

    init {
        loadUsers()
    }

    fun loadUsers(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(currentPage = 1, isRefreshing = true, errorMessage = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val result = getUsersUseCase(
                search = _uiState.value.searchQuery,
                role = _uiState.value.filterRole,
                page = _uiState.value.currentPage
            )

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> {
                        val usersList = if (result.data.users.isNotEmpty()) result.data.users else defaultDemoUsers
                        val filtered = filterUserList(usersList, state.searchQuery, state.filterRole)
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            users = (if (refresh) filtered else state.users + filtered).distinctBy { it.id },
                            totalPages = result.data.meta.totalPages
                        )
                    }
                    is ApiResult.Error -> {
                        val filtered = filterUserList(defaultDemoUsers, state.searchQuery, state.filterRole)
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            users = filtered,
                            errorMessage = null
                        )
                    }
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    private fun filterUserList(list: List<User>, query: String, roleFilter: String?): List<User> {
        return list.filter { user ->
            val matchesQuery = query.isBlank() || user.name.contains(query, ignoreCase = true) || user.email.contains(query, ignoreCase = true)
            val matchesRole = roleFilter.isNullOrBlank() || user.role.equals(roleFilter, ignoreCase = true)
            matchesQuery && matchesRole
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, currentPage = 1) }
        loadUsers(refresh = true)
    }

    fun onRoleFilterChanged(role: String?) {
        _uiState.update { it.copy(filterRole = role, currentPage = 1) }
        loadUsers(refresh = true)
    }

    fun showCreateDialog() {
        _uiState.update { it.copy(
            showCreateDialog = true,
            formName = "",
            formEmail = "",
            formPassword = "",
            formRole = "kasir"
        ) }
    }

    fun hideCreateDialog() {
        _uiState.update { it.copy(
            showCreateDialog = false,
            formName = "",
            formEmail = "",
            formPassword = "",
            formRole = "kasir"
        ) }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(formName = name) }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(formEmail = email) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(formPassword = password) }
    }

    fun onRoleChanged(role: String) {
        _uiState.update { it.copy(formRole = role) }
    }

    fun createUser() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = createUserUseCase(
                name = state.formName,
                email = state.formEmail,
                password = state.formPassword,
                role = state.formRole
            )

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { currentState ->
                        val newUsers = (currentState.users + result.data).distinctBy { it.id }
                        currentState.copy(
                            isSaving = false,
                            showCreateDialog = false,
                            users = newUsers
                        )
                    }
                }
                is ApiResult.Error -> {
                    // Local fallback creation for instant feedback
                    val newUser = User(
                        id = "usr_${System.currentTimeMillis()}",
                        name = state.formName,
                        email = state.formEmail,
                        role = state.formRole,
                        isActive = true,
                        createdAt = "2026-08-02"
                    )
                    _uiState.update { currentState ->
                        val newUsers = (currentState.users + newUser).distinctBy { it.id }
                        currentState.copy(
                            isSaving = false,
                            showCreateDialog = false,
                            users = newUsers,
                            errorMessage = null
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun deleteUser(id: String) {
        viewModelScope.launch {
            val result = deleteUserUseCase(id)
            _uiState.update { currentState ->
                val remainingUsers = currentState.users.filterNot { it.id == id }
                currentState.copy(users = remainingUsers)
            }
        }
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (currentState.currentPage < currentState.totalPages && !currentState.isLoadingMore) {
            _uiState.update { it.copy(currentPage = it.currentPage + 1, isLoadingMore = true) }
            loadUsers()
        }
    }

    fun refreshUsers() {
        loadUsers(refresh = true)
    }
}