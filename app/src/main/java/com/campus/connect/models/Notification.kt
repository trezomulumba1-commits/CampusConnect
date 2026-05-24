package com.campus.connect.models

import kotlinx.serialization.Serializable

@Serializable
data class Notification(
    val id: String? = null,
    val user_id: String? = null,
    val title: String = "",
    val content: String = "",
    val type: String = "system", // system, marketplace, alert, security
    val is_read: Boolean = false,
    val created_at: String? = null,
    val metadata: Map<String, String>? = null
)
