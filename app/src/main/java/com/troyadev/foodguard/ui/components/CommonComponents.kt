package com.troyadev.foodguard.ui.components

import androidx.compose.ui.res.stringResource
import com.troyadev.foodguard.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.troyadev.foodguard.data.model.BusinessDates
import com.troyadev.foodguard.data.model.ExpiryStatus
import com.troyadev.foodguard.data.model.FoodCategory
import com.troyadev.foodguard.data.model.FoodStatus
import com.troyadev.foodguard.data.model.FoodView
import com.troyadev.foodguard.ui.theme.ErrorRed
import com.troyadev.foodguard.ui.theme.OutlineBorder
import com.troyadev.foodguard.ui.theme.PrimaryGreen
import com.troyadev.foodguard.ui.theme.PrimaryText
import com.troyadev.foodguard.ui.theme.SecondaryGreen
import com.troyadev.foodguard.ui.theme.SecondaryText
import com.troyadev.foodguard.ui.theme.SurfaceWhite
import com.troyadev.foodguard.ui.theme.WarningYellow

sealed class BottomNavDestination(val route: String, val title: Int, val icon: ImageVector) {
    object Home : BottomNavDestination("home", R.string.fg_ui_001, Icons.Default.Home)
    object Inventory : BottomNavDestination("inventory", R.string.fg_ui_002, Icons.Default.Inventory)
    object History : BottomNavDestination("history", R.string.fg_ui_003, Icons.Default.History)
    object Statistics : BottomNavDestination("statistics", R.string.fg_ui_004, Icons.Default.Assessment)
}

val bottomNavItems = listOf(
    BottomNavDestination.Home,
    BottomNavDestination.Inventory,
    BottomNavDestination.History,
    BottomNavDestination.Statistics
)

@Composable
fun FoodGuardBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = SurfaceWhite,
        tonalElevation = 6.dp
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = stringResource(item.title)
                    )
                },
                label = { Text(stringResource(item.title), fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryGreen,
                    selectedTextColor = PrimaryGreen,
                    indicatorColor = SecondaryGreen,
                    unselectedIconColor = SecondaryText,
                    unselectedTextColor = SecondaryText
                )
            )
        }
    }
}

@Composable
fun FoodCard(
    food: FoodView,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryBadge(category = food.category)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (food.status == FoodStatus.ACTIVE) {
                        ExpiryBadge(expiryStatus = food.expiryStatus, daysLeft = food.daysLeft)
                    } else {
                        StatusBadge(status = food.status)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${food.quantity.toPlainString()} ${food.unit.zh}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreen
                        )
                    )

                    TagBadge(text = food.storageLocation.zh)

                    Text(
                        text = "¥${food.purchasePrice.toPlainString()}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (food.status == FoodStatus.ACTIVE) stringResource(R.string.fg_ui_005 , food.expirationDate) else stringResource(R.string.fg_ui_006 , BusinessDates.formatIsoTimestamp(food.completedAt)),
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
            }
        }
    }
}

@Composable
fun CategoryBadge(category: FoodCategory) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(SecondaryGreen),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = category.zh.take(1),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )
        )
    }
}

@Composable
fun TagBadge(text: String) {
    Box(
        modifier = Modifier
            .background(color = Color(0xFFEEF3EC), shape = RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText)
        )
    }
}

@Composable
fun ExpiryBadge(expiryStatus: ExpiryStatus, daysLeft: Long) {
    val (bgColor, textColor, text) = when (expiryStatus) {
        ExpiryStatus.VALID -> Triple(Color(0xFFE8F5E9), PrimaryGreen, stringResource(R.string.fg_ui_007 , daysLeft))
        ExpiryStatus.SOON -> Triple(Color(0xFFFFF8E1), Color(0xFFB78103), stringResource(R.string.fg_ui_008 , daysLeft))
        ExpiryStatus.TODAY -> Triple(Color(0xFFFFF3E0), WarningYellow, stringResource(R.string.fg_ui_009))
        ExpiryStatus.EXPIRED -> Triple(Color(0xFFFFEBEE), ErrorRed, stringResource(R.string.fg_ui_010 , -daysLeft))
    }

    Box(
        modifier = Modifier
            .background(color = bgColor, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun StatusBadge(status: FoodStatus) {
    val (bgColor, textColor) = when (status) {
        FoodStatus.ACTIVE -> Pair(SecondaryGreen, PrimaryGreen)
        FoodStatus.CONSUMED -> Pair(Color(0xFFE8F5E9), PrimaryGreen)
        FoodStatus.WASTED -> Pair(Color(0xFFFFEBEE), ErrorRed)
    }

    Box(
        modifier = Modifier
            .background(color = bgColor, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.zh,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = stringResource(R.string.fg_ui_011),
    cancelText: String = stringResource(R.string.fg_ui_012),
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) ErrorRed else PrimaryGreen,
                    contentColor = Color.White
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(cancelText)
            }
        }
    )
}

@Composable
fun EmptyState(
    message: String,
    onAction: (() -> Unit)? = null,
    actionText: String = stringResource(R.string.fg_ui_013)
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Category,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = OutlineBorder
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = SecondaryText,
                textAlign = TextAlign.Center
            )
        )

        if (onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    contentColor = Color.White
                )
            ) {
                Text(actionText)
            }
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = PrimaryGreen,
            strokeWidth = 3.dp
        )
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryText: String = stringResource(R.string.fg_ui_014)
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = ErrorRed
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = ErrorRed,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(retryText)
        }
    }
}
