package com.example.umkmcatatin.feature.dashboard

import com.example.umkmcatatin.domain.model.Order

data class DashboardUiState(
    val storeName: String = "",
    val todayLabel: String = "",
    val omzetHariIniFormatted: String = "Rp0",
    val jumlahPesananHariIni: Int = 0,
    val pesananAktif: Int = 0,
    val recentOrders: List<Order> = emptyList(),
    val selectedOrder: Order? = null
)
