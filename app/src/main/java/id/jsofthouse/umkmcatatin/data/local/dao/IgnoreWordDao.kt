package id.jsofthouse.umkmcatatin.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import id.jsofthouse.umkmcatatin.data.local.entity.IgnoreWordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IgnoreWordDao {
    @Query("SELECT * FROM ignore_word ORDER BY isDefault DESC, word ASC")
    fun observeAll(): Flow<List<IgnoreWordEntity>>

    @Insert
    suspend fun insert(word: IgnoreWordEntity): Long

    @Delete
    suspend fun delete(word: IgnoreWordEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM ignore_word WHERE word = :word)")
    suspend fun exists(word: String): Boolean
}
