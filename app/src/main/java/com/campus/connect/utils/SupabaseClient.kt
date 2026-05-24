package com.campus.connect.utils

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.compose.auth.ComposeAuth
import io.github.jan.supabase.compose.auth.composeAuth
import io.github.jan.supabase.compose.auth.googleNativeLogin
import io.github.jan.supabase.postgrest.Postgrest

import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.realtime

object SupabaseClient {
    private const val SUPABASE_URL = "https://ivmmioqnjckhyogmgcyc.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Iml2bW1pb3FuamNraHlvZ21nY3ljIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzgzNDE1NzEsImV4cCI6MjA5MzkxNzU3MX0.rjLGI0bHq6BSRmBRj-X4P8tFFhsfX-_XHWwDDsxFsD8"
    
    private const val GOOGLE_CLIENT_ID = "310753106934-9cgqeth8prgdrj93tno95kc34b6o8m43.apps.googleusercontent.com"


    // Singleton instance of the Supabase Client
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Postgrest)
        install(Auth)
        install(io.github.jan.supabase.storage.Storage)
        install(Realtime)
        install(ComposeAuth) {
            googleNativeLogin(serverClientId = GOOGLE_CLIENT_ID)
        }
    }
}

