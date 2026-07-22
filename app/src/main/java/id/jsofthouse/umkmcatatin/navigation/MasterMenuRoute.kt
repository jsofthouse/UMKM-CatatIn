package id.jsofthouse.umkmcatatin.navigation

sealed class MasterMenuRoute(val route: String, val label: String) {
    data object List : MasterMenuRoute("settings/master-menu", "Master Menu")
    data object AddEdit : MasterMenuRoute("settings/master-menu/edit?menuItemId={menuItemId}", "Tambah/Edit Menu") {
        fun createRoute(menuItemId: Long? = null) = "settings/master-menu/edit?menuItemId=${menuItemId ?: -1}"
    }
    data object Categories : MasterMenuRoute("settings/master-menu/kategori", "Kelola Kategori")
    data object IgnoreWords : MasterMenuRoute("settings/master-menu/ignore-words", "Ignore Words")

    companion object {
        val all = listOf(List, AddEdit, Categories, IgnoreWords)
    }
}
