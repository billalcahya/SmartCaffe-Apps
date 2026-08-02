package com.smartcaffe.smartcaffe.feature.inventory.presentation

import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.smartcaffe.smartcaffe.core.ui.theme.CoffeePrimary
import com.smartcaffe.smartcaffe.core.ui.theme.WarmSurface
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.StockStatus

@Composable
fun InventoryScreen(
    navController: NavController,
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    if (uiState.showAdjustDialog && uiState.selectedInventory != null) {
        AdjustStockDialog(
            inventory = uiState.selectedInventory!!,
            adjustmentValue = uiState.adjustmentValue,
            adjustmentReason = uiState.adjustmentReason,
            adjustmentNote = uiState.adjustmentNote,
            reasonOptions = uiState.adjustmentReasonOptions,
            onAdjustmentValueChanged = viewModel::onAdjustmentValueChanged,
            onAdjustmentReasonChanged = viewModel::onAdjustmentReasonChanged,
            onAdjustmentNoteChanged = viewModel::onAdjustmentNoteChanged,
            onSave = viewModel::saveAdjustment,
            onDismiss = viewModel::hideAdjustDialog,
            isSaving = uiState.isSavingAdjustment
        )
    }

    if (uiState.showRawMaterialDialog) {
        RawMaterialDialog(
            isEdit = uiState.isEditRawMaterial,
            name = uiState.rawMaterialName,
            unit = uiState.rawMaterialUnit,
            quantity = uiState.rawMaterialQuantity,
            minStock = uiState.rawMaterialMinStock,
            onNameChange = viewModel::onRawMaterialNameChanged,
            onUnitChange = viewModel::onRawMaterialUnitChanged,
            onQuantityChange = viewModel::onRawMaterialQuantityChanged,
            onMinStockChange = viewModel::onRawMaterialMinStockChanged,
            onSave = viewModel::saveRawMaterial,
            onDismiss = viewModel::hideRawMaterialDialog,
            isSaving = uiState.isSavingRawMaterial
        )
    }

    InventoryScreenContent(
        uiState = uiState,
        onBackClick = { navController.popBackStack() },
        onTabSelected = viewModel::onTabSelected,
        onSearchQueryChange = viewModel::onSearchChanged,
        onFilterStatusChange = viewModel::onFilterStatusChanged,
        onAdjustStockClick = viewModel::showAdjustDialog,
        onCreateRawMaterialClick = viewModel::showCreateRawMaterialDialog,
        onEditRawMaterialClick = viewModel::showEditRawMaterialDialog,
        onDeleteRawMaterialClick = viewModel::deleteRawMaterial,
        onRefresh = viewModel::refreshInventories,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun InventoryScreenContent(
    uiState: InventoryUiState,
    onBackClick: () -> Unit,
    onTabSelected: (InventoryTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterStatusChange: (String?) -> Unit,
    onAdjustStockClick: (Inventory) -> Unit,
    onCreateRawMaterialClick: () -> Unit = {},
    onEditRawMaterialClick: (com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial) -> Unit = {},
    onDeleteRawMaterialClick: (com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial) -> Unit = {},
    onRefresh: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            InventoryTopAppBar(
                onBackClick = onBackClick,
                onRefreshClick = onRefresh
            )
        },
        floatingActionButton = {
            if (uiState.selectedTab == InventoryTab.RAW_MATERIAL) {
                ExtendedFloatingActionButton(
                    onClick = onCreateRawMaterialClick,
                    containerColor = CoffeePrimary,
                    contentColor = WarmSurface,
                    shape = RoundedCornerShape(18.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                    modifier = Modifier.padding(bottom = 76.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Bahan Baku",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tambah Bahan Baku",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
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

                // Tab Switcher
                InventoryTabRow(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = onTabSelected
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                InventorySearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Status Filter Row Chips
                InventoryFilterRow(
                    selectedStatus = uiState.filterStatus,
                    onStatusSelected = onFilterStatusChange
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Summary Statistics Cards
                InventoryStatisticsSection(
                    totalItems = uiState.totalItems,
                    lowStockCount = uiState.lowStockCount,
                    outOfStockCount = uiState.outOfStockCount
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Content list
                if (uiState.selectedTab == InventoryTab.PRODUCT_STOCK) {
                    val filteredList = uiState.filteredInventories
                    Crossfade(
                        targetState = Pair(uiState.isLoading, filteredList),
                        label = "InventoryListTransition"
                    ) { (isLoading, items) ->
                        when {
                            isLoading && items.isEmpty() -> LoadingScreen()
                            items.isEmpty() -> InventoryEmptyState(modifier = Modifier.fillMaxWidth().weight(1f))
                            else -> {
                                LazyColumn(
                                    contentPadding = PaddingValues(bottom = 120.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(items = items, key = { it.id }) { item ->
                                        InventoryItemCard(
                                            inventory = item,
                                            onAdjustStock = { onAdjustStockClick(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val rawList = uiState.filteredRawMaterials
                    Crossfade(
                        targetState = Pair(uiState.isLoading, rawList),
                        label = "RawMaterialListTransition"
                    ) { (isLoading, items) ->
                        when {
                            isLoading && items.isEmpty() -> LoadingScreen()
                            items.isEmpty() -> InventoryEmptyState(modifier = Modifier.fillMaxWidth().weight(1f))
                            else -> {
                                LazyColumn(
                                    contentPadding = PaddingValues(bottom = 120.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(items = items, key = { it.id }) { rawItem ->
                                        RawMaterialItemCard(
                                            rawMaterial = rawItem,
                                            onEdit = { onEditRawMaterialClick(rawItem) },
                                            onDelete = { onDeleteRawMaterialClick(rawItem) }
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryTopAppBar(
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "Manajemen Stok",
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
            IconButton(onClick = onRefreshClick) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Data",
                    tint = Color(0xFF374151)
                )
            }
            Box(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF3F4F6))
                    .border(1.dp, Color(0xFFE5E7EB), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile Avatar",
                    tint = Color(0xFF374151),
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        )
    )
}

@Composable
fun InventorySearchBar(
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
                    text = "Cari item stok atau kategori...",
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
fun InventoryFilterRow(
    selectedStatus: String?,
    onStatusSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf(
        Pair("Semua", null),
        Pair("Stok Normal", "normal"),
        Pair("Menipis", "low"),
        Pair("Kritis", "critical"),
        Pair("Habis", "out_of_stock")
    )

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters) { (label, statusKey) ->
            val isSelected = (selectedStatus == statusKey) || (selectedStatus.isNullOrBlank() && statusKey == null)
            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onStatusSelected(statusKey) },
                shape = CircleShape,
                color = if (isSelected) Color(0xFF111827) else Color.White,
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF111827) else Color(0xFFE5E7EB))
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = if (isSelected) Color.White else Color(0xFF374151)
                )
            }
        }
    }
}

@Composable
fun InventoryStatisticsSection(
    totalItems: Int,
    lowStockCount: Int,
    outOfStockCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Card 1: Total Items
        Surface(
            modifier = Modifier
                .weight(1f)
                .shadow(2.dp, shape = RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Total Item", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B7280))
                Spacer(modifier = Modifier.height(4.dp))
                Text("$totalItems", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp), color = Color(0xFF111827))
            }
        }

        // Card 2: Menipis / Kritis (Amber)
        Surface(
            modifier = Modifier
                .weight(1f)
                .shadow(2.dp, shape = RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFFFF7ED),
            border = BorderStroke(1.dp, Color(0xFFFED7AA))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Stok Menipis", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC2410C))
                Spacer(modifier = Modifier.height(4.dp))
                Text("$lowStockCount", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp), color = Color(0xFFD97706))
            }
        }

        // Card 3: Habis (Red)
        Surface(
            modifier = Modifier
                .weight(1f)
                .shadow(2.dp, shape = RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFFEF2F2),
            border = BorderStroke(1.dp, Color(0xFFFECACA))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Stok Habis", style = MaterialTheme.typography.labelSmall, color = Color(0xFF991B1B))
                Spacer(modifier = Modifier.height(4.dp))
                Text("$outOfStockCount", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp), color = Color(0xFFEF4444))
            }
        }
    }
}

@Composable
fun InventoryItemCard(
    inventory: Inventory,
    onAdjustStock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = inventory.stockStatus
    val (statusLabel, statusBg, statusTextColor) = when (status) {
        StockStatus.NORMAL -> Triple("Stok Normal", Color(0xFFECFDF5), Color(0xFF10B981))
        StockStatus.LOW -> Triple("Stok Menipis", Color(0xFFFFFBEB), Color(0xFFD97706))
        StockStatus.CRITICAL -> Triple("Stok Kritis", Color(0xFFFEF2F2), Color(0xFFF97316))
        StockStatus.OUT_OF_STOCK -> Triple("Stok Habis", Color(0xFFFEF2F2), Color(0xFFEF4444))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f))
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Item Category Icon Box / Image
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(statusBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (!inventory.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = inventory.imageUrl,
                            contentDescription = inventory.productName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = statusTextColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = inventory.productName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp
                        ),
                        color = Color(0xFF111827),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Kategori: ${inventory.category}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = Color(0xFF6B7280)
                    )
                }

                // Status Badge
                Surface(
                    shape = CircleShape,
                    color = statusBg,
                    border = BorderStroke(1.dp, statusTextColor.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = statusLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = statusTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stock progress indicator bar
            val progress = if (inventory.maxStock > 0) {
                (inventory.currentStock.toFloat() / inventory.maxStock.toFloat()).coerceIn(0f, 1f)
            } else 0.5f

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = statusTextColor,
                trackColor = Color(0xFFF3F4F6)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Stock Numbers & Action Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${inventory.currentStock}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = if (inventory.currentStock <= 0) Color(0xFFEF4444) else Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "/ Min: ${inventory.minStock}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color(0xFF9CA3AF),
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    inventory.lastUpdated?.let {
                        Text(
                            text = "Update: $it",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Color(0xFF9CA3AF)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onAdjustStock,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF16A34A)), // Green Accent
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Adjust Stok",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = Color(0xFF16A34A) // Green Accent
                    )
                }
            }
        }
    }
}

@Composable
fun InventoryEmptyState(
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
            text = "Item Stok Tidak Ditemukan",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            color = Color(0xFF111827)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Coba ubah kata kunci atau filter status stok",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp
            ),
            color = Color(0xFF6B7280)
        )
    }
}

@Composable
fun AdjustStockDialog(
    inventory: Inventory,
    adjustmentValue: String,
    adjustmentReason: String,
    adjustmentNote: String,
    reasonOptions: List<String>,
    onAdjustmentValueChanged: (String) -> Unit,
    onAdjustmentReasonChanged: (String) -> Unit,
    onAdjustmentNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    isSaving: Boolean
) {
    var isError by remember { mutableStateOf(false) }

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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF0FDF4)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Adjust Stok Item",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp
                                ),
                                color = Color(0xFF111827)
                            )
                            Text(
                                text = inventory.productName,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = Color(0xFF6B7280),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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

                Spacer(modifier = Modifier.height(18.dp))

                // Current Stock Indicator Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF9FAFB),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Stok Saat Ini",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = Color(0xFF6B7280)
                        )
                        Text(
                            text = "${inventory.currentStock} Unit",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                            color = Color(0xFF111827)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Adjustment Quantity (+ / -)
                Text(
                    text = "Jumlah Adjustment (+ atau -) *",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                    color = Color(0xFF374151)
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = adjustmentValue,
                    onValueChange = {
                        isError = false
                        onAdjustmentValueChanged(it)
                    },
                    placeholder = {
                        Text(
                            text = "Contoh: +10 atau -5",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9CA3AF)
                        )
                    },
                    isError = isError,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF16A34A),
                        unfocusedBorderColor = Color(0xFFE5E7EB),
                        errorBorderColor = Color(0xFFEF4444),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF9FAFB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Adjustment Reason Selector Chips
                Text(
                    text = "Alasan Adjustment *",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                    color = Color(0xFF374151)
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(reasonOptions) { reason ->
                        val isSelected = adjustmentReason.equals(reason, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onAdjustmentReasonChanged(reason) },
                            shape = CircleShape,
                            color = if (isSelected) Color(0xFFF0FDF4) else Color(0xFFF3F4F6),
                            border = BorderStroke(1.dp, if (isSelected) Color(0xFF16A34A) else Color(0xFFE5E7EB))
                        ) {
                            Text(
                                text = reason,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) Color(0xFF16A34A) else Color(0xFF374151)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Optional Note
                Text(
                    text = "Catatan Opsional",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                    color = Color(0xFF374151)
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = adjustmentNote,
                    onValueChange = onAdjustmentNoteChanged,
                    placeholder = {
                        Text(
                            text = "Tambahkan catatan pendukung opname...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9CA3AF)
                        )
                    },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF16A34A),
                        unfocusedBorderColor = Color(0xFFE5E7EB),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF9FAFB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Action Buttons (Batal & Simpan)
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
                            val v = adjustmentValue.toIntOrNull()
                            if (v != null && v != 0) {
                                onSave()
                            } else {
                                isError = true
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
                            text = "Simpan Adjustment",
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

// Inventory Tab Switcher
@Composable
fun InventoryTabRow(
    selectedTab: InventoryTab,
    onTabSelected: (InventoryTab) -> Unit,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val isProductSelected = selectedTab == InventoryTab.PRODUCT_STOCK
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isProductSelected) Color(0xFF111827) else Color.Transparent)
                    .clickable { onTabSelected(InventoryTab.PRODUCT_STOCK) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Inventaris Produk",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isProductSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = if (isProductSelected) Color.White else Color(0xFF4B5563)
                )
            }

            val isRawSelected = selectedTab == InventoryTab.RAW_MATERIAL
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isRawSelected) Color(0xFF111827) else Color.Transparent)
                    .clickable { onTabSelected(InventoryTab.RAW_MATERIAL) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Bahan Baku (BOM)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isRawSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = if (isRawSelected) Color.White else Color(0xFF4B5563)
                )
            }
        }
    }
}

