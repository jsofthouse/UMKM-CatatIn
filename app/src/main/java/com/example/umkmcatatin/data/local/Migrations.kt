package com.example.umkmcatatin.data.local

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
