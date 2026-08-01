package com.smartcaffe.smartcaffe.feature.transaction.presentation.pos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smartcaffe.smartcaffe.core.navigation.Screen
import com.smartcaffe.smartcaffe.core.ui.theme.CoffeePrimary
import com.smartcaffe.smartcaffe.core.ui.utils.toRupiahFormat

// Pure High-Contrast Monochromatic Palette (Raycast / Apple Minimalist Style)
private val PosBackground = Color(0xFFFAFAFA)
private val PosSurface = Color(0xFFFFFFFF)
private val PosSurfaceVariant = Color(0xFFF4F4F5)
private val PosTextDark = Color(0xFF09090B)
private val PosTextGrey = Color(0xFF71717A)
private val PosBorder = Color(0xFFE4E4E7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navController: NavController,
    viewModel: PosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = PosBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CheckoutTopAppBar(
                cashierName = uiState.cashierName,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            // Sticky Bottom Payment Completion Button
            Surface(
                color = PosSurface,
                border = BorderStroke(1.dp, PosBorder),
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.completePayment {
                                navController.navigate(Screen.PaymentSuccess.route) {
                                    popUpTo(Screen.Checkout.route) { inclusive = true }
                                }
                            }
                        },
                        enabled = uiState.isPaymentSufficient && !uiState.isProcessing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoffeePrimary,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFE4E4E7),
                            disabledContentColor = PosTextGrey
                        )
                    ) {
                        if (uiState.isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Complete Payment (${uiState.grandTotal.toRupiahFormat()})",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Payment Summary Card
            PaymentSummaryCard(uiState = uiState)

            // 2. Selectable Payment Method Cards
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                ),
                color = PosTextDark
            )

            val paymentMethods = listOf(
                PaymentMethodOption("Cash", "Tunai", Icons.Default.Money),
                PaymentMethodOption("QRIS", "Scan QR", Icons.Default.QrCodeScanner)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                paymentMethods.forEach { option ->
                    PaymentMethodCard(
                        option = option,
                        isSelected = uiState.paymentMethod.equals(option.id, ignoreCase = true),
                        onSelect = { viewModel.setPaymentMethod(option.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Cash Payment Amount Input (Shown ONLY if Cash)
            AnimatedVisibility(
                visible = uiState.paymentMethod == "Cash",
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Payment Amount",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = PosTextDark
                    )

                    // Native Numeric Keyboard OutlinedTextField
                    OutlinedTextField(
                        value = uiState.paidAmountText,
                        onValueChange = { input -> viewModel.onPaidAmountChanged(input) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Enter payment amount",
                                style = MaterialTheme.typography.titleMedium.copy(color = PosTextGrey)
                            )
                        },
                        leadingIcon = {
                            Text(
                                text = "Rp ",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = PosTextDark
                                ),
                                modifier = Modifier.padding(start = 16.dp, end = 4.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PosSurface,
                            unfocusedContainerColor = PosSurface,
                            focusedBorderColor = PosTextDark,
                            unfocusedBorderColor = PosBorder
                        ),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = PosTextDark
                        )
                    )

                    // Quick Amount Chips
                    val exactGrandTotalRounded = kotlin.math.ceil(uiState.grandTotal).toLong()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickAmountChip(
                            label = "Pas (${exactGrandTotalRounded.toDouble().toRupiahFormat()})",
                            onClick = { viewModel.setQuickAmount(exactGrandTotalRounded.toDouble()) },
                            modifier = Modifier.weight(1.3f)
                        )
                        QuickAmountChip(
                            label = "50rb",
                            onClick = { viewModel.setQuickAmount(50000.0) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickAmountChip(
                            label = "100rb",
                            onClick = { viewModel.setQuickAmount(100000.0) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickAmountChip(
                            label = "200rb",
                            onClick = { viewModel.setQuickAmount(200000.0) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickAmountChip(
                            label = "Clear",
                            onClick = { viewModel.setQuickAmount(null) },
                            modifier = Modifier.weight(0.8f),
                            isDanger = true
                        )
                    }

                    // Change Indicator
                    if (uiState.numericPaidAmount > 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (uiState.isPaymentSufficient) PosSurfaceVariant else Color(0xFFFEE2E2),
                            border = BorderStroke(1.dp, if (uiState.isPaymentSufficient) PosTextDark else Color(0xFFEF4444))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (uiState.isPaymentSufficient) "Kembalian" else "Kurang",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (uiState.isPaymentSufficient) PosTextDark else Color(0xFF991B1B)
                                )
                                Text(
                                    text = if (uiState.isPaymentSufficient) uiState.changeAmount.toRupiahFormat() else (uiState.grandTotal - uiState.numericPaidAmount).toRupiahFormat(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (uiState.isPaymentSufficient) PosTextDark else Color(0xFFEF4444)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Order & Customer Info Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PosBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PosSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Order Information",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PosTextDark
                    )
                    HorizontalDivider(color = PosBorder)
                    InfoRow("Invoice", "#INV-20260801-001")
                    InfoRow("Customer", "${uiState.customerName} (${uiState.customerType})")
                    InfoRow("Table / Guest", "${uiState.tableName} • ${uiState.guestCount} Guests")
                    InfoRow("Cashier", uiState.cashierName)
                    InfoRow("Order Type", uiState.orderType)
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun CheckoutTopAppBar(
    cashierName: String,
    onBackClick: () -> Unit
) {
    Surface(
        color = PosSurface,
        border = BorderStroke(1.dp, PosBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PosTextDark)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Checkout",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 20.sp),
                    color = PosTextDark
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(CoffeePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = cashierName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = PosTextDark
                )
            }
        }
    }
}

@Composable
fun PaymentSummaryCard(uiState: PosUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PosBorder, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PosSurface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Order (${uiState.totalItems} items)",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PosTextGrey)
                )
                Text(
                    text = uiState.subtotal.toRupiahFormat(),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = PosTextDark
                )
            }

            if (uiState.discount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Discount", style = MaterialTheme.typography.bodyMedium.copy(color = PosTextGrey))
                    Text(text = "-${uiState.discount.toRupiahFormat()}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = PosTextDark))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Tax (10%)", style = MaterialTheme.typography.bodyMedium.copy(color = PosTextGrey))
                Text(text = uiState.tax.toRupiahFormat(), style = MaterialTheme.typography.bodyMedium.copy(color = PosTextDark))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Service Charge (5%)", style = MaterialTheme.typography.bodyMedium.copy(color = PosTextGrey))
                Text(text = uiState.serviceCharge.toRupiahFormat(), style = MaterialTheme.typography.bodyMedium.copy(color = PosTextDark))
            }

            HorizontalDivider(color = PosBorder, modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Grand Total",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp),
                    color = PosTextDark
                )
                Text(
                    text = uiState.grandTotal.toRupiahFormat(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp),
                    color = PosTextDark
                )
            }
        }
    }
}

data class PaymentMethodOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun PaymentMethodCard(
    option: PaymentMethodOption,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedBg by animateColorAsState(
        targetValue = if (isSelected) PosTextDark else PosSurface,
        animationSpec = tween(200),
        label = "BgColor"
    )

    val animatedBorder by animateColorAsState(
        targetValue = if (isSelected) PosTextDark else PosBorder,
        animationSpec = tween(200),
        label = "BorderColor"
    )

    Card(
        modifier = modifier
            .height(95.dp)
            .border(1.dp, animatedBorder, RoundedCornerShape(20.dp))
            .clickable { onSelect() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = animatedBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) Color.White.copy(alpha = 0.20f) else PosSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else PosTextDark,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = option.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = if (isSelected) Color.White else PosTextDark
            )
        }
    }
}

@Composable
fun QuickAmountChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDanger: Boolean = false
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (isDanger) Color(0xFFFEE2E2) else PosSurfaceVariant,
        border = BorderStroke(1.dp, if (isDanger) Color(0xFFEF4444) else PosBorder)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = if (isDanger) Color(0xFF991B1B) else PosTextDark,
                maxLines = 1
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = PosTextGrey)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = PosTextDark)
    }
}
