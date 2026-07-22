package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import id.jsofthouse.umkmcatatin.domain.model.MenuCategory

data class MenuCategoryUiState(
    val categories: List<MenuCategory> = emptyList(),
    val newCategoryName: String = "",
    val toast: String? = null
)
