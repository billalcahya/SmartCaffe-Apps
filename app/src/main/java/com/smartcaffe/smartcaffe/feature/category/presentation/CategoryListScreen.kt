package com.smartcaffe.smartcaffe.feature.category.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smartcaffe.smartcaffe.core.ui.components.LoadingScreen
import com.smartcaffe.smartcaffe.core.ui.components.SmartCafeTextField
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category

@Composable
fun CategoryListScreen(
    navController: NavController,
    viewModel: CategoryListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    if (uiState.showDialog) {
        CategoryFormDialog(
            mode = uiState.dialogMode,
            category = uiState.selectedCategory,
            formName = uiState.formName,
            formDescription = uiState.formDescription,
            formIconName = uiState.formIconName,
            onNameChanged = viewModel::onNameChanged,
            onDescriptionChanged = viewModel::onDescriptionChanged,
            onIconNameChanged = viewModel::onIconNameChanged,
            onSave = viewModel::saveCategory,
            onDismiss = viewModel::hideDialog,
            isSaving = uiState.isSaving
        )
    }

    CategoryScreenContent(
        uiState = uiState,
        onBackClick = { navController.popBackStack() },
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onAddCategoryClick = { viewModel.showAddDialog() },
        onEditCategory = { viewModel.showEditDialog(it) },
        onDeleteCategory = { viewModel.deleteCategory(it.id) },
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun CategoryScreenContent(
    uiState: CategoryListUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddCategoryClick: () -> Unit,
    onEditCategory: (Category) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            CategoryTopAppBar(onBackClick = onBackClick)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddCategoryClick,
                containerColor = Color(0xFF111827),
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 10.dp
                ),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Kategori",
                        tint = Color.White
                    )
                },
                text = {
                    Text(
                        text = "Tambah Kategori",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 0.3.sp
                        )
                    )
                },
                modifier = Modifier.padding(bottom = 85.dp)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // 1. Search Bar
                CategorySearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Statistics Section Cards
                CategoryStatisticsSection(
                    totalCategories = uiState.totalCategories,
                    totalProducts = uiState.totalProducts
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Category List / Crossfade State Transition
                Crossfade(
                    targetState = Pair(uiState.isLoading, uiState.filteredCategories),
                    label = "CategoryListStateTransition"
                ) { (isLoading, categories) ->
                    when {
                        isLoading && categories.isEmpty() -> {
                            LoadingScreen()
                        }
                        categories.isEmpty() -> {
                            CategoryEmptyState(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                        else -> {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 150.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = categories,
                                    key = { it.id }
                                ) { category ->
                                    CategoryCard(
                                        category = category,
                                        onEdit = { onEditCategory(category) },
                                        onDelete = { onDeleteCategory(category) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryTopAppBar(
    onBackClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "Kelola Kategori",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = (-0.3).sp
                ),
                color = Color(0xFF111827)
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color(0xFF111827)
                )
            }
        },
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF3F4F6))
                    .border(1.dp, Color(0xFFE5E7EB), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile Avatar",
                    tint = Color(0xFF374151),
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        )
    )
}

@Composable
fun CategorySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, shape = RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF3F4F6),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = "Cari kategori...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9CA3AF)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search Icon",
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(22.dp)
                )
            },
            trailingIcon = {
                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Hapus Pencarian",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = Color(0xFF111827),
                unfocusedTextColor = Color(0xFF111827)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun CategoryStatisticsSection(
    totalCategories: Int,
    totalProducts: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Card 1: Total Kategori
        Surface(
            modifier = Modifier
                .weight(1f)
                .shadow(2.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Total Kategori",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = Color(0xFF6B7280)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$totalCategories",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    ),
                    color = Color(0xFF111827)
                )
            }
        }

        // Card 2: Total Produk (Accent Color)
        Surface(
            modifier = Modifier
                .weight(1f)
                .shadow(2.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Total Produk",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = Color(0xFF6B7280)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$totalProducts",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    ),
                    color = Color(0xFF16A34A) // Green Accent
                )
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = CategoryIconRegistry.getStyle(category.iconName, category.name)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f))
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Container (48dp, rounded 14dp, custom background per category)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(style.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = category.name,
                    tint = style.iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Category Info (Name & Product Count)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    ),
                    color = Color(0xFF111827)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${category.productCount} Produk",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp
                    ),
                    color = Color(0xFF6B7280)
                )
            }

            // Action Buttons (Ubah & Hapus TextButtons)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(
                    onClick = onEdit,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Ubah",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = Color(0xFF16A34A) // Green Accent
                    )
                }

                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = Color(0xFFEF4444)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryEmptyState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0xFFF3F4F6)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.SearchOff,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Kategori Tidak Ditemukan",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            color = Color(0xFF111827)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Coba cari dengan kata kunci lain",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp
            ),
            color = Color(0xFF6B7280)
        )
    }
}

