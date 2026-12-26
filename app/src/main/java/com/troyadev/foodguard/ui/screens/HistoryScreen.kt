package com.troyadev.foodguard.ui.screens

import androidx.compose.ui.res.stringResource
import com.troyadev.foodguard.R
import androidx.compose.material3.TextButton
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.troyadev.foodguard.data.model.BusinessDates
import com.troyadev.foodguard.data.model.FoodStatus
import com.troyadev.foodguard.data.model.FoodView
import com.troyadev.foodguard.data.model.HistoryFilter
import com.troyadev.foodguard.ui.components.EmptyState
import com.troyadev.foodguard.ui.components.ErrorState
import com.troyadev.foodguard.ui.components.FoodCard
import com.troyadev.foodguard.ui.components.LoadingState
import com.troyadev.foodguard.ui.theme.PrimaryGreen
import com.troyadev.foodguard.ui.theme.PrimaryText
import com.troyadev.foodguard.ui.theme.SecondaryGreen
import com.troyadev.foodguard.viewmodel.LoadState

@Composable
fun HistoryScreen(
    historyState: LoadState<List<FoodView>>,
    currentFilter: HistoryFilter,
    revision: Long,
    onFilterChange: (HistoryFilter) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(revision) {
        onFilterChange(currentFilter)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.fg_ui_107),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = currentFilter.status == null,
                    onClick = { onFilterChange(currentFilter.copy(status = null)) },
                    label = { Text(stringResource(R.string.fg_ui_108)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )

                FilterChip(
                    selected = currentFilter.status == FoodStatus.CONSUMED,
                    onClick = {
                        val newStatus = if (currentFilter.status == FoodStatus.CONSUMED) null else FoodStatus.CONSUMED
                        onFilterChange(currentFilter.copy(status = newStatus))
                    },
                    label = { Text(stringResource(R.string.fg_ui_062)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )

                FilterChip(
                    selected = currentFilter.status == FoodStatus.WASTED,
                    onClick = {
                        val newStatus = if (currentFilter.status == FoodStatus.WASTED) null else FoodStatus.WASTED
                        onFilterChange(currentFilter.copy(status = newStatus))
                    },
                    label = { Text(stringResource(R.string.fg_ui_063)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // F14: Month Filter Chips
            val currentMonthStr = BusinessDates.month()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = currentFilter.month == null,
                    onClick = { onFilterChange(currentFilter.copy(month = null)) },
                    label = { Text(stringResource(R.string.fg_ui_109)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )

                val selected = currentFilter.month ?: currentMonthStr
                TextButton(onClick = { onFilterChange(currentFilter.copy(month = BusinessDates.shiftMonth(selected, -1))) },
                    enabled = selected > "1900-01") { Text(stringResource(R.string.fg_ui_052)) }
                FilterChip(
                    selected = currentFilter.month != null,
                    onClick = { onFilterChange(currentFilter.copy(month = selected)) },
                    label = { Text(selected) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SecondaryGreen, selectedLabelColor = PrimaryGreen)
                )
                TextButton(onClick = { onFilterChange(currentFilter.copy(month = BusinessDates.shiftMonth(selected, 1))) },
                    enabled = selected < currentMonthStr) { Text(stringResource(R.string.fg_ui_053)) }

            }

            Spacer(modifier = Modifier.height(16.dp))

            // History List
            when (historyState) {
                is LoadState.Loading -> LoadingState()
                is LoadState.Error -> ErrorState(
                    message = historyState.failure.zh,
                    onRetry = { onFilterChange(currentFilter) }
                )
                is LoadState.Data -> {
                    val foods = historyState.value
                    if (foods.isEmpty()) {
                        EmptyState(
                            message = if (currentFilter.status != null || currentFilter.month != null) stringResource(R.string.fg_ui_110) else stringResource(R.string.fg_ui_111)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(foods, key = { it.id }) { food ->
                                FoodCard(
                                    food = food,
                                    onClick = { onNavigateToDetail(food.id) }
                                )
                            }
                        }
                    }
                }
                is LoadState.Idle -> Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
