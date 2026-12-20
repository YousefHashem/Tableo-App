package com.yousefh.tableo.di

import android.content.Context
import androidx.room.Room
import com.yousefh.tableo.data.local.RestaurantDao
import com.yousefh.tableo.data.local.TableoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideTableoDatabase(
        @ApplicationContext context: Context,
    ) : TableoDatabase {
        return Room.databaseBuilder(
            context,
            TableoDatabase::class.java,
            "tableo.database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideRestaurantDao(database: TableoDatabase): RestaurantDao {
        return database.restaurantDao()
    }

}