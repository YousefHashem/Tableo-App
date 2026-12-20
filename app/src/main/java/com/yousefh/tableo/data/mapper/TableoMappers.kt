package com.yousefh.tableo.data.mapper

import com.yousefh.tableo.data.local.RestaurantEntity
import com.yousefh.tableo.data.remote.dto.AvailabilitySlotDto
import com.yousefh.tableo.data.remote.dto.ReservationDto
import com.yousefh.tableo.data.remote.dto.RestaurantDto
import com.yousefh.tableo.domain.model.AvailabilitySlot
import com.yousefh.tableo.domain.model.ReservationConfirmation
import com.yousefh.tableo.domain.model.Restaurant

fun RestaurantDto.toEntity(cachedAtEpochMs: Long): RestaurantEntity =
    RestaurantEntity(
        id = id,
        name = name,
        description = description,
        address = address,
        imageUrl = imageUrl,
        category = category,
        rating = rating,
        reviewCount = reviewCount,
        openingHours = openingHours,
        maxGuests = maxGuests,
        cachedAtEpochMs = cachedAtEpochMs,
    )

fun RestaurantEntity.toDomain(): Restaurant =
    Restaurant(
        id = id,
        name = name,
        description = description,
        address = address,
        imageUrl = imageUrl,
        category = category,
        rating = rating,
        reviewCount = reviewCount,
        openingHours = openingHours,
        maxGuests = maxGuests,
    )

fun RestaurantDto.toDomain(): Restaurant =
    Restaurant(
        id = id,
        name = name,
        description = description,
        address = address,
        imageUrl = imageUrl,
        category = category,
        rating = rating,
        reviewCount = reviewCount,
        openingHours = openingHours,
        maxGuests = maxGuests,
    )

fun AvailabilitySlotDto.toDomain(): AvailabilitySlot =
    AvailabilitySlot(
        slotId = slotId,
        startTime = startTime,
        remainingCapacity = remainingCapacity,
    )

fun ReservationDto.toDomain(): ReservationConfirmation =
    ReservationConfirmation(
        publicReference = publicReference,
        status = status,
        restaurantId = restaurantId,
        restaurantName = restaurantName,
        restaurantAddress = restaurantAddress,
        slotId = slotId,
        date = date,
        startTime = startTime,
        guestCount = guestCount,
        customerName = customerName,
        customerPhone = customerPhone,
        createdAt = createdAt,
    )