package com.example.jather.ui.screens

import com.example.jather.data.local.UserDetailsEntity
import com.example.jather.data.local.UserProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EditProfileViewModelTest {

    private val client = EditProfileUiState(isSpecialist = false, fullName = "سارة", phone = "0512345678")

    @Test
    fun validClientIsAccepted() {
        assertNull(validateProfile(client.copy(email = "a@b.com", heightCm = "162", weightKg = "70.2")))
    }

    @Test
    fun emptyNameIsRejected() {
        assertEquals(EditProfileError.NAME_REQUIRED, validateProfile(client.copy(fullName = " ")))
    }

    @Test
    fun badPhoneIsRejected() {
        assertEquals(EditProfileError.PHONE_INVALID, validateProfile(client.copy(phone = "12ab")))
    }

    @Test
    fun emptyPhoneIsAllowed() {
        assertNull(validateProfile(client.copy(phone = "")))
    }

    @Test
    fun badEmailIsRejected() {
        assertEquals(EditProfileError.EMAIL_INVALID, validateProfile(client.copy(email = "not-an-email")))
    }

    @Test
    fun heightOutsideRangeIsRejected() {
        assertEquals(EditProfileError.HEIGHT_INVALID, validateProfile(client.copy(heightCm = "20")))
        assertEquals(EditProfileError.HEIGHT_INVALID, validateProfile(client.copy(heightCm = "abc")))
    }

    @Test
    fun weightOutsideRangeIsRejected() {
        assertEquals(EditProfileError.WEIGHT_INVALID, validateProfile(client.copy(weightKg = "5")))
    }

    @Test
    fun specialistIsNotCheckedForHeightAndWeight() {
        assertNull(validateProfile(client.copy(isSpecialist = true, heightCm = "abc")))
    }

    @Test
    fun formIsBuiltFromProfileAndDetails() {
        val profile = UserProfileEntity("u1", "s@x.com", "سارة", false)
        val details = UserDetailsEntity(uid = "u1", phone = "0511111111", goal = "إنقاص الوزن")
        val form = buildEditProfileForm(false, profile, details)
        assertEquals("سارة", form.fullName)
        assertEquals("s@x.com", form.email)
        assertEquals("0511111111", form.phone)
        assertEquals("إنقاص الوزن", form.goal)
    }

    @Test
    fun emptyDatabaseGivesEmptyForm() {
        assertEquals(EditProfileUiState(isSpecialist = true), buildEditProfileForm(true, null, null))
    }
}
