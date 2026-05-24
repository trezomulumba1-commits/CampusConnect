package com.campus.connect.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.campus.connect.utils.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VerificationRepository {
    
    /**
     * Uploads an identity document (ID Card or NRC) to Supabase Storage.
     * Documents are stored in the 'verification-documents' bucket under the user's ID.
     */
    suspend fun uploadIdentityDocument(
        uri: Uri,
        context: Context,
        documentType: String // "id_card" or "nrc"
    ): String? = withContext(Dispatchers.IO) {
        val user = SupabaseClient.client.auth.currentSessionOrNull()?.user ?: return@withContext null
        try {
            // Path format: userId/documentType_timestamp.jpg
            val fileName = "${user.id}/${documentType}_${System.currentTimeMillis()}.jpg"
            val bucket = SupabaseClient.client.storage["verification-documents"]
            
            // Get bytes from Uri
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes() ?: return@withContext null
            inputStream.close()
            
            // Upload to private bucket
            bucket.upload(fileName, bytes) {
                upsert = true
            }
            
            // Return the path or public URL
            // Note: Since the bucket is private, publicUrl only works if RLS allows or bucket is public.
            // The Admin Dashboard needs to be able to see these.
            bucket.publicUrl(fileName)
        } catch (e: Exception) {
            Log.e("VERIFICATION_ERROR", "Upload failed: ${e.message}", e)
            null
        }
    }

    /**
     * Updates the user's profile with identity document URLs and sets status to 'pending'.
     */
    suspend fun submitVerificationRequest(
        idCardUrl: String,
        nrcUrl: String? = null,
        realName: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val user = SupabaseClient.client.auth.currentSessionOrNull()?.user ?: return@withContext false
        try {
            SupabaseClient.client.postgrest["profiles"].update({
                set("id_card_url", idCardUrl)
                if (nrcUrl != null) set("nrc_url", nrcUrl)
                if (realName != null) set("real_name", realName)
                set("verification_status", "pending")
            }) {
                filter { eq("id", user.id) }
            }
            true
        } catch (e: Exception) {
            Log.e("VERIFICATION_ERROR", "Submission failed: ${e.message}", e)
            false
        }
    }
}
