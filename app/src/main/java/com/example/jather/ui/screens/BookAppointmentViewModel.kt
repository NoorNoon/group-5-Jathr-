package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.AppointmentDraft
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.AvailabilityRepository
import com.example.jather.data.BookingCheckoutStore
import com.example.jather.data.DEMO_SPECIALIST_KEY
import com.example.jather.data.DemoData
import com.example.jather.data.currentUserId
import com.example.jather.data.local.AvailabilityEntity
import com.example.jather.data.local.JathrDatabase
import kotlinx.coroutines.Job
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
    val isValidAppointment: Boolean = true,
    /** The selected day has no available time of the specialist: nothing can be booked. */
    val hasNoSlots: Boolean = false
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

    // The specialist's weekly availability (real accounts): the time slots are built from it.
    private val availabilityRepository = AvailabilityRepository(
        JathrDatabase.getInstance(application).availabilityDao()
    )
    private var availability: List<AvailabilityEntity> = emptyList()
    private var availabilityJob: Job? = null
    private var observedSpecialistId: String? = null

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
                            // The first real specialist; the demo specialist (a fixed name) only when there is no other.
                            (registered.firstOrNull { it.id != DEMO_SPECIALIST_KEY } ?: registered.firstOrNull())?.id.orEmpty()
                        }
                        currentState.copy(
                            isLoading = false,
                            specialists = registered,
                            dates = generatedDates,
                            consultationTypes = consultationTypes,
                            selectedSpecialistId = newSpecId,
                            selectedDate = if (currentState.selectedDate.isEmpty()) initialDate else currentState.selectedDate,
                            selectedType = if (currentState.selectedType.isEmpty()) initialType else currentState.selectedType
                        )
                    }
                    observeAvailability(_uiState.value.selectedSpecialistId)
                }
            }
        }
    }

    fun onSelectSpecialist(id: String) {
        _uiState.update { it.copy(selectedSpecialistId = id) }
        if (!isDemo) observeAvailability(id)
    }

    fun onSelectDate(date: String) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedDate = date,
                isValidAppointment = isFutureBooking(date, currentState.selectedTimeSlot)
            )
        }
        refreshSlots()
    }

    // Watches the availability of the selected specialist; the slots follow it when it changes.
    private fun observeAvailability(specialistId: String) {
        if (specialistId == observedSpecialistId) return
        observedSpecialistId = specialistId
        availabilityJob?.cancel()
        availability = emptyList()
        if (specialistId.isEmpty()) {
            refreshSlots()
            return
        }
        availabilityJob = viewModelScope.launch {
            availabilityRepository.availabilityOf(availabilityKeyOf(specialistId)).collect {
                availability = it
                refreshSlots()
            }
        }
    }

    // The demo specialist of the list is the demo specialist account: it saves its availability under that id.
    private fun availabilityKeyOf(specialistId: String): String =
        if (specialistId == DEMO_SPECIALIST_KEY) "demo_specialist_uid" else specialistId

    // Builds the slots of the selected date and clears a selected slot that is not offered any more.
    private fun refreshSlots() {
        if (isDemo) return
        _uiState.update { state ->
            if (state.isLoading) return@update state
            // The demo specialist keeps the fixed slots until he saves his availability.
            val slots = if (state.selectedSpecialistId == DEMO_SPECIALIST_KEY && availability.none { it.isEnabled }) {
                timeSlots
            } else {
                slotsForDate(state.selectedDate, availability)
            }
            val selected = if (state.selectedTimeSlot in slots) state.selectedTimeSlot else ""
            state.copy(
                timeSlots = slots,
                selectedTimeSlot = selected,
                hasNoSlots = slots.isEmpty(),
                isValidAppointment = selected.isEmpty() || isFutureBooking(state.selectedDate, selected)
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

        /** The weekday of a booking date such as "13 ديسمبر 2026": 0 = Sunday ... 6 = Saturday. */
        fun weekdayOf(date: String): Int? {
            val parts = date.trim().split(" ")
            if (parts.size != 3) return null
            val day = parts[0].toIntOrNull() ?: return null
            val month = bookingMonths.indexOf(parts[1])
            if (month < 0) return null
            val year = parts[2].toIntOrNull() ?: return null
            return runCatching {
                val calendar = Calendar.getInstance().apply {
                    clear()
                    isLenient = false
                    set(year, month, day)
                }
                calendar.get(Calendar.DAY_OF_WEEK) - 1
            }.getOrNull()
        }

        /** One-hour slots from "HH:mm" to "HH:mm", written like the other slots: "04:00 مساءً". */
        fun hourSlots(start: String, end: String): List<String> {
            fun minutes(text: String): Int? {
                val match = Regex("^(\\d{1,2}):(\\d{2})$").find(text.trim()) ?: return null
                val hour = match.groupValues[1].toInt()
                val minute = match.groupValues[2].toInt()
                return if (hour in 0..23 && minute in 0..59) hour * 60 + minute else null
            }
            val from = minutes(start) ?: return emptyList()
            val to = minutes(end) ?: return emptyList()
            val slots = mutableListOf<String>()
            var time = from
            while (time + 60 <= to) {
                val hour = time / 60
                val shownHour = if (hour % 12 == 0) 12 else hour % 12
                val period = if (hour >= 12) "مساءً" else "صباحاً"
                slots.add("%02d:%02d %s".format(java.util.Locale.US, shownHour, time % 60, period))
                time += 60
            }
            return slots
        }

        /** The slots of one date: the enabled day of the specialist's weekly availability, or none. */
        fun slotsForDate(date: String, availability: List<AvailabilityEntity>): List<String> {
            val weekday = weekdayOf(date) ?: return emptyList()
            val day = availability.firstOrNull { it.dayOfWeek == weekday && it.isEnabled } ?: return emptyList()
            return hourSlots(day.startTime, day.endTime)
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
