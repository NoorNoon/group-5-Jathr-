package com.example.jather.ui.screens.plans

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay
import com.example.jather.navigation.navigateBackToPlans
import com.example.jather.ui.components.JathrScaffold
import com.example.jather.ui.components.plans.PlanBackground
import com.example.jather.ui.components.plans.PlanConfirmDialog
import com.example.jather.ui.components.plans.PlanDayTabs
import com.example.jather.ui.components.plans.PlanGreen
import com.example.jather.ui.components.plans.PlanLightGreen
import com.example.jather.ui.components.plans.PlanMealCard
import com.example.jather.ui.components.plans.PlanNotesBox
import com.example.jather.ui.components.plans.PlanPrimaryButton
import com.example.jather.ui.components.plans.PlanScrollBar
import com.example.jather.ui.components.plans.PlanSecondaryButton
import com.example.jather.ui.components.plans.PlanTotalCalories
import com.example.jather.ui.components.plans.RtlScreen
import com.example.jather.ui.theme.JathrBorder
import com.example.jather.ui.theme.JathrLavender
import com.example.jather.ui.theme.JathrPrimary
import com.example.jather.ui.theme.JathrTextMain
import com.example.jather.ui.theme.JathrTextSecondary
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jather.R
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Check
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width

@Composable
fun PlanPreviewRoute(
    navController: NavController,
    viewModel: PlanPreviewViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) return

    val plan = uiState.plan
    if (plan == null) {
        Text(text = stringResource(R.string.plan_not_found), modifier = Modifier.padding(32.dp))
        return
    }

    if (uiState.justPublished) {
        PublishedSuccess(
            navController = navController,
            plan = plan,
            onBackToPlans = { navController.navigateBackToPlans() }
        )
        return
    }

    PlanPreviewScreen(
        navController = navController,
        uiState = uiState,
        plan = plan,
        onDaySelected = viewModel::onDaySelected,
        onPublishClick = viewModel::onPublishClick,
        onConfirmPublish = viewModel::onConfirmPublish,
        onDismissPublishDialog = viewModel::onDismissPublishDialog,
        onBackToPlans = { navController.navigateBackToPlans() },
        onBackToEdit = { navController.popBackStack() }
    )
}

@Composable
fun PlanPreviewScreen(
    navController: NavController,
    uiState: PlanPreviewUiState,
    plan: DietPlan,
    onDaySelected: (WeekDay) -> Unit,
    onPublishClick: () -> Unit,
    onConfirmPublish: () -> Unit,
    onDismissPublishDialog: () -> Unit,
    onBackToPlans: () -> Unit,
    onBackToEdit: () -> Unit
) {
    val scrollState = rememberScrollState()
    val isPublished = plan.status == PlanStatus.PUBLISHED
    val days = plan.days()
    val currentDay = uiState.currentDay

    RtlScreen {
        JathrScaffold(
            title = stringResource(if (isPublished) R.string.plan_published_title else R.string.plan_preview_title),
            navController = navController,
            showBackButton = true,
            showBottomBar = false
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlanBackground)
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .background(JathrLavender, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isPublished) Icons.Outlined.Info else Icons.Outlined.Visibility,
                            contentDescription = stringResource(R.string.plan_info_icon_desc),
                            tint = JathrPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPublished) {
                                stringResource(R.string.plan_published_banner, plan.clientName)
                            } else {
                                stringResource(R.string.plan_preview_banner)
                            },
                            color = JathrPrimary,
                            fontSize = 13.sp
                        )
                    }

                    PlanDayTabs(
                        days = days,
                        selectedDay = currentDay,
                        onDayClick = onDaySelected
                    )

                    if (currentDay != null) {
                        PlanTotalCalories(calories = plan.caloriesFor(currentDay))
                        for (meal in plan.mealsFor(currentDay)) {
                            PlanMealCard(meal = meal)
                        }
                    }

                    Text(
                        text = stringResource(R.string.plan_weekly_calories, plan.weeklyCalories()),
                        color = JathrTextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )

                    PlanNotesBox(notes = plan.notes)

                    if (isPublished) {
                        PlanSecondaryButton(
                            text = stringResource(R.string.plan_back_to_plans),
                            onClick = onBackToPlans,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    } else {
                        PlanPrimaryButton(
                            text = stringResource(R.string.plan_publish_button),
                            onClick = onPublishClick,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        PlanSecondaryButton(
                            text = stringResource(R.string.plan_back_to_edit),
                            onClick = onBackToEdit,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }
                }

                PlanScrollBar(
                    scrollState = scrollState,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxHeight()
                )
            }
        }

        if (uiState.showPublishDialog) {
            PlanConfirmDialog(
                title = stringResource(R.string.plan_publish_dialog_title),
                message = stringResource(R.string.plan_publish_dialog_message, plan.clientName),
                confirmText = stringResource(R.string.plan_publish_now),
                dismissText = stringResource(R.string.plan_back_to_edit),
                confirmColor = JathrPrimary,
                onConfirm = onConfirmPublish,
                onDismiss = onDismissPublishDialog
            )
        }
    }
}

@Composable
fun PublishedSuccess(navController: NavController, plan: DietPlan, onBackToPlans: () -> Unit) {
    RtlScreen {
        JathrScaffold(
            title = stringResource(R.string.plan_published_done_title),
            navController = navController,
            showBackButton = true,
            showBottomBar = false,
            onBackClick = onBackToPlans
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlanBackground)
                    .padding(innerPadding)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(PlanLightGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = stringResource(R.string.plan_published_success),
                        tint = PlanGreen,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.plan_published_success),
                    color = JathrTextMain,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = stringResource(R.string.plan_published_success_message, plan.clientName),
                    color = JathrTextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(1.dp, JathrBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryRow(label = stringResource(R.string.plan_summary_client), value = plan.clientName)
                    SummaryRow(
                        label = stringResource(R.string.plan_summary_plan),
                        value = stringResource(R.string.plan_row_details, plan.week, plan.averageCalories())
                    )
                }

                PlanPrimaryButton(
                    text = stringResource(R.string.plan_back_to_plans),
                    onClick = onBackToPlans,
                    modifier = Modifier.padding(top = 18.dp)
                )
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = JathrTextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(text = value, color = JathrTextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
