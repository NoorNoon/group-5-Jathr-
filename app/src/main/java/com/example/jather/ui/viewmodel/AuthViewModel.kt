package com.example.jather.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.local.database.JathrDatabase
import com.example.jather.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val userId: String? = null,
    val userRole: String? = null,
    val fullName: String? = null,
    val email: String? = null,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository: UserRepository

    init {
        val userDao = JathrDatabase.getDatabase(application).userDao()
        userRepository = UserRepository(userDao)
    }

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "الرجاء إدخال البريد الإلكتروني وكلمة المرور") }
            onResult(false, "الرجاء إدخال البريد الإلكتروني وكلمة المرور")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = userRepository.login(email, password)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userId = user.userId,
                            userRole = user.role,
                            fullName = user.fullName,
                            email = user.email,
                            error = null
                        )
                    }
                    onResult(true, null)
                },
                onFailure = { err ->
                    val msg = err.message ?: "حدث خطأ أثناء تسجيل الدخول"
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                    onResult(false, msg)
                }
            )
        }
    }

    fun signUpClient(
        email: String,
        fullName: String,
        phone: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank() || fullName.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "الرجاء تعبئة الحقول الإجبارية") }
            onResult(false, "الرجاء تعبئة الحقول الإجبارية")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = userRepository.registerClient(email, fullName, phone, password)
            result.fold(
                onSuccess = { userId ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userId = userId,
                            userRole = "CLIENT",
                            fullName = fullName,
                            email = email,
                            error = null
                        )
                    }
                    onResult(true, null)
                },
                onFailure = { err ->
                    val msg = err.message ?: "فشل إنشاء الحساب"
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                    onResult(false, msg)
                }
            )
        }
    }

    fun signUpSpecialist(
        email: String,
        fullName: String,
        phone: String,
        password: String,
        licenseNumber: String,
        specialty: String,
        sessionFee: Double,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank() || fullName.isBlank() || password.isBlank() || licenseNumber.isBlank()) {
            _uiState.update { it.copy(error = "الرجاء تعبئة كافة الحقول المطلوبة") }
            onResult(false, "الرجاء تعبئة كافة الحقول المطلوبة")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = userRepository.registerSpecialist(
                email,
                fullName,
                phone,
                password,
                licenseNumber,
                specialty,
                sessionFee
            )
            result.fold(
                onSuccess = { userId ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userId = userId,
                            userRole = "SPECIALIST",
                            fullName = fullName,
                            email = email,
                            error = null
                        )
                    }
                    onResult(true, null)
                },
                onFailure = { err ->
                    val msg = err.message ?: "فشل تسجيل الأخصائي"
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                    onResult(false, msg)
                }
            )
        }
    }

    fun signOut() {
        _uiState.update { AuthUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
