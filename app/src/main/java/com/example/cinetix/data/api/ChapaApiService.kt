package com.example.cinetix.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

data class ChapaInitRequest(
    val amount: String,
    val currency: String = "ETB",
    val email: String,
    val first_name: String,
    val last_name: String,
    val tx_ref: String,
    val callback_url: String = "https://standard.chapa.co/pay/callback",
    val return_url: String = "https://cinetix.app/chapa-return",
    val customization: Map<String, String> = mapOf("title" to "CineTix Ticket Payment")
)

data class ChapaInitResponse(
    val message: String?,
    val status: String?,
    val data: ChapaData?
)

data class ChapaData(
    val checkout_url: String?
)

data class ChapaVerifyResponse(
    val message: String?,
    val status: String?,
    val data: ChapaVerifyData?
)

data class ChapaVerifyData(
    val status: String?,
    val amount: Double?,
    val currency: String?,
    val tx_ref: String?
)

interface ChapaApiService {

    @POST("v1/transaction/initialize")
    suspend fun initializeTransaction(
        @Header("Authorization") authHeader: String,
        @Body request: ChapaInitRequest
    ): Response<ChapaInitResponse>

    @GET("v1/transaction/verify/{tx_ref}")
    suspend fun verifyTransaction(
        @Header("Authorization") authHeader: String,
        @Path("tx_ref") txRef: String
    ): Response<ChapaVerifyResponse>
}
