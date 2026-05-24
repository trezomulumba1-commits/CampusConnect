package com.campus.connect.data

import com.campus.connect.utils.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MessagingRepository {

    private val client = SupabaseClient.client

    /**
     * Registers or updates a device token in Supabase.
     */
    suspend fun registerDevice(userId: String, token: String) = withContext(Dispatchers.IO) {
        try {
            // Upsert based on the unique constraint (user_id, fcm_token)
            client.postgrest["user_devices"].upsert(
                mapOf(
                    "user_id" to userId,
                    "fcm_token" to token,
                    "device_type" to "android",
                    "last_seen" to java.time.OffsetDateTime.now().toString()
                )
            )
            android.util.Log.d("MESSAGING", "Device token registered successfully")
        } catch (e: Exception) {
            android.util.Log.e("MESSAGING", "Failed to register token: ${e.message}")
        }
    }

    /**
     * Removes a device token (on logout).
     */
    suspend fun unregisterDevice(userId: String, token: String) = withContext(Dispatchers.IO) {
        try {
            client.postgrest["user_devices"].delete {
                filter {
                    eq("user_id", userId)
                    eq("fcm_token", token)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MESSAGING", "Failed to unregister: ${e.message}")
        }
    }
}
