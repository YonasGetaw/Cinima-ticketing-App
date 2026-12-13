package com.example.cinetix.data.repository

import com.example.cinetix.domain.model.Ticket

interface PaymentRepository {
    suspend fun initializeChapaPayment(
        amountEtb: Double,
        email: String,
        fullName: String,
        txRef: String
    ): Result<String>

    suspend fun createAndSaveTicket(
        txRef: String,
        movieTitle: String,
        cinemaName: String,
        showtimeDate: String,
        showtimeTime: String,
        seatsSummary: String,
        totalPriceEtb: Double,
        showtimeId: String? = null
    ): Result<Ticket>
}