@Composable
fun CategoryFormDialog(
    mode: DialogMode,
    category: Category?,
    formName: String,
    formDescription: String,
    formIconName: String,
    onNameChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onIconNameChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    isSaving: Boolean
) {
    var hasAttemptedSave by remember { mutableStateOf(false) }
    val isNameError = hasAttemptedSave && formName.isBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .shadow(16.dp, shape = RoundedCornerShape(28.dp), spotColor = Color.Black.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(28.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // 1. Header Section (Icon Badge + Title + Subtitle + Close Button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFFFF7ED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (mode == DialogMode.ADD) Icons.Default.Category else Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (mode == DialogMode.ADD) "Tambah Kategori Baru" else "Edit Kategori",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    letterSpacing = (-0.3).sp
                                ),
                                color = Color(0xFF111827)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (mode == DialogMode.ADD) "Kelompokkan produk menu agar rapi." else "Perbarui nama dan deskripsi kategori.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp
                                ),
                                color = Color(0xFF6B7280)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFF9CA3AF)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 2. Live Preview Card
                Text(
                    text = "PRATINJAU TAMPILAN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.0.sp
                    ),
                    color = Color(0xFF9CA3AF)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val previewName = formName.ifBlank { "Nama Kategori" }
                val previewStyle = CategoryIconRegistry.getStyle(formIconName, previewName)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, shape = RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewStyle.containerColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = previewStyle.icon,
                                contentDescription = null,
                                tint = previewStyle.iconColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                color = if (formName.isBlank()) Color(0xFF9CA3AF) else Color(0xFF111827),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "0 Produk",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3. Multi-Icon Picker Grid
                Text(
                    text = "PILIH IKON & TEMA KATEGORI",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.0.sp
                    ),
                    color = Color(0xFF9CA3AF)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(CategoryIconRegistry.options) { option ->
                        val isSelected = formIconName.equals(option.key, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onIconNameChanged(option.key)
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) option.containerColor else Color(0xFFF3F4F6),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) option.iconColor else Color(0xFFE5E7EB)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = option.label,
                                    tint = if (isSelected) option.iconColor else Color(0xFF9CA3AF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 4. Quick Preset Recommendation Chips
                Text(
                    text = "REKOMENDASI PRESET",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.0.sp
                    ),
                    color = Color(0xFF9CA3AF)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val presetList = listOf(
                    Pair("Kopi", "coffee"),
                    Pair("Makanan", "restaurant"),
                    Pair("Minuman", "icecream"),
                    Pair("Dessert", "cake"),
                    Pair("Teh & Herbal", "eco")
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(presetList) { (presetName, presetIconKey) ->
                        val isSelected = formName.equals(presetName, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onNameChanged(presetName)
                                    onIconNameChanged(presetIconKey)
                                },
                            shape = CircleShape,
                            color = if (isSelected) Color(0xFFFFF7ED) else Color(0xFFF3F4F6),
                            border = BorderStroke(1.dp, if (isSelected) Color(0xFFD97706) else Color(0xFFE5E7EB))
                        ) {
                            Text(
                                text = presetName,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) Color(0xFFD97706) else Color(0xFF374151)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 5. Form Fields (Nama Kategori & Deskripsi)
                Text(
                    text = "Nama Kategori *",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = Color(0xFF374151)
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = formName,
                    onValueChange = {
                        hasAttemptedSave = false
                        onNameChanged(it)
                    },
                    placeholder = {
                        Text(
                            text = "Contoh: Espresso & Specialty Coffee",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9CA3AF)
                        )
                    },
                    isError = isNameError,
                    supportingText = if (isNameError) {
                        { Text("Nama kategori wajib diisi", color = Color(0xFFEF4444)) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD97706),
                        unfocusedBorderColor = Color(0xFFE5E7EB),
                        errorBorderColor = Color(0xFFEF4444),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF9FAFB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Deskripsi Kategori (Opsional)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = Color(0xFF374151)
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = formDescription,
                    onValueChange = onDescriptionChanged,
                    placeholder = {
                        Text(
                            text = "Tambahkan catatan singkat mengenai kelompok produk ini...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9CA3AF)
                        )
                    },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD97706),
                        unfocusedBorderColor = Color(0xFFE5E7EB),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF9FAFB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                // 6. Action Buttons (Batal & Simpan)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Batal",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color(0xFF374151)
                        )
                    }

                    Button(
                        onClick = {
                            hasAttemptedSave = true
                            if (formName.isNotBlank()) {
                                onSave()
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF111827),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF9CA3AF)
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        }
                        Text(
                            text = if (mode == DialogMode.ADD) "Simpan Kategori" else "Update Kategori",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

// Color and Icon mapper helper for category card visual design
data class CategoryStyle(
    val icon: ImageVector,
    val containerColor: Color,
    val iconColor: Color
)

data class CategoryIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val containerColor: Color,
    val iconColor: Color
)

object CategoryIconRegistry {
    val options = listOf(
        CategoryIconOption("coffee", "Kopi", Icons.Default.Coffee, Color(0xFFFFF7ED), Color(0xFFD97706)),
        CategoryIconOption("restaurant", "Makanan", Icons.Default.Restaurant, Color(0xFFFEF2F2), Color(0xFFE11D48)),
        CategoryIconOption("icecream", "Es & Dingin", Icons.Default.Icecream, Color(0xFFECFEFF), Color(0xFF0D9488)),
        CategoryIconOption("cake", "Dessert", Icons.Default.Cake, Color(0xFFFDF2F8), Color(0xFFDB2777)),
        CategoryIconOption("eco", "Teh & Herbal", Icons.Outlined.Eco, Color(0xFFF0FDF4), Color(0xFF16A34A)),
        CategoryIconOption("fastfood", "Fast Food", Icons.Default.Fastfood, Color(0xFFFFFBEB), Color(0xFFB45309)),
        CategoryIconOption("pizza", "Pizza", Icons.Default.LocalPizza, Color(0xFFFFF1F2), Color(0xFFF43F5E)),
        CategoryIconOption("drink", "Minuman", Icons.Default.LocalDrink, Color(0xFFF0F9FF), Color(0xFF0284C7)),
        CategoryIconOption("bar", "Juice & Bar", Icons.Default.LocalBar, Color(0xFFFAF5FF), Color(0xFF9333EA)),
        CategoryIconOption("star", "Specialty", Icons.Default.Star, Color(0xFFFEFCE8), Color(0xFFCA8A04)),
        CategoryIconOption("fire", "Rekomendasi", Icons.Default.Whatshot, Color(0xFFFFF1F2), Color(0xFFE11D48)),
        CategoryIconOption("tag", "Lainnya", Icons.Default.LocalOffer, Color(0xFFF3F4F6), Color(0xFF4B5563))
    )

    fun getStyle(iconKey: String?, categoryName: String): CategoryStyle {
        if (!iconKey.isNullOrBlank()) {
            options.find { it.key.equals(iconKey, ignoreCase = true) }?.let {
                return CategoryStyle(it.icon, it.containerColor, it.iconColor)
            }
        }
        val lower = categoryName.lowercase()
        return when {
            lower.contains("kopi") || lower.contains("coffee") -> getStyle("coffee", categoryName)
            lower.contains("makanan") || lower.contains("food") || lower.contains("makan") -> getStyle("restaurant", categoryName)
            lower.contains("dingin") || lower.contains("ice") || lower.contains("es") -> getStyle("icecream", categoryName)
            lower.contains("dessert") || lower.contains("kue") || lower.contains("cake") -> getStyle("cake", categoryName)
            lower.contains("teh") || lower.contains("herbal") || lower.contains("tea") -> getStyle("eco", categoryName)
            lower.contains("pizza") -> getStyle("pizza", categoryName)
            lower.contains("minuman") || lower.contains("drink") -> getStyle("drink", categoryName)
            else -> CategoryStyle(Icons.Default.Category, Color(0xFFF3F4F6), Color(0xFF374151))
        }
    }
}

// Jetpack Compose Material 3 Previews

@Preview(showBackground = true, name = "Manage Category Screen Light")
@Composable
fun PreviewCategoryScreenContent() {
    val sampleState = CategoryListUiState(
        categories = listOf(
            Category(id = "1", name = "Kopi", description = "Varian espresso, latte, dan manual brew", productCount = 18, iconName = "coffee"),
            Category(id = "2", name = "Makanan", description = "Main course, snack, dan makanan berat", productCount = 24, iconName = "restaurant"),
            Category(id = "3", name = "Minuman Dingin", description = "Mocktail, squash, dan es segar", productCount = 12, iconName = "icecream"),
            Category(id = "4", name = "Dessert", description = "Kue, pastry, dan dessert manis", productCount = 8, iconName = "cake"),
            Category(id = "5", name = "Teh & Herbal", description = "Artisan tea, matcha, dan racikan herbal", productCount = 6, iconName = "eco")
        )
    )

    CategoryScreenContent(
        uiState = sampleState,
        onBackClick = {},
        onSearchQueryChange = {},
        onAddCategoryClick = {},
        onEditCategory = {},
        onDeleteCategory = {}
    )
}

@Preview(showBackground = true, name = "Search Bar Preview")
@Composable
fun PreviewCategorySearchBar() {
    CategorySearchBar(
        query = "Kopi",
        onQueryChange = {},
        modifier = Modifier.padding(16.dp)
    )
}

@Preview(showBackground = true, name = "Statistics Section Preview")
@Composable
fun PreviewCategoryStatisticsSection() {
    CategoryStatisticsSection(
        totalCategories = 5,
        totalProducts = 68,
        modifier = Modifier.padding(16.dp)
    )
}

@Preview(showBackground = true, name = "Category Card Preview")
@Composable
fun PreviewCategoryCard() {
    CategoryCard(
        category = Category(id = "1", name = "Kopi", productCount = 18, iconName = "coffee"),
        onEdit = {},
        onDelete = {},
        modifier = Modifier.padding(16.dp)
    )
}

@Preview(showBackground = true, name = "Empty State Preview")
@Composable
fun PreviewCategoryEmptyState() {
    CategoryEmptyState(
        modifier = Modifier.padding(16.dp)
    )
}

@Preview(showBackground = true, name = "Category Form Dialog Preview")
@Composable
fun PreviewCategoryFormDialog() {
    CategoryFormDialog(
        mode = DialogMode.ADD,
        category = null,
        formName = "Espresso & Coffee",
        formDescription = "Variasi minuman kopi berbasis espresso pilihan.",
        formIconName = "coffee",
        onNameChanged = {},
        onDescriptionChanged = {},
        onIconNameChanged = {},
        onSave = {},
        onDismiss = {},
        isSaving = false
    )
}