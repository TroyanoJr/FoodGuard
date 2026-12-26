package com.troyadev.foodguard.ui.screens

import androidx.compose.ui.res.stringResource
import com.troyadev.foodguard.R
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.troyadev.foodguard.data.model.BusinessDates
import com.troyadev.foodguard.data.model.FoodCategory
import com.troyadev.foodguard.data.model.FoodDraft
import com.troyadev.foodguard.data.model.FoodStatus
import com.troyadev.foodguard.data.model.FoodUnit
import com.troyadev.foodguard.data.model.FoodValidation
import com.troyadev.foodguard.data.model.FoodView
import com.troyadev.foodguard.data.model.StorageLocation
import com.troyadev.foodguard.ui.components.ConfirmDialog
import com.troyadev.foodguard.ui.components.ErrorState
import com.troyadev.foodguard.ui.components.LoadingState
import com.troyadev.foodguard.ui.theme.ErrorRed
import com.troyadev.foodguard.ui.theme.PrimaryGreen
import com.troyadev.foodguard.ui.theme.PrimaryText
import com.troyadev.foodguard.ui.theme.SurfaceWhite
import com.troyadev.foodguard.viewmodel.LoadState
import com.troyadev.foodguard.viewmodel.MutationState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodFormScreen(
    foodId: Long?,
    detailState: LoadState<FoodView>,
    mutationState: MutationState,
    onLoadDetail: (Long) -> Unit,
    onSaveFood: (draft: FoodDraft, id: Long?) -> Unit,
    onNavigateBack: () -> Unit,
    onClearMutation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isEdit = foodId != null

    LaunchedEffect(foodId) {
        if (isEdit && foodId != null) {
            onLoadDetail(foodId)
        }
    }

    val loadedFood = (detailState as? LoadState.Data)?.value?.takeIf { it.id == foodId }

    // F08: Form State Preservation using rememberSaveable
    var draftName by rememberSaveable(foodId) { mutableStateOf("") }
    var draftCategory by rememberSaveable(foodId) { mutableStateOf<String?>(null) }
    var draftStorage by rememberSaveable(foodId) { mutableStateOf<String?>(null) }
    var draftQuantity by rememberSaveable(foodId) { mutableStateOf("") }
    var draftUnit by rememberSaveable(foodId) { mutableStateOf<String?>(null) }
    var draftPrice by rememberSaveable(foodId) { mutableStateOf("") }
    var draftPurchaseDate by rememberSaveable(foodId) { mutableStateOf(BusinessDates.today()) }
    var draftExpirationDate by rememberSaveable(foodId) { mutableStateOf("") }

    var initialized by rememberSaveable(foodId) { mutableStateOf(!isEdit) }

    // F09: Edit Initialization once matching active food is loaded
    if (isEdit && loadedFood != null && loadedFood.status == FoodStatus.ACTIVE && !initialized) {
        draftName = loadedFood.name
        draftCategory = loadedFood.category.name
        draftStorage = loadedFood.storageLocation.name
        draftQuantity = loadedFood.quantity.toPlainString()
        draftUnit = loadedFood.unit.name
        draftPrice = loadedFood.purchasePrice.toPlainString()
        draftPurchaseDate = loadedFood.purchaseDate
        draftExpirationDate = loadedFood.expirationDate
        initialized = true
    }

    val categoryEnum = draftCategory?.let { runCatching { FoodCategory.valueOf(it) }.getOrNull() }
    val storageEnum = draftStorage?.let { runCatching { StorageLocation.valueOf(it) }.getOrNull() }
    val unitEnum = draftUnit?.let { runCatching { FoodUnit.valueOf(it) }.getOrNull() }

    val currentDraft = FoodDraft(
        name = draftName,
        category = categoryEnum,
        storageLocation = storageEnum,
        quantity = draftQuantity,
        unit = unitEnum,
        purchasePrice = draftPrice,
        purchaseDate = draftPurchaseDate,
        expirationDate = draftExpirationDate
    )

    val isSaving = mutationState is MutationState.Loading || mutationState is MutationState.Success
    val mutationError = (mutationState as? MutationState.Error)?.failure
    var showReloadConfirmation by remember { mutableStateOf(false) }
    if (showReloadConfirmation) {
        ConfirmDialog(
            title = stringResource(R.string.fg_ui_112),
            message = stringResource(R.string.fg_ui_113),
            onConfirm = {
                showReloadConfirmation = false
                initialized = false
                onClearMutation()
                foodId?.let(onLoadDetail)
            },
            onDismiss = { showReloadConfirmation = false }
        )
    }

    // F05: Disable Back Navigation while write is pending
    BackHandler { if (!isSaving) { onClearMutation(); onNavigateBack() } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEdit) stringResource(R.string.fg_ui_090) else stringResource(R.string.fg_ui_013),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (!isSaving) {
                                onClearMutation()
                                onNavigateBack()
                            }
                        },
                        enabled = !isSaving
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.fg_ui_038))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { innerPadding ->
        if (isEdit && loadedFood != null && loadedFood.status != FoodStatus.ACTIVE) {
            ErrorState(message = stringResource(R.string.fg_ui_091), onRetry = { onClearMutation(); onNavigateBack() }, modifier = Modifier.padding(innerPadding), retryText = stringResource(R.string.fg_ui_038))
        } else if (isEdit && (!initialized || loadedFood == null)) {
            if (detailState is LoadState.Loading) {
                LoadingState(modifier = Modifier.padding(innerPadding))
            } else if (detailState is LoadState.Error) {
                ErrorState(
                    message = detailState.failure.zh,
                    onRetry = { foodId?.let(onLoadDetail) },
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
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // F04: Mutation Error Banner
                        if (mutationError != null) {
                            val isNetworkError = mutationError.code == "NETWORK_ERROR"
                            val isConflict = mutationError.code == "CONCURRENT_MODIFICATION" || mutationError.code == "BATCH_COMPLETED"
                            val message = when {
                                isNetworkError -> stringResource(R.string.fg_ui_092)
                                isConflict -> stringResource(R.string.fg_ui_093)
                                else -> mutationError.zh
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(text = message, style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                                    if (isEdit && (isConflict || isNetworkError)) {
                                        Button(onClick = { showReloadConfirmation = true }) {
                                            Text(stringResource(R.string.fg_ui_094))
                                        }
                                    }
                                }
                            }
                        }

                        // Name
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            label = { Text(stringResource(R.string.fg_ui_095)) },
                            placeholder = { Text(stringResource(R.string.fg_ui_096)) },
                            singleLine = true,
                            enabled = !isSaving,
                            isError = mutationError?.fields?.containsKey("name") == true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                        )
                        mutationError?.fields?.get("name")?.let { code ->
                            Text(FoodValidation.translateFieldError("name", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                        }

                        // Category Dropdown
                        var categoryExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded && !isSaving,
                            onExpandedChange = { if (!isSaving) categoryExpanded = !categoryExpanded }
                        ) {
                            OutlinedTextField(
                                value = categoryEnum?.zh ?: "",
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isSaving,
                                label = { Text(stringResource(R.string.fg_ui_097)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                isError = mutationError?.fields?.containsKey("category") == true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                            )
                            ExposedDropdownMenu(
                                expanded = categoryExpanded && !isSaving,
                                onDismissRequest = { categoryExpanded = false }
                            ) {
                                FoodCategory.entries.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category.zh) },
                                        onClick = {
                                            draftCategory = category.name
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        mutationError?.fields?.get("category")?.let { code ->
                            Text(FoodValidation.translateFieldError("category", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                        }

                        // Storage Location Dropdown
                        var storageExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = storageExpanded && !isSaving,
                            onExpandedChange = { if (!isSaving) storageExpanded = !storageExpanded }
                        ) {
                            OutlinedTextField(
                                value = storageEnum?.zh ?: "",
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isSaving,
                                label = { Text(stringResource(R.string.fg_ui_098)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = storageExpanded) },
                                isError = mutationError?.fields?.containsKey("storageLocation") == true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                            )
                            ExposedDropdownMenu(
                                expanded = storageExpanded && !isSaving,
                                onDismissRequest = { storageExpanded = false }
                            ) {
                                StorageLocation.entries.forEach { storage ->
                                    DropdownMenuItem(
                                        text = { Text(storage.zh) },
                                        onClick = {
                                            draftStorage = storage.name
                                            storageExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        mutationError?.fields?.get("storageLocation")?.let { code ->
                            Text(FoodValidation.translateFieldError("storageLocation", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                        }

                        // F07: KeyboardType.Decimal for Quantity & Unit
                        AdaptiveFoodPair(
                            first = { fieldModifier ->
                                Column(modifier = fieldModifier) {
                                OutlinedTextField(
                                    value = draftQuantity,
                                    onValueChange = { draftQuantity = it },
                                    label = { Text(stringResource(R.string.fg_ui_099)) },
                                    singleLine = true,
                                    enabled = !isSaving,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    isError = mutationError?.fields?.containsKey("quantity") == true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                                )
                                mutationError?.fields?.get("quantity")?.let { code ->
                                    Text(FoodValidation.translateFieldError("quantity", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                                }
                                }
                            },
                            second = { fieldModifier ->
                                Column(modifier = fieldModifier) {
                                var unitExpanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = unitExpanded && !isSaving,
                                    onExpandedChange = { if (!isSaving) unitExpanded = !unitExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = unitEnum?.zh ?: "",
                                        onValueChange = {},
                                        readOnly = true,
                                        enabled = !isSaving,
                                        label = { Text(stringResource(R.string.fg_ui_100)) },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                                        isError = mutationError?.fields?.containsKey("unit") == true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = unitExpanded && !isSaving,
                                        onDismissRequest = { unitExpanded = false }
                                    ) {
                                        FoodUnit.entries.forEach { unit ->
                                            DropdownMenuItem(
                                                text = { Text(unit.zh) },
                                                onClick = {
                                                    draftUnit = unit.name
                                                    unitExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                mutationError?.fields?.get("unit")?.let { code ->
                                    Text(FoodValidation.translateFieldError("unit", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                                }
                                }
                            }
                        )

                        // F07: KeyboardType.Decimal for Purchase Price
                        OutlinedTextField(
                            value = draftPrice,
                            onValueChange = { draftPrice = it },
                            label = { Text(stringResource(R.string.fg_ui_101)) },
                            placeholder = { Text(stringResource(R.string.fg_ui_102)) },
                            singleLine = true,
                            enabled = !isSaving,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = mutationError?.fields?.containsKey("purchasePrice") == true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                        )
                        mutationError?.fields?.get("purchasePrice")?.let { code ->
                            Text(FoodValidation.translateFieldError("purchasePrice", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                        }

                        // Purchase Date & Expiration Date
                        AdaptiveFoodPair(
                            first = { fieldModifier ->
                                Column(modifier = fieldModifier) {
                                OutlinedTextField(
                                    value = draftPurchaseDate,
                                    onValueChange = { draftPurchaseDate = it },
                                    label = { Text(stringResource(R.string.fg_ui_103)) },
                                    placeholder = { Text("YYYY-MM-DD") },
                                    singleLine = true,
                                    enabled = !isSaving,
                                    isError = mutationError?.fields?.containsKey("purchaseDate") == true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                                )
                                mutationError?.fields?.get("purchaseDate")?.let { code ->
                                    Text(FoodValidation.translateFieldError("purchaseDate", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                                }
                                }
                            },
                            second = { fieldModifier ->
                                Column(modifier = fieldModifier) {
                                OutlinedTextField(
                                    value = draftExpirationDate,
                                    onValueChange = { draftExpirationDate = it },
                                    label = { Text(stringResource(R.string.fg_ui_104)) },
                                    placeholder = { Text("YYYY-MM-DD") },
                                    singleLine = true,
                                    enabled = !isSaving,
                                    isError = mutationError?.fields?.containsKey("expirationDate") == true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                                )
                                mutationError?.fields?.get("expirationDate")?.let { code ->
                                    Text(FoodValidation.translateFieldError("expirationDate", code), style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                                }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { onSaveFood(currentDraft, foodId) },
                            enabled = !isSaving,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen,
                                contentColor = Color.White
                            )
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (isEdit) stringResource(R.string.fg_ui_105) else stringResource(R.string.fg_ui_106),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptiveFoodPair(first: @Composable (Modifier) -> Unit, second: @Composable (Modifier) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 320.dp || LocalDensity.current.fontScale >= 1.3f) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                first(Modifier.fillMaxWidth())
                second(Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                first(Modifier.weight(1f))
                second(Modifier.weight(1f))
            }
        }
    }
}
