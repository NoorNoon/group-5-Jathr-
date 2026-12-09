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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EditProfileError { NAME_REQUIRED, PHONE_INVALID, EMAIL_INVALID, HEIGHT_INVALID, WEIGHT_INVALID }

data class EditProfileScreenState(
    val form: EditProfileUiState = EditProfileUiState(),
    val isLoading: Boolean = true,
    val error: EditProfileError? = null,
    val saved: Boolean = false
)

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
private val PHONE_REGEX = Regex("\\d{9,10}")

/** Rules: name is required; phone is 9-10 digits; email has a valid shape; clients: height 50-250 cm, weight 20-300 kg. */
fun validateProfile(form: EditProfileUiState): EditProfileError? {
    if (form.fullName.isBlank()) return EditProfileError.NAME_REQUIRED
    if (form.phone.isNotBlank() && !PHONE_REGEX.matches(form.phone.trim())) return EditProfileError.PHONE_INVALID
    if (form.email.isNotBlank() && !EMAIL_REGEX.matches(form.email.trim())) return EditProfileError.EMAIL_INVALID
    if (!form.isSpecialist) {
        if (form.heightCm.isNotBlank() && form.heightCm.trim().toDoubleOrNull()?.let { it in 50.0..250.0 } != true) {
            return EditProfileError.HEIGHT_INVALID
        }
        if (form.weightKg.isNotBlank() && form.weightKg.trim().toDoubleOrNull()?.let { it in 20.0..300.0 } != true) {
            return EditProfileError.WEIGHT_INVALID
        }
    }
    return null
}

/** Puts the saved rows together into the form the screen shows. */
fun buildEditProfileForm(
    isSpecialist: Boolean,
    profile: UserProfileEntity?,
    details: UserDetailsEntity?
) = EditProfileUiState(
    isSpecialist = isSpecialist,
    fullName = profile?.name.orEmpty(),
    phone = details?.phone.orEmpty(),
    email = profile?.email.orEmpty(),
    gender = details?.gender.orEmpty(),
    birthDate = details?.birthDate.orEmpty(),
    heightCm = details?.heightCm.orEmpty(),
    weightKg = details?.weightKg.orEmpty(),
    goal = details?.goal.orEmpty(),
    chronicConditions = details?.chronicConditions.orEmpty(),
    allergies = details?.allergies.orEmpty(),
    specialization = details?.specialization.orEmpty(),
    qualification = details?.qualification.orEmpty(),
    certificates = details?.certificates.orEmpty(),
    yearsOfExperience = details?.yearsOfExperience.orEmpty(),
    workplace = details?.workplace.orEmpty()
)

class EditProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JathrDatabase.getInstance(application)
    private val repository = ProfileRepository(database.userDao(), database.userDetailsDao())
    private val uid = currentUserId()
    private val isSpecialist = SessionRole.isSpecialist

    private val _uiState = MutableStateFlow(
        EditProfileScreenState(form = EditProfileUiState(isSpecialist = isSpecialist))
    )
    val uiState: StateFlow<EditProfileScreenState> = _uiState.asStateFlow()

    init {
        // A form: load the saved profile once; after that the user's typing lives in the state until Save.
        viewModelScope.launch {
            if (SessionRole.hasDemoData) {
                repository.seedDemoProfile(uid, demoProfileName(isSpecialist), demoProfileDetails(isSpecialist, uid))
            }
            val profile = repository.observeProfile(uid).first()
            val details = repository.observeDetails(uid).first()
            _uiState.update {
                it.copy(form = buildEditProfileForm(isSpecialist, profile, details), isLoading = false)
            }
        }
    }

    fun onFullNameChange(value: String) = updateForm { it.copy(fullName = value) }
    fun onPhoneChange(value: String) = updateForm { it.copy(phone = value) }
    fun onEmailChange(value: String) = updateForm { it.copy(email = value) }
    fun onGenderSelected(value: String) = updateForm { it.copy(gender = value) }
    fun onBirthDateChange(value: String) = updateForm { it.copy(birthDate = value) }
    fun onHeightChange(value: String) = updateForm { it.copy(heightCm = value) }
    fun onWeightChange(value: String) = updateForm { it.copy(weightKg = value) }
    fun onGoalChange(value: String) = updateForm { it.copy(goal = value) }
    fun onChronicConditionsChange(value: String) = updateForm { it.copy(chronicConditions = value) }
    fun onAllergiesChange(value: String) = updateForm { it.copy(allergies = value) }
    fun onSpecializationChange(value: String) = updateForm { it.copy(specialization = value) }
    fun onQualificationChange(value: String) = updateForm { it.copy(qualification = value) }
    fun onCertificatesChange(value: String) = updateForm { it.copy(certificates = value) }
    fun onYearsChange(value: String) = updateForm { it.copy(yearsOfExperience = value) }
    fun onWorkplaceChange(value: String) = updateForm { it.copy(workplace = value) }

    fun onSave() {
        val form = _uiState.value.form
        val error = validateProfile(form)
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            // TODO: logic - changing the email must also update Firebase Authentication, so it is not saved here yet
            repository.saveProfile(
                uid = uid,
                name = form.fullName.trim(),
                details = UserDetailsEntity(
                    uid = uid,
                    phone = form.phone.trim(),
                    gender = form.gender,
                    birthDate = form.birthDate,
                    heightCm = form.heightCm.trim(),
                    weightKg = form.weightKg.trim(),
                    goal = form.goal,
                    chronicConditions = form.chronicConditions,
                    allergies = form.allergies,
                    specialization = form.specialization,
                    qualification = form.qualification,
                    certificates = form.certificates,
                    yearsOfExperience = form.yearsOfExperience,
                    workplace = form.workplace
                )
            )
            _uiState.update { it.copy(saved = true) }
        }
    }

    fun onErrorShown() = _uiState.update { it.copy(error = null) }

    private fun updateForm(change: (EditProfileUiState) -> EditProfileUiState) {
        _uiState.update { it.copy(form = change(it.form)) }
    }
}
