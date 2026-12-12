package com.example.jather.data

import android.content.Context
import android.net.Uri
import com.example.jather.data.local.AppointmentDao
import com.example.jather.data.local.AppointmentEntity
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.UserDao
import com.example.jather.data.local.UserAccountDao
import com.example.jather.data.local.UserProfileEntity
import com.example.jather.data.local.SpecialistProfileEntity
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

const val DEMO_SPECIALIST_KEY = "1"

// The demo specialist account and the demo specialist in the booking list are the same person
fun specialistKey(id: String): String =
    if (id == "demo_specialist_uid") DEMO_SPECIALIST_KEY else id

// The demo client account is the demo client of the other screens
fun clientKey(id: String): String =
    if (id == "demo_client_uid") DemoData.CURRENT_CLIENT_ID.toString() else id

object AppointmentRepository {

    private var dao: AppointmentDao? = null
    private var userDao: UserDao? = null
    private var userAccountDao: UserAccountDao? = null
    private var isInitialized = false

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    fun init(context: Context) {
        if (isInitialized) return
        try {
            val database = JathrDatabase.getInstance(context)
            dao = database.appointmentDao()
            userDao = database.userDao()
            userAccountDao = database.userAccountDao()
            isInitialized = true

            scope.launch {
                try {
                    if (dao?.countAppointments() == 0) {
                        dao?.insertAppointment(defaultAppointmentEntity())
                    }
                } catch (_: Exception) {}
                _isLoaded.value = true
            }
        } catch (_: Exception) {}
    }

    // Current client ID, including Demo Mode
    fun activeClientId(): String = clientKey(currentUserId())

    // Current specialist ID, including Demo Mode
    fun activeSpecialistId(): String = specialistKey(currentUserId())

    // Check whether the current user owns the appointment
    private fun canAccessAppointment(
        appointment: AppointmentEntity
    ): Boolean {

        return if (SessionRole.isSpecialist) {
            appointment.specialistId == activeSpecialistId()
        } else {
            appointment.clientId == activeClientId()
        }
    }

    // Observe client appointments
    fun observeAppointments(
        clientId: String
    ): Flow<List<AppointmentEntity>> {
        return dao?.observeAppointments(clientId) ?: flowOf(emptyList())
    }

    fun observeLatestAppointment(
        clientId: String
    ): Flow<AppointmentEntity?> {
        return dao?.observeLatestAppointment(clientId) ?: flowOf(null)
    }

    // Observe specialist appointments
    fun observeSpecialistAppointments(
        specialistId: String
    ): Flow<List<AppointmentEntity>> {
        return dao?.observeSpecialistAppointments(specialistId) ?: flowOf(emptyList())
    }

    // Observe appointments for the current account
    fun observeCurrentUserAppointments():
            Flow<List<AppointmentEntity>> {

        return if (SessionRole.isSpecialist) {
            dao?.observeSpecialistAppointments(
                activeSpecialistId()
            ) ?: flowOf(emptyList())
        } else {
            dao?.observeAppointments(
                activeClientId()
            ) ?: flowOf(emptyList())
        }
    }

    // Observe appointment details
    fun observeAppointmentById(
        id: String
    ): Flow<AppointmentEntity?> {

        return dao?.observeAppointmentById(id)
            ?.map { appointment ->
                appointment?.takeIf {
                    canAccessAppointment(it)
                }
            } ?: flowOf(null)
    }

    // Retrieve appointment details
    suspend fun getAppointmentById(
        id: String
    ): AppointmentEntity? {

        val appointment =
            dao?.getAppointmentById(id) ?: return null

        return appointment.takeIf {
            canAccessAppointment(it)
        }
    }

    // Save a new appointment with the same client and specialist ids both sides read
    suspend fun saveAppointment(
        appointment: AppointmentEntity
    ) {
        dao?.insertAppointment(
            appointment.copy(
                clientId = clientKey(appointment.clientId),
                specialistId = specialistKey(appointment.specialistId)
            )
        )
    }

    // Retrieve client appointments
    suspend fun getClientAppointments(
        clientId: String
    ): List<AppointmentEntity> {
        return dao?.getClientAppointments(clientId) ?: emptyList()
    }

    // Retrieve specialist appointments
    suspend fun getSpecialistAppointments(
        specialistId: String
    ): List<AppointmentEntity> {
        return dao?.getSpecialistAppointments(specialistId) ?: emptyList()
    }

