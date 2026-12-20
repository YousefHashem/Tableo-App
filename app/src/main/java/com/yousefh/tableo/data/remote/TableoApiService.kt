package com.yousefh.tableo.data.remote

import com.yousefh.tableo.data.remote.dto.AvailabilityResponseDto
import com.yousefh.tableo.data.remote.dto.CreateReservationRequestDto
import com.yousefh.tableo.data.remote.dto.CreateReservationResponseDto
import com.yousefh.tableo.data.remote.dto.RestaurantDetailResponseDto
import com.yousefh.tableo.data.remote.dto.RestaurantsResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TableoApiService {

    @GET("api/v1/restaurants")
    suspend fun getRestaurants(): Response<RestaurantsResponseDto>

    @GET("api/v1/restaurants/{restaurantId}")
    suspend fun getRestaurantDetails(
        @Path("restaurantId") restaurantId: String,
    ): Response<RestaurantDetailResponseDto>

    @GET("api/v1/restaurants/{restaurantId}/availability")
    suspend fun getAvailability(
        @Path("restaurantId") restaurantId: String,
        @Query("date") date: String,
        @Query("guests") guests: Int,
    ): Response<AvailabilityResponseDto>

    @POST("api/v1/reservations")
    suspend fun createReservation(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateReservationRequestDto,
    ): Response<CreateReservationResponseDto>
}
