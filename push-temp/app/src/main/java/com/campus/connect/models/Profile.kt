package com.campus.connect.models

import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    val full_name: String,
    val student_number: String = "", // Locked: Extracted from email
    val initials: String = "",       // Locked: Extracted from email
    val faculty: String? = null,
    val year: Int? = null,
    val semester: Int? = null,
    val gender: String? = null,
    val graduation_age: String? = null, // Can be age or year
    val bio: String? = null,
    val interests: List<String> = emptyList(),
    val role: String = "student",
    val avatar_url: String? = null,
    val is_verified_seller: Boolean = false,
    val verification_status: String = "none",
    val id_card_url: String? = null,
    val nrc_url: String? = null,
    val verification_notes: String? = null,
    val real_name: String? = null
)
