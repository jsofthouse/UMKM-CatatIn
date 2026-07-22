package id.jsofthouse.umkmcatatin.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemAliasEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemAliasDao {
    @Query("SELECT * FROM menu_item_alias WHERE menuItemId = :menuItemId ORDER BY isAutoLearned ASC, aliasText ASC")
    fun observeByMenuId(menuItemId: Long): Flow<List<MenuItemAliasEntity>>

    /** Semua alias, semua menu — basis index matching parsing WA (lihat MenuRepository.observeMatchContext). */
    @Query("SELECT * FROM menu_item_alias")
    fun observeAll(): Flow<List<MenuItemAliasEntity>>

    @Insert
    suspend fun insert(alias: MenuItemAliasEntity): Long

    @Delete
    suspend fun delete(alias: MenuItemAliasEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM menu_item_alias WHERE menuItemId = :menuItemId AND aliasText = :aliasText)")
    suspend fun existsForMenu(menuItemId: Long, aliasText: String): Boolean
}
