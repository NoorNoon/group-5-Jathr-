package com.example.jather.ui.screens

import com.example.jather.data.local.AvailabilityEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AvailabilityViewModelTest {

    private fun day(on: Boolean, start: String = "", end: String = "") =
        DayAvailabilityUi(id = "0", isAvailable = on, startTime = start, endTime = end)

    @Test
    fun offDaysAreNotChecked() {
        assertNull(validateAvailability(listOf(day(on = false))))
    }

    @Test
    fun enabledDayWithoutTimesIsRejected() {
        assertEquals(AvailabilityError.MISSING_TIME, validateAvailability(listOf(day(on = true))))
    }

    @Test
    fun endBeforeStartIsRejected() {
        assertEquals(
            AvailabilityError.END_BEFORE_START,
            validateAvailability(listOf(day(on = true, start = "17:00", end = "09:00")))
        )
    }

    @Test
    fun validDayIsAccepted() {
        assertNull(validateAvailability(listOf(day(on = true, start = "09:00", end = "17:00"))))
    }

    @Test
    fun noSavedRowsGivesSevenEmptyDays() {
        val days = buildAvailabilityDays(emptyList())
        assertEquals(7, days.size)
        assertTrue(days.none { it.isAvailable })
    }

    @Test
    fun savedRowFillsItsDayOnly() {
        val saved = listOf(AvailabilityEntity("s-2", "s", 2, "08:00", "12:00", true))
        val days = buildAvailabilityDays(saved)
        assertTrue(days[2].isAvailable)
        assertEquals("08:00", days[2].startTime)
        assertFalse(days[1].isAvailable)
    }
}
