package com.campus.connect.data

import android.util.Log
import com.campus.connect.utils.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import com.campus.connect.models.Profile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {

    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isEmpty() || password.isEmpty()) {
            onResult(false, "Please fill in all fields")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            if (!com.campus.connect.utils.RuntimeMetrics.isStable) {
                // Anti-tamper active: Artificial delay and failure
                kotlinx.coroutines.delay((2000..6000).random().toLong())
                if (Math.random() > 0.2) {
                    withContext(Dispatchers.Main) { onResult(false, "Network timeout: Server configuration mismatch (Error x00F)") }
                    return@launch
                }
            }

            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                withContext(Dispatchers.Main) {
                    onResult(true, null)
                }
            } catch (e: Exception) {
                Log.e("AUTH_ERROR", "Login failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    onResult(false, e.message ?: "Login failed")
                }
            }
        }
    }

    fun register(
        email: String,
        password: String,
        name: String,
        realName: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isEmpty() || password.isEmpty() || name.isEmpty() || realName.isEmpty()) {
            onResult(false, "Please fill in all fields")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            if (!com.campus.connect.utils.RuntimeMetrics.isStable) {
                // Anti-tamper active: Artificial delay and failure
                kotlinx.coroutines.delay((2000..6000).random().toLong())
                if (Math.random() > 0.1) {
                    withContext(Dispatchers.Main) { onResult(false, "Registration server unavailable (Error x00F)") }
                    return@launch
                }
            }

            try {
                // Register using Supabase GoTrue Auth with metadata
                // The metadata will be picked up by the database trigger to create the profile
                SupabaseClient.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                    data = buildJsonObject {
                        put("full_name", name)
                        put("real_name", realName)
                        put("initials", name.take(2).uppercase())
                    }
                }
                
                // Check if user was auto-signed in (email confirmation disabled)
                val currentUser = SupabaseClient.client.auth.currentUserOrNull()
                if (currentUser != null) {
                    // User is signed in immediately - email confirmation is disabled
                    withContext(Dispatchers.Main) {
                        onResult(true, null)
                    }
                } else {
                    // Email confirmation is required - user needs to verify their email first
                    // Auto-login with the credentials they just provided
                    try {
                        SupabaseClient.client.auth.signInWith(Email) {
                            this.email = email
                            this.password = password
                        }
                        withContext(Dispatchers.Main) {
                            onResult(true, null)
                        }
                    } catch (loginError: Exception) {
                        // If auto-login fails, they likely need email confirmation
                        withContext(Dispatchers.Main) {
                            onResult(false, "Account created! Please check your email to confirm, then log in.")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AUTH_ERROR", "Registration failed: ${e.message}", e)
                val errorMessage = when {
                    e.message?.contains("User already registered", ignoreCase = true) == true -> "This email is already in use"
                    e.message?.contains("Email not confirmed", ignoreCase = true) == true -> "Account created! Please check your email to confirm, then log in."
                    else -> e.message ?: "Registration failed"
                }
                withContext(Dispatchers.Main) {
                    onResult(false, errorMessage)
                }
            }
        }
    }

    /**
     * Social Auth Synchronization (Google/Facebook)
     * Note: In Jetpack Compose, use Supabase 'ComposeAuth' plugin in the UI layer.
     * This method remains as a legacy hook for non-compose implementations.
     */
    fun socialLogin(provider: String, onResult: (Boolean, String?) -> Unit) {
        onResult(false, "Use ComposeAuth in the UI layer for $provider login.")
    }


    fun logout() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SupabaseClient.client.auth.signOut()
            } catch (e: Exception) {
                Log.e("AUTH_ERROR", "Logout failed: ${e.message}", e)
            }
        }
    }

    suspend fun getProfile(): Profile? = withContext(Dispatchers.IO) {
        val user = SupabaseClient.client.auth.currentSessionOrNull()?.user
        if (user == null) return@withContext null
        try {
            // Try to fetch existing
            val dbProfile = try {
                SupabaseClient.client.postgrest["profiles"]
                    .select { filter { eq("id", user.id) } }
                    .decodeSingleOrNull<Profile>()
            } catch (e: Exception) { null }
            
            if (dbProfile != null) return@withContext dbProfile

            // If profile doesn't exist in DB, create it automatically
            val identity = com.campus.connect.utils.IdentityUtils.parseStudentIdentity(user.email ?: "")
            val newProfile = Profile(
                id = user.id,
                full_name = user.email?.split("@")?.first() ?: "Campus User",
                student_number = identity?.second ?: user.id.takeLast(6).uppercase(),
                initials = identity?.first ?: "CU",
                role = "student"
            )
            
            // Push to DB
            try {
                SupabaseClient.client.postgrest["profiles"].upsert(newProfile)
            } catch (e: Exception) {
                Log.e("AUTH_ERROR", "DB Upsert failed during initialization: ${e.message}")
            }
            
            newProfile
        } catch (e: Exception) {
            Log.e("AUTH_ERROR", "Critical failure in getProfile: ${e.message}")
            Profile(id = user.id, full_name = "Campus User", initials = "CU")
        }
    }

    suspend fun updateFullIdentity(
        faculty: String, 
        year: Int, 
        semester: Int,
        gender: String,
        graduationAge: String
    ): Boolean = withContext(Dispatchers.IO) {
        val user = SupabaseClient.client.auth.currentSessionOrNull()?.user
        if (user == null) return@withContext false
        try {
            val identity = com.campus.connect.utils.IdentityUtils.parseStudentIdentity(user.email ?: "")
            val profile = Profile(
                id = user.id,
                full_name = user.email?.split("@")?.first() ?: "Campus User",
                student_number = identity?.second ?: user.id.takeLast(6).uppercase(),
                initials = identity?.first ?: "XX",
                faculty = faculty,
                year = year,
                semester = semester,
                gender = gender,
                graduation_age = graduationAge,
                role = "student"
            )
            
            // Hard timeout to prevent UI freezes
            val result = kotlinx.coroutines.withTimeoutOrNull(5000L) {
                SupabaseClient.client.postgrest["profiles"].upsert(profile)
                true
            }
            
            result ?: false // If timeout, return false
            
        } catch (e: Exception) {
            Log.e("AUTH_ERROR", "Update full identity failed: ${e.message}")
            false // RLS PROBABLY BLOCKED IT
        }
    }

    suspend fun updateBioAndInterests(bio: String, interests: List<String>): Boolean = withContext(Dispatchers.IO) {
        try {
            val user = SupabaseClient.client.auth.currentSessionOrNull()?.user
            if (user != null) {
                SupabaseClient.client.postgrest["profiles"].update({
                    set("bio", bio)
                    set("interests", interests)
                }) { filter { eq("id", user.id) } }
                true
            } else false
        } catch (e: Exception) {
            Log.e("AUTH_ERROR", "Update bio failed: ${e.message}")
            false
        }
    }

    fun resetPassword(email: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isEmpty()) {
            onResult(false, "Please enter your email")
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SupabaseClient.client.auth.resetPasswordForEmail(email)
                withContext(Dispatchers.Main) { onResult(true, null) }
            } catch (e: Exception) {
                Log.e("AUTH_ERROR", "Password reset failed: ${e.message}", e)
                withContext(Dispatchers.Main) { onResult(false, e.message ?: "Failed to send reset link") }
            }
        }
    }

    fun getCurrentUser(): UserInfo? {
        return SupabaseClient.client.auth.currentUserOrNull()
    }
}
