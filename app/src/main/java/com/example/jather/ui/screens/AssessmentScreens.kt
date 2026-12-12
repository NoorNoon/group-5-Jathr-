package com.example.jather.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.jather.data.currentUserId
import com.example.jather.data.local.ClientProfileEntity
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.UserDetailsEntity
import com.example.jather.navigation.Screen
import com.example.jather.ui.theme.JathrPrimary
import com.example.jather.ui.theme.JathrTextMain
import com.example.jather.ui.theme.JathrTextSecondary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Normalizes numeric input strings by converting Arabic-Indic digits (٠-٩) to Western Arabic digits (0-9).
 */
fun normalizeNumericInput(input: String): String {
    return input.trim()
        .replace('٠', '0')
        .replace('١', '1')
        .replace('٢', '2')
        .replace('٣', '3')
        .replace('٤', '4')
        .replace('٥', '5')
        .replace('٦', '6')
        .replace('٧', '7')
        .replace('٨', '8')
        .replace('٩', '9')
        .replace('٫', '.')
        .replace(',', '.')
}

/**
 * Shared state store for multi-step Nutrition Assessment to ensure data persistence across steps.
 */
object AssessmentStateStore {
    var age by mutableStateOf("")
    var gender by mutableStateOf("أنثى")
    var weightInput by mutableStateOf("")
    var heightInput by mutableStateOf("")
    var targetWeight by mutableStateOf("")
    var healthGoal by mutableStateOf("إنقاص الوزن")
    var chronicConditions by mutableStateOf("")
    var allergies by mutableStateOf("")
}

/**
 * ViewModel for managing multi-step Nutrition Assessment data and atomic Room persistence.
 */
class AssessmentViewModel(application: Application) : AndroidViewModel(application) {
    private val database = JathrDatabase.getInstance(application)
    private val userDao = database.userAccountDao()
    private val userId = currentUserId()

    var age: String
        get() = AssessmentStateStore.age
        set(value) { AssessmentStateStore.age = value }

    var gender: String
        get() = AssessmentStateStore.gender
        set(value) { AssessmentStateStore.gender = value }

    var weightInput: String
        get() = AssessmentStateStore.weightInput
        set(value) { AssessmentStateStore.weightInput = value }

    var heightInput: String
        get() = AssessmentStateStore.heightInput
        set(value) { AssessmentStateStore.heightInput = value }

    var targetWeight: String
        get() = AssessmentStateStore.targetWeight
        set(value) { AssessmentStateStore.targetWeight = value }

    var healthGoal: String
        get() = AssessmentStateStore.healthGoal
        set(value) { AssessmentStateStore.healthGoal = value }

    var chronicConditions: String
        get() = AssessmentStateStore.chronicConditions
        set(value) { AssessmentStateStore.chronicConditions = value }

    var allergies: String
        get() = AssessmentStateStore.allergies
        set(value) { AssessmentStateStore.allergies = value }

    var errorMessage by mutableStateOf<String?>(null)

    private val _saveState = MutableStateFlow(false)
    val saveState: StateFlow<Boolean> = _saveState.asStateFlow()

    /**
     * Atomically saves assessment data into client_profile and updates user_details preserving phone number.
     */
    fun saveAssessment(onCompleted: () -> Unit) {
        viewModelScope.launch {
            val ageInt = normalizeNumericInput(age).toIntOrNull() ?: 0
            val heightDbl = normalizeNumericInput(heightInput).toDoubleOrNull() ?: 0.0
            val initWeightDbl = normalizeNumericInput(weightInput).toDoubleOrNull() ?: 0.0

            if (ageInt <= 0 || ageInt > 120) {
                errorMessage = "يرجى إدخال عمر صحيح بين 1 و 120 سنة (العمر المدخل: $age)"
                return@launch
            }
            if (heightDbl <= 0.0) {
                errorMessage = "يرجى إدخال طول صحيح أكبر من صفر"
                return@launch
            }
            if (initWeightDbl <= 0.0) {
                errorMessage = "يرجى إدخال وزن حالي صحيح أكبر من صفر"
                return@launch
            }

            val targetWeightDbl = normalizeNumericInput(targetWeight).toDoubleOrNull() ?: initWeightDbl

            val clientProfile = ClientProfileEntity(
                userId = userId,
                ageYears = ageInt,
                gender = gender,
                heightCm = heightDbl,
                initialWeightKg = initWeightDbl,
                targetWeightKg = targetWeightDbl,
                healthGoal = healthGoal,
                conditionsText = chronicConditions,
                allergies = allergies
            )

            // Preserve existing user details (such as phone number) while updating assessment profile
            val existingDetails = userDao.getLegacyDetails(userId) ?: UserDetailsEntity(uid = userId)
            val updatedDetails = existingDetails.copy(
                gender = gender,
                heightCm = heightInput,
                weightKg = weightInput,
                goal = healthGoal,
                chronicConditions = chronicConditions,
                allergies = allergies
            )

            try {
                userDao.saveAssessmentAtomic(clientProfile, updatedDetails)
                _saveState.value = true
                errorMessage = null
                onCompleted()
            } catch (e: Exception) {
                errorMessage = "حدث خطأ أثناء حفظ التقييم: ${e.localizedMessage}"
            }
        }
    }
}

