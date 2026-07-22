package id.jsofthouse.umkmcatatin.navigation

sealed class Screen(val route: String, val label: String) {
    data object Dashboard : Screen("dashboard", "Dashboard")
    data object Pesanan : Screen("pesanan", "Pesanan")
    data object Catat : Screen("catat", "Catat")
    data object Keuangan : Screen("keuangan", "Keuangan")

    companion object {
        val bottomNavScreens = listOf(Dashboard, Pesanan, Catat, Keuangan)
    }
}
