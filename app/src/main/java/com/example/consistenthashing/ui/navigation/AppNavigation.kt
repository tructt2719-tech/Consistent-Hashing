package com.example.consistenthashing.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.consistenthashing.ui.components.NavTab
import com.example.consistenthashing.ui.screen.ComparisonScreen
import com.example.consistenthashing.ui.screen.ConsistentHashingScreen
import com.example.consistenthashing.ui.screen.HomeScreen
import com.example.consistenthashing.ui.screen.KeyLookupScreen
import com.example.consistenthashing.ui.screen.RehashingScreen
import com.example.consistenthashing.ui.screen.ServerLookupScreen
import com.example.consistenthashing.ui.screen.TraditionalHashingScreen
import com.example.consistenthashing.ui.screen.VirtualNodesScreen
import com.example.consistenthashing.ui.viewmodel.HashingViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    viewModel: HashingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snapshot = uiState.snapshot

    fun onTabSelected(tab: NavTab) {
        val targetRoute = when (tab) {
            NavTab.HOME -> Screen.Home.route
            NavTab.COMPARE -> Screen.Comparison.route
        }
        if (navController.currentDestination?.route != targetRoute) {
            navController.navigate(targetRoute) {
                popUpTo(Screen.Home.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun onBackClick() {
        if (!navController.popBackStack()) {
            navController.navigate(Screen.Home.route)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                snapshot = snapshot,
                onNavigateToTraditional = { viewModel.selectAlgorithm(com.example.consistenthashing.ui.viewmodel.HashingAlgorithm.TRADITIONAL); navController.navigate(Screen.Traditional.route) },
                onNavigateToConsistent = { viewModel.selectAlgorithm(com.example.consistenthashing.ui.viewmodel.HashingAlgorithm.CONSISTENT); navController.navigate(Screen.Consistent.route) },
                onTabSelected = ::onTabSelected
            )
        }

        composable(Screen.Traditional.route) {
            TraditionalHashingScreen(
                snapshot = snapshot,
                onBackClick = ::onBackClick,
                onAddServersWithNames = { names -> viewModel.addServersWithNames(names) },
                onRemoveServers = { count -> viewModel.removeServers(count) },
                onAddKeysWithValues = { values -> viewModel.addKeysWithValues(values) },
                onRemoveKeys = { count -> viewModel.removeKeys(count) },
                onNavigateToRehashing = { viewModel.selectAlgorithm(com.example.consistenthashing.ui.viewmodel.HashingAlgorithm.TRADITIONAL); navController.navigate(Screen.Rehashing.route) },
                onTabSelected = ::onTabSelected
            )
        }

        composable(Screen.Consistent.route) {
            ConsistentHashingScreen(
                snapshot = snapshot,
                isHashRingDirty = uiState.isHashRingDirty,
                onBackClick = ::onBackClick,
                onAddServersWithNames = { names -> viewModel.addServersWithNames(names) },
                onRemoveServers = { count -> viewModel.removeServers(count) },
                onAddKeysWithValues = { values -> viewModel.addKeysWithValues(values) },
                onRemoveKeys = { count -> viewModel.removeKeys(count) },
                onUpdateHashRing = { viewModel.updateHashRing() },
                onNavigateToVirtualNodes = { navController.navigate(Screen.VirtualNodes.route) },
                onNavigateToRehashing = { viewModel.selectAlgorithm(com.example.consistenthashing.ui.viewmodel.HashingAlgorithm.CONSISTENT); navController.navigate(Screen.Rehashing.route) },
                onTabSelected = ::onTabSelected
            )
        }

        composable(Screen.VirtualNodes.route) {
            VirtualNodesScreen(
                snapshot = snapshot,
                onBackClick = ::onBackClick,
                onConfigureVirtualNodes = { enabled, count -> viewModel.configureVirtualNodes(enabled, count) },
                onTabSelected = ::onTabSelected
            )
        }

        composable(Screen.Rehashing.route) {
            RehashingScreen(
                snapshot = snapshot,
                selectedAlgorithm = uiState.selectedAlgorithm,
                onSelectAlgorithm = viewModel::selectAlgorithm,
                onBackClick = ::onBackClick,
                onTabSelected = ::onTabSelected
            )
        }

        composable(Screen.Comparison.route) {
            ComparisonScreen(
                snapshot = snapshot,
                appliedMessage = uiState.message,
                onBackClick = ::onBackClick,
                onSetServerCount = { count -> viewModel.setServerCount(count) },
                onSetKeyCount = { count -> viewModel.setKeyCount(count) },
                onApplyConfig = { s, k -> viewModel.applyServerAndKeyCount(s, k) },
                onNavigateToKeyLookup = { navController.navigate(Screen.KeyLookup.route) },
                onNavigateToServerLookup = { navController.navigate(Screen.ServerLookup.route) },
                onTabSelected = ::onTabSelected
            )
        }

        composable(Screen.KeyLookup.route) {
            KeyLookupScreen(
                snapshot = snapshot,
                onBackClick = ::onBackClick,
                onSwitchToServerLookup = { navController.navigate(Screen.ServerLookup.route) },
                onLookupTraditional = viewModel::lookupTraditional,
                onLookupConsistent = viewModel::lookupConsistent,
                onTabSelected = ::onTabSelected
            )
        }

        composable(Screen.ServerLookup.route) {
            ServerLookupScreen(
                snapshot = snapshot,
                onBackClick = ::onBackClick,
                onSwitchToKeyLookup = { navController.navigate(Screen.KeyLookup.route) },
                onTabSelected = ::onTabSelected
            )
        }
    }
}