    // Observe the specialists a client can book: the demo specialist and every registered specialist account
    fun observeRegisteredSpecialists():
            Flow<List<UserProfileEntity>> {

        val demoSpecialist = UserProfileEntity(
            uid = DEMO_SPECIALIST_KEY,
            email = "",
            name = DemoData.SPECIALIST_NAME,
            isSpecialist = true
        )
        val accounts = userAccountDao?.observeRegisteredSpecialists() ?: flowOf(emptyList())
        return accounts.map { list ->
            listOf(demoSpecialist) + list.map { account ->
                UserProfileEntity(
                    uid = account.userId,
                    email = account.email,
                    name = account.fullName,
                    isSpecialist = true
                )
            }
        }
    }

    // Retrieve specialist profile
    suspend fun getSpecialistProfile(
        specialistId: String
    ): SpecialistProfileEntity? {
        return userAccountDao?.getSpecialistProfile(
            specialistId
        )
    }

    // Retrieve the actual client name
    suspend fun getClientName(
        clientId: String
    ): String {

        return userAccountDao?.getUserById(clientId)?.fullName
            ?: userDao?.getUserByUid(clientId)?.name
            ?: clientId.toIntOrNull()?.let { id -> DemoData.clients.firstOrNull { it.id == id }?.name }
            ?: "عميل"
    }

    // Reschedule appointment
    suspend fun rescheduleAppointment(
        id: String,
        date: String,
        time: String
    ): Boolean {

        val appointment =
            getAppointmentById(id) ?: return false

        if (appointment.appointmentStatus != "CONFIRMED") {
            return false
        }

        if (date.isBlank() || time.isBlank()) {
            return false
        }

        return (dao?.rescheduleAppointment(
            id = id,
            date = date,
            time = time
        ) ?: 0) > 0
    }

    // Cancel appointment
    suspend fun cancelAppointment(
        id: String
    ): Boolean {

        val appointment =
            getAppointmentById(id) ?: return false

        if (appointment.appointmentStatus != "CONFIRMED") {
            return false
        }

        return (dao?.cancelAppointment(id) ?: 0) > 0
    }

    // Mark session as completed
    suspend fun completeAppointment(
        id: String
    ): Boolean {

        if (!SessionRole.isSpecialist) return false

        val appointment =
            getAppointmentById(id) ?: return false

        if (appointment.appointmentStatus != "CONFIRMED") {
            return false
        }

        return (dao?.completeAppointment(
            id = id,
            specialistId = activeSpecialistId()
        ) ?: 0) > 0
    }

    // Save session meeting link
    suspend fun updateMeetingLink(
        id: String,
        link: String
    ): Boolean {

        if (!SessionRole.isSpecialist) return false

        val appointment =
            getAppointmentById(id) ?: return false

        if (appointment.appointmentStatus != "CONFIRMED") {
            return false
        }

        val cleanLink = link.trim()

        val uri = Uri.parse(cleanLink)

        if (
            uri.scheme != "https" ||
            uri.host.isNullOrBlank()
        ) {
            return false
        }

        return (dao?.updateMeetingLink(
            id = id,
            specialistId = activeSpecialistId(),
            link = cleanLink
        ) ?: 0) > 0
    }

    // Save client rating and comment
    suspend fun saveRating(
        id: String,
        rating: Int,
        comment: String
    ): Boolean {

        if (SessionRole.isSpecialist) return false

        if (rating !in 1..5) return false

        val appointment =
            getAppointmentById(id) ?: return false

        if (appointment.appointmentStatus != "COMPLETED") {
            return false
        }

        return (dao?.saveRating(
            id = id,
            clientId = activeClientId(),
            rating = rating,
            comment = comment.trim()
        ) ?: 0) > 0
    }

    // Save specialist session summary
    suspend fun saveSessionSummary(
        id: String,
        summary: String,
        recommendations: String
    ): Boolean {

        if (!SessionRole.isSpecialist) return false

        val appointment =
            getAppointmentById(id) ?: return false

        if (appointment.appointmentStatus != "COMPLETED") {
            return false
        }

        if (summary.isBlank()) return false

        return (dao?.saveSessionSummary(
            id = id,
            specialistId = activeSpecialistId(),
            summary = summary.trim(),
            recommendations = recommendations.trim()
        ) ?: 0) > 0
    }

    // Default appointment for Demo Mode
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
            appointmentStatus = "COMPLETED"
        )
    }
}
