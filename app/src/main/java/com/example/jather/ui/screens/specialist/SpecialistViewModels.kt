package com.example.jather.ui.screens.specialist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.DemoData
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.SpecialistNoteEntity
import com.example.jather.data.local.UserDetailsEntity
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class SpecialistClient(
    val id: String,
    val name: String,
    val goal: String,
    val week: Int,
    val status: String
)

data class ClientListUiState(
    val clients: List<SpecialistClient> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ClientListViewModel(application: Application) : AndroidViewModel(application) {
    private val database = JathrDatabase.getInstance(application)
    private val userDao = database.userDao()

    private val _uiState = MutableStateFlow(ClientListUiState())
    val uiState: StateFlow<ClientListUiState> = _uiState.asStateFlow()

    init {
        loadClients()
    }

    fun loadClients() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                if (SessionRole.hasDemoData) {
                    val demoClients = DemoData.clients.map {
                        SpecialistClient(
                            id = it.id.toString(),
                            name = it.name,
                            goal = it.goal,
                            week = it.week,
                            status = it.status
                        )
                    }
                    _uiState.update { it.copy(clients = demoClients, isLoading = false) }
                } else {
                    userDao.observeUsers().collect { users ->
                        val clientProfiles = users.filter { !it.isSpecialist }
                        val specialistClients = clientProfiles.map { profile ->
                            SpecialistClient(
                                id = profile.uid,
                                name = profile.name,
                                goal = "",
                                week = 0,
                                status = ""
                            )
                        }
                        _uiState.update { it.copy(clients = specialistClients, isLoading = false) }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }
}

data class ClientProfileUiState(
    val clientName: String = "",
    val details: UserDetailsEntity? = null,
    val notes: List<SpecialistNoteEntity> = emptyList(),
    val isSavingNote: Boolean = false,
    val noteError: String? = null,
    val noteSuccess: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ClientProfileViewModel(application: Application, private val clientId: String) : AndroidViewModel(application) {
    private val database = JathrDatabase.getInstance(application)
    private val userDao = database.userDao()
    private val userDetailsDao = database.userDetailsDao()
    private val specialistNoteDao = database.specialistNoteDao()

    private val _uiState = MutableStateFlow(ClientProfileUiState())
    val uiState: StateFlow<ClientProfileUiState> = _uiState.asStateFlow()

    init {
        loadClientProfile()
    }

    fun loadClientProfile() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val internalUid = if (SessionRole.hasDemoData) "demo_client_$clientId" else clientId

                if (SessionRole.hasDemoData) {
                    val demoClientId = clientId.toIntOrNull() ?: DemoData.CURRENT_CLIENT_ID
                    val demoClient = DemoData.client(demoClientId)
                    val clientName = demoClient?.name ?: DemoData.currentClientName

                    var details = userDetailsDao.getDetails(internalUid)
                    if (details == null) {
                        details = UserDetailsEntity(
                            uid = internalUid,
                            goal = demoClient?.goal.orEmpty(),
                            weightKg = "70.2",
                            heightCm = "162",
                            allergies = "حساسية اللاكتوز"
                        )
                        userDetailsDao.insert(details)
                    }

                    launch {
                        userDetailsDao.observeDetails(internalUid).collect { updatedDetails ->
                            _uiState.update { state ->
                                state.copy(
                                    clientName = clientName,
                                    details = updatedDetails ?: details,
                                    isLoading = false
                                )
                            }
                        }
                    }

                    launch {
                        specialistNoteDao.observeNotes(internalUid).collect { notes ->
                            _uiState.update { state -> state.copy(notes = notes) }
                        }
                    }
                } else {
                    val profile = userDao.getUserByUid(internalUid)
                    launch {
                        userDetailsDao.observeDetails(internalUid).collect { details ->
                            _uiState.update { state ->
                                state.copy(
                                    clientName = profile?.name ?: "",
                                    details = details,
                                    isLoading = false
                                )
                            }
                        }
                    }

                    launch {
                        specialistNoteDao.observeNotes(internalUid).collect { notes ->
                            _uiState.update { state -> state.copy(notes = notes) }
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    fun saveSpecialistNote(noteText: String, onSuccess: () -> Unit) {
        val trimmed = noteText.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(noteError = "لا يمكن حفظ ملاحظة فارغة", noteSuccess = null) }
            return
        }
        if (_uiState.value.isSavingNote) return

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isSavingNote = true, noteError = null, noteSuccess = null) }
                val internalUid = if (SessionRole.hasDemoData) "demo_client_$clientId" else clientId
                val noteEntity = SpecialistNoteEntity(
                    id = UUID.randomUUID().toString(),
                    clientUid = internalUid,
                    note = trimmed,
                    createdAt = System.currentTimeMillis()
                )
                specialistNoteDao.insertNote(noteEntity)
                _uiState.update { it.copy(isSavingNote = false, noteSuccess = "تم حفظ الملاحظة بنجاح", noteError = null) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSavingNote = false, noteError = "فشل الحفظ: ${e.localizedMessage}", noteSuccess = null) }
            }
        }
    }

    fun clearNoteMessages() {
        _uiState.update { it.copy(noteError = null, noteSuccess = null) }
    }
}

