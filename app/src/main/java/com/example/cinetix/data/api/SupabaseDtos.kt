package com.example.cinetix.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    @SerialName("id") val id: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("phone_or_email") val phoneOrEmail: String? = null,
    @SerialName("role") val role: String? = "CUSTOMER",
    @SerialName("reward_points") val rewardPoints: Int? = 100
)

@Serializable
data class CastMemberDto(
    @SerialName("name") val name: String? = null,
    @SerialName("imageUrl") val imageUrl: String? = null
)

@Serializable
data class MovieDto(
    @SerialName("id") val id: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("title_amharic") val titleAmharic: String? = null,
    @SerialName("subtitle") val subtitle: String? = null,
    @SerialName("production") val production: String? = null,
    @SerialName("casts") val casts: List<CastMemberDto>? = null,
    @SerialName("genre") val genre: String? = null,
    @SerialName("category") val category: String? = null,
    @SerialName("rating") val rating: Double? = null,
    @SerialName("duration_minutes") val durationMinutes: Int? = null,
    @SerialName("release_year") val releaseYear: Int? = null,
    @SerialName("language") val language: String? = null,
    @SerialName("synopsis") val synopsis: String? = null,
    @SerialName("director") val director: String? = null,
    @SerialName("poster_url") val posterUrl: String? = null,
    @SerialName("backdrop_url") val backdropUrl: String? = null,
    @SerialName("trailer_url") val trailerUrl: String? = null,
    @SerialName("is_featured") val isFeatured: Boolean? = null,
    @SerialName("is_now_showing") val isNowShowing: Boolean? = null,
    @SerialName("is_coming_soon") val isComingSoon: Boolean? = null
)

@Serializable
data class CinemaDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("location_name") val locationName: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("hall_types") val hallTypes: List<String>? = null
)

@Serializable
data class HallDto(
    @SerialName("id") val id: String? = null,
    @SerialName("cinema_id") val cinemaId: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("format") val format: String? = null,
    @SerialName("rows_count") val rowsCount: Int? = 8,
    @SerialName("cols_count") val colsCount: Int? = 10,
    @SerialName("vip_rows") val vipRows: List<String>? = null,
    @SerialName("disabled_seats") val disabledSeats: List<String>? = null
)

@Serializable
data class ShowtimeDto(
    @SerialName("id") val id: String? = null,
    @SerialName("movie_id") val movieId: String? = null,
    @SerialName("cinema_id") val cinemaId: String? = null,
    @SerialName("date") val date: String? = null,
    @SerialName("time") val time: String? = null,
    @SerialName("hall_name") val hallName: String? = null,
    @SerialName("format") val format: String? = null,
    @SerialName("ticket_price_etb") val ticketPriceEtb: Double? = null
)

@Serializable
data class BookingDto(
    @SerialName("id") val id: String? = null,
    @SerialName("booking_reference") val bookingReference: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("showtime_id") val showtimeId: String? = null,
    @SerialName("seats_summary") val seatsSummary: String? = null,
    @SerialName("total_price_etb") val totalPriceEtb: Double? = null,
    @SerialName("payment_status") val paymentStatus: String? = "CONFIRMED",
    @SerialName("payment_type") val paymentType: String? = "CHAPA"
)

@Serializable
data class PaymentRecordDto(
    @SerialName("booking_reference") val bookingReference: String? = null,
    @SerialName("chapa_tx_ref") val chapaTxRef: String? = null,
    @SerialName("amount_etb") val amountEtb: Double? = null,
    @SerialName("currency") val currency: String? = "ETB",
    @SerialName("payment_method") val paymentMethod: String? = "CHAPA",
    @SerialName("status") val status: String? = "SUCCESS",
    @SerialName("chapa_reference") val chapaReference: String? = null,
    @SerialName("paid_at") val paidAt: String? = null
)

@Serializable
data class TicketDto(
    @SerialName("id") val id: String? = null,
    @SerialName("booking_reference") val bookingReference: String? = null,
    @SerialName("movie_title") val movieTitle: String? = null,
    @SerialName("cinema_name") val cinemaName: String? = null,
    @SerialName("date") val date: String? = null,
    @SerialName("time") val time: String? = null,
    @SerialName("seats_summary") val seatsSummary: String? = null,
    @SerialName("total_price_etb") val totalPriceEtb: Double? = null,
    @SerialName("qr_code_data") val qrCodeData: String? = null,
    @SerialName("is_valid") val isValid: Boolean? = true
)

@Serializable
data class SnackDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("category") val category: String? = null,
    @SerialName("price_etb") val priceEtb: Double? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("description") val description: String? = null
)

@Serializable
data class SnackOrderDto(
    @SerialName("id") val id: String? = null,
    @SerialName("order_reference") val orderReference: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("booking_reference") val bookingReference: String? = null,
    @SerialName("items_summary") val itemsSummary: String? = null,
    @SerialName("total_price_etb") val totalPriceEtb: Double? = null,
    @SerialName("status") val status: String? = "PENDING"
)

@Serializable
data class FavoriteMovieDto(
    @SerialName("id") val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("movie_id") val movieId: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class NotificationDto(
    @SerialName("id") val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("target_audience") val targetAudience: String? = null,
    @SerialName("type") val type: String? = "GENERAL",
    @SerialName("reference_id") val referenceId: String? = null,
    @SerialName("is_read") val isRead: Boolean? = false,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class MovieReviewDto(
    @SerialName("id") val id: String? = null,
    @SerialName("movie_id") val movieId: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("user_name") val userName: String? = null,
    @SerialName("booking_reference") val bookingReference: String? = null,
    @SerialName("rating") val rating: Double? = 5.0,
    @SerialName("review_text") val reviewText: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)
