package com.example.cinetix.core

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cinetix.core.components.CineTixBottomBar
import com.example.cinetix.core.components.CineTixTopBar
import com.example.cinetix.core.components.SystemNotificationBanner
import com.example.cinetix.core.datastore.ThemePreferences
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.AppLanguage
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.core.theme.CineTixTheme
import com.example.cinetix.core.theme.extendedColors
import com.example.cinetix.navigation.CineTixNavGraph
import com.example.cinetix.navigation.NavRoutes
import kotlinx.coroutines.launch

@Composable
fun CineTixMainApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val themePreferences = remember { ThemePreferences(context.applicationContext) }
    val userPreferences = remember { UserPreferences(context.applicationContext) }

    val currentTheme by themePreferences.themeMode.collectAsState(initial = AppThemeMode.DARK)
    val currentLanguage by themePreferences.language.collectAsState(initial = AppLanguage.ENGLISH)

    val liveNotifications by CineTixContainer.movieRepository.notifications.collectAsStateWithLifecycle()
    val liveCinemas by CineTixContainer.movieRepository.cinemas.collectAsStateWithLifecycle()
    val cloudFavoriteIds by CineTixContainer.movieRepository.cloudFavoriteMovieIds.collectAsStateWithLifecycle()
    val readIds by userPreferences.readNotificationIds.collectAsState(initial = emptySet())
    val notificationsEnabled by userPreferences.notificationsEnabled.collectAsState(initial = true)
    val unreadNotifications = liveNotifications.filter { !it.isRead && it.id !in readIds }
    val latestNotification = unreadNotifications.firstOrNull() ?: liveNotifications.firstOrNull()
    val unreadNotificationsCount = unreadNotifications.size
    var showTopBanner by remember { mutableStateOf(true) }

    var selectedLocation by remember { mutableStateOf("Addis Ababa, Ethiopia") }
    var showLocationDialog by remember { mutableStateOf(false) }
    val snackCartQuantities = remember { mutableStateMapOf<String, Int>() }
    var snackDeliveryOption by remember { mutableStateOf("counter") }
    val cartCount = snackCartQuantities.values.sum()

    LaunchedEffect(cloudFavoriteIds) {
        cloudFavoriteIds?.let { userPreferences.setFavoriteMovies(it) }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.SPLASH

    val isMainTabRoute = currentRoute in listOf(
        NavRoutes.HOME,
        NavRoutes.BOOKINGS,
        NavRoutes.TICKETS,
        NavRoutes.SNACKS,
        NavRoutes.PROFILE
    )

    CineTixTheme(
        themeMode = currentTheme,
        language = currentLanguage
    ) {
        Scaffold(
            topBar = {
                if (isMainTabRoute) {
                    Column {
                        CineTixTopBar(
                            showBackButton = (currentRoute != NavRoutes.HOME),
                            selectedLocation = selectedLocation,
                            cartCount = cartCount,
                            unreadCount = unreadNotificationsCount,
                            onBackClick = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(NavRoutes.HOME)
                                }
                            },
                            onLocationClick = { showLocationDialog = true },
                            onCartClick = { navController.navigate(NavRoutes.SNACK_CART) },
                            onNotificationClick = { navController.navigate(NavRoutes.NOTIFICATIONS) }
                        )

                        // Live Push Notification Top Banner
                        if (notificationsEnabled && showTopBanner && latestNotification != null && currentRoute == NavRoutes.HOME) {
                            SystemNotificationBanner(
                                title = latestNotification.title,
                                message = latestNotification.message,
                                onBannerClick = {
                                    showTopBanner = false
                                    navController.navigate(NavRoutes.NOTIFICATIONS)
                                },
                                onDismissClick = {
                                    showTopBanner = false
                                }
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (isMainTabRoute) {
                    CineTixBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { destination ->
                            navController.navigate(destination.route) {
                                popUpTo(NavRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            CineTixNavGraph(
                navController = navController,
                currentTheme = currentTheme,
                currentLanguage = currentLanguage,
                onThemeChange = { mode ->
                    coroutineScope.launch { themePreferences.setThemeMode(mode) }
                },
                onLanguageChange = { lang ->
                    coroutineScope.launch { themePreferences.setLanguage(lang) }
                },
                selectedLocation = selectedLocation,
                snackCartQuantities = snackCartQuantities,
                snackDeliveryOption = snackDeliveryOption,
                onSnackDeliveryOptionChange = { snackDeliveryOption = it },
                modifier = Modifier.padding(innerPadding)
            )
        }

        if (showLocationDialog) {
            val extendedColors = MaterialTheme.extendedColors
            var locationQuery by remember { mutableStateOf("") }
            val locationOptions = remember(liveCinemas) {
                val areas = liveCinemas.map { it.locationName.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                (listOf("Addis Ababa, Ethiopia") + areas).distinct()
            }
            val filteredLocations = remember(locationOptions, locationQuery) {
                locationOptions.filter {
                    locationQuery.isBlank() || it.contains(locationQuery, ignoreCase = true)
                }
            }

            Dialog(onDismissRequest = { showLocationDialog = false }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, extendedColors.border, RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Cinema Location",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { showLocationDialog = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = locationQuery,
                        onValueChange = { locationQuery = it },
                        placeholder = {
                            Text(
                                text = "Search city or area (e.g. Bole)...",
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.onSurfaceMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = extendedColors.goldPrimary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = extendedColors.goldPrimary,
                            unfocusedBorderColor = extendedColors.border
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredLocations) { loc ->
                            val isSelected = loc.equals(selectedLocation, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) extendedColors.goldPrimary.copy(alpha = 0.14f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) extendedColors.goldPrimary else extendedColors.border,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        selectedLocation = loc
                                        showLocationDialog = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = if (isSelected) extendedColors.goldPrimary else extendedColors.onSurfaceMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = loc,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = extendedColors.goldPrimary,
                                        modifier = Modifier.size(18.dp)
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
