package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.BookingCheckoutStore
import com.example.jather.data.DemoData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingConfirmationUiState(
    val isLoading: Boolean = true,
    val refNumber: String = "#JATHR-88492",
    val specialistName: String = DemoData.SPECIALIST_NAME,
    val sessionType: String = "استشارة فيديو مباشرة",
    val appDate: String = "الأحد، 15 يونيو 2025",
    val appTime: String = "05:00 مساءً",
    val totalPaid: Double = 172.50,
    val totalPaidText: String = "172.50"
)

class BookingConfirmationViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(BookingConfirmationUiState())
    val uiState: StateFlow<BookingConfirmationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val clientId = AppointmentRepository.activeClientId()
            val storeAppointment = BookingCheckoutStore.lastConfirmedAppointment.value
            val roomAppointments = AppointmentRepository.observeAppointments(clientId).first()

            val latestAppointment = storeAppointment?.takeIf { it.clientId == clientId }
                ?: roomAppointments.firstOrNull()

            if (latestAppointment != null) {
                val ref = latestAppointment.referenceNumber
                val spec = latestAppointment.specialistName
                val type = latestAppointment.sessionType
                val date = latestAppointment.appointmentDate
                val time = latestAppointment.appointmentTime
                val paid = latestAppointment.totalPrice
                val paidText = "%.2f".format(paid)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        refNumber = ref,
                        specialistName = spec,
                        sessionType = type,
                        appDate = date,
                        appTime = time,
                        totalPaid = paid,
                        totalPaidText = paidText
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
