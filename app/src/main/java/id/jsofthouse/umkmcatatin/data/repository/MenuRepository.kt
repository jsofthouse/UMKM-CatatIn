package id.jsofthouse.umkmcatatin.data.repository

import id.jsofthouse.umkmcatatin.data.local.dao.IgnoreWordDao
import id.jsofthouse.umkmcatatin.data.local.dao.MenuCategoryDao
import id.jsofthouse.umkmcatatin.data.local.dao.MenuItemAliasDao
import id.jsofthouse.umkmcatatin.data.local.dao.MenuItemDao
import id.jsofthouse.umkmcatatin.data.local.entity.MenuCategoryEntity
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemAliasEntity
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemEntity
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import id.jsofthouse.umkmcatatin.data.local.entity.IgnoreWordEntity
import id.jsofthouse.umkmcatatin.domain.model.IgnoreWord
import id.jsofthouse.umkmcatatin.domain.model.MenuCategory
import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.domain.model.MenuItemAlias
import id.jsofthouse.umkmcatatin.domain.usecase.parsing.MenuMatchContext
import id.jsofthouse.umkmcatatin.util.normalizeForMatching
import id.jsofthouse.umkmcatatin.util.stripIgnoreWords
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class MenuRepository @Inject constructor(
    private val menuItemDao: MenuItemDao,
    private val menuCategoryDao: MenuCategoryDao,
    private val menuItemAliasDao: MenuItemAliasDao,
    private val ignoreWordDao: IgnoreWordDao
) {
    /** Katalog ACTIVE-only — dipakai grid Order Manual & kandidat matching parsing WA. */
    fun observeCatalog(): Flow<List<MenuItem>> =
        combine(menuItemDao.observeActiveCatalog(), menuCategoryDao.observeAll()) { items, categories ->
            val categoryById = categories.associateBy { it.id }
            items.map { it.toDomain(categoryById[it.categoryId]?.name) }
        }

    /** Semua status (termasuk Arsip) — dipakai Daftar Menu di Master Menu. */
    fun observeAllForManagement(): Flow<List<MenuItem>> =
        combine(menuItemDao.observeAll(), menuCategoryDao.observeAll()) { items, categories ->
            val categoryById = categories.associateBy { it.id }
            items.map { it.toDomain(categoryById[it.categoryId]?.name) }
        }

    suspend fun getMenuItem(id: Long): MenuItem? {
        val entity = menuItemDao.getById(id) ?: return null
        val category = entity.categoryId?.let { menuCategoryDao.getById(it) }
        return entity.toDomain(category?.name)
    }

    suspend fun createMenuItem(name: String, price: Long, categoryId: Long?, sortOrder: Int): Long =
        menuItemDao.insert(
            MenuItemEntity(name = name, price = price, categoryId = categoryId, sortOrder = sortOrder)
        )

    suspend fun updateMenuItem(
        id: Long,
        name: String,
        price: Long,
        categoryId: Long?,
        status: MenuItemStatus,
        sortOrder: Int
    ) {
        menuItemDao.update(id = id, name = name, price = price, categoryId = categoryId, status = status, sortOrder = sortOrder)
    }

    /** Satu-satunya cara "hapus" menu dari UI — non-hard-delete, lihat Aturan Keras #4 CLAUDE.md. */
    suspend fun archiveMenuItem(id: Long) = menuItemDao.updateStatus(id, MenuItemStatus.ARCHIVED)

    suspend fun setMenuItemStatus(id: Long, status: MenuItemStatus) = menuItemDao.updateStatus(id, status)

    suspend fun nextMenuSortOrder(): Int = menuItemDao.nextSortOrder()

    // ---- Kategori ----

    fun observeCategories(): Flow<List<MenuCategory>> =
        menuCategoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun createCategory(name: String): Long =
        menuCategoryDao.insert(MenuCategoryEntity(name = name.trim(), sortOrder = menuCategoryDao.nextSortOrder()))

    suspend fun renameCategory(id: Long, name: String) {
        menuCategoryDao.getById(id)?.let { menuCategoryDao.update(it.copy(name = name.trim())) }
    }

    /** Aman: FK menu_item.categoryId pakai ON DELETE SET_NULL, menu terkait tidak ikut terhapus. */
    suspend fun deleteCategory(category: MenuCategory) {
        menuCategoryDao.delete(MenuCategoryEntity(id = category.id, name = category.name, sortOrder = category.sortOrder))
    }

    /** Geser urutan kategori (naik: direction=-1, turun: direction=+1) dengan menukar sortOrder ke tetangga. */
    suspend fun moveCategory(id: Long, direction: Int) {
        val categories = menuCategoryDao.observeAll().first()
        val index = categories.indexOfFirst { it.id == id }
        val neighborIndex = index + direction
        if (index < 0 || neighborIndex !in categories.indices) return
        val current = categories[index]
        val neighbor = categories[neighborIndex]
        menuCategoryDao.updateSortOrder(current.id, neighbor.sortOrder)
        menuCategoryDao.updateSortOrder(neighbor.id, current.sortOrder)
    }

    // ---- Alias ----

    fun observeAliases(menuItemId: Long): Flow<List<MenuItemAlias>> =
        menuItemAliasDao.observeByMenuId(menuItemId).map { list -> list.map { it.toDomain() } }

    /**
     * Alias manual dari UI Tambah/Edit Menu — dinormalisasi+distrip ignore-word dulu supaya konsisten
     * dengan teks input WA yang nanti dibandingkan di pipeline parsing.
     */
    suspend fun addAlias(menuItemId: Long, rawText: String) {
        val ignoreWords = ignoreWordDao.observeAll().first().map { it.word }.toSet()
        val cleaned = rawText.normalizeForMatching().stripIgnoreWords(ignoreWords)
        if (cleaned.isBlank()) return
        if (!menuItemAliasDao.existsForMenu(menuItemId, cleaned)) {
            menuItemAliasDao.insert(MenuItemAliasEntity(menuItemId = menuItemId, aliasText = cleaned, isAutoLearned = false))
        }
    }

    suspend fun deleteAlias(alias: MenuItemAlias) {
        menuItemAliasDao.delete(
            MenuItemAliasEntity(id = alias.id, menuItemId = alias.menuItemId, aliasText = alias.aliasText, isAutoLearned = alias.isAutoLearned)
        )
    }

    /**
     * Unknown Item Learning — dipanggil saat user manual-assign/override item hasil parsing WA yang
     * berstatus CONFIRM/UNKNOWN. [matchedText] sudah bersih (hasil pipeline), tidak diproses ulang.
     */
    suspend fun recordUnknownItemAlias(menuItemId: Long, matchedText: String) {
        if (matchedText.isBlank()) return
        if (!menuItemAliasDao.existsForMenu(menuItemId, matchedText)) {
            menuItemAliasDao.insert(MenuItemAliasEntity(menuItemId = menuItemId, aliasText = matchedText, isAutoLearned = true))
        }
    }

    // ---- Ignore Word ----

    fun observeIgnoreWords(): Flow<List<IgnoreWord>> =
        ignoreWordDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun addIgnoreWord(word: String) {
        val normalized = word.trim().lowercase()
        if (normalized.isBlank() || ignoreWordDao.exists(normalized)) return
        ignoreWordDao.insert(IgnoreWordEntity(word = normalized, isDefault = false))
    }

    suspend fun deleteIgnoreWord(word: IgnoreWord) {
        ignoreWordDao.delete(IgnoreWordEntity(id = word.id, word = word.word, isDefault = word.isDefault))
    }

    // ---- Konteks buat parsing WA ----

    /**
     * Alias milik menu yang di-archive otomatis tidak pernah ter-lookup — [MenuMatcher] cuma iterasi
     * [MenuMatchContext.catalog] (ACTIVE-only) lalu cari alias per-menu-id dari situ.
     */
    fun observeMatchContext(): Flow<MenuMatchContext> =
        combine(
            menuItemDao.observeActiveCatalog(),
            menuItemAliasDao.observeAll(),
            ignoreWordDao.observeAll()
        ) { items, aliases, words ->
            MenuMatchContext(
                catalog = items.map { it.toDomain(null) },
                aliasesByMenuId = aliases.groupBy({ it.menuItemId }, { it.aliasText }),
                ignoreWords = words.map { it.word }.toSet()
            )
        }
}

private fun MenuItemEntity.toDomain(categoryName: String?) = MenuItem(
    id = id,
    name = name,
    price = price,
    categoryId = categoryId,
    categoryName = categoryName,
    status = status,
    sortOrder = sortOrder
)

private fun MenuCategoryEntity.toDomain() = MenuCategory(id = id, name = name, sortOrder = sortOrder)

private fun MenuItemAliasEntity.toDomain() = MenuItemAlias(
    id = id,
    menuItemId = menuItemId,
    aliasText = aliasText,
    isAutoLearned = isAutoLearned
)

private fun IgnoreWordEntity.toDomain() = IgnoreWord(id = id, word = word, isDefault = isDefault)
