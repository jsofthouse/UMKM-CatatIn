package id.jsofthouse.umkmcatatin.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import id.jsofthouse.umkmcatatin.data.local.entity.CustomerEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderItemEntity

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItemEntity>,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: CustomerEntity?
)
