package com.yousefh.tableo.data.remote.dto

import kotlinx.serialization.Serializable

// POST /api/v1/reservations
@Serializable
data class CreateReservationRequestDto(
    val slotId: String,
    val guestCount: Int,
    val customerName: String,
    val customerPhone: String,
    val fcmToken: String? = null,
)

@Serializable
data class CreateReservationResponseDto(
    val reservation: ReservationDto,
)

@Serializable
data class ReservationDto(
    val publicReference: String,
    val status: String,
    val restaurantId: String,
    val restaurantName: String,
    val restaurantAddress: String,
    val slotId: String,
    val date: String,
    val startTime: String,
    val guestCount: Int,
    val customerName: String,
    val customerPhone: String,
    val createdAt: String,
)