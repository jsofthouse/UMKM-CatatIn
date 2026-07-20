package com.example.umkmcatatin.domain.model

import com.example.umkmcatatin.data.local.entity.OrderChannel
import com.example.umkmcatatin.data.local.entity.OrderStatus

data class Order(
    val id: Long,
    val customerName: String,
    val channel: OrderChannel,
    val status: OrderStatus,
    val orderDate: Long,
    val rawWaText: String?,
    val note: String?,
    val totalAmount: Long,
    val items: List<OrderItem>
)

data class OrderItem(
    val menuItemId: Long,
    val name: String,
    val price: Long,
    val qty: Int
)
