package com.example.tactical.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tactical_roles",
    indices = [Index(value = ["name"], unique = true)]
)
data class TacticalRole(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String, // misal: "Gold Laner", "EXP Laner", "Mid Laner", "Roamer", "Jungler"
    val iconName: String = "sports_esports",
    val colorHex: String = "#FFB300",
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tactical_principles",
    foreignKeys = [
        ForeignKey(
            entity = TacticalRole::class,
            parentColumns = ["id"],
            childColumns = ["roleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["roleId"])]
)
data class TacticalPrinciple(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val roleId: Long,
    val text: String, // misal: "Sabar tunggu tank buka map", "Ga lihat exp lawan dimana"
    val description: String? = null, // Penjelasan detail / catatan ingatan singkat
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tactical_match_evals",
    foreignKeys = [
        ForeignKey(
            entity = TacticalRole::class,
            parentColumns = ["id"],
            childColumns = ["roleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["roleId"]), Index(value = ["timestamp"])]
)
data class TacticalMatchEval(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val roleId: Long,
    val matchNumber: Int, // misal: Match 1, Match 2
    val heroName: String = "", // Hero yang digunakan (e.g. "Claude", "Beatrix")
    val complexSituation: String = "", // Situasi rumit (e.g. "MM Lawan Agresif Dive Belakang")
    val gameName: String = "Mobile Legends",
    val timestamp: Long = System.currentTimeMillis(),
    val matchResult: String = "MENANG", // MENANG, KALAH
    val medal: String = "GOLD", // MVP, GOLD, SILVER, BRONZE
    val deathCount: String = "≥ 2", // KDA Tier: "≥ 2", "2", "≤ 1" (menggantikan death count)
    val notes: String = ""
)

@Entity(
    tableName = "tactical_eval_items",
    foreignKeys = [
        ForeignKey(
            entity = TacticalMatchEval::class,
            parentColumns = ["id"],
            childColumns = ["evalId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TacticalPrinciple::class,
            parentColumns = ["id"],
            childColumns = ["principleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["evalId"]), Index(value = ["principleId"])]
)
data class TacticalEvalItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val evalId: Long,
    val principleId: Long,
    val isDone: Boolean = true, // Legacy compatibility: true jika status == 1
    val status: Int = 1 // 1 = ✅ Aman/Dilakukan, 0 = ❎ Gagal/Blunder, 2 = ➖ N/A (Abaikan/Tidak Berlaku)
)

/**
 * Entitas master untuk preset opsi Situasi Rumit yang dikelola di Tab Settings.
 */
@Entity(tableName = "tactical_situations")
data class TacticalSituation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
