package com.example.jather.ui.screens.plans

import com.example.jather.data.model.Client
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.PlanStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class PlansListFilterTest {

    private val lara = Client(1, "لارا الشمراني")
    private val noura = Client(2, "نورة القحطاني")
    private val clients = listOf(lara, noura)

    private fun plan(id: Int, client: Client, status: PlanStatus) = DietPlan(
        id = id,
        clientId = client.id,
        clientName = client.name,
        week = 1,
        status = status,
        meals = emptyMap(),
        notes = ""
    )

    private val plans = listOf(
        plan(1, lara, PlanStatus.DRAFT),
        plan(2, noura, PlanStatus.PUBLISHED),
        plan(3, noura, PlanStatus.DRAFT)
    )

    @Test
    fun noFilter_showsAllPlansDraftsFirst() {
        val state = buildPlansListUiState(plans, null, null, clients)
        assertEquals(listOf(1, 3, 2), state.plans.map { it.id })
        assertEquals(2, state.draftsCount)
    }

    @Test
    fun statusFilter_keepsOnlyThatStatus() {
        val state = buildPlansListUiState(plans, PlanStatus.PUBLISHED, null, clients)
        assertEquals(listOf(2), state.plans.map { it.id })
    }

    @Test
    fun clientFilter_keepsOnlyThatClientAndCountsItsDrafts() {
        val state = buildPlansListUiState(plans, null, noura, clients)
        assertEquals(listOf(3, 2), state.plans.map { it.id })
        assertEquals(1, state.draftsCount)
    }
}
