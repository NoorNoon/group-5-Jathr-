package com.example.jather.data

import com.example.jather.ui.screens.AuthState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthViewModelTest {

    @Test
    fun authState_initialStateIsIdle() {
        val state: AuthState = AuthState.Idle
        assertTrue(state is AuthState.Idle)
    }

    @Test
    fun authState_successContainsRoleAndDemoFlag() {
        val state = AuthState.Success(isSpecialist = true, hasDemoData = true)
        assertTrue(state.isSpecialist)
        assertTrue(state.hasDemoData)
    }

    @Test
    fun authState_errorContainsMessage() {
        val state = AuthState.Error("كلمة المرور غير صحيحة")
        assertEquals("كلمة المرور غير صحيحة", state.message)
    }

    @Test
    fun validation_invalidEmailOrPassword() {
        val email = ""
        val password = "123"
        val emailValid = email.isNotBlank()
        val passwordValid = password.length >= 6
        val isValid = emailValid && passwordValid
        assertEquals(false, isValid)
    }
}
