package com.yousefh.tableo.domain.model

import kotlinx.serialization.Serializable

data class Restaurant(
    val id: String,
    val name: String,
    val description: String?,
    val address: String,
    val imageUrl: String?,
    val category: String,
    val rating: Double,
    val reviewCount: Int,
    val openingHours: String,
    val maxGuests: Int,
)

data class AvailabilitySlot(
    val slotId: String,
    val startTime: String,
    val remainingCapacity: Int,
)

@Serializable
data class ReservationConfirmation(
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