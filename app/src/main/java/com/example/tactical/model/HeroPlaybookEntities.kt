package com.example.tactical.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas catatan strategi hero spesifik.
 * roleLane: comma-separated lanes misal: "GOLD,EXP"
 * tags: comma-separated tags misal: "Tag S,Comfort,Late Game"
 */
@Entity(tableName = "hero_playbooks")
data class HeroPlaybook(
    @PrimaryKey
    val heroId: String,
    val heroName: String,
    val roleLane: String = "EXP", // Multi-lane comma-separated (e.g. "EXP,ROAM")
    val avatarUrl: String = "",
    val tags: String = "",        // Multi-tag comma-separated (e.g. "Tag S,Comfort,Late Game")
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
