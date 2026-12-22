package com.example.cinetix.core.di

import android.content.Context
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.network.SupabaseClientModule
import com.example.cinetix.data.repository.AuthRepository
import com.example.cinetix.data.repository.MovieRepository
import com.example.cinetix.data.repository.PaymentRepository
import com.example.cinetix.data.repository.PaymentRepositoryImpl
import com.example.cinetix.data.repository.SupabaseAuthRepositoryImpl
import com.example.cinetix.data.repository.SupabaseMovieRepositoryImpl
import com.example.cinetix.data.repository.SupabaseUserRepositoryImpl
import com.example.cinetix.data.repository.UserRepository
import io.github.jan.supabase.SupabaseClient

object CineTixContainer {
    val supabaseClient: SupabaseClient by lazy { SupabaseClientModule.client }

    val movieRepository: MovieRepository by lazy {
        SupabaseMovieRepositoryImpl(supabaseClient)
    }

    val paymentRepository: PaymentRepository by lazy {
        PaymentRepositoryImpl(supabaseClient)
    }

    fun authRepository(context: Context): AuthRepository {
        return SupabaseAuthRepositoryImpl(
            supabaseClient = supabaseClient,
            userPreferences = UserPreferences(context.applicationContext)
        )
    }

    fun userRepository(context: Context): UserRepository {
        return SupabaseUserRepositoryImpl(
            supabaseClient = supabaseClient,
            userPreferences = UserPreferences(context.applicationContext)
        )
    }
}
