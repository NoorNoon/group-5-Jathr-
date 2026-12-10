package com.example.jather.data

import com.example.jather.data.local.FollowUpDao
import com.example.jather.data.local.FollowUpEntity
import com.example.jather.data.local.UserDetailsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FollowUpRepository(
    private val followUpDao: FollowUpDao,
    private val userDetailsDao: UserDetailsDao
) {

    // 1. Save a new follow-up
    suspend fun saveFollowUp(followUp: FollowUpEntity) {
        followUpDao.insertFollowUp(followUp)
    }


    // 2. Observe all client follow-ups
    fun observeFollowUps(
        clientId: String
    ): Flow<List<FollowUpEntity>> {
        return followUpDao.observeFollowUps(clientId)
    }


    // 3. Get the latest follow-up
    suspend fun getLatestFollowUp(
        clientId: String
    ): FollowUpEntity? {
        return followUpDao.getLatestFollowUp(clientId)
    }


    // 4. Check if the weekly follow-up already exists
    suspend fun hasFollowUpForWeek(
        clientId: String,
        weekStartDate: String
    ): Boolean {
        return followUpDao.getFollowUpByWeek(
            clientId,
            weekStartDate
        ) != null
    }


    // 5. Observe the latest follow-up and its status
    fun observeLatestFollowUp(
        clientId: String
    ): Flow<FollowUpEntity?> {
        return followUpDao.observeLatestFollowUp(clientId)
    }


    // 6. Get the weight saved in the client profile
    suspend fun getProfileWeight(
        clientId: String
    ): Double? {
        return userDetailsDao.getDetails(clientId)
            ?.weightKg
            ?.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it > 0 }
    }
    // 7. Observe the profile weight for Progress
    fun observeProfileWeight(
        clientId: String
    ): Flow<Double?> {
        return userDetailsDao.observeDetails(clientId)
            .map { details ->
                details?.weightKg
                    ?.toDoubleOrNull()
                    ?.takeIf { it.isFinite() && it > 0 }
            }
    }
}