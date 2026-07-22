package id.jsofthouse.umkmcatatin.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import id.jsofthouse.umkmcatatin.data.local.entity.MenuCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuCategoryDao {
    @Query("SELECT * FROM menu_category ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<MenuCategoryEntity>>

    @Query("SELECT * FROM menu_category WHERE id = :id")
    suspend fun getById(id: Long): MenuCategoryEntity?

    @Insert
    suspend fun insert(category: MenuCategoryEntity): Long

    @Update
    suspend fun update(category: MenuCategoryEntity)

    /** Aman: FK menu_item.categoryId pakai ON DELETE SET_NULL, menu terkait tidak ikut terhapus. */
    @Delete
    suspend fun delete(category: MenuCategoryEntity)

    @Query("UPDATE menu_category SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Long, sortOrder: Int)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM menu_category")
    suspend fun nextSortOrder(): Int
}
