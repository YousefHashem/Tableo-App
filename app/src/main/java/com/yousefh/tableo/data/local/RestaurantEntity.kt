package com.yousefh.tableo.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class RestaurantEntity (

    // uuid - use snake case for SQLite column names via @ColumnInfo
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "address")
    val address: String,

    @ColumnInfo(name = "image_url")
    val imageUrl: String?,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "rating")
    val rating: Double,

    @ColumnInfo(name = "review_count")
    val reviewCount: Int,

    @ColumnInfo(name = "opening_hours")
    val openingHours: String,

    @ColumnInfo(name = "max_guests")
    val maxGuests: Int,

    @ColumnInfo(name = "cached_at_epoch_ms")
    val cachedAtEpochMs: Long,
)