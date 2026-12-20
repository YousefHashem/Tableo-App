package com.yousefh.tableo.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ApiError (
    val code: String,
    val message: String
)

@Serializable
data class ApiErrorEnvelope (
    val error: ApiError
)

object ApiErrorCodes {
    const val VALIDATION_ERROR = "VALIDATION_ERROR"
    const val BAD_REQUEST = "BAD_REQUEST"
    const val NOT_FOUND = "NOT_FOUND"
    const val RESTAURANT_NOT_FOUND = "RESTAURANT_NOT_FOUND"
    const val SLOT_NOT_FOUND = "SLOT_NOT_FOUND"
    const val SLOT_UNAVAILABLE = "SLOT_UNAVAILABLE"
    const val INSUFFICIENT_CAPACITY = "INSUFFICIENT_CAPACITY"
    const val IDEMPOTENCY_KEY_CONFLICT = "IDEMPOTENCY_KEY_CONFLICT"
    const val PAYLOAD_TOO_LARGE = "PAYLOAD_TOO_LARGE"
    const val UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE"
    const val RATE_LIMIT_EXCEEDED = "RATE_LIMIT_EXCEEDED"
    const val INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR"
}