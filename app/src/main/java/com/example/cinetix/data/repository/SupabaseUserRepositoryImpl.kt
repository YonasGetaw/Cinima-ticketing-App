package com.example.cinetix.data.repository

import android.util.Log
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.utils.ErrorContext
import com.example.cinetix.core.utils.toUserFriendlyMessage
import com.example.cinetix.data.api.BookingDto
import com.example.cinetix.data.api.ProfileDto
import com.example.cinetix.data.api.TicketDto
import com.example.cinetix.domain.model.User
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.firstOrNull

class SupabaseUserRepositoryImpl(
    private val supabaseClient: SupabaseClient,
    private val userPreferences: UserPreferences
) : UserRepository {

    override suspend fun fetchUserProfile(userId: String): Result<User> {
        return try {
            val dtos = supabaseClient.from("profiles")
                .select { filter { eq("id", userId) } }
                .decodeList<ProfileDto>()

            val dto = dtos.firstOrNull()
            if (dto != null) {
                val localAvatar = userPreferences.userSession.firstOrNull()?.avatarUrl
                val user = User(
                    id = dto.id,
                    fullName = dto.fullName ?: "CineTix User",
                    phoneOrEmail = dto.phoneOrEmail ?: "",
                    role = dto.role ?: "CUSTOMER",
                    avatarUrl = localAvatar,
                    rewardPoints = dto.rewardPoints ?: 100
                )
                userPreferences.saveUserSession(user)
                Result.success(user)
            } else {
                Result.failure(NoSuchElementException("Profile not found in Supabase."))
            }
        } catch (e: Exception) {
            Log.e("SupabaseUserRepo", "Error fetching profile from Supabase: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.toUserFriendlyMessage(
                        context = ErrorContext.GENERAL,
                        fallback = "Unable to load profile details right now."
                    )
                )
            )
        }
    }

    override suspend fun updateUserProfile(user: User): Result<User> {
        return try {
            val dto = ProfileDto(
                id = user.id,
                fullName = user.fullName,
                phoneOrEmail = user.phoneOrEmail,
                role = user.role,
                rewardPoints = user.rewardPoints
            )

            // Direct push / upsert into Supabase 'profiles' table
            supabaseClient.from("profiles").upsert(dto)
            userPreferences.saveUserSession(user)
            Log.d("SupabaseUserRepo", "Profile pushed successfully to Supabase for ${user.fullName}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e("SupabaseUserRepo", "Error pushing profile to Supabase: ${e.message}", e)
            // Save local session as fallback
            userPreferences.saveUserSession(user)
            Result.success(user)
        }
    }

    override suspend fun fetchUserBookingStats(userId: String): Result<UserBookingStats> {
        return try {
            val bookingDtos = try {
                supabaseClient.from("bookings")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<BookingDto>()
            } catch (_: Exception) {
                emptyList()
            }

            val bookingByRef = bookingDtos
                .mapNotNull { booking ->
                    booking.bookingReference?.let { ref -> ref to booking }
                }
                .toMap()
            val userRefs = bookingByRef.keys.toList()

            val ticketDtos = if (userRefs.isNotEmpty()) {
                try {
                    supabaseClient.from("tickets")
                        .select { filter { isIn("booking_reference", userRefs) } }
                        .decodeList<TicketDto>()
                } catch (_: Exception) {
                    emptyList()
                }
            } else {
                emptyList()
            }

            val totalBookings = bookingDtos.size.coerceAtLeast(ticketDtos.size)
            val upcoming = ticketDtos.count { dto ->
                val status = dto.bookingReference?.let { bookingByRef[it]?.paymentStatus }?.uppercase() ?: "CONFIRMED"
                status != "CANCELLED" && status != "REFUNDED" && dto.isValid != false
            }
            val watched = ticketDtos.count { dto ->
                val status = dto.bookingReference?.let { bookingByRef[it]?.paymentStatus }?.uppercase() ?: "CONFIRMED"
                status != "CANCELLED" && status != "REFUNDED" && dto.isValid == false
            }

            val stats = UserBookingStats(
                totalBookings = totalBookings,
                upcomingMovies = upcoming,
                moviesWatched = watched
            )
            Result.success(stats)
        } catch (e: Exception) {
            Log.e("SupabaseUserRepo", "Error fetching booking stats: ${e.message}", e)
            Result.success(UserBookingStats(0, 0, 0))
        }
    }
}
