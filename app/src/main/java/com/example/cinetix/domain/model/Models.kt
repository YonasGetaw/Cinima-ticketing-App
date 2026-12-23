package com.example.cinetix.domain.model

import kotlin.math.roundToInt

import com.example.cinetix.core.components.SeatItem

data class MovieCastMember(
    val name: String,
    val imageUrl: String? = null
)

data class Movie(
    val id: String,
    val title: String,
    val titleAmharic: String? = null,
    val subtitle: String? = null,
    val production: String? = null,
    val genre: String,
    val category: String, // "Ethiopian", "Hollywood", "Bollywood", "Action", "Drama", "Comedy", "Romance"
    val rating: Double,
    val durationMinutes: Int,
    val releaseYear: Int,
    val language: String,
    val synopsis: String,
    val director: String,
    val cast: List<String>,
    val castMembers: List<MovieCastMember> = emptyList(),
    val posterUrl: String,
    val backdropUrl: String,
    val trailerUrl: String? = null,
    val isFeatured: Boolean = false,
    val isNowShowing: Boolean = true,
    val isComingSoon: Boolean = false,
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

enum class TicketStatus {
    UPCOMING, USED, CANCELLED
}

data class Ticket(
    val id: String,
    val bookingReference: String,
    val movieTitle: String,
    val movieTitleAmharic: String? = null,
    val cinemaName: String,
    val cinemaLocation: String = "Bole, Addis Ababa",
    val date: String,
    val time: String,
    val hall: String = "Hall 2 · 2D",
    val seatsSummary: String,
    val ticketCountText: String = "2 Tickets",
    val totalPriceEtb: Double,
    val qrCodeData: String,
    val posterUrl: String = "",
    val status: TicketStatus = TicketStatus.UPCOMING,
    val isValid: Boolean = true,
    val purchasedSnacks: List<SnackOrderItem> = emptyList()
) {
    val fullQrScanPayload: String
        get() {
            val titleStr = if (!movieTitleAmharic.isNullOrEmpty()) "$movieTitle ($movieTitleAmharic)" else movieTitle
            val snacksStr = if (purchasedSnacks.isNotEmpty()) {
                "\nSnacks: " + purchasedSnacks.joinToString(", ") { "${it.quantity}x ${it.snack.name}" }
            } else ""
            return """
                CINETIX OFFICIAL TICKET
                Ref: $bookingReference
                Movie: $titleStr
                Cinema: $cinemaName ($cinemaLocation)
                Showtime: $date @ $time ($hall)
                Seats: $seatsSummary ($ticketCountText)
                Total Paid: ${totalPriceEtb.roundToInt()} ETB$snacksStr
                Status: ${status.name}
            """.trimIndent()
        }
}

data class Snack(
    val id: String,
    val name: String,
    val category: String, // "Popcorn", "Drinks", "Combos", "Fast Food", "Ethiopian Snacks"
    val priceEtb: Double,
    val imageUrl: String,
    val description: String
)

data class SnackOrderItem(
    val snack: Snack,
    val quantity: Int
)

data class SnackOrder(
    val id: String,
    val orderReference: String,
    val orderNumber: String,
    val items: List<SnackOrderItem>,
    val linkedBookingRef: String,
    val cinemaName: String,
    val deliveryMethod: String,
    val subtotalEtb: Double,
    val feeEtb: Double,
    val totalEtb: Double,
    val qrCodeData: String,
    val timestamp: Long = System.currentTimeMillis()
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
    val type: String = "GENERAL",
    val referenceId: String? = null
)

data class MovieReview(
    val id: String,
    val movieId: String,
    val userId: String,
    val userName: String,
    val bookingReference: String,
    val rating: Double,
    val reviewText: String,
    val createdAt: String = "Just now"
)
