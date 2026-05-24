package com.campus.connect.utils

import java.util.regex.Pattern

object IdentityUtils {
    /**
     * Parses the student email to extract Initials and Student Number.
     * Expected format: [2 letters][6 digits]@...
     * Example: jn123456@university.edu -> (Initial: JN, Number: 123456)
     */
    fun parseStudentIdentity(email: String): Pair<String, String>? {
        val pattern = Pattern.compile("^([a-zA-Z]{2})(\\d{6})@.*$")
        val matcher = pattern.matcher(email)
        
        return if (matcher.find()) {
            val initials = matcher.group(1)?.uppercase() ?: ""
            val studentNumber = matcher.group(2) ?: ""
            Pair(initials, studentNumber)
        } else {
            null
        }
    }
}
