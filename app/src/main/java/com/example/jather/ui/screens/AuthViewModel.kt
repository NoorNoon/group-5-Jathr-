package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jather.data.UserRepository
import com.example.jather.navigation.SessionRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val isSpecialist: Boolean, val hasDemoData: Boolean) : AuthState()
    data class Error(val message: String) : AuthState()
    object ResetEmailSent : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    init {
        UserRepository.init(application)
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(email: String, password: String, expectedIsSpecialist: Boolean) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("يرجى إدخال البريد الإلكتروني وكلمة المرور")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = UserRepository.loginUser(trimmedEmail, password)
            if (result.isSuccess) {
                val user = result.getOrNull()
                val userIsSpec = user?.role == "SPECIALIST"
                if (userIsSpec != expectedIsSpecialist) {
                    _authState.value = AuthState.Error(
                        if (expectedIsSpecialist) "هذا الحساب ليس حساب أخصائي مسجل" else "هذا الحساب حساب أخصائي، يرجى اختيار دور أخصائي للدخول"
                    )
                    return@launch
                }
                SessionRole.isSpecialist = userIsSpec
                SessionRole.hasDemoData = false
                _authState.value = AuthState.Success(userIsSpec, false)
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "فشل تسجيل الدخول. تحقق من البريد الإلكتروني وكلمة المرور."
                )
            }
        }
    }

    fun loginDemo(isSpecialist: Boolean) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = UserRepository.loginDemo(isSpecialist)
            if (result.isSuccess) {
                val user = result.getOrNull()
                val isSpec = user?.role == "SPECIALIST"
                SessionRole.isSpecialist = isSpec
                SessionRole.hasDemoData = true
                _authState.value = AuthState.Success(isSpec, true)
            } else {
                _authState.value = AuthState.Error("حدث خطأ أثناء الدخول التجريبي")
            }
        }
    }

    fun signUpClient(name: String, email: String, phone: String, password: String) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()
        if (trimmedName.isBlank() || trimmedEmail.isBlank() || trimmedPhone.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("يرجى تعبئة جميع الحقول المطلوبة")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("كلمة المرور يجب أن تكون 6 أحرف على الأقل")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = UserRepository.registerClient(trimmedEmail, trimmedName, trimmedPhone, password)
            if (result.isSuccess) {
                SessionRole.isSpecialist = false
                SessionRole.hasDemoData = false
                _authState.value = AuthState.Success(false, false)
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "حدث خطأ أثناء إنشاء الحساب"
                )
            }
        }
    }

    fun signUpSpecialist(
        name: String,
        email: String,
        phone: String,
        password: String,
        licenseNumber: String,
        specialty: String,
        sessionFee: Double,
        experienceYears: Int
    ) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()
        val trimmedLicense = licenseNumber.trim()
        val trimmedSpecialty = specialty.trim()

        if (trimmedName.isBlank() || trimmedEmail.isBlank() || trimmedPhone.isBlank() || password.isBlank() || trimmedLicense.isBlank() || trimmedSpecialty.isBlank()) {
            _authState.value = AuthState.Error("يرجى تعبئة جميع الحقول المطلوبة للاختصاصي")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("كلمة المرور يجب أن تكون 6 أحرف على الأقل")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = UserRepository.registerSpecialist(
                trimmedEmail, trimmedName, trimmedPhone, password, trimmedLicense, trimmedSpecialty, sessionFee, experienceYears
            )
            if (result.isSuccess) {
                SessionRole.isSpecialist = true
                SessionRole.hasDemoData = false
                _authState.value = AuthState.Success(true, false)
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "حدث خطأ أثناء تسجيل الأخصائي"
                )
            }
        }
    }

    fun forgotPassword(email: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            _authState.value = AuthState.Error("يرجى إدخال البريد الإلكتروني")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = UserRepository.resetPassword(trimmedEmail)
            if (result.isSuccess) {
                _authState.value = AuthState.ResetEmailSent
            } else {
                _authState.value = AuthState.Error(result.exceptionOrNull()?.message ?: "تعذر إرسال بريد استعادة كلمة المرور")
            }
        }
    }

    fun logout() {
        UserRepository.logout()
        SessionRole.isSpecialist = false
        SessionRole.hasDemoData = false
        _authState.value = AuthState.Idle
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
