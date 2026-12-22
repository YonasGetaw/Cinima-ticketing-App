package com.example.cinetix.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorMessageMapperTest {

    @Test
    fun supabaseInvalidCredentialsWithUrl_isMappedWithoutLeakingUrl() {
        val raw = """
            Invalid login credentials
            URL: https://kdniqbimqrrvpxwmruns.supabase.co/auth/v1/token?grant_type=password
            Headers: [Authorization=[Bearer secret]]
        """.trimIndent()

        val result = sanitizeApiErrorMessage(raw, ErrorContext.AUTH)
        assertFalse(result.contains("https://"))
        assertFalse(result.contains("supabase.co"))
        assertFalse(result.contains("URL:"))
        assertEquals(
            "Incorrect email/phone or password. Please check your details and try again.",
            result
        )
    }

    @Test
    fun supabaseDuplicateUserWithUrl_isMappedCleanly() {
        val raw = """
            User already registered
            URL: https://kdniqbimqrrvpxwmruns.supabase.co/auth/v1/signup
        """.trimIndent()

        val result = sanitizeApiErrorMessage(raw, ErrorContext.AUTH)
        assertFalse(result.contains("https://"))
        assertEquals(
            "An account with this email or phone already exists. Please sign in instead.",
            result
        )
    }

    @Test
    fun unknownHostAndTimeoutExceptions_returnFriendlyMessages() {
        val hostErr = UnknownHostException("Unable to resolve host \"api.chapa.co\": No address associated with hostname")
            .toUserFriendlyMessage(ErrorContext.PAYMENT)
        assertFalse(hostErr.contains("api.chapa.co"))
        assertEquals(
            "No internet connection. Please check your Wi-Fi or mobile data and try again.",
            hostErr
        )

        val timeoutErr = SocketTimeoutException("failed to connect to api.chapa.co/1.2.3.4 after 10000ms")
            .toUserFriendlyMessage(ErrorContext.PAYMENT)
        assertFalse(timeoutErr.contains("api.chapa.co"))
        assertEquals("Connection timed out. Please check your internet and try again.", timeoutErr)
    }

    @Test
    fun chapaJsonErrorAndApiUrlDump_neverExposeRawUrlOrJson() {
        val jsonMsg = """{"message":"The email field must be a valid email address.","status":"failed"}"""
        val clean = sanitizeApiErrorMessage(jsonMsg, ErrorContext.PAYMENT)
        assertFalse(clean.contains("{"))
        assertEquals("The email field must be a valid email address.", clean)

        val rawUrlDump = "RestException: Failed calling https://api.chapa.co/v1/transaction/initialize"
        val fallback = sanitizeApiErrorMessage(rawUrlDump, ErrorContext.PAYMENT)
        assertFalse(fallback.contains("https://"))
        assertFalse(fallback.contains("chapa.co"))
        assertEquals("Payment could not be completed. Please try again.", fallback)
    }
}
