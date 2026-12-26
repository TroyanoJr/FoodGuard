package com.troyadev.foodguard.ui.screens

import androidx.compose.ui.res.stringResource
import com.troyadev.foodguard.R
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.troyadev.foodguard.data.model.BusinessDates
import com.troyadev.foodguard.data.model.ExpiryStatus
import com.troyadev.foodguard.data.model.FoodStatus
import com.troyadev.foodguard.data.model.FoodView
import com.troyadev.foodguard.ui.components.CategoryBadge
import com.troyadev.foodguard.ui.components.ConfirmDialog
import com.troyadev.foodguard.ui.components.ErrorState
import com.troyadev.foodguard.ui.components.ExpiryBadge
import com.troyadev.foodguard.ui.components.LoadingState
import com.troyadev.foodguard.ui.components.StatusBadge
import com.troyadev.foodguard.ui.components.TagBadge
import com.troyadev.foodguard.ui.theme.ErrorRed
import com.troyadev.foodguard.ui.theme.PrimaryGreen
import com.troyadev.foodguard.ui.theme.PrimaryText
import com.troyadev.foodguard.ui.theme.SecondaryText
import com.troyadev.foodguard.ui.theme.SurfaceWhite
import com.troyadev.foodguard.viewmodel.LoadState
import com.troyadev.foodguard.viewmodel.MutationState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailScreen(
    foodId: Long,
    detailState: LoadState<FoodView>,
    mutationState: MutationState,
    revision: Long,
    onLoadDetail: (Long) -> Unit,
    onCompleteFood: (Long, FoodStatus) -> Unit,
    onDeleteFood: (Long) -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onClearMutation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showConsumedDialog by remember { mutableStateOf(false) }
    var showWastedDialog by remember { mutableStateOf(false) }

    // F03: Reload detail when ID or revision changes
    LaunchedEffect(foodId, revision) {
        onLoadDetail(foodId)
    }

    val isMutating = mutationState is MutationState.Loading || mutationState is MutationState.Success
    val mutationError = (mutationState as? MutationState.Error)?.failure

    // F05: Disable Back Navigation while mutation is pending
    BackHandler { if (!isMutating) { onClearMutation(); onNavigateBack() } }

    // F03: Ensure detail matches requested foodId
    val food = (detailState as? LoadState.Data)?.value?.takeIf { it.id == foodId }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.fg_ui_030),
            message = stringResource(R.string.fg_ui_031),
            confirmText = stringResource(R.string.fg_ui_032),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteFood(foodId)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showConsumedDialog) {
        ConfirmDialog(
            title = stringResource(R.string.fg_ui_033),
            message = stringResource(R.string.fg_ui_034),
            confirmText = stringResource(R.string.fg_ui_011),
            onConfirm = {
                showConsumedDialog = false
                onCompleteFood(foodId, FoodStatus.CONSUMED)
            },
            onDismiss = { showConsumedDialog = false }
        )
    }

    if (showWastedDialog) {
        ConfirmDialog(
            title = stringResource(R.string.fg_ui_035),
            message = stringResource(R.string.fg_ui_036),
            confirmText = stringResource(R.string.fg_ui_011),
            isDestructive = true,
            onConfirm = {
                showWastedDialog = false
                onCompleteFood(foodId, FoodStatus.WASTED)
            },
            onDismiss = { showWastedDialog = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.fg_ui_037),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (!isMutating) {
                                onClearMutation()
                                onNavigateBack()
                            }
                        },
                        enabled = !isMutating
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.fg_ui_038))
                    }
                },
                actions = {
                    if (food != null && food.status == FoodStatus.ACTIVE && !isMutating) {
                        IconButton(onClick = { onNavigateToEdit(foodId) }) {
                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.fg_ui_039), tint = PrimaryGreen)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.fg_ui_032), tint = ErrorRed)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { innerPadding ->
        if (food == null) {
            if (detailState is LoadState.Loading) {
                LoadingState(modifier = Modifier.padding(innerPadding))
            } else if (detailState is LoadState.Error) {
                ErrorState(
                    message = detailState.failure.zh,
                    onRetry = { onLoadDetail(foodId) },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                LoadingState(modifier = Modifier.padding(innerPadding))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // F04: Mutation Error Banner
                if (mutationError != null) {
                    val isNetworkError = mutationError.code == "NETWORK_ERROR"
                    val isConflict = mutationError.code == "CONCURRENT_MODIFICATION" || mutationError.code == "BATCH_COMPLETED"
                    val message = when {
                        isNetworkError -> stringResource(R.string.fg_ui_040)
                        isConflict -> stringResource(R.string.fg_ui_041)
                        else -> mutationError.zh
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                            )

                            if (isConflict || isNetworkError) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        onClearMutation()
                                        onLoadDetail(foodId)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.fg_ui_042), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CategoryBadge(category = food.category)

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = food.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TagBadge(text = food.category.zh)
                                    TagBadge(text = food.storageLocation.zh)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Expiry Status Banner
                        if (food.status == FoodStatus.ACTIVE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.fg_ui_043),
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                                )
                                ExpiryBadge(expiryStatus = food.expiryStatus, daysLeft = food.daysLeft)
                            }

                            if (food.expiryStatus == ExpiryStatus.EXPIRED) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFEBEE), shape = RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.fg_ui_044),
                                        style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.fg_ui_045),
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                                )
                                StatusBadge(status = food.status)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Details Table
                        DetailItem(label = stringResource(R.string.fg_ui_046), value = "${food.quantity.toPlainString()} ${food.unit.zh}")
                        DetailItem(label = stringResource(R.string.fg_ui_047), value = "¥ ${food.purchasePrice.toPlainString()}")
                        DetailItem(label = stringResource(R.string.fg_ui_048), value = food.purchaseDate)
                        DetailItem(label = stringResource(R.string.fg_ui_049), value = food.expirationDate)
                        if (food.completedAt != null) {
                            DetailItem(
                                label = stringResource(R.string.fg_ui_050),
                                value = BusinessDates.formatIsoTimestamp(food.completedAt)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons (Only for ACTIVE foods)
                if (food.status == FoodStatus.ACTIVE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showConsumedDialog = true },
                            enabled = !isMutating,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.fg_ui_033))
                        }

                        OutlinedButton(
                            onClick = { showWastedDialog = true },
                            enabled = !isMutating,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.fg_ui_035))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = PrimaryText
            )
        )
    }
}
