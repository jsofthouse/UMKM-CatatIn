# Data Model — Room Schema

> Melengkapi `ARCHITECTURE.md` Section 5. Skema ini untuk Fase 1 (MVP) — kolom yang ditandai **(Fase 2+)** belum perlu diimplementasi sekarang tapi dicatat biar migration ke depan gak butuh restrukturisasi besar.

## 1. Entity Overview

```
Customer ──1──N── Order ──1──N── OrderItem ──N──1── MenuItem
                     │
                     └──1──1── Transaction (opsional, atau derive langsung dari Order status = Selesai)
```

## 2. Entities

### `MenuItem`
Katalog menu milik toko sendiri — dipakai sebagai target fuzzy-match parsing WA.

```kotlin
@Entity(tableName = "menu_item")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,              // nama menu, dipakai sebagai basis fuzzy-match
    val price: Long,               // dalam Rupiah, simpan sebagai Long (hindari Double buat uang)
    val isActive: Boolean = true,  // soft-delete, jangan hard delete biar histori order gak rusak
    val createdAt: Long = System.currentTimeMillis()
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

## 5. Migration Strategy

- Mulai `AppDatabase` dengan `version = 1`.
- Setiap perubahan schema → tulis `Migration(oldVersion, newVersion)` eksplisit, tambahkan test migration (Room punya `MigrationTestHelper`).
- **Jangan** pakai `fallbackToDestructiveMigration()` di production build — data usaha user gak boleh hilang saat update app.
- Migration pertama yang eksplisit: `MIGRATION_1_2` (`data/local/Migrations.kt`) — nambah tabel `store` (fitur Pengaturan → Profil Toko) + insert default row lewat SQL langsung di migration-nya, jadi contoh konkret pola di atas buat perubahan schema berikutnya.
