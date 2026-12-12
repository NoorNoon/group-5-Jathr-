package com.example.jather.ui.screens

import com.example.jather.data.local.UserDetailsEntity
import com.example.jather.data.local.UserProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountViewModelTest {

    private val today = Triple(2026, 12, 8)
    private val profile = UserProfileEntity("u1", "s@x.com", "سارة", false)

    @Test
    fun ageBeforeBirthdayThisYear() {
        assertEquals(27, ageFromBirthDate("1998/12/09", 2026, 12, 8))
    }

    @Test
    fun ageOnBirthday() {
        assertEquals(29, ageFromBirthDate("1997/12/08", 2026, 12, 8))
    }

    @Test
    fun wrongDateTextGivesNoAge() {
        assertNull(ageFromBirthDate("abc", 2026, 12, 8))
        assertNull(ageFromBirthDate("2040/01/01", 2026, 12, 8))
    }

    @Test
    fun profileFillsNameAndEmail() {
        val ui = applyProfile(AccountUiState(), profile, nameEdited = false)
        assertEquals("سارة", ui.fullName)
        assertEquals("s@x.com", ui.email)
    }

    @Test
    fun typedNameIsKeptWhileTheUserIsEditing() {
        val ui = applyProfile(AccountUiState(fullName = "نورة"), profile, nameEdited = true)
        assertEquals("نورة", ui.fullName)
        assertEquals("s@x.com", ui.email)
    }

    @Test
    fun detailsFillTheCard() {
        val details = UserDetailsEntity(
            uid = "u1", phone = "0512345678", birthDate = "1997/04/12",
            heightCm = "162", weightKg = "70", goal = "إنقاص الوزن"
        )
        val ui = applyDetails(AccountUiState(), details, phoneEdited = false, today = today)
        assertEquals("0512345678", ui.phone)
        assertEquals("29 سنة", ui.age)
        assertEquals("162 سم / 70 كجم", ui.heightWeight)
        assertEquals("إنقاص الوزن", ui.goal)
    }

    @Test
    fun typedPhoneIsKeptWhileTheUserIsEditing() {
        val details = UserDetailsEntity(uid = "u1", phone = "0512345678")
        val ui = applyDetails(AccountUiState(phone = "0599999999"), details, phoneEdited = true, today = today)
        assertEquals("0599999999", ui.phone)
    }

    @Test
    fun noDetailsGivesEmptyCard() {
        val ui = applyDetails(AccountUiState(isSpecialist = true), null, phoneEdited = false, today = today)
        assertEquals(AccountUiState(isSpecialist = true), ui)
    }

    @Test
    fun countsGoIntoTheCardAndNullKeepsTheOldValue() {
        val first = applyCounts(AccountUiState(), medicalFiles = 3, unreadNotifications = 2)
        assertEquals(3, first.medicalFilesCount)
        assertEquals(2, first.newNotificationsCount)
        val second = applyCounts(first, medicalFiles = null, unreadNotifications = 0)
        assertEquals(3, second.medicalFilesCount)
        assertEquals(0, second.newNotificationsCount)
    }
}
