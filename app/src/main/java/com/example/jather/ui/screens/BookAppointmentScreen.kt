
package com.example.jather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jather.navigation.Screen
import com.example.jather.ui.components.JathrBottomBar
import com.example.jather.data.DemoData
import com.example.jather.data.AppointmentDraft
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.BookingCheckoutStore
import com.example.jather.data.currentUserId
import java.util.Calendar

// Local Color Palette
private val DarkPurple = Color(0xFF3B2A50)
private val PrimaryPurple = Color(0xFF6B4E8C)
private val LightLavender = Color(0xFFEDE5F4)
private val ScreenBackground = Color(0xFFF7F3FA)
private val BorderColor = Color(0xFFD9CCE6)
private val MainText = Color(0xFF2B2235)
private val SecondaryText = Color(0xFF7A7085)

data class Specialist(
    val id: String,
    val name: String,
    val title: String,
    val rating: String,
    val avatarEmoji: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookAppointmentScreen(navController: NavController) {

    val clientId = currentUserId()
    val isDemo = clientId == "demo_client_uid"

    val demoSpecialists = remember {
        listOf(
            Specialist(
                "1",
                DemoData.SPECIALIST_NAME,
                "أخصائية تغذية علاجية",
                "⭐ 4.9",
                "👩‍⚕️"
            ),
            Specialist(
                "2",
                "د. خالد العمري",
                "مستشار سمنة وزيادة وزن",
                "⭐ 4.8",
                "👨‍⚕️"
            ),
            Specialist(
                "3",
                "أ. نورة الفالح",
                "أخصائية تغذية رياضية",
                "⭐ 4.9",
                "🥗"
            )
        )
    }

    var registeredSpecialists by remember {
        mutableStateOf<List<Specialist>>(emptyList())
    }

    var isLoading by remember(clientId) {
        mutableStateOf(!isDemo)
    }

    LaunchedEffect(clientId) {
        if (!isDemo) {
            AppointmentRepository
                .observeRegisteredSpecialists()
                .collect { users ->

                    registeredSpecialists = users.map { user ->

                        val profile =
                            AppointmentRepository
                                .getSpecialistProfile(user.uid)

                        Specialist(
                            id = user.uid,
                            name = user.name,
                            title = profile?.specialty
                                ?.takeIf { it.isNotBlank() }
                                ?: "أخصائي تغذية",
                            rating = "",
                            avatarEmoji = "🩺"
                        )
                    }

                    isLoading = false
                }
        }
    }

    val specialists = if (isDemo) {
        demoSpecialists
    } else {
        registeredSpecialists
    }

    // Generate the next five dates dynamically
    val dates = remember {
        generateBookingDates()
    }

    val timeSlots = remember {
        listOf(
            "04:00 مساءً",
            "05:00 مساءً",
            "06:30 مساءً",
            "08:00 مساءً",
            "09:00 مساءً"
        )
    }

    val consultationTypes = remember {
        listOf(
            "استشارة فيديو مباشرة",
            "محادثة صوتية",
            "محادثة نصية (شات)"
        )
    }

    var selectedSpecialistId by remember(clientId) {
        mutableStateOf(if (isDemo) "1" else "")
    }

    LaunchedEffect(specialists) {
        if (specialists.none {
                it.id == selectedSpecialistId
            }) {
            selectedSpecialistId =
                specialists.firstOrNull()?.id ?: ""
        }
    }

    val selectedSpecialist = specialists.find {
        it.id == selectedSpecialistId
    }

    var selectedDate by remember {
        mutableStateOf(dates[1])
    }

    var selectedTimeSlot by remember {
        mutableStateOf(timeSlots[1])
    }

    var selectedType by remember {
        mutableStateOf(consultationTypes[0])
    }

    var notes by remember {
        mutableStateOf("")
    }

    val isValidAppointment = isFutureBooking(
        selectedDate,
        selectedTimeSlot
    )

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
                verticalArrangement =
                    Arrangement.spacedBy(20.dp)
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
                                text = "جذر",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )

                            IconButton(
                                onClick = {
                                    navController.popBackStack()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.CenterStart)
                            ) {
                                Text(
                                    text = "→",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "حجز موعد استشارة",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = "اختر الأخصائي، نوع الجلسة، والوقت المناسب لتقديم الرعاية المخصصة لك",
                            fontSize = 12.sp,
                            color = SecondaryText,
                            lineHeight = 16.sp
                        )
                    }
                }

                // 1. Specialist Selection
                item {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "1. اختر أخصائي التغذية",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = PrimaryPurple
                                )
                            }
                        } else if (specialists.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = LightLavender
                                )
                            ) {
                                Text(
                                    text = "لا يوجد أخصائيون مسجلون حالياً",
                                    modifier = Modifier.padding(16.dp),
                                    fontSize = 14.sp,
                                    color = SecondaryText
                                )
                            }
                        }

                        specialists.forEach { specialist ->

                            val isSelected =
                                selectedSpecialistId == specialist.id

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        if (isSelected) 2.5.dp else 1.dp,
                                        if (isSelected)
                                            PrimaryPurple
                                        else
                                            BorderColor,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        selectedSpecialistId =
                                            specialist.id
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        if (isSelected)
                                            LightLavender
                                        else
                                            Color.White
                                ),
                                elevation =
                                    CardDefaults.cardElevation(
                                        defaultElevation =
                                            if (isSelected)
                                                3.dp
                                            else
                                                1.dp
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(LightLavender),
                                        contentAlignment =
                                            Alignment.Center
                                    ) {
                                        Text(
                                            specialist.avatarEmoji,
                                            fontSize = 24.sp
                                        )
                                    }

                                    Spacer(
                                        modifier = Modifier.width(12.dp)
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = specialist.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color =
                                                if (isSelected)
                                                    DarkPurple
                                                else
                                                    MainText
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
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "2. نوع الاستشارة",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        LazyRow(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            items(consultationTypes) { type ->

                                val isSelected =
                                    selectedType == type

                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedType = type
                                    },
                                    label = {
                                        Text(
                                            type,
                                            fontSize = 13.sp
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors =
                                        FilterChipDefaults.filterChipColors(
                                            selectedContainerColor =
                                                PrimaryPurple,
                                            selectedLabelColor =
                                                Color.White,
                                            containerColor =
                                                LightLavender,
                                            labelColor =
                                                MainText
                                        )
                                )
                            }
                        }
                    }
                }

                // 3. Date Selection
                item {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "3. اختر التاريخ",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        LazyRow(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            items(dates) { dateText ->

                                val isSelected =
                                    selectedDate == dateText

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected)
                                                PrimaryPurple
                                            else
                                                LightLavender
                                        )
                                        .clickable {
                                            selectedDate = dateText
                                        }
                                        .padding(
                                            horizontal = 14.dp,
                                            vertical = 10.dp
                                        )
                                ) {
                                    Text(
                                        text = dateText,
                                        fontSize = 13.sp,
                                        fontWeight =
                                            if (isSelected)
                                                FontWeight.Bold
                                            else
                                                FontWeight.Normal,
                                        color =
                                            if (isSelected)
                                                Color.White
                                            else
                                                MainText
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Time Selection
                item {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "4. اختر الوقت المتاح",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )

                        timeSlots.chunked(3).forEach { slots ->

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                slots.forEach { slot ->

                                    val isSelected =
                                        selectedTimeSlot == slot

                                    val isAvailable =
                                        isFutureBooking(
                                            selectedDate,
                                            slot
                                        )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                if (isSelected) 2.dp else 1.dp,
                                                if (isSelected)
                                                    PrimaryPurple
                                                else
                                                    BorderColor,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .background(
                                                if (!isAvailable)
                                                    Color(0xFFE5E5E5)
                                                else if (isSelected)
                                                    PrimaryPurple
                                                else
                                                    Color.White
                                            )
                                            .clickable(
                                                enabled = isAvailable
                                            ) {
                                                selectedTimeSlot = slot
                                            }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = slot,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color =
                                                if (!isAvailable)
                                                    SecondaryText
                                                else if (isSelected)
                                                    Color.White
                                                else
                                                    MainText
                                        )
                                    }
                                }

                                repeat(3 - slots.size) {
                                    Spacer(
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (!isValidAppointment) {
                            Text(
                                text = "يرجى اختيار موعد لم يمر وقته",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // 5. Notes / Reason
                item {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "5. ملاحظات أو سبب الاستشارة (اختياري)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = {
                                notes = it
                            },
                            placeholder = {
                                Text(
                                    text = "مثال: متابعة نظام تخسيس، حساسية من بعض الأطعمة...",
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
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    LightLavender.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ملخص الموعد المحدد:",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )

                                val specName =
                                    selectedSpecialist?.name
                                        ?: "لم يتم اختيار أخصائي"

                                Text(
                                    text = "• $specName - $selectedType",
                                    fontSize = 13.sp,
                                    color = MainText
                                )

                                Text(
                                    text = "• الموعد: $selectedDate - $selectedTimeSlot",
                                    fontSize = 13.sp,
                                    color = MainText
                                )

                                Text(
                                    text = "• القيمة: 150 ريال سعودي",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )
                            }
                        }

                        Button(
                            enabled =
                                !isLoading &&
                                        selectedSpecialist != null &&
                                        isValidAppointment,
                            onClick = {

                                val specialist = selectedSpecialist

                                if (
                                    specialist != null &&
                                    isFutureBooking(
                                        selectedDate,
                                        selectedTimeSlot
                                    )
                                ) {
                                    val draft = AppointmentDraft(
                                        specialistId =
                                            specialist.id,
                                        specialistName =
                                            specialist.name,
                                        sessionType =
                                            selectedType,
                                        appointmentDate =
                                            selectedDate,
                                        appointmentTime =
                                            selectedTimeSlot,
                                        notes =
                                            notes,
                                        price =
                                            150.0
                                    )

                                    BookingCheckoutStore
                                        .selectAppointmentDraft(draft)

                                    navController.navigate(
                                        Screen.Payment.route
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryPurple
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "الانتقال إلى تفاصيل الدفع",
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

// Arabic month names
private val bookingMonths = listOf(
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

// Generate dates starting from today
private fun generateBookingDates(): List<String> {

    val calendar = Calendar.getInstance()

    return List(5) {

        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val month = bookingMonths[
            calendar.get(Calendar.MONTH)
        ]

        val year = calendar.get(Calendar.YEAR)

        val date = "$day $month $year"

        calendar.add(Calendar.DAY_OF_MONTH, 1)

        date
    }
}

// Prevent booking appointments in the past
private fun isFutureBooking(
    date: String,
    time: String
): Boolean {

    val dateParts = date.trim().split(" ")

    if (dateParts.size != 3) {
        return false
    }

    val day = dateParts[0].toIntOrNull()
        ?: return false

    val month = bookingMonths.indexOf(dateParts[1])

    if (month < 0) {
        return false
    }

    val year = dateParts[2].toIntOrNull()
        ?: return false

    val timeMatch = Regex(
        "(\\d{1,2}):(\\d{2})"
    ).find(time) ?: return false

    var hour = timeMatch.groupValues[1].toIntOrNull()
        ?: return false

    val minute = timeMatch.groupValues[2].toIntOrNull()
        ?: return false

    if (time.contains("مساء")) {
        hour = hour % 12 + 12
    } else if (time.contains("صباح")) {
        hour %= 12
    }

    return runCatching {

        val calendar = Calendar.getInstance().apply {
            clear()
            isLenient = false
            set(year, month, day, hour, minute, 0)
        }

        calendar.timeInMillis > System.currentTimeMillis()

    }.getOrDefault(false)
}
