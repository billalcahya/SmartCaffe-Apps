package com.smartcaffe.smartcaffe.feature.transaction.presentation.pos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TableBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.smartcaffe.smartcaffe.core.ui.theme.CoffeePrimary
import com.smartcaffe.smartcaffe.core.ui.utils.toRupiahFormat
import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CartItem

// Pure High-Contrast Monochromatic Palette (Raycast / Apple Minimalist Style)
private val PosBackground = Color(0xFFFAFAFA)
private val PosSurface = Color(0xFFFFFFFF)
private val PosSurfaceVariant = Color(0xFFF4F4F5)
private val PosTextDark = Color(0xFF09090B)
private val PosTextGrey = Color(0xFF71717A)
private val PosBorder = Color(0xFFE4E4E7)

data class CategoryChipItem(
    val id: String?,
    val name: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    navController: NavController,
    viewModel: PosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
        viewModel.loadProducts()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    val gridState = rememberLazyGridState()

    // Scroll back to top (item 0) automatically when category filter or search query changes
    LaunchedEffect(uiState.selectedCategoryId, uiState.searchQuery) {
        gridState.scrollToItem(0)
    }

    // Combine "Semua" with dynamic categories fetched from API
    val categoryChips = remember(uiState.categories) {
        val list = mutableListOf(CategoryChipItem(id = null, name = "Semua"))
        uiState.categories.forEach { cat ->
            list.add(CategoryChipItem(id = cat.id, name = cat.name))
        }
        list
    }

    Scaffold(
        containerColor = PosBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            PosTopAppBar(
                cashierName = uiState.cashierName,
                onMenuClick = { /* Navigation menu */ }
            )
        }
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

                // Large 24dp Rounded Search Field
                PosSearchField(
                    searchQuery = uiState.searchQuery,
                    onSearchChanged = viewModel::onSearchChanged
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Dynamic Category Chips Row (Loaded from API)
                CategoryChipsRow(
                    categories = categoryChips,
                    selectedCategoryId = uiState.selectedCategoryId,
                    onCategorySelected = { chip ->
                        viewModel.selectCategory(chip.id, chip.name)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Product Grid Area
                when {
                    uiState.isLoadingProducts && uiState.products.isEmpty() -> LoadingScreen()
                    uiState.errorMessage != null && uiState.products.isEmpty() -> ErrorScreen(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.loadProducts() }
                    )
                    uiState.products.isEmpty() -> EmptyScreen(message = "Produk tidak ditemukan")
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 165.dp),
                            state = gridState,
                            contentPadding = PaddingValues(bottom = 180.dp), // Lifted bottom padding to prevent overlap with floating cart bar
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.products, key = { it.id }) { product ->
                                val cartQuantity = uiState.cart[product.id]?.quantity ?: 0
                                val isFav = uiState.favoriteProductIds.contains(product.id)

                                CommercialProductCard(
                                    product = product,
                                    cartQuantity = cartQuantity,
                                    isFavorite = isFav,
                                    onAddToCart = { viewModel.addToCart(product) },
                                    onUpdateQuantity = { qty -> viewModel.updateCartItemQuantity(product.id, qty) },
                                    onToggleFavorite = { viewModel.toggleFavorite(product.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Floating Bottom Order Bar — ELEVATED ABOVE BOTTOM NAVBAR (bottom = 100.dp)
            AnimatedVisibility(
                visible = uiState.cartItemCount > 0,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 20.dp, end = 20.dp, bottom = 100.dp) // Lifted cleanly above the 68dp navbar!
            ) {
                FloatingCartBar(
                    totalItems = uiState.totalItems,
                    totalPrice = uiState.grandTotal.toRupiahFormat(),
                    onReviewOrder = { viewModel.openOrderBottomSheet() }
                )
            }
        }
    }

    // SCREEN 2 — CURRENT ORDER Modal Bottom Sheet
    if (uiState.showOrderBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.closeOrderBottomSheet() },
            sheetState = sheetState,
            containerColor = PosSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CurrentOrderContent(
                uiState = uiState,
                onClose = { viewModel.closeOrderBottomSheet() },
                onUpdateQuantity = viewModel::updateCartItemQuantity,
                onRemoveItem = viewModel::removeFromCart,
                onOpenEditOrderDialog = { viewModel.openEditOrderDialog() },
                onProceedToPayment = {
                    viewModel.closeOrderBottomSheet()
                    navController.navigate(Screen.Checkout.route)
                }
            )
        }
    }

    // Interactive Edit Order & Customer Details Dialog
    if (uiState.showEditOrderDialog) {
        EditOrderDetailsDialog(
            currentCustomerName = uiState.customerName,
            currentTableName = uiState.tableName,
            currentOrderType = uiState.orderType,
            onDismiss = { viewModel.closeEditOrderDialog() },
            onSave = { name, type, table, orderType ->
                viewModel.updateOrderDetails(name, type, table, orderType)
            }
        )
    }
}

