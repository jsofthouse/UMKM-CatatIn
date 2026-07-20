package com.example.umkmcatatin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.umkmcatatin.data.local.entity.MenuItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemDao {
    @Query("SELECT * FROM menu_item WHERE isActive = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<MenuItemEntity>>

    @Insert
    suspend fun insertAll(items: List<MenuItemEntity>): List<Long>
}
