package com.example.jather.ui.screens.plans

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jather.data.model.Meal
import com.example.jather.data.model.PlanStatus
import com.example.jather.data.model.WeekDay
import com.example.jather.navigation.navigateToPlanPreview
import com.example.jather.ui.components.JathrScaffold
import com.example.jather.ui.components.plans.PlanBackground
import com.example.jather.ui.components.plans.PlanConfirmDialog
import com.example.jather.ui.components.plans.PlanDaySelector
import com.example.jather.ui.components.plans.PlanDayTabs
import com.example.jather.ui.components.plans.PlanPrimaryButton
import com.example.jather.ui.components.plans.PlanRed
import com.example.jather.ui.components.plans.PlanScrollBar
import com.example.jather.ui.components.plans.PlanSecondaryButton
import com.example.jather.ui.components.plans.PlanStatusChip
import com.example.jather.ui.components.plans.RtlScreen
import com.example.jather.ui.theme.JathrBorder
import com.example.jather.ui.theme.JathrLavender
import com.example.jather.ui.theme.JathrPrimary
import com.example.jather.ui.theme.JathrTextMain
import com.example.jather.ui.theme.JathrTextSecondary
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jather.R
import com.example.jather.data.model.DietPlan

@Composable
fun PlanEditorRoute(
    navController: NavController,
    clientId: Int,
    viewModel: PlanEditorViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val mealNames = stringArrayResource(R.array.plan_meal_names).toList()
    val extraMealName = stringResource(R.string.plan_extra_meal)
    val draftSavedMessage = stringResource(R.string.plan_draft_saved)

    fun goBack() {
        if (uiState.hasChanges) {
            viewModel.onShowUnsavedDialog()
        } else {
            navController.popBackStack()
        }
    }

    BackHandler { goBack() }

    val plan = uiState.plan ?: return

    PlanEditorScreen(
        navController = navController,
        uiState = uiState,
        plan = plan,
        onBack = { goBack() },
        onDayToggle = viewModel::onDayToggle,
        onDaySelected = viewModel::onDaySelected,
        onEditMeal = viewModel::onEditMeal,
        onMealChange = viewModel::onMealChange,
        onMealDone = viewModel::onMealDone,
        onDeleteMeal = viewModel::onDeleteMeal,
        onConfirmDeleteMeal = viewModel::onConfirmDeleteMeal,
        onDismissDeleteMeal = viewModel::onDismissDeleteMeal,
        onAddMeal = { viewModel.onAddMeal(mealNames, extraMealName) },
        onNotesChange = viewModel::onNotesChange,
        onDiscardChanges = viewModel::onDiscardChanges,
        onPreview = { viewModel.saveDraft { navController.navigateToPlanPreview(clientId) } },
        onSaveDraft = {
            viewModel.saveDraft {
                Toast.makeText(context, draftSavedMessage, Toast.LENGTH_SHORT).show()
            }
        },
        onConfirmRemoveDay = viewModel::onConfirmRemoveDay,
        onDismissRemoveDay = viewModel::onDismissRemoveDay,
        onLeaveWithoutSaving = {
            viewModel.onDismissUnsavedDialog()
            navController.popBackStack()
        },
        onDismissUnsavedDialog = viewModel::onDismissUnsavedDialog
    )
}

