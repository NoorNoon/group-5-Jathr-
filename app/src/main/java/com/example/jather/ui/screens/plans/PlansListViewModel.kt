package com.example.jather.ui.screens.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.PlanRepository
import com.example.jather.data.model.Client
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.PlanStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class PlansListUiState(
    val plans: List<DietPlan> = emptyList(),
    val draftsCount: Int = 0,
    val filter: PlanStatus? = null,
    val selectedClient: Client? = null,
    val clients: List<Client> = emptyList()
)

fun buildPlansListUiState(
    allPlans: List<DietPlan>,
    filter: PlanStatus?,
    client: Client?,
    clients: List<Client>
): PlansListUiState {
    val clientPlans = allPlans.filter { client == null || it.clientId == client.id }
    return PlansListUiState(
        plans = clientPlans
            .filter { filter == null || it.status == filter }
            .sortedBy { it.status },
        draftsCount = clientPlans.count { it.status == PlanStatus.DRAFT },
        filter = filter,
        selectedClient = client,
        clients = clients
    )
}

class PlansListViewModel : ViewModel() {

    private val filter = MutableStateFlow<PlanStatus?>(null)
    private val selectedClient = MutableStateFlow<Client?>(null)

    val uiState: StateFlow<PlansListUiState> = combine(
        PlanRepository.plans,
        filter,
        selectedClient,
        PlanRepository.clientsFlow
    ) { allPlans, currentFilter, client, clients ->
        buildPlansListUiState(allPlans, currentFilter, client, clients)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlansListUiState(clients = PlanRepository.clients)
    )

    fun onFilterChange(newFilter: PlanStatus?) {
        filter.value = newFilter
    }

    fun onClientSelected(client: Client?) {
        selectedClient.value = client
    }
}
