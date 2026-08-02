
package com.smartcaffe.smartcaffe.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartcaffe.smartcaffe.feature.report.domain.model.ChartData
import java.text.NumberFormat
import java.util.Locale


@Composable
fun VerticalBarChart(
    dataList: List<ChartData>,
    modifier: Modifier = Modifier
) {
    if (dataList.isEmpty()) return

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val maxRevenue = remember(dataList) {
        dataList.maxOfOrNull { it.revenue }?.takeIf { it > 0 } ?: 1.0
    }

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(dataList) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Selected Data Tooltip Header
            val activeItem = selectedIndex?.let { dataList.getOrNull(it) }
            if (activeItem != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeItem.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${formatCurrency(activeItem.revenue)} (${activeItem.transactions} trx)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                Text(
                    text = "Ketuk bilah grafik untuk melihat detail",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Canvas Chart
            val barColor = MaterialTheme.colorScheme.primary
            val selectedBarColor = MaterialTheme.colorScheme.secondary
            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            val textPaintColor = MaterialTheme.colorScheme.onSurfaceVariant

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(dataList) {
                            detectTapGestures { offset ->
                                val barWidthTotal = size.width / dataList.size
                                val clickedIndex = (offset.x / barWidthTotal).toInt().coerceIn(0, dataList.size - 1)
                                selectedIndex = if (selectedIndex == clickedIndex) null else clickedIndex
                            }
                        }
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val bottomPadding = 30.dp.toPx()
                    val chartHeight = canvasHeight - bottomPadding
                    val count = dataList.size
                    val barSpaceRatio = 0.25f
                    val totalBarWidth = canvasWidth / count
                    val actualBarWidth = totalBarWidth * (1f - barSpaceRatio)

                    // Draw Horizontal Grid lines (3 lines: 0%, 50%, 100%)
                    for (i in 0..2) {
                        val y = chartHeight * (i / 2f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(canvasWidth, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw Columns
                    dataList.forEachIndexed { index, item ->
                        val ratio = (item.revenue / maxRevenue).toFloat() * animationProgress.value
                        val barHeight = (chartHeight * ratio).coerceAtLeast(4.dp.toPx())
                        val left = index * totalBarWidth + (totalBarWidth * barSpaceRatio / 2f)
                        val top = chartHeight - barHeight

                        val isSelected = index == selectedIndex
                        val currentColor = if (isSelected) selectedBarColor else barColor

                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    currentColor,
                                    currentColor.copy(alpha = 0.5f)
                                )
                            ),
                            topLeft = Offset(left, top),
                            size = Size(actualBarWidth, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }

            // X-Axis Labels (Sampled for clean display if many items)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val step = if (dataList.size > 12) dataList.size / 6 else 1
                dataList.forEachIndexed { index, item ->
                    if (index % step == 0 || index == dataList.size - 1) {
                        val shortLabel = item.label.takeLast(2).ifBlank { item.label }
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (selectedIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Horizontal Bar Chart for Daily Product Breakdown
 */
@Composable
fun HorizontalBarChart(
    dataList: List<ChartData>,
    modifier: Modifier = Modifier
) {
    if (dataList.isEmpty()) return

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val maxRevenue = remember(dataList) {
        dataList.maxOfOrNull { it.revenue }?.takeIf { it > 0 } ?: 1.0
    }

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(dataList) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            dataList.forEachIndexed { index, item ->
                val ratio = ((item.revenue / maxRevenue).toFloat() * animationProgress.value).coerceIn(0.04f, 1f)
                val isSelected = selectedIndex == index

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { selectedIndex = if (isSelected) null else index }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatCurrency(item.revenue),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(ratio)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (isSelected) {
                                            listOf(
                                                MaterialTheme.colorScheme.secondary,
                                                MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                            )
                                        }
                                    )
                                )
                        )
                    }

                    if (isSelected) {
                        Text(
                            text = "Penjualan: ${item.transactions} item/transaksi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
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

/**
 * Smooth Line & Area Trend Chart showing Fluctuation (Naik - Turun) over dates
 */
@Composable
fun TrendLineChart(
    dataList: List<ChartData>,
    modifier: Modifier = Modifier
) {
    if (dataList.isEmpty()) return

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val maxRevenue = remember(dataList) {
        dataList.maxOfOrNull { it.revenue }?.takeIf { it > 0 } ?: 1.0
    }

    val firstLabel = remember(dataList) { dataList.firstOrNull()?.label ?: "" }
    val lastLabel = remember(dataList) { dataList.lastOrNull()?.label ?: "" }

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(dataList) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Info: Date Range
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Grafik Naik - Turun Penjualan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (firstLabel.isNotBlank() && lastLabel.isNotBlank()) {
                        Text(
                            text = "Dari $firstLabel s/d $lastLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "${dataList.size} Periode",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Active Item Tooltip Banner
            val activeItem = selectedIndex?.let { dataList.getOrNull(it) }
            if (activeItem != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tgl: ${activeItem.label}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${formatCurrency(activeItem.revenue)} • ${activeItem.transactions} trx",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Canvas Line & Area Chart
            val lineColor = MaterialTheme.colorScheme.primary
            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            val selectedDotColor = MaterialTheme.colorScheme.secondary

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(dataList) {
                            detectTapGestures { offset ->
                                val stepX = size.width / (dataList.size - 1).coerceAtLeast(1)
                                val clickedIndex = (offset.x / stepX).toInt().coerceIn(0, dataList.size - 1)
                                selectedIndex = if (selectedIndex == clickedIndex) null else clickedIndex
                            }
                        }
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val bottomPadding = 20.dp.toPx()
                    val topPadding = 10.dp.toPx()
                    val chartHeight = canvasHeight - bottomPadding - topPadding
                    val count = dataList.size
                    val stepX = if (count > 1) canvasWidth / (count - 1) else canvasWidth

                    // Draw Horizontal Grid Lines
                    for (i in 0..3) {
                        val y = topPadding + chartHeight * (i / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(canvasWidth, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Calculate Points (X, Y)
                    val points = dataList.mapIndexed { index, item ->
                        val ratio = (item.revenue / maxRevenue).toFloat() * animationProgress.value
                        val x = index * stepX
                        val y = topPadding + chartHeight * (1f - ratio)
                        Offset(x, y)
                    }

                    if (points.isNotEmpty()) {
                        // Construct Smooth Path
                        val strokePath = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 0 until points.size - 1) {
                                val p1 = points[i]
                                val p2 = points[i + 1]
                                val controlX1 = p1.x + (p2.x - p1.x) / 2f
                                val controlY1 = p1.y
                                val controlX2 = p1.x + (p2.x - p1.x) / 2f
                                val controlY2 = p2.y
                                cubicTo(controlX1, controlY1, controlX2, controlY2, p2.x, p2.y)
                            }
                        }

                        // Gradient Area Fill under path
                        val fillPath = Path().apply {
                            addPath(strokePath)
                            lineTo(points.last().x, topPadding + chartHeight)
                            lineTo(points.first().x, topPadding + chartHeight)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    lineColor.copy(alpha = 0.35f),
                                    lineColor.copy(alpha = 0.02f)
                                ),
                                startY = topPadding,
                                endY = topPadding + chartHeight
                            )
                        )

                        // Draw Main Line Path
                        drawPath(
                            path = strokePath,
                            color = lineColor,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        // Draw Vertical Selection Line for active point
                        selectedIndex?.let { idx ->
                            if (idx in points.indices) {
                                val selectedPoint = points[idx]
                                drawLine(
                                    color = selectedDotColor.copy(alpha = 0.6f),
                                    start = Offset(selectedPoint.x, topPadding),
                                    end = Offset(selectedPoint.x, topPadding + chartHeight),
                                    strokeWidth = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            }
                        }

                        // Draw Point Nodes
                        points.forEachIndexed { index, point ->
                            val isSelected = index == selectedIndex
                            val dotRadius = if (isSelected) 7.dp.toPx() else (if (dataList.size > 20) 2.5.dp.toPx() else 4.dp.toPx())
                            val dotColor = if (isSelected) selectedDotColor else lineColor

                            drawCircle(
                                color = dotColor,
                                radius = dotRadius,
                                center = point
                            )
                            if (isSelected) {
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.dp.toPx(),
                                    center = point
                                )
                            }
                        }
                    }
                }
            }

            // X-Axis Date Range Display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = firstLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (dataList.size > 2) {
                    val midItem = dataList[dataList.size / 2]
                    Text(
                        text = midItem.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = lastLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
