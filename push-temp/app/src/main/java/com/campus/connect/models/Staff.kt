package com.campus.connect.models

import kotlinx.serialization.Serializable

@Serializable
data class Staff(
    val id: String? = null,
    val name: String,          // e.g. "Dr. Joseph Ngoma"
    val title: String,         // e.g. "Lecturer", "Dean"
    val department: String,    // Computer Science, Law, etc.
    val is_online: Boolean = false // Drives the Green Status Dot
)
