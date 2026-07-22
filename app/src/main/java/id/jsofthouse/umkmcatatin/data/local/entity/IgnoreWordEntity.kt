package id.jsofthouse.umkmcatatin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ignore_word")
data class IgnoreWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val isDefault: Boolean = true
)
