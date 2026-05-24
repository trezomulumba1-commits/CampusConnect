package com.campus.connect.models

import kotlinx.serialization.Serializable

@Serializable
data class Course(
    val id: String? = null,
    val code: String,          // e.g. "CSC 201"
    val name: String,          // e.g. "Data Structures"
    val faculty: String,       // Engineering, Law, etc.
    val year: Int,             // 1-5
    val semester: Int          // 1-2
)