// Top App Bar — Monochrome Style
@Composable
fun PosTopAppBar(
    cashierName: String,
    onMenuClick: () -> Unit
) {
    Surface(
        color = PosSurface,
        border = BorderStroke(1.dp, PosBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = PosTextDark
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PosTextDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PointOfSale,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Smart Cafe POS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = PosTextDark
                    )
                    Text(
                        text = "Sat, 01 Aug • Shift Pagi",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp
                        ),
                        color = PosTextGrey
                    )
                }
            }

            // Cashier Badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PosSurfaceVariant,
                border = BorderStroke(1.dp, PosBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(CoffeePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cashierName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PosTextDark
                    )
                }
            }
        }
    }
}

// 24dp Rounded Search Field
@Composable
fun PosSearchField(
    searchQuery: String,
    onSearchChanged: (String) -> Unit
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChanged,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Search menu...",
                style = MaterialTheme.typography.bodyMedium.copy(color = PosTextGrey)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = PosTextGrey
            )
        },
        trailingIcon = {
            if (searchQuery.isNotBlank()) {
                IconButton(onClick = { onSearchChanged("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear",
                        tint = PosTextGrey
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PosSurface,
            unfocusedContainerColor = PosSurface,
            focusedBorderColor = PosTextDark,
            unfocusedBorderColor = PosBorder
        )
    )
}

// Dynamic Category Chips Row (Loaded from API)
@Composable
fun CategoryChipsRow(
    categories: List<CategoryChipItem>,
    selectedCategoryId: String?,
    onCategorySelected: (CategoryChipItem) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories, key = { it.id ?: "all" }) { chip ->
            val isSelected = (selectedCategoryId == chip.id) || (selectedCategoryId == null && chip.id == null)

            val animatedBg by animateColorAsState(
                targetValue = if (isSelected) PosTextDark else PosSurface,
                animationSpec = tween(durationMillis = 200),
                label = "ChipBg"
            )

            val animatedTextColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else PosTextDark,
                animationSpec = tween(durationMillis = 200),
                label = "ChipTextColor"
            )

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onCategorySelected(chip) },
                shape = RoundedCornerShape(20.dp),
                color = animatedBg,
                border = BorderStroke(1.dp, if (isSelected) PosTextDark else PosBorder),
                shadowElevation = if (isSelected) 3.dp else 0.dp
            ) {
                Text(
                    text = chip.name,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = animatedTextColor
                )
            }
        }
    }
}

// Full Catalog-Style Product Card for POS
@Composable
fun CommercialProductCard(
    product: Product,
    cartQuantity: Int,
    isFavorite: Boolean,
    onAddToCart: () -> Unit,
    onUpdateQuantity: (Int) -> Unit,
    onToggleFavorite: () -> Unit
) {
    val isOutOfStock = product.stock <= 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = Color.Black.copy(alpha = 0.10f),
                ambientColor = Color.Black.copy(alpha = 0.04f)
            )
            .border(1.dp, PosBorder, RoundedCornerShape(22.dp))
            .clickable(enabled = !isOutOfStock) {
                onAddToCart()
            },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PosSurfaceVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Full Card Cover Image
            if (!product.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF27272A)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Coffee,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            // 2. Rich Dark Gradient Overlay (Same as Product Catalog)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            // 3. Top-Left Glassmorphic Category Tag
            val categoryLabel = product.categoryName.ifBlank { "Menu" }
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
                    text = categoryLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White
                )
            }

            // 4. Top-Right Glassmorphic Favorite Button
            Box(
                modifier = Modifier
                    .padding(10.dp)
                    .align(Alignment.TopEnd)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                    .clickable { onToggleFavorite() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color(0xFFEF4444) else Color.White.copy(alpha = 0.80f),
                    modifier = Modifier.size(16.dp)
                )
            }

            // 5. Out-of-Stock Translucent Overlay
            if (isOutOfStock) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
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

            // 6. Bottom Content Portion (Overlaid on Dark Gradient)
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
                    PosProductStockBadge(stock = product.stock)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // POS Action Button / Quantity Stepper Bar
                if (cartQuantity <= 0) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isOutOfStock, onClick = onAddToCart),
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isOutOfStock) Color.White else Color.White.copy(alpha = 0.3f),
                        contentColor = CoffeePrimary
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Tambah",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onUpdateQuantity(cartQuantity - 1) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = null, tint = CoffeePrimary, modifier = Modifier.size(16.dp))
                        }

                        Text(
                            text = "$cartQuantity",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = CoffeePrimary
                        )

                        IconButton(
                            onClick = { onUpdateQuantity(cartQuantity + 1) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = CoffeePrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PosProductStockBadge(stock: Int) {
    val (dotColor, text) = when {
        stock <= 0 -> Pair(
            Color(0xFFEF4444),
            "Habis"
        )
        stock <= 5 -> Pair(
            Color(0xFFF59E0B),
            "Sisa $stock"
        )
        else -> Pair(
            Color(0xFF22C55E),
            "Stok $stock"
        )
    }

    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.55f),
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.20f)),
        modifier = Modifier.clip(CircleShape)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color.White
            )
        }
    }
}

