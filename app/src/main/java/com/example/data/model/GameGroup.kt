package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_groups")
data class GameGroup(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val iconName: String = "gamepad",
    val colorHex: String = "#D96B43",
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
