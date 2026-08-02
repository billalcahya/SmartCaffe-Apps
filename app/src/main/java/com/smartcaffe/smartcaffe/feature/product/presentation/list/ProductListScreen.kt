package com.smartcaffe.smartcaffe.feature.product.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.smartcaffe.smartcaffe.core.navigation.Screen
import com.smartcaffe.smartcaffe.core.ui.components.EmptyScreen
import com.smartcaffe.smartcaffe.core.ui.components.ErrorScreen
import com.smartcaffe.smartcaffe.core.ui.components.LoadingScreen
import com.smartcaffe.smartcaffe.core.ui.components.SmartCafeTopBar
import com.smartcaffe.smartcaffe.core.ui.theme.CharcoalTextMuted
import com.smartcaffe.smartcaffe.core.ui.theme.CharcoalTextPrimary
import com.smartcaffe.smartcaffe.core.ui.theme.CharcoalTextSecondary
import com.smartcaffe.smartcaffe.core.ui.theme.CoffeePrimary
import com.smartcaffe.smartcaffe.core.ui.theme.StatusInStockBg
import com.smartcaffe.smartcaffe.core.ui.theme.StatusInStockText
import com.smartcaffe.smartcaffe.core.ui.theme.StatusLowStockBg
import com.smartcaffe.smartcaffe.core.ui.theme.StatusLowStockText
import com.smartcaffe.smartcaffe.core.ui.theme.StatusOutOfStockBg
import com.smartcaffe.smartcaffe.core.ui.theme.StatusOutOfStockText
import com.smartcaffe.smartcaffe.core.ui.theme.WarmBackground
import com.smartcaffe.smartcaffe.core.ui.theme.WarmBorder
import com.smartcaffe.smartcaffe.core.ui.theme.WarmSurface
import com.smartcaffe.smartcaffe.core.ui.theme.WarmSurfaceVariant
import com.smartcaffe.smartcaffe.core.ui.utils.toRupiahFormat
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product

@Composable
fun ProductListScreen(
    navController: NavController,
    viewModel: ProductListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WarmBackground,
        topBar = { SmartCafeTopBar("Katalog Produk") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.ProductForm.createRoute()) },
                containerColor = CoffeePrimary,
                contentColor = WarmSurface,
                shape = RoundedCornerShape(24.dp),
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                ),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Produk",
                        tint = WarmSurface
                    )
                },
                text = {
                    Text(
                        text = "Tambah Produk",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                },
                modifier = Modifier.padding(bottom = 85.dp)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.products.isEmpty() -> LoadingScreen()
                uiState.errorMessage != null && uiState.products.isEmpty() -> ErrorScreen(
                    message = uiState.errorMessage!!,
                    onRetry = { viewModel.loadProducts() }
                )
                else -> ProductListContent(
                    uiState = uiState,
                    onSearchChanged = viewModel::onSearchChanged,
                    onCategorySelected = viewModel::onCategorySelected,
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductForm.createRoute(productId))
                    },
                    onManageCategoriesClick = {
                        navController.navigate(Screen.CategoryList.route)
                    },
                    onLoadMore = viewModel::loadMore,
                    onDeleteProduct = viewModel::deleteProduct,
                    onRestockProduct = viewModel::openRestockDialog
                )
            }

            // Interactive Restock Dialog
            val targetProduct = uiState.restockProductTarget
            if (targetProduct != null) {
                RestockDialog(
                    product = targetProduct,
                    onDismiss = { viewModel.closeRestockDialog() },
                    onConfirmRestock = { quantity ->
                        viewModel.restockProduct(targetProduct, quantity)
                    }
                )
            }
        }
    }
}

@Composable
fun ProductListContent(
    uiState: ProductListUiState,
    onSearchChanged: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onProductClick: (String) -> Unit,
    onManageCategoriesClick: () -> Unit,
    onLoadMore: () -> Unit,
    onDeleteProduct: (String) -> Unit,
    onRestockProduct: (com.smartcaffe.smartcaffe.feature.product.domain.model.Product) -> Unit
) {
    val gridState = rememberLazyGridState()

    // Scroll back to top automatically whenever category filter or search query changes
    LaunchedEffect(uiState.selectedCategoryId, uiState.searchQuery) {
        gridState.scrollToItem(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBackground)
    ) {
        // 1. Premium Search Bar Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        spotColor = Color.Black.copy(alpha = 0.04f),
                        ambientColor = Color.Black.copy(alpha = 0.02f)
                    ),
                shape = CircleShape,
                color = WarmSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, WarmBorder)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChanged,
                    placeholder = {
                        Text(
                            text = "Cari nama produk, SKU, atau deskripsi...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalTextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search Icon",
                            tint = CharcoalTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus Pencarian",
                                    tint = CharcoalTextSecondary,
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
                        focusedTextColor = CharcoalTextPrimary,
                        unfocusedTextColor = CharcoalTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 2. Horizontal Category Filter Pills Section
        CategoryFilterRow(
            categories = uiState.categories,
            selectedCategoryId = uiState.selectedCategoryId,
            onCategorySelected = onCategorySelected,
            onManageCategoriesClick = onManageCategoriesClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Products Grid Section / Empty State
        if (uiState.products.isEmpty() && !uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                EmptyScreen("Tidak ada produk ditemukan")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 140.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.products,
                    key = { it.id }
                ) { product ->
                    ProductCardItem(
                        product = product,
                        onClick = { onProductClick(product.id) },
                        onDelete = { onDeleteProduct(product.id) },
                        onRestock = { onRestockProduct(product) }
                    )
                }

                // Load more indicator
                if (uiState.isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = CoffeePrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        LaunchedEffect(Unit) {
                            onLoadMore()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryFilterRow(
    categories: List<Category>,
    selectedCategoryId: String?,
    onCategorySelected: (String?) -> Unit,
    onManageCategoriesClick: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // "Semua" Pill Option
        item {
            CategoryPillItem(
                title = "Semua",
                isSelected = selectedCategoryId == null,
                onClick = { onCategorySelected(null) }
            )
        }

        // Dynamic API Category Pills
        items(categories) { category ->
            CategoryPillItem(
                title = category.name,
                isSelected = selectedCategoryId == category.id,
                onClick = { onCategorySelected(category.id) }
            )
        }

        // "Kelola Kategori" Pill Option
        item {
            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onManageCategoriesClick),
                shape = CircleShape,
                color = WarmSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, WarmBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "⚙️ Kelola Kategori",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = CoffeePrimary
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryPillItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) CoffeePrimary else WarmSurfaceVariant
    val textColor = if (isSelected) WarmSurface else CharcoalTextPrimary
    val borderColor = if (isSelected) CoffeePrimary else WarmBorder

    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = 0.3.sp
                ),
                color = textColor
            )
        }
    }
}

