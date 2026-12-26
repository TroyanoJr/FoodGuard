package com.troyadev.foodguard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.consumeWindowInsets
import com.troyadev.foodguard.viewmodel.LoadState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.troyadev.foodguard.ui.components.FoodGuardBottomBar
import com.troyadev.foodguard.ui.components.bottomNavItems
import com.troyadev.foodguard.ui.screens.FoodDetailScreen
import com.troyadev.foodguard.ui.screens.FoodFormScreen
import com.troyadev.foodguard.ui.screens.HistoryScreen
import com.troyadev.foodguard.ui.screens.HomeScreen
import com.troyadev.foodguard.ui.screens.InitializationScreen
import com.troyadev.foodguard.ui.screens.InventoryScreen
import com.troyadev.foodguard.ui.screens.LoginScreen
import com.troyadev.foodguard.ui.screens.RegisterScreen
import com.troyadev.foodguard.ui.screens.StatisticsScreen
import com.troyadev.foodguard.viewmodel.FoodGuardViewModel
import com.troyadev.foodguard.viewmodel.HealthUiState
import com.troyadev.foodguard.viewmodel.MainViewModel
import com.troyadev.foodguard.viewmodel.MutationKind
import com.troyadev.foodguard.viewmodel.MutationState

@Composable
fun FoodGuardApp(
    mainViewModel: MainViewModel,
    foodGuardViewModel: FoodGuardViewModel
) {
    val healthState by mainViewModel.uiState.collectAsState()

    when (healthState) {
        is HealthUiState.Loading, is HealthUiState.Error -> {
            InitializationScreen(
                uiState = healthState,
                onRetry = { mainViewModel.checkHealth() }
            )
        }

        is HealthUiState.Success -> {
            AuthenticatedFoodGuardApp(foodGuardViewModel = foodGuardViewModel)
        }
    }
}

@Composable
private fun AuthenticatedFoodGuardApp(
    foodGuardViewModel: FoodGuardViewModel
) {
    val account by foodGuardViewModel.account.collectAsState()

    // F02: Separate Navigation Graphs for Unauthenticated vs Authenticated sessions
    if (account == null) {
        UnauthenticatedNavHost(foodGuardViewModel = foodGuardViewModel)
    } else {
        MainAppNavHost(foodGuardViewModel = foodGuardViewModel)
    }
}

@Composable
private fun UnauthenticatedNavHost(
    foodGuardViewModel: FoodGuardViewModel
) {
    val navController = rememberNavController()
    val authState by foodGuardViewModel.auth.collectAsState()
    val sessionMessage by foodGuardViewModel.sessionMessage.collectAsState()

    BackHandler(enabled = authState is LoadState.Loading) { }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                auth = authState,
                sessionMessage = sessionMessage,
                onLogin = { username, password ->
                    foodGuardViewModel.authenticate(register = false, username = username, password = password)
                },
                onNavigateToRegister = {
                    foodGuardViewModel.clearAuthError()
                    navController.navigate("register") { launchSingleTop = true }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                auth = authState,
                onRegister = { username, password, confirmation ->
                    foodGuardViewModel.authenticate(register = true, username = username, password = password, confirmation = confirmation)
                },
                onNavigateToLogin = {
                    foodGuardViewModel.clearAuthError()
                    navController.popBackStack("login", inclusive = false)
                }
            )
        }
    }
}

