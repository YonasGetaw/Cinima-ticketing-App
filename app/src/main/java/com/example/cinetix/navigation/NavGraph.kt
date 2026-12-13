package com.example.cinetix.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.network.SupabaseClientModule
import com.example.cinetix.core.theme.AppLanguage
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.data.repository.MockDataRepository
import com.example.cinetix.data.repository.PaymentRepositoryImpl
import com.example.cinetix.data.repository.SupabaseAuthRepositoryImpl
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.presentation.auth.AuthViewModel
import com.example.cinetix.presentation.auth.ForgotPasswordScreen
import com.example.cinetix.presentation.auth.LoginScreen
import com.example.cinetix.presentation.auth.SignUpScreen
import com.example.cinetix.presentation.auth.SplashScreen
import com.example.cinetix.presentation.auth.WelcomeScreen
import com.example.cinetix.presentation.booking.ChapaPaymentScreen
import com.example.cinetix.presentation.booking.CheckoutScreen
import com.example.cinetix.presentation.booking.SeatSelectionScreen
import com.example.cinetix.presentation.main.CinemaSelectionScreen
import com.example.cinetix.presentation.main.HomeScreen
import com.example.cinetix.presentation.main.MovieDetailScreen
import com.example.cinetix.presentation.profile.NotificationsScreen
import com.example.cinetix.presentation.profile.ProfileScreen
import com.example.cinetix.presentation.profile.SettingsScreen
import com.example.cinetix.presentation.snacks.SnackCartScreen
import com.example.cinetix.presentation.snacks.SnackMenuScreen
import com.example.cinetix.presentation.tickets.BookingHistoryScreen
import com.example.cinetix.presentation.tickets.MyTicketsScreen
import kotlinx.coroutines.launch

object NavRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGN_UP = "signup"
    const val FORGOT_PASSWORD = "forgot_password"

    const val HOME = "home"
    const val BOOKINGS = "bookings"
    const val TICKETS = "tickets"
    const val SNACKS = "snacks"
    const val PROFILE = "profile"

    const val MOVIE_DETAIL = "movie_detail"
    const val CINEMA_SELECTION = "cinema_selection"
    const val SEAT_SELECTION = "seat_selection"
    const val CHECKOUT = "checkout"
    const val CHAPA_PAYMENT = "chapa_payment"
    const val SNACK_CART = "snack_cart"
    const val SETTINGS = "settings"
    const val NOTIFICATIONS = "notifications"
}

