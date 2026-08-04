package com.smartcaffe.smartcaffe.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartcaffe.smartcaffe.core.ui.theme.CharcoalTextPrimary
import com.smartcaffe.smartcaffe.core.ui.theme.CoffeePrimary
import com.smartcaffe.smartcaffe.core.ui.theme.WarmBorder
import com.smartcaffe.smartcaffe.core.ui.theme.WarmSurface
import com.smartcaffe.smartcaffe.core.ui.theme.WarmSurfaceVariant

@Composable
fun SmartCafeTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    showProfileAvatar: Boolean = true,
    actions: (@Composable RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(2.dp, spotColor = Color.Black.copy(alpha = 0.04f)),
        color = WarmSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Icon + Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = CharcoalTextPrimary
                        )
                    }
                } else {
                    IconButton(onClick = { /* Menu Action */ }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = CharcoalTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    color = CharcoalTextPrimary
                )
            }

            // Right: Optional actions + Profile Avatar Badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (actions != null) {
                    actions()
                    Spacer(modifier = Modifier.width(4.dp))
                }

                if (showProfileAvatar) {
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                        shape = CircleShape,
                        color = WarmSurfaceVariant,
                        border = BorderStroke(1.dp, WarmBorder)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "User Profile",
                                tint = CoffeePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}