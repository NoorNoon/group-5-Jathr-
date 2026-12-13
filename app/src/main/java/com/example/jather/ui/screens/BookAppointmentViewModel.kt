package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.AppointmentDraft
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.BookingCheckoutStore
import com.example.jather.data.DemoData
import com.example.jather.data.currentUserId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class Specialist(
    val id: String,
    val name: String,
    val title: String,
    val rating: String,
    val avatarEmoji: String
)

data class BookAppointmentUiState(
    val isLoading: Boolean = true,
    val specialists: List<Specialist> = emptyList(),
    val dates: List<String> = emptyList(),
    val timeSlots: List<String> = emptyList(),
    val consultationTypes: List<String> = emptyList(),
    val selectedSpecialistId: String = "",
    val selectedDate: String = "",
    val selectedTimeSlot: String = "",
    val selectedType: String = "",
    val notes: String = "",
    val isValidAppointment: Boolean = true
)

class BookAppointmentViewModel(application: Application) : AndroidViewModel(application) {

    private val clientId = currentUserId()
    private val isDemo = clientId == "demo_client_uid"

    private val demoSpecialists = listOf(
        Specialist("1", DemoData.SPECIALIST_NAME, "أخصائية تغذية علاجية", "⭐ 4.9", "👩‍⚕️"),
        Specialist("2", "د. خالد العمري", "مستشار سمنة وزيادة وزن", "⭐ 4.8", "👨‍⚕️"),
        Specialist("3", "أ. نورة الفالح", "أخصائية تغذية رياضية", "⭐ 4.9", "🥗")
    )

    private val timeSlots = listOf(
        "04:00 مساءً",
        "05:00 مساءً",
        "06:30 مساءً",
        "08:00 مساءً",
        "09:00 مساءً"
    )

    private val consultationTypes = listOf(
        "استشارة فيديو مباشرة",
        "محادثة صوتية",
        "محادثة نصية (شات)"
    )

    private val _uiState = MutableStateFlow(BookAppointmentUiState())
    val uiState: StateFlow<BookAppointmentUiState> = _uiState.asStateFlow()

    init {
        val generatedDates = generateBookingDates()
        val initialDate = generatedDates.getOrElse(1) { generatedDates.firstOrNull().orEmpty() }
        val initialTime = timeSlots.getOrElse(1) { timeSlots.firstOrNull().orEmpty() }
        val initialType = consultationTypes.firstOrNull().orEmpty()

        if (isDemo) {
            val initialSpecId = "1"
            _uiState.update {
                it.copy(
                    isLoading = false,
                    specialists = demoSpecialists,
                    dates = generatedDates,
                    timeSlots = timeSlots,
                    consultationTypes = consultationTypes,
                    selectedSpecialistId = initialSpecId,
                    selectedDate = initialDate,
                    selectedTimeSlot = initialTime,
                    selectedType = initialType,
                    isValidAppointment = isFutureBooking(initialDate, initialTime)
                )
            }
        } else {
            viewModelScope.launch {
                AppointmentRepository.observeRegisteredSpecialists().collect { users ->
                    val registered = users.map { user ->
                        val profile = AppointmentRepository.getSpecialistProfile(user.uid)
                        Specialist(
                            id = user.uid,
                            name = user.name,
                            title = profile?.specialty?.takeIf { it.isNotBlank() } ?: "أخصائي تغذية",
                            rating = "",
                            avatarEmoji = "🩺"
                        )
                    }
                    _uiState.update { currentState ->
                        val newSpecId = if (registered.any { it.id == currentState.selectedSpecialistId }) {
                            currentState.selectedSpecialistId
                        } else {
                            registered.firstOrNull()?.id.orEmpty()
                        }
                        currentState.copy(
                            isLoading = false,
                            specialists = registered,
                            dates = generatedDates,
                            timeSlots = timeSlots,
                            consultationTypes = consultationTypes,
                            selectedSpecialistId = newSpecId,
                            selectedDate = if (currentState.selectedDate.isEmpty()) initialDate else currentState.selectedDate,
                            selectedTimeSlot = if (currentState.selectedTimeSlot.isEmpty()) initialTime else currentState.selectedTimeSlot,
                            selectedType = if (currentState.selectedType.isEmpty()) initialType else currentState.selectedType,
                            isValidAppointment = isFutureBooking(
                                if (currentState.selectedDate.isEmpty()) initialDate else currentState.selectedDate,
                                if (currentState.selectedTimeSlot.isEmpty()) initialTime else currentState.selectedTimeSlot
                            )
                        )
                    }
                }
            }
        }
    }

    fun onSelectSpecialist(id: String) {
        _uiState.update { it.copy(selectedSpecialistId = id) }
    }

    fun onSelectDate(date: String) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedDate = date,
                isValidAppointment = isFutureBooking(date, currentState.selectedTimeSlot)
            )
        }
    }

    fun onSelectTimeSlot(slot: String) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedTimeSlot = slot,
                isValidAppointment = isFutureBooking(currentState.selectedDate, slot)
            )
        }
    }

    fun onSelectConsultationType(type: String) {
        _uiState.update { it.copy(selectedType = type) }
    }

    fun onNotesChange(newNotes: String) {
        _uiState.update { it.copy(notes = newNotes) }
    }

    fun onProceedToPayment(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        val specialist = currentState.specialists.find { it.id == currentState.selectedSpecialistId }
        if (specialist != null && isFutureBooking(currentState.selectedDate, currentState.selectedTimeSlot)) {
            val draft = AppointmentDraft(
                specialistId = specialist.id,
                specialistName = specialist.name,
                sessionType = currentState.selectedType,
                appointmentDate = currentState.selectedDate,
                appointmentTime = currentState.selectedTimeSlot,
                notes = currentState.notes,
                price = 150.0
            )
            BookingCheckoutStore.selectAppointmentDraft(draft)
            onSuccess()
        }
    }

    companion object {
        private val bookingMonths = listOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )

        fun generateBookingDates(): List<String> {
            val calendar = Calendar.getInstance()
            return List(5) {
                val day = calendar.get(Calendar.DAY_OF_MONTH)
                val month = bookingMonths[calendar.get(Calendar.MONTH)]
                val year = calendar.get(Calendar.YEAR)
                val date = "$day $month $year"
                calendar.add(Calendar.DAY_OF_MONTH, 1)
                date
            }
        }

        fun isFutureBooking(date: String, time: String): Boolean {
            val dateParts = date.trim().split(" ")
            if (dateParts.size != 3) return false
            val day = dateParts[0].toIntOrNull() ?: return false
            val month = bookingMonths.indexOf(dateParts[1])
            if (month < 0) return false
            val year = dateParts[2].toIntOrNull() ?: return false

            val timeMatch = Regex("(\\d{1,2}):(\\d{2})").find(time) ?: return false
            var hour = timeMatch.groupValues[1].toIntOrNull() ?: return false
            val minute = timeMatch.groupValues[2].toIntOrNull() ?: return false

            if (time.contains("مساء")) {
                hour = hour % 12 + 12
            } else if (time.contains("صباح")) {
                hour %= 12
            }

            return runCatching {
                val calendar = Calendar.getInstance().apply {
                    clear()
                    isLenient = false
                    set(year, month, day, hour, minute, 0)
                }
                calendar.timeInMillis > System.currentTimeMillis()
            }.getOrDefault(false)
        }
    }
}
