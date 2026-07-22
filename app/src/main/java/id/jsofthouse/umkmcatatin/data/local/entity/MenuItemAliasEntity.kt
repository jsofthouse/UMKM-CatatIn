package id.jsofthouse.umkmcatatin.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "menu_item_alias",
    foreignKeys = [
        ForeignKey(
            entity = MenuItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["menuItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("menuItemId"), Index("aliasText")]
)
data class MenuItemAliasEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val menuItemId: Long,
    val aliasText: String,
    val isAutoLearned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
