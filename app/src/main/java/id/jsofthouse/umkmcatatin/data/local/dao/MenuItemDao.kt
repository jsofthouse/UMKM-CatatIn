package id.jsofthouse.umkmcatatin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemEntity
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemDao {
    /** Katalog ACTIVE-only — dipakai grid Order Manual & kandidat matching parsing WA. */
    @Query("SELECT * FROM menu_item WHERE status = 'ACTIVE' ORDER BY sortOrder ASC, name ASC")
    fun observeActiveCatalog(): Flow<List<MenuItemEntity>>

    /** Semua status (termasuk Arsip) — dipakai Daftar Menu di Master Menu. */
    @Query("SELECT * FROM menu_item ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<MenuItemEntity>>

    @Query("SELECT * FROM menu_item WHERE id = :id")
    suspend fun getById(id: Long): MenuItemEntity?

    @Insert
    suspend fun insertAll(items: List<MenuItemEntity>): List<Long>

    @Insert
    suspend fun insert(item: MenuItemEntity): Long

    @Query(
        "UPDATE menu_item SET name = :name, price = :price, categoryId = :categoryId, " +
            "status = :status, sortOrder = :sortOrder WHERE id = :id"
    )
    suspend fun update(id: Long, name: String, price: Long, categoryId: Long?, status: MenuItemStatus, sortOrder: Int)

    /** Satu-satunya jalan "hapus" menu dari UI — non-hard-delete, lihat Aturan Keras #4 CLAUDE.md. */
    @Query("UPDATE menu_item SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: MenuItemStatus)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM menu_item")
    suspend fun nextSortOrder(): Int
}
