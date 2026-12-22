package com.example.cinetix.data.repository

import android.content.Context
import com.example.cinetix.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    val isLoggedIn: Flow<Boolean>
    suspend fun login(phoneOrEmail: String, password: String): Result<User>
    suspend fun signUp(fullName: String, phoneNumber: String, password: String): Result<User>
    suspend fun loginWithGoogle(context: Context): Result<User>
    suspend fun loginWithGoogleToken(idTokenStr: String, displayName: String? = null, emailOrId: String? = null): Result<User>
    suspend fun sendPasswordReset(phoneOrEmail: String): Result<Unit>
    suspend fun changePassword(newPassword: String): Result<Unit>
    suspend fun logout()
}
