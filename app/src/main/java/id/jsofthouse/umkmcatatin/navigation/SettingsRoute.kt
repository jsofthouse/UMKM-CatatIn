package id.jsofthouse.umkmcatatin.navigation

sealed class SettingsRoute(val route: String, val label: String) {
    data object Settings : SettingsRoute("settings", "Pengaturan")
    data object StoreProfile : SettingsRoute("settings/profil-toko", "Profil Toko")
    data object MasterMenu : SettingsRoute("settings/master-menu", "Master Menu")
    data object PrinterThermal : SettingsRoute("settings/printer-thermal", "Printer Thermal")
    data object Tampilan : SettingsRoute("settings/tampilan", "Tampilan")
    data object BackupRestore : SettingsRoute("settings/backup-restore", "Backup & Restore")
    data object About : SettingsRoute("settings/tentang", "Tentang")

    companion object {
        val all = listOf(Settings, StoreProfile, MasterMenu, PrinterThermal, Tampilan, BackupRestore, About)
    }
}
