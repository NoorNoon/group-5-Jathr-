package com.example.jather.ui.screens.specialist

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.example.jather.data.currentUserId
import com.example.jather.data.local.MedicalFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.jather.navigation.Screen
import com.example.jather.ui.components.JathrBottomBar
import com.example.jather.ui.components.specialist.*

@Composable
fun ClientMedicalFilesScreen(navController: NavController) {
    val context = LocalContext.current
    val db = careDatabase()
    val dao = db.specialistCareDao()
    val clientId = currentUserId()
    val files by careState(dao, clientId, initial = emptyList()) { dao.observeFiles(clientId) }
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf("الكل") }
    var type by remember { mutableStateOf("نتائج التحليل") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scrollState: ScrollState = rememberScrollState()
    val categories = listOf("نتائج التحليل", "التقارير", "الوصفات")
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val selectedType = type
            busy = true
            message = null
            scope.launch {
                try {
                    withContext(Dispatchers.IO + NonCancellable) {
                        val resolver = context.contentResolver
                        val mimeType = resolver.getType(uri).orEmpty()
                        require(mimeType == "application/pdf" || mimeType.startsWith("image/"))
                        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                            ?: "ملف طبي"
                        val id = UUID.randomUUID().toString()
                        val directory = File(context.filesDir, "medical").apply { mkdirs() }
                        val destination = File(directory, id)
                        try {
                            requireNotNull(resolver.openInputStream(uri)).use { input ->
                                destination.outputStream().use { output ->
                                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                                    var total = 0
                                    while (true) {
                                        val count = input.read(buffer)
                                        if (count < 0) break
                                        total += count
                                        require(total <= 10 * 1024 * 1024)
                                        output.write(buffer, 0, count)
                                    }
                                    require(total > 0)
                                }
                            }
                            val savedUri = FileProvider.getUriForFile(
                                context, "${context.packageName}.medical-files", destination, name
                            )
                            dao.addFile(MedicalFile(id, clientId, name, selectedType, savedUri.toString(), mimeType))
                        } catch (error: Exception) {
                            destination.delete()
                            throw error
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    message = "تعذّر حفظ الملف. اختر صورة أو PDF بحجم لا يتجاوز ١٠ ميجابايت"
                } finally {
                    busy = false
                }
            }
        }
    }

    val shown = files.filter { filter == "الكل" || it.type == filter }

    SpecialistRtlScreen {
        Scaffold(
            containerColor = SpecialistScreenBg,
            bottomBar = {
                JathrBottomBar(navController)
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(bottom = 24.dp)
                ) {
                    JathrHeader(
                        title = "ملفاتي الطبية",
                        subtitle = "ارفع تحاليلك وتقاريرك ليطلع عليها أخصائيك",
                        onBack = { navController.popBackStack() }
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // صندوق الرفع المنقط
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    drawRoundRect(
                                        color = SpecialistPrimary,
                                        style = Stroke(
                                            width = 2.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                                        ),
                                        cornerRadius = CornerRadius(16.dp.toPx())
                                    )
                                }
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("ارفع ملفًا جديدًا", color = SpecialistDarkPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("صورة أو PDF · حتى ١٠ ميجابايت", color = SpecialistTextSecondary, fontSize = 11.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                categories.forEach { category ->
                                    FilterChip(
                                        selected = type == category,
                                        onClick = { type = category },
                                        label = { Text(category, fontSize = 11.sp) },
                                        enabled = !busy
                                    )
                                }
                            }
                            SpecialistSecondaryButton(
                                text = "اختيار صورة أو PDF",
                                enabled = !busy,
                                onClick = { picker.launch(arrayOf("image/*", "application/pdf")) }
                            )
                            message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        }

                        // الفلاتر
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("الكل", "نتائج التحليل", "التقارير", "الوصفات").forEach { f ->
                                val sel = filter == f
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (sel) SpecialistPrimary else Color.White)
                                        .border(1.dp, if (sel) SpecialistPrimary else SpecialistBorder, RoundedCornerShape(12.dp))
                                        .clickable { filter = f }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(f, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.SemiBold,
                                        color = if (sel) Color.White else SpecialistTextMain)
                                }
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("الملفات المرفوعة (${files.size})", color = SpecialistDarkPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("الأحدث أولًا", color = SpecialistTextSecondary, fontSize = 11.sp)
                        }

                        if (shown.isEmpty()) {
                            Text("لا توجد ملفات هنا", color = SpecialistTextSecondary, textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
                        }

                        shown.forEach { f ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.dp, SpecialistBorder, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(44.dp).clickable {
                                        try { f.open(context) } catch (_: Exception) { message = "تعذّر فتح الملف" }
                                    }.background(SpecialistLavender, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) { Text(if (f.mimeType.startsWith("image/")) "🖼" else "📄", fontSize = 20.sp) }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(f.name, color = SpecialistDarkPurple, fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f, false))

                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text("${f.type} · ${f.displayDate()}", color = SpecialistTextSecondary, fontSize = 11.sp)
                                }
                                Text(
                                    "🗑",
                                    fontSize = 20.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = !busy) {
                                            busy = true
                                            message = null
                                            scope.launch {
                                                try {
                                                    withContext(Dispatchers.IO + NonCancellable) {
                                                        dao.deleteFile(f.id, clientId)
                                                        context.revokeUriPermission(
                                                            Uri.parse(f.uri), android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                                        )
                                                        File(File(context.filesDir, "medical"), f.id).delete()
                                                    }
                                                } catch (cancelled: CancellationException) {
                                                    throw cancelled
                                                } catch (_: Exception) {
                                                    message = "تعذّر حذف الملف"
                                                } finally {
                                                    busy = false
                                                }
                                            }
                                        }
                                        .padding(8.dp)
                                )
                            }
                        }

                        Text(
                            "يطلع على ملفاتك أخصائيك المعتمد فقط",
                            color = SpecialistTextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SpecialistPrimaryButton(
                            text = "احجز موعدًا لمراجعة ملفاتك",
                            onClick = { navController.navigate(Screen.BookAppointment.route) }
                        )
                    }
                }
                SpecialistScrollBar(
                    scrollState = scrollState,
                    modifier = Modifier.align(Alignment.TopEnd).fillMaxHeight()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ClientMedicalFilesScreenPreview() {
    ClientMedicalFilesScreen(rememberNavController())
}