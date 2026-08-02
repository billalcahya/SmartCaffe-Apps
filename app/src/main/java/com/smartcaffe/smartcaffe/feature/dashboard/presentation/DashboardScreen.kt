package com.smartcaffe.smartcaffe.feature.dashboard.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.text.style.TextOverflow
import com.smartcaffe.smartcaffe.core.ui.utils.toRupiahFormat
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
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
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.DashboardData
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.RecentTransaction
import com.smartcaffe.smartcaffe.feature.dashboard.domain.model.TopProduct
import java.io.File

// Defined Color Tokens matching specs exactly
private val PosBlack = Color(0xFF000000)
private val PosBackground = Color(0xFFF9F9F9)
private val PosSurface = Color(0xFFFFFFFF)
private val PosTextDark = Color(0xFF1A1C1C)
private val PosTextGrey = Color(0xFF71717A)
private val PosBorder = Color(0xFFE4E4E7)
private val PosGold = Color(0xFFFED488)
private val PosGreen = Color(0xFF009768)
private val PosRed = Color(0xFFBA1A1A)

@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    Scaffold(
        containerColor = PosBackground,
        topBar = {
            DashboardTopBar(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.refreshDashboard() }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val dashboardData = uiState.dashboardData
            when {
                uiState.isLoading -> LoadingScreen()
                uiState.errorMessage != null -> ErrorScreen(
                    message = uiState.errorMessage!!,
                    onRetry = { viewModel.loadDashboard() }
                )
                dashboardData == null -> EmptyScreen("Belum ada data dashboard")
                else -> PremiumDashboardContent(
                    dashboardData = dashboardData,
                    navController = navController
                )
            }
        }
    }
}

