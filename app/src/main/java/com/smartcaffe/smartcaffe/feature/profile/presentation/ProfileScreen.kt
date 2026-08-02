package com.smartcaffe.smartcaffe.feature.profile.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smartcaffe.smartcaffe.core.navigation.Screen
import com.smartcaffe.smartcaffe.core.ui.components.EmptyScreen
import com.smartcaffe.smartcaffe.core.ui.components.ErrorScreen
import com.smartcaffe.smartcaffe.core.ui.components.LoadingScreen
import com.smartcaffe.smartcaffe.core.ui.components.SmartCafeTextField
import com.smartcaffe.smartcaffe.core.ui.components.SmartCafeTopBar

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    // Show password change dialog
    if (uiState.showPasswordDialog) {
        ChangePasswordDialog(
            uiState = uiState,
            onCurrentPasswordChanged = viewModel::onCurrentPasswordChanged,
            onNewPasswordChanged = viewModel::onNewPasswordChanged,
            onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
            onSave = viewModel::changePassword,
            onDismiss = viewModel::hidePasswordDialog
        )
    }

    // Show password change success
    if (uiState.passwordChangeSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.hidePasswordDialog() },
            title = { Text("Sukses", fontWeight = FontWeight.Bold) },
            text = { Text("Password Anda telah berhasil diperbarui.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.hidePasswordDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        topBar = { SmartCafeTopBar("Profil Saya") },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.profile == null -> LoadingScreen()
                uiState.errorMessage != null && uiState.profile == null -> ErrorScreen(
                    message = uiState.errorMessage!!,
                    onRetry = { viewModel.loadProfile() }
                )
                uiState.profile != null -> ProfileContent(
                    uiState = uiState,
                    onEditNameChanged = viewModel::onEditNameChanged,
                    onEditEmailChanged = viewModel::onEditEmailChanged,
                    onStartEdit = viewModel::startEditProfile,
                    onCancelEdit = viewModel::cancelEditProfile,
                    onSaveProfile = viewModel::saveProfile,
                    onChangePassword = viewModel::showPasswordDialog,
                    onNavigateUserList = { navController.navigate(Screen.UserList.route) },
                    onLogout = {
                        viewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
                else -> EmptyScreen("Data profil tidak ditemukan")
            }
        }
    }
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onEditNameChanged: (String) -> Unit,
    onEditEmailChanged: (String) -> Unit,
    onStartEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSaveProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onNavigateUserList: () -> Unit,
    onLogout: () -> Unit
) {
    val profile = uiState.profile!!
    val isAdmin = profile.role.lowercase() in listOf("admin", "superadmin", "super admin")

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero User Avatar & Info Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Circular Avatar with Initials
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = profile.name.split(" ")
                            .mapNotNull { it.firstOrNull()?.uppercase() }
                            .take(2)
                            .joinToString("")
                        Text(
                            text = initials.ifBlank { "SA" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 24.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = profile.name.ifBlank { "Super Admin" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = profile.email.ifBlank { "admin@smartcaffe.com" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isAdmin) Color(0xFFFEF3C7) else Color(0xFFECFDF5)
                    ) {
                        Text(
                            text = profile.role.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isAdmin) Color(0xFF92400E) else Color(0xFF047857),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // 2. Edit Profile Section Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Informasi Akun",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!uiState.isEditingProfile) {
                        OutlinedButton(
                            onClick = onStartEdit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Profil", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        SmartCafeTextField(
                            label = "Nama",
                            value = uiState.editName,
                            onValueChange = onEditNameChanged,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        SmartCafeTextField(
                            label = "Email",
                            value = uiState.editEmail,
                            onValueChange = onEditEmailChanged,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onSaveProfile,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !uiState.isSavingProfile
                        ) {
                            if (uiState.isSavingProfile) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text("Simpan Perubahan", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onCancelEdit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !uiState.isSavingProfile
                        ) {
                            Text("Batal")
                        }
                    }
                }
            }
        }

        // 3. Settings & Quick Access Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Keamanan & Akses",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onChangePassword,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Icon(Icons.Rounded.LockReset, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ubah Password", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onNavigateUserList,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF18181B),
                                contentColor = Color(0xFFFFFFFF)
                            )
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = Color(0xFFFFFFFF), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manajemen User (Admin)", fontWeight = FontWeight.Bold, color = Color(0xFFFFFFFF))
                        }
                    }
                }
            }
        }

        // 4. Logout Button Card
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFEE2E2),
                    contentColor = Color(0xFFDC2626)
                )
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout", tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Akun (Logout)", fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
            }
        }
    }
}

@Composable
fun ChangePasswordDialog(
    uiState: ProfileUiState,
    onCurrentPasswordChanged: (String) -> Unit,
    onNewPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Ubah Password", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                SmartCafeTextField(
                    label = "Password Saat Ini",
                    value = uiState.currentPassword,
                    onValueChange = onCurrentPasswordChanged,
                    modifier = Modifier.fillMaxWidth(),
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                SmartCafeTextField(
                    label = "Password Baru",
                    value = uiState.newPassword,
                    onValueChange = onNewPasswordChanged,
                    modifier = Modifier.fillMaxWidth(),
                    isPassword = true,
                    errorMessage = if (uiState.newPassword.isNotBlank() && uiState.newPassword.length < 6) "Min 6 karakter" else null
                )

                Spacer(modifier = Modifier.height(12.dp))

                SmartCafeTextField(
                    label = "Konfirmasi Password",
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChanged,
                    modifier = Modifier.fillMaxWidth(),
                    isPassword = true,
                    errorMessage = if (uiState.confirmPassword.isNotBlank() && uiState.newPassword != uiState.confirmPassword)
                        "Password tidak cocok" else null
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !uiState.isChangingPassword && uiState.currentPassword.isNotBlank()
                        && uiState.newPassword.length >= 6 && uiState.newPassword == uiState.confirmPassword,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isChangingPassword) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !uiState.isChangingPassword,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Batal")
            }
        }
    )
}