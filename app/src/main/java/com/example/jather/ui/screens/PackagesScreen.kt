package com.example.jather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.jather.R
import com.example.jather.data.model.SubscriptionPackage
import com.example.jather.navigation.Screen
import com.example.jather.ui.components.JathrBottomBar

// Backward compatibility typealias if needed elsewhere
typealias SubscriptionPackage = com.example.jather.data.model.SubscriptionPackage

// Local Color Palette
private val DarkPurple = Color(0xFF3B2A50)
private val PrimaryPurple = Color(0xFF6B4E8C)
private val LightLavender = Color(0xFFEDE5F4)
private val ScreenBackground = Color(0xFFF7F3FA)
private val BorderColor = Color(0xFFD9CCE6)
private val MainText = Color(0xFF2B2235)
private val SecondaryText = Color(0xFF7A7085)
private val SuccessGreen = Color(0xFF2E7D4F)

@Composable
fun PackagesRoute(
    navController: NavController,
    viewModel: PackagesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    PackagesScreen(
        navController = navController,
        uiState = uiState,
        onSelectPackage = viewModel::onSelectPackage,
        onSubscribeClick = {
            viewModel.onSubscribeClick {
                navController.navigate(Screen.Payment.route)
            }
        },
        onBookSingleConsultationClick = {
            navController.navigate(Screen.BookAppointment.route)
        },
        onBackClick = {
            navController.popBackStack()
        }
    )
}

@Composable
fun PackagesScreen(
    navController: NavController,
    uiState: PackagesUiState,
    onSelectPackage: (String) -> Unit,
    onSubscribeClick: () -> Unit,
    onBookSingleConsultationClick: () -> Unit,
    onBackClick: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ScreenBackground,
            bottomBar = {
                JathrBottomBar(navController)
            }
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryPurple)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ScreenBackground)
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.jathr_brand),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryPurple
                                )

                                IconButton(
                                    onClick = onBackClick,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .align(Alignment.CenterStart)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.back_button_desc),
                                        tint = PrimaryPurple
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = stringResource(R.string.packages_title),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPurple
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.packages_subtitle),
                                fontSize = 12.sp,
                                color = SecondaryText,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    items(uiState.packages) { pkg ->
                        PackageCard(
                            pkg = pkg,
                            isSelected = uiState.selectedPackageId == pkg.id,
                            onSelect = { onSelectPackage(pkg.id) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onSubscribeClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.subscribe_selected_package),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onBookSingleConsultationClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPurple)
                        ) {
                            Text(
                                text = stringResource(R.string.book_single_consultation),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple
                            )
                        }
                    }
                }
            }
        }
    }
}

// Deprecated overload for backward compatibility if called directly
@Composable
fun PackagesScreen(navController: NavController) {
    PackagesRoute(navController = navController)
}

@Composable
private fun PackageCard(
    pkg: com.example.jather.data.model.SubscriptionPackage,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val cardBorderColor = if (isSelected) PrimaryPurple else BorderColor
    val borderWidth = if (isSelected) 2.5.dp else 1.dp
    val cardBg = if (isSelected) LightLavender else Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(borderWidth, cardBorderColor, RoundedCornerShape(16.dp))
            .selectable(
                selected = isSelected,
                onClick = onSelect,
                role = Role.RadioButton
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = isSelected,
                        onClick = onSelect,
                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = pkg.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) DarkPurple else MainText
                    )
                }

                if (pkg.badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (pkg.isRecommended) PrimaryPurple else LightLavender.copy(alpha = 0.8f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = pkg.badge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (pkg.isRecommended) Color.White else PrimaryPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                val displayPrice = if ((pkg.price % 1.0) == 0.0) pkg.price.toInt().toString() else pkg.price.toString()
                Text(
                    text = displayPrice,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.price_per_duration_format, "", pkg.duration).trimStart(),
                    fontSize = 13.sp,
                    color = SecondaryText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = pkg.description,
                fontSize = 13.sp,
                color = SecondaryText,
                lineHeight = 18.sp
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = BorderColor
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                pkg.features.forEach { feature ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "✓",
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = feature,
                            fontSize = 13.sp,
                            color = MainText
                        )
                    }
                }
            }
        }
    }
}
