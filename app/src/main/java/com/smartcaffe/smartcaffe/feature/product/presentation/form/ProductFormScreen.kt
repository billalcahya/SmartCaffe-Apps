package com.smartcaffe.smartcaffe.feature.product.presentation.form

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smartcaffe.smartcaffe.core.ui.components.ImagePickerButton
import com.smartcaffe.smartcaffe.core.ui.components.LoadingScreen
import com.smartcaffe.smartcaffe.core.ui.theme.CharcoalTextMuted
import com.smartcaffe.smartcaffe.core.ui.theme.CharcoalTextPrimary
import com.smartcaffe.smartcaffe.core.ui.theme.CharcoalTextSecondary
import com.smartcaffe.smartcaffe.core.ui.theme.CoffeePrimary
import com.smartcaffe.smartcaffe.core.ui.theme.WarmBackground
import com.smartcaffe.smartcaffe.core.ui.theme.WarmBorder
import com.smartcaffe.smartcaffe.core.ui.theme.WarmSurface
import com.smartcaffe.smartcaffe.core.ui.theme.WarmSurfaceVariant

@Composable
fun ProductFormScreen(
    navController: NavController,
    productId: String? = null,
    viewModel: ProductFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Load product if edit mode
    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    // Navigate back after success
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "Produk berhasil disimpan!", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    // Toast error message if error occurs
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            if (msg.isNotBlank()) {
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    if (uiState.showAddRecipeDialog) {
        AddRecipeDialog(
            rawMaterials = uiState.availableRawMaterials,
            selectedRawMaterialId = uiState.selectedRawMaterialId,
            recipeAmount = uiState.recipeAmount,
            onRawMaterialSelected = viewModel::onRawMaterialSelected,
            onAmountChanged = viewModel::onRecipeAmountChanged,
            onAdd = viewModel::addRecipeItem,
            onDismiss = viewModel::hideAddRecipeDialog
        )
    }

    Scaffold(
        containerColor = WarmBackground,
        topBar = {
            FormTopAppBar(
                title = if (uiState.product == null) "Tambah Produk" else "Edit Produk",
                onBack = { navController.popBackStack() }
            )
        },
        bottomBar = {
            FormBottomActionBar(
                isEditMode = uiState.product != null,
                isSaving = uiState.isSaving,
                onSaveClick = viewModel::saveProduct,
                onCancelClick = { navController.popBackStack() }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingScreen()
        } else {
            ProductFormContent(
                uiState = uiState,
                onNameChanged = viewModel::onNameChanged,
                onCategorySelected = viewModel::onCategorySelected,
                onPriceChanged = viewModel::onPriceChanged,
                onStockChanged = viewModel::onStockChanged,
                onDescriptionChanged = viewModel::onDescriptionChanged,
                onImageSelected = viewModel::onImageSelected,
                onShowAddRecipeDialog = viewModel::showAddRecipeDialog,
                onRemoveRecipeItem = viewModel::removeRecipeItem,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormTopAppBar(
    title: String,
    onBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = CharcoalTextPrimary
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = CharcoalTextPrimary
                )
            }
        },
        actions = {
            // Profile Avatar Badge
            Surface(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(36.dp)
                    .clip(CircleShape),
                shape = CircleShape,
                color = WarmSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, WarmBorder)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "User Avatar",
                        tint = CoffeePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmBackground)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormContent(
    uiState: ProductFormUiState,
    onNameChanged: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onStockChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onImageSelected: (Uri) -> Unit,
    onShowAddRecipeDialog: () -> Unit = {},
    onRemoveRecipeItem: (com.smartcaffe.smartcaffe.feature.product.domain.model.RecipeItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var categoryExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Visual Hero Section: Image Upload Area
        ImagePickerButton(
            imageUri = uiState.imageUri,
            imageUrl = uiState.product?.imageUrl,
            onImageSelected = onImageSelected
        )

        // 2. Section Card: Informasi Utama (Nama Produk)
        FormSectionCard(
            title = "Informasi Utama",
            icon = Icons.Outlined.Info
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChanged,
                label = { Text("Nama Produk") },
                placeholder = { Text("mis. Caffe Latte, Croissant Butter...", color = CharcoalTextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = textFieldCustomColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 3. Section Card: Kategori Produk (Modern Category Selector)
        FormSectionCard(
            title = "Kategori Produk",
            icon = Icons.Outlined.Category
        ) {
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.categoryName.ifBlank { "Pilih Kategori Produk" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Category,
                            contentDescription = null,
                            tint = CoffeePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown Kategori",
                            tint = CharcoalTextSecondary
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldCustomColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )

                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    shadowElevation = 8.dp,
                    tonalElevation = 0.dp,
                    modifier = Modifier.background(Color.White)
                ) {
                    if (uiState.categories.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Tidak ada kategori tersedia", color = CharcoalTextSecondary) },
                            onClick = { categoryExpanded = false },
                            colors = MenuDefaults.itemColors(
                                textColor = CharcoalTextSecondary
                            ),
                            modifier = Modifier.background(Color.White)
                        )
                    } else {
                        uiState.categories.forEach { category ->
                            val isSelected = category.id == uiState.categoryId
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = CharcoalTextPrimary
                                    )
                                },
                                onClick = {
                                    onCategorySelected(category.id)
                                    categoryExpanded = false
                                },
                                colors = MenuDefaults.itemColors(
                                    textColor = CharcoalTextPrimary,
                                    leadingIconColor = CharcoalTextPrimary,
                                    trailingIconColor = CharcoalTextPrimary
                                ),
                                modifier = Modifier.background(
                                    if (isSelected) Color(0xFFF4F4F5) else Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // 4. Section Card: Harga Jual (Price Highlight Section)
        FormSectionCard(
            title = "Harga Jual",
            icon = Icons.Outlined.Payments
        ) {
            Column {
                OutlinedTextField(
                    value = uiState.price,
                    onValueChange = onPriceChanged,
                    label = { Text("Harga Produk") },
                    prefix = {
                        Text(
                            text = "Rp ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = CoffeePrimary
                        )
                    },
                    placeholder = { Text("0", color = CharcoalTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldCustomColors(),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CharcoalTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Harga per item sudah termasuk pajak café & layanan.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = CharcoalTextSecondary,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }

        // 5. Section Card: Stok Awal (Quantity Selector - Mode Tambah Produk Baru)
        if (uiState.product == null) {
            FormSectionCard(
                title = "Stok Awal",
                icon = Icons.Outlined.Inventory2
            ) {
                val currentStockInt = uiState.stock.toIntOrNull() ?: 0

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column {
                        Text(
                            text = "Jumlah Stok",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CharcoalTextPrimary
                        )
                        Text(
                            text = "Kuantitas produk yang tersedia",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = CharcoalTextSecondary
                        )
                    }

                    // Tactile Circular Quantity Selector (+ / -)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Minus Button
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val nextStock = (currentStockInt - 1).coerceAtLeast(0)
                                    onStockChanged(nextStock.toString())
                                },
                            shape = CircleShape,
                            color = WarmSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, WarmBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Kurang Stok",
                                    tint = CharcoalTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Centered Quantity Text
                        Text(
                            text = currentStockInt.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = CoffeePrimary,
                            modifier = Modifier.width(36.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        // Plus Button
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val nextStock = currentStockInt + 1
                                    onStockChanged(nextStock.toString())
                                },
                            shape = CircleShape,
                            color = CoffeePrimary,
                            contentColor = WarmSurface
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Tambah Stok",
                                    tint = WarmSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Section Card: Resep BOM (Bahan Baku)
        FormSectionCard(
            title = "Resep BOM (Komposisi Bahan Baku)",
            icon = Icons.Outlined.Inventory2
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Konfigurasi resep takaran bahan baku fisik per porsi. Stok bahan baku fisik akan otomatis berkurang setiap terjadi transaksi menu ini.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = CharcoalTextSecondary
                )

                if (uiState.recipeItems.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = WarmSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, WarmBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = CharcoalTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Belum ada komposisi bahan baku. Porsi akan menggunakan stok produk biasa.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = CharcoalTextSecondary
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.recipeItems.forEach { recipe ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFFFEF3C7)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Inventory2,
                                                contentDescription = null,
                                                tint = CoffeePrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = recipe.rawMaterialName,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                                                color = CharcoalTextPrimary
                                            )
                                            Text(
                                                text = "Komposisi per porsi",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                                color = CharcoalTextMuted
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFFF3F4F6),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB))
                                        ) {
                                            Text(
                                                text = "${recipe.amount} ${recipe.unit}",
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp
                                                ),
                                                color = CoffeePrimary
                                            )
                                        }

                                        IconButton(
                                            onClick = { onRemoveRecipeItem(recipe) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Hapus Takaran",
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onShowAddRecipeDialog,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF111827),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tambah Takaran Bahan Baku",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                }
            }
        }

        // 7. Section Card: Deskripsi Produk
        FormSectionCard(
            title = "Deskripsi Produk",
            icon = Icons.Outlined.Description
        ) {
            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChanged,
                label = { Text("Deskripsi Opsional") },
                placeholder = { Text("Tuliskan catatan rasa, komposisi, atau detail varian porsi...", color = CharcoalTextMuted) },
                singleLine = false,
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = textFieldCustomColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Error Message Banner
        if (!uiState.errorMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = Color.Black.copy(alpha = 0.04f),
                ambientColor = Color.Black.copy(alpha = 0.02f)
            )
            .border(1.dp, WarmBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WarmSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Section Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CoffeePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = CharcoalTextPrimary
                )
            }

            content()
        }
    }
}

@Composable
private fun FormBottomActionBar(
    isEditMode: Boolean,
    isSaving: Boolean,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                spotColor = Color.Black.copy(alpha = 0.12f),
                ambientColor = Color.Black.copy(alpha = 0.06f)
            )
            .border(
                width = 1.dp,
                color = WarmBorder,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = WarmSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Primary Save Button
            Button(
                onClick = onSaveClick,
                enabled = !isSaving,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeePrimary,
                    contentColor = WarmSurface
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = WarmSurface,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 8.dp)
                    )
                }
                Text(
                    text = if (isEditMode) "Update Produk" else "Simpan Produk",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secondary Cancel Button
            OutlinedButton(
                onClick = onCancelClick,
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, WarmBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = CharcoalTextSecondary
                    )
                )
            }
        }
    }
}

@Composable
private fun textFieldCustomColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CoffeePrimary,
    unfocusedBorderColor = WarmBorder,
    focusedLabelColor = CoffeePrimary,
    unfocusedLabelColor = CharcoalTextSecondary,
    focusedContainerColor = WarmSurface,
    unfocusedContainerColor = WarmSurface,
    focusedTextColor = CharcoalTextPrimary,
    unfocusedTextColor = CharcoalTextPrimary
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeDialog(
    rawMaterials: List<com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial>,
    selectedRawMaterialId: String,
    recipeAmount: String,
    onRawMaterialSelected: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    var rawMaterialExpanded by remember { mutableStateOf(false) }
    val selectedRawMaterial = rawMaterials.find { it.id == selectedRawMaterialId }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = CoffeePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "Tambah Komposisi BOM",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                            color = CharcoalTextPrimary
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = CharcoalTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                ExposedDropdownMenuBox(
                    expanded = rawMaterialExpanded,
                    onExpandedChange = { rawMaterialExpanded = !rawMaterialExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedRawMaterial?.let { "${it.name} (${it.unit})" } ?: "Pilih Bahan Baku Fisik",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Bahan Baku") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = CoffeePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = CharcoalTextSecondary
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldCustomColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )

                    ExposedDropdownMenu(
                        expanded = rawMaterialExpanded,
                        onDismissRequest = { rawMaterialExpanded = false },
                        containerColor = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        if (rawMaterials.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Belum ada bahan baku tersedia", color = CharcoalTextSecondary) },
                                onClick = { rawMaterialExpanded = false }
                            )
                        } else {
                            rawMaterials.forEach { raw ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(raw.name, fontWeight = FontWeight.Bold, color = CharcoalTextPrimary)
                                            Text("Stok: ${raw.quantity} ${raw.unit}", fontSize = 11.sp, color = CharcoalTextSecondary)
                                        }
                                    },
                                    onClick = {
                                        onRawMaterialSelected(raw.id)
                                        rawMaterialExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = recipeAmount,
                    onValueChange = onAmountChanged,
                    label = { Text("Jumlah Takaran Per Porsi") },
                    placeholder = { Text("cth: 18") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldCustomColors(),
                    suffix = {
                        selectedRawMaterial?.let {
                            Text(it.unit, fontWeight = FontWeight.Bold, color = CoffeePrimary)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Batal", fontWeight = FontWeight.Bold, color = CharcoalTextSecondary)
                    }

                    Button(
                        onClick = onAdd,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF111827),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                    ) {
                        Text("Tambahkan", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}