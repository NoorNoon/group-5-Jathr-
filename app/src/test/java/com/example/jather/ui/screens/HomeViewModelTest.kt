package com.example.jather.ui.screens

import com.example.jather.data.ClientHomeData
import com.example.jather.data.HomeRepository
import com.example.jather.data.SpecialistHomeData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun firstNameTakesTheFirstWord() {
        assertEquals("سارة", firstName("  سارة العنزي "))
        assertEquals("", firstName(""))
    }

    @Test
    fun clientDataIsPutIntoTheState() {
        val next = NextAppointmentData(id = "1", specialistName = "نوره")
        val ui = applyClientHome(SharedHomeUiState(userName = "سارة"), ClientHomeData(nextAppointment = next))
        assertEquals("سارة", ui.userName)
        assertEquals(next, ui.nextAppointment)
    }

    @Test
    fun specialistCountersAreCountedFromTheLists() {
        val data = SpecialistHomeData(
            todayAppointments = listOf(AppointmentItemData("1"), AppointmentItemData("2")),
            pendingFollowUps = listOf(PendingFollowUpData("1")),
            activeClientsCount = 12
        )
        val ui = applySpecialistHome(SharedHomeUiState(isSpecialist = true), data)
        assertEquals(2, ui.todayAppointmentsCount)
        assertEquals(1, ui.newFollowUpsCount)
        assertEquals(12, ui.activeClientsCount)
    }

    @Test
    fun realAccountsHaveEmptyHomeUntilFeaturesAreConnected() = runBlocking {
        val repository = HomeRepository()
        assertEquals(ClientHomeData(), repository.loadClientHome("c", demo = false))
        assertEquals(SpecialistHomeData(), repository.loadSpecialistHome("s", demo = false))
    }

    @Test
    fun savedWeightReplacesTheCurrentWeightOnTheCard() {
        val ui = applyCurrentWeight(SharedHomeUiState(), "68.5", demo = true)
        assertEquals(toArabicNumber(68.5) + " \u0643\u062C\u0645", ui.weightProgress.currentWeight)
        // demo start 74 and goal 66: lost 5.5 of 8
        assertEquals((5.5 / 8.0).toFloat(), ui.weightProgress.progressFraction, 0.001f)
    }

    @Test
    fun anEmptyOrWrongWeightChangesNothing() {
        val state = SharedHomeUiState()
        assertEquals(state, applyCurrentWeight(state, "", demo = true))
        assertEquals(state, applyCurrentWeight(state, "abc", demo = false))
    }

    @Test
    fun aRealAccountShowsTheLostWeightFromTheStartWeight() {
        val ui = applyCurrentWeight(SharedHomeUiState(), "70.2", demo = false, startWeightKg = 74.0)
        assertEquals("خسرتِ " + toArabicNumber(3.8) + " كجم", ui.weightProgress.lostWeightText)
    }

    @Test
    fun theWeightChangeTextCoversGainAndNoChange() {
        assertEquals("زدتِ " + toArabicNumber(2.0) + " كجم", weightChangeText(60.0, 62.0))
        assertEquals("الوزن ثابت", weightChangeText(60.0, 60.0))
    }

    @Test
    fun aRealAccountWithoutAStartWeightKeepsTheChangeTextEmpty() {
        val ui = applyCurrentWeight(SharedHomeUiState(), "70.2", demo = false)
        assertEquals("", ui.weightProgress.lostWeightText)
    }
}
