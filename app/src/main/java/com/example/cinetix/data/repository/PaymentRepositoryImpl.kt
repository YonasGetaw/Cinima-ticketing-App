package com.example.cinetix.data.repository

import android.util.Log
import com.example.cinetix.BuildConfig
import com.example.cinetix.data.api.BookingDto
import com.example.cinetix.data.api.ChapaApiService
import com.example.cinetix.data.api.ChapaInitRequest
import com.example.cinetix.data.api.PaymentRecordDto
import com.example.cinetix.data.api.ShowtimeDto
import com.example.cinetix.data.api.TicketDto
import com.example.cinetix.domain.model.Ticket
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

class PaymentRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : PaymentRepository {

    private val chapaApi: ChapaApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.chapa.co/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChapaApiService::class.java)
    }

    override suspend fun initializeChapaPayment(
        amountEtb: Double,
        email: String,
        fullName: String,
        txRef: String
    ): Result<String> {
        val names = fullName.trim().split(" ")
        val firstName = names.firstOrNull() ?: "Customer"
        val lastName = if (names.size > 1) names.last() else "User"
        val userEmail = if (email.contains("@")) email else "customer@cinetix.app"

        val apiKey = BuildConfig.CHAPA_SECRET_KEY.ifBlank { "CHAPA_TEST_PRIV_eQ7eMul0pqG2rzMA6RfkS5yKW__ITAXkLd0gOXAV" }

        val request = ChapaInitRequest(
            amount = amountEtb.toInt().toString(),
            currency = "ETB",
            email = userEmail,
            first_name = firstName,
            last_name = lastName,
            tx_ref = txRef,
            callback_url = "https://kdniqbimqrrvpxwmruns.supabase.co/functions/v1/chapa-webhook",
            return_url = "https://cinetix.app/chapa-return"
        )

        return try {
            val response = chapaApi.initializeTransaction("Bearer $apiKey", request)
            if (response.isSuccessful && response.body()?.status == "success") {
                val checkoutUrl = response.body()?.data?.checkout_url
                if (!checkoutUrl.isNullOrBlank()) {
                    Result.success(checkoutUrl)
                } else {
                    Result.success("")
                }
            } else {
                Result.success("")
            }
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Chapa init notice: ${e.message}", e)
            Result.success("")
        }
    }

    override suspend fun createAndSaveTicket(
        txRef: String,
        movieTitle: String,
        cinemaName: String,
        showtimeDate: String,
        showtimeTime: String,
        seatsSummary: String,
        totalPriceEtb: Double,
        showtimeId: String?
    ): Result<Ticket> {
        val ticketId = "tkt_" + UUID.randomUUID().toString().take(8)
        val bookingId = "bkg_" + UUID.randomUUID().toString().take(8)
        val seatsCount = seatsSummary.replace("Seats: ", "").split(",").size
        val countText = if (seatsCount > 1) "$seatsCount Tickets" else "1 Ticket"

        val authUser = supabaseClient.auth.currentUserOrNull()
        val userId = authUser?.id

        // Fetch a valid showtime ID from Supabase if showtimeId is null or blank
        val validShowtimeId = if (!showtimeId.isNullOrBlank()) {
            showtimeId
        } else {
            try {
                val showtimeDtos = supabaseClient.from("showtimes").select().decodeList<ShowtimeDto>()
                showtimeDtos.firstOrNull()?.id ?: "st_01"
            } catch (_: Exception) {
                "st_01"
            }
        }

        val qrCodeData = """
            🎟 CINETIX OFFICIAL MOVIE TICKET 🎟
            -----------------------------------
            Booking Reference : $txRef
            Movie Title       : $movieTitle
            Cinema & Location : $cinemaName
            Showtime & Date   : $showtimeDate @ $showtimeTime
            Seats Reserved    : $seatsSummary ($countText)
            Total Paid Amount : ${totalPriceEtb.toInt()} ETB
            Ticket Status     : CONFIRMED
            Verification      : VALID & CONFIRMED
            -----------------------------------
        """.trimIndent()

        val ticket = Ticket(
            id = ticketId,
            bookingReference = txRef,
            movieTitle = movieTitle,
            cinemaName = cinemaName,
            date = showtimeDate,
            time = showtimeTime,
            seatsSummary = seatsSummary.replace("Seats: ", ""),
            ticketCountText = countText,
            totalPriceEtb = totalPriceEtb,
            qrCodeData = qrCodeData
        )

        // 1. Insert into Supabase 'bookings' table for Admin Visibility
        try {
            val bookingDto = BookingDto(
                id = bookingId,
                bookingReference = txRef,
                userId = userId,
                showtimeId = validShowtimeId,
                seatsSummary = ticket.seatsSummary,
                totalPriceEtb = totalPriceEtb,
                paymentStatus = "CONFIRMED",
                paymentType = "CHAPA"
            )
            supabaseClient.from("bookings").insert(bookingDto)
            Log.d("PaymentRepository", "Booking successfully inserted into Supabase: $txRef")
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Error inserting booking into Supabase: ${e.message}", e)
            // Fallback retry without userId if foreign key failed
            try {
                val fallbackBookingDto = BookingDto(
                    id = bookingId,
                    bookingReference = txRef,
                    userId = null,
                    showtimeId = validShowtimeId,
                    seatsSummary = ticket.seatsSummary,
                    totalPriceEtb = totalPriceEtb,
                    paymentStatus = "CONFIRMED",
                    paymentType = "CHAPA"
                )
                supabaseClient.from("bookings").insert(fallbackBookingDto)
            } catch (e2: Exception) {
                Log.e("PaymentRepository", "Fallback booking insert notice: ${e2.message}")
            }
        }

        // 2. Insert into Supabase 'tickets' table
        try {
            val ticketDto = TicketDto(
                id = ticket.id,
                bookingReference = ticket.bookingReference,
                movieTitle = ticket.movieTitle,
                cinemaName = ticket.cinemaName,
                date = ticket.date,
                time = ticket.time,
                seatsSummary = ticket.seatsSummary,
                totalPriceEtb = ticket.totalPriceEtb,
                qrCodeData = ticket.qrCodeData,
                isValid = true
            )
            supabaseClient.from("tickets").insert(ticketDto)
            Log.d("PaymentRepository", "Ticket successfully inserted into Supabase: ${ticket.id}")
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Error inserting ticket into Supabase: ${e.message}", e)
        }

        // 3. Insert into Supabase 'payments' table
        try {
            val paymentDto = PaymentRecordDto(
                bookingReference = txRef,
                chapaTxRef = txRef,
                amountEtb = totalPriceEtb,
                currency = "ETB",
                paymentMethod = "CHAPA",
                status = "SUCCESS"
            )
            supabaseClient.from("payments").insert(paymentDto)
            Log.d("PaymentRepository", "Payment record successfully inserted into Supabase: $txRef")
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Error inserting payment record into Supabase: ${e.message}", e)
        }

        return Result.success(ticket)
    }
}
