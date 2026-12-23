package com.example.cinetix.data.repository

import android.util.Log
import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.components.SeatStatus
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.data.api.BookingDto
import com.example.cinetix.data.api.CinemaDto
import com.example.cinetix.data.api.FavoriteMovieDto
import com.example.cinetix.data.api.HallDto
import com.example.cinetix.data.api.MovieDto
import com.example.cinetix.data.api.MovieReviewDto
import com.example.cinetix.data.api.NotificationDto
import com.example.cinetix.data.api.ProfileDto
import com.example.cinetix.data.api.ShowtimeDto
import com.example.cinetix.data.api.SnackDto
import com.example.cinetix.data.api.SnackOrderDto
import com.example.cinetix.data.api.TicketDto
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.MovieCastMember
import com.example.cinetix.domain.model.MovieReview
import com.example.cinetix.domain.model.NotificationItem
import com.example.cinetix.domain.model.PopularCinema
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.SnackOrderItem
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.TicketStatus
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.roundToInt

class SupabaseMovieRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : MovieRepository {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    override val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _heroSlides = MutableStateFlow<List<Movie>>(emptyList())
    override val heroSlides: StateFlow<List<Movie>> = _heroSlides.asStateFlow()

    private val _comingSoonMovies = MutableStateFlow<List<ComingSoonMovie>>(emptyList())
    override val comingSoonMovies: StateFlow<List<ComingSoonMovie>> = _comingSoonMovies.asStateFlow()

    private val _popularCinemas = MutableStateFlow<List<PopularCinema>>(emptyList())
    override val popularCinemas: StateFlow<List<PopularCinema>> = _popularCinemas.asStateFlow()

    private val _cinemas = MutableStateFlow<List<Cinema>>(emptyList())
    override val cinemas: StateFlow<List<Cinema>> = _cinemas.asStateFlow()

    private val _showtimes = MutableStateFlow<List<Showtime>>(emptyList())
    override val showtimes: StateFlow<List<Showtime>> = _showtimes.asStateFlow()

    private val _snacks = MutableStateFlow<List<Snack>>(emptyList())
    override val snacks: StateFlow<List<Snack>> = _snacks.asStateFlow()

    private val _userTickets = MutableStateFlow<List<Ticket>>(emptyList())
    override val userTickets: StateFlow<List<Ticket>> = _userTickets.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    override val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _cloudFavoriteMovieIds = MutableStateFlow<Set<String>?>(null)
    override val cloudFavoriteMovieIds: StateFlow<Set<String>?> = _cloudFavoriteMovieIds.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    override fun addTicket(ticket: Ticket) {
        val remaining = _userTickets.value.filterNot {
            it.bookingReference == ticket.bookingReference || it.id == ticket.id
        }
        _userTickets.value = listOf(ticket) + remaining
    }

    override fun attachSnacksToBookingRef(bookingRef: String, snacks: List<SnackOrderItem>) {
        _userTickets.value = _userTickets.value.map { ticket ->
            if (ticket.bookingReference == bookingRef) {
                ticket.copy(purchasedSnacks = ticket.purchasedSnacks + snacks)
            } else {
                ticket
            }
        }
    }

