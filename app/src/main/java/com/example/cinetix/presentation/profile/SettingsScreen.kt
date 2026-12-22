package com.example.cinetix.presentation.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.AppLanguage
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.theme.l10n
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    currentTheme: AppThemeMode,
    currentLanguage: AppLanguage,
    onThemeChange: (AppThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors
    val coroutineScope = rememberCoroutineScope()
    val userPreferences = remember { UserPreferences(context.applicationContext) }
    val authRepository = remember { CineTixContainer.authRepository(context) }

    val notificationsEnabled by userPreferences.notificationsEnabled.collectAsState(initial = true)
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = l10n("settings"),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 1. Preferences Section
        SectionWrapper(title = l10n("preferences")) {
            // Theme Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = extendedColors.goldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = l10n("theme"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PillSelectorButton(
                        title = l10n("dark"),
                        isSelected = currentTheme == AppThemeMode.DARK,
                        onClick = { onThemeChange(AppThemeMode.DARK) },
                        modifier = Modifier.weight(1f)
                    )
                    PillSelectorButton(
                        title = l10n("light"),
                        isSelected = currentTheme == AppThemeMode.LIGHT,
                        onClick = { onThemeChange(AppThemeMode.LIGHT) },
                        modifier = Modifier.weight(1f)
                    )
                    PillSelectorButton(
                        title = l10n("system"),
                        isSelected = currentTheme == AppThemeMode.SYSTEM,
                        onClick = { onThemeChange(AppThemeMode.SYSTEM) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            DividerLine()

            // Language Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = null,
                        tint = extendedColors.goldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = l10n("language"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillSelectorButton(
                        title = l10n("english"),
                        isSelected = currentLanguage == AppLanguage.ENGLISH,
                        onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                        modifier = Modifier.weight(1f)
                    )
                    PillSelectorButton(
                        title = l10n("amharic"),
                        isSelected = currentLanguage == AppLanguage.AMHARIC,
                        onClick = { onLanguageChange(AppLanguage.AMHARIC) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            DividerLine()

            // Location Preferences Row
            SettingsRowItem(
                icon = Icons.Default.LocationOn,
                title = l10n("location_prefs"),
                subtitle = l10n("location_sub"),
                onClick = {
                    Toast.makeText(context, "City: Addis Ababa, Ethiopia", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            // Notification Preferences Row with Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = extendedColors.onSurfaceMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = l10n("notification_prefs"),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = l10n("notification_sub"),
                            style = MaterialTheme.typography.bodySmall,
                            color = extendedColors.onSurfaceMuted
                        )
                    }
                }

                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { enabled ->
                        coroutineScope.launch {
                            userPreferences.setNotificationsEnabled(enabled)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = extendedColors.goldPrimary,
                        uncheckedThumbColor = extendedColors.onSurfaceMuted,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }

        // 2. Security Section
        SectionWrapper(title = l10n("security")) {
            SettingsRowItem(
                icon = Icons.Default.Lock,
                title = l10n("change_password"),
                onClick = { showChangePasswordDialog = true }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.Devices,
                title = l10n("active_sessions"),
                subtitle = l10n("active_sessions_sub"),
                onClick = {
                    Toast.makeText(context, "Current device session active via Supabase Auth.", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.Shield,
                title = l10n("account_privacy"),
                onClick = {
                    Toast.makeText(context, "Your bookings and tickets are scoped to your CineTix account.", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 3. Support Section
        SectionWrapper(title = l10n("support")) {
            SettingsRowItem(
                icon = Icons.AutoMirrored.Filled.Help,
                title = l10n("help_center"),
                onClick = {
                    Toast.makeText(context, "Support: support@cinetix.et", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.Quiz,
                title = l10n("faq"),
                onClick = {
                    Toast.makeText(context, "Present your QR ticket at the cinema gate or snack counter.", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.SupportAgent,
                title = l10n("contact_support"),
                subtitle = l10n("contact_sub"),
                onClick = {
                    Toast.makeText(context, "Contact: support@cinetix.et · 0954447749", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.BugReport,
                title = l10n("report_problem"),
                onClick = {
                    Toast.makeText(context, "Email issue reports to support@cinetix.et", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 4. About Section
        SectionWrapper(title = l10n("about")) {
            SettingsRowItem(
                icon = Icons.Default.Info,
                title = l10n("about_cinetix"),
                onClick = {
                    Toast.makeText(context, "CineTix Ethiopia Cinema Ticketing", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.Description,
                title = l10n("terms"),
                onClick = {
                    Toast.makeText(context, "Tickets are valid for the scheduled showtime.", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.Policy,
                title = l10n("privacy_policy"),
                onClick = {
                    Toast.makeText(context, "CineTix respects your account privacy.", Toast.LENGTH_SHORT).show()
                }
            )

            DividerLine()

            SettingsRowItem(
                icon = Icons.Default.Verified,
                title = l10n("app_version"),
                trailingBadge = "v2.4.0 (240)",
                onClick = {}
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showChangePasswordDialog) {
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var isUpdating by remember { mutableStateOf(false) }
        var passwordError by remember { mutableStateOf<String?>(null) }

        Dialog(onDismissRequest = { showChangePasswordDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = l10n("change_password"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showChangePasswordDialog = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = extendedColors.goldPrimary,
                        unfocusedBorderColor = extendedColors.border
                    )
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = extendedColors.goldPrimary,
                        unfocusedBorderColor = extendedColors.border
                    )
                )

                if (!passwordError.isNullOrBlank()) {
                    Text(
                        text = passwordError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.error
                    )
                }

                PrimaryButton(
                    text = if (isUpdating) "Updating..." else "Update Password",
                    enabled = !isUpdating,
                    isLoading = isUpdating,
                    onClick = {
                        if (newPassword.length < 6) {
                            passwordError = "Password must be at least 6 characters."
                            return@PrimaryButton
                        }
                        if (newPassword != confirmPassword) {
                            passwordError = "Passwords do not match."
                            return@PrimaryButton
                        }
                        isUpdating = true
                        passwordError = null
                        coroutineScope.launch {
                            authRepository.changePassword(newPassword).fold(
                                onSuccess = {
                                    isUpdating = false
                                    showChangePasswordDialog = false
                                    Toast.makeText(context, "Password updated successfully.", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { err ->
                                    isUpdating = false
                                    passwordError = err.toUserFriendlyMessage(
                                        ErrorContext.AUTH,
                                        "Failed to update password. Please try again."
                                    )
                                }
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SectionWrapper(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val extendedColors = MaterialTheme.extendedColors
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp)),
            content = content
        )
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    val extendedColors = MaterialTheme.extendedColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = extendedColors.onSurfaceMuted,
                modifier = Modifier.size(20.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.onSurfaceMuted
                    )
                }
            }
        }

        if (!trailingBadge.isNullOrBlank()) {
            Text(
                text = trailingBadge,
                style = MaterialTheme.typography.labelSmall,
                color = extendedColors.onSurfaceMuted
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = extendedColors.onSurfaceMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun PillSelectorButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val bg = if (isSelected) extendedColors.goldPrimary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (isSelected) MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun DividerLine() {
    val extendedColors = MaterialTheme.extendedColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(extendedColors.border)
    )
}
