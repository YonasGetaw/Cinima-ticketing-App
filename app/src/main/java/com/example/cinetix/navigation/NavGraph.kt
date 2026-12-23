package com.example.cinetix.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.di.CineTixContainer
import com.example.cinetix.core.theme.AppLanguage
import com.example.cinetix.core.theme.AppThemeMode
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.PaymentType
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Ticket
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
    selectedLocation: String = "Addis Ababa, Ethiopia",
    snackCartQuantities: SnapshotStateMap<String, Int> = remember { mutableStateMapOf() },
    snackDeliveryOption: String = "counter",
    onSnackDeliveryOptionChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val authRepository = remember { CineTixContainer.authRepository(context) }
    val paymentRepository = CineTixContainer.paymentRepository
    val movieRepository = CineTixContainer.movieRepository
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory(authRepository))

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var selectedMovie by remember { mutableStateOf<Movie?>(null) }
    var selectedCinema by remember { mutableStateOf<Cinema?>(null) }
    var selectedShowtime by remember { mutableStateOf<Showtime?>(null) }
    var selectedSeats by remember { mutableStateOf<List<SeatItem>>(emptyList()) }
    var bookingSubtotalEtb by remember { mutableStateOf(0.0) }
    var activeTxRef by remember { mutableStateOf("") }
    var activePaymentType by remember { mutableStateOf(PaymentType.TELEBIRR) }
    var activeChapaUrl by remember { mutableStateOf("") }
    var isInitiatingPayment by remember { mutableStateOf(false) }
    var paymentInitError by remember { mutableStateOf<String?>(null) }
    var newlyConfirmedTicket by remember { mutableStateOf<Ticket?>(null) }

    val userTickets by movieRepository.userTickets.collectAsStateWithLifecycle()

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
                },
                selectedLocation = selectedLocation
            )
        }

        composable(NavRoutes.BOOKINGS) {
            BookingHistoryScreen()
        }

        composable(NavRoutes.TICKETS) {
            MyTicketsScreen(
                tickets = userTickets,
                newlyConfirmedTicket = newlyConfirmedTicket,
                onDismissConfirmedTicket = { newlyConfirmedTicket = null },
                onNavigateSnacks = {
                    navController.navigate(NavRoutes.SNACKS)
                },
                onNavigateHome = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.SNACKS) {
            SnackMenuScreen(
                cartQuantities = snackCartQuantities,
                selectedOrderOption = snackDeliveryOption,
                onOrderOptionChange = onSnackDeliveryOptionChange,
                onNavigateCart = { _, deliveryOption ->
                    onSnackDeliveryOptionChange(deliveryOption)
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
                onMovieClick = { movie ->
                    selectedMovie = movie
                    navController.navigate(NavRoutes.MOVIE_DETAIL)
                },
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
                    isLoading = isInitiatingPayment,
                    errorMessage = paymentInitError,
                    onInitiatePayment = { totalAmount, paymentType ->
                        if (isInitiatingPayment) return@CheckoutScreen
                        val txRef = "CTX-${(10000..99999).random()}"
                        activeTxRef = txRef
                        activePaymentType = paymentType
                        paymentInitError = null
                        isInitiatingPayment = true
                        val userEmail = currentUser?.phoneOrEmail ?: "customer@cinetix.app"
                        val userName = currentUser?.fullName ?: "Customer"

                        coroutineScope.launch {
                            val conflictCheck = movieRepository.findAlreadyBookedSeats(
                                showtimeId = selectedShowtime!!.id,
                                requestedSeatIds = selectedSeats.map { it.id }
                            )
                            val takenSeats = conflictCheck.getOrNull()
                            if (conflictCheck.isFailure) {
                                isInitiatingPayment = false
                                paymentInitError = conflictCheck.exceptionOrNull()?.toUserFriendlyMessage(
                                    ErrorContext.BOOKING,
                                    "Could not verify seat availability. Please try again."
                                )
                                return@launch
                            }
                            if (!takenSeats.isNullOrEmpty()) {
                                isInitiatingPayment = false
                                paymentInitError = "Seat(s) ${takenSeats.joinToString(", ")} are already booked for this showtime. Please go back and select available seats."
                                return@launch
                            }

                            val result = paymentRepository.initializeChapaPayment(
                                amountEtb = totalAmount,
                                email = userEmail,
                                fullName = userName,
                                txRef = txRef
                            )
                            isInitiatingPayment = false
                            result.fold(
                                onSuccess = { checkoutUrl ->
                                    activeChapaUrl = checkoutUrl
                                    navController.navigate(NavRoutes.CHAPA_PAYMENT)
                                },
                                onFailure = { err ->
                                    paymentInitError = err.toUserFriendlyMessage(
                                        ErrorContext.PAYMENT,
                                        "Could not connect to Chapa checkout. Please try again."
                                    )
                                }
                            )
                        }
                    },
                    onBackClick = {
                        paymentInitError = null
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(NavRoutes.CHAPA_PAYMENT) {
            if (selectedMovie != null && selectedCinema != null && selectedShowtime != null) {
                ChapaPaymentScreen(
                    checkoutUrl = activeChapaUrl,
                    onVerifyAndComplete = {
                        val txRef = activeTxRef
                        if (txRef.isBlank()) {
                            return@ChapaPaymentScreen Result.failure(IllegalStateException("Missing transaction reference."))
                        }

                        val verifyResult = paymentRepository.verifyChapaPayment(txRef)
                        if (verifyResult.isFailure) {
                            val friendlyMsg = verifyResult.exceptionOrNull()?.toUserFriendlyMessage(
                                ErrorContext.PAYMENT,
                                "Payment could not be verified yet. Please finish payment and try again."
                            ) ?: "Payment verification failed."
                            return@ChapaPaymentScreen Result.failure(IllegalStateException(friendlyMsg))
                        }

                        val chapaRef = verifyResult.getOrNull()
                        val seatsSummary = selectedSeats.joinToString(", ") { it.id }
                        val totalEtb = bookingSubtotalEtb + 20.0

                        val ticketResult = paymentRepository.createAndSaveTicket(
                            txRef = txRef,
                            movieTitle = selectedMovie!!.title,
                            cinemaName = selectedCinema!!.name,
                            showtimeDate = selectedShowtime!!.date,
                            showtimeTime = selectedShowtime!!.time,
                            seatsSummary = seatsSummary,
                            totalPriceEtb = totalEtb,
                            showtimeId = selectedShowtime?.id,
                            paymentType = activePaymentType.name,
                            movieTitleAmharic = selectedMovie!!.titleAmharic,
                            posterUrl = selectedMovie!!.posterUrl,
                            cinemaLocation = selectedCinema!!.locationName,
                            hall = "${selectedShowtime!!.hallName} · ${selectedShowtime!!.format}",
                            chapaReference = chapaRef
                        )

                        if (ticketResult.isSuccess) {
                            val newTicket = ticketResult.getOrThrow()
                            movieRepository.addTicket(newTicket)
                            newlyConfirmedTicket = newTicket
                            movieRepository.addNotification(
                                title = "Ticket Confirmed",
                                message = "Your booking $txRef for ${newTicket.movieTitle} (${newTicket.seatsSummary}) is confirmed.",
                                type = "TICKET",
                                referenceId = txRef
                            )
                            movieRepository.addAdminNotification(
                                title = "New Ticket Booking",
                                message = "Booking $txRef for ${newTicket.movieTitle} (${newTicket.seatsSummary}, ${newTicket.totalPriceEtb.toInt()} ETB).",
                                type = "BOOKING",
                                referenceId = txRef
                            )
                            navController.navigate(NavRoutes.TICKETS) {
                                popUpTo(NavRoutes.HOME) { inclusive = false }
                            }
                        }
                        ticketResult.map { }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(NavRoutes.SNACK_CART) {
            SnackCartScreen(
                initialCartItems = snackCartQuantities.toMap(),
                sharedCartQuantities = snackCartQuantities,
                deliveryOption = snackDeliveryOption,
                currentUser = currentUser,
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
                    when (notification.type.uppercase()) {
                        "TICKET", "SNACK" -> {
                            navController.navigate(NavRoutes.TICKETS) {
                                popUpTo(NavRoutes.HOME) { inclusive = false }
                            }
                        }
                        "BOOKING", "PAYMENT" -> {
                            navController.navigate(NavRoutes.BOOKINGS) {
                                popUpTo(NavRoutes.HOME) { inclusive = false }
                            }
                        }
                        "MOVIE", "SHOWTIME", "REVIEW" -> {
                            val matched = notification.referenceId?.let { refId ->
                                movieRepository.movies.value.firstOrNull { it.id == refId }
                            }
                            if (matched != null) {
                                selectedMovie = matched
                                navController.navigate(NavRoutes.MOVIE_DETAIL)
                            } else {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(NavRoutes.HOME) { inclusive = true }
                                }
                            }
                        }
                        "PROFILE" -> {
                            navController.navigate(NavRoutes.PROFILE) {
                                popUpTo(NavRoutes.HOME) { inclusive = false }
                            }
                        }
                        else -> {
                            navController.navigate(NavRoutes.HOME) {
                                popUpTo(NavRoutes.HOME) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }
    }
}
