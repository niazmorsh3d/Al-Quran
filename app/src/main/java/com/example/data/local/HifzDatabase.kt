package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "hifz_memorized")
data class HifzAyahEntity(
    @PrimaryKey val globalIndex: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val memorizedAt: Long = System.currentTimeMillis()
)

@Dao
interface HifzDao {
    @Query("SELECT globalIndex FROM hifz_memorized")
    fun observeMemorizedIndices(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markMemorized(entity: HifzAyahEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markAllMemorized(entities: List<HifzAyahEntity>)

    @Query("DELETE FROM hifz_memorized WHERE globalIndex = :globalIndex")
    suspend fun unmarkMemorized(globalIndex: Int)

    @Query("DELETE FROM hifz_memorized WHERE surahNumber = :surahNumber")
    suspend fun clearSurah(surahNumber: Int)

    @Query("DELETE FROM hifz_memorized")
    suspend fun clearAll()
}

@Database(entities = [HifzAyahEntity::class], version = 1, exportSchema = false)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun hifzDao(): HifzDao

    companion object {
        @Volatile
        private var INSTANCE: QuranDatabase? = null

        fun getInstance(context: Context): QuranDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranDatabase::class.java,
                    "al_quran_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
