package com.example.jather.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
private val SuccessGreen = Color(0xFF2E7D4F)
private val SuccessBg = Color(0xFFE3F2E8)

@Composable
fun PaymentRoute(
    navController: NavController,
    viewModel: PaymentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    PaymentScreen(
        navController = navController,
        uiState = uiState,
        onSelectMethod = viewModel::onSelectMethod,
        onCardHolderNameChange = viewModel::onCardHolderNameChange,
        onCardNumberChange = viewModel::onCardNumberChange,
        onExpiryDateChange = viewModel::onExpiryDateChange,
        onCvvChange = viewModel::onCvvChange,
        onConfirmPaymentClick = {
            viewModel.confirmPayment {
                navController.navigate(Screen.BookingConfirmation.route)
            }
        },
        onSimulateFailureClick = {
            navController.navigate(Screen.PaymentFailed.route)
        },
        onBackClick = {
            navController.popBackStack()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    uiState: PaymentUiState,
    onSelectMethod: (String) -> Unit,
    onCardHolderNameChange: (String) -> Unit,
    onCardNumberChange: (String) -> Unit,
    onExpiryDateChange: (String) -> Unit,
    onCvvChange: (String) -> Unit,
    onConfirmPaymentClick: () -> Unit,
    onSimulateFailureClick: () -> Unit,
    onBackClick: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Section
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                            text = stringResource(R.string.payment_title),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.payment_subtitle),
                            fontSize = 12.sp,
                            color = SecondaryText,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Summary Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LightLavender.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.invoice_summary_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.label_service), fontSize = 14.sp, color = SecondaryText)
                                Text(uiState.serviceName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MainText)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.label_specialist), fontSize = 14.sp, color = SecondaryText)
                                Text(uiState.specialistName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MainText)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.label_service_fee), fontSize = 14.sp, color = SecondaryText)
                                Text("${uiState.priceText} ريال", fontSize = 14.sp, color = MainText)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.label_vat), fontSize = 14.sp, color = SecondaryText)
                                Text("${uiState.vatText} ريال", fontSize = 14.sp, color = MainText)
                            }

                            HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.label_total_due), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MainText)
                                Text("${uiState.totalText} ريال سعودي", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkPurple)
                            }
                        }
                    }
                }

                // Payment Method Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.choose_payment_method),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PaymentMethodChip(
                                title = stringResource(R.string.method_mada),
                                isSelected = uiState.selectedMethod == "mada",
                                onClick = { onSelectMethod("mada") },
                                modifier = Modifier.weight(1f)
                            )
                            PaymentMethodChip(
                                title = stringResource(R.string.method_card),
                                isSelected = uiState.selectedMethod == "card",
                                onClick = { onSelectMethod("card") },
                                modifier = Modifier.weight(1f)
                            )
                            PaymentMethodChip(
                                title = stringResource(R.string.method_apple_pay),
                                isSelected = uiState.selectedMethod == "apple",
                                onClick = { onSelectMethod("apple") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Card Details Form
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.payment_card_details),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )

                            OutlinedTextField(
                                value = uiState.cardHolderName,
                                onValueChange = onCardHolderNameChange,
                                label = { Text(stringResource(R.string.label_cardholder_name), fontSize = 13.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            OutlinedTextField(
                                value = uiState.cardNumber,
                                onValueChange = onCardNumberChange,
                                label = { Text(stringResource(R.string.label_card_number), fontSize = 13.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.expiryDate,
                                    onValueChange = onExpiryDateChange,
                                    label = { Text(stringResource(R.string.label_expiry_date), fontSize = 13.sp) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                OutlinedTextField(
                                    value = uiState.cvv,
                                    onValueChange = onCvvChange,
                                    label = { Text(stringResource(R.string.label_cvv), fontSize = 13.sp) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }
                    }
                }

                // Security Note Box
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SuccessBg, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.security_note),
                            fontSize = 12.sp,
                            color = SuccessGreen
                        )
                    }
                }

                // Action Buttons
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            enabled = !uiState.isProcessing,
                            onClick = onConfirmPaymentClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.confirm_and_pay_button, uiState.totalText),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        OutlinedButton(
                            onClick = onSimulateFailureClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828))
                        ) {
                            Text(
                                text = stringResource(R.string.simulate_payment_failure),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFC62828)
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
fun PaymentScreen(navController: NavController) {
    PaymentRoute(navController = navController)
}

@Composable
private fun PaymentMethodChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) PrimaryPurple else BorderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .background(
                color = if (isSelected) LightLavender else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) PrimaryPurple else MainText
        )
    }
}
