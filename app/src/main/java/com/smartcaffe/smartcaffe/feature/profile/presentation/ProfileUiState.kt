package com.smartcaffe.smartcaffe.feature.profile.presentation

import com.smartcaffe.smartcaffe.feature.profile.domain.model.Profile

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: Profile? = null,
    val errorMessage: String? = null,
    val isEditingProfile: Boolean = false,
    val editName: String = "",
    val editEmail: String = "",
    val isSavingProfile: Boolean = false,

    // Change password
    val showPasswordDialog: Boolean = false,
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isChangingPassword: Boolean = false,
    val passwordChangeSuccess: Boolean = false
)