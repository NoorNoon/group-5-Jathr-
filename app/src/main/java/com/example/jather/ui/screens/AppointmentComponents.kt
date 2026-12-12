
package com.example.jather.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jather.ui.components.JathrScaffold
import com.example.jather.ui.theme.JathrPrimary

// Colors matching the approved AppointmentsScreen design
internal val AppointmentUiBackground = Color(0xFFF7F3FA)
internal val AppointmentUiDark = Color(0xFF3B2A50)
internal val AppointmentUiMuted = Color(0xFF7A7085)
internal val AppointmentUiBorder = Color(0xFFD9CCE6)
internal val AppointmentUiLavender = Color(0xFFEDE5F4)
internal val AppointmentUiGreen = Color(0xFF2E7D4F)
internal val AppointmentUiDanger = Color(0xFFB3261E)

// Shared page layout
@Composable
internal fun AppointmentUiPage(
    navController: NavController,
    title: String,
    subtitle: String = "",
    content: @Composable ColumnScope.() -> Unit
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        JathrScaffold(
            title = title,
            navController = navController,
            showBackButton = false,
            showBottomBar = true,
            showTopBar = false
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppointmentUiBackground)
                    .padding(innerPadding)
            ) {

                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppointmentUiLavender)
                        .padding(
                            horizontal = 20.dp,
                            vertical = 18.dp
                        )
                ) {
                    Text(
                        text = "جذر",
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        ),
                        color = JathrPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = title,
                        color = AppointmentUiDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )

                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            color = AppointmentUiMuted,
                            fontSize = 13.sp
                        )
                    }
                }

                // Page content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {
                    content()

                    OutlinedButton(
                        onClick = {
                            navController.popBackStack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            JathrPrimary
                        ),
                        colors = ButtonDefaults
                            .outlinedButtonColors(
                                contentColor = JathrPrimary
                            )
                    ) {
                        Text("رجوع")
                    }
                }
            }
        }
    }
}

// Shared appointment card
@Composable
internal fun AppointmentUiCard(
    title: String = "",
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            AppointmentUiBorder
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    color = AppointmentUiDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                HorizontalDivider(
                    color = AppointmentUiBorder
                )
            }

            content()
        }
    }
}

// Shared information row
@Composable
internal fun AppointmentUiInfo(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = AppointmentUiMuted,
            fontSize = 13.sp,
            modifier = Modifier.weight(0.4f)
        )

        Text(
            text = value,
            color = AppointmentUiDark,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            modifier = Modifier.weight(0.6f)
        )
    }
}

// Primary action button
@Composable
internal fun AppointmentUiButton(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = JathrPrimary,
            contentColor = Color.White
        )
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

// Appointment status label
internal fun appointmentStatusLabel(
    status: String
): String {
    return when (status.uppercase()) {
        "CONFIRMED" -> "مؤكد"
        "COMPLETED" -> "مكتمل"
        "CANCELLED" -> "ملغي"
        "PENDING" -> "قيد الانتظار"
        else -> status
    }
}

// Payment status label
internal fun appointmentPaymentLabel(
    status: String
): String {
    return when (status.uppercase()) {
        "PAID" -> "مدفوع"
        "PENDING" -> "بانتظار الدفع"
        "FAILED" -> "فشل الدفع"
        "REFUNDED" -> "تم استرداد المبلغ"
        else -> status
    }
}

// Appointment status badge
@Composable
internal fun AppointmentUiStatus(
    status: String
) {
    val background = when (status.uppercase()) {
        "CANCELLED" -> Color(0xFFFCE8E6)
        "COMPLETED" -> Color(0xFFEDE5F4)
        "CONFIRMED" -> Color(0xFFE3F2E8)
        else -> Color(0xFFFFF3E0)
    }

    val textColor = when (status.uppercase()) {
        "CANCELLED" -> AppointmentUiDanger
        "COMPLETED" -> JathrPrimary
        "CONFIRMED" -> AppointmentUiGreen
        else -> AppointmentUiMuted
    }

    Surface(
        color = background,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = appointmentStatusLabel(status),
            color = textColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            )
        )
    }
}

// Loading state
@Composable
internal fun AppointmentUiLoading() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = JathrPrimary
        )
    }
}

// Empty or unavailable appointment
@Composable
internal fun AppointmentUiEmpty(
    message: String = "الموعد غير متاح"
) {
    AppointmentUiCard {
        Text(
            text = message,
            color = AppointmentUiMuted,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(16.dp)
        )
    }
}
