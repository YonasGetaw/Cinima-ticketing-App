package com.example.cinetix.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.statusBarsPadding
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.core.theme.extendedColors

@Composable
fun CineTixTopBar(
    onThemeToggle: () -> Unit,
    currentTheme: AppThemeMode,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    onLocationClick: (() -> Unit)? = null,
    onNotificationClick: (() -> Unit)? = null,
    selectedLocation: String = "Addis Ababa, Ethiopia",
    unreadCount: Int = 2
) {
    val extendedColors = MaterialTheme.extendedColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBackButton && onBackClick != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, CircleShape)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            CineTixLogo(iconSize = 20.dp, showText = false)
        }

        // Location Selector Chip
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                .clickable(enabled = onLocationClick != null) { onLocationClick?.invoke() }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = extendedColors.goldPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = selectedLocation,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Icon
            if (onProfileClick != null) {
                CineTixIconButton(
                    icon = Icons.Default.Person,
                    onClick = onProfileClick,
                    contentDescription = "Profile"
                )
            }

            // Notifications Icon
            if (onNotificationClick != null) {
                CineTixIconButton(
                    icon = Icons.Default.Notifications,
                    onClick = onNotificationClick,
                    badgeCount = unreadCount,
                    contentDescription = "Notifications"
                )
            }

            // Theme Toggle Icon
            CineTixIconButton(
                icon = if (currentTheme == AppThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                onClick = onThemeToggle,
                contentDescription = "Toggle Theme"
            )
        }
    }
}
