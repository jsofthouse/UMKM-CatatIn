package com.example.umkmcatatin.data.local

import androidx.room.TypeConverter
import com.example.umkmcatatin.data.local.entity.OrderChannel
import com.example.umkmcatatin.data.local.entity.OrderStatus

class Converters {
    @TypeConverter
    fun fromOrderChannel(value: OrderChannel): String = value.name

    @TypeConverter
    fun toOrderChannel(value: String): OrderChannel = OrderChannel.valueOf(value)

    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = OrderStatus.valueOf(value)
}
