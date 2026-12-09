package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.AvailabilityRepository
import com.example.jather.data.currentUserId
import com.example.jather.data.local.AvailabilityEntity
import com.example.jather.data.local.JathrDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AvailabilityError { MISSING_TIME, END_BEFORE_START }

/** The screen state: the 7 days (labels are added by the Route from strings.xml) and one-time events. */
data class AvailabilityScreenState(
    val days: List<DayAvailabilityUi> = emptyList(),
    val isLoading: Boolean = true,
    val error: AvailabilityError? = null,
    val saved: Boolean = false
)

/** Rule: every enabled day needs a start and an end time, and the end must be after the start ("HH:mm" compares as text). */
fun validateAvailability(days: List<DayAvailabilityUi>): AvailabilityError? {
    for (day in days) {
        if (!day.isAvailable) continue
        if (day.startTime.isBlank() || day.endTime.isBlank()) return AvailabilityError.MISSING_TIME
        if (day.endTime <= day.startTime) return AvailabilityError.END_BEFORE_START
    }
    return null
}

/** Turns the saved rows into 7 screen days (Sunday = 0). Days with no row are off and empty. */
fun buildAvailabilityDays(saved: List<AvailabilityEntity>): List<DayAvailabilityUi> =
    (0..6).map { day ->
        val row = saved.firstOrNull { it.dayOfWeek == day }
        DayAvailabilityUi(
            id = day.toString(),
            isAvailable = row?.isEnabled ?: false,
            startTime = row?.startTime.orEmpty(),
            endTime = row?.endTime.orEmpty()
        )
    }

class AvailabilityViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AvailabilityRepository(
        JathrDatabase.getInstance(application).availabilityDao()
    )

    private val specialistId: String = currentUserId()

    private val _uiState = MutableStateFlow(AvailabilityScreenState())
    val uiState: StateFlow<AvailabilityScreenState> = _uiState.asStateFlow()

    init {
        // A form: load the saved week once; after that the user's edits live in the state until Save.
        viewModelScope.launch {
            val saved = repository.availabilityOf(specialistId).first()
            _uiState.update { it.copy(days = buildAvailabilityDays(saved), isLoading = false) }
        }
    }

    fun onDayToggle(id: String) = updateDay(id) { it.copy(isAvailable = !it.isAvailable) }

    fun onStartTimeSelected(id: String, time: String) = updateDay(id) { it.copy(startTime = time) }

    fun onEndTimeSelected(id: String, time: String) = updateDay(id) { it.copy(endTime = time) }

    fun onSaveClick() {
        val days = _uiState.value.days
        val error = validateAvailability(days)
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            repository.save(
                specialistId,
                days.map {
                    AvailabilityEntity(
                        id = "",
                        specialistId = specialistId,
                        dayOfWeek = it.id.toInt(),
                        startTime = it.startTime,
                        endTime = it.endTime,
                        isEnabled = it.isAvailable
                    )
                }
            )
            _uiState.update { it.copy(saved = true) }
        }
    }

    fun onErrorShown() = _uiState.update { it.copy(error = null) }

    private fun updateDay(id: String, change: (DayAvailabilityUi) -> DayAvailabilityUi) {
        _uiState.update { state ->
            state.copy(days = state.days.map { if (it.id == id) change(it) else it })
        }
    }
}
