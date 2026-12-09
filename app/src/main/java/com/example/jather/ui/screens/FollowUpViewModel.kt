package com.example.jather.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.jather.data.currentUserId
import com.example.jather.data.local.JathrDatabase
import androidx.lifecycle.viewModelScope
import com.example.jather.data.FollowUpRepository
import com.example.jather.data.local.FollowUpEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import android.database.sqlite.SQLiteConstraintException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FollowUpViewModel(
    application: Application
) : AndroidViewModel(application) {

    // 1. State Management
    private val database = JathrDatabase.getInstance(application)

    private val repository = FollowUpRepository(
        database.followUpDao(),
        database.userDetailsDao()
    )

    private val clientId = currentUserId()
    private val _uiState = MutableStateFlow(FollowUpUiState())
    val uiState: StateFlow<FollowUpUiState> = _uiState.asStateFlow()

    init {
        loadFollowUpData()
    }


    // 2. Dynamic Week Date

    private fun getCurrentWeek(): Pair<String, String> {

        val start = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.SUNDAY
            add(Calendar.DAY_OF_MONTH, -(get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val end = (start.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 6)
        }

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        val displayFormat = SimpleDateFormat(
            "d MMMM yyyy",
            Locale.forLanguageTag("ar-SA")
        )

        val weekStartDate = dateFormat.format(start.time)

        val weekLabel =
            "${displayFormat.format(start.time)} - " +
                    displayFormat.format(end.time)

        return Pair(weekStartDate, weekLabel)
    }


    // 3. Load Follow-Up Data

    private fun loadFollowUpData() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    submissionError = null
                )
            }

            try {

                val (weekStartDate, weekLabel) =
                    getCurrentWeek()

                val profileWeight =
                    repository.getProfileWeight(clientId)

                val alreadySubmitted =
                    repository.hasFollowUpForWeek(
                        clientId,
                        weekStartDate
                    )

                _uiState.update {
                    it.copy(
                        weekStartDate = weekStartDate,
                        weekLabel = weekLabel,
                        isAlreadySubmitted = alreadySubmitted
                    )
                }

                repository.observeFollowUps(clientId)
                    .collect { followUps ->

                        val latest = followUps.firstOrNull()
                        val previous = followUps.getOrNull(1)

                        val thisWeek = followUps.firstOrNull {
                            it.weekStartDate == weekStartDate
                        }

                        _uiState.update {
                            it.copy(
                                previousWeight = if (latest != null) {
                                    previous?.weightKg ?: profileWeight
                                } else {
                                    null
                                },
                                currentWeight =
                                    latest?.weightKg ?: profileWeight,
                                isAlreadySubmitted = thisWeek != null,
                                reviewStatus = thisWeek?.reviewStatus,
                                isLoading = false
                            )
                        }
                    }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        submissionError =
                            "تعذر تحميل بيانات المتابعة"
                    )
                }
            }
        }
    }


    // 4. Handle User Inputs

    fun onWeightChange(value: String) {
        _uiState.update {
            it.copy(
                weight = value,
                error = null,
                submissionError = null
            )
        }
    }

    fun onAdherenceChange(value: String) {
        _uiState.update {
            it.copy(adherence = value)
        }
    }

    fun onWaterChange(value: String) {
        _uiState.update {
            it.copy(water = value)
        }
    }

    fun onEnergyChange(value: String) {
        _uiState.update {
            it.copy(energy = value)
        }
    }

    fun onDifficultyChange(value: String) {
        _uiState.update {
            it.copy(difficulty = value)
        }
    }

    fun onNotesChange(value: String) {
        _uiState.update {
            it.copy(notes = value)
        }
    }

    fun onRequestPlanChange(value: Boolean) {
        _uiState.update {
            it.copy(requestPlanChange = value)
        }
    }


    // 5. Input Validation

    private fun parseWeight(input: String): Double? {

        val normalized = input.trim().map { character ->

            when (character) {

                in '٠'..'٩' ->
                    ('0'.code + (character - '٠')).toChar()

                in '۰'..'۹' ->
                    ('0'.code + (character - '۰')).toChar()

                '٫', ',' -> '.'

                else -> character
            }

        }.joinToString("")

        return normalized.toDoubleOrNull()
    }

    private fun validateWeight(): Boolean {

        val weight = parseWeight(_uiState.value.weight)

        if (weight == null ||
            !weight.isFinite() ||
            weight <= 0.0 ||
            weight > 500.0
        ) {

            _uiState.update {
                it.copy(
                    error = "أدخل وزنًا صحيحًا بالكيلوجرام"
                )
            }

            return false
        }

        _uiState.update {
            it.copy(error = null)
        }

        return true
    }


    // 6. Step Navigation and Review Dialog

    fun nextStep() {

        val state = _uiState.value

        if (state.isLoading ||
            state.isSubmitting ||
            state.isAlreadySubmitted ||
            state.weekStartDate.isBlank()
        ) return

        if (state.step == 0 && !validateWeight()) {
            return
        }

        if (state.step < 2) {

            _uiState.update {
                it.copy(step = it.step + 1)
            }

        } else {

            if (!validateWeight()) return

            _uiState.update {
                it.copy(showReview = true)
            }
        }
    }

    fun previousStep() {

        if (_uiState.value.isSubmitting) return

        _uiState.update {
            it.copy(
                step = (it.step - 1).coerceAtLeast(0),
                error = null
            )
        }
    }

    fun dismissReview() {

        if (_uiState.value.isSubmitting) return

        _uiState.update {
            it.copy(showReview = false)
        }
    }


    // 7. Save Weekly Follow-Up

    fun submitFollowUp() {

        val state = _uiState.value

        if (state.isLoading ||
            state.isSubmitting ||
            state.isAlreadySubmitted ||
            state.weekStartDate.isBlank() ||
            !state.showReview
        ) return

        if (!validateWeight()) return

        val weight = parseWeight(state.weight) ?: return

        _uiState.update {
            it.copy(
                isSubmitting = true,
                submissionError = null
            )
        }

        viewModelScope.launch {

            try {

                val alreadyExists =
                    repository.hasFollowUpForWeek(
                        clientId,
                        state.weekStartDate
                    )

                if (alreadyExists) {

                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isAlreadySubmitted = true,
                            showReview = false,
                            submissionError =
                                "تم إرسال متابعة هذا الأسبوع مسبقًا"
                        )
                    }

                    return@launch
                }

                val followUp = FollowUpEntity(
                    clientId = clientId,
                    weekStartDate = state.weekStartDate,
                    weightKg = weight,
                    adherenceLevel = state.adherence,
                    waterIntakeBand = state.water,
                    energyLevel = state.energy,
                    difficulty = state.difficulty,
                    clientNotes = state.notes,
                    requestPlanChange = state.requestPlanChange
                )

                repository.saveFollowUp(followUp)

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isSuccess = true,
                        isAlreadySubmitted = true,
                        showReview = false,
                        reviewStatus = "NEW",
                        currentWeight = weight,
                        submissionError = null
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: SQLiteConstraintException) {

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showReview = false,
                        submissionError =
                            "تعذر الحفظ، قد تكون متابعة الأسبوع موجودة مسبقًا"
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submissionError =
                            "تعذر حفظ المتابعة، حاول مرة أخرى"
                    )
                }
            }
        }
    }

    fun clearSuccess() {

        _uiState.update {
            it.copy(isSuccess = false)
        }
    }
}
