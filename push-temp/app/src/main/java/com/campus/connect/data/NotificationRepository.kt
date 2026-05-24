package com.campus.connect.data

import com.campus.connect.models.Notification
import com.campus.connect.utils.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificationRepository {

    private val client = SupabaseClient.client

    /**
     * Fetches all notifications for the current user.
     */
    suspend fun getNotifications(userId: String): List<Notification> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["notifications"]
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Notification>()
        } catch (e: Exception) {
            android.util.Log.e("NOTIF_REPO", "Failed to fetch: ${e.message}")
            emptyList()
        }
    }

    /**
     * Marks a specific notification as read.
     */
    suspend fun markAsRead(notificationId: String) = withContext(Dispatchers.IO) {
        try {
            client.postgrest["notifications"]
                .update({
                    set("is_read", true)
                }) {
                    filter {
                        eq("id", notificationId)
                    }
                }
        } catch (e: Exception) {
            android.util.Log.e("NOTIF_REPO", "Failed to mark read: ${e.message}")
        }
    }

    /**
     * Sends a notification to a specific user (System usage).
     */
    suspend fun sendNotification(
        userId: String,
        title: String,
        content: String,
        type: String = "system",
        metadata: Map<String, String>? = null
    ) = withContext(Dispatchers.IO) {
        try {
            client.postgrest["notifications"]
                .insert(Notification(
                    user_id = userId,
                    title = title,
                    content = content,
                    type = type,
                    metadata = metadata
                ))
        } catch (e: Exception) {
            android.util.Log.e("NOTIF_REPO", "Failed to send: ${e.message}")
        }
    }

    /**
     * Broadcasts a notification to all users (Admin usage).
     * Note: This usually requires a different table or an Edge Function.
     * Here we just provide the structure.
     */
    suspend fun broadcastNotification(title: String, content: String) {
        // Implementation would typically involve a broadcast table or an Edge Function trigger
    }
}
