package com.example.cinetix.data.repository

import android.util.Log
import com.example.cinetix.BuildConfig
import com.example.cinetix.data.api.ChapaApiService
import com.example.cinetix.data.api.ChapaInitRequest
import com.example.cinetix.domain.model.Ticket
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

@Serializable
private data class TicketDto(
    @SerialName("id") val id: String,
    @SerialName("booking_reference") val bookingReference: String,
    @SerialName("movie_title") val movieTitle: String,
    @SerialName("cinema_name") val cinemaName: String,
    @SerialName("date") val date: String,
    @SerialName("time") val time: String,
    @SerialName("seats_summary") val seatsSummary: String,
    @SerialName("total_price_etb") val totalPriceEtb: Double,
    @SerialName("qr_code_data") val qrCodeData: String
)

@Serializable
private data class PaymentRecordDto(
    @SerialName("booking_reference") val bookingReference: String,
    @SerialName("chapa_tx_ref") val chapaTxRef: String,
    @SerialName("amount_etb") val amountEtb: Double,
    @SerialName("currency") val currency: String = "ETB",
    @SerialName("payment_method") val paymentMethod: String = "CHAPA",
    @SerialName("status") val status: String = "SUCCESS"
)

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
        totalPriceEtb: Double
    ): Result<Ticket> {
        val ticketId = "tkt_" + UUID.randomUUID().toString().take(8)
        val qrCodeData = "CINETIX-TICKET-$txRef-$cinemaName-$seatsSummary"

        val ticket = Ticket(
            id = ticketId,
            bookingReference = txRef,
            movieTitle = movieTitle,
            cinemaName = cinemaName,
            date = showtimeDate,
            time = showtimeTime,
            seatsSummary = seatsSummary,
            totalPriceEtb = totalPriceEtb,
            qrCodeData = qrCodeData
        )

        // Sync ticket to Supabase tickets table
        try {
            supabaseClient.from("tickets").upsert(
                TicketDto(
                    id = ticket.id,
                    bookingReference = ticket.bookingReference,
                    movieTitle = ticket.movieTitle,
                    cinemaName = ticket.cinemaName,
                    date = ticket.date,
                    time = ticket.time,
                    seatsSummary = ticket.seatsSummary,
                    totalPriceEtb = ticket.totalPriceEtb,
                    qrCodeData = ticket.qrCodeData
                )
            )
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Supabase tickets table sync error: ${e.message}", e)
        }

        // Sync payment record to Supabase payments table
        try {
            supabaseClient.from("payments").upsert(
                PaymentRecordDto(
                    bookingReference = txRef,
                    chapaTxRef = txRef,
                    amountEtb = totalPriceEtb,
                    currency = "ETB",
                    paymentMethod = "CHAPA",
                    status = "SUCCESS"
                )
            )
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Supabase payments table sync notice: ${e.message}")
        }

        return Result.success(ticket)
    }
}
