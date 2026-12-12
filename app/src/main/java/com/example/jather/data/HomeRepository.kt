package com.example.jather.data

import com.example.jather.ui.screens.AppointmentItemData
import com.example.jather.ui.screens.NextAppointmentData
import com.example.jather.ui.screens.PendingFollowUpData
import com.example.jather.ui.screens.ProgressOverviewData
import com.example.jather.ui.screens.SpecialistNoteData
import com.example.jather.ui.screens.WeightProgressData
import com.example.jather.data.local.AppointmentEntity
import com.example.jather.data.local.FollowUpDao
import com.example.jather.data.local.UserDetailsDao
import com.example.jather.ui.screens.toArabicNumber
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar

/** What the client home shows that comes from other features. */
data class ClientHomeData(
    val nextAppointment: NextAppointmentData = NextAppointmentData(),
    val weightProgress: WeightProgressData = WeightProgressData(),
    val latestNote: SpecialistNoteData = SpecialistNoteData(),
    val progressOverview: ProgressOverviewData = ProgressOverviewData(),
    /** The weight of the first weekly follow-up; the card uses it to show the change. */
    val startWeightKg: Double? = null
)

/** What the specialist home shows that comes from other features. */
data class SpecialistHomeData(
    val todayAppointments: List<AppointmentItemData> = emptyList(),
    val pendingFollowUps: List<PendingFollowUpData> = emptyList(),
    val activeClientsCount: Int = 0
)

/**
 * Where the Home screen gets the data that belongs to OTHER features.
 *
 * - appointments (Haya): nextAppointment, todayAppointments
 * - weekly follow-ups (Sarah M.): weightProgress, progressOverview, pendingFollowUps
 * - nutrition plans (Lara): latestNote
 * - clients (specialist side): activeClientsCount
 *
 * Demo Mode uses DemoHomeData.
 */
class HomeRepository(
    private val followUpDao: FollowUpDao? = null,
    private val userDetailsDao: UserDetailsDao? = null
) {

    suspend fun loadClientHome(
        clientId: String,
        demo: Boolean,
        userId: String = clientId
    ): ClientHomeData {

        // Appointments - Haya: the same schedule data in Demo Mode and for real accounts.
        val now = System.currentTimeMillis()

        val appointments =
            AppointmentRepository.getClientAppointments(clientId)

        // Find the nearest upcoming confirmed appointment.
        val nextAppointment = appointments
            .filter { appointment ->
                appointment.appointmentStatus == "CONFIRMED"
            }
            .mapNotNull { appointment ->
                homeAppointmentMillis(appointment)?.let { time ->
                    appointment to time
                }
            }
            .filter { (_, time) ->
                time >= now
            }
            .minByOrNull { (_, time) ->
                time
            }
            ?.first

        val nextAppointmentData = nextAppointment?.let {

            val specialistProfile =
                AppointmentRepository.getSpecialistProfile(
                    it.specialistId
                )

            NextAppointmentData(
                id = it.id,
                specialistName = it.specialistName,
                specialistRole = specialistProfile?.specialty
                    ?.takeIf { specialty ->
                        specialty.isNotBlank()
                    } ?: "أخصائي تغذية",
                dateText = it.appointmentDate,
                timeText = it.appointmentTime,
                statusText = homeAppointmentStatus(
                    it.appointmentStatus
                )
            )
        } ?: NextAppointmentData()

        // Demo Mode: weight, note and progress are demo data, the appointment comes from the schedule.
        if (demo) return DemoHomeData.client().copy(nextAppointment = nextAppointmentData)

        // Weekly follow-ups (Sarah M.) and the profile: start weight and goal for the weight card.
        val startWeight = followUpDao
            ?.observeFollowUps(userId)
            ?.first()
            ?.lastOrNull()
            ?.weightKg

        val goal = userDetailsDao?.getDetails(userId)?.goal.orEmpty()

        val weightProgress = WeightProgressData(
            startWeightText = startWeight
                ?.let { "البداية " + toArabicNumber(it) + " كجم" }
                .orEmpty(),
            goalWeightText = if (goal.isNotBlank()) "الهدف: $goal" else ""
        )

        // Nutrition plans (Lara): the note of the latest published plan.
        val latestNote = latestPlanNote(
            userId = userId,
            specialistName = appointments
                .firstOrNull { it.specialistName.isNotBlank() }
                ?.specialistName
        )

        return ClientHomeData(
            nextAppointment = nextAppointmentData,
            weightProgress = weightProgress,
            latestNote = latestNote,
            startWeightKg = startWeight
        )
    }

    /** The note written in the latest published plan of this client, or an empty note. */
    private suspend fun latestPlanNote(
        userId: String,
        specialistName: String?
    ): SpecialistNoteData {
        val planClientId = PlanRepository.clientIdForUser(userId) ?: return SpecialistNoteData()

        // The plans are loaded in the background when the app starts.
        withTimeoutOrNull(2000) { PlanRepository.isLoaded.first { it } }

        val plan = PlanRepository.latestPublishedPlanFor(planClientId)
            ?: return SpecialistNoteData()
        if (plan.notes.isBlank()) return SpecialistNoteData()

        return SpecialistNoteData(
            specialistName = specialistName?.takeIf { it.isNotBlank() } ?: "الأخصائي",
            timeText = "خطة الأسبوع " + toArabicNumber(plan.week.toDouble()).substringBefore('\u066B'),
            noteText = plan.notes
        )
    }

    suspend fun loadSpecialistHome(
        specialistId: String,
        demo: Boolean
    ): SpecialistHomeData {

        // Appointments - Haya: the same schedule data in Demo Mode and for real accounts.
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startOfToday = today.timeInMillis

        val startOfTomorrow = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis

        val appointments =
            AppointmentRepository.getSpecialistAppointments(
                specialistId
            )

        // Load today's appointments and sort them by time.
        val todayAppointments = appointments
            .mapNotNull { appointment ->
                homeAppointmentMillis(appointment)?.let { time ->
                    appointment to time
                }
            }
            .filter { (_, time) ->
                time >= startOfToday &&
                        time < startOfTomorrow
            }
            .sortedBy { (_, time) ->
                time
            }
            .map { (appointment, _) ->

                val clientName =
                    AppointmentRepository.getClientName(
                        appointment.clientId
                    )

                AppointmentItemData(
                    id = appointment.id,
                    clientName = clientName,
                    serviceType = appointment.sessionType,
                    timeText = appointment.appointmentTime,
                    statusText = homeAppointmentStatus(
                        appointment.appointmentStatus
                    )
                )
            }

        // Active clients count calculated dynamically from actual Room appointments
        val activeClientsCount = if (demo) {
            DemoData.clients.size
        } else {
            appointments.map { it.clientId }.distinct().size
        }

        // Demo Mode: the follow-ups are demo data, today's appointments come from the schedule.
        if (demo) return DemoHomeData.specialist().copy(todayAppointments = todayAppointments)

        return SpecialistHomeData(
            todayAppointments = todayAppointments,
            activeClientsCount = activeClientsCount
        )
    }
}