// Floating Cart Bar — Pitch Black Monochromatic Dock
@Composable
fun FloatingCartBar(
    totalItems: Int,
    totalPrice: String,
    onReviewOrder: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CoffeePrimary,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "$totalItems Items",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFFA1A1AA),
                            fontSize = 12.sp
                        )
                    )
                    Text(
                        text = totalPrice,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 17.sp
                        )
                    )
                }
            }

            Button(
                onClick = onReviewOrder,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = CoffeePrimary
                )
            ) {
                Text(
                    text = "Review Order",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// SCREEN 2 — CURRENT ORDER Content (Modal Bottom Sheet)
@Composable
fun CurrentOrderContent(
    uiState: PosUiState,
    onClose: () -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onOpenEditOrderDialog: () -> Unit,
    onProceedToPayment: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Current Order",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    ),
                    color = PosTextDark
                )
                Text(
                    text = "${uiState.cashierName} • ${uiState.tableName} • 14:20",
                    style = MaterialTheme.typography.bodySmall.copy(color = PosTextGrey)
                )
            }

            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = PosTextDark)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Customer & Table Information Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PosBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PosSurfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CoffeePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.TableBar, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "${uiState.customerName} (${uiState.customerType})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PosTextDark
                        )
                        Text(
                            text = "${uiState.tableName} • ${uiState.guestCount} Tamu • ${uiState.orderType}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                            color = PosTextGrey
                        )
                    }
                }

                IconButton(onClick = onOpenEditOrderDialog) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = PosTextDark, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Order Item List
        Text(
            text = "Items (${uiState.cartItemCount})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
            color = PosTextDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(uiState.cart.values.toList(), key = { it.productId }) { item ->
                OrderItemCard(
                    item = item,
                    onUpdateQuantity = { qty -> onUpdateQuantity(item.productId, qty) },
                    onRemove = { onRemoveItem(item.productId) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider(color = PosBorder)

        Spacer(modifier = Modifier.height(16.dp))

        // Payment Summary Breakdown
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryRow(label = "Subtotal", value = uiState.subtotal.toRupiahFormat())
            if (uiState.discount > 0) {
                SummaryRow(label = "Diskon", value = "-${uiState.discount.toRupiahFormat()}", isHighlight = true)
            }
            SummaryRow(label = "Pajak PB1 (10%)", value = uiState.tax.toRupiahFormat())
            SummaryRow(label = "Biaya Layanan (5%)", value = uiState.serviceCharge.toRupiahFormat())

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Grand Total",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    color = PosTextDark
                )
                Text(
                    text = uiState.grandTotal.toRupiahFormat(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    ),
                    color = PosTextDark
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Single Full-Width Primary Action Button: Proceed to Payment
        Button(
            onClick = onProceedToPayment,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoffeePrimary, contentColor = Color.White)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Proceed to Payment",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun OrderItemCard(
    item: CartItem,
    onUpdateQuantity: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PosBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PosSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PosSurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Coffee, contentDescription = null, tint = PosTextDark, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = item.productName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                        color = PosTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.price.toRupiahFormat()} x ${item.quantity}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = PosTextGrey
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PosSurfaceVariant)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onUpdateQuantity(item.quantity - 1) }, modifier = Modifier.size(26.dp)) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = null, tint = PosTextDark, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = "${item.quantity}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(onClick = { onUpdateQuantity(item.quantity + 1) }, modifier = Modifier.size(26.dp)) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = PosTextDark, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), color = PosTextGrey)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 14.sp
            ),
            color = PosTextDark
        )
    }
}

@Composable
fun EditOrderDetailsDialog(
    currentCustomerName: String,
    currentTableName: String,
    currentOrderType: String,
    onDismiss: () -> Unit,
    onSave: (customerName: String, customerType: String, tableName: String, orderType: String) -> Unit
) {
    var name by remember { androidx.compose.runtime.mutableStateOf(currentCustomerName) }
    var table by remember { androidx.compose.runtime.mutableStateOf(currentTableName) }
    var selectedOrderType by remember { androidx.compose.runtime.mutableStateOf(currentOrderType) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Detail Pesanan",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = PosTextDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Tipe Pesanan",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = PosTextGrey
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val orderTypes = listOf("Dine In", "Take Away")
                    orderTypes.forEach { type ->
                        val isSelected = selectedOrderType == type
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedOrderType = type },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) PosTextDark else PosSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) PosTextDark else PosBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = type,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) Color.White else PosTextDark
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Pelanggan") },
                    placeholder = { Text("Pelanggan General / Budi") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedOrderType == "Dine In") {
                    OutlinedTextField(
                        value = table,
                        onValueChange = { table = it },
                        label = { Text("Nomor Meja") },
                        placeholder = { Text("Meja 01 / Meja 04") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.ifBlank { "Pelanggan General" },
                        if (name.contains("VIP", ignoreCase = true)) "VIP Guest" else "Reguler",
                        if (selectedOrderType == "Dine In") table.ifBlank { "Meja 01" } else "Takeaway",
                        selectedOrderType
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PosTextDark, contentColor = Color.White)
            ) {
                Text(text = "Simpan", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Batal", color = PosTextDark)
            }
        },
        containerColor = PosSurface,
        shape = RoundedCornerShape(24.dp)
    )
}