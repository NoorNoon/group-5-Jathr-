package com.example.jather.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoProfileDataTest {

    @Test
    fun clientDemoHasHealthData() {
        val details = demoProfileDetails(isSpecialist = false, uid = "demo_client_uid")
        assertEquals("demo_client_uid", details.uid)
        assertTrue(details.heightCm.isNotBlank() && details.weightKg.isNotBlank())
        assertEquals("", details.specialization)
    }

    @Test
    fun specialistDemoHasProfessionalData() {
        val details = demoProfileDetails(isSpecialist = true, uid = "demo_specialist_uid")
        assertTrue(details.specialization.isNotBlank() && details.workplace.isNotBlank())
        assertEquals("", details.heightCm)
    }

    @Test
    fun demoNamesAreTheSharedDemoPeople() {
        assertEquals(DemoData.SPECIALIST_NAME, demoProfileName(true))
        assertEquals(DemoData.currentClientName, demoProfileName(false))
    }
}
