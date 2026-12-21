package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchRecordDao {
    @Query("SELECT * FROM match_records ORDER BY timestamp DESC LIMIT 40")
    fun getAllRecords(): Flow<List<MatchRecordEntity>>

    @Query("SELECT MAX(score) FROM match_records")
    fun getBestScore(): Flow<Int?>

    @Query("SELECT MAX(maxCombo) FROM match_records")
    fun getBestCombo(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM match_records WHERE arcadeCompleted = 1")
    fun getArcadeClears(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: MatchRecordEntity)

    @Query("DELETE FROM match_records")
    suspend fun clearAll()
}
