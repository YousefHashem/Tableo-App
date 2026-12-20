package com.yousefh.tableo.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {

    @Query("SELECT * FROM restaurants ORDER BY name ASC, id ASC")
    fun observeAll(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurants WHERE id = :restaurantId LIMIT 1")
    fun observeById(restaurantId: String): Flow<RestaurantEntity>

    @Query("SELECT * FROM restaurants WHERE id = :restaurantId LIMIT 1")
    suspend fun getById(restaurantId: String): RestaurantEntity?

    @Upsert
    suspend fun upsertAll(restaurants: List<RestaurantEntity>)

    @Upsert
    suspend fun upsert(restaurant: RestaurantEntity)

    @Query("DELETE FROM restaurants WHERE id NOT IN (:activeIds)")
    suspend fun deleteNotIn(activeIds: List<String>)

    @Query("DELETE FROM restaurants WHERE id = :restaurantId")
    suspend fun deleteById(restaurantId: String)

    @Query("DELETE FROM restaurants")
    suspend fun deleteAll()

    @Transaction
    suspend fun syncRestaurants(restaurants: List<RestaurantEntity>) {
        if (restaurants.isEmpty()) {
            deleteAll()
        } else {
            upsertAll(restaurants)
            deleteNotIn(restaurants.map { it.id })
        }
    }

}