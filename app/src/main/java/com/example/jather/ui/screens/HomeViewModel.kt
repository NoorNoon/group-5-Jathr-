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

/** The change since the start: lost, gained or the same. */
fun weightChangeText(startKg: Double, currentKg: Double): String {
    val change = startKg - currentKg
    return when {
        kotlin.math.abs(change) < 0.05 -> "الوزن ثابت"
        change > 0 -> "خسرتِ " + toArabicNumber(change) + " كجم"
        else -> "زدتِ " + toArabicNumber(-change) + " كجم"
    }
}

/**
 * Puts the weight the user saved in the profile into the weight card.
 * In Demo Mode the progress is recalculated from the demo start and goal weights.
 */
fun applyCurrentWeight(
    state: SharedHomeUiState,
    weightKg: String,
    demo: Boolean,
    startWeightKg: Double? = null,
    targetWeightKg: Double? = null
): SharedHomeUiState {
    val weight = weightKg.trim().toDoubleOrNull() ?: return state
    val old = state.weightProgress
    val text = toArabicNumber(weight) + " \u0643\u062C\u0645"
    if (!demo) {
        // A real account: the change since the first weekly follow-up, when there is one.
        val changeText = startWeightKg?.let { weightChangeText(it, weight) } ?: old.lostWeightText
        var progress = old
        // The bar and the percent need the start weight and a target weight that is not the same.
        if (startWeightKg != null && targetWeightKg != null && targetWeightKg != startWeightKg) {
            val fraction = ((weight - startWeightKg) / (targetWeightKg - startWeightKg)).coerceIn(0.0, 1.0)
            progress = progress.copy(
                progressFraction = fraction.toFloat(),
                progressPercentText = toArabicNumber(fraction * 100).substringBefore('\u066B') +
                        "\u066A \u0645\u0646 \u0627\u0644\u0637\u0631\u064A\u0642"
            )
        }
        return state.copy(weightProgress = progress.copy(currentWeight = text, lostWeightText = changeText))
    }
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
    private val homeRepository = HomeRepository(database.followUpDao(), database.userDetailsDao(), database.userAccountDao())
    private val uid = currentUserId()
    private val isSpecialist = SessionRole.isSpecialist
    private val isDemo = SessionRole.hasDemoData

    // The weight of the first weekly follow-up of a real account, used for the change text.
    private var startWeightKg: Double? = null
    private var targetWeightKg: Double? = null
    // The weight of the newest weekly follow-up (real account): it is the current weight when there is one.
    private var followUpWeight: String? = null
    // The last weight seen in the profile: when it changes, the profile weight is the newest one.
    private var lastProfileWeight: String? = null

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
                    val profileWeight = details?.weightKg.orEmpty()
                    // The user changed the weight in the profile: it is newer than the last follow-up.
                    if (lastProfileWeight != null && profileWeight != lastProfileWeight) followUpWeight = null
                    lastProfileWeight = profileWeight
                    val weight = followUpWeight ?: profileWeight
                    if (weight.isNotBlank()) {
                        _uiState.update { applyCurrentWeight(it, weight, isDemo, startWeightKg, targetWeightKg) }
                    }
                }
            }
        }
        // The rest belongs to other features: loaded when the screen opens.
        viewModelScope.launch {
            if (isSpecialist) {
                val data = homeRepository.loadSpecialistHome(AppointmentRepository.activeSpecialistId(), isDemo)
                _uiState.update { applySpecialistHome(it, data) }
            } else {
                // A new weekly follow-up changes the weight, the progress bar and the progress card,
                // so the client home is loaded again every time the follow-ups change.
                database.followUpDao().observeFollowUps(uid).collect { followUps ->
                    val data = homeRepository.loadClientHome(AppointmentRepository.activeClientId(), isDemo, uid)
                    startWeightKg = data.startWeightKg
                    targetWeightKg = data.targetWeightKg
                    val latestWeight = followUps.maxByOrNull { it.weekStartDate }?.weightKg
                        ?.takeIf { it.isFinite() && it > 0 }
                        ?.toString()
                    followUpWeight = if (isDemo) null else latestWeight
                    val savedWeight = followUpWeight
                        ?: profileRepository.observeDetails(uid).first()?.weightKg.orEmpty()
                    _uiState.update { applyCurrentWeight(applyClientHome(it, data), savedWeight, isDemo, startWeightKg, targetWeightKg) }
                }
            }
        }
    }
}
