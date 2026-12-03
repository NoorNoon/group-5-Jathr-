package com.example.jather.ui.screens.plans

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jather.data.model.Client
import com.example.jather.data.model.DietPlan
import com.example.jather.data.model.PlanStatus
import com.example.jather.navigation.navigateToPlanEditor
import com.example.jather.navigation.navigateToPlanPreview
import com.example.jather.ui.components.JathrScaffold
import com.example.jather.ui.components.plans.PlanBackground
import com.example.jather.ui.components.plans.PlanChip
import com.example.jather.ui.components.plans.PlanPrimaryButton
import com.example.jather.ui.components.plans.PlanScrollBar
import com.example.jather.ui.components.plans.PlanStatusChip
import com.example.jather.ui.components.plans.RtlScreen
import com.example.jather.ui.theme.JathrBorder
import com.example.jather.ui.theme.JathrLavender
import com.example.jather.ui.theme.JathrTextMain
import com.example.jather.ui.theme.JathrTextSecondary
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import com.example.jather.ui.theme.JathrPrimary
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jather.R

@Composable
fun PlansListRoute(
    navController: NavController,
    viewModel: PlansListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var menuOpen by remember { mutableStateOf(false) }

    PlansListScreen(
        navController = navController,
        uiState = uiState,
        menuOpen = menuOpen,
        onMenuOpenChange = { menuOpen = it },
        onFilterChange = viewModel::onFilterChange,
        onClientSelected = { client ->
            viewModel.onClientSelected(client)
            menuOpen = false
        },
        onPlanClick = { plan ->
            if (plan.status == PlanStatus.DRAFT) {
                navController.navigateToPlanEditor(plan.clientId)
            } else {
                navController.navigateToPlanPreview(plan.clientId)
            }
        },
        onCreatePlan = { client -> navController.navigateToPlanEditor(client.id) }
    )
}

@Composable
fun PlansListScreen(
    navController: NavController,
    uiState: PlansListUiState,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onFilterChange: (PlanStatus?) -> Unit,
    onClientSelected: (Client?) -> Unit,
    onPlanClick: (DietPlan) -> Unit,
    onCreatePlan: (Client) -> Unit
) {
    val scrollState = rememberScrollState()
    val client = uiState.selectedClient

    RtlScreen {
        JathrScaffold(
            title = stringResource(R.string.plan_list_title),
            navController = navController,
            showBackButton = true,
            showBottomBar = false
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlanBackground)
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlanChip(
                            text = stringResource(R.string.plan_filter_all),
                            selected = uiState.filter == null,
                            onClick = { onFilterChange(null) }
                        )
                        PlanChip(
                            text = stringResource(R.string.plan_filter_drafts, uiState.draftsCount),
                            selected = uiState.filter == PlanStatus.DRAFT,
                            onClick = { onFilterChange(PlanStatus.DRAFT) }
                        )
                        PlanChip(
                            text = stringResource(R.string.plan_filter_published),
                            selected = uiState.filter == PlanStatus.PUBLISHED,
                            onClick = { onFilterChange(PlanStatus.PUBLISHED) }
                        )
                    }

                    Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, JathrBorder, RoundedCornerShape(14.dp))
                                .clickable { onMenuOpenChange(true) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.plan_choose_client_label),
                                    color = JathrTextSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = client?.name ?: stringResource(R.string.plan_all_clients),
                                    color = JathrTextMain,
                                    fontSize = 14.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.ArrowDropDown,
                                contentDescription = stringResource(R.string.plan_choose_client_desc),
                                tint = JathrTextSecondary
                            )
                        }

                        DropdownMenu(expanded = menuOpen, onDismissRequest = { onMenuOpenChange(false) }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.plan_all_clients)) },
                                onClick = { onClientSelected(null) }
                            )
                            for (item in uiState.clients) {
                                DropdownMenuItem(
                                    text = { Text(item.name) },
                                    onClick = { onClientSelected(item) }
                                )
                            }
                        }
                    }

                    if (uiState.plans.isEmpty()) {
                        Text(
                            text = stringResource(R.string.plan_list_empty),
                            color = JathrTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp)
                        )
                    } else {
                        for (plan in uiState.plans) {
                            PlanRow(plan = plan, onClick = { onPlanClick(plan) })
                        }
                    }

                    Text(
                        text = stringResource(R.string.plan_list_hint),
                        color = JathrTextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    )

                    if (client == null) {
                        Text(
                            text = stringResource(R.string.plan_choose_client_first),
                            color = JathrTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    PlanPrimaryButton(
                        text = stringResource(R.string.plan_create_new),
                        enabled = client != null,
                        onClick = { if (client != null) onCreatePlan(client) },
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }

                PlanScrollBar(
                    scrollState = scrollState,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
fun PlanRow(plan: DietPlan, onClick: () -> Unit) {
    val details = if (plan.days().isEmpty()) {
        stringResource(R.string.plan_row_empty, plan.week)
    } else {
        stringResource(R.string.plan_row_details, plan.week, plan.averageCalories())
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, JathrBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(JathrLavender, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = stringResource(R.string.plan_row_icon_desc, plan.clientName),
                tint = JathrPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = plan.clientName, color = JathrTextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = details, color = JathrTextSecondary, fontSize = 12.sp)
        }

        PlanStatusChip(plan.status)
    }
}
