package com.yousefh.tableo.data.repository

import com.yousefh.tableo.core.network.ApiFailure
import com.yousefh.tableo.core.network.NetworkResult
import com.yousefh.tableo.core.network.safeApiCall
import com.yousefh.tableo.data.mapper.toDomain
import com.yousefh.tableo.data.remote.TableoApiService
import com.yousefh.tableo.data.remote.dto.CreateReservationRequestDto
import com.yousefh.tableo.domain.model.AvailabilitySlot
import com.yousefh.tableo.domain.model.ReservationConfirmation
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReservationRepository @Inject constructor(
    private val api: TableoApiService,
    private val json: Json,
) {

    suspend fun getAvailability(
        restaurantId: String,
        apiDate: String,
        guests: Int,
    ): NetworkResult<List<AvailabilitySlot>> {
        return when (
            val result = safeApiCall(json) {
                api.getAvailability(
                    restaurantId = restaurantId,
                    date = apiDate,
                    guests = guests,
                )
            }
        ) {
            is NetworkResult.Success -> {
                NetworkResult.Success(
                    data = result.data.slots.map { it.toDomain() },
                    httpCode = result.httpCode,
                )
            }
            is NetworkResult.Failure -> result
        }
    }

    suspend fun createReservation(
        idempotencyKey: String,
        slotId: String,
        guestCount: Int,
        customerName: String,
        customerPhone: String,
        fcmToken: String? = null,
    ): NetworkResult<ReservationConfirmation> {
        val cleanToken = fcmToken
            ?.trim()
            ?.takeIf { it.isNotEmpty() && it.length <= 4096 }

        val request = CreateReservationRequestDto(
            slotId = slotId,
            guestCount = guestCount,
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            fcmToken = cleanToken,
        )

        return when (
            val result = safeApiCall(json) {
                api.createReservation(
                    idempotencyKey = idempotencyKey,
                    request = request,
                )
            }
        ) {
            is NetworkResult.Success -> {
                val reservation = result.data.reservation
                val isAuthoritativelyConfirmed =
                    (result.httpCode == 201 || result.httpCode == 200) &&
                            reservation.status == "CONFIRMED" &&
                            reservation.publicReference.isNotBlank()

                if (isAuthoritativelyConfirmed) {
                    NetworkResult.Success(reservation.toDomain(), result.httpCode)
                } else {
                    NetworkResult.Failure(
                        ApiFailure.Unexpected(
                            IllegalStateException(
                                "Reservation response was not authoritatively confirmed (http=${result.httpCode}, status=${reservation.status})"
                            )
                        )
                    )
                }
            }
            is NetworkResult.Failure -> result
        }
    }
}