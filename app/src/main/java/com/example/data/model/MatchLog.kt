package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "match_logs",
    indices = [Index(value = ["gameGroupId"]), Index(value = ["timestamp"])]
)
data class MatchLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val matchNumber: Int,
    val gameGroupId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val matchResult: String? = null, // "WIN", "LOSE", "DRAW", or null
    val notes: String? = null,
    val emotionLevel: String? = null, // "TANPA_RASA", "MEDIUM", "HYPER", or null
    val matchMode: String? = null, // "BIASA", "KONSTAN", or null
    val constantCount: Int? = null
)
