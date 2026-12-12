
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jather.navigation.Screen
import com.example.jather.navigation.SessionRole
import com.example.jather.ui.components.JathrScaffold
import com.example.jather.ui.theme.JathrPrimary
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.currentUserId
import com.example.jather.data.local.AppointmentEntity
import java.util.Calendar
import java.util.Locale

private val AppointmentsBackground = Color(0xFFF7F3FA)
private val AppointmentsDark = Color(0xFF3B2A50)
private val AppointmentsMuted = Color(0xFF7A7085)
private val AppointmentsBorder = Color(0xFFD9CCE6)
private val AppointmentsLavender = Color(0xFFEDE5F4)
private val AppointmentsGreen = Color(0xFF2E7D4F)

@Composable
fun AppointmentsScreen(navController: NavController) {

    var selectedTab by remember {
        mutableStateOf("القادمة")
    }

    val repository = AppointmentRepository
    val isSpecialist = SessionRole.isSpecialist
    val userId = currentUserId()

    val isLoaded by repository.isLoaded.collectAsState()

    // Load appointments according to the current account
    val appointmentsFlow = remember(userId, isSpecialist) {
        repository.observeCurrentUserAppointments()
    }

    val appointments by appointmentsFlow.collectAsState(
        initial = emptyList()
    )

    val now = System.currentTimeMillis()

    // Confirmed future appointments
    val upcoming = appointments.filter {
        it.appointmentStatus == "CONFIRMED" &&
                appointmentMillis(it)?.let { time ->
                    time >= now
                } == true
    }.sortedBy {
        appointmentMillis(it)
    }

    // Completed, cancelled and past appointments
    val previous = appointments.filter {

        it.appointmentStatus == "COMPLETED" ||
                it.appointmentStatus == "CANCELLED" ||
                (
                        it.appointmentStatus == "CONFIRMED" &&
                                appointmentMillis(it)?.let { time ->
                                    time < now
                                } == true
                        )

    }.sortedByDescending {
        appointmentMillis(it) ?: it.createdAt
    }

    // Confirmed appointments with an incomplete date
    val undated = appointments.filter {
        it.appointmentStatus == "CONFIRMED" &&
                appointmentMillis(it) == null
    }

    val displayed = if (selectedTab == "القادمة") {
        upcoming + undated
    } else {
        previous
    }

    // Retrieve client names for the specialist account
    var clientNames by remember(userId, isSpecialist) {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    LaunchedEffect(appointments, isSpecialist, userId) {

        if (isSpecialist) {

            val names = mutableMapOf<String, String>()

            appointments
                .map { it.clientId }
                .distinct()
                .forEach { clientId ->

                    names[clientId] =
                        repository.getClientName(clientId)
                }

            clientNames = names

        } else {

            clientNames = emptyMap()
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {

        JathrScaffold(
            title = "مواعيدي",
            navController = navController,
            showBackButton = false,
            showBottomBar = true,
            showTopBar = false
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppointmentsBackground)
                    .padding(innerPadding)
            ) {

                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppointmentsLavender)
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
                        text = "مواعيدي",
                        color = AppointmentsDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )

                    Text(
                        text = if (isSpecialist) {
                            "تابع مواعيدك وجلساتك مع العملاء"
                        } else {
                            "تابع مواعيدك وجلساتك مع أخصائي التغذية"
                        },
                        color = AppointmentsMuted,
                        fontSize = 13.sp
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    // Summary cards
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        AppointmentSummaryCard(
                            title = "المواعيد القادمة",
                            count = (
                                    upcoming.size + undated.size
                                    ).toString(),
                            modifier = Modifier.weight(1f)
                        )

                        AppointmentSummaryCard(
                            title = "المواعيد السابقة",
                            count = previous.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Tabs
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        listOf(
                            "القادمة",
                            "السابقة"
                        ).forEach { tab ->

                            val isSelected =
                                selectedTab == tab

                            Button(
                                onClick = {
                                    selectedTab = tab
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor =
                                            if (isSelected)
                                                JathrPrimary
                                            else
                                                Color.White,
                                        contentColor =
                                            if (isSelected)
                                                Color.White
                                            else
                                                JathrPrimary
                                    )
                            ) {

                                Text(
                                    text = tab,
                                    fontWeight =
                                        FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Text(
                        text = if (selectedTab == "القادمة") {
                            "المواعيد القادمة"
                        } else {
                            "المواعيد السابقة"
                        },
                        color = AppointmentsDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (!isLoaded) {

                        AppointmentUiLoading()

                    } else {

                        // Empty state
                        if (displayed.isEmpty()) {

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {

                                Text(
                                    text =
                                        if (selectedTab == "القادمة")
                                            "لا توجد مواعيد قادمة"
                                        else
                                            "لا توجد مواعيد سابقة حتى الآن",
                                    color = AppointmentsMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(30.dp)
                                )
                            }
                        }

                        if (
                            selectedTab == "القادمة" &&
                            undated.isNotEmpty()
                        ) {

                            Text(
                                text = "توجد مواعيد تحتاج إلى تحديد التاريخ الكامل",
                                color = AppointmentsMuted,
                                fontSize = 12.sp
                            )
                        }

                        // Display appointments saved in Room
                        displayed.forEach { appointment ->

                            key(appointment.id) {

                                RoomAppointmentCard(
                                    appointment = appointment,
                                    isSpecialist = isSpecialist,
                                    clientName =
                                        clientNames[
                                            appointment.clientId
                                        ] ?: "عميل",
                                    navController = navController
                                )
                            }
                        }
                    }
                }

                // Booking button for clients only
                if (!isSpecialist) {

                    Button(
                        onClick = {

                            navController.navigate(
                                Screen.BookAppointment.route
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 12.dp
                            )
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JathrPrimary
                        )
                    ) {

                        Text(
                            text = "حجز موعد جديد",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// Appointment card using the existing design
@Composable
private fun RoomAppointmentCard(
    appointment: AppointmentEntity,
    isSpecialist: Boolean,
    clientName: String,
    navController: NavController
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            AppointmentsBorder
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = if (isSpecialist) {
                        "استشارة مع $clientName"
                    } else {
                        "استشارة مع ${appointment.specialistName}"
                    },
                    color = AppointmentsDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )

                AppointmentPaymentBadge(
                    paymentStatus = appointment.paymentStatus
                )
            }

            // Appointment status
            AppointmentUiStatus(
                status = appointment.appointmentStatus
            )

            HorizontalDivider(
                color = AppointmentsBorder
            )

            AppointmentDetailRow(
                "التاريخ",
                appointment.appointmentDate
            )

            AppointmentDetailRow(
                "الوقت",
                appointment.appointmentTime
            )

            AppointmentDetailRow(
                "نوع الجلسة",
                appointment.sessionType
            )

            HorizontalDivider(
                color = AppointmentsBorder
            )

            // Appointment details
            AppointmentUiButton(
                label = "تفاصيل الموعد"
            ) {

                navController.navigate(
                    "shared_appointment_details/${appointment.id}"
                )
            }

            // Actions for completed appointments
            if (
                appointment.appointmentStatus == "COMPLETED"
            ) {

                if (isSpecialist) {

                    AppointmentListAction(
                        label = if (
                            appointment.sessionSummary.isBlank()
                        ) {
                            "كتابة ملخص الجلسة"
                        } else {
                            "عرض وتعديل ملخص الجلسة"
                        }
                    ) {

                        navController.navigate(
                            "shared_session_summary/${appointment.id}"
                        )
                    }

                    if (appointment.rating != null) {

                        AppointmentListAction(
                            label = "عرض تقييم العميل"
                        ) {

                            navController.navigate(
                                "shared_session_rating/${appointment.id}"
                            )
                        }

                        Text(
                            text = "تقييم العميل: ${appointment.rating} من 5 ★",
                            color = AppointmentsGreen,
                            fontSize = 13.sp
                        )

                    } else {

                        Text(
                            text = "لم يقيّم العميل الجلسة بعد",
                            color = AppointmentsMuted,
                            fontSize = 12.sp
                        )
                    }

                } else {

                    // Client rating
                    AppointmentListAction(
                        label = if (appointment.rating == null) {
                            "تقييم الجلسة"
                        } else {
                            "عرض وتعديل التقييم"
                        }
                    ) {

                        navController.navigate(
                            "shared_session_rating/${appointment.id}"
                        )
                    }

                    // Client can read the saved summary
                    if (
                        appointment.sessionSummary.isNotBlank()
                    ) {

                        AppointmentListAction(
                            label = "عرض ملخص الجلسة"
                        ) {

                            navController.navigate(
                                "shared_session_summary/${appointment.id}"
                            )
                        }

                    } else {

                        Text(
                            text = "ملخص الجلسة غير متاح بعد",
                            color = AppointmentsMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

// Secondary action button
@Composable
private fun AppointmentListAction(
    label: String,
    onClick: () -> Unit
) {

    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            JathrPrimary
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = JathrPrimary
        )
    ) {

        Text(
            text = label,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        )
    }
}

// Payment status badge
@Composable
private fun AppointmentPaymentBadge(
    paymentStatus: String
) {

    val background = when (paymentStatus) {

        "PAID" -> Color(0xFFE3F2E8)

        "FAILED" -> Color(0xFFFCE8E8)

        "PENDING" -> Color(0xFFFFF3DF)

        else -> AppointmentsLavender
    }

    val textColor = when (paymentStatus) {

        "PAID" -> AppointmentsGreen

        "FAILED" -> Color(0xFFB3261E)

        "PENDING" -> Color(0xFF9A6700)

        else -> JathrPrimary
    }

    Surface(
        color = background,
        shape = RoundedCornerShape(50)
    ) {

        Text(
            text = appointmentPaymentLabel(paymentStatus),
            color = textColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            )
        )
    }
}

@Composable
private fun AppointmentSummaryCard(
    title: String,
    count: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            AppointmentsBorder
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = title,
                color = AppointmentsMuted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = count,
                color = JathrPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            )
        }
    }
}

@Composable
private fun AppointmentDetailRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(
            text = label,
            color = AppointmentsMuted,
            fontSize = 13.sp
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = value,
            color = AppointmentsDark,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// Convert appointment date and time to milliseconds.
// Calendar supports older Android versions.
private fun appointmentMillis(
    appointment: AppointmentEntity
): Long? {

    val date = appointment.appointmentDate

    val months = listOf(
        "يناير",
        "فبراير",
        "مارس",
        "أبريل",
        "مايو",
        "يونيو",
        "يوليو",
        "أغسطس",
        "سبتمبر",
        "أكتوبر",
        "نوفمبر",
        "ديسمبر"
    )

    val englishMonths = listOf(
        "JANUARY",
        "FEBRUARY",
        "MARCH",
        "APRIL",
        "MAY",
        "JUNE",
        "JULY",
        "AUGUST",
        "SEPTEMBER",
        "OCTOBER",
        "NOVEMBER",
        "DECEMBER"
    )

    val match = Regex(
        "(\\d{1,2})\\s+([^\\s،]+)\\s+(\\d{4})"
    ).find(date) ?: return null

    val day = match.groupValues[1].toIntOrNull()
        ?: return null

    val monthText = match.groupValues[2]

    val month = months.indexOf(monthText)
        .takeIf { it >= 0 }
        ?: englishMonths.indexOf(
            monthText.uppercase(Locale.ROOT)
        ).takeIf { it >= 0 }
        ?: return null

    val year = match.groupValues[3].toIntOrNull()
        ?: return null

    val time = Regex(
        "(\\d{1,2}):(\\d{2})"
    ).find(appointment.appointmentTime)
        ?: return null

    var hour = time.groupValues[1].toIntOrNull()
        ?: return null

    val minute = time.groupValues[2].toIntOrNull()
        ?: return null

    val timeText = appointment.appointmentTime

    if (
        timeText.contains("مساء") ||
        timeText.contains("PM", ignoreCase = true)
    ) {

        if (hour !in 1..12) return null

        hour = hour % 12 + 12

    } else if (
        timeText.contains("صباح") ||
        timeText.contains("AM", ignoreCase = true)
    ) {

        if (hour !in 1..12) return null

        hour %= 12
    }

    return runCatching {

        Calendar.getInstance().apply {

            clear()

            isLenient = false

            set(
                year,
                month,
                day,
                hour,
                minute,
                0
            )

        }.timeInMillis

    }.getOrNull()
}
