package com.example.cinetix.presentation.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.CineTixLogo
import com.example.cinetix.core.theme.AppLanguage
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.core.theme.l10n
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.domain.model.TicketStatus
import com.example.cinetix.domain.model.User

@Composable
fun ProfileScreen(
    currentUser: User?,
    currentTheme: AppThemeMode,
    currentLanguage: AppLanguage,
    onThemeChange: (AppThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onNavigateBookings: () -> Unit,
    onNavigateTickets: () -> Unit,
    onNavigateSnacks: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateSettings: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory(LocalContext.current))
) {
    val context = LocalContext.current
    val extendedColors = MaterialTheme.extendedColors

    val liveProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val liveStats by viewModel.bookingStats.collectAsStateWithLifecycle()

    val activeUser = liveProfile ?: currentUser ?: User(
        id = "usr_guest",
        fullName = "Guest User",
        phoneOrEmail = "0954447749",
        rewardPoints = 100
    )

    LaunchedEffect(currentUser?.id) {
        if (currentUser?.id != null) {
            viewModel.loadProfileAndStats(currentUser.id)
        }
    }

    val userTickets by MockDataRepository.userTickets.collectAsStateWithLifecycle()
    val totalBookingsCount = if (liveStats.totalBookings > 0) liveStats.totalBookings else userTickets.size
    val upcomingCount = if (liveStats.upcomingMovies > 0) liveStats.upcomingMovies else userTickets.count { it.status == TicketStatus.UPCOMING }
    val watchedCount = if (liveStats.moviesWatched > 0) liveStats.moviesWatched else userTickets.count { it.status == TicketStatus.USED }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showFavoriteMoviesDialog by remember { mutableStateOf(false) }
    var showPaymentMethodsDialog by remember { mutableStateOf(false) }
    var showHelpSupportDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = l10n("profile"),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Addis Ababa, Ethiopia",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = extendedColors.goldPrimary
            )
        }

        // Profile Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar with gold border
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(2.dp, extendedColors.goldPrimary, CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (!activeUser.avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = activeUser.avatarUrl,
                            contentDescription = activeUser.fullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        Text(
                            text = activeUser.fullName.take(1),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.goldPrimary
                        )
                    }
                }

                // Info
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = activeUser.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (activeUser.phoneOrEmail.isNotBlank()) activeUser.phoneOrEmail else "0954447749",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.goldPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Edit Profile Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                    .clickable { showEditProfileDialog = true }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = l10n("edit_profile"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Account Overview Stats (3 columns)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                number = totalBookingsCount.toString(),
                label = l10n("total_bookings"),
                isHighlight = true,
                onClick = onNavigateBookings,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                number = upcomingCount.toString(),
                label = l10n("upcoming_movies"),
                isHighlight = false,
                onClick = onNavigateTickets,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                number = watchedCount.toString(),
                label = l10n("movies_watched"),
                isHighlight = false,
                onClick = onNavigateTickets,
                modifier = Modifier.weight(1f)
            )
        }

        // Appearance Settings Segmented Selector Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(14.dp))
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
                    text = l10n("appearance"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // 3 Segmented Pill Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SegmentedPillButton(
                    title = l10n("dark_mode"),
                    isSelected = currentTheme == AppThemeMode.DARK,
                    onClick = { onThemeChange(AppThemeMode.DARK) },
                    modifier = Modifier.weight(1f)
                )
                SegmentedPillButton(
                    title = l10n("light_mode"),
                    isSelected = currentTheme == AppThemeMode.LIGHT,
                    onClick = { onThemeChange(AppThemeMode.LIGHT) },
                    modifier = Modifier.weight(1f)
                )
                SegmentedPillButton(
                    title = l10n("system_default"),
                    isSelected = currentTheme == AppThemeMode.SYSTEM,
                    onClick = { onThemeChange(AppThemeMode.SYSTEM) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Language Settings Segmented Selector Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(14.dp))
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
                SegmentedPillButton(
                    title = l10n("english"),
                    isSelected = currentLanguage == AppLanguage.ENGLISH,
                    onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                    modifier = Modifier.weight(1f)
                )
                SegmentedPillButton(
                    title = l10n("amharic"),
                    isSelected = currentLanguage == AppLanguage.AMHARIC,
                    onClick = { onLanguageChange(AppLanguage.AMHARIC) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Account Menu Card List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
        ) {
            MenuRowItem(
                icon = Icons.Default.Badge,
                title = l10n("personal_info"),
                onClick = { showEditProfileDialog = true }
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.EventSeat,
                title = l10n("my_bookings"),
                onClick = onNavigateBookings
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.ConfirmationNumber,
                title = l10n("my_tickets"),
                onClick = onNavigateTickets
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.Fastfood,
                title = l10n("snack_orders"),
                onClick = onNavigateSnacks
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.Favorite,
                title = l10n("favorite_movies"),
                onClick = { showFavoriteMoviesDialog = true }
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.AccountBalanceWallet,
                title = l10n("payment_methods"),
                subtitle = l10n("payment_methods_sub"),
                onClick = { showPaymentMethodsDialog = true }
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.Notifications,
                title = l10n("notifications"),
                onClick = onNavigateNotifications
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.Language,
                title = l10n("language_settings"),
                onClick = onNavigateSettings
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.Help,
                title = l10n("help_support"),
                onClick = { showHelpSupportDialog = true }
            )
            MenuDivider()
            MenuRowItem(
                icon = Icons.Default.Info,
                title = l10n("about_cinetix"),
                trailingBadge = "v2.4.0",
                onClick = { showAboutDialog = true }
            )
        }

        // Logout Destructive Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.error, RoundedCornerShape(12.dp))
                .clickable(onClick = onLogout)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    tint = extendedColors.error,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = l10n("log_out"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.error
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // 1. Edit Profile Dialog
    if (showEditProfileDialog) {
        var editedName by remember { mutableStateOf(activeUser.fullName) }
        var editedPhone by remember { mutableStateOf(if (activeUser.phoneOrEmail.isNotBlank()) activeUser.phoneOrEmail else "0954447749") }
        var editedAvatarUrl by remember { mutableStateOf(activeUser.avatarUrl ?: "") }

        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                editedAvatarUrl = it.toString()
            }
        }

        val presetAvatars = listOf(
            "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
            "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
            "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
            "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=400"
        )

        Dialog(onDismissRequest = { showEditProfileDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = l10n("edit_profile"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showEditProfileDialog = false },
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

                // Profile Photo Preview & Picker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .border(3.dp, extendedColors.goldPrimary, CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (editedAvatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = editedAvatarUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = extendedColors.goldPrimary,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        // Small camera overlay badge
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(extendedColors.goldPrimary)
                                .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Pick photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Button to open local device gallery
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, extendedColors.goldPrimary, RoundedCornerShape(10.dp))
                            .clickable { imagePickerLauncher.launch("image/*") }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = extendedColors.goldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Choose from Device Gallery",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = extendedColors.goldPrimary
                            )
                        }
                    }

                    Text(
                        text = "Or pick from presets:",
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.onSurfaceMuted
                    )

                    // Preset Avatars Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presetAvatars.forEach { url ->
                            val isSelected = editedAvatarUrl == url
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) extendedColors.goldPrimary else extendedColors.border,
                                        shape = CircleShape
                                    )
                                    .clickable { editedAvatarUrl = url }
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                        }
                    }
                }

                // Input fields
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Full Name",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = extendedColors.goldPrimary,
                            unfocusedBorderColor = extendedColors.border
                        )
                    )

                    Text(
                        text = "Registered Phone Number",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = editedPhone,
                        onValueChange = { editedPhone = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = extendedColors.goldPrimary,
                            unfocusedBorderColor = extendedColors.border
                        )
                    )
                }

                PrimaryButton(
                    text = "Save Changes",
                    onClick = {
                        val updatedUser = activeUser.copy(
                            fullName = editedName.ifBlank { activeUser.fullName },
                            phoneOrEmail = editedPhone.ifBlank { activeUser.phoneOrEmail },
                            avatarUrl = editedAvatarUrl.ifBlank { activeUser.avatarUrl }
                        )
                        viewModel.saveProfileToSupabase(updatedUser) { success ->
                            if (success) {
                                Toast.makeText(context, "Profile saved & pushed to Supabase!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Profile updated locally.", Toast.LENGTH_SHORT).show()
                            }
                            showEditProfileDialog = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // 2. Favorite Movies Dialog
    if (showFavoriteMoviesDialog) {
        val favoriteMovies = MockDataRepository.sampleMovies

        Dialog(onDismissRequest = { showFavoriteMoviesDialog = false }) {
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = extendedColors.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = l10n("favorite_movies"),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showFavoriteMoviesDialog = false },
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

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    favoriteMovies.forEach { movie ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = movie.posterUrl,
                                contentDescription = movie.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 48.dp, height = 64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = movie.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${movie.genre} • ${movie.durationMinutes} mins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.onSurfaceMuted
                                )
                                Text(
                                    text = "★ ${movie.rating}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extendedColors.goldPrimary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(extendedColors.goldPrimary)
                                    .clickable {
                                        showFavoriteMoviesDialog = false
                                        onNavigateBookings()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Book",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Payment Methods Dialog
    if (showPaymentMethodsDialog) {
        Dialog(onDismissRequest = { showPaymentMethodsDialog = false }) {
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
                        text = l10n("payment_methods"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showPaymentMethodsDialog = false },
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

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentMethodCard(
                        title = "Chapa Payment Gateway",
                        subtitle = "Telebirr, CBE Birr, Awash Birr & Cards",
                        badge = "DEFAULT",
                        isDefault = true
                    )
                    PaymentMethodCard(
                        title = "Telebirr Mobile Wallet",
                        subtitle = "Linked: +251 91 **** 4567",
                        badge = "CONNECTED",
                        isDefault = false
                    )
                    PaymentMethodCard(
                        title = "CBE Birr",
                        subtitle = "Commercial Bank of Ethiopia",
                        badge = "AVAILABLE",
                        isDefault = false
                    )
                }
            }
        }
    }

    // 4. Help & Support Dialog
    if (showHelpSupportDialog) {
        Dialog(onDismissRequest = { showHelpSupportDialog = false }) {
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
                        text = l10n("help_support"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showHelpSupportDialog = false },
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

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SupportRow(
                        icon = Icons.Default.Call,
                        title = "Customer Support Hotline",
                        detail = "0954447749",
                        onClick = { Toast.makeText(context, "Calling CineTix Support (0954447749)...", Toast.LENGTH_SHORT).show() }
                    )
                    SupportRow(
                        icon = Icons.Default.Send,
                        title = "Telegram Channel & Support",
                        detail = "@CineTixSupport",
                        onClick = { Toast.makeText(context, "Opening @CineTixSupport Telegram...", Toast.LENGTH_SHORT).show() }
                    )
                    SupportRow(
                        icon = Icons.Default.Email,
                        title = "Email Support",
                        detail = "support@cinetix.et",
                        onClick = { Toast.makeText(context, "Email support@cinetix.et", Toast.LENGTH_SHORT).show() }
                    )
                }
            }
        }
    }

    // 5. About CineTix Dialog
    if (showAboutDialog) {
        Dialog(onDismissRequest = { showAboutDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showAboutDialog = false },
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

                CineTixLogo(iconSize = 36.dp, showText = true)

                Text(
                    text = "Version 2.4.0 (Build 2025)",
                    style = MaterialTheme.typography.labelMedium,
                    color = extendedColors.goldPrimary
                )

                Text(
                    text = "CineTix is Ethiopia's premier digital cinema ticketing & snack ordering platform. Book seats at Bole Century Cinema, Kazanchis Multiplex, Alem Cinema, and more instantly with Chapa, Telebirr & CBE Birr.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Text(
                    text = "© 2025 CineTix Ethiopia. All Rights Reserved.",
                    style = MaterialTheme.typography.labelSmall,
                    color = extendedColors.onSurfaceMuted
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    number: String,
    label: String,
    isHighlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = number,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isHighlight) extendedColors.goldPrimary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = extendedColors.onSurfaceMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SegmentedPillButton(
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
private fun MenuRowItem(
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
private fun MenuDivider() {
    val extendedColors = MaterialTheme.extendedColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(extendedColors.border)
    )
}

@Composable
private fun PaymentMethodCard(
    title: String,
    subtitle: String,
    badge: String,
    isDefault: Boolean
) {
    val extendedColors = MaterialTheme.extendedColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, if (isDefault) extendedColors.goldPrimary else extendedColors.border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CreditCard,
                contentDescription = null,
                tint = if (isDefault) extendedColors.goldPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isDefault) extendedColors.goldPrimary.copy(alpha = 0.2f) else extendedColors.border.copy(alpha = 0.3f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isDefault) extendedColors.goldPrimary else extendedColors.onSurfaceMuted
            )
        }
    }
}

@Composable
private fun SupportRow(
    icon: ImageVector,
    title: String,
    detail: String,
    onClick: () -> Unit
) {
    val extendedColors = MaterialTheme.extendedColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, extendedColors.border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = extendedColors.goldPrimary,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = extendedColors.onSurfaceMuted,
            modifier = Modifier.size(14.dp)
        )
    }
}
