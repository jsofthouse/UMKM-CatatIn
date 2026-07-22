package id.jsofthouse.umkmcatatin.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import id.jsofthouse.umkmcatatin.feature.dashboard.DashboardScreen
import id.jsofthouse.umkmcatatin.feature.finance.FinanceScreen
import id.jsofthouse.umkmcatatin.feature.order.OrderListScreen
import id.jsofthouse.umkmcatatin.feature.order.catat.CatatOrderScreen
import id.jsofthouse.umkmcatatin.feature.settings.ComingSoonScreen
import id.jsofthouse.umkmcatatin.feature.settings.SettingsScreen
import id.jsofthouse.umkmcatatin.feature.settings.about.AboutScreen
import id.jsofthouse.umkmcatatin.feature.settings.mastermenu.IgnoreWordScreen
import id.jsofthouse.umkmcatatin.feature.settings.mastermenu.MasterMenuListScreen
import id.jsofthouse.umkmcatatin.feature.settings.mastermenu.MenuCategoryScreen
import id.jsofthouse.umkmcatatin.feature.settings.mastermenu.MenuEditScreen
import id.jsofthouse.umkmcatatin.feature.settings.storeprofile.StoreProfileScreen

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
        composable(SettingsRoute.MasterMenu.route) {
            MasterMenuListScreen(
                onAddMenu = { navController.navigate(MasterMenuRoute.AddEdit.createRoute()) },
                onEditMenu = { id -> navController.navigate(MasterMenuRoute.AddEdit.createRoute(id)) },
                onManageCategories = { navController.navigate(MasterMenuRoute.Categories.route) },
                onManageIgnoreWords = { navController.navigate(MasterMenuRoute.IgnoreWords.route) }
            )
        }
        composable(
            MasterMenuRoute.AddEdit.route,
            arguments = listOf(navArgument("menuItemId") { type = NavType.LongType; defaultValue = -1L })
        ) {
            MenuEditScreen()
        }
        composable(MasterMenuRoute.Categories.route) {
            MenuCategoryScreen()
        }
        composable(MasterMenuRoute.IgnoreWords.route) {
            IgnoreWordScreen()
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
