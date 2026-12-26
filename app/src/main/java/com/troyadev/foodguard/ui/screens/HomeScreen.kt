package com.troyadev.foodguard.ui.screens

import androidx.compose.ui.res.stringResource
import com.troyadev.foodguard.R
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.troyadev.foodguard.data.model.Account
import com.troyadev.foodguard.data.model.Dashboard
import com.troyadev.foodguard.ui.components.ConfirmDialog
import com.troyadev.foodguard.ui.components.ErrorState
import com.troyadev.foodguard.ui.components.FoodCard
import com.troyadev.foodguard.ui.components.LoadingState
import com.troyadev.foodguard.ui.theme.ErrorRed
import com.troyadev.foodguard.ui.theme.PrimaryGreen
import com.troyadev.foodguard.ui.theme.PrimaryText
import com.troyadev.foodguard.ui.theme.SecondaryGreen
import com.troyadev.foodguard.ui.theme.SecondaryText
import com.troyadev.foodguard.ui.theme.SurfaceWhite
import com.troyadev.foodguard.ui.theme.WarningYellow
import com.troyadev.foodguard.viewmodel.LoadState

@Composable
fun HomeScreen(
    account: Account?,
    dashboardState: LoadState<Dashboard>,
    revision: Long,
    onLoadDashboard: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToStatistics: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(revision) {
        onLoadDashboard()
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = stringResource(R.string.fg_ui_070),
            message = stringResource(R.string.fg_ui_071),
            confirmText = stringResource(R.string.fg_ui_072),
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header with username and logout
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.fg_ui_069 , account?.username ?: stringResource(R.string.fg_ui_068)),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    )
                    Text(
                        text = stringResource(R.string.fg_ui_073),
                        style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onNavigateToAdd,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.fg_ui_074), fontSize = 13.sp)
                    }

                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.fg_ui_070),
                            tint = SecondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (dashboardState) {
                is LoadState.Loading -> LoadingState()
                is LoadState.Error -> ErrorState(
                    message = dashboardState.failure.zh,
                    onRetry = onLoadDashboard
                )
                is LoadState.Data -> {
                    val data = dashboardState.value
                    HomeDashboardContent(
                        dashboard = data,
                        onNavigateToDetail = onNavigateToDetail,
                        onNavigateToStatistics = onNavigateToStatistics
                    )
                }
                is LoadState.Idle -> Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HomeDashboardContent(
    dashboard: Dashboard,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToStatistics: () -> Unit
) {
    // Dark Green Summary Card (Approved Stitch + v0 primary Overview design)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.fg_ui_075 , dashboard.today),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = if (maxWidth < 300.dp || LocalDensity.current.fontScale >= 1.3f) 2 else 4
                val stats = listOf(
                    Triple(stringResource(R.string.fg_ui_076), dashboard.activeCount.toString(), Color.White),
                    Triple(stringResource(R.string.fg_ui_077), dashboard.validCount.toString(), SecondaryGreen),
                    Triple(stringResource(R.string.fg_ui_078), (dashboard.soonCount + dashboard.todayCount).toString(), WarningYellow),
                    Triple(stringResource(R.string.fg_ui_079), dashboard.expiredCount.toString(), Color(0xFFFFB4AB))
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    stats.chunked(columns).forEach { group ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            group.forEach { (label, value, color) ->
                                SummaryStatItem(label, value, color, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Priority Consumption Recommendations Section
    Text(
        text = stringResource(R.string.fg_ui_080),
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = PrimaryText
        )
    )

    Spacer(modifier = Modifier.height(8.dp))

    if (dashboard.recommendations.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.fg_ui_081),
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                )
            }
        }
    } else {
        dashboard.recommendations.forEach { food ->
            FoodCard(
                food = food,
                onClick = { onNavigateToDetail(food.id) },
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }

    // Expired Foods Section (Review only, NEVER recommend consumption)
    if (dashboard.expiredFoods.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.fg_ui_082 , dashboard.expiredFoods.size),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ErrorRed
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        dashboard.expiredFoods.forEach { food ->
            FoodCard(
                food = food,
                onClick = { onNavigateToDetail(food.id) },
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Monthly Utilization Rate & Statistics Shortcut Card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToStatistics() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.fg_ui_083),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                val utilText = if (dashboard.utilizationRate != null) "${dashboard.utilizationRate}%" else stringResource(R.string.fg_ui_084)
                Text(
                    text = utilText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.fg_ui_085 , dashboard.consumedCount, dashboard.wastedCount),
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.fg_ui_086),
                tint = SecondaryText
            )
        }
    }
}

@Composable
private fun SummaryStatItem(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White.copy(alpha = 0.8f)
            )
        )
    }
}
