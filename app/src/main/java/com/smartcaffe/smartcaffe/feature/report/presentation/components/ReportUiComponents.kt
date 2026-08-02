package com.smartcaffe.smartcaffe.feature.report.presentation.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartcaffe.smartcaffe.feature.report.domain.model.ReportMetrics
import com.smartcaffe.smartcaffe.feature.report.domain.model.TopProduct
import java.text.NumberFormat
import java.util.Locale

/**
 * Modern Segmented Tab Switcher (Harian / Bulanan)
 */
@Composable
fun ReportSegmentedTab(
    isDailySelected: Boolean,
    onSelectDaily: () -> Unit,
    onSelectMonthly: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Daily Tab
            val dailyBg by animateColorAsState(
                targetValue = if (isDailySelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "dailyBg"
            )
            val dailyTextColor by animateColorAsState(
                targetValue = if (isDailySelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "dailyText"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(dailyBg)
                    .clickable(onClick = onSelectDaily),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Today,
                        contentDescription = "Harian",
                        tint = dailyTextColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Laporan Harian",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = dailyTextColor
                    )
                }
            }

            // Monthly Tab
            val monthlyBg by animateColorAsState(
                targetValue = if (!isDailySelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "monthlyBg"
            )
            val monthlyTextColor by animateColorAsState(
                targetValue = if (!isDailySelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "monthlyText"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(monthlyBg)
                    .clickable(onClick = onSelectMonthly),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Bulanan",
                        tint = monthlyTextColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Laporan Bulanan",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = monthlyTextColor
                    )
                }
            }
        }
    }
}

/**
 * Styled Date/Month Navigation Header Card
 */
