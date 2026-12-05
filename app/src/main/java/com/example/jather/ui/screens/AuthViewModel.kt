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

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("يرجى إدخال البريد الإلكتروني وكلمة المرور")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("كلمة المرور يجب أن تكون 6 أحرف على الأقل")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = UserRepository.loginUser(trimmedEmail, password)
            if (result.isSuccess) {
                val user = result.getOrNull()
                val isSpec = user?.isSpecialist ?: false
                SessionRole.isSpecialist = isSpec
                SessionRole.hasDemoData = false
                _authState.value = AuthState.Success(isSpec, false)
            } else {
                _authState.value = AuthState.Error(
                    when {
                        result.exceptionOrNull()?.message?.contains("no user record", true) == true -> "البريد الإلكتروني غير مسجل"
                        result.exceptionOrNull()?.message?.contains("password", true) == true -> "كلمة المرور غير صحيحة"
                        else -> "فشل تسجيل الدخول. تحقق من البريد الإلكتروني وكلمة المرور."
                    }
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
                val isSpec = user?.isSpecialist ?: isSpecialist
                SessionRole.isSpecialist = isSpec
                SessionRole.hasDemoData = true
                _authState.value = AuthState.Success(isSpec, true)
            } else {
                _authState.value = AuthState.Error("حدث خطأ أثناء الدخول التجريبي")
            }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        if (trimmedName.isBlank() || trimmedEmail.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("يرجى تعبئة جميع الحقول المطلوبة")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("كلمة المرور يجب أن تكون 6 أحرف على الأقل")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = UserRepository.registerUser(trimmedEmail, trimmedName, password)
            if (result.isSuccess) {
                val user = result.getOrNull()
                val isSpec = user?.isSpecialist ?: false
                SessionRole.isSpecialist = isSpec
                SessionRole.hasDemoData = false
                _authState.value = AuthState.Success(isSpec, false)
            } else {
                _authState.value = AuthState.Error(
                    when {
                        result.exceptionOrNull()?.message?.contains("email-already-in-use", true) == true -> "البريد الإلكتروني مستخدم بالفعل"
                        else -> result.exceptionOrNull()?.message ?: "حدث خطأ أثناء إنشاء الحساب"
                    }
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
