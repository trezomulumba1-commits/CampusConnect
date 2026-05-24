package com.campus.connect.models

import kotlinx.serialization.Serializable

@Serializable
data class Announcement(
    val id: String? = null,
    val title: String = "",
    val message: String = "",
    val source: String? = null,
    val staff_id: String? = null,
    val course_id: String? = null,
    val is_global: Boolean = true,
    val target_faculty: String? = null,
    val target_year: Int? = null,
    val target_semester: Int? = null,
    val date_posted: Long = 0L,
    val image_url: String? = null,
    val created_at: String? = null
)
