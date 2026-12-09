package com.example.jather.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDetailsDao {

    @Query("SELECT * FROM user_details WHERE uid = :uid LIMIT 1")
    fun observeDetails(uid: String): Flow<UserDetailsEntity?>

    @Query("SELECT * FROM user_details WHERE uid = :uid LIMIT 1")
    suspend fun getDetails(uid: String): UserDetailsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(details: UserDetailsEntity)
}
