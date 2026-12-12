
package com.example.jather.data

import com.example.jather.ui.screens.AppointmentItemData
import com.example.jather.ui.screens.NextAppointmentData
import com.example.jather.ui.screens.PendingFollowUpData
import com.example.jather.ui.screens.ProgressOverviewData
import com.example.jather.ui.screens.SpecialistNoteData
import com.example.jather.ui.screens.WeightProgressData
import com.example.jather.data.local.AppointmentEntity
import java.util.Calendar

/** What the client home shows that comes from other features. */
data class ClientHomeData(
    val nextAppointment: NextAppointmentData = NextAppointmentData(),
    val weightProgress: WeightProgressData = WeightProgressData(),
    val latestNote: SpecialistNoteData = SpecialistNoteData(),
    val progressOverview: ProgressOverviewData = ProgressOverviewData()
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
class HomeRepository {

    suspend fun loadClientHome(
        clientId: String,
        demo: Boolean
    ): ClientHomeData {

        if (demo) return DemoHomeData.client()

        // Appointments - Haya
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

        // TODO: logic - weightProgress and progressOverview:
        // query the weekly follow-ups table (Sarah Almarzoqi)

        // TODO: logic - latestNote:
        // query the published nutrition plan (Lara)

        return ClientHomeData(
            nextAppointment = nextAppointmentData
        )
    }

    suspend fun loadSpecialistHome(
        specialistId: String,
        demo: Boolean
    ): SpecialistHomeData {

        if (demo) return DemoHomeData.specialist()

        // Appointments - Haya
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

        // TODO: logic - pendingFollowUps:
        // query the weekly follow-ups table (Sarah Almarzoqi)

        // TODO: logic - activeClientsCount:
        // count the specialist's active clients

        return SpecialistHomeData(
            todayAppointments = todayAppointments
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
