package com.yousefh.tableo.core.network

sealed interface NetworkResult <out T> {
    data class Success<T>(
        val data: T,
        val httpCode: Int
    ) : NetworkResult<T>

    data class Failure(
        val error: ApiFailure
    ) : NetworkResult<Nothing>
}

sealed interface ApiFailure {
    val isRetryableWithSameKey: Boolean

    data class Network (
        val cause: Throwable
    ) : ApiFailure {
        override val isRetryableWithSameKey: Boolean = true
    }

    data class Http (
        val httpCode: Int,
        val errorCode: String?,
        val serverMessage: String?,
        val retryAfterSeconds: Long? = null,
    ) : ApiFailure {
        override val isRetryableWithSameKey: Boolean
            get() = httpCode == 429 || httpCode in 500..599
    }

    data class Unexpected (
        val cause: Throwable
    ) : ApiFailure {
        override val isRetryableWithSameKey: Boolean = false
    }
}