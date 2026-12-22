package com.example.cinetix.data.repository

import android.util.Log
import com.example.cinetix.BuildConfig
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.sanitizeApiErrorMessage
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.data.api.BookingDto
import com.example.cinetix.data.api.ChapaApiService
import com.example.cinetix.data.api.ChapaInitRequest
import com.example.cinetix.data.api.ChapaV2Customer
import com.example.cinetix.data.api.ChapaV2InitRequest
import com.example.cinetix.data.api.PaymentRecordDto
import com.example.cinetix.data.api.ShowtimeDto
import com.example.cinetix.data.api.TicketDto
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.TicketStatus
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.roundToInt

class PaymentRepositoryImpl(
    private val supabaseClient: SupabaseClient
) : PaymentRepository {

    private val chapaV1Api: ChapaApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.chapa.co/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChapaApiService::class.java)
    }

    private val chapaV2Api: ChapaApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.chapa.global/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChapaApiService::class.java)
    }

    private fun resolveChapaApiKey(): String = BuildConfig.CHAPA_SECRET_KEY.trim()

    private fun isV2Key(key: String): Boolean = key.startsWith("CHAPA_", ignoreCase = true)

    private fun buildVerifyFailureMessage(txStatus: String?, rawErr: String?): String = when {
        txStatus.equals("pending", ignoreCase = true) ->
            "Payment is still pending. Please finish paying in Chapa checkout first."
        !txStatus.isNullOrBlank() ->
            "Payment is not completed yet (status: $txStatus). Please finish payment first."
        else ->
            sanitizeApiErrorMessage(
                rawMessage = rawErr,
                context = ErrorContext.PAYMENT,
                fallback = "Payment not completed yet. Please try again."
            )
    }

    private fun currentIsoTimestamp(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date())
    }

    override suspend fun initializeChapaPayment(
        amountEtb: Double,
        email: String,
        fullName: String,
        txRef: String
    ): Result<String> {
        val apiKey = resolveChapaApiKey()
        if (apiKey.isBlank()) {
            return Result.failure(IllegalStateException("Payment service key is not configured."))
        }

        val names = fullName.trim().split(" ").filter { it.isNotBlank() }
        val firstName = names.firstOrNull() ?: "Customer"
        val lastName = if (names.size > 1) names.last() else "User"
        val userEmail = if (email.contains("@")) email.trim() else "customer@cinetix.app"
        val callbackUrl = "https://kdniqbimqrrvpxwmruns.supabase.co/functions/v1/chapa-webhook"
        val returnUrl = "https://cinetix.app/chapa-return"

        return try {
            val response = if (isV2Key(apiKey)) {
                val amountMinorUnits = (amountEtb * 100.0).roundToInt().coerceAtLeast(100)
                chapaV2Api.initializeHostedV2(
                    authHeader = "Bearer $apiKey",
                    idempotencyKey = txRef,
                    request = ChapaV2InitRequest(
                        amount = amountMinorUnits,
                        currency = "ETB",
                        merchant_reference = txRef,
                        callback_url = callbackUrl,
                        return_url = returnUrl,
                        customer = ChapaV2Customer(
                            email = userEmail,
                            first_name = firstName,
                            last_name = lastName
                        )
                    )
                )
            } else {
                chapaV1Api.initializeTransaction(
                    authHeader = "Bearer $apiKey",
                    request = ChapaInitRequest(
                        amount = amountEtb.toInt().coerceAtLeast(1).toString(),
                        currency = "ETB",
                        email = userEmail,
                        first_name = firstName,
                        last_name = lastName,
                        tx_ref = txRef,
                        callback_url = callbackUrl,
                        return_url = returnUrl
                    )
                )
            }
            val body = response.body()
            val checkoutUrl = body?.data?.checkout_url
            if (response.isSuccessful && body?.status.equals("success", ignoreCase = true) && !checkoutUrl.isNullOrBlank()) {
                Result.success(checkoutUrl)
            } else {
                val errDetail = body?.message ?: response.errorBody()?.string()
                Log.e("PaymentRepository", "Chapa init failed (${response.code()}): $errDetail")
                val safeMsg = sanitizeApiErrorMessage(
                    rawMessage = errDetail,
                    context = ErrorContext.PAYMENT,
                    fallback = "Unable to start Chapa checkout. Please try again."
                )
                Result.failure(IllegalStateException(safeMsg))
            }
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Chapa init exception: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        context = ErrorContext.PAYMENT,
                        fallback = "Unable to connect to Chapa checkout. Please try again."
                    )
                )
            )
        }
    }

    override suspend fun verifyChapaPayment(txRef: String): Result<String?> {
        val apiKey = resolveChapaApiKey()
        if (apiKey.isBlank()) {
            return Result.failure(IllegalStateException("Payment service key is not configured."))
        }

        return try {
            val verificationResult = if (isV2Key(apiKey)) {
                val response = chapaV2Api.verifyPaymentV2("Bearer $apiKey", txRef)
                val body = response.body()
                val txStatus = body?.data?.status
                if (response.isSuccessful &&
                    body?.status.equals("success", ignoreCase = true) &&
                    txStatus.equals("success", ignoreCase = true)
                ) {
                    Result.success(body?.data?.chapa_reference ?: body?.data?.merchant_reference ?: txRef)
                } else {
                    Result.failure(
                        IllegalStateException(
                            buildVerifyFailureMessage(txStatus, body?.message ?: response.errorBody()?.string())
                        )
                    )
                }
            } else {
                val response = chapaV1Api.verifyTransaction("Bearer $apiKey", txRef)
                val body = response.body()
                val txStatus = body?.data?.status
                if (response.isSuccessful &&
                    body?.status.equals("success", ignoreCase = true) &&
                    txStatus.equals("success", ignoreCase = true)
                ) {
                    Result.success(body?.data?.reference ?: txRef)
                } else {
                    Result.failure(
                        IllegalStateException(
                            buildVerifyFailureMessage(txStatus, body?.message ?: response.errorBody()?.string())
                        )
                    )
                }
            }
            verificationResult
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Chapa verify exception: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        context = ErrorContext.PAYMENT,
                        fallback = "Could not verify payment. Please check your connection and try again."
                    )
                )
            )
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
        showtimeId: String?,
        paymentType: String,
        movieTitleAmharic: String?,
        posterUrl: String,
        cinemaLocation: String,
        hall: String,
        chapaReference: String?
    ): Result<Ticket> {
        val cleanSeats = seatsSummary.replace("Seats: ", "").trim()
        val seatsCount = cleanSeats.split(",").count { it.isNotBlank() }.coerceAtLeast(1)
        val countText = if (seatsCount > 1) "$seatsCount Tickets" else "1 Ticket"

        val authUser = supabaseClient.auth.currentUserOrNull()
        val userId = authUser?.id
            ?: return Result.failure(IllegalStateException("Please sign in to complete your booking."))

        return try {
            val validShowtimeId = if (!showtimeId.isNullOrBlank()) {
                showtimeId
            } else {
                val showtimeDtos = supabaseClient.from("showtimes").select().decodeList<ShowtimeDto>()
                showtimeDtos.firstOrNull()?.id
                    ?: return Result.failure(IllegalStateException("No valid showtime selected."))
            }

            val ticketId = "tkt_" + UUID.randomUUID().toString().take(8)
            val bookingId = "bkg_" + UUID.randomUUID().toString().take(8)
            val normalizedMethod = paymentType.trim().uppercase().ifBlank { "CHAPA" }

            val draftTicket = Ticket(
                id = ticketId,
                bookingReference = txRef,
                movieTitle = movieTitle,
                movieTitleAmharic = movieTitleAmharic,
                cinemaName = cinemaName,
                cinemaLocation = cinemaLocation,
                date = showtimeDate,
                time = showtimeTime,
                hall = hall,
                seatsSummary = cleanSeats,
                ticketCountText = countText,
                totalPriceEtb = totalPriceEtb,
                qrCodeData = "",
                posterUrl = posterUrl,
                status = TicketStatus.UPCOMING
            )
            val ticket = draftTicket.copy(qrCodeData = draftTicket.fullQrScanPayload)

            // 1. Upsert into Supabase 'bookings' table (strictly scoped to signed-in user)
            val bookingDto = BookingDto(
                id = bookingId,
                bookingReference = txRef,
                userId = userId,
                showtimeId = validShowtimeId,
                seatsSummary = ticket.seatsSummary,
                totalPriceEtb = totalPriceEtb,
                paymentStatus = "CONFIRMED",
                paymentType = normalizedMethod
            )
            supabaseClient.from("bookings").upsert(bookingDto) {
                onConflict = "booking_reference"
            }

            // 2. Insert into Supabase 'tickets' table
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
            supabaseClient.from("tickets").upsert(ticketDto) {
                onConflict = "id"
            }

            // 3. Upsert into Supabase 'payments' table on chapa_tx_ref (webhook-safe)
            val paymentDto = PaymentRecordDto(
                bookingReference = txRef,
                chapaTxRef = txRef,
                amountEtb = totalPriceEtb,
                currency = "ETB",
                paymentMethod = normalizedMethod,
                status = "SUCCESS",
                chapaReference = chapaReference ?: txRef,
                paidAt = currentIsoTimestamp()
            )
            supabaseClient.from("payments").upsert(paymentDto) {
                onConflict = "chapa_tx_ref"
            }

            Result.success(ticket)
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Error saving booking/ticket: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        context = ErrorContext.PAYMENT,
                        fallback = "Payment succeeded, but we could not save your ticket right now. Please check your connection and try verifying again."
                    )
                )
            )
        }
    }
}
