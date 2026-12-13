package com.example.jather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.jather.R
import com.example.jather.navigation.Screen
import com.example.jather.ui.components.JathrBottomBar

// Local Color Palette
private val DarkPurple = Color(0xFF3B2A50)
private val PrimaryPurple = Color(0xFF6B4E8C)
private val LightLavender = Color(0xFFEDE5F4)
private val ScreenBackground = Color(0xFFF7F3FA)
private val BorderColor = Color(0xFFD9CCE6)
private val MainText = Color(0xFF2B2235)
private val SecondaryText = Color(0xFF7A7085)
private val SuccessGreen = Color(0xFF2E7D4F)
private val SuccessBg = Color(0xFFE3F2E8)
private val DraftAmber = Color(0xFF9A6B00)
private val DraftBg = Color(0xFFFFF1D6)

@Composable
fun SubscriptionHistoryRoute(
    navController: NavController,
    viewModel: SubscriptionHistoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    SubscriptionHistoryScreen(
        navController = navController,
        uiState = uiState,
        onRenewOrUpgradeClick = {
            navController.navigate(Screen.Packages.route)
        },
        onBackClick = {
            navController.popBackStack()
        }
    )
}

@Composable
fun SubscriptionHistoryScreen(
    navController: NavController,
    uiState: SubscriptionHistoryUiState,
    onRenewOrUpgradeClick: () -> Unit,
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Section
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
                                text = stringResource(R.string.subscription_history_title),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPurple
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.subscription_history_subtitle),
                                fontSize = 12.sp,
                                color = SecondaryText,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    items(uiState.subscriptions) { sub ->
                        SubscriptionCard(
                            subscription = sub,
                            onRenewOrUpgrade = onRenewOrUpgradeClick
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = DraftBg)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.need_help_title),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DraftAmber
                                )
                                Text(
                                    text = stringResource(R.string.need_help_body),
                                    fontSize = 12.sp,
                                    color = MainText,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Backward compatibility overload
@Composable
fun SubscriptionHistoryScreen(navController: NavController) {
    SubscriptionHistoryRoute(navController = navController)
}

@Composable
private fun SubscriptionCard(
    subscription: SubscriptionRecord,
    onRenewOrUpgrade: () -> Unit
) {
    val cardBorderColor = if (subscription.isActive) PrimaryPurple else BorderColor
    val cardBorderWidth = if (subscription.isActive) 2.5.dp else 1.dp
    val cardBackground = if (subscription.isActive) LightLavender else Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(cardBorderWidth, cardBorderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = if (subscription.isActive) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subscription.packageName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (subscription.isActive) DarkPurple else MainText
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (subscription.isActive) SuccessBg else LightLavender.copy(alpha = 0.8f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = subscription.status,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (subscription.isActive) SuccessGreen else SecondaryText
                    )
                }
            }

            HorizontalDivider(color = BorderColor)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.label_activation_date), fontSize = 13.sp, color = SecondaryText)
                Text(subscription.startDate, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MainText)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.label_end_date), fontSize = 13.sp, color = SecondaryText)
                Text(subscription.endDate, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MainText)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.label_invoice_number), fontSize = 13.sp, color = SecondaryText)
                Text(subscription.invoiceNumber, fontSize = 13.sp, color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.label_amount), fontSize = 13.sp, color = SecondaryText)
                Text(subscription.price, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
            }

            if (subscription.isActive) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onRenewOrUpgrade,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.renew_or_upgrade), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
