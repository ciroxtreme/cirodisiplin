package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "match_rule_statuses",
    indices = [Index(value = ["matchLogId"]), Index(value = ["ruleItemId"])]
)
data class MatchRuleStatus(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val matchLogId: Long,
    val ruleItemId: Long,
    val isDone: Boolean
)
