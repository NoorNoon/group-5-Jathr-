package com.example.jather.ui.screens

import com.example.jather.data.local.AvailabilityEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class BookingSlotsTest {

    private fun day(dayOfWeek: Int, start: String, end: String, enabled: Boolean = true) =
        AvailabilityEntity("s-$dayOfWeek", "s", dayOfWeek, start, end, enabled)

    @Test
    fun hourSlotsAreOneHourLongAndWrittenLikeTheOtherSlots() {
        assertEquals(
            listOf("04:00 \u0645\u0633\u0627\u0621\u064B", "05:00 \u0645\u0633\u0627\u0621\u064B"),
            BookAppointmentViewModel.hourSlots("16:00", "18:00")
        )
    }

    @Test
    fun theMorningAndNoonSlotsUseThe12HourClock() {
        assertEquals(
            listOf("11:00 \u0635\u0628\u0627\u062D\u0627\u064B", "12:00 \u0645\u0633\u0627\u0621\u064B"),
            BookAppointmentViewModel.hourSlots("11:00", "13:00")
        )
    }

    @Test
    fun aPartialLastHourIsNotOffered() {
        assertEquals(1, BookAppointmentViewModel.hourSlots("09:00", "10:30").size)
    }

    @Test
    fun wrongTimesGiveNoSlots() {
        assertEquals(emptyList<String>(), BookAppointmentViewModel.hourSlots("", "10:00"))
        assertEquals(emptyList<String>(), BookAppointmentViewModel.hourSlots("10:00", "09:00"))
        assertEquals(emptyList<String>(), BookAppointmentViewModel.hourSlots("abc", "10:00"))
    }

    @Test
    fun theWeekdayOfADateIsZeroForSunday() {
        // 13 December 2026 is a Sunday
        assertEquals(0, BookAppointmentViewModel.weekdayOf("13 \u062F\u064A\u0633\u0645\u0628\u0631 2026"))
        assertEquals(1, BookAppointmentViewModel.weekdayOf("14 \u062F\u064A\u0633\u0645\u0628\u0631 2026"))
        assertEquals(null, BookAppointmentViewModel.weekdayOf("not a date"))
    }

    @Test
    fun onlyTheEnabledDayOfThatWeekdayGivesSlots() {
        val week = listOf(day(0, "09:00", "11:00"), day(1, "09:00", "11:00", enabled = false))
        val sunday = "13 \u062F\u064A\u0633\u0645\u0628\u0631 2026"
        val monday = "14 \u062F\u064A\u0633\u0645\u0628\u0631 2026"
        val tuesday = "15 \u062F\u064A\u0633\u0645\u0628\u0631 2026"
        assertEquals(2, BookAppointmentViewModel.slotsForDate(sunday, week).size)
        assertEquals(emptyList<String>(), BookAppointmentViewModel.slotsForDate(monday, week))
        assertEquals(emptyList<String>(), BookAppointmentViewModel.slotsForDate(tuesday, week))
    }
}
