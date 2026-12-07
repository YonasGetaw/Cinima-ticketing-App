package com.example.cinetix.core.network

import com.example.cinetix.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseClientModule {

    private const val DEFAULT_SUPABASE_URL = "https://kdniqbimqrrvpxwmruns.supabase.co"
    private const val DEFAULT_SUPABASE_ANON_KEY = "sb_publishable_LPhUId9jT-eQXZyq3GyxvA_-edNzWnw"

    val client: SupabaseClient by lazy {
        val url = BuildConfig.SUPABASE_URL.ifBlank { DEFAULT_SUPABASE_URL }
        val key = BuildConfig.SUPABASE_ANON_KEY.ifBlank { DEFAULT_SUPABASE_ANON_KEY }

        try {
            createSupabaseClient(
                supabaseUrl = url,
                supabaseKey = key
            ) {
                install(Auth)
                install(Postgrest)
                install(Realtime)
            }
        } catch (e: Exception) {
            createSupabaseClient(
                supabaseUrl = DEFAULT_SUPABASE_URL,
                supabaseKey = DEFAULT_SUPABASE_ANON_KEY
            ) {
                install(Auth)
                install(Postgrest)
            }
        }
    }
}
