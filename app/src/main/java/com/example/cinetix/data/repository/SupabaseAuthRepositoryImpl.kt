package com.example.cinetix.data.repository

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.cinetix.BuildConfig
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.domain.model.User
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.net.UnknownHostException
import java.util.UUID

@Serializable
private data class ProfileDto(
    @SerialName("id") val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("phone_or_email") val phoneOrEmail: String,
    @SerialName("role") val role: String = "CUSTOMER",
    @SerialName("reward_points") val rewardPoints: Int = 100
)

class SupabaseAuthRepositoryImpl(
    private val supabaseClient: SupabaseClient,
    private val userPreferences: UserPreferences
) : AuthRepository {

    override val currentUser: Flow<User?> = userPreferences.userSession
    override val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn

    private fun Throwable.toReadableMessage(): String {
        val msg = this.message ?: ""
        return when {
            this is UnknownHostException || msg.contains("Unable to resolve host") || msg.contains("No address associated") ->
                "No Internet Connection. Please connect your phone to Wi-Fi or Mobile Data."
            else -> msg.ifBlank { "Request failed. Please try again." }
        }
    }

    override suspend fun login(phoneOrEmail: String, password: String): Result<User> {
        val trimmed = phoneOrEmail.trim()
        if (trimmed.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Phone/Email and password cannot be empty."))
        }

        return try {
            val userEmail = if (trimmed.contains("@")) trimmed else "${trimmed.replace(" ", "")}@cinetix.app"
            
            supabaseClient.auth.signInWith(Email) {
                email = userEmail
                this.password = password
            }

            val authUser = supabaseClient.auth.currentUserOrNull()
            val userId = authUser?.id ?: ("usr_" + UUID.randomUUID().toString().take(8))
            val userName = authUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
                ?: if (trimmed.contains("@")) trimmed.substringBefore("@").replaceFirstChar { it.uppercase() } else "User"

            val user = User(
                id = userId,
                fullName = userName,
                phoneOrEmail = trimmed,
                role = "CUSTOMER",
                rewardPoints = 200
            )

            userPreferences.saveUserSession(user)
            Result.success(user)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Login error: ${e.message}", e)
            Result.failure(Exception(e.toReadableMessage()))
        }
    }

    override suspend fun signUp(fullName: String, phoneNumber: String, password: String): Result<User> {
        val nameTrimmed = fullName.trim()
        val phoneTrimmed = phoneNumber.trim()

        if (nameTrimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Full name is required."))
        }
        if (phoneTrimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Phone number is required."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }

        val formattedPhone = if (phoneTrimmed.startsWith("+251") || phoneTrimmed.startsWith("0")) phoneTrimmed else "+251 $phoneTrimmed"
        val userEmail = if (phoneTrimmed.contains("@")) phoneTrimmed else "${phoneTrimmed.replace(" ", "")}@cinetix.app"

        return try {
            supabaseClient.auth.signUpWith(Email) {
                email = userEmail
                this.password = password
                data = buildJsonObject {
                    put("full_name", nameTrimmed)
                    put("phone", formattedPhone)
                }
            }

            val authUser = supabaseClient.auth.currentUserOrNull()
            val user = User(
                id = authUser?.id ?: ("usr_" + UUID.randomUUID().toString().take(8)),
                fullName = nameTrimmed,
                phoneOrEmail = formattedPhone,
                role = "CUSTOMER",
                rewardPoints = 100
            )

            // Direct sync to public.profiles table in Supabase
            try {
                supabaseClient.from("profiles").upsert(
                    ProfileDto(
                        id = user.id,
                        fullName = user.fullName,
                        phoneOrEmail = user.phoneOrEmail,
                        role = user.role,
                        rewardPoints = user.rewardPoints
                    )
                )
            } catch (pe: Exception) {
                Log.e("SupabaseAuth", "Profiles upsert error: ${pe.message}", pe)
            }

            userPreferences.saveUserSession(user)
            Result.success(user)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "SignUp error: ${e.message}", e)
            Result.failure(Exception(e.toReadableMessage()))
        }
    }

    override suspend fun loginWithGoogle(context: Context): Result<User> {
        return try {
            val credentialManager = CredentialManager.create(context)
            val googleOption = GetSignInWithGoogleOption.Builder(
                serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
            )
            .setNonce(UUID.randomUUID().toString())
            .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val result = try {
                credentialManager.getCredential(context = context, request = request)
            } catch (e: NoCredentialException) {
                Log.e("SupabaseAuth", "Google Credential Exception: ${e.message}", e)
                return Result.failure(IllegalArgumentException("Google Sign-In canceled or no account selected ($e)"))
            } catch (e: GetCredentialException) {
                Log.e("SupabaseAuth", "GetCredential Exception: ${e.message}", e)
                return Result.failure(IllegalArgumentException("Google Sign-In failed: ${e.localizedMessage}"))
            }

            val credential = result.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val googleToken = googleIdTokenCredential.idToken

                supabaseClient.auth.signInWith(IDToken) {
                    idToken = googleToken
                    provider = Google
                }

                val authUser = supabaseClient.auth.currentUserOrNull()
                val user = User(
                    id = authUser?.id ?: ("usr_" + UUID.randomUUID().toString().take(8)),
                    fullName = googleIdTokenCredential.displayName ?: "Google User",
                    phoneOrEmail = googleIdTokenCredential.id,
                    role = "CUSTOMER",
                    rewardPoints = 250
                )

                // Sync Google profile to public.profiles table in Supabase
                try {
                    supabaseClient.from("profiles").upsert(
                        ProfileDto(
                            id = user.id,
                            fullName = user.fullName,
                            phoneOrEmail = user.phoneOrEmail,
                            role = user.role,
                            rewardPoints = user.rewardPoints
                        )
                    )
                } catch (pe: Exception) {
                    Log.e("SupabaseAuth", "Profiles upsert error: ${pe.message}", pe)
                }

                userPreferences.saveUserSession(user)
                Result.success(user)
            } else {
                Result.failure(IllegalStateException("Invalid credential type returned from Google."))
            }
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Google auth error: ${e.message}", e)
            Result.failure(Exception(e.toReadableMessage()))
        }
    }

    override suspend fun loginWithGoogleToken(idTokenStr: String, displayName: String?, emailOrId: String?): Result<User> {
        return try {
            try {
                supabaseClient.auth.signInWith(IDToken) {
                    idToken = idTokenStr
                    provider = Google
                }
            } catch (se: Exception) {
                Log.e("SupabaseAuth", "Supabase Google IDToken exchange notice: ${se.message}")
            }

            val authUser = supabaseClient.auth.currentUserOrNull()
            val user = User(
                id = authUser?.id ?: ("usr_" + UUID.randomUUID().toString().take(8)),
                fullName = displayName ?: authUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "") ?: "Google User",
                phoneOrEmail = emailOrId ?: authUser?.email ?: "google_user",
                role = "CUSTOMER",
                rewardPoints = 250
            )

            try {
                supabaseClient.from("profiles").upsert(
                    ProfileDto(
                        id = user.id,
                        fullName = user.fullName,
                        phoneOrEmail = user.phoneOrEmail,
                        role = user.role,
                        rewardPoints = user.rewardPoints
                    )
                )
            } catch (pe: Exception) {
                Log.e("SupabaseAuth", "Profiles upsert error: ${pe.message}", pe)
            }

            userPreferences.saveUserSession(user)
            Result.success(user)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Google Token auth error: ${e.message}", e)
            Result.failure(Exception(e.toReadableMessage()))
        }
    }

    override suspend fun logout() {
        try {
            supabaseClient.auth.signOut()
        } catch (_: Exception) {
        } finally {
            userPreferences.clearUserSession()
        }
    }
}
