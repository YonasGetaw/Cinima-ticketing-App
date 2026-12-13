package com.example.cinetix.data.repository

import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.components.SeatStatus
import com.example.cinetix.domain.model.Booking
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.NotificationItem
import com.example.cinetix.domain.model.PopularCinema
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.SnackOrderItem
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.TicketStatus
import com.example.cinetix.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object MockDataRepository {

    val sampleUser = User(
        id = "usr_guest",
        fullName = "Guest User",
        phoneOrEmail = "0954447749",
        rewardPoints = 100
    )

    val heroSlides = listOf(
        Movie(
            id = "m_1",
            title = "Yegna Guzo",
            titleAmharic = "የኛ ጉዞ",
            genre = "Adventure",
            category = "Ethiopian Movies",
            rating = 4.9,
            durationMinutes = 134,
            releaseYear = 2025,
            language = "Amharic",
            synopsis = "An inspiring journey across Ethiopia's breathtaking landscapes, capturing human resilience, ancient heritage, and friendship.",
            director = "Ermias Tadesse",
            cast = listOf("Girum Ermias", "Mahder Assefa", "Solomon Bogale"),
            posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600",
            backdropUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1000",
            isFeatured = true,
            isFavorite = true
        )
    )

    val sampleMovies = listOf(
        heroSlides[0]
    )

    private val _moviesFlow = MutableStateFlow(sampleMovies)
    val moviesFlow: StateFlow<List<Movie>> = _moviesFlow

    fun updateMovies(newList: List<Movie>) {
        if (newList.isNotEmpty()) {
            _moviesFlow.value = newList
        }
    }

    val comingSoonMovies = listOf(
        ComingSoonMovie(
            id = "cs_1",
            title = "Lions of Adwa",
            titleAmharic = "የአድዋ አንበሶች",
            openingDate = "Opens Dec 18",
            posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600"
        )
    )

    val popularCinemas = listOf(
        PopularCinema(
            id = "pc_1",
            name = "Edna Mall Cinema",
            location = "Bole, Addis Ababa",
            startingPriceEtb = 200.0,
            imageUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=600",
            showtimes = listOf("14:30", "17:45", "20:30")
        )
    )

    val sampleCinemas = listOf(
        Cinema("c_1", "Edna Mall Cinema", "Bole", "Bole Road, Edna Mall 3rd Floor", listOf("Standard", "VIP 3D"))
    )

    val sampleShowtimes = listOf(
        Showtime("st_1", "m_1", "c_1", "Today", "14:30", "Hall 1", "VIP 3D", 200.0)
    )

    val sampleSnacks = listOf(
        Snack(
            id = "small_popcorn",
            name = "Small Popcorn",
            category = "Popcorn",
            priceEtb = 120.0,
            imageUrl = "https://images.unsplash.com/photo-1578849278619-e73505e9610f?w=600",
            description = "Warm salted butter kernels"
        )
    )

    val sampleNotifications = listOf(
        NotificationItem("n_1", "Welcome to CineTix!", "Book your favorite movie tickets instantly.", "Just now", false)
    )

    fun getSeatsForShowtime(showtimeId: String): List<SeatItem> {
        val seats = mutableListOf<SeatItem>()
        val rows = listOf("A", "B", "C", "D", "E")
        for (r in rows) {
            for (num in 1..8) {
                val seatId = "$r$num"
                val status = when {
                    seatId in listOf("A3", "B5", "D2", "E7") -> SeatStatus.RESERVED
                    r == "E" -> SeatStatus.VIP
                    else -> SeatStatus.AVAILABLE
                }
                val price = if (r == "E") 300.0 else 200.0
                seats.add(SeatItem(seatId, r, num, status, price))
            }
        }
        return seats
    }

    private val _userBookings = MutableStateFlow<List<Booking>>(emptyList())
    val userBookings: StateFlow<List<Booking>> = _userBookings

    private val _userTickets = MutableStateFlow<List<Ticket>>(emptyList())
    val userTickets: StateFlow<List<Ticket>> = _userTickets

    private val _cinemasFlow = MutableStateFlow(sampleCinemas)
    val cinemasFlow: StateFlow<List<Cinema>> = _cinemasFlow

    private val _showtimesFlow = MutableStateFlow(sampleShowtimes)
    val showtimesFlow: StateFlow<List<Showtime>> = _showtimesFlow

    private val _snacksFlow = MutableStateFlow(sampleSnacks)
    val snacksFlow: StateFlow<List<Snack>> = _snacksFlow

    private val _notificationsFlow = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notificationsFlow: StateFlow<List<NotificationItem>> = _notificationsFlow

    fun updateCinemas(newList: List<Cinema>) {
        if (newList.isNotEmpty()) {
            _cinemasFlow.value = newList
        }
    }

    fun updateShowtimes(newList: List<Showtime>) {
        if (newList.isNotEmpty()) {
            _showtimesFlow.value = newList
        }
    }

    fun updateSnacks(newList: List<Snack>) {
        if (newList.isNotEmpty()) {
            _snacksFlow.value = newList
        }
    }

    fun updateNotifications(newList: List<NotificationItem>) {
        _notificationsFlow.value = newList
    }

    fun markAllNotificationsAsRead() {
        _notificationsFlow.value = _notificationsFlow.value.map { it.copy(isRead = true) }
    }

    fun updateTickets(newList: List<Ticket>) {
        _userTickets.value = newList
    }

    fun addBooking(booking: Booking) {
        _userBookings.value = listOf(booking) + _userBookings.value
    }

    fun addTicket(ticket: Ticket) {
        _userTickets.value = listOf(ticket) + _userTickets.value
    }

    fun attachSnacksToBookingRef(bookingRef: String, snacks: List<SnackOrderItem>) {
        _userTickets.value = _userTickets.value.map { ticket ->
            if (ticket.bookingReference == bookingRef) {
                val updatedList = ticket.purchasedSnacks + snacks
                ticket.copy(purchasedSnacks = updatedList)
            } else {
                ticket
            }
        }
    }
}
