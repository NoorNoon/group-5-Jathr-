package com.example.jather.ui.screens

import androidx.compose.runtime.snapshots.Snapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssessmentInputTest {
    @Test
    fun measurementFieldsAreReadableAsComposeState() {
        val reads = mutableSetOf<Any>()

        Snapshot.observe(readObserver = { reads.add(it) }, writeObserver = null) {
            AssessmentStateStore.heightInput
            AssessmentStateStore.weightInput
        }

        assertTrue("Both measurement fields must signal Compose when they change", reads.size >= 2)
    }

    @Test
    fun decimalMeasurementsAcceptArabicAndLatinInput() {
        assertEquals(65.5, normalizeNumericInput(" ٦٥٫٥ ").toDoubleOrNull())
        assertEquals(162.5, normalizeNumericInput("162,5").toDoubleOrNull())
        assertEquals(162.5, normalizeNumericInput("162.5").toDoubleOrNull())
        assertEquals(28, normalizeNumericInput("٢٨").toIntOrNull())
    }
}
