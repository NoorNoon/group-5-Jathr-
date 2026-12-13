package com.example.jather.ui.screens.specialist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.PlanRepository
import com.example.jather.data.accountClientId
import com.example.jather.data.local.ClientProfileEntity
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.SpecialistNoteEntity
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClientProfileUiState(
    val isDemo: Boolean = false,
    val isLoading: Boolean = true,
    val ageYears: Int? = null,
    val goal: String = "",
    val healthSummary: String = "",
    val notes: List<SpecialistNoteEntity> = emptyList(),
    val noteText: String = "",
    val noteSaved: Boolean = false,
    val error: String? = null
)

/** A note must have some text. */
fun validateNote(text: String): Boolean = text.trim().isNotEmpty()

/** The health summary of the client, written only from what the client saved in the assessment. */
fun healthSummaryOf(profile: ClientProfileEntity?): String {
    if (profile == null) return ""
    val lines = mutableListOf<String>()
    if (profile.conditionsText.isNotBlank()) lines.add("الأمراض المزمنة: " + profile.conditionsText.trim())
    if (!profile.allergies.isNullOrBlank()) lines.add("الحساسية: " + profile.allergies.trim())
    return lines.joinToString("\n")
}

/** The age and the goal under the client's name, or "no data" when the client saved none of them. */
fun clientInfoText(ageYears: Int?, goal: String): String {
    val parts = mutableListOf<String>()
    if (goal.isNotBlank()) parts.add(goal.trim())
    if (ageYears != null && ageYears > 0) parts.add(toArabicDigits(ageYears.toString()) + " سنة")
    return if (parts.isEmpty()) "لا توجد بيانات" else parts.joinToString(" · ")
}

private fun toArabicDigits(text: String): String =
    text.map { if (it in '0'..'9') '\u0660' + (it - '0') else it }.joinToString("")

class ClientProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JathrDatabase.getInstance(application)
    private val noteDao = database.specialistNoteDao()
    private val isDemo = SessionRole.hasDemoData
    private val specialistId = AppointmentRepository.activeSpecialistId()

    // The clients of the screens have a number; the saved data of a real client is kept under his user id.
    private var loadedClientId: Int? = null
    private var clientKey: String = ""

    private val _uiState = MutableStateFlow(ClientProfileUiState(isDemo = isDemo))
    val uiState: StateFlow<ClientProfileUiState> = _uiState.asStateFlow()

    fun load(clientId: Int) {
        if (loadedClientId == clientId) return
        loadedClientId = clientId
        viewModelScope.launch {
            val userId = if (isDemo) null else userIdOf(clientId)
            clientKey = userId ?: clientId.toString()

            if (userId != null) {
                val profile = database.userAccountDao().getClientProfile(userId)
                _uiState.update {
                    it.copy(
                        ageYears = profile?.ageYears?.takeIf { age -> age > 0 },
                        goal = profile?.healthGoal.orEmpty(),
                        healthSummary = healthSummaryOf(profile)
                    )
                }
            }
            _uiState.update { it.copy(isLoading = false) }

            noteDao.observeNotes(specialistId, clientKey).collect { notes ->
                _uiState.update { it.copy(notes = notes) }
            }
        }
    }

    // The user id of the client who has this number, among the clients of this specialist.
    private suspend fun userIdOf(clientId: Int): String? {
        val clientIds = AppointmentRepository.getSpecialistAppointments(specialistId)
            .map { it.clientId }
            .distinct()
        return clientIds.firstOrNull { userId ->
            val number = userId.toIntOrNull() ?: PlanRepository.clientIdForUser(userId) ?: accountClientId(userId)
            number == clientId
        }
    }

    fun onNoteChange(text: String) {
        _uiState.update { it.copy(noteText = text, noteSaved = false, error = null) }
    }

    fun onSaveNote() {
        val text = _uiState.value.noteText
        if (!validateNote(text)) {
            _uiState.update { it.copy(error = "اكتبي الملاحظة أولاً") }
            return
        }
        viewModelScope.launch {
            noteDao.insertNote(
                SpecialistNoteEntity(
                    specialistId = specialistId,
                    clientId = clientKey,
                    text = text.trim()
                )
            )
            _uiState.update { it.copy(noteText = "", noteSaved = true, error = null) }
        }
    }
}
