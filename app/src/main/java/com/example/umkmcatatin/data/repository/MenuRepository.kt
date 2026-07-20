package com.example.umkmcatatin.data.repository

import com.example.umkmcatatin.data.local.dao.MenuItemDao
import com.example.umkmcatatin.domain.model.MenuItem
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class MenuRepository @Inject constructor(
    private val menuItemDao: MenuItemDao
) {
    fun observeCatalog(): Flow<List<MenuItem>> =
        menuItemDao.observeActive().map { entities ->
            entities.map { MenuItem(id = it.id, name = it.name, price = it.price) }
        }
}
