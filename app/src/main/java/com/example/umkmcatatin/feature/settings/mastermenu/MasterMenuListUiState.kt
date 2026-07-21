package com.example.umkmcatatin.feature.settings.mastermenu

import com.example.umkmcatatin.domain.model.MenuItem

enum class MenuStatusFilter { SEMUA, AKTIF, HIDDEN, HABIS, ARSIP }

data class MenuGroupUi(val categoryLabel: String, val items: List<MenuItem>)

data class MasterMenuListUiState(
    val searchQuery: String = "",
    val statusFilter: MenuStatusFilter = MenuStatusFilter.SEMUA,
    val groups: List<MenuGroupUi> = emptyList(),
    val toast: String? = null
)
