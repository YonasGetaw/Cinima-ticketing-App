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
    val tx_ref: String?,
    val reference: String? = null
)

data class ChapaV2Customer(
    val email: String,
    val first_name: String,
    val last_name: String
)

data class ChapaV2InitRequest(
    val amount: Int,
    val currency: String = "ETB",
    val merchant_reference: String,
    val callback_url: String,
    val return_url: String = "https://cinetix.app/chapa-return",
    val customer: ChapaV2Customer
)

data class ChapaV2VerifyResponse(
    val status: String?,
    val message: String?,
    val data: ChapaV2VerifyData?
)

data class ChapaV2VerifyData(
    val status: String?,
    val amount: Long?,
    val currency: String?,
    val merchant_reference: String?,
    val chapa_reference: String? = null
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

    @POST("v2/payments/hosted")
    suspend fun initializeHostedV2(
        @Header("Authorization") authHeader: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: ChapaV2InitRequest
    ): Response<ChapaInitResponse>

    @GET("v2/payments/{reference}/verify")
    suspend fun verifyPaymentV2(
        @Header("Authorization") authHeader: String,
        @Path("reference") reference: String
    ): Response<ChapaV2VerifyResponse>
}
