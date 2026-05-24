package com.campus.connect

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Supabase initialized via SupabaseClient singleton
    }
}
