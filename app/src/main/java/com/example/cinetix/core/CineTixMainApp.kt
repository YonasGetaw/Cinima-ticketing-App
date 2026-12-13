package com.example.cinetix.core

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cinetix.core.components.CineTixBottomBar
import com.example.cinetix.core.components.CineTixTopBar
import com.example.cinetix.core.components.SystemNotificationBanner
import com.example.cinetix.core.datastore.ThemePreferences
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.theme.AppLanguage
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.core.theme.CineTixTheme
import com.example.cinetix.data.repository.MockDataRepository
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
    val isLoggedIn by userPreferences.isLoggedIn.collectAsState(initial = false)

    val liveNotifications by MockDataRepository.notificationsFlow.collectAsStateWithLifecycle()
    val latestNotification = liveNotifications.firstOrNull { !it.isRead } ?: liveNotifications.firstOrNull()
    val unreadNotificationsCount = liveNotifications.count { !it.isRead }
    var showTopBanner by remember { mutableStateOf(true) }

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
                            onThemeToggle = {
                                val newMode = if (currentTheme == AppThemeMode.DARK) AppThemeMode.LIGHT else AppThemeMode.DARK
                                coroutineScope.launch {
                                    themePreferences.setThemeMode(newMode)
                                }
                            },
                            currentTheme = currentTheme,
                            showBackButton = (currentRoute != NavRoutes.HOME),
                            unreadCount = unreadNotificationsCount,
                            onBackClick = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(NavRoutes.HOME)
                                }
                            },
                            onProfileClick = {
                                if (currentRoute != NavRoutes.PROFILE) {
                                    navController.navigate(NavRoutes.PROFILE)
                                }
                            },
                            onNotificationClick = {
                                navController.navigate(NavRoutes.NOTIFICATIONS)
                            }
                        )

                        // Live Push Notification Top Banner
                        if (showTopBanner && latestNotification != null && currentRoute == NavRoutes.HOME) {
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
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
