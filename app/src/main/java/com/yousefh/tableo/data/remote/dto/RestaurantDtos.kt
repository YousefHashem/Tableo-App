package com.yousefh.tableo.data.remote.dto

import kotlinx.serialization.Serializable

// GET /api/v1/restaurants
@Serializable
data class RestaurantsResponseDto (
    val restaurants: List<RestaurantDto>,
)

// GET /api/v1/restaurants/{restaurantId}
@Serializable
data class RestaurantDetailResponseDto (
    val restaurant: RestaurantDto
)

@Serializable
data class RestaurantDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val address: String,
    val imageUrl: String? = null,
    val category: String,
    val rating: Double,
    val reviewCount: Int,
    val openingHours: String,
    val maxGuests: Int,
)