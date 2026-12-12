package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.ProfileRepository
import com.example.jather.data.currentUserId
import com.example.jather.data.demoProfileDetails
import com.example.jather.data.demoProfileName
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.UserDetailsEntity
import com.example.jather.data.local.UserProfileEntity
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AccountMessage { NAME_REQUIRED, PHONE_INVALID, SAVED }

data class AccountScreenState(
    val account: AccountUiState = AccountUiState(),
    val message: AccountMessage? = null
)

private val PHONE_REGEX = Regex("\\d{9,10}")

/** Age in whole years from "yyyy/MM/dd", or null if the text is not a date. */
fun ageFromBirthDate(birthDate: String, year: Int, month: Int, day: Int): Int? {
    val parts = birthDate.trim().split("/")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    var age = year - y
    if (month < m || (month == m && day < d)) age--
    return if (age in 0..120) age else null
}

/** The saved name and email go into the card (the name is kept if the user is typing a new one). */
fun applyProfile(account: AccountUiState, profile: UserProfileEntity?, nameEdited: Boolean) = account.copy(
    email = profile?.email.orEmpty(),
    fullName = if (nameEdited) account.fullName else profile?.name.orEmpty()
)

/** The saved details go into the card (the phone is kept if the user is typing a new one). */
fun applyDetails(
    account: AccountUiState,
    details: UserDetailsEntity?,
    phoneEdited: Boolean,
    today: Triple<Int, Int, Int>
): AccountUiState {
    val age = details?.birthDate?.let { ageFromBirthDate(it, today.first, today.second, today.third) }
    val height = details?.heightCm.orEmpty()
    val weight = details?.weightKg.orEmpty()
    return account.copy(
        phone = if (phoneEdited) account.phone else details?.phone.orEmpty(),
        age = if (age != null) "$age سنة" else "",
        heightWeight = if (height.isNotBlank() && weight.isNotBlank()) "$height سم / $weight كجم" else "",
        goal = details?.goal.orEmpty(),
        chronicConditions = details?.chronicConditions.orEmpty(),
        allergies = details?.allergies.orEmpty(),
        specialization = details?.specialization.orEmpty(),
        qualification = details?.qualification.orEmpty(),
        certificates = details?.certificates.orEmpty(),
        yearsOfExperience = details?.yearsOfExperience.orEmpty(),
        workplace = details?.workplace.orEmpty()
    )
}

/** The number of medical files and of unread notifications go into the card. */
fun applyCounts(account: AccountUiState, medicalFiles: Int?, unreadNotifications: Int?) = account.copy(
    medicalFilesCount = medicalFiles ?: account.medicalFilesCount,
    newNotificationsCount = unreadNotifications ?: account.newNotificationsCount
)

class AccountViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JathrDatabase.getInstance(application)
    private val repository = ProfileRepository(database.userDao(), database.userDetailsDao())
    private val uid = currentUserId()

    // true while the user has typed a new value that is not saved yet
    private var nameEdited = false
    private var phoneEdited = false

    private val _uiState = MutableStateFlow(
        AccountScreenState(account = AccountUiState(isSpecialist = SessionRole.isSpecialist))
    )
    val uiState: StateFlow<AccountScreenState> = _uiState.asStateFlow()

    init {
        // Demo Mode: the first time, save the demo profile (the screens below pick it up by themselves).
        if (SessionRole.hasDemoData) {
            viewModelScope.launch {
                repository.seedDemoProfile(
                    uid, demoProfileName(SessionRole.isSpecialist), demoProfileDetails(SessionRole.isSpecialist, uid)
                )
            }
        }
        // The profile is watched (Flow): after Edit Profile saves, this screen updates by itself.
        viewModelScope.launch {
            repository.observeProfile(uid).collect { profile ->
                _uiState.update { it.copy(account = applyProfile(it.account, profile, nameEdited)) }
            }
        }
        viewModelScope.launch {
            repository.observeDetails(uid).collect { details ->
                val now = Calendar.getInstance()
                val today = Triple(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH))
                _uiState.update { it.copy(account = applyDetails(it.account, details, phoneEdited, today)) }
            }
        }
        // The unread notifications are counted from the notification table (Flow, so it updates by itself).
        viewModelScope.launch {
            database.notificationDao().observeNotifications(uid).collect { list ->
                val unread = list.count { !it.isRead }
                _uiState.update { it.copy(account = applyCounts(it.account, null, unread)) }
            }
        }
        // The medical files are counted from the medical_file table when the screen opens.
        viewModelScope.launch {
            val files = database.medicalFileDao().getFilesForClient(uid).size
            _uiState.update { it.copy(account = applyCounts(it.account, files, null)) }
        }
    }

    fun onFullNameChange(value: String) {
        nameEdited = true
        _uiState.update { it.copy(account = it.account.copy(fullName = value)) }
    }

    fun onPhoneChange(value: String) {
        phoneEdited = true
        _uiState.update { it.copy(account = it.account.copy(phone = value)) }
    }

    fun onSaveClick() {
        val account = _uiState.value.account
        if (account.fullName.isBlank()) {
            _uiState.update { it.copy(message = AccountMessage.NAME_REQUIRED) }
            return
        }
        if (account.phone.isNotBlank() && !PHONE_REGEX.matches(account.phone.trim())) {
            _uiState.update { it.copy(message = AccountMessage.PHONE_INVALID) }
            return
        }
        viewModelScope.launch {
            repository.saveNameAndPhone(uid, account.fullName.trim(), account.phone.trim())
            nameEdited = false
            phoneEdited = false
            _uiState.update { it.copy(message = AccountMessage.SAVED) }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
