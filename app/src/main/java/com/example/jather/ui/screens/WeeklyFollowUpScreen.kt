package com.example.jather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.navigation.NavController
import com.example.jather.ui.components.JathrScaffold
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.clip
import com.example.jather.ui.theme.*
import com.example.jather.navigation.Screen
import androidx.lifecycle.viewmodel.compose.viewModel


// 1. Screen Colors

private val Purple = Color(0xFF6B4E8C)
private val DarkPurple = Color(0xFF3B2A50)
private val Lavender = Color(0xFFEDE5F4)
private val Background = Color(0xFFF7F3FA)
private val Secondary = Color(0xFF7A7085)


// 2. Navigation

@Composable
fun WeeklyFollowUpScreen(navController: NavController) {

    val followUpViewModel: FollowUpViewModel = viewModel()

    ClientFollowUpScreen(
        followUpViewModel = followUpViewModel,
        onBack = { navController.popBackStack() },
        onSubmitFollowUp = { navController.popBackStack() }
    )
}

// 3. Main Screen and State Management

@Composable
fun ClientFollowUpScreen(
    modifier: Modifier = Modifier,
    followUpViewModel: FollowUpViewModel,
    onBack: () -> Unit = {},
    onSubmitFollowUp: () -> Unit = {}
) {
    val state by followUpViewModel.uiState.collectAsState()
    val step = state.step
    val weight = state.weight
    val adherence = state.adherence
    val water = state.water
    val energy = state.energy
    val difficulty = state.difficulty
    val notes = state.notes
    val requestPlanChange = state.requestPlanChange
    val error = state.error
    val showReview = state.showReview
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            followUpViewModel.clearSuccess()
            onSubmitFollowUp()
        }
    }

    // 4. Screen Header

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                TextButton(onClick = onBack) {
                    Text(
                        "→",
                        color = DarkPurple,
                        fontSize = 24.sp
                    )
                }

                Text(
                    text = "المتابعة الأسبوعية",
                    color = DarkPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }


            // 5. Week Date and Step Indicator

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = state.weekLabel.ifBlank { "جاري تحميل تاريخ الأسبوع..." },
                    color = Secondary,
                    fontSize = 13.sp
                )

                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Purple,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (state.isAlreadySubmitted) {
                    SectionCard("متابعة هذا الأسبوع") {
                        Text(
                            text = "تم تسجيل متابعة هذا الأسبوع مسبقًا.",
                            color = Purple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                state.submissionError?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("القياسات", "الالتزام", "الملاحظات")
                        .forEachIndexed { index, title ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = if (step == index) Purple else Lavender,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    title,
                                    modifier = Modifier.padding(12.dp),
                                    color = if (step == index)
                                        Color.White else DarkPurple,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                }

                when (step) {

                    // 6. Step 0 - Measurements

                    0 -> {
                        SectionCard("ملخص التقدم") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricCard(
                                    "الوزن السابق",
                                    state.previousWeight?.let { "$it كجم" } ?: "—",
                                    Modifier.weight(1f)
                                )

                                MetricCard(
                                    "الوزن الحالي",
                                    state.currentWeight?.let { "$it كجم" } ?: "—",
                                    Modifier.weight(1f)
                                )
                            }
                            Text(
                                "تعرض هذه البطاقة آخر القياسات المسجلة.",
                                color = Secondary,
                                fontSize = 11.sp
                            )
                        }

                        SectionCard("تحديث القياسات") {
                            OutlinedTextField(
                                value = weight,
                                onValueChange = followUpViewModel::onWeightChange,
                                enabled = !state.isAlreadySubmitted,
                                label = { Text("وزنك الحالي (كجم)") },
                                placeholder = { Text("مثال: 70.2") },
                                singleLine = true,
                                isError = error != null,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (error != null) {
                                Text(
                                    error!!,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }


                    // 7. Step 1 - Adherence

                    1 -> {
                        SectionCard("مدى الالتزام بالخطة") {
                            ChoiceGroup(
                                listOf("ممتاز", "جيد", "متوسط", "ضعيف"),
                                adherence,
                                followUpViewModel::onAdherenceChange
                            )
                        }

                        SectionCard("شرب الماء يوميًا") {
                            ChoiceGroup(
                                listOf("أقل من ٤", "٤–٦", "٧–٩", "أكثر من ٩"),
                                water,
                                followUpViewModel::onWaterChange
                            )
                        }

                        SectionCard("كيف كان مستوى طاقتك؟") {
                            ChoiceGroup(
                                listOf("مرتفعة", "طبيعية", "منخفضة"),
                                energy,
                                followUpViewModel::onEnergyChange
                            )
                        }
                    }




                    // 8. Step 2 - Notes

                    2 -> {
                        SectionCard("الصعوبات التي واجهتك") {
                            OutlinedTextField(
                                value = difficulty,
                                onValueChange = followUpViewModel::onDifficultyChange,
                                placeholder = {
                                    Text("مثل ضيق الوقت أو صعوبة تحضير الوجبات")
                                },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        SectionCard("رسالة إلى الأخصائي") {
                            OutlinedTextField(
                                value = notes,
                                onValueChange = followUpViewModel::onNotesChange,
                                placeholder = {
                                    Text("اكتب أسئلتك أو ملاحظاتك...")
                                },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = requestPlanChange,
                                    onCheckedChange = followUpViewModel::onRequestPlanChange
                                )
                                Text("أحتاج مراجعة أو تعديل خطتي الغذائية")
                            }
                        }

                        SectionCard("حالة المتابعة") {
                            Text(
                                text = when {
                                    state.isSubmitting -> "جاري الحفظ..."
                                    state.reviewStatus == "REPLIED" -> "تمت مراجعة الأخصائي"
                                    state.isAlreadySubmitted -> "تم حفظ المتابعة"
                                    else -> "جاهزة للمراجعة"
                                },
                                color = Purple,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = when {
                                    state.reviewStatus == "REPLIED" ->
                                        "تمت مراجعة بيانات المتابعة."

                                    state.isAlreadySubmitted ->
                                        "تم تسجيل متابعة هذا الأسبوع مسبقًا."

                                    else ->
                                        "راجعي بياناتك قبل تأكيد المتابعة."
                                },
                                color = Secondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }


            // 9. Navigation Buttons and Validation

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (step > 0) {
                            followUpViewModel.previousStep()
                        } else {
                            onBack()
                        }
                    },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("السابق")
                }

                Button(
                    onClick = {
                        followUpViewModel.nextStep()
                    },
                    enabled = !state.isLoading &&
                            !state.isSubmitting &&
                            !state.isAlreadySubmitted &&
                            state.submissionError == null,
                    modifier = Modifier.weight(2f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple
                    )
                ) {
                    Text(
                        if (step == 2)
                            "مراجعة المتابعة"
                        else
                            "التالي"
                    )
                }
            }


        }


        // 10. Review and Submission
// 10. Review and Submission

        if (showReview) {
            AlertDialog(
                onDismissRequest = {
                    followUpViewModel.dismissReview()
                },
                title = {
                    Text("مراجعة بيانات المتابعة")
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("الوزن: $weight كجم")
                        Text("الالتزام: $adherence")
                        Text("الماء: $water")
                        Text("الطاقة: $energy")
                        Text("الصعوبات: ${difficulty.ifBlank { "لا يوجد" }}")
                        Text("الملاحظات: ${notes.ifBlank { "لا يوجد" }}")
                        Text(
                            "طلب تعديل الخطة: " +
                                    if (requestPlanChange) "نعم" else "لا"
                        )

                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                color = Purple,
                                modifier = Modifier.size(24.dp)
                            )
                            Text("جاري حفظ المتابعة...")
                        }

                        state.submissionError?.let { message ->
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            followUpViewModel.submitFollowUp()
                        },
                        enabled = !state.isSubmitting
                    ) {
                        Text("تأكيد")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            followUpViewModel.dismissReview()
                        },
                        enabled = !state.isSubmitting
                    ) {
                        Text("تعديل")
                    }
                }
            )
        }
    }
}


// 11. Reusable Component - SectionCard

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple,
                    fontSize = 16.sp
                )
                content()
            }
        )
    }
}


// 12. Reusable Component - MetricCard

@Composable
private fun MetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Lavender,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = Secondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                color = DarkPurple,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// 13. Reusable Component - ChoiceGroup

@Composable
private fun ChoiceGroup(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    options.chunked(2).forEach { rowOptions ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowOptions.forEach { option ->
                val active = option == selected
                OutlinedButton(
                    onClick = { onSelect(option) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (active) Lavender else Color.White,
                        contentColor = DarkPurple
                    )
                ) {
                    Text(
                        option,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
