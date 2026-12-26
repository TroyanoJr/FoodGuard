package com.troyadev.foodguard.ui.screens

import androidx.compose.ui.res.stringResource
import com.troyadev.foodguard.R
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import com.troyadev.foodguard.data.model.ExpiryStatus
import com.troyadev.foodguard.data.model.FoodCategory
import com.troyadev.foodguard.data.model.FoodView
import com.troyadev.foodguard.data.model.InventoryFilter
import com.troyadev.foodguard.data.model.StorageLocation
import com.troyadev.foodguard.ui.components.EmptyState
import com.troyadev.foodguard.ui.components.ErrorState
import com.troyadev.foodguard.ui.components.FoodCard
import com.troyadev.foodguard.ui.components.LoadingState
import com.troyadev.foodguard.ui.theme.PrimaryGreen
import com.troyadev.foodguard.ui.theme.SecondaryGreen
import com.troyadev.foodguard.ui.theme.SecondaryText
import com.troyadev.foodguard.viewmodel.LoadState

@Composable
fun InventoryScreen(
    inventoryState: LoadState<List<FoodView>>,
    currentFilter: InventoryFilter,
    revision: Long,
    onFilterChange: (InventoryFilter, Boolean) -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember(currentFilter.q) { mutableStateOf(currentFilter.q) }

    LaunchedEffect(revision) {
        onFilterChange(currentFilter, false)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = PrimaryGreen,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.fg_ui_013))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    searchQuery = query
                    onFilterChange(currentFilter.copy(q = query), true)
                },
                placeholder = { Text(stringResource(R.string.fg_ui_015)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SecondaryText) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            onFilterChange(currentFilter.copy(q = ""), false)
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.fg_ui_016), tint = SecondaryText)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    focusedLabelColor = PrimaryGreen
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Row 1: Expiry Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = currentFilter.expiryStatus == null,
                    onClick = { onFilterChange(currentFilter.copy(expiryStatus = null), false) },
                    label = { Text(stringResource(R.string.fg_ui_017)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )

                ExpiryStatus.entries.forEach { status ->
                    FilterChip(
                        selected = currentFilter.expiryStatus == status,
                        onClick = {
                            val newStatus = if (currentFilter.expiryStatus == status) null else status
                            onFilterChange(currentFilter.copy(expiryStatus = newStatus), false)
                        },
                        label = { Text(status.zh) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SecondaryGreen,
                            selectedLabelColor = PrimaryGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Filter Row 2: Category
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = currentFilter.category == null,
                    onClick = { onFilterChange(currentFilter.copy(category = null), false) },
                    label = { Text(stringResource(R.string.fg_ui_018)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )

                FoodCategory.entries.forEach { category ->
                    FilterChip(
                        selected = currentFilter.category == category,
                        onClick = {
                            val newCategory = if (currentFilter.category == category) null else category
                            onFilterChange(currentFilter.copy(category = newCategory), false)
                        },
                        label = { Text(category.zh) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SecondaryGreen,
                            selectedLabelColor = PrimaryGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Filter Row 3: Storage Location (F01)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = currentFilter.storageLocation == null,
                    onClick = { onFilterChange(currentFilter.copy(storageLocation = null), false) },
                    label = { Text(stringResource(R.string.fg_ui_019)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )

                StorageLocation.entries.forEach { storage ->
                    FilterChip(
                        selected = currentFilter.storageLocation == storage,
                        onClick = {
                            val newStorage = if (currentFilter.storageLocation == storage) null else storage
                            onFilterChange(currentFilter.copy(storageLocation = newStorage), false)
                        },
                        label = { Text(storage.zh) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SecondaryGreen,
                            selectedLabelColor = PrimaryGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Inventory Content List
            when (inventoryState) {
                is LoadState.Loading -> LoadingState()
                is LoadState.Error -> ErrorState(
                    message = inventoryState.failure.zh,
                    onRetry = { onFilterChange(currentFilter, false) }
                )
                is LoadState.Data -> {
                    val foods = inventoryState.value
                    val hasFilters = currentFilter.q.isNotEmpty() ||
                            currentFilter.category != null ||
                            currentFilter.storageLocation != null ||
                            currentFilter.expiryStatus != null

                    if (foods.isEmpty()) {
                        EmptyState(
                            message = if (hasFilters) stringResource(R.string.fg_ui_020) else stringResource(R.string.fg_ui_021),
                            onAction = onNavigateToAdd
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
