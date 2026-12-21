package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_records")
data class MatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val modeLabel: String,
    val playerFighterName: String,
    val opponentLabel: String,
    val difficultyLabel: String,
    val arenaName: String,
    val playerWon: Boolean,
    val arcadeCompleted: Boolean,
    val score: Int,
    val maxCombo: Int,
    val remainingHpPct: Int,
    val elapsedSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)
