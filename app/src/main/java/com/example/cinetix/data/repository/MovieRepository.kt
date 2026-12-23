package com.example.cinetix.data.repository

import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.MovieReview
import com.example.cinetix.domain.model.NotificationItem
import com.example.cinetix.domain.model.PopularCinema
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.SnackOrderItem
import com.example.cinetix.domain.model.Ticket
import kotlinx.coroutines.flow.StateFlow

interface MovieRepository {
    val movies: StateFlow<List<Movie>>
    val heroSlides: StateFlow<List<Movie>>
    val comingSoonMovies: StateFlow<List<ComingSoonMovie>>
    val popularCinemas: StateFlow<List<PopularCinema>>
    val cinemas: StateFlow<List<Cinema>>
    val showtimes: StateFlow<List<Showtime>>
    val snacks: StateFlow<List<Snack>>
    val userTickets: StateFlow<List<Ticket>>
    val notifications: StateFlow<List<NotificationItem>>
    val cloudFavoriteMovieIds: StateFlow<Set<String>?>
    val isLoading: StateFlow<Boolean>
    val errorMessage: StateFlow<String?>

    suspend fun fetchHomeData(): Result<Unit>
    suspend fun fetchSeatsForShowtime(
        cinemaId: String,
        hallName: String,
        showtimeId: String,
        basePriceEtb: Double
    ): Result<List<SeatItem>>
    suspend fun findAlreadyBookedSeats(
        showtimeId: String,
        requestedSeatIds: List<String>
    ): Result<List<String>>
    suspend fun fetchMovieReviews(movieId: String): Result<List<MovieReview>>
    suspend fun submitMovieReview(movieId: String, rating: Double, reviewText: String, bookingRef: String): Result<Unit>
    suspend fun syncFavoriteMovie(movieId: String, isFavorite: Boolean): Result<Unit>
    suspend fun addNotification(
        title: String,
        message: String,
        type: String = "GENERAL",
        referenceId: String? = null
    )
    suspend fun addAdminNotification(
        title: String,
        message: String,
        type: String = "GENERAL",
        referenceId: String? = null
    )
    suspend fun refreshNotifications(): Result<Unit>
    suspend fun syncMarkNotificationsRead(ids: Set<String>)
    fun addTicket(ticket: Ticket)
    fun attachSnacksToBookingRef(bookingRef: String, snacks: List<SnackOrderItem>)
    fun markAllNotificationsAsRead()
}
