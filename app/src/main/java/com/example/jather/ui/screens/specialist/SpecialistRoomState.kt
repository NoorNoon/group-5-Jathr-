package com.example.jather.ui.screens.specialist

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Text
import androidx.navigation.NavController
import com.example.jather.data.local.JathrDatabase
import com.example.jather.data.local.MedicalFile
import com.example.jather.ui.components.specialist.JathrScrollScreen
import kotlinx.coroutines.flow.Flow
import java.text.DateFormat
import java.util.Date

@Composable
internal fun careDatabase(): JathrDatabase {
    val context = LocalContext.current
    return remember(context) { JathrDatabase.getInstance(context) }
}

@Composable
internal fun <T> careState(vararg keys: Any, initial: T, load: () -> Flow<T>): State<T> =
    remember(*keys, calculation = load).collectAsState(initial)

@Composable
internal fun UnavailableCareRecord(navController: NavController, title: String) {
    JathrScrollScreen(navController = navController, title = title, subtitle = "",
        onBack = { navController.popBackStack() }, selectedBottomTab = 1) {
        Text("السجل غير متاح")
    }
}

internal const val PENDING_REVIEW = "بانتظار المراجعة"

internal fun MedicalFile.displayDate(): String =
    DateFormat.getDateInstance().format(Date(addedAt))

internal fun MedicalFile.open(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(Uri.parse(uri), mimeType)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(intent)
}

internal fun String?.orDash(): String = this?.takeIf { it.isNotBlank() } ?: "—"
