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

    suspend fun addPrinciple(roleId: Long, text: String, description: String? = null): Long {
        val count = dao.getPrinciplesForRole(roleId).size
        return dao.insertPrinciple(
            TacticalPrinciple(
                roleId = roleId,
                text = text.trim(),
                description = description?.trim()?.ifBlank { null },
                sortOrder = count
            )
        )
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
        evalMap: Map<Long, Int>, // principleId -> status (1 = ✅ Done, 0 = ❎ Blunder, 2 = ➖ N/A)
        matchResult: String = "MENANG",
        medal: String = "GOLD",
        deathCount: String = "≥ 2",
        notes: String = "",
        heroName: String = "",
        complexSituation: String = ""
    ): Long {
        val matchCount = dao.getMatchCountForRole(roleId) + 1
        val eval = TacticalMatchEval(
            roleId = roleId,
            matchNumber = matchCount,
            heroName = heroName,
            complexSituation = complexSituation,
            gameName = gameName,
            timestamp = System.currentTimeMillis(),
            matchResult = matchResult,
            medal = medal,
            deathCount = deathCount,
            notes = notes
        )
        val evalId = dao.insertMatchEval(eval)
        val items = evalMap.map { (principleId, statusVal) ->
            TacticalEvalItem(
                evalId = evalId,
                principleId = principleId,
                isDone = (statusVal == 1),
                status = statusVal
            )
        }
        dao.insertEvalItems(items)
        return evalId
    }

    suspend fun updateMatchEvaluation(
        evalId: Long,
        roleId: Long,
        gameName: String = "Mobile Legends",
        evalMap: Map<Long, Int>,
        matchResult: String,
        medal: String,
        deathCount: String,
        notes: String,
        heroName: String = "",
        complexSituation: String = ""
    ) {
        val existing = dao.getMatchEvalById(evalId) ?: return
        val updated = existing.copy(
            roleId = roleId,
            gameName = gameName,
            matchResult = matchResult,
            medal = medal,
            deathCount = deathCount,
            notes = notes,
            heroName = heroName,
            complexSituation = complexSituation
        )
        dao.updateMatchEval(updated)

        // Update checklist items: hapus item lama dari eval ini lalu insert ulang status yang baru
        dao.deleteEvalItemsForEval(evalId)
        val items = evalMap.map { (principleId, statusVal) ->
            TacticalEvalItem(
                evalId = evalId,
                principleId = principleId,
                isDone = (statusVal == 1),
                status = statusVal
            )
        }
        dao.insertEvalItems(items)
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
                val testedItems = (itemsByPrinciple[p.id] ?: emptyList()).filter { it.status != 2 } // Abaikan item dengan status N/A (2)
                val fails = testedItems.count { it.status == 0 }
                val passes = testedItems.count { it.status == 1 }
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
            var perfectSupremeMvp = 0
            var perfectMvp = 0
            var perfectSupreme = 0
            var perfectGold = 0
            var perfectSilver = 0
            var perfectBronze = 0
            var perfectKdaGte2 = 0
            var perfectKda2 = 0
            var perfectKdaLte1 = 0

            var flawedMatches = 0
            var flawedWins = 0
            var flawedSupremeMvp = 0
            var flawedMvp = 0
            var flawedSupreme = 0
            var flawedGold = 0
            var flawedSilver = 0
            var flawedBronze = 0
            var flawedKdaGte2 = 0
            var flawedKda2 = 0
            var flawedKdaLte1 = 0

            var totalSupremeMvp = 0
            var totalMvp = 0
            var totalSupreme = 0
            var totalGold = 0
            var totalSilver = 0
            var totalBronze = 0

            var kdaGte2 = 0
            var kda2 = 0
            var kdaLte1 = 0

            filteredEvals.forEach { eval ->
                val evalItems = itemsByEvalId[eval.id] ?: emptyList()
                val failCount = evalItems.count { it.status == 0 } // Hanya hitung blunder nyata (status == 0)
                val isWin = eval.matchResult == "MENANG"

                when (eval.medal) {
                    "SUPREME_MVP" -> totalSupremeMvp++
                    "MVP" -> totalMvp++
                    "SUPREME" -> totalSupreme++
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
                } else if (isMidKda) {
                    kda2++
                } else {
                    kdaLte1++
                }

                if (failCount == 0) {
                    perfectMatches++
                    if (isWin) perfectWins++
                    when (eval.medal) {
                        "SUPREME_MVP" -> perfectSupremeMvp++
                        "MVP" -> perfectMvp++
                        "SUPREME" -> perfectSupreme++
                        "GOLD" -> perfectGold++
                        "SILVER" -> perfectSilver++
                        "BRONZE" -> perfectBronze++
                    }
                    if (isHighKda) perfectKdaGte2++
                    else if (isMidKda) perfectKda2++
                    else perfectKdaLte1++
                } else {
                    flawedMatches++
                    if (isWin) flawedWins++
                    when (eval.medal) {
                        "SUPREME_MVP" -> flawedSupremeMvp++
                        "MVP" -> flawedMvp++
                        "SUPREME" -> flawedSupreme++
                        "GOLD" -> flawedGold++
                        "SILVER" -> flawedSilver++
                        "BRONZE" -> flawedBronze++
                    }
                    if (isHighKda) flawedKdaGte2++
                    else if (isMidKda) flawedKda2++
                    else flawedKdaLte1++
                }
            }

            TacticalCorrelationStat(
                perfectMatchesCount = perfectMatches,
                perfectWinsCount = perfectWins,
                perfectWinRate = if (perfectMatches > 0) (perfectWins.toFloat() / perfectMatches) * 100f else 0f,
                perfectSupremeMvpCount = perfectSupremeMvp,
                perfectMvpCount = perfectMvp,
                perfectSupremeCount = perfectSupreme,
                perfectGoldCount = perfectGold,
                perfectSilverCount = perfectSilver,
                perfectBronzeCount = perfectBronze,
                perfectKdaGte2Count = perfectKdaGte2,
                perfectKda2Count = perfectKda2,
                perfectKdaLte1Count = perfectKdaLte1,

                flawedMatchesCount = flawedMatches,
                flawedWinsCount = flawedWins,
                flawedWinRate = if (flawedMatches > 0) (flawedWins.toFloat() / flawedMatches) * 100f else 0f,
                flawedSupremeMvpCount = flawedSupremeMvp,
                flawedMvpCount = flawedMvp,
                flawedSupremeCount = flawedSupreme,
                flawedGoldCount = flawedGold,
                flawedSilverCount = flawedSilver,
                flawedBronzeCount = flawedBronze,
                flawedKdaGte2Count = flawedKdaGte2,
                flawedKda2Count = flawedKda2,
                flawedKdaLte1Count = flawedKdaLte1,

                totalSupremeMvpCount = totalSupremeMvp,
                totalMvpCount = totalMvp,
                totalSupremeCount = totalSupreme,
                totalGoldCount = totalGold,
                totalSilverCount = totalSilver,
                totalBronzeCount = totalBronze,
                kdaGte2Count = kdaGte2,
                kda2Count = kda2,
                kdaLte1Count = kdaLte1
            )
        }
    }

    suspend fun seedDefaultsIfEmpty() {
        val existing = dao.getActiveRoles()
        if (existing.isEmpty()) {
            com.example.data.AppDatabase.seedTacticalDefaultData(dao)
        }
        val existingSituations = dao.getAllSituations()
        if (existingSituations.isEmpty()) {
            val defaultSituations = listOf(
                com.example.tactical.model.TacticalSituation(title = "Mm agresif", sortOrder = 0),
                com.example.tactical.model.TacticalSituation(title = "Ga ada tank tebel", sortOrder = 1),
                com.example.tactical.model.TacticalSituation(title = "Jungler feeder / no obj", sortOrder = 2),
                com.example.tactical.model.TacticalSituation(title = "Kalah draft total", sortOrder = 3),
                com.example.tactical.model.TacticalSituation(title = "Troll / AFK satu tim", sortOrder = 4)
            )
            dao.insertSituations(defaultSituations)
        }
    }

    // --- PLAYBOOK & LANE NOTES REPO METHODS ---
    fun getAllHeroPlaybooksFlow(): Flow<List<com.example.tactical.model.HeroPlaybook>> = dao.getAllHeroPlaybooksFlow()

    fun getHeroPlaybooksByLaneFlow(lane: String): Flow<List<com.example.tactical.model.HeroPlaybook>> = dao.getHeroPlaybooksByLaneFlow(lane)

    suspend fun getHeroPlaybookById(heroId: String): com.example.tactical.model.HeroPlaybook? = dao.getHeroPlaybookById(heroId)

    suspend fun updateHeroPlaybook(hero: com.example.tactical.model.HeroPlaybook) {
        dao.updateHeroPlaybook(hero.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun insertHeroPlaybooks(heroes: List<com.example.tactical.model.HeroPlaybook>) {
        dao.insertHeroPlaybooks(heroes)
    }

    fun getAllRoleLaneNotesFlow(): Flow<List<com.example.tactical.model.RoleLaneNote>> = dao.getAllRoleLaneNotesFlow()

    suspend fun getRoleLaneNote(lane: String): com.example.tactical.model.RoleLaneNote? = dao.getRoleLaneNote(lane)

    suspend fun saveRoleLaneNote(lane: String, title: String, generalNotes: String) {
        dao.insertRoleLaneNote(
            com.example.tactical.model.RoleLaneNote(
                roleLane = lane,
                title = title,
                generalNotes = generalNotes,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun seedHeroPlaybooksIfEmpty(context: android.content.Context) {
        try {
            val jsonString = context.assets.open("mlbb_heroes.json").bufferedReader().use { it.readText() }
            val jsonArr = org.json.JSONArray(jsonString)
            val existing = dao.getAllHeroPlaybooks().associateBy { it.heroName.lowercase() }
            val toInsertOrUpdate = mutableListOf<com.example.tactical.model.HeroPlaybook>()

            for (i in 0 until jsonArr.length()) {
                val obj = jsonArr.getJSONObject(i)
                val heroId = obj.getString("heroId")
                val name = obj.getString("name")
                val lane = obj.getString("roleLane")
                val url = obj.getString("avatarUrl")

                val existingHero = existing[name.lowercase()]
                if (existingHero != null) {
                    // Perbarui avatarUrl ke Fandom HD terbaru jika berbeda, pertahankan roleLane custom & catatan Tuan Ciro jika sudah pernah diatur
                    val needAvatarUpdate = url.isNotEmpty() && existingHero.avatarUrl != url
                    if (needAvatarUpdate) {
                        toInsertOrUpdate.add(
                            existingHero.copy(
                                avatarUrl = url
                            )
                        )
                    }
                } else {
                    // Hero baru
                    toInsertOrUpdate.add(
                        com.example.tactical.model.HeroPlaybook(
                            heroId = heroId,
                            heroName = name,
                            roleLane = lane,
                            avatarUrl = url,
                            tags = "",
                            dos = "",
                            donts = "",
                            combos = "",
                            coreItems = ""
                        )
                    )
                }
            }
            if (toInsertOrUpdate.isNotEmpty()) {
                dao.insertHeroPlaybooks(toInsertOrUpdate)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val existingNotes = dao.getAllRoleLaneNotes()
        if (existingNotes.isEmpty()) {
            val defaultNotes = listOf(
                com.example.tactical.model.RoleLaneNote(
                    roleLane = "GOLD",
                    title = "Gold Lane (Marksman)",
                    generalNotes = "1. Fokus farming menit 1-5, jangan nafsu kill jika wave belum bersih.\n2. Waspada gank mid/roam musuh, freeze minion dekat turret jika tertekan.\n3. Jangan buka bush sendirian tanpa perlindungan tank/roam."
                ),
                com.example.tactical.model.RoleLaneNote(
                    roleLane = "EXP",
                    title = "EXP Lane (Fighter / Tank)",
                    generalNotes = "1. Menang level 2/4 untuk trade damage.\n2. Prioritas bantu kontes Turtle pertama (menit 2) jika lane aman.\n3. Saat teamfight, fokus zoning damage dealer musuh (Mage/MM)."
                ),
                com.example.tactical.model.RoleLaneNote(
                    roleLane = "MID",
                    title = "Mid Lane (Mage)",
                    generalNotes = "1. Bersihkan wave secepat mungkin, lalu rotasi bantu Gold atau EXP lane.\n2. Cek bush menggunakan skill jarak jauh, jangan face check.\n3. Jangan pernah jalan sendirian di river tanpa vision."
                ),
                com.example.tactical.model.RoleLaneNote(
                    roleLane = "ROAM",
                    title = "Roamer (Tank / Support)",
                    generalNotes = "1. Buka map dan berikan info lokasi jungler musuh di awal game.\n2. Bantu jungler amankan buff, lalu cover laner yang ditekan.\n3. Disiplin inisiasi: pastikan kawan siap follow-up sebelum ulti/stun."
                ),
                com.example.tactical.model.RoleLaneNote(
                    roleLane = "JUNGLE",
                    title = "Jungler (Assassin / Fighter / Tank)",
                    generalNotes = "1. Efisiensi rute rotasi buff dan creep hutan.\n2. Amankan objektif objektif utama: Turtle dan Lord dengan Retribution tepat waktu.\n3. Incar shutdown carry musuh, hindari trade kill yang tidak menguntungkan."
                )
            )
            dao.insertRoleLaneNotes(defaultNotes)
        }
    }


    // --- TACTICAL SITUATIONS REPO METHODS ---
    fun getAllSituationsFlow(): Flow<List<com.example.tactical.model.TacticalSituation>> = dao.getAllSituationsFlow()

    suspend fun addSituation(title: String) {
        val list = dao.getAllSituations()
        dao.insertSituation(
            com.example.tactical.model.TacticalSituation(
                title = title.trim(),
                sortOrder = list.size
            )
        )
    }

    suspend fun updateSituation(situation: com.example.tactical.model.TacticalSituation) {
        dao.updateSituation(situation)
    }

    suspend fun deleteSituation(id: Long) {
        dao.deleteSituation(id)
    }

}
