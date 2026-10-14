package com.example.data

import com.example.data.model.GameGroup
import com.example.data.model.MatchDetail
import com.example.data.model.MatchLog
import com.example.data.model.MatchRuleStatus
import com.example.data.model.RuleItem
import com.example.data.model.RuleStatusDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GameRepository(private val dao: GameDao) {

    val activeGameGroups: Flow<List<GameGroup>> = dao.getActiveGameGroupsFlow()
    val allActiveRules: Flow<List<RuleItem>> = dao.getAllActiveRulesFlow()

    fun getRulesForGame(gameId: Long): Flow<List<RuleItem>> {
        return dao.getActiveRulesForGameFlow(gameId)
    }

    val matchDetails: Flow<List<MatchDetail>> = combine(
        dao.getAllMatchLogsFlow(),
        dao.getActiveGameGroupsFlow(),
        dao.getAllActiveRulesFlow(),
        dao.getAllMatchRuleStatusesFlow()
    ) { matchLogs, gameGroups, allRules, allStatuses ->
        val groupMap = gameGroups.associateBy { it.id }
        val rulesMap = allRules.associateBy { it.id }
        val statusesByMatch = allStatuses.groupBy { it.matchLogId }

        matchLogs.map { match ->
            val group = groupMap[match.gameGroupId]
            val statuses = statusesByMatch[match.id].orEmpty()
            val ruleStatusDetails = statuses.mapNotNull { status ->
                val rule = rulesMap[status.ruleItemId] ?: RuleItem(
                    id = status.ruleItemId,
                    gameGroupId = match.gameGroupId,
                    title = "Aturan Lama",
                    iconName = "check_circle",
                    isDeleted = true
                )
                RuleStatusDetail(ruleItem = rule, isDone = status.isDone)
            }
            MatchDetail(
                matchLog = match,
                gameGroup = group,
                ruleStatuses = ruleStatusDetails
            )
        }
    }

    suspend fun logMatch(
        gameGroupId: Long,
        timestamp: Long,
        matchResult: String?,
        notes: String?,
        ruleSelections: Map<Long, Boolean> // ruleId to isDone
    ): Long {
        val currentMax = dao.getMaxMatchNumberForGame(gameGroupId) ?: 0
        val nextNumber = currentMax + 1

        val matchLog = MatchLog(
            matchNumber = nextNumber,
            gameGroupId = gameGroupId,
            timestamp = timestamp,
            matchResult = matchResult,
            notes = notes
        )
        val matchId = dao.insertMatchLog(matchLog)

        val statuses = ruleSelections.map { (ruleId, isDone) ->
            MatchRuleStatus(
                matchLogId = matchId,
                ruleItemId = ruleId,
                isDone = isDone
            )
        }
        if (statuses.isNotEmpty()) {
            dao.insertMatchRuleStatuses(statuses)
        }
        return matchId
    }

    suspend fun updateMatch(
        matchLogId: Long,
        gameGroupId: Long,
        timestamp: Long,
        matchResult: String?,
        notes: String?,
        ruleSelections: Map<Long, Boolean>
    ) {
        val existing = dao.getAllMatchLogs().find { it.id == matchLogId }
        val matchNumber = existing?.matchNumber ?: 1
        val updatedLog = MatchLog(
            id = matchLogId,
            matchNumber = matchNumber,
            gameGroupId = gameGroupId,
            timestamp = timestamp,
            matchResult = matchResult,
            notes = notes
        )
        dao.updateMatchLog(updatedLog)
        dao.deleteMatchRuleStatusesForMatch(matchLogId)
        val statuses = ruleSelections.map { (ruleId, isDone) ->
            MatchRuleStatus(
                matchLogId = matchLogId,
                ruleItemId = ruleId,
                isDone = isDone
            )
        }
        if (statuses.isNotEmpty()) {
            dao.insertMatchRuleStatuses(statuses)
        }
    }

    suspend fun deleteMatch(matchLogId: Long) {
        dao.deleteMatchRuleStatusesForMatch(matchLogId)
        dao.deleteMatchLog(matchLogId)
    }

    suspend fun addGameGroup(name: String, iconName: String, colorHex: String): Long {
        val game = GameGroup(
            name = name.trim(),
            iconName = iconName,
            colorHex = colorHex
        )
        return dao.insertGameGroup(game)
    }

    suspend fun updateGameGroup(gameGroup: GameGroup) {
        dao.updateGameGroup(gameGroup)
    }

    suspend fun softDeleteGameGroup(gameGroupId: Long) {
        dao.deleteStatusesForGame(gameGroupId)
        dao.deleteMatchesForGame(gameGroupId)
        dao.hardDeleteRulesForGame(gameGroupId)
        dao.hardDeleteGameGroup(gameGroupId)
    }

    suspend fun deleteAllPresetTemplates() {
        val presetIds = dao.getDefaultPresetGameGroupIds()
        for (id in presetIds) {
            dao.deleteStatusesForGame(id)
            dao.deleteMatchesForGame(id)
            dao.hardDeleteRulesForGame(id)
            dao.hardDeleteGameGroup(id)
        }
    }

    suspend fun addRuleItem(
        gameGroupId: Long,
        title: String,
        iconName: String,
        colorHex: String,
        description: String? = null
    ): Long {
        val rules = dao.getActiveRulesForGame(gameGroupId)
        val nextOrder = rules.size
        val rule = RuleItem(
            gameGroupId = gameGroupId,
            title = title.trim(),
            iconName = iconName,
            colorHex = colorHex,
            sortOrder = nextOrder,
            description = description?.trim()?.ifEmpty { null }
        )
        return dao.insertRuleItem(rule)
    }

    suspend fun updateRuleItem(ruleItem: RuleItem) {
        dao.updateRuleItem(ruleItem)
    }

    suspend fun deleteRuleItem(ruleItemId: Long) {
        dao.deleteStatusesForRule(ruleItemId)
        dao.hardDeleteRuleItem(ruleItemId)
    }

    suspend fun softDeleteRuleItem(ruleItemId: Long) {
        dao.deleteStatusesForRule(ruleItemId)
        dao.hardDeleteRuleItem(ruleItemId)
    }

    suspend fun clearAllData() {
        dao.clearAllMatchRuleStatuses()
        dao.clearAllMatchLogs()
        dao.clearAllRuleItems()
        dao.clearAllGameGroups()
    }

    suspend fun exportDataJson(): String {
        val games = dao.getAllGameGroups()
        val rules = dao.getAllRuleItems()
        val matches = dao.getAllMatchLogs()
        val statuses = dao.getAllMatchRuleStatuses()
        return ExportImportHelper.exportToJson(games, rules, matches, statuses)
    }

    suspend fun importDataJson(jsonString: String, overwrite: Boolean = false): Boolean {
        val data = ExportImportHelper.parseFromJson(jsonString)
        if (overwrite) {
            dao.clearAllMatchRuleStatuses()
            dao.clearAllMatchLogs()
            dao.clearAllRuleItems()
            dao.clearAllGameGroups()

            dao.insertGameGroups(data.gameGroups)
            dao.insertRuleItems(data.ruleItems)
            dao.insertMatchLogs(data.matchLogs)
            dao.insertMatchRuleStatuses(data.statuses)
        } else {
            // Merge / append safely
            for (g in data.gameGroups) {
                dao.insertGameGroup(g)
            }
            for (r in data.ruleItems) {
                dao.insertRuleItem(r)
            }
            for (m in data.matchLogs) {
                dao.insertMatchLog(m)
            }
            dao.insertMatchRuleStatuses(data.statuses)
        }
        return true
    }

    suspend fun toggleRuleDefaultDone(ruleId: Long, isDefaultDone: Boolean) {
        dao.updateRuleDefaultDone(ruleId, isDefaultDone)
    }

    private val seedMutex = kotlinx.coroutines.sync.Mutex()

    suspend fun seedPresetDataIfEmpty() {
        seedMutex.lock()
        try {
            val existing = dao.getAllGameGroups()
            if (existing.isEmpty()) {
                AppDatabase.seedDefaultData(dao)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            seedMutex.unlock()
        }
    }
}
