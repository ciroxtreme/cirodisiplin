package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "rule_items",
    indices = [Index(value = ["gameGroupId"])]
)
data class RuleItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameGroupId: Long,
    val title: String,
    val iconName: String = "check_circle",
    val colorHex: String = "#709775",
    val isDeleted: Boolean = false,
    val sortOrder: Int = 0,
    val isDefaultDone: Boolean = false, // Apakah aturan ini otomatis dicentang saat catat match
    val description: String? = null, // Catatan / panduan opsional untuk aturan ini
    val groupName: String? = null, // Grup aturan, misal In Game / Out Game
    val createdAt: Long = System.currentTimeMillis()
)
