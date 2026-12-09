package com.example.jather.data

import com.example.jather.ui.screens.AppointmentItemData
import com.example.jather.ui.screens.NextAppointmentData
import com.example.jather.ui.screens.PendingFollowUpData
import com.example.jather.ui.screens.ProgressOverviewData
import com.example.jather.ui.screens.SpecialistNoteData
import com.example.jather.ui.screens.WeightProgressData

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
 * TO CONNECT YOUR FEATURE: replace the empty value in your function with a query to your own table
 * (the same way TaskRepository calls its DAO in Lecture 10). Only change the function of your own feature:
 *   - appointments (Haya):          nextAppointment, todayAppointments
 *   - weekly follow-ups (Sarah M.): weightProgress, progressOverview, pendingFollowUps
 *   - nutrition plans (Lara):       latestNote
 *   - clients (specialist side):    activeClientsCount
 * Demo Mode uses DemoHomeData, so it keeps working while the real tables are not ready.
 */
class HomeRepository {

    suspend fun loadClientHome(clientId: String, demo: Boolean): ClientHomeData {
        if (demo) return DemoHomeData.client()
        // TODO: logic - nextAppointment: query the appointments table (Haya)
        // TODO: logic - weightProgress and progressOverview: query the weekly follow-ups table (Sarah Almarzoqi)
        // TODO: logic - latestNote: query the published nutrition plan (Lara)
        return ClientHomeData()
    }

    suspend fun loadSpecialistHome(specialistId: String, demo: Boolean): SpecialistHomeData {
        if (demo) return DemoHomeData.specialist()
        // TODO: logic - todayAppointments: query the appointments table (Haya)
        // TODO: logic - pendingFollowUps: query the weekly follow-ups table (Sarah Almarzoqi)
        // TODO: logic - activeClientsCount: count the specialist's active clients
        return SpecialistHomeData()
    }
}