// Arabic month names used by the booking screen.
private val homeAppointmentMonths = listOf(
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

// English month names for supported date formats.
private val homeAppointmentEnglishMonths = listOf(
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December"
)

// Convert appointment date and time to milliseconds.
private fun homeAppointmentMillis(
    appointment: AppointmentEntity
): Long? {

    val dateMatch = Regex(
        "(\\d{1,2})\\s+([^\\s،]+)\\s+(\\d{4})"
    ).find(appointment.appointmentDate)
        ?: return null

    val day = dateMatch.groupValues[1].toIntOrNull()
        ?: return null

    val monthName = dateMatch.groupValues[2]

    val arabicMonth =
        homeAppointmentMonths.indexOf(monthName)

    val month = if (arabicMonth >= 0) {
        arabicMonth
    } else {
        homeAppointmentEnglishMonths.indexOfFirst {
            it.equals(monthName, ignoreCase = true)
        }
    }

    if (month < 0) return null

    val year = dateMatch.groupValues[3].toIntOrNull()
        ?: return null

    val timeMatch = Regex(
        "(\\d{1,2}):(\\d{2})"
    ).find(appointment.appointmentTime)
        ?: return null

    var hour = timeMatch.groupValues[1].toIntOrNull()
        ?: return null

    val minute = timeMatch.groupValues[2].toIntOrNull()
        ?: return null

    val timeText = appointment.appointmentTime

    val isPm = timeText.contains("مساء") ||
            timeText.contains("PM", ignoreCase = true)

    val isAm = timeText.contains("صباح") ||
            timeText.contains("AM", ignoreCase = true)

    if (isPm || isAm) {
        if (hour !in 1..12) return null

        hour = if (isPm) {
            hour % 12 + 12
        } else {
            hour % 12
        }
    }

    if (hour !in 0..23 || minute !in 0..59) {
        return null
    }

    return runCatching {
        Calendar.getInstance().apply {
            clear()
            isLenient = false
            set(year, month, day, hour, minute, 0)
        }.timeInMillis
    }.getOrNull()
}

// Convert appointment status to readable Arabic text.
private fun homeAppointmentStatus(
    status: String
): String {
    return when (status.uppercase()) {
        "CONFIRMED" -> "مؤكد"
        "COMPLETED" -> "مكتمل"
        "CANCELLED" -> "ملغي"
        else -> status
    }
}
