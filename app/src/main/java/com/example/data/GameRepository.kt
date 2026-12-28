package com.example.data

import androidx.room.withTransaction
import com.example.data.model.GameGroup
import com.example.data.model.MatchDetail
import com.example.data.model.MatchLog
import com.example.data.model.MatchRuleStatus
import com.example.data.model.RuleItem
import com.example.data.model.RuleStatusDetail
import com.example.tactical.model.TacticalEvalItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GameRepository(
    private val db: AppDatabase,
    private val dao: GameDao = db.gameDao()
) {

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
        emotionLevel: String? = null,
        matchMode: String? = null,
        constantCount: Int? = null,
        ruleSelections: Map<Long, Boolean> // ruleId to isDone
    ): Long = db.withTransaction {
        val currentMax = dao.getMaxMatchNumberForGame(gameGroupId) ?: 0
        val nextNumber = currentMax + 1

        val matchLog = MatchLog(
            matchNumber = nextNumber,
            gameGroupId = gameGroupId,
            timestamp = timestamp,
            matchResult = matchResult,
            notes = notes,
            emotionLevel = emotionLevel,
            matchMode = matchMode,
            constantCount = constantCount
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
        matchId
    }

    suspend fun updateMatch(
        matchLogId: Long,
        gameGroupId: Long,
        timestamp: Long,
        matchResult: String?,
        notes: String?,
        emotionLevel: String? = null,
        matchMode: String? = null,
        constantCount: Int? = null,
        ruleSelections: Map<Long, Boolean>
    ) = db.withTransaction {
        val existing = dao.getAllMatchLogs().find { it.id == matchLogId }
        val matchNumber = existing?.matchNumber ?: 1
        val updatedLog = MatchLog(
            id = matchLogId,
            matchNumber = matchNumber,
            gameGroupId = gameGroupId,
            timestamp = timestamp,
            matchResult = matchResult,
            notes = notes,
            emotionLevel = emotionLevel,
            matchMode = matchMode,
            constantCount = constantCount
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

    suspend fun deleteMatch(matchLogId: Long) = db.withTransaction {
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

    suspend fun softDeleteGameGroup(gameGroupId: Long) = db.withTransaction {
        dao.deleteStatusesForGame(gameGroupId)
        dao.deleteMatchesForGame(gameGroupId)
        dao.hardDeleteRulesForGame(gameGroupId)
        dao.hardDeleteGameGroup(gameGroupId)
    }

    suspend fun deleteAllPresetTemplates() = db.withTransaction {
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
        description: String? = null,
        groupName: String? = null
    ): Long {
        val rules = dao.getActiveRulesForGame(gameGroupId)
        val nextOrder = rules.size
        val rule = RuleItem(
            gameGroupId = gameGroupId,
            title = title.trim(),
            iconName = iconName,
            colorHex = colorHex,
            sortOrder = nextOrder,
            description = description?.trim()?.ifEmpty { null },
            groupName = groupName?.trim()?.ifEmpty { null }
        )
        return dao.insertRuleItem(rule)
    }

    suspend fun updateRuleItem(ruleItem: RuleItem) {
        dao.updateRuleItem(ruleItem)
    }

    suspend fun deleteRuleItem(ruleItemId: Long) = db.withTransaction {
        dao.deleteStatusesForRule(ruleItemId)
        dao.hardDeleteRuleItem(ruleItemId)
    }

    suspend fun softDeleteRuleItem(ruleItemId: Long) = db.withTransaction {
        dao.deleteStatusesForRule(ruleItemId)
        dao.hardDeleteRuleItem(ruleItemId)
    }

    suspend fun clearAllData() = db.withTransaction {
        dao.clearAllMatchRuleStatuses()
        dao.clearAllMatchLogs()
        dao.clearAllRuleItems()
        dao.clearAllGameGroups()
    }

    suspend fun exportDataJson(settings: ExportImportHelper.AppSettingsBackup? = null): String {
        val games = dao.getAllGameGroups()
        val rules = dao.getAllRuleItems()
        val matches = dao.getAllMatchLogs()
        val statuses = dao.getAllMatchRuleStatuses()
        val tacticalDao = db.tacticalDao()
        val tacRoles = tacticalDao.getAllRoles()
        val tacPrinciples = tacticalDao.getAllPrinciples()
        val tacEvals = tacticalDao.getAllMatchEvals()
        val tacEvalItems = tacticalDao.getAllEvalItems()
        val heroPlaybooks = tacticalDao.getAllHeroPlaybooks()
        val roleLaneNotes = tacticalDao.getAllRoleLaneNotes()
        val situations = tacticalDao.getAllSituations()
        return ExportImportHelper.exportToJson(
            gameGroups = games,
            ruleItems = rules,
            matchLogs = matches,
            statuses = statuses,
            settings = settings,
            tacticalRoles = tacRoles,
            tacticalPrinciples = tacPrinciples,
            tacticalMatchEvals = tacEvals,
            tacticalEvalItems = tacEvalItems,
            heroPlaybooks = heroPlaybooks,
            roleLaneNotes = roleLaneNotes,
            tacticalSituations = situations
        )
    }

    suspend fun importData(data: ExportImportHelper.ImportData, overwrite: Boolean = false): Boolean = db.withTransaction {
        val tacticalDao = db.tacticalDao()

        if (overwrite) {
            dao.clearAllMatchRuleStatuses()
            dao.clearAllMatchLogs()
            dao.clearAllRuleItems()
            dao.clearAllGameGroups()

            // Sanitasi disiplin data terhadap parent key yang valid
            val validGameGroups = data.gameGroups
            val validGameGroupIds = validGameGroups.map { it.id }.toSet()
            val validRules = data.ruleItems.filter { it.gameGroupId in validGameGroupIds }
            val validRuleIds = validRules.map { it.id }.toSet()
            val validMatches = data.matchLogs.filter { it.gameGroupId in validGameGroupIds }
            val validMatchIds = validMatches.map { it.id }.toSet()
            val validStatuses = data.statuses.filter { it.matchLogId in validMatchIds && it.ruleItemId in validRuleIds }

            dao.insertGameGroups(validGameGroups)
            dao.insertRuleItems(validRules)
            dao.insertMatchLogs(validMatches)
            dao.insertMatchRuleStatuses(validStatuses)

            // Overwrite tactical tables jika ada data di backup
            if (data.tacticalRoles.isNotEmpty()) {
                tacticalDao.deleteAllEvalItems()
                tacticalDao.deleteAllMatchEvals()
                tacticalDao.deleteAllPrinciples()
                tacticalDao.deleteAllRoles()

                // Sanitasi referensi foreign key tactical data
                val validTacticalRoles = data.tacticalRoles
                val validRoleIds = validTacticalRoles.map { it.id }.toSet()

                val validTacticalPrinciples = data.tacticalPrinciples.filter { it.roleId in validRoleIds }
                val validPrincipleIds = validTacticalPrinciples.map { it.id }.toSet()

                val validTacticalEvals = data.tacticalMatchEvals.filter { it.roleId in validRoleIds }
                val validEvalIds = validTacticalEvals.map { it.id }.toSet()

                val validTacticalEvalItems = data.tacticalEvalItems.filter {
                    it.evalId in validEvalIds && it.principleId in validPrincipleIds
                }

                tacticalDao.insertRoles(validTacticalRoles)
                if (validTacticalPrinciples.isNotEmpty()) {
                    tacticalDao.insertPrinciples(validTacticalPrinciples)
                }
                for (eval in validTacticalEvals) {
                    tacticalDao.insertMatchEval(eval)
                }
                if (validTacticalEvalItems.isNotEmpty()) {
                    tacticalDao.insertEvalItems(validTacticalEvalItems)
                }
            }

            // Overwrite playbook jika ada di backup
            if (data.heroPlaybooks.isNotEmpty()) {
                tacticalDao.deleteAllHeroPlaybooks()
                tacticalDao.insertHeroPlaybooks(data.heroPlaybooks)
            }
            if (data.roleLaneNotes.isNotEmpty()) {
                tacticalDao.deleteAllRoleLaneNotes()
                tacticalDao.insertRoleLaneNotes(data.roleLaneNotes)
            }
            if (data.tacticalSituations.isNotEmpty()) {
                tacticalDao.deleteAllSituations()
                tacticalDao.insertSituations(data.tacticalSituations)
            }
        } else {
            // MERGE MODE:
            // 1. Insert semua data dengan id = 0 agar Room menghasilkan ID baru otomatis
            // 2. Simpan pemetaan ID lama ke ID baru untuk game, rule, dan match
            val gameIdMap = mutableMapOf<Long, Long>()
            val ruleIdMap = mutableMapOf<Long, Long>()
            val matchIdMap = mutableMapOf<Long, Long>()

            for (g in data.gameGroups) {
                val oldId = g.id
                val newId = dao.insertGameGroup(g.copy(id = 0L))
                gameIdMap[oldId] = newId
            }

            for (r in data.ruleItems) {
                val newGroupId = gameIdMap[r.gameGroupId] ?: continue
                val oldId = r.id
                val newId = dao.insertRuleItem(r.copy(id = 0L, gameGroupId = newGroupId))
                ruleIdMap[oldId] = newId
            }

            for (m in data.matchLogs) {
                val newGroupId = gameIdMap[m.gameGroupId] ?: continue
                val oldId = m.id
                val newId = dao.insertMatchLog(m.copy(id = 0L, gameGroupId = newGroupId))
                matchIdMap[oldId] = newId
            }

            val statusesToInsert = mutableListOf<MatchRuleStatus>()
            for (s in data.statuses) {
                val newMatchId = matchIdMap[s.matchLogId] ?: continue
                val newRuleId = ruleIdMap[s.ruleItemId] ?: continue
                statusesToInsert.add(
                    s.copy(
                        id = 0L,
                        matchLogId = newMatchId,
                        ruleItemId = newRuleId
                    )
                )
            }
            if (statusesToInsert.isNotEmpty()) {
                dao.insertMatchRuleStatuses(statusesToInsert)
            }

            // MERGE Tactical Data dengan Smart Deduplication (Role & Principle Matching)
            val existingRoles = tacticalDao.getAllRoles()
            val existingRoleByName = existingRoles.associateBy { it.name.trim().lowercase() }
            val roleIdMap = mutableMapOf<Long, Long>()

            for (tr in data.tacticalRoles) {
                val oldId = tr.id
                val matchedExisting = existingRoleByName[tr.name.trim().lowercase()]
                if (matchedExisting != null) {
                    roleIdMap[oldId] = matchedExisting.id
                } else {
                    val newId = tacticalDao.insertRole(tr.copy(id = 0L))
                    roleIdMap[oldId] = newId
                }
            }

            val existingPrinciples = tacticalDao.getAllPrinciples()
            val existingPrincipleByKey = existingPrinciples.associateBy { "${it.roleId}_${it.text.trim().lowercase()}" }
            val principleIdMap = mutableMapOf<Long, Long>()

            for (tp in data.tacticalPrinciples) {
                val newRoleId = roleIdMap[tp.roleId] ?: continue
                val oldId = tp.id
                val key = "${newRoleId}_${tp.text.trim().lowercase()}"
                val matchedExisting = existingPrincipleByKey[key]
                if (matchedExisting != null) {
                    principleIdMap[oldId] = matchedExisting.id
                } else {
                    val newId = tacticalDao.insertPrinciple(tp.copy(id = 0L, roleId = newRoleId))
                    principleIdMap[oldId] = newId
                }
            }

            val evalIdMap = mutableMapOf<Long, Long>()
            for (te in data.tacticalMatchEvals) {
                val newRoleId = roleIdMap[te.roleId] ?: continue
                val oldId = te.id
                val newId = tacticalDao.insertMatchEval(te.copy(id = 0L, roleId = newRoleId))
                evalIdMap[oldId] = newId
            }

            val evalItemsToInsert = mutableListOf<TacticalEvalItem>()
            for (tei in data.tacticalEvalItems) {
                val newEvalId = evalIdMap[tei.evalId] ?: continue
                val newPrincipleId = principleIdMap[tei.principleId] ?: continue
                evalItemsToInsert.add(
                    tei.copy(
                        id = 0L,
                        evalId = newEvalId,
                        principleId = newPrincipleId
                    )
                )
            }
            if (evalItemsToInsert.isNotEmpty()) {
                tacticalDao.insertEvalItems(evalItemsToInsert)
            }

            // Merge Hero Playbooks: timpa jika ada catatan baru di backup
            if (data.heroPlaybooks.isNotEmpty()) {
                tacticalDao.insertHeroPlaybooks(data.heroPlaybooks)
            }
            if (data.roleLaneNotes.isNotEmpty()) {
                tacticalDao.insertRoleLaneNotes(data.roleLaneNotes)
            }
            if (data.tacticalSituations.isNotEmpty()) {
                tacticalDao.insertSituations(data.tacticalSituations)
            }
        }
        true
    }

    suspend fun importDataJson(jsonString: String, overwrite: Boolean = false): Boolean {
        val data = ExportImportHelper.parseFromJson(jsonString)
        return importData(data, overwrite)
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
