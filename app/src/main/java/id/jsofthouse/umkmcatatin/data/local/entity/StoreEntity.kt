package id.jsofthouse.umkmcatatin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Single-row table — MVP hanya mendukung satu toko, jadi [id] selalu 1 (upsert, bukan autoGenerate). */
@Entity(tableName = "store")
data class StoreEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val address: String,
    val phone: String,
    val receiptFooter: String
)
