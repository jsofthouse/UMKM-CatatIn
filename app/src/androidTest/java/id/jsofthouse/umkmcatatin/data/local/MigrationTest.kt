package id.jsofthouse.umkmcatatin.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate2To3_mapsIsActiveToStatus_andSeedsIgnoreWords() {
        helper.createDatabase(TEST_DB, 2).apply {
            execSQL(
                "INSERT INTO menu_item (id, name, price, isActive, createdAt) " +
                    "VALUES (1, 'Nasi Goreng', 15000, 1, 1000)"
            )
            execSQL(
                "INSERT INTO menu_item (id, name, price, isActive, createdAt) " +
                    "VALUES (2, 'Menu Lama', 10000, 0, 2000)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)

        val activeCursor = db.query("SELECT status FROM menu_item WHERE id = 1")
        activeCursor.use {
            assertEquals(true, it.moveToFirst())
            assertEquals("ACTIVE", it.getString(it.getColumnIndexOrThrow("status")))
        }

        val archivedCursor = db.query("SELECT status FROM menu_item WHERE id = 2")
        archivedCursor.use {
            assertEquals(true, it.moveToFirst())
            assertEquals("ARCHIVED", it.getString(it.getColumnIndexOrThrow("status")))
        }

        val ignoreWordCountCursor = db.query("SELECT COUNT(*) FROM ignore_word")
        ignoreWordCountCursor.use {
            assertEquals(true, it.moveToFirst())
            assertEquals(DEFAULT_IGNORE_WORDS.size, it.getInt(0))
        }

        val categoryTableCursor = db.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name IN " +
                "('menu_category', 'menu_item_alias', 'ignore_word')"
        )
        categoryTableCursor.use {
            var tableCount = 0
            while (it.moveToNext()) tableCount++
            assertEquals(3, tableCount)
        }
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
