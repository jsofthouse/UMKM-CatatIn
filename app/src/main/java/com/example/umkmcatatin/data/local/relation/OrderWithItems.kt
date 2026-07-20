package com.example.umkmcatatin.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.umkmcatatin.data.local.entity.CustomerEntity
import com.example.umkmcatatin.data.local.entity.OrderEntity
import com.example.umkmcatatin.data.local.entity.OrderItemEntity

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItemEntity>,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: CustomerEntity?
)
