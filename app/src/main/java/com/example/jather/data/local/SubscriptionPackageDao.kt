package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionPackageDao {

    @Query("SELECT * FROM subscription_package")
    fun observePackages(): Flow<List<SubscriptionPackageEntity>>

    @Query("SELECT COUNT(*) FROM subscription_package")
    suspend fun countPackages(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackages(packages: List<SubscriptionPackageEntity>)
}
