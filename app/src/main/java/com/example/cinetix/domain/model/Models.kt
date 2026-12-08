package com.example.cinetix.domain.model

import com.example.cinetix.core.components.SeatItem

data class Movie(
    val id: String,
    val title: String,
    val titleAmharic: String? = null,
    val genre: String,
    val category: String, // "Ethiopian", "Hollywood", "Bollywood", "Action", "Drama", "Comedy", "Romance"
    val rating: Double,
    val durationMinutes: Int,
    val releaseYear: Int,
    val language: String,
    val synopsis: String,
    val director: String,
    val cast: List<String>,
    val posterUrl: String,
    val backdropUrl: String,
    val isFeatured: Boolean = false,
    val isFavorite: Boolean = false
)

data class ComingSoonMovie(
    val id: String,
    val title: String,
    val titleAmharic: String? = null,
    val openingDate: String,
    val posterUrl: String
)

data class PopularCinema(
    val id: String,
    val name: String,
    val location: String,
    val startingPriceEtb: Double,
    val imageUrl: String,
    val showtimes: List<String>
)

data class Cinema(
    val id: String,
    val name: String,
    val locationName: String, // "Bole", "Kazanchis", "Piassa"
    val address: String,
    val hallTypes: List<String> // "VIP 3D", "IMAX 2D", "Standard"
)

data class Showtime(
    val id: String,
    val movieId: String,
    val cinemaId: String,
    val date: String, // "2026-03-30"
    val time: String, // "14:30", "17:00", "20:00"
    val hallName: String,
    val format: String, // "2D", "3D", "IMAX"
    val ticketPriceEtb: Double
)

enum class PaymentType {
    TELEBIRR, CBE_BIRR, BANK_CARD, BANK_TRANSFER
}

data class Booking(
    val id: String,
    val bookingReference: String,
    val movie: Movie,
    val cinema: Cinema,
    val showtime: Showtime,
    val selectedSeats: List<SeatItem>,
    val selectedSnacks: List<SnackOrderItem>,
    val totalPriceEtb: Double,
    val paymentType: PaymentType,
    val isPaid: Boolean,
    val bookingTimestamp: Long
)

data class Ticket(
    val id: String,
    val bookingReference: String,
    val movieTitle: String,
    val cinemaName: String,
    val date: String,
    val time: String,
    val seatsSummary: String,
    val snacksSummary: String? = null,
    val totalPriceEtb: Double,
    val qrCodeData: String,
    val isValid: Boolean = true
)

data class Snack(
    val id: String,
    val name: String,
    val category: String, // "Popcorn", "Beverages", "Combos", "Sweets"
    val priceEtb: Double,
    val imageUrl: String,
    val description: String
)

data class SnackOrderItem(
    val snack: Snack,
    val quantity: Int
)

data class User(
    val id: String,
    val fullName: String,
    val phoneOrEmail: String,
    val role: String = "CUSTOMER",
    val avatarUrl: String? = null,
    val rewardPoints: Int = 120
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean = false,
    val targetRoute: String? = null
)