@Composable
fun ProductCardItem(
    product: Product,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onRestock: () -> Unit
) {
    val isOutOfStock = product.stock <= 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(235.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = Color.Black.copy(alpha = 0.10f),
                ambientColor = Color.Black.copy(alpha = 0.04f)
            )
            .border(1.dp, WarmBorder, RoundedCornerShape(22.dp)),
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full Card Cover Image
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Rich Dark Gradient Overlay (Darkens lower half for crisp readability)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.90f)
                            )
                        )
                    )
            )

            // Top-Left Category Glassmorphism Tag
            if (product.categoryName.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = product.categoryName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                }
            }

            // Top-Right Delete Action Button
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.TopEnd)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.50f))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus Produk",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }

            // Out-of-Stock Translucent Overlay
            if (isOutOfStock) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.50f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.80f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                        contentColor = Color.White
                    ) {
                        Text(
                            text = "Habis",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Bottom Content Portion (Overlaid on Dark Gradient)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                // Product Name (Prominent Crisp White)
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Price Tag & Stock Badge Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.price.toRupiahFormat(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        ),
                        color = Color.White
                    )

                    // Glassmorphic Stock Badge Indicator
                    ProductStockBadge(stock = product.stock)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Full-Width Crisp White Restock Button at Bottom
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onRestock),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    contentColor = CoffeePrimary
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = CoffeePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Restock Stok",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            ),
                            color = CoffeePrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductStockBadge(stock: Int) {
    val (dotColor, text) = when {
        stock <= 0 -> Pair(
            Color(0xFFEF4444), // Red Dot
            "Habis"
        )
        stock <= 10 -> Pair(
            Color(0xFFF59E0B), // Amber Dot
            "Sisa $stock"
        )
        else -> Pair(
            Color(0xFF22C55E), // Emerald Green Dot
            "Stok $stock"
        )
    }

    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.50f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
        modifier = Modifier.clip(CircleShape)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            // Sleek Thin Indicator Dot
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )

            Spacer(modifier = Modifier.width(5.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 0.2.sp
                ),
                color = Color.White
            )
        }
    }
}

@Composable
fun RestockDialog(
    product: com.smartcaffe.smartcaffe.feature.product.domain.model.Product,
    onDismiss: () -> Unit,
    onConfirmRestock: (Int) -> Unit
) {
    var quantityText by remember { androidx.compose.runtime.mutableStateOf("10") }
    val currentStock = product.stock
    val additionalQty = quantityText.toIntOrNull() ?: 0
    val newTotalStock = currentStock + additionalQty

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AddBox,
                    contentDescription = null,
                    tint = CoffeePrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Restock Stok Produk",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = CharcoalTextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = CharcoalTextPrimary
                )

                // Current & New Stock info card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarmSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Stok Saat Ini", style = MaterialTheme.typography.labelSmall, color = CharcoalTextMuted)
                            Text("$currentStock", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CharcoalTextPrimary)
                        }

                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = CharcoalTextMuted, modifier = Modifier.size(16.dp))

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Stok Baru", style = MaterialTheme.typography.labelSmall, color = CharcoalTextMuted)
                            Text("$newTotalStock", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = CoffeePrimary)
                        }
                    }
                }

                // Quick Add Quantity Chips
                Text("Pilih Jumlah Cepat", style = MaterialTheme.typography.labelMedium, color = CharcoalTextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 20, 50).forEach { qty ->
                        val isSelected = quantityText == qty.toString()
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { quantityText = qty.toString() },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) CoffeePrimary else WarmSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) CoffeePrimary else WarmBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+$qty",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) Color.White else CharcoalTextPrimary
                                )
                            }
                        }
                    }
                }

                // Custom Input
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 4) {
                            quantityText = input
                        }
                    },
                    label = { Text("Jumlah Restock Tambahan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmRestock(additionalQty) },
                enabled = additionalQty > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoffeePrimary, contentColor = Color.White)
            ) {
                Text("Restock Sekarang", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Batal", color = CharcoalTextPrimary)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
}