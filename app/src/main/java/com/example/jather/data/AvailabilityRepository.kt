package com.example.jather.data

import com.example.jather.data.local.AvailabilityDao
import com.example.jather.data.local.AvailabilityEntity
import kotlinx.coroutines.flow.Flow

/** Where the specialist's weekly availability comes from (Room today; Firestore can replace it later). */
class AvailabilityRepository(private val dao: AvailabilityDao) {

    fun availabilityOf(specialistId: String): Flow<List<AvailabilityEntity>> =
        dao.getAvailability(specialistId)

    suspend fun save(specialistId: String, days: List<AvailabilityEntity>) {
        dao.insertAll(
            days.map { it.copy(id = "$specialistId-${it.dayOfWeek}", specialistId = specialistId) }
        )
    }
}
