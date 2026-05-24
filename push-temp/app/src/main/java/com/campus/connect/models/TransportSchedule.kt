package com.campus.connect.models

data class TransportSchedule(
    var id: String = "",
    var routeName: String = "",
    var departureTime: String = "",
    var status: String = "available" // "available" or "unavailable"
)