// 1. Top App Bar (~64dp height)
@Composable
fun DashboardTopBar(
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(2.dp, spotColor = Color.Black.copy(alpha = 0.04f)),
        color = PosSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Hamburger Menu + "Smart POS"
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { /* Open menu */ }) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = PosTextDark
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Smart POS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    color = PosTextDark
                )
            }

            // Right: Station info + Refresh + Profile Avatar
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onRefresh, enabled = !isRefreshing) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh API Data",
                        tint = PosTextDark
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Station 01",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = PosTextDark
                    )
                    Text(
                        text = "Premium Cafe",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp
                        ),
                        color = PosTextGrey
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, PosBorder, CircleShape)
                        .background(PosBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = PosTextDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

// Single Screen Main Scroll Content bound directly to API DashboardData
@Composable
fun PremiumDashboardContent(
    dashboardData: DashboardData,
    navController: NavController
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    // Extract dynamic KPI values from API data
    val salesValue = dashboardData.kpiCards.getOrNull(0)?.value ?: "Rp 0"
    val transactionsValue = dashboardData.kpiCards.getOrNull(1)?.value ?: "0"
    val itemsSoldValue = dashboardData.kpiCards.getOrNull(2)?.value ?: "0 Pcs"
    val lowStockCount = "${dashboardData.lowStockProducts.size} Produk"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 2. Welcome Section
        item {
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(400)) + slideInVertically(animationSpec = tween(400)) { -it / 3 }
            ) {
                Column {
                    Text(
                        text = "Welcome back, Admin.",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = PosTextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Here's what's happening at Premium Cafe today.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp
                        ),
                        color = PosTextGrey
                    )
                }
            }
        }

        // 3. KPI Bento Dashboard Cards (Bound to API data)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 1: Today's Sales
                    BentoKpiCard(
                        label = "TODAY'S SALES",
                        value = salesValue,
                        bottomText = "Hari ini",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        bottomTextColor = PosGreen,
                        modifier = Modifier.weight(1f)
                    )

                    // Card 2: Total Transactions
                    BentoKpiCard(
                        label = "TRANSACTIONS",
                        value = transactionsValue,
                        bottomText = "In-store",
                        icon = Icons.Default.Receipt,
                        bottomTextColor = PosTextGrey,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 3: Items Sold
                    BentoKpiCard(
                        label = "ITEMS SOLD",
                        value = itemsSoldValue,
                        bottomText = "Total Pcs",
                        icon = Icons.Default.Coffee,
                        bottomTextColor = PosTextGrey,
                        modifier = Modifier.weight(1f)
                    )

                    // Card 4: Low Stock Warning
                    LowStockBentoCard(
                        label = "LOW STOCK",
                        value = lowStockCount,
                        buttonText = "Restock Now",
                        onClick = { navController.navigate(Screen.ProductList.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Perlu Restock Products Section
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PERLU RESTOCK (${dashboardData.lowStockProducts.size})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.4.sp
                        ),
                        color = PosRed
                    )

                    Text(
                        text = "Ke Katalog Produk →",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PosTextDark,
                        modifier = Modifier.clickable {
                            navController.navigate(Screen.ProductList.route)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (dashboardData.lowStockProducts.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PosBorder, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PosSurface)
                    ) {
                        Text(
                            text = "Semua stok produk masih aman 👍",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(color = PosTextGrey)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        dashboardData.lowStockProducts.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, PosRed.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        navController.navigate(Screen.ProductList.route)
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PosRed.copy(alpha = 0.04f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PosTextDark
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (item.currentStock <= 0) "Stok Habis (0)" else "Sisa Stok: ${item.currentStock} Pcs",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = PosRed
                                            )
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = PosTextDark,
                                        modifier = Modifier.clickable {
                                            navController.navigate(Screen.ProductList.route)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Restock",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = Color.White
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

        // 5. Quick Action Section (1 Button per Row Vertical Layout)
        item {
            Column {
                Text(
                    text = "QUICK ACTIONS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.4.sp
                    ),
                    color = PosTextGrey,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionButton(
                        text = "New Order",
                        icon = Icons.Default.AddCircle,
                        isPrimary = true,
                        onClick = { navController.navigate(Screen.Pos.route) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    QuickActionButton(
                        text = "Add Product",
                        icon = Icons.Default.Inventory2,
                        isPrimary = false,
                        onClick = { navController.navigate(Screen.ProductList.route) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    QuickActionButton(
                        text = "View Reports",
                        icon = Icons.Default.Analytics,
                        isPrimary = false,
                        onClick = { navController.navigate(Screen.ReportDaily.route) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 5. Recent Transactions Section (Bound to API data)
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = PosTextDark
                    )

                    TextButton(onClick = { navController.navigate(Screen.TransactionHistory.route) }) {
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = PosTextDark
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (dashboardData.recentTransactions.isNotEmpty()) {
                        dashboardData.recentTransactions.take(5).forEach { transaction ->
                            val invoiceStr = if (transaction.id > 0) "#INV-${transaction.id}" else "#INV-1001"
                            RecentTransactionRow(
                                invoice = invoiceStr,
                                time = if (transaction.createdAt.isNotBlank()) transaction.createdAt else "Baru saja",
                                price = transaction.totalAmount.toRupiahFormat(),
                                status = "Completed",
                                itemCount = transaction.itemCount,
                                onClick = {
                                    navController.navigate(Screen.TransactionDetail.createRoute(transaction.id.toString()))
                                }
                            )
                        }
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, PosBorder, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PosSurface)
                        ) {
                            Text(
                                text = "Belum ada transaksi",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PosTextGrey
                            )
                        }
                    }
                }
            }
        }

        // 6. Best Seller Product Section (Bound to API data)
        item {
            Column {
                Text(
                    text = "Produk Terlaris",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = PosTextDark,
                    modifier = Modifier.padding(bottom = 14.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    if (dashboardData.topProducts.isNotEmpty()) {
                        itemsIndexed(dashboardData.topProducts) { index, product ->
                            BestSellerProductCard(
                                rank = index + 1,
                                name = product.name,
                                subtitle = "${product.salesCount} Terjual",
                                price = if (product.price > 0) product.price.toRupiahFormat() else "Rp 25.000",
                                imageUrl = product.imageUrl
                            )
                        }
                    } else {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, PosBorder, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PosSurface)
                            ) {
                                Text(
                                    text = "Belum ada data produk terlaris",
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PosTextGrey
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// KPI Bento Card Composable
@Composable
fun BentoKpiCard(
    label: String,
    value: String,
    bottomText: String,
    icon: ImageVector,
    bottomTextColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, PosBorder, RoundedCornerShape(16.dp))
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PosSurface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.0.sp
                ),
                color = PosTextGrey
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    letterSpacing = (-0.5).sp
                ),
                color = PosTextDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = bottomTextColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = bottomText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = bottomTextColor
                )
            }
        }
    }
}

// Low Stock Bento Card (Special Red Translucent Styling)
@Composable
fun LowStockBentoCard(
    label: String,
    value: String,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, PosRed.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PosRed.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.0.sp
                ),
                color = PosRed
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                ),
                color = PosRed
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = PosRed,
                modifier = Modifier.clickable { onClick() }
            ) {
                Text(
                    text = buttonText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}

// Quick Action Large Button with Spring Touch Scale
@Composable
fun QuickActionButton(
    text: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ButtonScale"
    )

    Box(
        modifier = modifier
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        if (isPrimary) {
            Button(
                onClick = onClick,
                interactionSource = interactionSource,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PosBlack,
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        } else {
            OutlinedButton(
                onClick = onClick,
                interactionSource = interactionSource,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PosBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PosTextDark
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = PosTextDark)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

// Recent Transaction Row Composable
@Composable
fun RecentTransactionRow(
    invoice: String,
    time: String,
    price: String,
    status: String,
    itemCount: Int = 1,
    onClick: () -> Unit = {}
) {
    val isCompleted = status.equals("Completed", ignoreCase = true) || status.equals("Sukses", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PosBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PosSurface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left section: Icon + Invoice & Details with weight(1f) to prevent text squeezing!
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF4F4F5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = PosTextDark,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = invoice,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = PosTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$itemCount Item • $time",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp
                        ),
                        color = PosTextGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right section: Price & Status Badge aligned cleanly to the end
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = price,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = PosTextDark,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isCompleted) PosGreen.copy(alpha = 0.12f) else PosGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (isCompleted) PosGreen.copy(alpha = 0.4f) else PosGold)
                ) {
                    Text(
                        text = if (isCompleted) "Selesai" else "Pending",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = if (isCompleted) PosGreen else PosTextDark
                    )
                }
            }
        }
    }
}

// Best Seller Product Card Composable
@Composable
fun BestSellerProductCard(
    rank: Int,
    name: String,
    subtitle: String,
    price: String,
    imageUrl: String?
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .border(1.dp, PosBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PosSurface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Color(0xFFF4F4F5))
            ) {
                if (!imageUrl.isNullOrBlank() && (imageUrl.startsWith("http://") || imageUrl.startsWith("https://"))) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (!imageUrl.isNullOrBlank() && File(imageUrl).exists()) {
                    AsyncImage(
                        model = File(imageUrl),
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFE4E4E7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Coffee,
                            contentDescription = null,
                            tint = PosTextGrey,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Rank Badge (#1 Terlaris, #2 Terlaris)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = PosBlack,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = PosGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "#$rank Terlaris",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                // Floating Price Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = PosGold,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = price,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = PosTextDark
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = PosTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = PosGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = PosGreen
                    )
                }
            }
        }
    }
}