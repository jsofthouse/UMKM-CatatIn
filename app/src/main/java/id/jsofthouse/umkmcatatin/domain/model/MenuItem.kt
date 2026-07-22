package id.jsofthouse.umkmcatatin.domain.model

import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus

data class MenuItem(
    val id: Long,
    val name: String,
    val price: Long,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val status: MenuItemStatus = MenuItemStatus.ACTIVE,
    val sortOrder: Int = 0
)
