package com.smartcaffe.smartcaffe.feature.transaction.presentation.pos

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smartcaffe.smartcaffe.core.navigation.Screen
import com.smartcaffe.smartcaffe.core.printer.PrintReceiptDialog
import com.smartcaffe.smartcaffe.core.printer.ReceiptData
import com.smartcaffe.smartcaffe.core.ui.theme.CoffeePrimary
import com.smartcaffe.smartcaffe.core.ui.utils.toRupiahFormat
import kotlin.random.Random

// Pure High-Contrast Monochromatic Palette (Raycast / Apple Minimalist Style)
private val PosBackground = Color(0xFFFAFAFA)
private val PosSurface = Color(0xFFFFFFFF)
private val PosSurfaceVariant = Color(0xFFF4F4F5)
private val PosTextDark = Color(0xFF09090B)
private val PosTextGrey = Color(0xFF71717A)
private val PosBorder = Color(0xFFE4E4E7)

@Composable
fun PaymentSuccessScreen(
    navController: NavController,
    viewModel: PosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val transaction = uiState.completedTransaction

    // Success Checkmark Scale Animation
    var isAnimated by remember { mutableStateOf(false) }
    val checkScale by animateFloatAsState(
        targetValue = if (isAnimated) 1.0f else 0.2f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "CheckScale"
    )

    // Lightweight Confetti State (Auto Disappears after 3 seconds)
    var showConfetti by remember { mutableStateOf(true) }
    var showPrintDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isAnimated = true
        kotlinx.coroutines.delay(3000)
        showConfetti = false
    }

    Scaffold(
        containerColor = PosBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Optional Lightweight Confetti Overlay
            if (showConfetti) {
                ConfettiCanvas(modifier = Modifier.fillMaxSize())
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // 1. Success Animated Icon — Pure Pitch Black Monochromatic
                Box(
                    modifier = Modifier
                        .scale(checkScale)
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(PosSurfaceVariant)
                        .border(1.dp, PosTextDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = PosTextDark,
                        modifier = Modifier.size(54.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Title & Subtitle
                Text(
                    text = "Payment Successful",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp
                    ),
                    color = PosTextDark
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Transaction completed successfully",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = PosTextGrey
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Invoice & Date Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PosSurfaceVariant,
                    border = BorderStroke(1.dp, PosBorder)
                ) {
                    Text(
                        text = "${transaction?.invoiceNumber ?: "#INV-20260801-001"} • ${transaction?.date ?: "01 Aug 2026"} ${transaction?.time ?: "14:30"}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PosTextDark
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Transaction Summary Card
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
                        Text(
                            text = "Transaction Summary",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PosTextDark
                        )

                        HorizontalDivider(color = PosBorder)

                        SuccessInfoRow("Payment Method", transaction?.paymentMethod ?: "Cash")
                        SuccessInfoRow("Customer", "${transaction?.customerName ?: "Alex Johnson"} (${transaction?.orderType ?: "Dine In"})")
                        SuccessInfoRow("Table", transaction?.tableName ?: "Table 04")
                        SuccessInfoRow("Number of Items", "${transaction?.itemCount ?: 1} Items")
                        SuccessInfoRow("Cashier", transaction?.cashierName ?: "Alex Rivers")

                        HorizontalDivider(color = PosBorder, modifier = Modifier.padding(vertical = 4.dp))

                        SuccessInfoRow("Subtotal", (transaction?.subtotal ?: 0.0).toRupiahFormat())
                        if ((transaction?.discount ?: 0.0) > 0) {
                            SuccessInfoRow("Discount", "-${(transaction?.discount ?: 0.0).toRupiahFormat()}", isHighlight = true)
                        }
                        SuccessInfoRow("Tax (10%)", (transaction?.tax ?: 0.0).toRupiahFormat())
                        SuccessInfoRow("Service Charge (5%)", (transaction?.serviceCharge ?: 0.0).toRupiahFormat())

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
                                text = (transaction?.grandTotal ?: 0.0).toRupiahFormat(),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
                                color = PosTextDark
                            )
                        }

                        if (transaction?.paymentMethod.equals("Cash", ignoreCase = true)) {
                            SuccessInfoRow("Paid Amount", (transaction?.paidAmount ?: 0.0).toRupiahFormat())
                            SuccessInfoRow("Change", (transaction?.changeAmount ?: 0.0).toRupiahFormat(), isHighlight = true)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 4. Receipt Action Buttons
                Text(
                    text = "Receipt Options",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PosTextGrey
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showPrintDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PosBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = PosTextDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Print", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PosTextDark)
                    }

                    OutlinedButton(
                        onClick = { /* Send E-Receipt */ },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PosBorder)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = PosTextDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "E-Receipt", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PosTextDark)
                    }

                    OutlinedButton(
                        onClick = { /* Share Receipt */ },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PosBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = PosTextDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Share", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PosTextDark)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // 5. Bottom Navigation Action Buttons
                Button(
                    onClick = {
                        viewModel.startNewTransaction()
                        navController.navigate(Screen.Pos.route) {
                            popUpTo(Screen.Pos.route) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoffeePrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start New Transaction",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.startNewTransaction()
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, PosBorder)
                ) {
                    Text(
                        text = "Back to Dashboard",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = PosTextDark
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    if (showPrintDialog && transaction != null) {
        PrintReceiptDialog(
            receiptData = ReceiptData.fromCompletedSummary(transaction),
            onDismissRequest = { showPrintDialog = false }
        )
    }
}

@Composable
fun SuccessInfoRow(
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = PosTextGrey)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = PosTextDark
        )
    }
}

// Lightweight Confetti Canvas
@Composable
fun ConfettiCanvas(modifier: Modifier = Modifier) {
    val confettiColors = listOf(
        Color(0xFF09090B),
        Color(0xFF52525B),
        Color(0xFF71717A),
        Color(0xFFA1A1AA),
        Color(0xFFD4D4D8)
    )

    val particles = remember {
        List(30) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * 0.5f,
                radius = Random.nextFloat() * 6f + 4f,
                color = confettiColors.random()
            )
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        particles.forEach { p ->
            drawCircle(
                color = p.color,
                radius = p.radius,
                center = Offset(p.x * width, p.y * height)
            )
        }
    }
}

private data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val color: Color
)
