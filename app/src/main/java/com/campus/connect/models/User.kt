package com.campus.connect.models

data class User(
    var id: String = "",
    var name: String = "",
    var email: String = "",
    var role: String = "student" // "student" or "admin"
)
