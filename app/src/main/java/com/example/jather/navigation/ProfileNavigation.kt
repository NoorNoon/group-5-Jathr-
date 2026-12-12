package com.example.jather.navigation

import androidx.compose.foundation.layout.padding
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jather.ui.screens.AccountMessage
import com.example.jather.ui.screens.HomeViewModel
import com.example.jather.ui.screens.AccountViewModel
import com.example.jather.ui.screens.AvailabilityError
import com.example.jather.ui.screens.EditProfileError
import com.example.jather.ui.screens.EditProfileViewModel
import com.example.jather.ui.screens.AvailabilityViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.jather.data.DemoData
import com.example.jather.data.PlanRepository
import com.example.jather.data.UserRepository
import com.example.jather.ui.screens.AppointmentItemData
import com.example.jather.ui.screens.NextAppointmentData
import com.example.jather.ui.screens.PendingFollowUpData
import com.example.jather.ui.screens.ProgressOverviewData
import com.example.jather.ui.screens.SpecialistNoteData
import com.example.jather.ui.screens.WeightProgressData
import com.example.jather.ui.components.JathrScaffold
import com.example.jather.ui.screens.AccountScreen
import com.example.jather.ui.screens.AccountUiState
import com.example.jather.ui.screens.AvailabilityScreen
import com.example.jather.ui.screens.AvailabilityUiState
import com.example.jather.ui.screens.EditProfileScreen
import com.example.jather.ui.screens.EditProfileUiState
import com.example.jather.ui.screens.SharedHomeScreen
import com.example.jather.ui.screens.SharedHomeUiState
import androidx.compose.ui.res.stringResource
import com.example.jather.R
import com.example.jather.ui.screens.DayAvailabilityUi

// ---------- Navigation functions ----------

fun NavController.navigateToEditProfile() = navigate(Screen.EditProfile.route)
fun NavController.navigateToAvailability() = navigate(Screen.Availability.route)
fun NavController.navigateToNotifications() = navigate(Screen.Notifications.route)
fun NavController.navigateToMedicalFiles() = navigate(Screen.MedicalFiles.route)
fun NavController.navigateToWeeklyFollowUp() = navigate(Screen.WeeklyFollowUp.route)
fun NavController.navigateToProgress() = navigate(Screen.Progress.route)
fun NavController.navigateToNutritionPlan() = navigate(Screen.NutritionPlan.route)
fun NavController.navigateToBookAppointment() = navigate(Screen.BookAppointment.route)

// ---------- Routes (navigation only; state and logic come in the next phase) ----------



