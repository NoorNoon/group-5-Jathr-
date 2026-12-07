
package com.example.jather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.jather.R
import com.example.jather.data.model.WeekDay
import com.example.jather.navigation.Screen
import com.example.jather.ui.components.JathrBottomBar
import com.example.jather.ui.components.plans.PlanDayTabs
import com.example.jather.ui.components.plans.PlanMealCard
import com.example.jather.ui.components.plans.PlanNotesBox
import com.example.jather.ui.components.plans.PlanTotalCalories
import com.example.jather.ui.theme.JathrLavender
import com.example.jather.ui.theme.JathrBorder
import com.example.jather.ui.theme.JathrPrimary
import com.example.jather.ui.theme.JathrSurface
import com.example.jather.ui.theme.JathrTextMain
import com.example.jather.ui.theme.JathrTextSecondary


@Composable
fun NutritionPlanRoute(
    navController: NavController,
    viewModel: NutritionPlanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    NutritionPlanScreen(
        navController = navController,
        uiState = uiState,
        onDaySelected = viewModel::onDaySelected,
        onWeeklyFollowUpClick = {
            navController.navigate(Screen.WeeklyFollowUp.route) {
                launchSingleTop = true
            }
        },
        onProgressClick = {
            navController.navigate(Screen.Progress.route) {
                launchSingleTop = true
            }
        }
    )
}

@Composable
fun NutritionPlanScreen(
    navController: NavController,
    uiState: NutritionPlanUiState,
    onDaySelected: (WeekDay) -> Unit,
    onWeeklyFollowUpClick: () -> Unit,
    onProgressClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val plan = uiState.plan

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Scaffold(
            containerColor = JathrLavender,
            bottomBar = { JathrBottomBar(navController) },
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(JathrLavender)
                        .padding(
                            horizontal = 18.dp,
                            vertical = 12.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.jathr_brand),
                        color = JathrPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.client_plan_title),
                        color = JathrTextMain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Text(
                        text = stringResource(R.string.client_plan_subtitle),
                        color = JathrTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = JathrPrimary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (plan == null) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(JathrSurface, RoundedCornerShape(36.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestaurantMenu,
                                contentDescription = stringResource(R.string.client_plan_empty_title),
                                tint = JathrPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Text(
                            stringResource(R.string.client_plan_empty_title),
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = JathrTextMain
                        )
                        Text(
                            stringResource(R.string.client_plan_empty_message),
                            color = JathrTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val days = plan.days()
                    val currentDay = uiState.currentDay

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp)
                            .padding(top = 8.dp, bottom = 24.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(14.dp)
                    ) {
                        if (currentDay != null) {
                            JathrPlanCard {
                                Text(
                                    stringResource(R.string.client_plan_daily_calories),
                                    fontWeight = FontWeight.SemiBold,
                                    color = JathrTextMain
                                )
                                Spacer(Modifier.height(8.dp))
                                PlanTotalCalories(
                                    calories = plan.caloriesFor(currentDay)
                                )
                            }
                        }

                        Text(
                            stringResource(R.string.client_plan_choose_day),
                            fontWeight = FontWeight.Bold,
                            color = JathrTextMain,
                            fontSize = 16.sp
                        )

                        JathrPlanCard {
                            PlanDayTabs(
                                days = days,
                                selectedDay = currentDay,
                                onDayClick = onDaySelected
                            )
                        }

                        Text(
                            stringResource(R.string.client_plan_day_meals),
                            fontWeight = FontWeight.Bold,
                            color = JathrTextMain,
                            fontSize = 16.sp
                        )

                        if (currentDay != null) {
                            val meals = plan.mealsFor(currentDay)

                            if (meals.isEmpty()) {
                                JathrPlanCard {
                                    Text(
                                        stringResource(R.string.client_plan_no_meals),
                                        color = JathrTextSecondary
                                    )
                                }
                            } else {
                                meals.forEach { meal ->
                                    PlanMealCard(meal = meal)
                                }
                            }
                        }

                        JathrPlanCard {
                            Text(
                                stringResource(R.string.client_plan_notes_title),
                                fontWeight = FontWeight.Bold,
                                color = JathrTextMain
                            )
                            Spacer(Modifier.height(8.dp))
                            PlanNotesBox(notes = plan.notes)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onWeeklyFollowUpClick,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = JathrPrimary
                                )
                            ) {
                                Text(
                                    stringResource(R.string.client_plan_weekly_followup),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = onProgressClick,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    stringResource(R.string.client_plan_progress),
                                    color = JathrPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JathrPlanCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            JathrBorder
        ),
        colors = CardDefaults.cardColors(
            containerColor = JathrSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}
