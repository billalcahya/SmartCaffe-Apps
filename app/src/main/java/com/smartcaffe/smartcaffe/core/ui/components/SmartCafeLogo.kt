package com.smartcaffe.smartcaffe.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SmartCafeLogo(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    logoSize: Dp = 72.dp,
    showContainer: Boolean = false,
    containerColor: Color = Color.Unspecified
) {
    val actualContainerColor = if (containerColor == Color.Unspecified) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        containerColor
    }

    Box(
        modifier = modifier
            .size(logoSize)
            .then(
                if (showContainer) {
                    Modifier
                        .clip(RoundedCornerShape(logoSize * 0.28f))
                        .background(actualContainerColor)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(logoSize * 0.65f)) {
            val width = size.width
            val height = size.height
            val strokeWidth = width * 0.085f

            // Coffee Cup Body
            val cupWidth = width * 0.62f
            val cupHeight = height * 0.48f
            val cupLeft = width * 0.12f
            val cupTop = height * 0.42f
            val cornerRadius = cupWidth * 0.3f

            val cupPath = Path().apply {
                moveTo(cupLeft, cupTop)
                lineTo(cupLeft + cupWidth, cupTop)
                lineTo(cupLeft + cupWidth * 0.88f, cupTop + cupHeight - cornerRadius)
                quadraticTo(
                    cupLeft + cupWidth * 0.88f, cupTop + cupHeight,
                    cupLeft + cupWidth * 0.88f - cornerRadius, cupTop + cupHeight
                )
                lineTo(cupLeft + cupWidth * 0.12f + cornerRadius, cupTop + cupHeight)
                quadraticTo(
                    cupLeft + cupWidth * 0.12f, cupTop + cupHeight,
                    cupLeft + cupWidth * 0.12f, cupTop + cupHeight - cornerRadius
                )
                close()
            }

            drawPath(
                path = cupPath,
                color = tint,
                style = Stroke(width = strokeWidth)
            )

            // Cup Handle
            val handleLeft = cupLeft + cupWidth - (strokeWidth * 0.4f)
            val handleTop = cupTop + (cupHeight * 0.15f)
            val handleWidth = width * 0.2f
            val handleHeight = cupHeight * 0.55f

            val handlePath = Path().apply {
                moveTo(handleLeft, handleTop)
                cubicTo(
                    handleLeft + handleWidth * 1.25f, handleTop,
                    handleLeft + handleWidth * 1.25f, handleTop + handleHeight,
                    handleLeft, handleTop + handleHeight
                )
            }
            drawPath(
                path = handlePath,
                color = tint,
                style = Stroke(width = strokeWidth)
            )

            // Steam lines (3 wavy steam lines)
            val steamYStart = cupTop - (height * 0.08f)
            val steamHeight = height * 0.22f

            for (i in 0..2) {
                val steamX = cupLeft + (cupWidth * (0.22f + i * 0.28f))
                val steamPath = Path().apply {
                    moveTo(steamX, steamYStart)
                    cubicTo(
                        steamX + (width * 0.04f), steamYStart - (steamHeight * 0.5f),
                        steamX - (width * 0.04f), steamYStart - (steamHeight * 0.5f),
                        steamX, steamYStart - steamHeight
                    )
                }
                drawPath(
                    path = steamPath,
                    color = tint,
                    style = Stroke(width = strokeWidth * 0.8f)
                )
            }
        }
    }
}