@Composable
fun CineTixNavGraph(
    navController: NavHostController,
    currentTheme: AppThemeMode,
    currentLanguage: AppLanguage,
    onThemeChange: (AppThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val userPreferences = remember { UserPreferences(context) }
    val authRepository = remember { SupabaseAuthRepositoryImpl(SupabaseClientModule.client, userPreferences) }
    val paymentRepository = remember { PaymentRepositoryImpl(SupabaseClientModule.client) }
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory(authRepository))

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var selectedMovie by remember { mutableStateOf<Movie?>(null) }
    var selectedCinema by remember { mutableStateOf<Cinema?>(null) }
    var selectedShowtime by remember { mutableStateOf<Showtime?>(null) }
    var selectedSeats by remember { mutableStateOf<List<SeatItem>>(emptyList()) }
    var bookingSubtotalEtb by remember { mutableStateOf(0.0) }
    var activeChapaUrl by remember { mutableStateOf("") }
    var activeSnackCartItems by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    val userTickets by MockDataRepository.userTickets.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH,
        modifier = modifier
    ) {
        // Auth Routes
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                onNavigateNext = {
                    val targetRoute = if (isLoggedIn) NavRoutes.HOME else NavRoutes.WELCOME
                    navController.navigate(targetRoute) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.WELCOME) {
            WelcomeScreen(
                onNavigateLogin = {
                    authViewModel.resetUiState()
                    navController.navigate(NavRoutes.LOGIN)
                },
                onNavigateSignUp = {
                    authViewModel.resetUiState()
                    navController.navigate(NavRoutes.SIGN_UP)
                }
            )
        }

        composable(NavRoutes.LOGIN) {
            LoginScreen(
                onLoginClick = { phoneOrEmail, password ->
                    authViewModel.login(phoneOrEmail, password)
                },
                onGoogleSignInClick = {
                    authViewModel.loginWithGoogle(context)
                },
                onGoogleTokenReceived = { token, displayName, email ->
                    authViewModel.loginWithGoogleToken(token, displayName, email)
                },
                uiState = authUiState,
                onLoginSuccess = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                    authViewModel.resetUiState()
                },
                onNavigateSignUp = {
                    authViewModel.resetUiState()
                    navController.navigate(NavRoutes.SIGN_UP)
                },
                onNavigateForgotPassword = { navController.navigate(NavRoutes.FORGOT_PASSWORD) },
                onBackClick = {
                    authViewModel.resetUiState()
                    if (!navController.popBackStack()) {
                        navController.navigate(NavRoutes.WELCOME)
                    }
                }
            )
        }

        composable(NavRoutes.SIGN_UP) {
            SignUpScreen(
                onSignUpClick = { fullName, phoneNumber, password ->
                    authViewModel.signUp(fullName, phoneNumber, password)
                },
                uiState = authUiState,
                onSignUpSuccess = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                    authViewModel.resetUiState()
                },
                onNavigateLogin = {
                    authViewModel.resetUiState()
                    navController.navigate(NavRoutes.LOGIN)
                },
                onBackClick = {
                    authViewModel.resetUiState()
                    navController.popBackStack()
                }
            )
        }

        composable(NavRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onNavigateLogin = {
                    authViewModel.resetUiState()
                    navController.navigate(NavRoutes.LOGIN)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Bottom Nav Tab Routes
        composable(NavRoutes.HOME) {
            HomeScreen(
                onMovieClick = { movie ->
                    selectedMovie = movie
                    navController.navigate(NavRoutes.MOVIE_DETAIL)
                }
            )
        }

        composable(NavRoutes.BOOKINGS) {
            BookingHistoryScreen()
        }

        composable(NavRoutes.TICKETS) {
            MyTicketsScreen(
                tickets = userTickets,
                onNavigateHome = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.SNACKS) {
            SnackMenuScreen(
                onNavigateCart = { cartMap ->
                    activeSnackCartItems = cartMap
                    navController.navigate(NavRoutes.SNACK_CART)
                }
            )
        }

        composable(NavRoutes.PROFILE) {
            ProfileScreen(
                currentUser = currentUser,
                currentTheme = currentTheme,
                currentLanguage = currentLanguage,
                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,
                onNavigateBookings = { navController.navigate(NavRoutes.BOOKINGS) },
                onNavigateTickets = { navController.navigate(NavRoutes.TICKETS) },
                onNavigateSnacks = { navController.navigate(NavRoutes.SNACKS) },
                onNavigateNotifications = { navController.navigate(NavRoutes.NOTIFICATIONS) },
                onNavigateSettings = { navController.navigate(NavRoutes.SETTINGS) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // Secondary Details & Flow Routes
        composable(NavRoutes.MOVIE_DETAIL) {
            selectedMovie?.let { movie ->
                MovieDetailScreen(
                    movie = movie,
                    onBookTicketsClick = { navController.navigate(NavRoutes.CINEMA_SELECTION) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(NavRoutes.CINEMA_SELECTION) {
            selectedMovie?.let { movie ->
                CinemaSelectionScreen(
                    movie = movie,
                    onShowtimeSelected = { cinema, showtime ->
                        selectedCinema = cinema
                        selectedShowtime = showtime
                        navController.navigate(NavRoutes.SEAT_SELECTION)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(NavRoutes.SEAT_SELECTION) {
            if (selectedMovie != null && selectedCinema != null && selectedShowtime != null) {
                SeatSelectionScreen(
                    movie = selectedMovie!!,
                    cinema = selectedCinema!!,
                    showtime = selectedShowtime!!,
                    onProceedToCheckout = { seats, subtotal ->
                        selectedSeats = seats
                        bookingSubtotalEtb = subtotal
                        navController.navigate(NavRoutes.CHECKOUT)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(NavRoutes.CHECKOUT) {
            if (selectedMovie != null && selectedCinema != null && selectedShowtime != null) {
                CheckoutScreen(
                    movie = selectedMovie!!,
                    cinema = selectedCinema!!,
                    showtime = selectedShowtime!!,
                    selectedSeats = selectedSeats,
                    subtotalEtb = bookingSubtotalEtb,
                    onInitiatePayment = { totalAmount, paymentType ->
                        val txRef = "CTX-${(10000..99999).random()}"
                        val userEmail = currentUser?.phoneOrEmail ?: "customer@cinetix.app"
                        val userName = currentUser?.fullName ?: "Customer"

                        coroutineScope.launch {
                            val result = paymentRepository.initializeChapaPayment(
                                amountEtb = totalAmount,
                                email = userEmail,
                                fullName = userName,
                                txRef = txRef
                            )
                            result.fold(
                                onSuccess = { checkoutUrl ->
                                    activeChapaUrl = checkoutUrl
                                    navController.navigate(NavRoutes.CHAPA_PAYMENT)
                                },
                                onFailure = {
                                    activeChapaUrl = ""
                                    navController.navigate(NavRoutes.CHAPA_PAYMENT)
                                }
                            )
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(NavRoutes.CHAPA_PAYMENT) {
            if (selectedMovie != null && selectedCinema != null && selectedShowtime != null) {
                ChapaPaymentScreen(
                    checkoutUrl = activeChapaUrl,
                    onPaymentSuccess = {
                        val txRef = "CTX-${(10000..99999).random()}"
                        val seatsSummary = selectedSeats.joinToString(", ") { it.id }
                        val totalEtb = bookingSubtotalEtb + 20.0

                        coroutineScope.launch {
                            val ticketResult = paymentRepository.createAndSaveTicket(
                                txRef = txRef,
                                movieTitle = selectedMovie!!.title,
                                cinemaName = "${selectedCinema!!.name} — ${selectedShowtime!!.hallName}",
                                showtimeDate = selectedShowtime!!.date,
                                showtimeTime = selectedShowtime!!.time,
                                seatsSummary = "Seats: $seatsSummary",
                                totalPriceEtb = totalEtb,
                                showtimeId = selectedShowtime?.id
                            )
                            ticketResult.onSuccess { newTicket ->
                                MockDataRepository.addTicket(newTicket)
                                navController.navigate(NavRoutes.TICKETS) {
                                    popUpTo(NavRoutes.HOME) { inclusive = false }
                                }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(NavRoutes.SNACK_CART) {
            SnackCartScreen(
                initialCartItems = activeSnackCartItems,
                onViewTicketsClick = {
                    navController.navigate(NavRoutes.TICKETS) {
                        popUpTo(NavRoutes.HOME) { inclusive = false }
                    }
                },
                onContinueShoppingClick = {
                    navController.navigate(NavRoutes.SNACKS)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen(
                currentTheme = currentTheme,
                currentLanguage = currentLanguage,
                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                onBackClick = { navController.popBackStack() },
                onNotificationClick = { notification ->
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}
