package com.example.jather.ui.screens

import com.example.jather.navigation.SessionRole
import com.example.jather.data.UserRepository
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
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
import androidx.compose.ui.platform.LocalContext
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
 * Safely unwraps Context wrappers to find the underlying ComponentActivity.
 */
tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Normalizes numeric input strings by converting Arabic-Indic digits (٠-٩) to Western Arabic digits (0-9),
 * and Arabic decimal separator (٫) or comma (,) to dot (.).
 */
fun normalizeNumericInput(input: String): String {
    return input.trim()
        .replace('٫', '.')
        .replace(',', '.')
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
}

/**
 * ViewModel for managing multi-step Nutrition Assessment data and atomic Room persistence,
 * scoped at the Activity level to persist values across all assessment navigation steps.
 */
class AssessmentViewModel(application: Application) : AndroidViewModel(application) {
    private val database = JathrDatabase.getInstance(application)
    private val userDao = database.userAccountDao()
    private val userId = currentUserId()

    var age by mutableStateOf("")
    var gender by mutableStateOf("أنثى")
    var weightInput by mutableStateOf("")
    var heightInput by mutableStateOf("")
    var targetWeight by mutableStateOf("")
    var healthGoal by mutableStateOf("إنقاص الوزن")
    var chronicConditions by mutableStateOf("")
    var allergies by mutableStateOf("")

    var ageError by mutableStateOf<String?>(null)
    var weightError by mutableStateOf<String?>(null)
    var heightError by mutableStateOf<String?>(null)
    var generalError by mutableStateOf<String?>(null)

    private val _saveState = MutableStateFlow(false)
    val saveState: StateFlow<Boolean> = _saveState.asStateFlow()

    /**
     * Validates Step 1 numeric inputs (Age 1-120, Weight > 0, Height > 0) with Arabic digit normalization.
     */
    fun validateStep1(): Boolean {
        val normAge = normalizeNumericInput(age)
        val normWeight = normalizeNumericInput(weightInput)
        val normHeight = normalizeNumericInput(heightInput)

        val ageInt = normAge.toIntOrNull()
        val weightDbl = normWeight.toDoubleOrNull()
        val heightDbl = normHeight.toDoubleOrNull()

        var isValid = true

        if (ageInt == null || ageInt !in 1..120) {
            ageError = "العمر يجب أن يكون بين 1 و 120 سنة"
            isValid = false
        } else {
            ageError = null
        }

        if (weightDbl == null || weightDbl <= 0.0) {
            weightError = "الوزن يجب أن يكون رقماً صحيحاً أو عشرياً أكبر من صفر (مثال: 70.5 أو ٧٠٫٥)"
            isValid = false
        } else {
            weightError = null
        }

        if (heightDbl == null || heightDbl <= 0.0) {
            heightError = "الطول يجب أن يكون رقماً صحيحاً أو عشرياً أكبر من صفر (مثال: 165)"
            isValid = false
        } else {
            heightError = null
        }

        return isValid
    }

    /**
     * Atomically saves assessment data into client_profile and updates user_details preserving phone number.
     */
    fun saveAssessment(onCompleted: () -> Unit) {
        viewModelScope.launch {
            if (!validateStep1()) {
                generalError = "يرجى تصحيح الأخطاء في القياسات الأساسية قبل الحفظ"
                return@launch
            }

            val ageInt = normalizeNumericInput(age).toIntOrNull() ?: 25
            val heightDbl = normalizeNumericInput(heightInput).toDoubleOrNull() ?: 165.0
            val initWeightDbl = normalizeNumericInput(weightInput).toDoubleOrNull() ?: 70.0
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
                if (userDao.getUserById(userId) == null && userId == "demo_client_uid") {
                    UserRepository.loginDemo(isSpecialist = false).getOrThrow()
                    SessionRole.isSpecialist = false
                    SessionRole.hasDemoData = true
                }
                userDao.saveAssessmentAtomic(clientProfile, updatedDetails)
                _saveState.value = true
                generalError = null
                onCompleted()
            } catch (e: Exception) {
                generalError = "حدث خطأ أثناء حفظ التقييم: ${e.localizedMessage}"
            }
        }
    }
}

@Composable
fun AssessmentStep1Screen(navController: NavController) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val viewModel: AssessmentViewModel = if (activity != null) {
        viewModel(viewModelStoreOwner = activity)
    } else {
        viewModel()
    }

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
                onValueChange = {
                    viewModel.age = it
                    viewModel.ageError = null
                },
                label = { Text("العمر (سنة)") },
                isError = viewModel.ageError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            if (viewModel.ageError != null) {
                Text(text = viewModel.ageError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
            }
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
                onValueChange = {
                    viewModel.weightInput = it
                    viewModel.weightError = null
                },
                label = { Text("الوزن الحالي (كجم - مثل: 70.5 أو ٧٠٫٥)") },
                isError = viewModel.weightError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            if (viewModel.weightError != null) {
                Text(text = viewModel.weightError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.heightInput,
                onValueChange = {
                    viewModel.heightInput = it
                    viewModel.heightError = null
                },
                label = { Text("الطول (سم - مثل: 165 أو ١٦٥)") },
                isError = viewModel.heightError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            if (viewModel.heightError != null) {
                Text(text = viewModel.heightError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
            }

            if (viewModel.generalError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = viewModel.generalError!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    if (viewModel.validateStep1()) {
                        viewModel.generalError = null
                        navController.navigate(Screen.AssessmentStep2.route)
                    } else {
                        viewModel.generalError = "يرجى تصحيح الأخطاء قبل الانتقال للخطوة التالية"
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
fun AssessmentStep2Screen(navController: NavController) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val viewModel: AssessmentViewModel = if (activity != null) {
        viewModel(viewModelStoreOwner = activity)
    } else {
        viewModel()
    }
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
                label = { Text("الوزن المستهدف (كجم)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
fun AssessmentStep3Screen(navController: NavController) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val viewModel: AssessmentViewModel = if (activity != null) {
        viewModel(viewModelStoreOwner = activity)
    } else {
        viewModel()
    }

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
                label = { Text("الأمراض المزمنة أو الإصابات (إن وجدت - عربي أو إنجليزي)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.allergies,
                onValueChange = { viewModel.allergies = it },
                label = { Text("حساسية الطعام (إن وجدت - عربي أو إنجليزي)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (viewModel.generalError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = viewModel.generalError!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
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
