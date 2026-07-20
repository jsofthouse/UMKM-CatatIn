package com.example.umkmcatatin.feature.order

import com.example.umkmcatatin.data.local.entity.OrderStatus
import com.example.umkmcatatin.domain.model.Order

data class StatusFilterOption(
    val status: OrderStatus?, // null = "Semua"
    val label: String,
    val count: Int,
    val selected: Boolean
)

data class OrderListUiState(
    val filters: List<StatusFilterOption> = emptyList(),
    val filteredOrders: List<Order> = emptyList(),
    val selectedOrder: Order? = null
)
