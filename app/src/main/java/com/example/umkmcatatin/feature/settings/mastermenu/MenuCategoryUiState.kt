package com.example.umkmcatatin.feature.settings.mastermenu

import com.example.umkmcatatin.domain.model.MenuCategory

data class MenuCategoryUiState(
    val categories: List<MenuCategory> = emptyList(),
    val newCategoryName: String = "",
    val toast: String? = null
)
