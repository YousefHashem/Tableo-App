package com.yousefh.tableo.data.remote.dto

import kotlinx.serialization.Serializable

// GET /api/v1/restaurants/{restaurantId}/availability?date=YYYY-MM-DD&guests=N
@Serializable
data class AvailabilityResponseDto(
    val restaurantId: String,
    val date: String,
    val guests: Int,
    val slots: List<AvailabilitySlotDto>,
)

@Serializable
data class AvailabilitySlotDto(
    val slotId: String,
    val startTime: String,
    val remainingCapacity: Int,
)