@Composable
fun ReportDateHeaderCard(
    displayDate: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Sebelumnya",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = "Calendar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = displayDate,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Berikutnya",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Modern High-Impact KPI Metric Cards Grid
 */
@Composable
fun ReportHeroMetricsGrid(
    metrics: ReportMetrics,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Revenue Card (Emerald / Green accent)
            ReportMetricCard(
                title = "Total Pendapatan",
                value = formatCurrency(metrics.totalRevenue),
                icon = Icons.Rounded.Payments,
                accentColor = Color(0xFF10B981),
                bgColor = Color(0xFF10B981).copy(alpha = 0.12f),
                modifier = Modifier.weight(1f)
            )

            // Transactions Card (Primary Blue accent)
            ReportMetricCard(
                title = "Total Transaksi",
                value = "${metrics.totalTransactions} Transaksi",
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                accentColor = Color(0xFF3B82F6),
                bgColor = Color(0xFF3B82F6).copy(alpha = 0.12f),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Items Sold Card (Amber / Orange accent)
            ReportMetricCard(
                title = "Item Terjual",
                value = "${metrics.totalItemsSold} Porsi/Item",
                icon = Icons.Rounded.ShoppingBag,
                accentColor = Color(0xFFF59E0B),
                bgColor = Color(0xFFF59E0B).copy(alpha = 0.12f),
                modifier = Modifier.weight(1f)
            )

            // Average Order Value Card (Purple accent)
            ReportMetricCard(
                title = "Rata-rata Order",
                value = formatCurrency(metrics.averageTransaction),
                icon = Icons.Rounded.Analytics,
                accentColor = Color(0xFF8B5CF6),
                bgColor = Color(0xFF8B5CF6).copy(alpha = 0.12f),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ReportMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Chart Type Switcher Header Card (Line vs Bar Chart Toggle)
 */
@Composable
fun ChartTypeToggleHeader(
    title: String,
    isLineChart: Boolean,
    onToggleChartType: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Line Chart Button
                val lineBg by animateColorAsState(
                    targetValue = if (isLineChart) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "lineBg"
                )
                val lineTint by animateColorAsState(
                    targetValue = if (isLineChart) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "lineTint"
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(lineBg)
                        .clickable { onToggleChartType(true) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                        contentDescription = "Grafik Garis",
                        tint = lineTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Bar Chart Button
                val barBg by animateColorAsState(
                    targetValue = if (!isLineChart) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "barBg"
                )
                val barTint by animateColorAsState(
                    targetValue = if (!isLineChart) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "barTint"
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(barBg)
                        .clickable { onToggleChartType(false) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = "Grafik Batang",
                        tint = barTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Top Product Ranked Card Item
 */
@Composable
fun TopProductRankItem(
    rank: Int,
    product: TopProduct,
    totalVolume: Int,
    modifier: Modifier = Modifier
) {
    val rankBadgeColor = when (rank) {
        1 -> Color(0xFFF59E0B) // Gold 🥇
        2 -> Color(0xFF9CA3AF) // Silver 🥈
        3 -> Color(0xFFD97706) // Bronze 🥉
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val rankTextColor = when (rank) {
        1, 2, 3 -> Color.White
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val volumeRatio = if (totalVolume > 0) (product.quantity.toFloat() / totalVolume).coerceIn(0.05f, 1f) else 0.05f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rank Badge
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(rankBadgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (rank <= 3) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Rank $rank",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = "$rank",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = rankTextColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${product.quantity} porsi terjual",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = formatCurrency(product.revenue),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sales Volume Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(volumeRatio)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    rankBadgeColor,
                                    MaterialTheme.colorScheme.primary
                                )
                            )
                        )
                )
            }
        }
    }
}

/**
 * Report Action & Export Card
 */
@Composable
fun ReportExportCard(
    onShareReport: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ringkasan Laporan Siap",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ekspor atau bagikan rangkuman laporan penjualan cafe.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onShareReport,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Bagikan",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Bagikan",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatCurrency(amount: Double): String {
    return try {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        format.maximumFractionDigits = 0
        format.format(amount)
    } catch (e: Exception) {
        "Rp ${amount.toLong()}"
    }
}

fun shareReportText(context: Context, title: String, text: String) {
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, title)
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun buildDailyReportShareText(
    displayDate: String,
    report: com.smartcaffe.smartcaffe.feature.report.domain.model.DailyReport
): String {
    val sb = StringBuilder()
    sb.appendLine("📊 *LAPORAN PENJUALAN HARIAN*")
    sb.appendLine("☕ *Smart Cafe POS*")
    sb.appendLine()
    sb.appendLine("📅 Periode: $displayDate")
    sb.appendLine()
    sb.appendLine("💰 Total Pendapatan: ${formatCurrency(report.metrics.totalRevenue)}")
    sb.appendLine("🧾 Total Transaksi: ${report.metrics.totalTransactions} Transaksi")
    sb.appendLine("📦 Item Terjual: ${report.metrics.totalItemsSold} Porsi/Item")
    sb.appendLine("📈 Rata-rata Order: ${formatCurrency(report.metrics.averageTransaction)}")
    sb.appendLine()

    if (report.topProducts.isNotEmpty()) {
        sb.appendLine("🏆 *TOP PRODUK TERLARIS:*")
        report.topProducts.take(5).forEachIndexed { idx, item ->
            sb.appendLine("${idx + 1}. ${item.name} (${item.quantity} porsi - ${formatCurrency(item.revenue)})")
        }
        sb.appendLine()
    }

    sb.append("_Dikirim otomatis dari Aplikasi Smart Cafe POS_")
    return sb.toString()
}

fun buildMonthlyReportShareText(
    displayMonth: String,
    report: com.smartcaffe.smartcaffe.feature.report.domain.model.MonthlyReport
): String {
    val sb = StringBuilder()
    sb.appendLine("📊 *LAPORAN PENJUALAN BULANAN*")
    sb.appendLine("☕ *Smart Cafe POS*")
    sb.appendLine()
    sb.appendLine("📅 Periode: $displayMonth")
    sb.appendLine()
    sb.appendLine("💰 Total Pendapatan: ${formatCurrency(report.metrics.totalRevenue)}")
    sb.appendLine("🧾 Total Transaksi: ${report.metrics.totalTransactions} Transaksi")
    sb.appendLine("📦 Item Terjual: ${report.metrics.totalItemsSold} Porsi/Item")
    sb.appendLine("📈 Rata-rata Order: ${formatCurrency(report.metrics.averageTransaction)}")
    sb.appendLine()

    if (report.topProducts.isNotEmpty()) {
        sb.appendLine("🏆 *TOP PRODUK TERLARIS BULAN INI:*")
        report.topProducts.take(5).forEachIndexed { idx, item ->
            sb.appendLine("${idx + 1}. ${item.name} (${item.quantity} porsi - ${formatCurrency(item.revenue)})")
        }
        sb.appendLine()
    }

    sb.append("_Dikirim otomatis dari Aplikasi Smart Cafe POS_")
    return sb.toString()
}
