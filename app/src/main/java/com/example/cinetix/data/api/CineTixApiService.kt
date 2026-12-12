package com.example.cinetix.data.api

import com.example.cinetix.domain.model.Booking
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.NotificationItem
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CineTixApiService {

    @POST("api/auth/login")
    suspend fun login(
        @Body credentials: Map<String, String>
    ): Response<User>

    @POST("api/auth/register")
    suspend fun register(
        @Body userData: Map<String, String>
    ): Response<User>

    @GET("api/movies")
    suspend fun getMovies(
        @Query("category") category: String? = null
    ): Response<List<Movie>>

    @GET("api/movies/{id}")
    suspend fun getMovieDetail(
        @Path("id") movieId: String
    ): Response<Movie>

    @GET("api/cinemas")
    suspend fun getCinemas(): Response<List<Cinema>>

    @GET("api/showtimes")
    suspend fun getShowtimes(
        @Query("movieId") movieId: String,
        @Query("date") date: String
    ): Response<List<Showtime>>

    @GET("api/snacks")
    suspend fun getSnacks(): Response<List<Snack>>

    @POST("api/bookings")
    suspend fun createBooking(
        @Body bookingData: Map<String, Any>
    ): Response<Booking>

    @GET("api/tickets")
    suspend fun getTickets(
        @Query("userId") userId: String
    ): Response<List<Ticket>>

    @GET("api/notifications")
    suspend fun getNotifications(
        @Query("userId") userId: String
    ): Response<List<NotificationItem>>
}
