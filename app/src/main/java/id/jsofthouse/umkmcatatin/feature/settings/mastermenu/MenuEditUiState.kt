package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuCategory
import id.jsofthouse.umkmcatatin.domain.model.MenuItemAlias

data class MenuEditUiState(
    val canManageAliases: Boolean = false,
    val name: String = "",
    val price: String = "",
    val categoryId: Long? = null,
    val categories: List<MenuCategory> = emptyList(),
    val status: MenuItemStatus = MenuItemStatus.ACTIVE,
    val sortOrder: String = "0",
    val aliases: List<MenuItemAlias> = emptyList(),
    val newAliasText: String = "",
    val toast: String? = null
)
