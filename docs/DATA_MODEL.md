# Data Model — Room Schema

> Melengkapi `ARCHITECTURE.md` Section 5. Skema ini untuk Fase 1 (MVP) — kolom yang ditandai **(Fase 2+)** belum perlu diimplementasi sekarang tapi dicatat biar migration ke depan gak butuh restrukturisasi besar.

## 1. Entity Overview

```
Customer ──1──N── Order ──1──N── OrderItem ──N──1── MenuItem
                     │                                  │
                     └──1──1── Transaction           N──1── MenuCategory
                                (opsional, derive          │
                                dari Order status)      1──N── MenuItemAlias
```

## 2. Entities

### `MenuItem`
Katalog menu milik toko sendiri — dipakai sebagai target fuzzy-match parsing WA.

```kotlin
@Entity(
    tableName = "menu_item",
    foreignKeys = [
        ForeignKey(
            entity = MenuCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL   // hapus kategori jangan hapus menu-nya
        )
    ],
    indices = [Index("categoryId"), Index("status")]
)
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,              // nama menu, dipakai sebagai basis fuzzy-match
    val price: Long,               // dalam Rupiah, simpan sebagai Long (hindari Double buat uang)
    val categoryId: Long?,
    val status: MenuItemStatus = MenuItemStatus.ACTIVE,  // gantikan isActive tunggal, tetap soft-delete based
    val sortOrder: Int = 0,        // urutan tampil custom di daftar menu
    val createdAt: Long = System.currentTimeMillis()
)

enum class MenuItemStatus { ACTIVE, HIDDEN, OUT_OF_STOCK, ARCHIVED }
```

> Catatan migrasi: `isActive: Boolean` lama dipetakan ke `status` — `true → ACTIVE`, `false → ARCHIVED`. Query yang sebelumnya filter `isActive = true` diganti filter `status != ARCHIVED` (item `OUT_OF_STOCK`/`HIDDEN` tetap valid buat histori & tampil beda di UI, tapi gak muncul di parsing match aktif).

### `MenuCategory`
```kotlin
@Entity(tableName = "menu_category")
data class MenuCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortOrder: Int = 0
)
```

### `MenuItemAlias`
Alias per menu — dipakai parser sebelum fallback ke fuzzy match. Bisa diisi manual oleh user, atau otomatis lewat Unknown Item Learning (lihat `PARSING_ENGINE.md`).

```kotlin
@Entity(
    tableName = "menu_item_alias",
    foreignKeys = [
        ForeignKey(
            entity = MenuItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["menuItemId"],
            onDelete = ForeignKey.CASCADE   // hapus menu → alias ikut terhapus
        )
    ],
    indices = [Index("menuItemId"), Index("aliasText")]
)
data class MenuItemAliasEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val menuItemId: Long,
    val aliasText: String,           // sudah dinormalisasi (lowercase, trim) saat disimpan
    val isAutoLearned: Boolean = false,  // true kalau hasil Unknown Item Learning, bukan input manual
    val createdAt: Long = System.currentTimeMillis()
)
```

### `IgnoreWord`
Daftar kata yang dibuang parser sebelum matching (partikel/sapaan umum di chat WA).

```kotlin
@Entity(tableName = "ignore_word")
data class IgnoreWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,                // sudah dinormalisasi lowercase
    val isDefault: Boolean = true    // true = seed default (kak, bang, dong, dll), false = ditambah user
)
```

### `Customer`
```kotlin
@Entity(tableName = "customer")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String?,      // opsional, dari kontak WA kalau ada
    val address: String?,          // buat referensi kurir/pengantaran
    val createdAt: Long = System.currentTimeMillis()
)
```

### `Order`
```kotlin
@Entity(
    tableName = "order_header",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL   // hapus customer jangan hapus histori order
        )
    ],
    indices = [Index("customerId"), Index("orderDate"), Index("status")]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long?,
    val channel: OrderChannel,     // enum: WA_CHAT, LANGSUNG — nentuin apakah status DIANTAR relevan (lihat PRODUCT_RULES.md Section 1)
    val status: OrderStatus,       // enum: BARU, DIPROSES, DIANTAR, SELESAI, DIBATALKAN — utk channel LANGSUNG, DIANTAR dilewati
    val orderDate: Long,           // epoch millis, dipakai buat grouping dashboard harian/mingguan/bulanan
    val rawWaText: String?,        // simpan teks WA asli buat audit/re-parse kalau parsing salah (null kalau channel LANGSUNG)
    val note: String?,
    val totalAmount: Long,         // denormalized total, dihitung ulang tiap kali OrderItem berubah
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class OrderChannel { WA_CHAT, LANGSUNG }
enum class OrderStatus { BARU, DIPROSES, DIANTAR, SELESAI, DIBATALKAN }
```

