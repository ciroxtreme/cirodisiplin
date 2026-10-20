package com.example.tactical.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas catatan strategi hero spesifik.
 * roleLane: GOLD, EXP, MID, ROAM, JUNGLE
 */
@Entity(tableName = "hero_playbooks")
data class HeroPlaybook(
    @PrimaryKey
    val heroId: String,
    val heroName: String,
    val roleLane: String, // "GOLD", "EXP", "MID", "ROAM", "JUNGLE"
    val avatarUrl: String,
    val dos: String = "",         // Catatan Wajib Dilakukan
    val donts: String = "",       // Catatan Dilarang / Blunder Keras
    val combos: String = "",      // Catatan Cara Combo Skill
    val coreItems: String = "",   // Catatan Item Wajib & Counter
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
