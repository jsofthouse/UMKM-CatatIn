package com.example.umkmcatatin.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.umkmcatatin.feature.dashboard.DashboardScreen
import com.example.umkmcatatin.feature.finance.FinanceScreen
import com.example.umkmcatatin.feature.order.OrderListScreen
import com.example.umkmcatatin.feature.order.catat.CatatOrderScreen

@Composable
fun AppNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToPesanan = { navController.navigateToTab(Screen.Pesanan) }
            )
        }
        composable(Screen.Pesanan.route) {
            OrderListScreen()
        }
        composable(Screen.Catat.route) {
            CatatOrderScreen(
                onOrderSaved = { navController.navigateToTab(Screen.Pesanan) }
            )
        }
        composable(Screen.Keuangan.route) {
            FinanceScreen()
        }
    }
}

private fun NavHostController.navigateToTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
