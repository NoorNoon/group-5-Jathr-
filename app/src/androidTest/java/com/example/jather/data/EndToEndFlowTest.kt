package com.example.jather.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.jather.data.local.AppointmentEntity
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EndToEndFlowTest {

    private val stamp = System.currentTimeMillis()

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        UserRepository.init(context)
        AppointmentRepository.init(context)
        PlanRepository.init(context)
    }

    @After
    fun tearDown() {
        UserRepository.logout()
        SessionRole.isSpecialist = false
        SessionRole.hasDemoData = false
    }

    private fun appointment(clientId: String, specialistId: String, name: String) = AppointmentEntity(
        id = "e2e_$stamp$name",
        referenceNumber = "#E2E-$stamp",
        clientId = clientId,
        specialistId = specialistId,
        specialistName = name,
        sessionType = "استشارة فيديو مباشرة",
        appointmentDate = "13 ديسمبر 2026",
        appointmentTime = "05:00 مساءً",
        price = 150.0,
        vat = 22.5,
        totalPrice = 172.5
    )

    @Test
    fun registeredClientBookingReachesRegisteredSpecialist() = runBlocking {
        val specialist = UserRepository.registerSpecialist(
            email = "spec$stamp@jather.com",
            fullName = "أ. سارة الشمري $stamp",
            phone = "0551234567",
            password = "123456",
            licenseNumber = "LIC$stamp",
            specialty = "تغذية علاجية",
            sessionFee = 150.0
        ).getOrThrow()

        val bookable = AppointmentRepository.observeRegisteredSpecialists().first()
        assertTrue(bookable.any { it.uid == specialist.userId && it.name == specialist.fullName })
        assertTrue(bookable.any { it.uid == DEMO_SPECIALIST_KEY })

        val client = UserRepository.registerClient(
            email = "client$stamp@jather.com",
            fullName = "هند الشهري $stamp",
            phone = "0559876543",
            password = "123456"
        ).getOrThrow()
        SessionRole.isSpecialist = false
        SessionRole.hasDemoData = false
        assertEquals(client.userId, AppointmentRepository.activeClientId())

        AppointmentRepository.saveAppointment(
            appointment(AppointmentRepository.activeClientId(), specialist.userId, specialist.fullName)
        )

        UserRepository.loginUser("spec$stamp@jather.com", "123456").getOrThrow()
        SessionRole.isSpecialist = true
        assertEquals(specialist.userId, AppointmentRepository.activeSpecialistId())

        val seen = AppointmentRepository.getSpecialistAppointments(AppointmentRepository.activeSpecialistId())
        assertTrue(seen.any { it.clientId == client.userId })
        assertEquals(client.fullName, AppointmentRepository.getClientName(client.userId))
        assertNotNull(PlanRepository.clientIdForUser(client.userId))
    }

    @Test
    fun demoClientBookingReachesDemoSpecialist() = runBlocking {
        AppointmentRepository.saveAppointment(
            appointment("demo_client_uid", "demo_specialist_uid", DemoData.SPECIALIST_NAME)
        )

        UserRepository.loginDemo(isSpecialist = true).getOrThrow()
        SessionRole.isSpecialist = true
        SessionRole.hasDemoData = true
        assertEquals(DEMO_SPECIALIST_KEY, AppointmentRepository.activeSpecialistId())

        val seen = AppointmentRepository.getSpecialistAppointments(DEMO_SPECIALIST_KEY)
        val booked = seen.firstOrNull { it.id == "e2e_${stamp}${DemoData.SPECIALIST_NAME}" }
        assertNotNull(booked)
        assertEquals(DemoData.CURRENT_CLIENT_ID.toString(), booked!!.clientId)
        assertEquals(DemoData.currentClientName, AppointmentRepository.getClientName(booked.clientId))
    }
}
