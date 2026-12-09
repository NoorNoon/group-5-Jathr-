package com.example.jather.data

import com.example.jather.ui.screens.AppointmentItemData
import com.example.jather.ui.screens.NextAppointmentData
import com.example.jather.ui.screens.PendingFollowUpData
import com.example.jather.ui.screens.ProgressOverviewData
import com.example.jather.ui.screens.SpecialistNoteData
import com.example.jather.ui.screens.WeightProgressData

/** Demo Mode only: the same demo people as DemoData, and the client note comes from the plan the specialist published. */
object DemoHomeData {

    const val START_WEIGHT = 74.0
    const val GOAL_WEIGHT = 66.0

    fun client(): ClientHomeData {
        val planNotes = PlanRepository.latestPublishedPlanFor(DemoData.CURRENT_CLIENT_ID)?.notes.orEmpty()
        return ClientHomeData(
            nextAppointment = NextAppointmentData(
                id = "2041",
                specialistName = DemoData.SPECIALIST_NAME,
                specialistRole = "أخصائية تغذية علاجية",
                dateText = "الأحد، ٢٢ نوفمبر",
                timeText = "٤:٠٠ م",
                statusText = "مؤكد"
            ),
            weightProgress = WeightProgressData(
                currentWeight = "٧٠٫٢ كجم",
                adherenceText = "الالتزام ٩٠٪ هذا الأسبوع",
                progressPercentText = "٤٨٪ من الطريق",
                progressFraction = 0.48f,
                startWeightText = "البداية ٧٤ كجم",
                lostWeightText = "خسرتِ ٣٫٨ من ٨ كجم",
                goalWeightText = "الهدف ٦٦ كجم"
            ),
            latestNote = SpecialistNoteData(
                specialistName = DemoData.SPECIALIST_NAME,
                timeText = "أمس، ٥:١٠ م",
                noteText = planNotes.ifEmpty { "أحسنتِ هذا الأسبوع، استمري على الخطة." }
            ),
            progressOverview = ProgressOverviewData(
                weeklyChange = "-٠٫٧",
                weeksCount = "٢",
                adherencePercent = "٩٠٪"
            )
        )
    }

    fun specialist() = SpecialistHomeData(
        todayAppointments = listOf(
            AppointmentItemData("1", DemoData.clientName(4), "متابعة · زيادة الوزن", "٤:٠٠ م", "مؤكد"),
            AppointmentItemData("2", DemoData.clientName(3), "مراجعة الخطة", "٥:١٥ م", "مؤكد"),
            AppointmentItemData("3", DemoData.clientName(6), "استشارة أولى", "٧:٠٠ م", "بانتظار الدفع")
        ),
        pendingFollowUps = listOf(
            PendingFollowUpData("1", DemoData.clientName(5), "الوزن ٦٤٫٥ كجم · الالتزام ٧٠٪"),
            PendingFollowUpData("2", DemoData.clientName(2), "الوزن ٧٠٫٢ كجم · الالتزام ٩٠٪")
        ),
        activeClientsCount = DemoData.clients.size
    )
}
