package com.novian.suarawarga.data.remote

import com.novian.suarawarga.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object Supabase {
    val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Auth)       // Login, Register, sesi
        install(Postgrest)  // CRUD tabel
        install(Storage)    // Upload & tampil foto
    }
}