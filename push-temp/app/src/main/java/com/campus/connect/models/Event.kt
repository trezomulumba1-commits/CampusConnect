package com.campus.connect.models

import kotlinx.serialization.Serializable

@Serializable
data class Event(
    val id: String? = null,
    val title: String = "",
    val description: String = "",
    val event_date: String? = null,
    val location: String = "",
    val organizer: String? = null,
    val staff_id: String? = null,
    val course_id: String? = null,
    val created_at: String? = null,
    val is_global: Boolean = true,
    val target_faculty: String? = null,
    val target_year: Int? = null,
    val target_semester: Int? = null,
    val image_url: String? = null,
    val date: String? = null,
    val time: String? = null,
    val date_posted: Long? = 0L
)