@Composable
private fun SharedHomeRoute(
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    // The appointments, follow-ups and notes come from other features through HomeDataSource.
    val uiState by viewModel.uiState.collectAsState()

    JathrScaffold(title = "", navController = navController, showTopBar = false) { padding ->
        SharedHomeScreen(
            uiState = uiState,
            onNotificationsClick = { navController.navigateToNotifications() },
            onNextAppointmentClick = {}, // TODO: logic - I will write it
            onViewPlanClick = { navController.navigateToNutritionPlan() },
            onViewProgressClick = { navController.navigateToProgress() },
            onBookAppointmentClick = { navController.navigateToBookAppointment() },
            onFilesClick = { navController.navigateToMedicalFiles() },
            onFollowUpClick = { navController.navigateToWeeklyFollowUp() },
            onViewScheduleClick = {
                // Same behaviour as the Schedule tab in the bottom bar.
                navController.navigate(Screen.Appointments.route) {
                    popUpTo(Screen.Home.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            onViewAllFollowUpsClick = { navController.navigateToWeeklyFollowUp() },
            onAppointmentClick = {}, // TODO: logic - I will write it
            onFollowUpItemClick = {}, // TODO: logic - I will write it
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun AccountRoute(
    navController: NavController,
    viewModel: AccountViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val nameRequiredText = stringResource(R.string.profile_error_name_required)
    val phoneInvalidText = stringResource(R.string.profile_error_phone_invalid)
    val savedText = stringResource(R.string.profile_saved)

    // One-time message from the ViewModel: show it once, then clear it.
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        val text = when (message) {
            AccountMessage.NAME_REQUIRED -> nameRequiredText
            AccountMessage.PHONE_INVALID -> phoneInvalidText
            AccountMessage.SAVED -> savedText
        }
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        viewModel.onMessageShown()
    }

    JathrScaffold(title = "", navController = navController, showTopBar = false) { padding ->
        AccountScreen(
            uiState = state.account,
            onFullNameChange = viewModel::onFullNameChange,
            onPhoneChange = viewModel::onPhoneChange,
            onSaveClick = viewModel::onSaveClick,
            onEditHealthClick = { navController.navigateToEditProfile() },
            onEditProfessionalClick = { navController.navigateToEditProfile() },
            onMedicalFilesClick = { navController.navigateToMedicalFiles() },
            onNotificationsClick = { navController.navigateToNotifications() },
            onFollowUpLogClick = {
                navController.navigateToWeeklyFollowUp()
            },

            onPackagesClick = {
                navController.navigate(Screen.Packages.route)
            },

            onSubscriptionHistoryClick = {
                navController.navigate(Screen.SubscriptionHistory.route)
            },

            onAvailabilityClick = {
                navController.navigateToAvailability()
            },
            onLogoutClick = {
                UserRepository.logout()
                SessionRole.isSpecialist = false
                SessionRole.hasDemoData = false
                navController.navigate(Screen.Login.route) { popUpTo(0) }
            },
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun EditProfileRoute(
    navController: NavController,
    viewModel: EditProfileViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val nameRequiredText = stringResource(R.string.profile_error_name_required)
    val phoneInvalidText = stringResource(R.string.profile_error_phone_invalid)
    val emailInvalidText = stringResource(R.string.profile_error_email_invalid)
    val heightInvalidText = stringResource(R.string.profile_error_height_invalid)
    val weightInvalidText = stringResource(R.string.profile_error_weight_invalid)

    // One-time events from the ViewModel: show the error once, leave the screen after saving.
    LaunchedEffect(state.error) {
        val error = state.error ?: return@LaunchedEffect
        val text = when (error) {
            EditProfileError.NAME_REQUIRED -> nameRequiredText
            EditProfileError.PHONE_INVALID -> phoneInvalidText
            EditProfileError.EMAIL_INVALID -> emailInvalidText
            EditProfileError.HEIGHT_INVALID -> heightInvalidText
            EditProfileError.WEIGHT_INVALID -> weightInvalidText
        }
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        viewModel.onErrorShown()
    }
    LaunchedEffect(state.saved) {
        if (state.saved) navController.popBackStack()
    }

    JathrScaffold(
        title = "", navController = navController,
        showTopBar = false, showBottomBar = false
    ) { padding ->
        EditProfileScreen(
            uiState = state.form,
            onFullNameChange = viewModel::onFullNameChange,
            onPhoneChange = viewModel::onPhoneChange,
            onEmailChange = viewModel::onEmailChange,
            onGenderSelected = viewModel::onGenderSelected,
            onBirthDateChange = viewModel::onBirthDateChange,
            onHeightChange = viewModel::onHeightChange,
            onSpecializationChange = viewModel::onSpecializationChange,
            onQualificationChange = viewModel::onQualificationChange,
            onCertificatesChange = viewModel::onCertificatesChange,
            onYearsChange = viewModel::onYearsChange,
            onWorkplaceChange = viewModel::onWorkplaceChange,
            onWeightChange = viewModel::onWeightChange,
            onGoalChange = viewModel::onGoalChange,
            onChronicConditionsChange = viewModel::onChronicConditionsChange,
            onAllergiesChange = viewModel::onAllergiesChange,
            onSave = viewModel::onSave,
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun AvailabilityRoute(
    navController: NavController,
    viewModel: AvailabilityViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val dayLabels = listOf(
        stringResource(R.string.day_sunday),
        stringResource(R.string.day_monday),
        stringResource(R.string.day_tuesday),
        stringResource(R.string.day_wednesday),
        stringResource(R.string.day_thursday),
        stringResource(R.string.day_friday),
        stringResource(R.string.day_saturday)
    )
    val missingTimeText = stringResource(R.string.availability_error_missing_time)
    val endBeforeStartText = stringResource(R.string.availability_error_end_before_start)

    // One-time events from the ViewModel: show the error once, leave the screen after saving.
    LaunchedEffect(state.error) {
        val error = state.error ?: return@LaunchedEffect
        val text = when (error) {
            AvailabilityError.MISSING_TIME -> missingTimeText
            AvailabilityError.END_BEFORE_START -> endBeforeStartText
        }
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        viewModel.onErrorShown()
    }
    LaunchedEffect(state.saved) {
        if (state.saved) navController.popBackStack()
    }

    val uiState = AvailabilityUiState(
        days = state.days.mapIndexed { index, day -> day.copy(dayLabel = dayLabels[index]) }
    )

    JathrScaffold(
        title = "", navController = navController,
        showTopBar = false, showBottomBar = false
    ) { padding ->
        AvailabilityScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onDayToggle = viewModel::onDayToggle,
            onStartTimeSelected = viewModel::onStartTimeSelected,
            onEndTimeSelected = viewModel::onEndTimeSelected,
            onSaveClick = viewModel::onSaveClick,
            modifier = Modifier.padding(padding)
        )
    }
}

// ---------- Graph ----------

fun NavGraphBuilder.profileGraph(navController: NavController) {
    composable(Screen.Home.route) { SharedHomeRoute(navController) }
    composable(Screen.Profile.route) { AccountRoute(navController) }
    composable(Screen.EditProfile.route) { EditProfileRoute(navController) }
    composable(Screen.Availability.route) { AvailabilityRoute(navController) }
}