@Composable
private fun MainAppNavHost(
    foodGuardViewModel: FoodGuardViewModel
) {
    val navController = rememberNavController()

    val account by foodGuardViewModel.account.collectAsState()

    val dashboardState by foodGuardViewModel.dashboard.collectAsState()
    val inventoryState by foodGuardViewModel.inventory.collectAsState()
    val detailState by foodGuardViewModel.detail.collectAsState()
    val historyState by foodGuardViewModel.history.collectAsState()
    val statisticsState by foodGuardViewModel.statistics.collectAsState()

    val inventoryFilter by foodGuardViewModel.inventoryFilter.collectAsState()
    val historyFilter by foodGuardViewModel.historyFilter.collectAsState()
    val statisticsMonth by foodGuardViewModel.statisticsMonth.collectAsState()

    val mutationState by foodGuardViewModel.mutation.collectAsState()
    val revision by foodGuardViewModel.revision.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isMainDestination = bottomNavItems.any { it.route == currentRoute }

    // Consume success once, only for the destination that submitted the write.
    LaunchedEffect(mutationState, currentRoute) {
        val state = mutationState as? MutationState.Success ?: return@LaunchedEffect
        val routeId = navBackStackEntry?.arguments?.getLong("id")
        val matches = when (state.kind) {
            MutationKind.CREATE -> currentRoute == "add"
            MutationKind.UPDATE -> currentRoute == "edit/{id}" && routeId == state.id
            MutationKind.DELETE, MutationKind.COMPLETE -> currentRoute == "detail/{id}" && routeId == state.id
        }
        if (currentRoute == null) return@LaunchedEffect
        foodGuardViewModel.clearMutation()
        if (!matches) return@LaunchedEffect
        when (state.kind) {
            MutationKind.UPDATE -> {
                if (!navController.popBackStack("detail/{id}", inclusive = false)) {
                    navController.navigate("detail/${state.id}") { popUpTo("edit/{id}") { inclusive = true } }
                }
            }
            MutationKind.CREATE, MutationKind.DELETE, MutationKind.COMPLETE -> {
                navController.navigate("inventory") {
                    popUpTo("home") { inclusive = false }
                    launchSingleTop = true
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (isMainDestination) {
                FoodGuardBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        foodGuardViewModel.clearMutation()
                        navController.navigate(targetRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    account = account,
                    dashboardState = dashboardState,
                    revision = revision,
                    onLoadDashboard = { foodGuardViewModel.loadDashboard() },
                    onLogout = { foodGuardViewModel.logout() },
                    onNavigateToAdd = {
                        foodGuardViewModel.clearMutation()
                        navController.navigate("add")
                    },
                    onNavigateToDetail = { id ->
                        foodGuardViewModel.clearMutation()
                        navController.navigate("detail/$id")
                    },
                    onNavigateToStatistics = {
                        foodGuardViewModel.clearMutation()
                        navController.navigate("statistics") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable("inventory") {
                InventoryScreen(
                    inventoryState = inventoryState,
                    currentFilter = inventoryFilter,
                    revision = revision,
                    onFilterChange = { filter, debounce ->
                        foodGuardViewModel.loadInventory(filter = filter, debounce = debounce)
                    },
                    onNavigateToAdd = {
                        foodGuardViewModel.clearMutation()
                        navController.navigate("add")
                    },
                    onNavigateToDetail = { id ->
                        foodGuardViewModel.clearMutation()
                        navController.navigate("detail/$id")
                    }
                )
            }

            composable("add") {
                FoodFormScreen(
                    foodId = null,
                    detailState = detailState,
                    mutationState = mutationState,
                    onLoadDetail = { id -> foodGuardViewModel.loadDetail(id) },
                    onSaveFood = { draft, id -> foodGuardViewModel.saveFood(draft, id) },
                    onNavigateBack = { navController.popBackStack() },
                    onClearMutation = { foodGuardViewModel.clearMutation() }
                )
            }

            composable(
                route = "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val foodId = backStackEntry.arguments?.getLong("id") ?: 0L
                FoodDetailScreen(
                    foodId = foodId,
                    detailState = detailState,
                    mutationState = mutationState,
                    revision = revision,
                    onLoadDetail = { id -> foodGuardViewModel.loadDetail(id) },
                    onCompleteFood = { id, status -> foodGuardViewModel.completeFood(id, status) },
                    onDeleteFood = { id -> foodGuardViewModel.deleteFood(id) },
                    onNavigateToEdit = { id ->
                        foodGuardViewModel.clearMutation()
                        navController.navigate("edit/$id")
                    },
                    onNavigateBack = { navController.popBackStack() },
                    onClearMutation = { foodGuardViewModel.clearMutation() }
                )
            }

            composable(
                route = "edit/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val foodId = backStackEntry.arguments?.getLong("id") ?: 0L
                FoodFormScreen(
                    foodId = foodId,
                    detailState = detailState,
                    mutationState = mutationState,
                    onLoadDetail = { id -> foodGuardViewModel.loadDetail(id) },
                    onSaveFood = { draft, id -> foodGuardViewModel.saveFood(draft, id) },
                    onNavigateBack = { navController.popBackStack() },
                    onClearMutation = { foodGuardViewModel.clearMutation() }
                )
            }

            composable("history") {
                HistoryScreen(
                    historyState = historyState,
                    currentFilter = historyFilter,
                    revision = revision,
                    onFilterChange = { filter -> foodGuardViewModel.loadHistory(filter) },
                    onNavigateToDetail = { id ->
                        foodGuardViewModel.clearMutation()
                        navController.navigate("detail/$id")
                    }
                )
            }

            composable("statistics") {
                StatisticsScreen(
                    statisticsState = statisticsState,
                    currentMonth = statisticsMonth,
                    revision = revision,
                    onLoadStatistics = { month -> foodGuardViewModel.loadStatistics(month) }
                )
            }
        }
    }
}
