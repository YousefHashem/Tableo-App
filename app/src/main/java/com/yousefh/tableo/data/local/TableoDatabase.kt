package com.yousefh.tableo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RestaurantEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class TableoDatabase : RoomDatabase() {
    abstract fun restaurantDao(): RestaurantDao
}