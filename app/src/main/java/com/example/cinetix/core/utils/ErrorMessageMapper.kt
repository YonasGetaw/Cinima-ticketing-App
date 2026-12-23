package com.example.cinetix.core.utils

import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

enum class ErrorContext {
    AUTH,
    PAYMENT,
    BOOKING,
    GENERAL
}

fun Throwable.toUserFriendlyMessage(
    context: ErrorContext = ErrorContext.GENERAL,
    fallback: String = defaultFallbackFor(context)
): String {
    if (this is UnknownHostException || this is ConnectException) {
        return "No internet connection. Please check your Wi-Fi or mobile data and try again."
    }
    if (this is SocketTimeoutException) {
        return "Connection timed out. Please check your internet and try again."
    }
    return sanitizeApiErrorMessage(message, context, fallback)
}

fun sanitizeApiErrorMessage(
    rawMessage: String?,
    context: ErrorContext = ErrorContext.GENERAL,
    fallback: String = defaultFallbackFor(context)
): String {
    val raw = rawMessage?.trim().orEmpty()
    if (raw.isEmpty()) return fallback

    val lower = raw.lowercase()

    // 1. Connectivity & timeouts
    if (lower.contains("unable to resolve host") ||
        lower.contains("no address associated") ||
        lower.contains("failed to connect") ||
        lower.contains("network is unreachable") ||
        lower.contains("connection reset")
    ) {
        return "No internet connection. Please check your Wi-Fi or mobile data and try again."
    }
    if (lower.contains("timeout") || lower.contains("timed out")) {
        return "Connection timed out. Please try again."
    }

    // 2. Context-specific friendly mappings
    when (context) {
        ErrorContext.AUTH -> mapAuthMessage(lower)?.let { return it }
        ErrorContext.PAYMENT -> mapPaymentMessage(lower)?.let { return it }
        ErrorContext.BOOKING -> mapBookingMessage(lower)?.let { return it }
        ErrorContext.GENERAL -> {}
    }

    // 3. Extract JSON "message" field if present, then strip any Ktor/Retrofit URL/Headers lines
    val extractedJsonMsg = Regex(""""message"\s*:\s*"([^"]+)"""")
        .find(raw)
        ?.groupValues
        ?.getOrNull(1)

    val candidate = (extractedJsonMsg ?: raw)
        .substringBefore("\nURL:")
        .substringBefore(" URL:")
        .substringBefore("\nHeaders:")
        .substringBefore(" Headers:")
        .trim()

    if (candidate.isEmpty() || containsTechnicalDetails(candidate)) {
        return fallback
    }

    return candidate
}

private fun mapAuthMessage(lower: String): String? = when {
    lower.contains("invalid login credentials") || lower.contains("invalid_credentials") ->
        "Incorrect email/phone or password. Please check your details and try again."
    lower.contains("email not confirmed") ->
        "Please verify your email address before signing in."
    lower.contains("user already registered") ||
        lower.contains("already been registered") ||
        lower.contains("already exists") ->
        "An account with this email or phone already exists. Please sign in instead."
    lower.contains("password should be at least") || lower.contains("weak_password") ->
        "Password must be at least 6 characters long."
    lower.contains("rate limit") || lower.contains("too many requests") || lower.contains("429") ->
        "Too many attempts. Please wait a moment and try again."
    lower.contains("unable to validate email") || lower.contains("invalid email") ->
        "Please enter a valid email address."
    lower.contains("signup is disabled") || lower.contains("signups not allowed") ->
        "Registration is currently unavailable. Please try again later."
    lower.contains("jwt") || lower.contains("refresh_token") || lower.contains("session expired") ->
        "Your session has expired. Please sign in again."
    lower.contains("google") && lower.contains("cancel") ->
        "Google Sign-In was canceled."
    else -> null
}

private fun mapPaymentMessage(lower: String): String? = when {
    lower.contains("still pending") ->
        "Payment is still pending. Please finish paying in Chapa checkout first."
    lower.contains("please sign in") ->
        "Please sign in to complete your payment."
    lower.contains("unauthorized") || lower.contains("invalid api key") ||
        lower.contains("invalid key") || lower.contains("401") || lower.contains("403") ->
        "Payment service could not authorize this request. Please try again or contact support."
    lower.contains("amount") && lower.contains("invalid") ->
        "Invalid payment amount. Please go back and try again."
    lower.contains("email") && lower.contains("invalid") ->
        "Please check your profile email address and try again."
    lower.contains("duplicate") || lower.contains("23505") ->
        "This transaction reference was already used. Please go back and start a new payment."
    lower.contains("payment status is") ->
        "Payment was not completed yet. Please finish payment in checkout."
    else -> null
}

private fun mapBookingMessage(lower: String): String? = when {
    lower.contains("please sign in") ->
        "Please sign in to continue."
    lower.contains("row-level security") || lower.contains("permission denied") || lower.contains("42501") ->
        "You don't have permission for this action. Please sign in again."
    lower.contains("null value in column") || lower.contains("23502") ->
        "Required information is missing. Please check your details and try again."
    lower.contains("duplicate") || lower.contains("23505") ->
        "This booking already exists."
    else -> null
}

private fun containsTechnicalDetails(text: String): Boolean {
    val lower = text.lowercase()
    return lower.contains("http://") ||
        lower.contains("https://") ||
        lower.contains("supabase.co") ||
        lower.contains("api.chapa.co") ||
        lower.contains("url:") ||
        lower.contains("headers:") ||
        lower.contains("postgrest") ||
        lower.contains("ktor") ||
        lower.contains("retrofit") ||
        lower.contains("okhttp") ||
        lower.contains("violates") ||
        lower.contains("constraint") ||
        lower.contains("relation \"") ||
        lower.contains("exception") ||
        (text.startsWith("{") && text.endsWith("}"))
}

private fun defaultFallbackFor(context: ErrorContext): String = when (context) {
    ErrorContext.AUTH -> "Authentication failed. Please check your details and try again."
    ErrorContext.PAYMENT -> "Payment could not be completed. Please try again."
    ErrorContext.BOOKING -> "Unable to complete your request. Please try again."
    ErrorContext.GENERAL -> "Something went wrong. Please try again."
}
