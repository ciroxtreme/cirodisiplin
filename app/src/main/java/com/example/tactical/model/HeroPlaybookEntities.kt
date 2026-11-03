package com.example.tactical.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas catatan strategi hero spesifik.
 * roleLane: comma-separated lanes misal: "GOLD,EXP"
 * tags: comma-separated tags misal: "damage,burst,late game"
 * strongAgainst: comma-separated nama hero yang di-counter (e.g. "Moskov,Hanabi,Miya")
 * strongAgainstNotes: catatan taktik saat melawan hero yang di-counter
 * weakAgainst: comma-separated nama hero yang mencounter (e.g. "Lesley,Brody,Saber")
 * weakAgainstNotes: catatan taktik bertahan saat melawan hero counter
 */
@Entity(tableName = "hero_playbooks")
data class HeroPlaybook(
    @PrimaryKey
    val heroId: String,
    val heroName: String,
    val roleLane: String = "EXP", // Multi-lane comma-separated (e.g. "EXP,ROAM")
    val avatarUrl: String = "",
    val tags: String = "",        // Multi-tag comma-separated (e.g. "damage,late game")
    val strongAgainst: String = "",       // Nama hero yang di-counter (e.g. "Moskov,Hanabi")
    val strongAgainstNotes: String = "",  // Taktik saat menang laning
    val weakAgainst: String = "",         // Nama hero yang mencounter (e.g. "Lesley,Brody")
    val weakAgainstNotes: String = "",    // Taktik bertahan
    val dos: String = "",         // Catatan Wajib Dilakukan
    val donts: String = "",       // Catatan Dilarang / Blunder Keras
    val combos: String = "",      // Catatan Cara Combo Skill
    val coreItems: String = "",   // Catatan Item Wajib & Counter
    val durability: Int = 5,      // Nilai Durability / Daya Tahan (1 - 10)
    val offense: Int = 5,         // Nilai Daya Serang / Offense (1 - 10)
    val crowdControl: Int = 5,    // Nilai Efek Crowd Control (1 - 10)
    val isPinned: Boolean = false,// Disematkan di paling atas daftar hero (semua role)
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entitas catatan umum untuk tiap folder role/lane.
 * roleLane: GOLD, EXP, MID, ROAM, JUNGLE
 */
@Entity(tableName = "role_lane_notes")
data class RoleLaneNote(
    @PrimaryKey
    val roleLane: String, // "GOLD", "EXP", "MID", "ROAM", "JUNGLE"
    val title: String,
    val generalNotes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
