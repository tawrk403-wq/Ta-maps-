package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        OfflinePackageEntity::class,
        OfflinePlaceEntity::class,
        WeatherCacheEntity::class,
        RecentSearchEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class TaMapsDatabase : RoomDatabase() {
    abstract fun offlinePackageDao(): OfflinePackageDao
    abstract fun offlinePlaceDao(): OfflinePlaceDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun recentSearchDao(): RecentSearchDao

    companion object {
        @Volatile
        private var INSTANCE: TaMapsDatabase? = null

        fun getInstance(context: Context): TaMapsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaMapsDatabase::class.java,
                    "ta_maps_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