@Composable
fun AssessmentStep1Screen(navController: NavController, viewModel: AssessmentViewModel = viewModel()) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("التقييم الغذائي - الخطوة 1 (القياسات الأساسية)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = JathrTextMain)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = viewModel.age,
                onValueChange = { viewModel.age = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("العمر (سنة)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.gender,
                onValueChange = { viewModel.gender = it },
                label = { Text("الجنس (ذكر / أنثى)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.weightInput,
                onValueChange = { viewModel.weightInput = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = { Text("الوزن الحالي (كجم)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.heightInput,
                onValueChange = { viewModel.heightInput = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = { Text("الطول (سم)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            if (viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = viewModel.errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    val a = normalizeNumericInput(viewModel.age).toIntOrNull() ?: 0
                    val h = normalizeNumericInput(viewModel.heightInput).toDoubleOrNull() ?: 0.0
                    val w = normalizeNumericInput(viewModel.weightInput).toDoubleOrNull() ?: 0.0
                    if (a <= 0 || a > 120 || h <= 0.0 || w <= 0.0) {
                        viewModel.errorMessage = "يرجى إدخال قيم صحيحة للعمر (بين 1 و 120)، الطول، والوزن أكبر من صفر"
                    } else {
                        viewModel.errorMessage = null
                        navController.navigate(Screen.AssessmentStep2.route)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = JathrPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("التالي", fontSize = 16.sp, color = Color.White)
            }
        }
    }
}

@Composable
fun AssessmentStep2Screen(navController: NavController, viewModel: AssessmentViewModel = viewModel()) {
    val goals = listOf("إنقاص الوزن", "بناء العضلات", "الحفاظ على الوزن الصحي", "تحسين اللياقة العامة")

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("التقييم الغذائي - الخطوة 2 (الهدف الصحي)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = JathrTextMain)
            Spacer(modifier = Modifier.height(24.dp))

            Text("اختر هدفك الرئيسي:", color = JathrTextSecondary)
            Spacer(modifier = Modifier.height(16.dp))

            goals.forEach { goal ->
                val selected = viewModel.healthGoal == goal
                if (selected) {
                    Button(
                        onClick = { viewModel.healthGoal = goal },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = JathrPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(goal)
                    }
                } else {
                    OutlinedButton(
                        onClick = { viewModel.healthGoal = goal },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(goal, color = JathrPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = viewModel.targetWeight,
                onValueChange = { viewModel.targetWeight = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = { Text("الوزن المستهدف (كجم)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1.0f).height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("السابق", color = JathrPrimary)
                }
                Button(
                    onClick = { navController.navigate(Screen.AssessmentStep3.route) },
                    modifier = Modifier.weight(1.0f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JathrPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("التالي", fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun AssessmentStep3Screen(navController: NavController, viewModel: AssessmentViewModel = viewModel()) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("التقييم الغذائي - الخطوة 3 (الحالات الصحية والحساسية)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = JathrTextMain)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = viewModel.chronicConditions,
                onValueChange = { viewModel.chronicConditions = it },
                label = { Text("الأمراض المزمنة أو الإصابات (إن وجدت)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.allergies,
                onValueChange = { viewModel.allergies = it },
                label = { Text("حساسية الطعام (إن وجدت)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = viewModel.errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1.0f).height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("السابق", color = JathrPrimary)
                }
                Button(
                    onClick = {
                        viewModel.saveAssessment {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Start.route) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.weight(1.0f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JathrPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إتمام الحفظ والانتقال", fontSize = 15.sp, color = Color.White)
                }
            }
        }
    }
}
