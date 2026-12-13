package com.example.jather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.jather.R
import com.example.jather.navigation.Screen
import com.example.jather.ui.components.JathrBottomBar

// Local Color Palette
private val DarkPurple = Color(0xFF3B2A50)
private val PrimaryPurple = Color(0xFF6B4E8C)
private val LightLavender = Color(0xFFEDE5F4)
private val ScreenBackground = Color(0xFFF7F3FA)
private val BorderColor = Color(0xFFD9CCE6)
private val MainText = Color(0xFF2B2235)
private val SecondaryText = Color(0xFF7A7085)

@Composable
fun BookAppointmentRoute(
    navController: NavController,
    viewModel: BookAppointmentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    BookAppointmentScreen(
        navController = navController,
        uiState = uiState,
        onSelectSpecialist = viewModel::onSelectSpecialist,
        onSelectConsultationType = viewModel::onSelectConsultationType,
        onSelectDate = viewModel::onSelectDate,
        onSelectTimeSlot = viewModel::onSelectTimeSlot,
        onNotesChange = viewModel::onNotesChange,
        onProceedToPaymentClick = {
            viewModel.onProceedToPayment {
                navController.navigate(Screen.Payment.route)
            }
        },
        onBackClick = {
            navController.popBackStack()
        }
    )
}

@Composable
fun BookAppointmentScreen(
    navController: NavController,
    uiState: BookAppointmentUiState,
    onSelectSpecialist: (String) -> Unit,
    onSelectConsultationType: (String) -> Unit,
    onSelectDate: (String) -> Unit,
    onSelectTimeSlot: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onProceedToPaymentClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val selectedSpecialist = uiState.specialists.find { it.id == uiState.selectedSpecialistId }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ScreenBackground,
            bottomBar = {
                JathrBottomBar(navController)
            }
        ) { innerPadding ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ScreenBackground)
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = 14.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.jathr_brand),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )

                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.CenterStart)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.back_button_desc),
                                    tint = PrimaryPurple
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.book_appointment_title),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = stringResource(R.string.book_appointment_subtitle),
                            fontSize = 12.sp,
                            color = SecondaryText,
                            lineHeight = 16.sp
                        )
                    }
                }

                // 1. Specialist Selection
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.step_choose_specialist),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        if (uiState.isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = PrimaryPurple)
                            }
                        } else if (uiState.specialists.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = LightLavender)
                            ) {
                                Text(
                                    text = stringResource(R.string.no_registered_specialists),
                                    modifier = Modifier.padding(16.dp),
                                    fontSize = 14.sp,
                                    color = SecondaryText
                                )
                            }
                        }

                        uiState.specialists.forEach { specialist ->
                            val isSelected = uiState.selectedSpecialistId == specialist.id

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        if (isSelected) 2.5.dp else 1.dp,
                                        if (isSelected) PrimaryPurple else BorderColor,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .selectable(
                                        selected = isSelected,
                                        onClick = { onSelectSpecialist(specialist.id) },
                                        role = Role.RadioButton
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) LightLavender else Color.White
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = if (isSelected) 3.dp else 1.dp
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(LightLavender),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            specialist.avatarEmoji,
                                            fontSize = 24.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = specialist.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) DarkPurple else MainText
                                        )

                                        Text(
                                            text = specialist.title,
                                            fontSize = 13.sp,
                                            color = SecondaryText
                                        )
                                    }

                                    if (specialist.rating.isNotBlank()) {
                                        Text(
                                            text = specialist.rating,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryPurple
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Consultation Type
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.step_choose_type),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.consultationTypes) { type ->
                                val isSelected = uiState.selectedType == type

                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectConsultationType(type) },
                                    label = { Text(type, fontSize = 13.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryPurple,
                                        selectedLabelColor = Color.White,
                                        containerColor = LightLavender,
                                        labelColor = MainText
                                    )
                                )
                            }
                        }
                    }
                }

                // 3. Date Selection
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.step_choose_date),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.dates) { dateText ->
                                val isSelected = uiState.selectedDate == dateText

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) PrimaryPurple else LightLavender)
                                        .selectable(
                                            selected = isSelected,
                                            onClick = { onSelectDate(dateText) },
                                            role = Role.Tab
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = dateText,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else MainText
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Time Selection
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.step_choose_time),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        uiState.timeSlots.chunked(3).forEach { slots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                slots.forEach { slot ->
                                    val isSelected = uiState.selectedTimeSlot == slot
                                    val isAvailable = BookAppointmentViewModel.isFutureBooking(
                                        uiState.selectedDate,
                                        slot
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                if (isSelected) 2.dp else 1.dp,
                                                if (isSelected) PrimaryPurple else BorderColor,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .background(
                                                if (!isAvailable) Color(0xFFE5E5E5)
                                                else if (isSelected) PrimaryPurple
                                                else Color.White
                                            )
                                            .clickable(enabled = isAvailable) {
                                                onSelectTimeSlot(slot)
                                            }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = slot,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isAvailable) SecondaryText
                                            else if (isSelected) Color.White
                                            else MainText
                                        )
                                    }
                                }

                                repeat(3 - slots.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        if (uiState.hasNoSlots) {
                            Text(
                                text = stringResource(R.string.no_slots_for_day),
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }

                        if (!uiState.isValidAppointment) {
                            Text(
                                text = stringResource(R.string.invalid_past_time_error),
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // 5. Notes / Reason
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.step_notes_label),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )

                        OutlinedTextField(
                            value = uiState.notes,
                            onValueChange = onNotesChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.notes_placeholder),
                                    fontSize = 13.sp,
                                    color = SecondaryText
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                // Summary & Navigation Button
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LightLavender.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.appointment_summary_title),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )

                                val specName = selectedSpecialist?.name
                                    ?: stringResource(R.string.no_specialist_selected)

                                Text(
                                    text = "• $specName - ${uiState.selectedType}",
                                    fontSize = 13.sp,
                                    color = MainText
                                )

                                Text(
                                    text = "• الموعد: ${uiState.selectedDate} - ${uiState.selectedTimeSlot}",
                                    fontSize = 13.sp,
                                    color = MainText
                                )

                                Text(
                                    text = "• القيمة: " + stringResource(R.string.price_saudi_riyal_format, "150"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                            }
                        }

                        Button(
                            enabled = !uiState.isLoading && selectedSpecialist != null && uiState.isValidAppointment &&
                                uiState.selectedTimeSlot.isNotBlank() && !uiState.hasNoSlots,
                            onClick = onProceedToPaymentClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.proceed_to_payment),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// Backward compatibility overload
@Composable
fun BookAppointmentScreen(navController: NavController) {
    BookAppointmentRoute(navController = navController)
}
