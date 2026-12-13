package com.example.cinetix.data.repository

import com.example.cinetix.domain.model.User

interface UserRepository {
    suspend fun fetchUserProfile(userId: String): Result<User>
    suspend fun updateUserProfile(user: User): Result<User>
    suspend fun fetchUserBookingStats(userId: String): Result<UserBookingStats>
}

data class UserBookingStats(
    val totalBookings: Int,
    val upcomingMovies: Int,
    val moviesWatched: Int
)
