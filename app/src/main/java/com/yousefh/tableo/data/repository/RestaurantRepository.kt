package com.yousefh.tableo.data.repository

import com.yousefh.tableo.core.network.ApiErrorCodes
import com.yousefh.tableo.core.network.ApiFailure
import com.yousefh.tableo.core.network.NetworkResult
import com.yousefh.tableo.core.network.safeApiCall
import com.yousefh.tableo.data.local.RestaurantDao
import com.yousefh.tableo.data.mapper.toDomain
import com.yousefh.tableo.data.mapper.toEntity
import com.yousefh.tableo.data.remote.TableoApiService
import com.yousefh.tableo.domain.model.Restaurant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestaurantRepository @Inject constructor(
    private val api: TableoApiService,
    private val dao: RestaurantDao,
    private val json: Json,
) {

    fun observeRestaurants(): Flow<List<Restaurant>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    fun observeRestaurant(restaurantId: String): Flow<Restaurant?> =
        dao.observeById(restaurantId).map { it?.toDomain() }

    suspend fun refreshRestaurants(): NetworkResult<Unit> {
        return when (val result = safeApiCall(json) { api.getRestaurants() }) {
            is NetworkResult.Success -> {
                val now = System.currentTimeMillis()
                val entities = result.data.restaurants.map { it.toEntity(cachedAtEpochMs = now) }
                dao.syncRestaurants(entities)
                NetworkResult.Success(Unit, result.httpCode)
            }
            is NetworkResult.Failure -> result
        }
    }

    suspend fun refreshRestaurant(restaurantId: String): NetworkResult<Restaurant> {
        return when (val result = safeApiCall(json) { api.getRestaurantDetails(restaurantId) }) {
            is NetworkResult.Success -> {
                val dto = result.data.restaurant
                dao.upsert(dto.toEntity(cachedAtEpochMs = System.currentTimeMillis()))
                NetworkResult.Success(dto.toDomain(), result.httpCode)
            }
            is NetworkResult.Failure -> {
                val error = result.error
                if (error is ApiFailure.Http &&
                    error.httpCode == 404 &&
                    error.errorCode == ApiErrorCodes.RESTAURANT_NOT_FOUND
                ) {
                    dao.deleteById(restaurantId)
                }
                result
            }
        }
    }
}