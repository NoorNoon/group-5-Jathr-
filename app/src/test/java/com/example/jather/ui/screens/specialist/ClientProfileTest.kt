package com.example.jather.ui.screens.specialist

import com.example.jather.data.local.ClientProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClientProfileTest {

    private fun profile(conditions: String = "", allergies: String? = null) =
        ClientProfileEntity(userId = "u", ageYears = 30, conditionsText = conditions, allergies = allergies)

    @Test
    fun aNoteNeedsSomeText() {
        assertFalse(validateNote(""))
        assertFalse(validateNote("   "))
        assertTrue(validateNote("\u0627\u0634\u0631\u0628\u064A \u0645\u0627\u0621"))
    }

    @Test
    fun theHealthSummaryHasOnlyWhatTheClientSaved() {
        assertEquals("", healthSummaryOf(null))
        assertEquals("", healthSummaryOf(profile()))
        assertEquals("", healthSummaryOf(profile(allergies = "  ")))
        assertEquals(
            "\u0627\u0644\u062D\u0633\u0627\u0633\u064A\u0629: \u0644\u0627\u0643\u062A\u0648\u0632",
            healthSummaryOf(profile(allergies = "\u0644\u0627\u0643\u062A\u0648\u0632"))
        )
    }

    @Test
    fun theHealthSummaryShowsTheConditionsAndTheAllergiesOnTwoLines() {
        val summary = healthSummaryOf(profile(conditions = "A", allergies = "B"))
        assertEquals(2, summary.lines().size)
    }

    @Test
    fun theInfoTextShowsNoDataWhenNothingIsSaved() {
        assertEquals("\u0644\u0627 \u062A\u0648\u062C\u062F \u0628\u064A\u0627\u0646\u0627\u062A", clientInfoText(null, ""))
        assertEquals("\u0644\u0627 \u062A\u0648\u062C\u062F \u0628\u064A\u0627\u0646\u0627\u062A", clientInfoText(0, "  "))
    }

    @Test
    fun theInfoTextShowsTheGoalAndTheAgeInArabicDigits() {
        assertEquals("X \u00B7 \u0663\u0660 \u0633\u0646\u0629", clientInfoText(30, "X"))
        assertEquals("\u0663\u0660 \u0633\u0646\u0629", clientInfoText(30, ""))
    }
}
