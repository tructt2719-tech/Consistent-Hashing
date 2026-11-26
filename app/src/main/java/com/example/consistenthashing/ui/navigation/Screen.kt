package com.example.consistenthashing.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Traditional : Screen("traditional")
    object Consistent : Screen("consistent")
    object VirtualNodes : Screen("virtual_nodes")
    object Rehashing : Screen("rehashing")
    object Comparison : Screen("comparison")
    object KeyLookup : Screen("key_lookup")
    object ServerLookup : Screen("server_lookup")
}
