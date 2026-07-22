package id.jsofthouse.umkmcatatin.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Fase 1 Settings: nambah tabel [StoreEntity] single-row + seed data default buat install yang sudah ada. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `store` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, " +
                "`address` TEXT NOT NULL, `phone` TEXT NOT NULL, `receiptFooter` TEXT NOT NULL, " +
                "PRIMARY KEY(`id`))"
        )
        db.execSQL(
            "INSERT INTO `store` (`id`, `name`, `address`, `phone`, `receiptFooter`) " +
                "VALUES (1, 'Warung Ibu Sari', '', '', 'Terima kasih telah berbelanja.')"
        )
    }
}

/**
 * Default ignore words dipakai bareng [MIGRATION_2_3] (install lama) & `DatabaseSeeder` (install baru) —
 * satu sumber, biar dua jalur seed itu tidak pernah drift.
 */
internal val DEFAULT_IGNORE_WORDS = listOf(
    "kak", "bang", "bro", "sis", "mba", "mbak", "mas", "pak", "bu", "min",
    "dong", "ya", "yah", "nih", "deh", "gan", "tolong", "please"
)

/**
 * Fase Master Menu: nambah tabel `menu_category`/`menu_item_alias`/`ignore_word`, migrasi `menu_item`
 * dari `isActive` tunggal ke `status` enum + kategori + urutan tampil, seed default ignore words.
 *
 * `menu_item` di-recreate (rename -> create baru dengan FK -> copy data -> drop lama), bukan
 * `ALTER TABLE ADD COLUMN` biasa — SQLite tidak bisa menambah kolom dengan FOREIGN KEY constraint
 * lewat ADD COLUMN, FK harus ada di definisi CREATE TABLE. Ini aman terhadap `order_item.menuItemId`
 * (FK RESTRICT): SQLite cuma memvalidasi FK dari sisi tabel anak saat insert/update/delete, dan `id`
 * dipertahankan persis saat copy data sehingga referensi lama tetap valid.
 *
 * Sengaja tanpa klausa DEFAULT di CREATE TABLE manapun — Room tidak menulis `defaultValue` di schema
 * export untuk kolom tanpa `@ColumnInfo(defaultValue=...)`, jadi DEFAULT di SQL bakal bikin
 * MigrationTestHelper.validateMigration() gagal karena mismatch. Aman karena Room selalu bind semua
 * kolom eksplisit tiap insert/update.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `menu_category` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL)"
        )

        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `menu_item_alias` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`menuItemId` INTEGER NOT NULL, `aliasText` TEXT NOT NULL, " +
                "`isAutoLearned` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                "FOREIGN KEY(`menuItemId`) REFERENCES `menu_item`(`id`) ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_menu_item_alias_menuItemId` ON `menu_item_alias` (`menuItemId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_menu_item_alias_aliasText` ON `menu_item_alias` (`aliasText`)")

        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `ignore_word` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`word` TEXT NOT NULL, `isDefault` INTEGER NOT NULL)"
        )

        db.execSQL("ALTER TABLE `menu_item` RENAME TO `menu_item_old`")
        db.execSQL(
            "CREATE TABLE `menu_item` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `price` INTEGER NOT NULL, " +
                "`categoryId` INTEGER, `status` TEXT NOT NULL, " +
                "`sortOrder` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                "FOREIGN KEY(`categoryId`) REFERENCES `menu_category`(`id`) ON DELETE SET NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_menu_item_categoryId` ON `menu_item` (`categoryId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_menu_item_status` ON `menu_item` (`status`)")
        db.execSQL(
            "INSERT INTO `menu_item` (`id`,`name`,`price`,`categoryId`,`status`,`sortOrder`,`createdAt`) " +
                "SELECT `id`,`name`,`price`, NULL, " +
                "CASE WHEN `isActive` = 1 THEN 'ACTIVE' ELSE 'ARCHIVED' END, 0, `createdAt` " +
                "FROM `menu_item_old`"
        )
        db.execSQL("DROP TABLE `menu_item_old`")

        DEFAULT_IGNORE_WORDS.forEach { word ->
            db.execSQL(
                "INSERT INTO `ignore_word` (`word`, `isDefault`) VALUES (?, 1)",
                arrayOf<Any>(word)
            )
        }
    }
}
