package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflinePackageDao {
    @Query("SELECT * FROM offline_packages ORDER BY estimatedSizeMb ASC")
    fun observePackages(): Flow<List<OfflinePackageEntity>>

    @Query("SELECT * FROM offline_packages")
    suspend fun getAllOnce(): List<OfflinePackageEntity>

    @Query("SELECT * FROM offline_packages WHERE packageId = :packageId LIMIT 1")
    suspend fun getById(packageId: String): OfflinePackageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<OfflinePackageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: OfflinePackageEntity)

    @Query("SELECT * FROM offline_packages WHERE status = 'COMPLETED' OR status = 'UPDATE_AVAILABLE'")
    suspend fun getDownloadedPackages(): List<OfflinePackageEntity>
}

@Dao
interface OfflinePlaceDao {
    @Query("SELECT * FROM offline_places")
    fun observeAll(): Flow<List<OfflinePlaceEntity>>

    @Query("SELECT COUNT(*) FROM offline_places")
    suspend fun count(): Int

    @Query(
        """
        SELECT * FROM offline_places
        WHERE name LIKE '%' || :query || '%'
           OR address LIKE '%' || :query || '%'
           OR city LIKE '%' || :query || '%'
           OR province LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
        LIMIT 40
        """
    )
    suspend fun searchPlaces(query: String): List<OfflinePlaceEntity>

    @Query(
        """
        SELECT * FROM offline_places
        WHERE packageId IN (:downloadedPackageIds)
          AND (name LIKE '%' || :query || '%'
           OR address LIKE '%' || :query || '%'
           OR city LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%')
        LIMIT 40
        """
    )
    suspend fun searchWithinPackages(query: String, downloadedPackageIds: List<String>): List<OfflinePlaceEntity>

    @Query("SELECT * FROM offline_places WHERE category = :category")
    suspend fun getByCategory(category: String): List<OfflinePlaceEntity>

    @Query("SELECT * FROM offline_places")
    suspend fun getAllOnce(): List<OfflinePlaceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(places: List<OfflinePlaceEntity>)
}

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE locationKey = :key LIMIT 1")
    suspend fun getByKey(key: String): WeatherCacheEntity?

    @Query("SELECT * FROM weather_cache ORDER BY lastUpdatedMillis DESC LIMIT 1")
    suspend fun getLatest(): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WeatherCacheEntity)
}

@Dao
interface RecentSearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY timestampMillis DESC LIMIT 12")
    fun observeRecent(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun deleteByQuery(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearAll()
}
