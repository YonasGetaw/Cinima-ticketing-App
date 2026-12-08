package com.example.cinetix.core

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cinetix.core.components.CineTixBottomBar
import com.example.cinetix.core.components.CineTixTopBar
import com.example.cinetix.core.datastore.ThemePreferences
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.theme.AppLanguage
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.core.theme.CineTixTheme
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

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.SPLASH

    val notifications by com.example.cinetix.data.repository.NotificationRepository.notifications.collectAsState()
    val unreadCount = notifications.count { !it.isRead }

    val isMainTabRoute = currentRoute in listOf(
        NavRoutes.HOME,
        NavRoutes.BOOKINGS,
        NavRoutes.TICKETS,
        NavRoutes.SNACKS,
        NavRoutes.PROFILE
    )

    CineTixTheme(themeMode = currentTheme) {
        Scaffold(
            topBar = {
                if (isMainTabRoute) {
                    CineTixTopBar(
                        onThemeToggle = {
                            val newMode = if (currentTheme == AppThemeMode.DARK) AppThemeMode.LIGHT else AppThemeMode.DARK
                            coroutineScope.launch {
                                themePreferences.setThemeMode(newMode)
                            }
                        },
                        currentTheme = currentTheme,
                        unreadCount = unreadCount,
                        onNotificationClick = {
                            navController.navigate(NavRoutes.NOTIFICATIONS)
                        }
                    )
                }
            },
            bottomBar = {
                if (isMainTabRoute) {
                    CineTixBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { destination ->
                            if (currentRoute != destination.route) {
                                navController.navigate(destination.route) {
                                    popUpTo(NavRoutes.HOME) {
                                        saveState = destination.route != NavRoutes.HOME
                                    }
                                    launchSingleTop = true
                                    restoreState = destination.route != NavRoutes.HOME
                                }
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
