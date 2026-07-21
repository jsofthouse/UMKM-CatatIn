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
import com.example.umkmcatatin.feature.settings.ComingSoonScreen
import com.example.umkmcatatin.feature.settings.SettingsScreen
import com.example.umkmcatatin.feature.settings.about.AboutScreen
import com.example.umkmcatatin.feature.settings.storeprofile.StoreProfileScreen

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
        composable(SettingsRoute.Settings.route) {
            SettingsScreen(
                onNavigate = { route -> navController.navigate(route.route) }
            )
        }
        composable(SettingsRoute.StoreProfile.route) {
            StoreProfileScreen()
        }
        composable(SettingsRoute.PrinterThermal.route) {
            ComingSoonScreen(title = SettingsRoute.PrinterThermal.label)
        }
        composable(SettingsRoute.Tampilan.route) {
            ComingSoonScreen(title = SettingsRoute.Tampilan.label)
        }
        composable(SettingsRoute.BackupRestore.route) {
            ComingSoonScreen(title = SettingsRoute.BackupRestore.label)
        }
        composable(SettingsRoute.About.route) {
            AboutScreen()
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