### `OrderItem`
```kotlin
@Entity(
    tableName = "order_item",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE    // hapus order → item ikut terhapus
        ),
        ForeignKey(
            entity = MenuItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["menuItemId"],
            onDelete = ForeignKey.RESTRICT   // cegah hapus menu yang masih dipakai di order lama
        )
    ],
    indices = [Index("orderId"), Index("menuItemId")]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val menuItemId: Long,
    val menuNameSnapshot: String,   // snapshot nama menu saat order dibuat (jaga histori kalau nama menu berubah)
    val priceSnapshot: Long,        // snapshot harga saat order dibuat (jangan ikut harga terbaru)
    val qty: Int,
    val itemNote: String?           // catatan khusus per item, mis. "pedes level 2"
)
```

### `Store`
Profil toko — single-row table (MVP cuma dukung satu toko, `id` selalu `1`, di-upsert bukan `autoGenerate`).

```kotlin
@Entity(tableName = "store")
data class StoreEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val address: String,
    val phone: String,
    val receiptFooter: String
)
```

Default di-seed otomatis kalau tabel masih kosong — baik install baru (`RoomDatabase.Callback.onCreate`) maupun install lama yang migrate dari `version 1` (`MIGRATION_1_2`): `name = "Warung Ibu Sari"`, `address = ""`, `phone = ""`, `receiptFooter = "Terima kasih telah berbelanja."`.

## 3. Query Penting (buat DAO)

Beberapa query yang bakal sering dipanggil dashboard — dicatat di sini biar index-nya udah dipikirin dari awal:

- `SELECT SUM(totalAmount) FROM order_header WHERE orderDate BETWEEN :start AND :end AND status != 'DIBATALKAN'` → omzet harian/mingguan/bulanan
- `SELECT menuNameSnapshot, SUM(qty) FROM order_item GROUP BY menuNameSnapshot ORDER BY SUM(qty) DESC LIMIT 5` → item paling laku
- `SELECT * FROM order_header WHERE status IN ('BARU','DIPROSES','DIANTAR') ORDER BY orderDate ASC` → daftar pesanan aktif (buat tracking antar)
- `SELECT customerId, COUNT(*), SUM(totalAmount) FROM order_header GROUP BY customerId` → breakdown per pelanggan (fitur keuangan Section 4c)

## 4. Kolom Fase 2+ (belum diimplementasi, tapi jangan sampai migration nanti butuh rename)

- `OrderEntity.outletId` — buat fitur multi-outlet premium
- `OrderEntity.createdByStaffId` — buat fitur manajemen karyawan premium
- `MenuItemEntity.costPrice` — buat kalkulasi HPP & margin premium
- `MenuItemEntity` modifier/varian (level pedas, topping, dll) — kemungkinan entity terpisah `MenuItemModifier` (N-N ke `MenuItem`) atau kolom JSON ringan; belum diputuskan, dicatat sebagai extension point biar schema `MenuItem`/`OrderItem` sekarang gak perlu migration besar pas fitur ini digarap
- `MenuItemEntity` bundle/paket & multi harga — sama, extension point, desain belum diputuskan

## 5. Migration Strategy

- Mulai `AppDatabase` dengan `version = 1`.
- Setiap perubahan schema → tulis `Migration(oldVersion, newVersion)` eksplisit, tambahkan test migration (Room punya `MigrationTestHelper`).
- **Jangan** pakai `fallbackToDestructiveMigration()` di production build — data usaha user gak boleh hilang saat update app.
- Migration pertama yang eksplisit: `MIGRATION_1_2` (`data/local/Migrations.kt`) — nambah tabel `store` (fitur Pengaturan → Profil Toko) + insert default row lewat SQL langsung di migration-nya, jadi contoh konkret pola di atas buat perubahan schema berikutnya.
- `MIGRATION_2_3` (`data/local/Migrations.kt`, sudah diimplementasi buat fitur Master Menu): tambah tabel `menu_category`, `menu_item_alias`, `ignore_word` (seed default ignore words lewat SQL di migration) + `menu_item` di-recreate (rename→create baru dengan FK→copy data→drop lama, bukan `ALTER TABLE ADD COLUMN` biasa — SQLite gak bisa nambah kolom dengan FK constraint) buat nambah kolom `categoryId`, `status`, `sortOrder`, plus migrasi data `isActive` lama ke `status` (`true→ACTIVE`, `false→ARCHIVED`). Test migration: `app/src/androidTest/.../data/local/MigrationTest.kt` (instrumented) — tervalidasi lolos di device fisik (Samsung S21) via `connectedAndroidTest`.
