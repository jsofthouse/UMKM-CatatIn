package com.example.umkmcatatin.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.umkmcatatin.data.local.dao.CustomerDao
import com.example.umkmcatatin.data.local.dao.IgnoreWordDao
import com.example.umkmcatatin.data.local.dao.MenuCategoryDao
import com.example.umkmcatatin.data.local.dao.MenuItemAliasDao
import com.example.umkmcatatin.data.local.dao.MenuItemDao
import com.example.umkmcatatin.data.local.dao.OrderDao
import com.example.umkmcatatin.data.local.dao.StoreDao
import com.example.umkmcatatin.data.local.entity.CustomerEntity
import com.example.umkmcatatin.data.local.entity.IgnoreWordEntity
import com.example.umkmcatatin.data.local.entity.MenuCategoryEntity
import com.example.umkmcatatin.data.local.entity.MenuItemAliasEntity
import com.example.umkmcatatin.data.local.entity.MenuItemEntity
import com.example.umkmcatatin.data.local.entity.OrderEntity
import com.example.umkmcatatin.data.local.entity.OrderItemEntity
import com.example.umkmcatatin.data.local.entity.StoreEntity

@Database(
    entities = [
        MenuItemEntity::class,
        MenuCategoryEntity::class,
        MenuItemAliasEntity::class,
        IgnoreWordEntity::class,
        CustomerEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        StoreEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun menuItemDao(): MenuItemDao
    abstract fun menuCategoryDao(): MenuCategoryDao
    abstract fun menuItemAliasDao(): MenuItemAliasDao
    abstract fun ignoreWordDao(): IgnoreWordDao
    abstract fun customerDao(): CustomerDao
    abstract fun orderDao(): OrderDao
    abstract fun storeDao(): StoreDao

    companion object {
        const val DATABASE_NAME = "umkm_catatin.db"
    }
}
