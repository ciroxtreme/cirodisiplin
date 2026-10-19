package com.example.tactical.data

import com.example.tactical.model.PrincipleFailureStat
import com.example.tactical.model.RoleTacticalSummary
import com.example.tactical.model.TacticalCorrelationStat
import com.example.tactical.model.TacticalEvalDetail
import com.example.tactical.model.TacticalEvalItem
import com.example.tactical.model.TacticalEvalItemWithPrinciple
import com.example.tactical.model.TacticalMatchEval
import com.example.tactical.model.TacticalPrinciple
import com.example.tactical.model.TacticalRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class TacticalRepository(private val dao: TacticalDao) {

    fun getActiveRolesFlow(): Flow<List<TacticalRole>> = dao.getActiveRolesFlow()

    fun getAllPrinciplesFlow(): Flow<List<TacticalPrinciple>> = dao.getAllActivePrinciplesFlow()

    fun getPrinciplesForRoleFlow(roleId: Long): Flow<List<TacticalPrinciple>> = dao.getPrinciplesForRoleFlow(roleId)

    suspend fun addRole(name: String, colorHex: String = "#FFB300"): Long {
        val count = dao.getActiveRoles().size
        return dao.insertRole(TacticalRole(name = name.trim(), colorHex = colorHex, sortOrder = count))
    }

    suspend fun updateRole(role: TacticalRole) {
        dao.updateRole(role)
    }

    suspend fun deleteRole(roleId: Long) {
        dao.softDeleteRole(roleId)
    }

    suspend fun addPrinciple(roleId: Long, text: String): Long {
        val count = dao.getPrinciplesForRole(roleId).size
        return dao.insertPrinciple(TacticalPrinciple(roleId = roleId, text = text.trim(), sortOrder = count))
    }

    suspend fun updatePrinciple(principle: TacticalPrinciple) {
        dao.updatePrinciple(principle)
    }

    suspend fun deletePrinciple(principleId: Long) {
        dao.softDeletePrinciple(principleId)
    }

    suspend fun logMatchEvaluation(
        roleId: Long,
        gameName: String = "Mobile Legends",
        evalMap: Map<Long, Boolean>, // principleId -> isDone (true = ✅, false = ❎)
        matchResult: String = "MENANG",
        medal: String = "GOLD",
        deathCount: String = "≥ 2",
        notes: String = ""
    ): Long {
        val matchCount = dao.getMatchCountForRole(roleId) + 1
        val eval = TacticalMatchEval(
            roleId = roleId,
            matchNumber = matchCount,
            gameName = gameName,
            timestamp = System.currentTimeMillis(),
            matchResult = matchResult,
            medal = medal,
            deathCount = deathCount,
            notes = notes
        )
        val evalId = dao.insertMatchEval(eval)
        val items = evalMap.map { (principleId, isDone) ->
            TacticalEvalItem(
                evalId = evalId,
                principleId = principleId,
                isDone = isDone
            )
        }
        dao.insertEvalItems(items)
        return evalId
    }

    suspend fun deleteMatchEval(evalId: Long) {
        dao.deleteEvalItemsForEval(evalId)
        dao.deleteMatchEval(evalId)
    }

    // Menggabungkan Eval + Role + Items untuk tampilan list detail
    fun getEvalDetailsFlow(): Flow<List<TacticalEvalDetail>> {
        return combine(
            dao.getAllMatchEvalsFlow(),
            dao.getActiveRolesFlow(),
            dao.getAllActivePrinciplesFlow(),
            dao.getAllEvalItemsFlow()
        ) { evals, roles, principles, items ->
            val roleMap = roles.associateBy { it.id }
            val principleMap = principles.associateBy { it.id }
            val itemsByEvalId = items.groupBy { it.evalId }

            evals.map { eval ->
                val evalItems = itemsByEvalId[eval.id] ?: emptyList()
                val detailedItems = evalItems.map { item ->
                    TacticalEvalItemWithPrinciple(
                        item = item,
                        principleText = principleMap[item.principleId]?.text ?: "Aturan #${item.principleId}"
                    )
                }
                TacticalEvalDetail(
                    eval = eval,
                    roleName = roleMap[eval.roleId]?.name ?: "Role Lain",
                    items = detailedItems
                )
            }
        }
    }

    // Statistik Kegagalan (Berapa kali gagal karena apa)
    fun getPrincipleFailureStatsFlow(): Flow<List<PrincipleFailureStat>> {
        return combine(
            dao.getAllActivePrinciplesFlow(),
            dao.getActiveRolesFlow(),
            dao.getAllEvalItemsFlow()
        ) { principles, roles, items ->
            val roleMap = roles.associateBy { it.id }
            val itemsByPrinciple = items.groupBy { it.principleId }

            principles.map { p ->
                val testedItems = itemsByPrinciple[p.id] ?: emptyList()
                val fails = testedItems.count { !it.isDone }
                val passes = testedItems.count { it.isDone }
                val total = testedItems.size
                val failRate = if (total > 0) (fails.toFloat() / total) * 100f else 0f

                PrincipleFailureStat(
                    principleId = p.id,
                    principleText = p.text,
                    roleName = roleMap[p.roleId]?.name ?: "Umum",
                    failCount = fails,
                    passCount = passes,
                    totalTested = total,
                    failRatePercentage = failRate
                )
            }.filter { it.totalTested > 0 }
             .sortedByDescending { it.failCount }
        }
    }

    // Korelasi Performa: Sempurna (0 Blunder) vs Banyak Blunder
    fun getCorrelationStatFlow(roleIdFilter: Long? = null): Flow<TacticalCorrelationStat> {
        return combine(
            dao.getAllMatchEvalsFlow(),
            dao.getAllEvalItemsFlow()
        ) { evals, items ->
            val filteredEvals = if (roleIdFilter == null) evals else evals.filter { it.roleId == roleIdFilter }
            val itemsByEvalId = items.groupBy { it.evalId }

            var perfectMatches = 0
            var perfectWins = 0
            var perfectMvpGold = 0

            var flawedMatches = 0
            var flawedWins = 0
            var flawedMvpGold = 0

            var totalMvp = 0
            var totalGold = 0
            var totalSilver = 0
            var totalBronze = 0

            var kdaGte2 = 0
            var kda2 = 0
            var kdaLte1 = 0

            var highKdaMatches = 0
            var highKdaWins = 0
            var lowKdaMatches = 0
            var lowKdaWins = 0

            filteredEvals.forEach { eval ->
                val evalItems = itemsByEvalId[eval.id] ?: emptyList()
                val failCount = evalItems.count { !it.isDone }
                val isWin = eval.matchResult == "MENANG"
                val isMvpGold = eval.medal == "MVP" || eval.medal == "GOLD"

                when (eval.medal) {
                    "MVP" -> totalMvp++
                    "GOLD" -> totalGold++
                    "SILVER" -> totalSilver++
                    "BRONZE" -> totalBronze++
                }

                // Normalisasi KDA (kompatibel juga jika data lama 0x/1x/2x/>3x)
                val isHighKda = eval.deathCount.contains("≥") || eval.deathCount == "0x" || eval.deathCount == "1x"
                val isMidKda = eval.deathCount == "2" || eval.deathCount == "2x"
                val isLowKda = eval.deathCount.contains("≤") || eval.deathCount == ">3x" || eval.deathCount == "3x"

                if (isHighKda) {
                    kdaGte2++
                    highKdaMatches++
                    if (isWin) highKdaWins++
                } else if (isMidKda) {
                    kda2++
                } else {
                    kdaLte1++
                    lowKdaMatches++
                    if (isWin) lowKdaWins++
                }

                if (failCount == 0) {
                    perfectMatches++
                    if (isWin) perfectWins++
                    if (isMvpGold) perfectMvpGold++
                } else {
                    flawedMatches++
                    if (isWin) flawedWins++
                    if (isMvpGold) flawedMvpGold++
                }
            }

            TacticalCorrelationStat(
                perfectMatchesCount = perfectMatches,
                perfectWinsCount = perfectWins,
                perfectWinRate = if (perfectMatches > 0) (perfectWins.toFloat() / perfectMatches) * 100f else 0f,
                perfectMvpGoldCount = perfectMvpGold,
                perfectMvpGoldRate = if (perfectMatches > 0) (perfectMvpGold.toFloat() / perfectMatches) * 100f else 0f,

                flawedMatchesCount = flawedMatches,
                flawedWinsCount = flawedWins,
                flawedWinRate = if (flawedMatches > 0) (flawedWins.toFloat() / flawedMatches) * 100f else 0f,
                flawedMvpGoldCount = flawedMvpGold,
                flawedMvpGoldRate = if (flawedMatches > 0) (flawedMvpGold.toFloat() / flawedMatches) * 100f else 0f,

                totalMvpCount = totalMvp,
                totalGoldCount = totalGold,
                totalSilverCount = totalSilver,
                totalBronzeCount = totalBronze,

                kdaGte2Count = kdaGte2,
                kda2Count = kda2,
                kdaLte1Count = kdaLte1,

                highKdaMatchesCount = highKdaMatches,
                highKdaWinRate = if (highKdaMatches > 0) (highKdaWins.toFloat() / highKdaMatches) * 100f else 0f,
                lowKdaMatchesCount = lowKdaMatches,
                lowKdaWinRate = if (lowKdaMatches > 0) (lowKdaWins.toFloat() / lowKdaMatches) * 100f else 0f
            )
        }
    }

    suspend fun seedDefaultsIfEmpty() {
        val existing = dao.getActiveRoles()
        if (existing.isEmpty()) {
            com.example.data.AppDatabase.seedTacticalDefaultData(dao)
        }
    }
}