@Composable
fun PlanEditorScreen(
    navController: NavController,
    uiState: PlanEditorUiState,
    plan: DietPlan,
    onBack: () -> Unit,
    onDayToggle: (WeekDay) -> Unit,
    onDaySelected: (WeekDay) -> Unit,
    onEditMeal: (Int) -> Unit,
    onMealChange: (Meal) -> Unit,
    onMealDone: () -> Unit,
    onDeleteMeal: (Meal) -> Unit,
    onConfirmDeleteMeal: () -> Unit,
    onDismissDeleteMeal: () -> Unit,
    onAddMeal: () -> Unit,
    onNotesChange: (String) -> Unit,
    onDiscardChanges: () -> Unit,
    onPreview: () -> Unit,
    onSaveDraft: () -> Unit,
    onConfirmRemoveDay: () -> Unit,
    onDismissRemoveDay: () -> Unit,
    onLeaveWithoutSaving: () -> Unit,
    onDismissUnsavedDialog: () -> Unit
) {
    val scrollState = rememberScrollState()
    val days = uiState.days
    val currentDay = uiState.currentDay
    val dayMeals = uiState.dayMeals

    RtlScreen {
        JathrScaffold(
            title = stringResource(R.string.plan_editor_title, plan.clientName),
            navController = navController,
            showBackButton = true,
            showBottomBar = false,
            onBackClick = onBack
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlanBackground)
                    .padding(innerPadding)
                    .imePadding()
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
                    Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                        Text(
                            text = stringResource(R.string.plan_days_title),
                            color = JathrPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.plan_days_subtitle, plan.week),
                            color = JathrTextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    PlanDaySelector(selectedDays = days, onDayClick = onDayToggle)

                    if (currentDay == null) {
                        Text(
                            text = stringResource(R.string.plan_no_days),
                            color = JathrTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 30.dp, horizontal = 18.dp)
                        )
                    } else {
                        PlanDayTabs(
                            days = days,
                            selectedDay = currentDay,
                            onDayClick = onDaySelected
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.plan_daily_calories_label),
                                color = JathrTextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = plan.caloriesFor(currentDay).toString(),
                                color = JathrTextMain,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            PlanStatusChip(PlanStatus.DRAFT)
                        }

                        for (meal in dayMeals) {
                            if (meal.id == uiState.editingMealId) {
                                MealEditCard(
                                    meal = meal,
                                    onChange = onMealChange,
                                    onDone = onMealDone,
                                    onDelete = { onDeleteMeal(meal) }
                                )
                            } else {
                                MealViewCard(meal = meal, onEditClick = { onEditMeal(meal.id) })
                            }
                        }

                        OutlinedButton(
                            onClick = onAddMeal,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, JathrBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                        ) {
                            Text(text = stringResource(R.string.plan_add_meal), color = JathrPrimary)
                        }
                    }

                    OutlinedTextField(
                        value = plan.notes,
                        onValueChange = onNotesChange,
                        label = { Text(stringResource(R.string.plan_notes_label)) },
                        shape = RoundedCornerShape(14.dp),
                        colors = planFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp)
                            .padding(horizontal = 18.dp)
                    )

                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlanSecondaryButton(
                            text = stringResource(R.string.plan_preview_button),
                            enabled = uiState.canPreview,
                            onClick = onPreview,
                            modifier = Modifier.weight(1f)
                        )
                        PlanPrimaryButton(
                            text = stringResource(R.string.plan_save_draft),
                            enabled = days.isNotEmpty(),
                            onClick = onSaveDraft,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (uiState.hasChanges) {
                        TextButton(
                            onClick = onDiscardChanges,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = stringResource(R.string.plan_discard_changes),
                                color = JathrTextSecondary
                            )
                        }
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

        val removeDay = uiState.dayToRemove
        if (removeDay != null) {
            val dayName = stringResource(removeDay.labelRes)
            PlanConfirmDialog(
                title = stringResource(R.string.plan_remove_day_title, dayName),
                message = stringResource(R.string.plan_remove_day_message, dayName),
                confirmText = stringResource(R.string.plan_remove),
                dismissText = stringResource(R.string.plan_cancel),
                onConfirm = onConfirmRemoveDay,
                onDismiss = onDismissRemoveDay
            )
        }

        val mealToDelete = uiState.mealToDelete
        if (mealToDelete != null) {
            PlanConfirmDialog(
                title = stringResource(R.string.plan_delete_meal_title, mealToDelete.name),
                message = stringResource(R.string.plan_delete_meal_message),
                confirmText = stringResource(R.string.plan_delete),
                dismissText = stringResource(R.string.plan_cancel),
                onConfirm = onConfirmDeleteMeal,
                onDismiss = onDismissDeleteMeal
            )
        }

        if (uiState.showUnsavedDialog) {
            PlanConfirmDialog(
                title = stringResource(R.string.plan_unsaved_title),
                message = stringResource(R.string.plan_unsaved_message),
                confirmText = stringResource(R.string.plan_leave_without_saving),
                dismissText = stringResource(R.string.plan_keep_editing),
                onConfirm = onLeaveWithoutSaving,
                onDismiss = onDismissUnsavedDialog
            )
        }
    }
}

@Composable
fun MealViewCard(meal: Meal, onEditClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, JathrBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = meal.name, color = JathrTextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                text = stringResource(
                    R.string.plan_meal_time_calories,
                    meal.time.ifEmpty { stringResource(R.string.plan_meal_time_empty) },
                    meal.calories
                ),
                color = JathrTextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = meal.items.ifEmpty { stringResource(R.string.plan_meal_not_written) },
                color = JathrTextMain,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (meal.alternatives.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.plan_meal_alternatives, meal.alternatives),
                    color = JathrTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .background(JathrLavender, CircleShape)
                .clickable { onEditClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.plan_edit_meal_desc, meal.name),
                tint = JathrPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun MealEditCard(meal: Meal, onChange: (Meal) -> Unit, onDone: () -> Unit, onDelete: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.5.dp, JathrPrimary, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = meal.name, color = JathrPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = meal.time,
                onValueChange = { text -> onChange(meal.copy(time = text)) },
                label = { Text(stringResource(R.string.plan_time_label)) },
                placeholder = { Text(stringResource(R.string.plan_time_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = planFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = if (meal.calories == 0) "" else meal.calories.toString(),
                onValueChange = { text ->
                    val number = text.filter { it.isDigit() }.take(4)
                    onChange(meal.copy(calories = number.toIntOrNull() ?: 0))
                },
                label = { Text(stringResource(R.string.plan_calories_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = planFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = meal.items,
            onValueChange = { text -> onChange(meal.copy(items = text)) },
            label = { Text(stringResource(R.string.plan_items_label)) },
            isError = meal.items.isBlank(),
            supportingText = {
                if (meal.items.isBlank()) {
                    Text(stringResource(R.string.plan_items_required))
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = planFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = meal.alternatives,
            onValueChange = { text -> onChange(meal.copy(alternatives = text)) },
            label = { Text(stringResource(R.string.plan_alternatives_label)) },
            shape = RoundedCornerShape(14.dp),
            colors = planFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onDone,
                enabled = meal.items.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = JathrPrimary)
            ) {
                Text(stringResource(R.string.plan_done))
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onDelete) {
                Text(text = stringResource(R.string.plan_delete_meal), color = PlanRed)
            }
        }
    }
}

@Composable
fun planFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = JathrPrimary,
    unfocusedBorderColor = JathrBorder,
    focusedLabelColor = JathrPrimary,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