data class NutritionAssessmentUiState(
    val clientName: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val gender: String = "",
    val goal: String = "",
    val conditions: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class NutritionAssessmentViewModel(application: Application, private val clientId: String) : AndroidViewModel(application) {
    private val database = JathrDatabase.getInstance(application)
    private val userDao = database.userDao()
    private val userDetailsDao = database.userDetailsDao()

    private val _uiState = MutableStateFlow(NutritionAssessmentUiState())
    val uiState: StateFlow<NutritionAssessmentUiState> = _uiState.asStateFlow()

    init {
        loadAssessment()
    }

    fun loadAssessment() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val internalUid = if (SessionRole.hasDemoData) "demo_client_$clientId" else clientId

                if (SessionRole.hasDemoData) {
                    val demoClientId = clientId.toIntOrNull() ?: DemoData.CURRENT_CLIENT_ID
                    val demoClient = DemoData.client(demoClientId)
                    val clientName = demoClient?.name ?: DemoData.currentClientName

                    var details = userDetailsDao.getDetails(internalUid)
                    if (details == null) {
                        details = UserDetailsEntity(
                            uid = internalUid,
                            heightCm = "162",
                            weightKg = "71",
                            gender = "أنثى",
                            goal = demoClient?.goal ?: "إنقاص الوزن",
                            allergies = "ضغط الدم,حساسية اللاكتوز"
                        )
                        userDetailsDao.insert(details)
                    }

                    _uiState.update {
                        it.copy(
                            clientName = clientName,
                            age = "٢٨",
                            height = details.heightCm,
                            weight = details.weightKg,
                            gender = details.gender.ifBlank { "أنثى" },
                            goal = details.goal,
                            conditions = if (details.allergies.isNotBlank()) details.allergies.split(",").toSet() else emptySet(),
                            isLoading = false
                        )
                    }
                } else {
                    val profile = userDao.getUserByUid(internalUid)
                    val details = userDetailsDao.getDetails(internalUid)
                    _uiState.update {
                        it.copy(
                            clientName = profile?.name ?: "",
                            age = "",
                            height = details?.heightCm.orEmpty(),
                            weight = details?.weightKg.orEmpty(),
                            gender = details?.gender.orEmpty(),
                            goal = details?.goal.orEmpty(),
                            conditions = if (!details?.allergies.isNullOrBlank()) details!!.allergies.split(",").toSet() else emptySet(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    fun saveAssessment(age: String, height: String, weight: String, gender: String, goal: String, conditions: Set<String>, onSuccess: () -> Unit) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isSaving = true, errorMessage = null) }
                val internalUid = if (SessionRole.hasDemoData) "demo_client_$clientId" else clientId
                val existing = userDetailsDao.getDetails(internalUid) ?: UserDetailsEntity(uid = internalUid)
                val updated = existing.copy(
                    heightCm = height,
                    weightKg = weight,
                    gender = gender,
                    goal = goal,
                    allergies = conditions.joinToString(",")
                )
                userDetailsDao.insert(updated)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.localizedMessage) }
            }
        }
    }
}

data class SpecialistFile(
    val id: Int,
    val name: String,
    val type: String,
    val date: String,
    val size: String,
    val status: String
)

data class SpecialistMedicalFilesUiState(
    val files: List<SpecialistFile> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SpecialistMedicalFilesViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(SpecialistMedicalFilesUiState(files = emptyList(), isLoading = false))
    val uiState: StateFlow<SpecialistMedicalFilesUiState> = _uiState.asStateFlow()
}

data class MedicalAnalysisReviewUiState(
    val file: SpecialistFile? = null,
    val client: SpecialistClient? = null,
    val reviewStatus: String = "بانتظار المراجعة",
    val reviewNote: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class MedicalAnalysisReviewViewModel(application: Application, private val fileId: Int) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(
        MedicalAnalysisReviewUiState(
            file = null,
            client = null,
            isLoading = false
        )
    )
    val uiState: StateFlow<MedicalAnalysisReviewUiState> = _uiState.asStateFlow()

    fun updateStatus(status: String) {
        _uiState.update { it.copy(reviewStatus = status) }
    }

    fun updateNote(note: String) {
        _uiState.update { it.copy(reviewNote = note) }
    }

    fun saveReview() {
        _uiState.update { it.copy(isSaved = true) }
    }
}

data class MyFile(val id: Int, val name: String, val type: String, val meta: String, val status: String)

data class ClientMedicalFilesUiState(
    val files: List<MyFile> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ClientMedicalFilesViewModel(application: Application) : AndroidViewModel(application) {
    private val initialFiles: List<MyFile> = listOf(
        MyFile(1, "وصفة طبية.jpg", "الوصفات", "JPG · ١٫٤ ميجابايت · اليوم", "جار الرفع"),
        MyFile(2, "تحليل الدم الشامل.pdf", "نتائج التحليل", "PDF · ٢٫١ ميجابايت · ٢٨ سبتمبر", "مشاركة"),
        MyFile(3, "تقرير فيتامين د.pdf", "نتائج التحليل", "PDF · ٠٫٨ ميجابايت · ٢٨ سبتمبر", "مشاركة"),
        MyFile(4, "تقرير تكوين الجسم.pdf", "التقارير", "PDF · ١٫٢ ميجابايت · ١٥ سبتمبر", "مشاركة")
    )

    private val _uiState = MutableStateFlow(ClientMedicalFilesUiState(files = initialFiles))
    val uiState: StateFlow<ClientMedicalFilesUiState> = _uiState.asStateFlow()

    fun addFile(label: String) {
        val current = _uiState.value.files.toMutableList()
        current.add(0, MyFile(current.size + 5, "ملف جديد ($label)", "التقارير", "٠٫٥ ميجابايت · اليوم", "جار الرفع"))
        _uiState.update { it.copy(files = current) }
    }

    fun removeFile(id: Int) {
        val current = _uiState.value.files.filter { it.id != id }
        _uiState.update { it.copy(files = current) }
    }
}
