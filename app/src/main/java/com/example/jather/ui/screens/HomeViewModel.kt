package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.ClientHomeData
import com.example.jather.data.DemoData
import com.example.jather.data.DemoHomeData
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.HomeRepository
import com.example.jather.data.ProfileRepository
import com.example.jather.data.SpecialistHomeData
import com.example.jather.data.currentUserId
import com.example.jather.data.local.JathrDatabase
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

fun firstName(fullName: String): String = fullName.trim().substringBefore(" ")

/** Puts the client data of the other features into the screen state. */
fun applyClientHome(state: SharedHomeUiState, data: ClientHomeData) = state.copy(
    nextAppointment = data.nextAppointment,
    weightProgress = data.weightProgress,
    latestNote = data.latestNote,
    progressOverview = data.progressOverview
)

/** Puts the specialist data into the screen state; the counters are counted from the lists. */
fun applySpecialistHome(state: SharedHomeUiState, data: SpecialistHomeData) = state.copy(
    todayAppointmentsCount = data.todayAppointments.size,
    activeClientsCount = data.activeClientsCount,
    newFollowUpsCount = data.pendingFollowUps.size,
    todayAppointmentsList = data.todayAppointments,
    pendingFollowUpsList = data.pendingFollowUps
)

/** Turns 70.2 into the Arabic text shown on the screen: ٧٠٫٢ */
fun toArabicNumber(value: Double): String =
    String.format(Locale.US, "%.1f", value)
        .map { c -> if (c in '0'..'9') '\u0660' + (c - '0') else if (c == '.') '\u066B' else c }
        .joinToString("")

/**
 * Puts the weight the user saved in the profile into the weight card.
 * In Demo Mode the progress is recalculated from the demo start and goal weights.
 */
fun applyCurrentWeight(state: SharedHomeUiState, weightKg: String, demo: Boolean): SharedHomeUiState {
    val weight = weightKg.trim().toDoubleOrNull() ?: return state
    val old = state.weightProgress
    val text = toArabicNumber(weight) + " \u0643\u062C\u0645"
    if (!demo) return state.copy(weightProgress = old.copy(currentWeight = text))
    val start = DemoHomeData.START_WEIGHT
    val goal = DemoHomeData.GOAL_WEIGHT
    val fraction = ((start - weight) / (start - goal)).coerceIn(0.0, 1.0)
    val lost = (start - weight).coerceAtLeast(0.0)
    return state.copy(
        weightProgress = old.copy(
            currentWeight = text,
            progressFraction = fraction.toFloat(),
            progressPercentText = toArabicNumber(fraction * 100).substringBefore('\u066B') + "\u066A \u0645\u0646 \u0627\u0644\u0637\u0631\u064A\u0642",
            lostWeightText = "\u062E\u0633\u0631\u062A\u0650 " + toArabicNumber(lost) + " \u0645\u0646 " + toArabicNumber(start - goal) + " \u0643\u062C\u0645"
        )
    )
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JathrDatabase.getInstance(application)
    private val profileRepository = ProfileRepository(database.userDao(), database.userDetailsDao())
    private val homeRepository = HomeRepository()
    private val uid = currentUserId()
    private val isSpecialist = SessionRole.isSpecialist
    private val isDemo = SessionRole.hasDemoData

    private val _uiState = MutableStateFlow(SharedHomeUiState(isSpecialist = isSpecialist))
    val uiState: StateFlow<SharedHomeUiState> = _uiState.asStateFlow()

    init {
        // The name is watched: it changes by itself after the user edits the profile.
        viewModelScope.launch {
            profileRepository.observeProfile(uid).collect { profile ->
                val name = when {
                    !isDemo -> firstName(profile?.name.orEmpty())
                    isSpecialist -> DemoData.SPECIALIST_NAME.removePrefix("أ. ").substringBefore(" ")
                    else -> firstName(DemoData.currentClientName)
                }
                _uiState.update { it.copy(userName = name) }
            }
        }
        // The weight is watched too: it changes by itself after the user edits the profile.
        if (!isSpecialist) {
            viewModelScope.launch {
                profileRepository.observeDetails(uid).collect { details ->
                    val weight = details?.weightKg.orEmpty()
                    if (weight.isNotBlank()) {
                        _uiState.update { applyCurrentWeight(it, weight, isDemo) }
                    }
                }
            }
        }
        // The rest belongs to other features: loaded once when the screen opens.
        viewModelScope.launch {
            if (isSpecialist) {
                val data = homeRepository.loadSpecialistHome(AppointmentRepository.activeSpecialistId(), isDemo)
                _uiState.update { applySpecialistHome(it, data) }
            } else {
                val data = homeRepository.loadClientHome(AppointmentRepository.activeClientId(), isDemo)
                val savedWeight = profileRepository.observeDetails(uid).first()?.weightKg.orEmpty()
                _uiState.update { applyCurrentWeight(applyClientHome(it, data), savedWeight, isDemo) }
            }
        }
    }
}
