package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.SubscriptionRepository
import com.example.jather.data.local.UserSubscriptionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubscriptionRecord(
    val id: String,
    val packageName: String,
    val startDate: String,
    val endDate: String,
    val price: String,
    val status: String,
    val isActive: Boolean,
    val invoiceNumber: String,
)

data class SubscriptionHistoryUiState(
    val isLoading: Boolean = true,
    val subscriptions: List<SubscriptionRecord> = emptyList()
)

class SubscriptionHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(SubscriptionHistoryUiState())
    val uiState: StateFlow<SubscriptionHistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val clientId = AppointmentRepository.activeClientId()
            SubscriptionRepository.observeUserSubscriptions(clientId).collect { entities ->
                val records = entities.map { it.toRecord() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        subscriptions = records
                    )
                }
            }
        }
    }
}

fun UserSubscriptionEntity.toRecord(): SubscriptionRecord {
    val displayPrice = if ((price % 1.0) == 0.0) "${price.toInt()} ريال / شهرياً" else "$price ريال"
    return SubscriptionRecord(
        id = id,
        packageName = packageName,
        startDate = startDate,
        endDate = endDate,
        price = displayPrice,
        status = status,
        isActive = isActive,
        invoiceNumber = invoiceNumber,
    )
}
