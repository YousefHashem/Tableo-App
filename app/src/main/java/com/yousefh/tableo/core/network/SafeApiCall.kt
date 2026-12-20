package com.yousefh.tableo.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

suspend inline fun <T> safeApiCall(
    json: Json,
    crossinline apiCall: suspend () -> Response<T>,
): NetworkResult<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                NetworkResult.Success(data = body, httpCode = response.code())
            } else {
                NetworkResult.Failure(
                    ApiFailure.Unexpected(IllegalStateException("Empty response body for HTTP ${response.code()}"))
                )
            }
        } else {
            val rawErrorBody = response.errorBody()?.string()
            val parsedError = parseErrorEnvelope(json, rawErrorBody)
            val retryAfter = response.headers()["Retry-After"]?.trim()?.toLongOrNull()

            NetworkResult.Failure(
                ApiFailure.Http(
                    httpCode = response.code(),
                    errorCode = parsedError?.error?.code,
                    serverMessage = parsedError?.error?.message,
                    retryAfterSeconds = retryAfter,
                )
            )
        }
    } catch (ce: CancellationException) {
        throw ce
    } catch (io: IOException) {
        NetworkResult.Failure(ApiFailure.Network(io))
    } catch (t: Throwable) {
        NetworkResult.Failure(ApiFailure.Unexpected(t))
    }
}

@PublishedApi
internal fun parseErrorEnvelope(
    json: Json,
    rawBody: String?,
): ApiErrorEnvelope? {
    if (rawBody.isNullOrBlank()) return null
    return runCatching {
        json.decodeFromString<ApiErrorEnvelope>(rawBody)
    }.getOrNull()
}