package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GameGroup
import com.example.data.model.MatchLog
import com.example.data.model.MatchRuleStatus
import com.example.data.model.RuleItem
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    // --- GAME GROUPS ---
    @Query("SELECT * FROM game_groups WHERE isDeleted = 0 ORDER BY createdAt ASC")
    fun getActiveGameGroupsFlow(): Flow<List<GameGroup>>

    @Query("SELECT * FROM game_groups ORDER BY createdAt ASC")
    suspend fun getAllGameGroups(): List<GameGroup>

    @Query("SELECT * FROM game_groups WHERE id = :id LIMIT 1")
    suspend fun getGameGroupById(id: Long): GameGroup?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameGroup(gameGroup: GameGroup): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameGroups(gameGroups: List<GameGroup>): List<Long>

    @Update
    suspend fun updateGameGroup(gameGroup: GameGroup)

    @Query("UPDATE game_groups SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteGameGroup(id: Long)

    @Query("DELETE FROM game_groups WHERE id = :id")
    suspend fun hardDeleteGameGroup(id: Long)

    @Query("SELECT id FROM game_groups WHERE name IN ('Mobile Legends', 'Honor of Kings', 'PUBG Mobile')")
    suspend fun getDefaultPresetGameGroupIds(): List<Long>

    // --- RULE ITEMS ---
    @Query("SELECT * FROM rule_items WHERE gameGroupId = :gameGroupId AND isDeleted = 0 ORDER BY sortOrder ASC, createdAt ASC")
    fun getActiveRulesForGameFlow(gameGroupId: Long): Flow<List<RuleItem>>

    @Query("SELECT r.* FROM rule_items r INNER JOIN game_groups g ON r.gameGroupId = g.id WHERE r.isDeleted = 0 AND g.isDeleted = 0 ORDER BY r.sortOrder ASC, r.createdAt ASC")
    fun getAllActiveRulesFlow(): Flow<List<RuleItem>>

    @Query("SELECT * FROM rule_items ORDER BY createdAt ASC")
    suspend fun getAllRuleItems(): List<RuleItem>

    @Query("SELECT r.* FROM rule_items r INNER JOIN game_groups g ON r.gameGroupId = g.id WHERE r.gameGroupId = :gameGroupId AND r.isDeleted = 0 AND g.isDeleted = 0 ORDER BY r.sortOrder ASC, r.createdAt ASC")
    suspend fun getActiveRulesForGame(gameGroupId: Long): List<RuleItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRuleItem(ruleItem: RuleItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRuleItems(ruleItems: List<RuleItem>): List<Long>

    @Update
    suspend fun updateRuleItem(ruleItem: RuleItem)

    @Query("UPDATE rule_items SET isDefaultDone = :isDefaultDone WHERE id = :id")
    suspend fun updateRuleDefaultDone(id: Long, isDefaultDone: Boolean)

    @Query("UPDATE rule_items SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteRuleItem(id: Long)

    @Query("UPDATE rule_items SET isDeleted = 1 WHERE gameGroupId = :gameGroupId")
    suspend fun softDeleteRulesForGame(gameGroupId: Long)

    @Query("DELETE FROM rule_items WHERE id = :id")
    suspend fun hardDeleteRuleItem(id: Long)

    @Query("DELETE FROM match_rule_statuses WHERE ruleItemId = :ruleId")
    suspend fun deleteStatusesForRule(ruleId: Long)

    @Query("DELETE FROM rule_items WHERE gameGroupId = :gameGroupId")
    suspend fun hardDeleteRulesForGame(gameGroupId: Long)

    @Query("DELETE FROM match_rule_statuses WHERE matchLogId IN (SELECT id FROM match_logs WHERE gameGroupId = :gameGroupId)")
    suspend fun deleteStatusesForGame(gameGroupId: Long)

    @Query("DELETE FROM match_logs WHERE gameGroupId = :gameGroupId")
    suspend fun deleteMatchesForGame(gameGroupId: Long)

    // --- MATCH LOGS ---
    @Query("SELECT * FROM match_logs ORDER BY timestamp DESC")
    fun getAllMatchLogsFlow(): Flow<List<MatchLog>>

    @Query("SELECT * FROM match_logs WHERE gameGroupId = :gameGroupId ORDER BY timestamp DESC")
    fun getMatchLogsForGameFlow(gameGroupId: Long): Flow<List<MatchLog>>

    @Query("SELECT * FROM match_logs ORDER BY timestamp DESC")
    suspend fun getAllMatchLogs(): List<MatchLog>

    @Query("SELECT MAX(matchNumber) FROM match_logs WHERE gameGroupId = :gameGroupId")
    suspend fun getMaxMatchNumberForGame(gameGroupId: Long): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchLog(matchLog: MatchLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchLogs(matchLogs: List<MatchLog>): List<Long>

    @Update
    suspend fun updateMatchLog(matchLog: MatchLog)

    @Query("DELETE FROM match_logs WHERE id = :matchLogId")
    suspend fun deleteMatchLog(matchLogId: Long)

    // --- MATCH RULE STATUSES ---
    @Query("SELECT * FROM match_rule_statuses")
    fun getAllMatchRuleStatusesFlow(): Flow<List<MatchRuleStatus>>

    @Query("SELECT * FROM match_rule_statuses")
    suspend fun getAllMatchRuleStatuses(): List<MatchRuleStatus>

    @Query("SELECT * FROM match_rule_statuses WHERE matchLogId = :matchLogId")
    suspend fun getStatusesForMatch(matchLogId: Long): List<MatchRuleStatus>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchRuleStatuses(statuses: List<MatchRuleStatus>)

    @Query("DELETE FROM match_rule_statuses WHERE matchLogId = :matchLogId")
    suspend fun deleteMatchRuleStatusesForMatch(matchLogId: Long)

    // Clear all for import overwrite
    @Query("DELETE FROM match_rule_statuses")
    suspend fun clearAllMatchRuleStatuses()

    @Query("DELETE FROM match_logs")
    suspend fun clearAllMatchLogs()

    @Query("DELETE FROM rule_items")
    suspend fun clearAllRuleItems()

    @Query("DELETE FROM game_groups")
    suspend fun clearAllGameGroups()
}
