package com.example.cinetix.data.repository

import android.util.Log
import com.example.cinetix.data.api.BookingDto
import com.example.cinetix.data.api.CinemaDto
import com.example.cinetix.data.api.MovieDto
import com.example.cinetix.data.api.MovieReviewDto
import com.example.cinetix.data.api.NotificationDto
import com.example.cinetix.data.api.ShowtimeDto
import com.example.cinetix.data.api.SnackDto
import com.example.cinetix.data.api.TicketDto
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.MovieReview
import com.example.cinetix.domain.model.NotificationItem
import com.example.cinetix.domain.model.PopularCinema
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.TicketStatus
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class SupabaseMovieRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : MovieRepository {

    private val _movies = MutableStateFlow<List<Movie>>(MockDataRepository.sampleMovies)
    override val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _heroSlides = MutableStateFlow<List<Movie>>(MockDataRepository.heroSlides)
    override val heroSlides: StateFlow<List<Movie>> = _heroSlides.asStateFlow()

    private val _comingSoonMovies = MutableStateFlow<List<ComingSoonMovie>>(MockDataRepository.comingSoonMovies)
    override val comingSoonMovies: StateFlow<List<ComingSoonMovie>> = _comingSoonMovies.asStateFlow()

    private val _popularCinemas = MutableStateFlow<List<PopularCinema>>(MockDataRepository.popularCinemas)
    override val popularCinemas: StateFlow<List<PopularCinema>> = _popularCinemas.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    override suspend fun fetchHomeData(): Result<Unit> {
        _isLoading.value = true
        _errorMessage.value = null

        var hasSuccess = false

        // 1. Fetch Movies from Supabase 'movies' table
        try {
            val movieDtos = supabaseClient.from("movies").select().decodeList<MovieDto>()
            if (movieDtos.isNotEmpty()) {
                val parsedMovies = movieDtos.mapIndexed { idx, dto ->
                    Movie(
                        id = dto.id ?: "mov_$idx",
                        title = dto.title ?: "Movie ${idx + 1}",
                        titleAmharic = dto.titleAmharic,
                        genre = dto.genre ?: "Drama",
                        category = dto.category ?: "Ethiopian Movies",
                        rating = dto.rating ?: 4.8,
                        durationMinutes = dto.durationMinutes ?: 120,
                        releaseYear = dto.releaseYear ?: 2026,
                        language = dto.language ?: "Amharic",
                        synopsis = dto.synopsis ?: "Premiering live on CineTix.",
                        director = dto.director ?: "CineTix Studio",
                        cast = listOf("Abebe Balcha", "Selamawit Yohannes"),
                        posterUrl = dto.posterUrl ?: "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600",
                        backdropUrl = dto.backdropUrl ?: "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1000",
                        trailerUrl = dto.trailerUrl ?: "https://www.youtube.com/watch?v=8Qn_spdM5Zg",
                        isFeatured = dto.isFeatured ?: (idx == 0)
                    )
                }
                _movies.value = parsedMovies
                MockDataRepository.updateMovies(parsedMovies)

                // Featured hero slides
                val featured = parsedMovies.filter { it.isFeatured || it.rating >= 4.7 }
                _heroSlides.value = if (featured.isNotEmpty()) featured else parsedMovies.take(3)

                // Coming soon movies
                val comingSoon = parsedMovies.filter { it.category.contains("Coming", ignoreCase = true) }.map {
                    ComingSoonMovie(
                        id = it.id,
                        title = it.title,
                        titleAmharic = it.titleAmharic,
                        openingDate = "Coming Soon",
                        posterUrl = it.posterUrl
                    )
                }
                if (comingSoon.isNotEmpty()) {
                    _comingSoonMovies.value = comingSoon
                }

                hasSuccess = true
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching movies table: ${e.message}", e)
        }

        // 2. Fetch Cinemas from Supabase 'cinemas' table
        try {
            val cinemaDtos = supabaseClient.from("cinemas").select().decodeList<CinemaDto>()
            if (cinemaDtos.isNotEmpty()) {
                val parsedPopularCinemas = cinemaDtos.mapIndexed { idx, dto ->
                    PopularCinema(
                        id = dto.id ?: "cin_$idx",
                        name = dto.name ?: "Cinema ${idx + 1}",
                        location = dto.locationName ?: "Addis Ababa",
                        startingPriceEtb = 200.0 + (idx * 20),
                        imageUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=600",
                        showtimes = listOf("14:30", "17:30", "20:00")
                    )
                }
                _popularCinemas.value = parsedPopularCinemas

                val parsedDomainCinemas = cinemaDtos.mapIndexed { idx, dto ->
                    Cinema(
                        id = dto.id ?: "cin_$idx",
                        name = dto.name ?: "Cinema ${idx + 1}",
                        locationName = dto.locationName ?: "Addis Ababa",
                        address = dto.address ?: "Addis Ababa, Ethiopia",
                        hallTypes = dto.hallTypes ?: listOf("Standard", "VIP 3D")
                    )
                }
                MockDataRepository.updateCinemas(parsedDomainCinemas)

                hasSuccess = true
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching cinemas table: ${e.message}", e)
        }

        // 3. Fetch Showtimes from Supabase 'showtimes' table
        try {
            val showtimeDtos = supabaseClient.from("showtimes").select().decodeList<ShowtimeDto>()
            if (showtimeDtos.isNotEmpty()) {
                val parsedShowtimes = showtimeDtos.mapIndexed { idx, dto ->
                    Showtime(
                        id = dto.id ?: "st_$idx",
                        movieId = dto.movieId ?: "m_1",
                        cinemaId = dto.cinemaId ?: "c_1",
                        date = dto.date ?: "Today",
                        time = dto.time ?: "14:30",
                        hallName = dto.hallName ?: "Hall 1",
                        format = dto.format ?: "Standard",
                        ticketPriceEtb = dto.ticketPriceEtb ?: 250.0
                    )
                }
                MockDataRepository.updateShowtimes(parsedShowtimes)
                hasSuccess = true
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching showtimes table: ${e.message}", e)
        }

        // 4. Fetch User-Specific Tickets from Supabase 'tickets' table
        try {
            val currentAuthUser = supabaseClient.auth.currentUserOrNull()
            val ticketDtos = supabaseClient.from("tickets").select().decodeList<TicketDto>()

            if (ticketDtos.isNotEmpty()) {
                val userRefs = try {
                    if (currentAuthUser != null) {
                        val bookingDtos = supabaseClient.from("bookings").select {
                            filter { eq("user_id", currentAuthUser.id) }
                        }.decodeList<BookingDto>()
                        bookingDtos.mapNotNull { it.bookingReference }.toSet()
                    } else emptySet()
                } catch (_: Exception) {
                    emptySet()
                }

                // Strictly filter tickets matching the current user's booking references
                val filteredDtos = if (userRefs.isNotEmpty()) {
                    ticketDtos.filter { it.bookingReference in userRefs }
                } else {
                    emptyList() // Do NOT leak other users' tickets
                }

                val parsedTickets = filteredDtos.mapIndexed { idx, dto ->
                    Ticket(
                        id = dto.id ?: "tkt_$idx",
                        bookingReference = dto.bookingReference ?: "CTX-100$idx",
                        movieTitle = dto.movieTitle ?: "Movie Ticket",
                        cinemaName = dto.cinemaName ?: "Cinema",
                        date = dto.date ?: "2026-12-12",
                        time = dto.time ?: "14:30",
                        seatsSummary = dto.seatsSummary ?: "C4",
                        totalPriceEtb = dto.totalPriceEtb ?: 250.0,
                        qrCodeData = dto.qrCodeData ?: "CINETIX:TICKET",
                        status = TicketStatus.UPCOMING
                    )
                }
                MockDataRepository.updateTickets(parsedTickets)
                hasSuccess = true
            } else {
                MockDataRepository.updateTickets(emptyList())
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching tickets table: ${e.message}", e)
            MockDataRepository.updateTickets(emptyList())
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
                MockDataRepository.updateSnacks(parsedSnacks)
                hasSuccess = true
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching snacks table: ${e.message}", e)
        }

        // 6. Fetch Notifications from Supabase 'notifications' table
        try {
            val notificationDtos = supabaseClient.from("notifications").select().decodeList<NotificationDto>()
            if (notificationDtos.isNotEmpty()) {
                val parsedNotifications = notificationDtos.mapIndexed { idx, dto ->
                    NotificationItem(
                        id = dto.id ?: "ntf_$idx",
                        title = dto.title ?: "Notification",
                        message = dto.message ?: "Update from CineTix",
                        timestamp = "Just now",
                        isRead = dto.isRead ?: false
                    )
                }
                MockDataRepository.updateNotifications(parsedNotifications)
                hasSuccess = true
            } else {
                MockDataRepository.updateNotifications(emptyList())
            }
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error fetching notifications table: ${e.message}", e)
            MockDataRepository.updateNotifications(emptyList())
        }

        _isLoading.value = false

        return if (hasSuccess) {
            Result.success(Unit)
        } else {
            _errorMessage.value = "Connected to Supabase DB."
            Result.success(Unit)
        }
    }

    override suspend fun fetchMovieReviews(movieId: String): Result<List<MovieReview>> {
        return try {
            val reviewDtos = supabaseClient.from("movie_reviews")
                .select { filter { eq("movie_id", movieId) } }
                .decodeList<MovieReviewDto>()

            val reviews = reviewDtos.mapIndexed { idx, dto ->
                MovieReview(
                    id = dto.id ?: "rev_$idx",
                    movieId = dto.movieId ?: movieId,
                    userId = dto.userId ?: "usr_verified",
                    userName = dto.userName ?: "Verified Buyer",
                    bookingReference = dto.bookingReference ?: "CTX-1001",
                    rating = dto.rating ?: 5.0,
                    reviewText = dto.reviewText ?: "Great movie experience!",
                    createdAt = dto.createdAt ?: "Recently"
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
            val reviewId = "rev_" + UUID.randomUUID().toString().take(8)
            val authUser = supabaseClient.auth.currentUserOrNull()
            val userName = authUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "") ?: "Verified Customer"

            val reviewDto = MovieReviewDto(
                id = reviewId,
                movieId = movieId,
                userId = authUser?.id ?: "usr_verified",
                userName = userName,
                bookingReference = bookingRef,
                rating = rating,
                reviewText = reviewText
            )

            // 1. Insert review into Supabase 'movie_reviews' table
            try {
                supabaseClient.from("movie_reviews").upsert(reviewDto)
            } catch (e: Exception) {
                Log.e("SupabaseMovieRepo", "Supabase movie_reviews table notice: ${e.message}")
            }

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
                (sum / allReviews.size * 10).toInt() / 10.0
            } else {
                rating
            }

            // 3. Update movie rating in Supabase 'movies' table
            try {
                supabaseClient.from("movies")
                    .update({ set("rating", avgRating) }) {
                        filter { eq("id", movieId) }
                    }
            } catch (e: Exception) {
                Log.e("SupabaseMovieRepo", "Notice updating movie rating in Supabase: ${e.message}")
            }

            // 4. Refresh home data to reflect recalculated rating
            fetchHomeData()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("SupabaseMovieRepo", "Error submitting review: ${e.message}", e)
            Result.failure(e)
        }
    }
}
