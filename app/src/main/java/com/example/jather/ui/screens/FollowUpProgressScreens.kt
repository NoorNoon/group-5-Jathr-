
package com.example.jather.ui.screens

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
import com.example.jather.ui.components.JathrScaffold
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.clip
import com.example.jather.ui.theme.*
import com.example.jather.navigation.Screen

@Composable
fun ProgressScreen(navController: NavController) {
    JathrScaffold(
        title = "",
        navController = navController,
        showTopBar = false,
        showBottomBar = true
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9F7FC))
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Modern Header matching SharedHomeScreen style
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "تقدّمي",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = JathrTextMain
                    )
                    Text(
                        text = "متابعة رحلتك الصحية",
                        fontSize = 14.sp,
                        color = JathrTextSecondary
                    )
                }
                Surface(
                    color = JathrLavender,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "جذر Jathr",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = JathrPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Section A — Progress Overview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, JathrBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الوزن الحالي",
                                fontSize = 12.sp,
                                color = JathrTextSecondary
                            )
                            Text(
                                text = "٧٠٫٢ كجم",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = JathrPrimary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "الهدف المطلوب",
                                fontSize = 12.sp,
                                color = JathrTextSecondary
                            )
                            Text(
                                text = "٦٦٫٠ كجم",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = JathrTextMain
                            )
                        }
                    }

                    // Progress bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("البداية: ٧٤ كجم", fontSize = 11.sp, color = JathrTextSecondary)
                            Text("خسرتِ ٣٫٨ من ٨ كجم", fontSize = 11.sp, color = JathrPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(
                            progress = { 0.48f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = JathrPrimary,
                            trackColor = JathrLavender
                        )
                    }
                }
            }

            // Section B — Weight Progress Chart
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, JathrBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تطور الوزن (آخر ٦ أسابيع)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = JathrTextMain
                        )
                        Surface(
                            color = JathrLavender,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "بيانات تجريبية",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                color = JathrPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val weights = listOf(72.5f, 72.0f, 71.5f, 70.9f, 70.5f, 70.2f)
                    val weeks = listOf("أسبوع ١", "أسبوع ٢", "أسبوع ٣", "أسبوع ٤", "أسبوع ٥", "أسبوع ٦")

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .padding(top = 8.dp, bottom = 4.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val width = size.width
                            val height = size.height
                            val minWeight = weights.minOrNull() ?: 60f
                            val maxWeight = weights.maxOrNull() ?: 80f
                            val range = (maxWeight - minWeight).coerceAtLeast(1f)
                            val paddingVertical = 24.dp.toPx()
                            val usableHeight = height - paddingVertical * 2

                            val points = weights.mapIndexed { index, weight ->
                                val x = index * (width / (weights.size - 1))
                                val y = paddingVertical + usableHeight * (1f - (weight - minWeight) / range)
                                Offset(x, y)
                            }

                            // Draw subtle horizontal grid lines
                            for (i in 0..3) {
                                val gy = paddingVertical + (usableHeight / 3) * i
                                drawLine(
                                    color = JathrBorder.copy(alpha = 0.5f),
                                    start = Offset(0f, gy),
                                    end = Offset(width, gy),
                                    strokeWidth = 1f
                                )
                            }

                            // Draw connecting line
                            for (i in 0 until points.size - 1) {
                                drawLine(
                                    color = JathrPrimary,
                                    start = points[i],
                                    end = points[i + 1],
                                    strokeWidth = 3.dp.toPx()
                                )
                            }

                            // Draw points
                            points.forEach { point ->
                                drawCircle(
                                    color = Color.White,
                                    radius = 6.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = JathrPrimary,
                                    radius = 4.dp.toPx(),
                                    center = point
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weeks.forEach { week ->
                            Text(
                                text = week,
                                fontSize = 10.sp,
                                color = JathrTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Section C — Weekly Statistics (2 Compact Cards)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, JathrBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("التغيير الأسبوعي", fontSize = 12.sp, color = JathrTextSecondary)
                        Text("-٠٫٧ كجم", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("ممتاز مقارنة بالهدف", fontSize = 10.sp, color = JathrTextSecondary)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, JathrBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الالتزام بالخطة", fontSize = 12.sp, color = JathrTextSecondary)
                        Text("٩٠٪", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = JathrPrimary)
                        Text("التزام عالي هذا الأسبوع", fontSize = 10.sp, color = JathrTextSecondary)
                    }
                }
            }

            // Section D — Weekly Follow-Up Button
            Button(
                onClick = { navController.navigate(Screen.WeeklyFollowUp.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = JathrPrimary)
            ) {
                Text(
                    text = "تسجيل المتابعة الأسبوعية",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
