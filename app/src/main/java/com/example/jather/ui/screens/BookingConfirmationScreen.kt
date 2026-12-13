package com.example.jather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.jather.R
import com.example.jather.navigation.Screen
import com.example.jather.ui.components.JathrBottomBar

// Local Color Palette
private val PrimaryPurple = Color(0xFF6B4E8C)
private val ScreenBackground = Color(0xFFF7F3FA)
private val BorderColor = Color(0xFFD9CCE6)
private val MainText = Color(0xFF2B2235)
private val SecondaryText = Color(0xFF7A7085)
private val SuccessGreen = Color(0xFF2E7D4F)
private val SuccessBg = Color(0xFFE3F2E8)

@Composable
fun BookingConfirmationRoute(
    navController: NavController,
    viewModel: BookingConfirmationViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    BookingConfirmationScreen(
        navController = navController,
        uiState = uiState,
        onViewAllAppointmentsClick = {
            navController.navigate(Screen.Appointments.route) {
                popUpTo(Screen.Home.route)
            }
        },
        onGoHomeClick = {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route)
            }
        }
    )
}

@Composable
fun BookingConfirmationScreen(
    navController: NavController,
    uiState: BookingConfirmationUiState,
    onViewAllAppointmentsClick: () -> Unit,
    onGoHomeClick: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ScreenBackground,
            bottomBar = {
                JathrBottomBar(navController)
            }
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryPurple)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ScreenBackground)
                        .padding(innerPadding),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top App Name Header
                    item {
                        Text(
                            text = stringResource(R.string.jathr_brand),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Success Badge Icon & Message
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(SuccessBg)
                                    .semantics {
                                        contentDescription = "Success checkmark icon"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✓",
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }

                            Text(
                                text = stringResource(R.string.booking_confirmed_title),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )

                            Text(
                                text = stringResource(R.string.booking_confirmed_subtitle),
                                fontSize = 14.sp,
                                color = SecondaryText,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }

                    // Ticket / Appointment Summary Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.ref_number_label), fontSize = 13.sp, color = SecondaryText)
                                    Text(uiState.refNumber, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                }

                                HorizontalDivider(color = BorderColor)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.label_specialist), fontSize = 13.sp, color = SecondaryText)
                                    Text(uiState.specialistName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MainText)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.session_type_label), fontSize = 13.sp, color = SecondaryText)
                                    Text(uiState.sessionType, fontSize = 14.sp, color = MainText)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.appointment_date_label), fontSize = 13.sp, color = SecondaryText)
                                    Text(uiState.appDate, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MainText)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.appointment_time_label), fontSize = 13.sp, color = SecondaryText)
                                    Text(uiState.appTime, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MainText)
                                }

                                HorizontalDivider(color = BorderColor)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(stringResource(R.string.payment_status_label), fontSize = 13.sp, color = SecondaryText)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SuccessBg)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.status_paid_format, uiState.totalPaidText),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Actions
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onViewAllAppointmentsClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.view_all_appointments),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            OutlinedButton(
                                onClick = onGoHomeClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPurple)
                            ) {
                                Text(
                                    text = stringResource(R.string.back_to_home),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryPurple
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Backward compatibility overload
@Composable
fun BookingConfirmationScreen(navController: NavController) {
    BookingConfirmationRoute(navController = navController)
}
