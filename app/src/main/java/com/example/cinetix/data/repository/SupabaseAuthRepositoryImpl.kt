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
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.data.api.ProfileDto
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
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

class SupabaseAuthRepositoryImpl(
    private val supabaseClient: SupabaseClient,
    private val userPreferences: UserPreferences
) : AuthRepository {

    override val currentUser: Flow<User?> = userPreferences.userSession
    override val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn

    private fun Throwable.toReadableMessage(): String =
        toUserFriendlyMessage(
            context = ErrorContext.AUTH,
            fallback = "Authentication failed. Please check your details and try again."
        )

    private fun toAuthEmail(phoneOrEmail: String): String {
        val trimmed = phoneOrEmail.trim()
        return if (trimmed.contains("@")) trimmed else "${trimmed.replace(" ", "")}@cinetix.app"
    }

    private suspend fun fetchExistingProfile(userId: String): ProfileDto? {
        return try {
            supabaseClient.from("profiles")
                .select { filter { eq("id", userId) } }
                .decodeList<ProfileDto>()
                .firstOrNull()
        } catch (e: Exception) {
            Log.w("SupabaseAuth", "Profile fetch notice: ${e.message}")
            null
        }
    }

    override suspend fun login(phoneOrEmail: String, password: String): Result<User> {
        val trimmed = phoneOrEmail.trim()
        if (trimmed.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Phone/Email and password cannot be empty."))
        }

        return try {
            supabaseClient.auth.signInWith(Email) {
                email = toAuthEmail(trimmed)
                this.password = password
            }

            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: return Result.failure(IllegalStateException("Unable to load authenticated user."))
            val profile = fetchExistingProfile(authUser.id)
            val fallbackName = authUser.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
                ?: if (trimmed.contains("@")) trimmed.substringBefore("@").replaceFirstChar { it.uppercase() } else "User"

            val user = User(
                id = authUser.id,
                fullName = profile?.fullName?.takeIf { it.isNotBlank() } ?: fallbackName,
                phoneOrEmail = profile?.phoneOrEmail?.takeIf { it.isNotBlank() } ?: trimmed,
                role = profile?.role?.takeIf { it.isNotBlank() } ?: "CUSTOMER",
                rewardPoints = profile?.rewardPoints ?: 100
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

        val formattedPhone = if (phoneTrimmed.startsWith("+251") || phoneTrimmed.startsWith("0") || phoneTrimmed.contains("@")) {
            phoneTrimmed
        } else {
            "+251 $phoneTrimmed"
        }

        return try {
            supabaseClient.auth.signUpWith(Email) {
                email = toAuthEmail(phoneTrimmed)
                this.password = password
                data = buildJsonObject {
                    put("full_name", nameTrimmed)
                    put("phone", formattedPhone)
                }
            }

            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: return Result.failure(IllegalStateException("Account created. Please verify your email and sign in."))

            val user = User(
                id = authUser.id,
                fullName = nameTrimmed,
                phoneOrEmail = formattedPhone,
                role = "CUSTOMER",
                rewardPoints = 100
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
                return Result.failure(IllegalArgumentException("Google Sign-In canceled or no account selected."))
            } catch (e: GetCredentialException) {
                Log.e("SupabaseAuth", "GetCredential Exception: ${e.message}", e)
                return Result.failure(IllegalArgumentException("Google Sign-In failed: ${e.localizedMessage}"))
            }

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                loginWithGoogleToken(
                    idTokenStr = googleIdTokenCredential.idToken,
                    displayName = googleIdTokenCredential.displayName,
                    emailOrId = googleIdTokenCredential.id
                )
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
            supabaseClient.auth.signInWith(IDToken) {
                idToken = idTokenStr
                provider = Google
            }

            val authUser = supabaseClient.auth.currentUserOrNull()
                ?: return Result.failure(IllegalStateException("Google authentication did not return a valid session."))
            val existingProfile = fetchExistingProfile(authUser.id)

            val user = User(
                id = authUser.id,
                fullName = existingProfile?.fullName?.takeIf { it.isNotBlank() }
                    ?: displayName
                    ?: authUser.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
                    ?: "Google User",
                phoneOrEmail = existingProfile?.phoneOrEmail?.takeIf { it.isNotBlank() }
                    ?: emailOrId
                    ?: authUser.email
                    ?: "",
                role = existingProfile?.role?.takeIf { it.isNotBlank() } ?: "CUSTOMER",
                rewardPoints = existingProfile?.rewardPoints ?: 100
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

    override suspend fun sendPasswordReset(phoneOrEmail: String): Result<Unit> {
        val trimmed = phoneOrEmail.trim()
        if (trimmed.isEmpty() || !trimmed.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter your registered email address."))
        }
        return try {
            supabaseClient.auth.resetPasswordForEmail(trimmed)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Password reset error: ${e.message}", e)
            Result.failure(Exception(e.toReadableMessage()))
        }
    }

    override suspend fun changePassword(newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        return try {
            supabaseClient.auth.updateUser {
                password = newPassword
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Change password error: ${e.message}", e)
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
