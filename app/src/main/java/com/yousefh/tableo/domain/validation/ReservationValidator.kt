package com.yousefh.tableo.domain.validation

import android.R.attr.text

object ReservationValidator {

    private val phoneAllowedRegex = Regex("^[0-9+\\-\\s().]+$")
    private val egyptMobileRegex = Regex("^(?:\\+20|0020|20|0)?1[0125][0-9]{8}$")

    private fun containsControlChars(text: String): Boolean {
        return text.any { ch ->
            val code = ch.code
            (code in 0x00..0x1F) || code == 0x7F
        }
    }

    fun validateName(rawName: String): String? {
        val trimmed = rawName.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your name."
            trimmed.length > 120 -> "Name must be 120 characters or fewer."
            containsControlChars(trimmed) -> "Name contains invalid characters."
            else -> null
        }
    }

    fun validatePhone(rawPhone: String): String? {
        val trimmed = rawPhone.trim()
        val cleanPhone = trimmed.replace(Regex("[\\s\\-().]"), "")

        return when {
            trimmed.isEmpty() -> "Please enter your phone number."
            !phoneAllowedRegex.matches(trimmed) -> "Use English digits (0-9) and + - ( ) . spaces only."
            !egyptMobileRegex.matches(cleanPhone) -> "Please enter a valid Egyptian mobile number."
            else -> null
        }
    }

    fun isGuestCountValid(guestCount: Int, maxGuests: Int): Boolean {
        return guestCount in 1..maxGuests
    }
}