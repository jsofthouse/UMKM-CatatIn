package com.example.umkmcatatin.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.umkmcatatin.data.local.dao.CustomerDao
import com.example.umkmcatatin.data.local.dao.MenuItemDao
import com.example.umkmcatatin.data.local.dao.OrderDao
import com.example.umkmcatatin.data.local.dao.StoreDao
import com.example.umkmcatatin.data.local.entity.CustomerEntity
import com.example.umkmcatatin.data.local.entity.MenuItemEntity
import com.example.umkmcatatin.data.local.entity.OrderEntity
import com.example.umkmcatatin.data.local.entity.OrderItemEntity
import com.example.umkmcatatin.data.local.entity.StoreEntity

@Database(
    entities = [
        MenuItemEntity::class,
        CustomerEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        StoreEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun menuItemDao(): MenuItemDao
    abstract fun customerDao(): CustomerDao
    abstract fun orderDao(): OrderDao
    abstract fun storeDao(): StoreDao

    companion object {
        const val DATABASE_NAME = "umkm_catatin.db"
    }
}
