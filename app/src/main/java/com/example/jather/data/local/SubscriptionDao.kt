package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {

    @Query("SELECT * FROM user_subscription WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun observeUserSubscriptions(clientId: String): Flow<List<UserSubscriptionEntity>>

    @Query("SELECT COUNT(*) FROM user_subscription")
    suspend fun countSubscriptions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSubscription(subscription: UserSubscriptionEntity)
}
