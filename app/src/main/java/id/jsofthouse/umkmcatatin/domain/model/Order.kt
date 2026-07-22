package id.jsofthouse.umkmcatatin.domain.model

import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus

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