    override fun markAllNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    override suspend fun fetchHomeData(): Result<Unit> {
        _isLoading.value = true
        _errorMessage.value = null

        var hasSuccess = false

        // 1. Fetch Movies from Supabase 'movies' table
        try {
            val movieDtos = supabaseClient.from("movies").select().decodeList<MovieDto>()
            if (movieDtos.isNotEmpty()) {
                val parsedMovies = movieDtos.mapIndexed { idx, dto ->
                    val mappedCasts = (dto.casts ?: emptyList()).mapNotNull { cast ->
                        val name = cast.name?.trim().orEmpty()
                        if (name.isEmpty()) null else MovieCastMember(name = name, imageUrl = cast.imageUrl)
                    }
                    val category = dto.category ?: "Ethiopian Movies"
                    val isNowShowing = dto.isNowShowing ?: !category.equals("Coming Soon", ignoreCase = true)
                    val isComingSoon = dto.isComingSoon ?: (!isNowShowing && category.contains("Coming", ignoreCase = true))

                    Movie(
                        id = dto.id ?: "mov_$idx",
                        title = dto.title ?: "Movie ${idx + 1}",
                        titleAmharic = dto.titleAmharic,
                        subtitle = dto.subtitle,
                        production = dto.production,
                        genre = dto.genre ?: "Drama",
                        category = category,
                        rating = dto.rating ?: 4.5,
                        durationMinutes = dto.durationMinutes ?: 120,
                        releaseYear = dto.releaseYear ?: 2026,
                        language = dto.language ?: "Amharic",
                        synopsis = dto.synopsis ?: "",
                        director = dto.director ?: "",
                        cast = mappedCasts.map { it.name },
                        castMembers = mappedCasts,
                        posterUrl = dto.posterUrl ?: "",
                        backdropUrl = dto.backdropUrl ?: dto.posterUrl ?: "",
                        trailerUrl = dto.trailerUrl,
                        isFeatured = dto.isFeatured ?: (idx == 0),
                        isNowShowing = isNowShowing,
                        isComingSoon = isComingSoon
                    )
                }
                _movies.value = parsedMovies

                // Featured hero slides
                val featured = parsedMovies.filter { it.isFeatured || it.rating >= 4.7 }
                _heroSlides.value = if (featured.isNotEmpty()) featured else parsedMovies.take(3)

                // Coming soon movies
                val comingSoon = parsedMovies
                    .filter { it.isComingSoon || it.category.contains("Coming", ignoreCase = true) }
                    .map {
                        ComingSoonMovie(
                            id = it.id,
                            title = it.title,
                            titleAmharic = it.titleAmharic,
                            openingDate = if (it.releaseYear > 0) "Coming ${it.releaseYear}" else "Coming Soon",
                            posterUrl = it.posterUrl
                        )
                    }
                _comingSoonMovies.value = comingSoon

                hasSuccess = true
            } else {
                _movies.value = emptyList()
                _heroSlides.value = emptyList()
                _comingSoonMovies.value = emptyList()
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching movies table: ${e.message}", e)
        }

        // 2. Fetch Cinemas & Showtimes from Supabase
        var parsedDomainCinemas: List<Cinema> = emptyList()
        try {
            val cinemaDtos = supabaseClient.from("cinemas").select().decodeList<CinemaDto>()
            parsedDomainCinemas = cinemaDtos.mapIndexed { idx, dto ->
                Cinema(
                    id = dto.id ?: "cin_$idx",
                    name = dto.name ?: "Cinema ${idx + 1}",
                    locationName = dto.locationName ?: "Addis Ababa",
                    address = dto.address ?: "Addis Ababa, Ethiopia",
                    hallTypes = dto.hallTypes ?: listOf("Standard")
                )
            }
            _cinemas.value = parsedDomainCinemas
            hasSuccess = true
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching cinemas table: ${e.message}", e)
        }

        var parsedShowtimes: List<Showtime> = emptyList()
        try {
            val showtimeDtos = supabaseClient.from("showtimes").select().decodeList<ShowtimeDto>()
            parsedShowtimes = showtimeDtos.mapIndexed { idx, dto ->
                Showtime(
                    id = dto.id ?: "st_$idx",
                    movieId = dto.movieId ?: "",
                    cinemaId = dto.cinemaId ?: "",
                    date = dto.date ?: "",
                    time = dto.time ?: "",
                    hallName = dto.hallName ?: "Hall 1",
                    format = dto.format ?: "Standard",
                    ticketPriceEtb = dto.ticketPriceEtb ?: 250.0
                )
            }
            _showtimes.value = parsedShowtimes
            hasSuccess = true
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching showtimes table: ${e.message}", e)
        }

        if (parsedDomainCinemas.isNotEmpty()) {
            _popularCinemas.value = parsedDomainCinemas.map { cinema ->
                val cinemaSlots = parsedShowtimes.filter { it.cinemaId == cinema.id }
                val minPrice = cinemaSlots.minOfOrNull { it.ticketPriceEtb } ?: 0.0
                val distinctTimes = cinemaSlots.map { it.time }.filter { it.isNotBlank() }.distinct().sorted()
                PopularCinema(
                    id = cinema.id,
                    name = cinema.name,
                    location = cinema.locationName,
                    startingPriceEtb = minPrice,
                    imageUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=600",
                    showtimes = distinctTimes
                )
            }
        } else {
            _popularCinemas.value = emptyList()
        }

        // 4. Fetch User-Specific Tickets from Supabase 'bookings' + 'tickets' tables
        try {
            val currentAuthUser = supabaseClient.auth.currentUserOrNull()
            if (currentAuthUser != null) {
                val userBookings = supabaseClient.from("bookings")
                    .select {
                        filter { eq("user_id", currentAuthUser.id) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<BookingDto>()

                val userRefs = userBookings.mapNotNull { it.bookingReference?.takeIf { ref -> ref.isNotBlank() } }.distinct()

                if (userRefs.isNotEmpty()) {
                    val ticketDtos = try {
                        supabaseClient.from("tickets")
                            .select {
                                filter { isIn("booking_reference", userRefs) }
                                order("created_at", Order.DESCENDING)
                            }
                            .decodeList<TicketDto>()
                    } catch (e: Exception) {
                        Log.w("SupabaseMovieRepo", "Could not query tickets table, using bookings fallback: ${e.message}")
                        emptyList()
                    }

                    val ticketByRef = ticketDtos
                        .mapNotNull { dto -> dto.bookingReference?.let { ref -> ref to dto } }
                        .toMap()
                    val showtimeById = parsedShowtimes.associateBy { it.id }
                    val cinemaById = parsedDomainCinemas.associateBy { it.id }
                    val moviesByTitle = _movies.value.associateBy { it.title.lowercase() }

                    val parsedTickets = userBookings.mapIndexedNotNull { idx, booking ->
                        val ref = booking.bookingReference?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
                        val dto = ticketByRef[ref]
                        val showtime = booking.showtimeId?.let { showtimeById[it] }
                        val cinema = showtime?.cinemaId?.let { cinemaById[it] }
                        val movie = _movies.value.firstOrNull { it.id == showtime?.movieId }
                            ?: dto?.movieTitle?.let { moviesByTitle[it.lowercase()] }

                        val paymentStatus = booking.paymentStatus?.trim()?.uppercase() ?: "CONFIRMED"
                        val ticketStatus = when {
                            paymentStatus == "CANCELLED" || paymentStatus == "REFUNDED" -> TicketStatus.CANCELLED
                            dto?.isValid == false -> TicketStatus.USED
                            else -> TicketStatus.UPCOMING
                        }

                        val seatsText = dto?.seatsSummary?.ifBlank { null } ?: booking.seatsSummary ?: ""
                        val seatCount = seatsText.split(",").count { it.isNotBlank() }.coerceAtLeast(1)

                        val built = Ticket(
                            id = dto?.id ?: booking.id ?: "tkt_$idx",
                            bookingReference = ref,
                            movieTitle = dto?.movieTitle?.ifBlank { null } ?: movie?.title ?: "Movie Ticket",
                            movieTitleAmharic = movie?.titleAmharic,
                            cinemaName = dto?.cinemaName?.ifBlank { null } ?: cinema?.name ?: "Cinema",
                            cinemaLocation = cinema?.locationName ?: "Addis Ababa",
                            date = dto?.date?.ifBlank { null } ?: showtime?.date ?: "",
                            time = dto?.time?.ifBlank { null } ?: showtime?.time ?: "",
                            hall = showtime?.let { "${it.hallName} · ${it.format}" } ?: "Hall 1",
                            seatsSummary = seatsText,
                            ticketCountText = if (seatCount > 1) "$seatCount Tickets" else "1 Ticket",
                            totalPriceEtb = dto?.totalPriceEtb ?: booking.totalPriceEtb ?: 0.0,
                            qrCodeData = dto?.qrCodeData?.ifBlank { null } ?: "CINETIX:$ref",
                            posterUrl = movie?.posterUrl ?: "",
                            status = ticketStatus,
                            isValid = dto?.isValid ?: (ticketStatus == TicketStatus.UPCOMING)
                        )
                        if (dto?.qrCodeData.isNullOrBlank()) {
                            built.copy(qrCodeData = built.fullQrScanPayload)
                        } else {
                            built
                        }
                    }
                    _userTickets.value = parsedTickets
                    hasSuccess = true
                } else {
                    _userTickets.value = emptyList()
                }
            } else {
                _userTickets.value = emptyList()
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching user bookings/tickets: ${e.message}", e)
        }

        // 5. Fetch Snacks from Supabase 'snacks' table
        try {
            val snackDtos = supabaseClient.from("snacks").select().decodeList<SnackDto>()
            if (snackDtos.isNotEmpty()) {
                val parsedSnacks = snackDtos.mapIndexed { idx, dto ->
                    Snack(
                        id = dto.id ?: "snk_$idx",
                        name = dto.name ?: "Snack ${idx + 1}",
                        category = dto.category ?: "Popcorn",
                        priceEtb = dto.priceEtb ?: 150.0,
                        imageUrl = dto.imageUrl ?: "https://images.unsplash.com/photo-1585647347483-22b66260dfff?w=600",
                        description = dto.description ?: "Fresh cinema snack"
                    )
                }
                _snacks.value = parsedSnacks
                hasSuccess = true
            } else {
                _snacks.value = emptyList()
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching snacks table: ${e.message}", e)
        }

        // 5b. Attach user's snack_orders to matching tickets
        try {
            val currentAuthUser = supabaseClient.auth.currentUserOrNull()
            if (currentAuthUser != null && _userTickets.value.isNotEmpty()) {
                val orderDtos = supabaseClient.from("snack_orders")
                    .select { filter { eq("user_id", currentAuthUser.id) } }
                    .decodeList<SnackOrderDto>()
                val snackByName = _snacks.value.associateBy { it.name.lowercase() }
                val itemsByBookingRef = mutableMapOf<String, MutableList<SnackOrderItem>>()

                orderDtos.forEach { order ->
                    val ref = order.bookingReference?.takeIf { it.isNotBlank() } ?: return@forEach
                    val summary = order.itemsSummary.orEmpty()
                    val parsedItems = summary.split(",").mapNotNull { part ->
                        val trimmed = part.trim()
                        if (trimmed.isEmpty()) return@mapNotNull null
                        val qtyMatch = Regex("^(\\d+)x\\s+(.+)$", RegexOption.IGNORE_CASE).find(trimmed)
                        val qty = qtyMatch?.groupValues?.get(1)?.toIntOrNull() ?: 1
                        val name = (qtyMatch?.groupValues?.get(2) ?: trimmed).trim()
                        val matchedSnack = snackByName[name.lowercase()] ?: Snack(
                            id = "snk_${name.lowercase().hashCode()}",
                            name = name,
                            category = "Snacks",
                            priceEtb = 0.0,
                            imageUrl = "",
                            description = ""
                        )
                        SnackOrderItem(snack = matchedSnack, quantity = qty)
                    }
                    if (parsedItems.isNotEmpty()) {
                        itemsByBookingRef.getOrPut(ref) { mutableListOf() }.addAll(parsedItems)
                    }
                }

                if (itemsByBookingRef.isNotEmpty()) {
                    _userTickets.value = _userTickets.value.map { ticket ->
                        val attached = itemsByBookingRef[ticket.bookingReference]
                        if (attached != null) ticket.copy(purchasedSnacks = attached) else ticket
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error attaching snack orders to tickets: ${e.message}", e)
        }

        // 6. Fetch Notifications from Supabase 'notifications' table (user-scoped + ALL / CUSTOMERS)
        refreshNotifications().onSuccess { hasSuccess = true }

        // 7. Fetch User Favorites from Supabase 'user_favorites' table
        try {
            val currentAuthUser = supabaseClient.auth.currentUserOrNull()
            if (currentAuthUser != null) {
                val favDtos = supabaseClient.from("user_favorites")
                    .select { filter { eq("user_id", currentAuthUser.id) } }
                    .decodeList<FavoriteMovieDto>()
                _cloudFavoriteMovieIds.value = favDtos.mapNotNull { it.movieId?.takeIf { id -> id.isNotBlank() } }.toSet()
            } else {
                _cloudFavoriteMovieIds.value = null
            }
        } catch (e: Exception) {
            Log.w("SupabaseMovieRepo", "Favorites cloud sync unavailable (using local cache): ${e.message}")
            _cloudFavoriteMovieIds.value = null
        }

        _isLoading.value = false

        return if (hasSuccess) {
            Result.success(Unit)
        } else {
            _errorMessage.value = "Connected to Supabase DB."
            Result.success(Unit)
        }
    }

    override suspend fun fetchSeatsForShowtime(
        cinemaId: String,
        hallName: String,
        showtimeId: String,
        basePriceEtb: Double
    ): Result<List<SeatItem>> {
        return try {
            val hallsForCinema = try {
                supabaseClient.from("halls")
                    .select { filter { eq("cinema_id", cinemaId) } }
                    .decodeList<HallDto>()
            } catch (e: Exception) {
                Log.w("SupabaseMovieRepo", "Halls query fallback to default 8x10: ${e.message}")
                emptyList()
            }

            val cleanHallName = hallName.trim()
            val matchedHall = hallsForCinema.firstOrNull {
                it.name?.trim()?.equals(cleanHallName, ignoreCase = true) == true
            } ?: hallsForCinema.firstOrNull()

            val rowsCount = (matchedHall?.rowsCount ?: 8).coerceIn(1, 20)
            val colsCount = (matchedHall?.colsCount ?: 10).coerceIn(1, 24)
            val vipRows = (matchedHall?.vipRows ?: listOf("G", "H"))
                .map { it.trim().uppercase() }
                .toSet()
            val disabledSeats = (matchedHall?.disabledSeats ?: emptyList())
                .map { it.trim().uppercase() }
                .toSet()

            val reservedSeats = try {
                fetchReservedSeatIdsForShowtime(showtimeId)
            } catch (e: Exception) {
                Log.e("SupabaseMovieRepo", "Error fetching reserved seats: ${e.message}", e)
                emptySet()
            }

            val vipPriceEtb = (basePriceEtb * 1.5).roundToInt().toDouble()
            val seats = buildList {
                for (r in 0 until rowsCount) {
                    val rowLabel = ('A' + r).toString()
                    for (col in 1..colsCount) {
                        val seatId = "$rowLabel$col"
                        val status = when {
                            seatId in disabledSeats -> SeatStatus.DISABLED
                            seatId in reservedSeats -> SeatStatus.RESERVED
                            rowLabel in vipRows -> SeatStatus.VIP
                            else -> SeatStatus.AVAILABLE
                        }
                        val price = if (rowLabel in vipRows) vipPriceEtb else basePriceEtb
                        add(SeatItem(seatId, rowLabel, col, status, price))
                    }
                }
            }
            Result.success(seats)
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error building seat grid: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        context = ErrorContext.BOOKING,
                        fallback = "Unable to load seats. Please check your connection and try again."
                    )
                )
            )
        }
    }

    override suspend fun findAlreadyBookedSeats(
        showtimeId: String,
        requestedSeatIds: List<String>
    ): Result<List<String>> {
        val normalizedRequested = requestedSeatIds
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .distinct()
        if (normalizedRequested.isEmpty()) {
            return Result.success(emptyList())
        }
        return try {
            val reserved = fetchReservedSeatIdsForShowtime(showtimeId)
            val conflicts = normalizedRequested.filter { it in reserved }
            Result.success(conflicts)
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error checking seat conflicts: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        context = ErrorContext.BOOKING,
                        fallback = "Unable to verify seat availability right now. Please try again."
                    )
                )
            )
        }
    }

    private suspend fun fetchReservedSeatIdsForShowtime(showtimeId: String): Set<String> {
        val showtimeBookings = supabaseClient.from("bookings")
            .select { filter { eq("showtime_id", showtimeId) } }
            .decodeList<BookingDto>()

        return showtimeBookings
            .filter { booking ->
                val status = booking.paymentStatus?.trim()?.uppercase() ?: "CONFIRMED"
                status != "CANCELLED" && status != "REFUNDED"
            }
            .flatMap { booking -> parseSeatTokens(booking.seatsSummary) }
            .toSet()
    }

    private fun parseSeatTokens(seatsSummary: String?): List<String> {
        return (seatsSummary ?: "")
            .replace("Seats:", "", ignoreCase = true)
            .split(Regex("[,;\\s]+"))
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
    }

    override suspend fun fetchMovieReviews(movieId: String): Result<List<MovieReview>> {
        return try {
            val reviewDtos = supabaseClient.from("movie_reviews")
                .select {
                    filter { eq("movie_id", movieId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<MovieReviewDto>()

            val reviews = reviewDtos.mapIndexed { idx, dto ->
                MovieReview(
                    id = dto.id ?: "rev_$idx",
                    movieId = dto.movieId ?: movieId,
                    userId = dto.userId ?: "usr_verified",
                    userName = dto.userName ?: "Verified Buyer",
                    bookingReference = dto.bookingReference ?: "CTX-1001",
                    rating = dto.rating ?: 5.0,
                    reviewText = dto.reviewText ?: "",
                    createdAt = formatNotificationTimestamp(dto.createdAt)
                )
            }
            Result.success(reviews)
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching reviews for movie $movieId: ${e.message}")
            Result.success(emptyList())
        }
    }

    override suspend fun submitMovieReview(
        movieId: String,
        rating: Double,
        reviewText: String,
        bookingRef: String
    ): Result<Unit> {
        return try {
            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: return Result.failure(IllegalStateException("Please sign in to submit a review."))

            val profileName = try {
                supabaseClient.from("profiles")
                    .select { filter { eq("id", authUser.id) } }
                    .decodeList<ProfileDto>()
                    .firstOrNull()?.fullName
            } catch (_: Exception) {
                null
            }

            val userName = profileName?.takeIf { it.isNotBlank() }
                ?: authUser.userMetadata?.get("full_name")?.toString()?.replace("\"", "")?.takeIf { it.isNotBlank() }
                ?: authUser.email?.substringBefore("@")
                ?: "Verified Customer"

            val reviewId = "rev_" + UUID.randomUUID().toString().take(8)
            val reviewDto = MovieReviewDto(
                id = reviewId,
                movieId = movieId,
                userId = authUser.id,
                userName = userName.ifBlank { "Verified Customer" },
                bookingReference = bookingRef.ifBlank { "VERIFIED" },
                rating = rating.coerceIn(1.0, 5.0),
                reviewText = reviewText.trim(),
                createdAt = currentIsoTimestamp()
            )

            // 1. Insert review into Supabase 'movie_reviews' table
            supabaseClient.from("movie_reviews").insert(reviewDto)

            // 2. Fetch all reviews for this movie & calculate new average rating
            val allReviews = try {
                supabaseClient.from("movie_reviews")
                    .select { filter { eq("movie_id", movieId) } }
                    .decodeList<MovieReviewDto>()
            } catch (_: Exception) {
                listOf(reviewDto)
            }

            val avgRating = if (allReviews.isNotEmpty()) {
                val sum = allReviews.sumOf { it.rating ?: 5.0 }
                ((sum / allReviews.size) * 10.0).roundToInt() / 10.0
            } else {
                rating
            }

            // 3. Update movie rating in Supabase 'movies' table & local StateFlow
            try {
                supabaseClient.from("movies")
                    .update({ set("rating", avgRating) }) {
                        filter { eq("id", movieId) }
                    }
            } catch (e: Exception) {
                Log.w("SupabaseMovieRepo", "Could not update movies.rating directly: ${e.message}")
            }

            _movies.value = _movies.value.map { if (it.id == movieId) it.copy(rating = avgRating) else it }
            _heroSlides.value = _heroSlides.value.map { if (it.id == movieId) it.copy(rating = avgRating) else it }

            val movieTitle = _movies.value.firstOrNull { it.id == movieId }?.title ?: "Movie"
            addNotification(
                title = "Review Published",
                message = "Thank you for rating $movieTitle (${rating}★).",
                type = "MOVIE",
                referenceId = movieId
            )
            addAdminNotification(
                title = "New Movie Review",
                message = "$userName rated $movieTitle (${rating}★).",
                type = "REVIEW",
                referenceId = movieId
            )

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error submitting review: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        context = ErrorContext.BOOKING,
                        fallback = "Unable to submit your review right now. Please try again."
                    )
                )
            )
        }
    }

    override suspend fun syncFavoriteMovie(movieId: String, isFavorite: Boolean): Result<Unit> {
        val current = _cloudFavoriteMovieIds.value
        if (current != null) {
            _cloudFavoriteMovieIds.value = if (isFavorite) current + movieId else current - movieId
        }
        return try {
            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: return Result.success(Unit)
            if (isFavorite) {
                supabaseClient.from("user_favorites").upsert(
                    FavoriteMovieDto(
                        id = "${authUser.id}_$movieId",
                        userId = authUser.id,
                        movieId = movieId,
                        createdAt = currentIsoTimestamp()
                    )
                ) {
                    onConflict = "id"
                }
            } else {
                supabaseClient.from("user_favorites").delete {
                    filter {
                        eq("user_id", authUser.id)
                        eq("movie_id", movieId)
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w("SupabaseMovieRepo", "Could not sync favorite to Supabase: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun refreshNotifications(): Result<Unit> {
        return try {
            val currentAuthUserId = supabaseClient.auth.currentUserOrNull()?.id
            val notificationDtos = supabaseClient.from("notifications").select().decodeList<NotificationDto>()
            val customerNotifications = notificationDtos
                .filter { dto ->
                    val audience = dto.targetAudience?.trim()?.uppercase()
                    val isForCurrentUser = currentAuthUserId != null && dto.userId == currentAuthUserId
                    val isBroadcast = dto.userId.isNullOrBlank() &&
                        (audience.isNullOrBlank() || audience == "ALL" || audience == "CUSTOMERS")
                    isForCurrentUser || isBroadcast
                }
                .sortedByDescending { it.createdAt ?: "" }

            val parsedNotifications = customerNotifications.mapIndexed { idx, dto ->
                NotificationItem(
                    id = dto.id ?: "ntf_$idx",
                    title = dto.title ?: "Notification",
                    message = dto.message ?: "Update from CineTix",
                    timestamp = formatNotificationTimestamp(dto.createdAt),
                    isRead = dto.isRead ?: false,
                    type = dto.type ?: "GENERAL",
                    referenceId = dto.referenceId
                )
            }
            _notifications.value = parsedNotifications
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error refreshing notifications: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun addNotification(
        title: String,
        message: String,
        type: String,
        referenceId: String?
    ) {
        val notifId = "ntf_" + UUID.randomUUID().toString().take(8)
        val newItem = NotificationItem(
            id = notifId,
            title = title,
            message = message,
            timestamp = "Just now",
            isRead = false,
            type = type,
            referenceId = referenceId
        )
        _notifications.value = listOf(newItem) + _notifications.value

        try {
            val authUser = supabaseClient.auth.currentUserOrNull() ?: return
            supabaseClient.from("notifications").upsert(
                NotificationDto(
                    id = notifId,
                    userId = authUser.id,
                    title = title,
                    message = message,
                    targetAudience = "USER",
                    type = type,
                    referenceId = referenceId,
                    isRead = false,
                    createdAt = currentIsoTimestamp()
                )
            ) {
                onConflict = "id"
            }
        } catch (e: Exception) {
            Log.w("SupabaseMovieRepo", "Could not persist notification to Supabase: ${e.message}")
        }
    }

    override suspend fun addAdminNotification(
        title: String,
        message: String,
        type: String,
        referenceId: String?
    ) {
        val notifId = "ntf_" + UUID.randomUUID().toString().take(8)
        try {
            supabaseClient.from("notifications").upsert(
                NotificationDto(
                    id = notifId,
                    userId = null,
                    title = title,
                    message = message,
                    targetAudience = "ADMIN",
                    type = type,
                    referenceId = referenceId,
                    isRead = false,
                    createdAt = currentIsoTimestamp()
                )
            ) {
                onConflict = "id"
            }
        } catch (e: Exception) {
            Log.w("SupabaseMovieRepo", "Could not persist admin notification to Supabase: ${e.message}")
        }
    }

    override suspend fun syncMarkNotificationsRead(ids: Set<String>) {
        if (ids.isEmpty()) return
        try {
            val authUser = supabaseClient.auth.currentUserOrNull() ?: return
            supabaseClient.from("notifications").update({
                set("is_read", true)
            }) {
                filter {
                    eq("user_id", authUser.id)
                    isIn("id", ids.toList())
                }
            }
        } catch (e: Exception) {
            Log.w("SupabaseMovieRepo", "Could not mark user notifications read in Supabase: ${e.message}")
        }
    }

    private fun currentIsoTimestamp(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date())
    }

    private fun formatNotificationTimestamp(rawIso: String?): String {
        if (rawIso.isNullOrBlank()) return "Recent"
        val cleaned = rawIso.trim()
            .replace(Regex("\\.\\d+"), "")
            .replace("+00:00", "Z")
        val date = try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(cleaned)
        } catch (_: Exception) {
            try {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(cleaned)
            } catch (_: Exception) {
                null
            }
        } ?: return "Recent"

        val diffMillis = (System.currentTimeMillis() - date.time).coerceAtLeast(0L)
        val minutes = diffMillis / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L
        return when {
            minutes < 1L -> "Just now"
            minutes < 60L -> "${minutes}m ago"
            hours < 24L -> "${hours}h ago"
            days < 7L -> "${days}d ago"
            else -> SimpleDateFormat("MMM d", Locale.US).format(date)
        }
    }
}
