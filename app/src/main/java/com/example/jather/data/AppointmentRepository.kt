package com.example.jather.data

import android.content.Context
import com.example.jather.data.local.AppointmentDao
import com.example.jather.data.local.AppointmentEntity
import com.example.jather.data.local.JathrDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object AppointmentRepository {

    private lateinit var dao: AppointmentDao
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    fun init(context: Context) {
        if (::dao.isInitialized) return
        dao = JathrDatabase.getInstance(context).appointmentDao()
        scope.launch {
            if (dao.countAppointments() == 0) {
                dao.insertAppointment(defaultAppointmentEntity())
            }
            _isLoaded.value = true
        }
    }

    fun observeAppointments(clientId: String): Flow<List<AppointmentEntity>> {
        return dao.observeAppointments(clientId)
    }

    fun observeLatestAppointment(clientId: String): Flow<AppointmentEntity?> {
        return dao.observeLatestAppointment(clientId)
    }

    suspend fun saveAppointment(appointment: AppointmentEntity) {
        dao.insertAppointment(appointment)
    }

    private fun defaultAppointmentEntity(): AppointmentEntity {
        return AppointmentEntity(
            id = "app_default_1",
            referenceNumber = "#JATHR-88492",
            clientId = DemoData.CURRENT_CLIENT_ID.toString(),
            specialistId = "1",
            specialistName = DemoData.SPECIALIST_NAME,
            sessionType = "استشارة فيديو مباشرة",
            appointmentDate = "الأحد، 15 يونيو 2025",
            appointmentTime = "05:00 مساءً",
            notes = "متابعة نظام تخسيس",
            price = 150.0,
            vat = 22.50,
            totalPrice = 172.50,
            paymentStatus = "PAID",
        )
    }
}