@Composable
fun RawMaterialItemCard(
    rawMaterial: com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = rawMaterial.stockStatus
    val (statusLabel, statusBg, statusTextColor) = when (status) {
        StockStatus.NORMAL -> Triple("Stok Normal", Color(0xFFECFDF5), Color(0xFF10B981))
        StockStatus.LOW -> Triple("Stok Menipis", Color(0xFFFFFBEB), Color(0xFFD97706))
        StockStatus.CRITICAL -> Triple("Stok Kritis", Color(0xFFFEF2F2), Color(0xFFF97316))
        StockStatus.OUT_OF_STOCK -> Triple("Stok Habis", Color(0xFFFEF2F2), Color(0xFFEF4444))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(statusBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = statusTextColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rawMaterial.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = Color(0xFF111827),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Satuan: ${rawMaterial.unit}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = Color(0xFF6B7280)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = statusBg,
                    border = BorderStroke(1.dp, statusTextColor.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = statusLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = statusTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val progress = if (rawMaterial.minStock > 0) {
                (rawMaterial.quantity / (rawMaterial.minStock * 3.0)).coerceIn(0.0, 1.0).toFloat()
            } else 0.5f

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = statusTextColor,
                trackColor = Color(0xFFF3F4F6)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${rawMaterial.quantity}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = if (rawMaterial.quantity <= 0) Color(0xFFEF4444) else Color(0xFF111827)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${rawMaterial.unit} (Min: ${rawMaterial.minStock})",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color(0xFF9CA3AF),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp),
                            color = Color(0xFF374151)
                        )
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFEE2E2)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RawMaterialDialog(
    isEdit: Boolean,
    name: String,
    unit: String,
    quantity: String,
    minStock: String,
    onNameChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onMinStockChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    isSaving: Boolean
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth(0.95f),
            shadowElevation = 16.dp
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
                                .background(Color(0xFFF3F4F6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = Color(0xFF111827),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = if (isEdit) "Edit Bahan Baku" else "Bahan Baku Baru",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = Color(0xFF111827)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Tutup", tint = Color(0xFF9CA3AF))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Nama Bahan Baku") },
                    placeholder = { Text("cth: Biji Kopi Arabika, Susu UHT") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF111827),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = unit,
                    onValueChange = onUnitChange,
                    label = { Text("Satuan Porsi / Ukuran") },
                    placeholder = { Text("cth: gram, ml, pcs, pack") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF111827),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = onQuantityChange,
                        label = { Text("Stok Fisik") },
                        placeholder = { Text("0") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF111827),
                            unfocusedBorderColor = Color(0xFFE5E7EB)
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = minStock,
                        onValueChange = onMinStockChange,
                        label = { Text("Min. Stok") },
                        placeholder = { Text("10") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF111827),
                            unfocusedBorderColor = Color(0xFFE5E7EB)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Batal", fontWeight = FontWeight.Bold, color = Color(0xFF4B5563))
                    }

                    Button(
                        onClick = onSave,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF111827),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text("Simpan", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// Previews
@Preview(showBackground = true, name = "Inventory Screen Light")
@Composable
fun PreviewInventoryScreenContent() {
    val sampleState = InventoryUiState(
        inventories = listOf(
            Inventory(id = "1", productId = "p1", productName = "Espresso Beans House Blend", category = "Kopi", currentStock = 45, minStock = 10, maxStock = 100, lastUpdated = "2 Jam lalu"),
            Inventory(id = "2", productId = "p2", productName = "Fresh Milk Pasteurized 1L", category = "Bahan Baku", currentStock = 4, minStock = 15, maxStock = 50, lastUpdated = "1 Jam lalu"),
            Inventory(id = "3", productId = "p3", productName = "Paper Cup Hot 12oz (Pack)", category = "Kemasan", currentStock = 0, minStock = 10, maxStock = 40, lastUpdated = "3 Hari lalu")
        )
    )

    InventoryScreenContent(
        uiState = sampleState,
        onBackClick = {},
        onTabSelected = {},
        onSearchQueryChange = {},
        onFilterStatusChange = {},
        onAdjustStockClick = {},
        onRefresh = {}
    )
}