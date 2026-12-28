package com.example.data

import com.example.data.model.GameGroup
import com.example.data.model.MatchLog
import com.example.data.model.MatchRuleStatus
import com.example.data.model.RankSettings
import com.example.data.model.RuleItem
import com.example.tactical.model.TacticalEvalItem
import com.example.tactical.model.TacticalMatchEval
import com.example.tactical.model.TacticalPrinciple
import com.example.tactical.model.TacticalRole
import org.json.JSONArray
import org.json.JSONObject

object ExportImportHelper {

    data class AppSettingsBackup(
        val customOutcomes: List<String>,
        val rankSettings: RankSettings,
        val matchFilterMode: String
    )

    fun exportToJson(
        gameGroups: List<GameGroup>,
        ruleItems: List<RuleItem>,
        matchLogs: List<MatchLog>,
        statuses: List<MatchRuleStatus>,
        settings: AppSettingsBackup? = null,
        tacticalRoles: List<TacticalRole> = emptyList(),
        tacticalPrinciples: List<TacticalPrinciple> = emptyList(),
        tacticalMatchEvals: List<TacticalMatchEval> = emptyList(),
        tacticalEvalItems: List<TacticalEvalItem> = emptyList(),
        heroPlaybooks: List<com.example.tactical.model.HeroPlaybook> = emptyList(),
        roleLaneNotes: List<com.example.tactical.model.RoleLaneNote> = emptyList(),
        tacticalSituations: List<com.example.tactical.model.TacticalSituation> = emptyList()
    ): String {
        val root = JSONObject()
        root.put("version", 3)
        root.put("appName", "GameCheck")
        root.put("exportedAt", System.currentTimeMillis())

        val gamesArr = JSONArray()
        for (g in gameGroups) {
            val obj = JSONObject()
            obj.put("id", g.id)
            obj.put("name", g.name)
            obj.put("iconName", g.iconName)
            obj.put("colorHex", g.colorHex)
            obj.put("isDeleted", g.isDeleted)
            obj.put("createdAt", g.createdAt)
            gamesArr.put(obj)
        }
        root.put("gameGroups", gamesArr)

        val rulesArr = JSONArray()
        for (r in ruleItems) {
            val obj = JSONObject()
            obj.put("id", r.id)
            obj.put("gameGroupId", r.gameGroupId)
            obj.put("title", r.title)
            obj.put("iconName", r.iconName)
            obj.put("colorHex", r.colorHex)
            obj.put("isDeleted", r.isDeleted)
            obj.put("sortOrder", r.sortOrder)
            obj.put("isDefaultDone", r.isDefaultDone)
            if (r.description != null) obj.put("description", r.description)
            if (r.groupName != null) obj.put("groupName", r.groupName)
            obj.put("createdAt", r.createdAt)
            rulesArr.put(obj)
        }
        root.put("ruleItems", rulesArr)

        val matchesArr = JSONArray()
        for (m in matchLogs) {
            val obj = JSONObject()
            obj.put("id", m.id)
            obj.put("matchNumber", m.matchNumber)
            obj.put("gameGroupId", m.gameGroupId)
            obj.put("timestamp", m.timestamp)
            if (m.matchResult != null) obj.put("matchResult", m.matchResult)
            if (m.notes != null) obj.put("notes", m.notes)
            if (m.emotionLevel != null) obj.put("emotionLevel", m.emotionLevel)
            if (m.matchMode != null) obj.put("matchMode", m.matchMode)
            if (m.constantCount != null) obj.put("constantCount", m.constantCount)
            matchesArr.put(obj)
        }
        root.put("matchLogs", matchesArr)

        val statusesArr = JSONArray()
        for (s in statuses) {
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("matchLogId", s.matchLogId)
            obj.put("ruleItemId", s.ruleItemId)
            obj.put("isDone", s.isDone)
            statusesArr.put(obj)
        }
        root.put("matchRuleStatuses", statusesArr)

        if (settings != null) {
            val settingsObj = JSONObject()
            val outcomesArr = JSONArray()
            for (outcome in settings.customOutcomes) {
                outcomesArr.put(outcome)
            }
            settingsObj.put("customOutcomes", outcomesArr)

            val rankObj = JSONObject()
            rankObj.put("base100", settings.rankSettings.base100)
            rankObj.put("base80", settings.rankSettings.base80)
            rankObj.put("base50", settings.rankSettings.base50)
            rankObj.put("streakBonus", settings.rankSettings.streakBonus)
            rankObj.put("winBonus", settings.rankSettings.winBonus)
            rankObj.put("loseBonus", settings.rankSettings.loseBonus)
            rankObj.put("drawBonus", settings.rankSettings.drawBonus)

            val bonusMapObj = JSONObject()
            settings.rankSettings.outcomeRpBonusMap.forEach { (k, v) ->
                bonusMapObj.put(k, v)
            }
            rankObj.put("outcomeRpBonusMap", bonusMapObj)
            settingsObj.put("rankSettings", rankObj)

            settingsObj.put("matchFilterMode", settings.matchFilterMode)

            root.put("settings", settingsObj)
        }

        // Tactical Data Serialization
        val rolesArr = JSONArray()
        for (r in tacticalRoles) {
            val obj = JSONObject()
            obj.put("id", r.id)
            obj.put("name", r.name)
            obj.put("iconName", r.iconName)
            obj.put("colorHex", r.colorHex)
            obj.put("sortOrder", r.sortOrder)
            obj.put("isDeleted", r.isDeleted)
            obj.put("createdAt", r.createdAt)
            rolesArr.put(obj)
        }
        root.put("tacticalRoles", rolesArr)

        val principlesArr = JSONArray()
        for (p in tacticalPrinciples) {
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("roleId", p.roleId)
            obj.put("text", p.text)
            if (p.description != null) obj.put("description", p.description)
            obj.put("sortOrder", p.sortOrder)
            obj.put("isDeleted", p.isDeleted)
            obj.put("createdAt", p.createdAt)
            principlesArr.put(obj)
        }
        root.put("tacticalPrinciples", principlesArr)

        val evalsArr = JSONArray()
        for (e in tacticalMatchEvals) {
            val obj = JSONObject()
            obj.put("id", e.id)
            obj.put("roleId", e.roleId)
            obj.put("matchNumber", e.matchNumber)
            obj.put("heroName", e.heroName)
            obj.put("complexSituation", e.complexSituation)
            obj.put("gameName", e.gameName)
            obj.put("timestamp", e.timestamp)
            obj.put("matchResult", e.matchResult)
            obj.put("medal", e.medal)
            obj.put("deathCount", e.deathCount)
            obj.put("notes", e.notes)
            evalsArr.put(obj)
        }
        root.put("tacticalMatchEvals", evalsArr)

        val evalItemsArr = JSONArray()
        for (ei in tacticalEvalItems) {
            val obj = JSONObject()
            obj.put("id", ei.id)
            obj.put("evalId", ei.evalId)
            obj.put("principleId", ei.principleId)
            obj.put("isDone", ei.isDone)
            obj.put("status", ei.status)
            evalItemsArr.put(obj)
        }
        root.put("tacticalEvalItems", evalItemsArr)

        // Playbook Heroes Serialization
        val playbooksArr = JSONArray()
        for (hp in heroPlaybooks) {
            val obj = JSONObject()
            obj.put("heroId", hp.heroId)
            obj.put("heroName", hp.heroName)
            obj.put("roleLane", hp.roleLane)
            obj.put("avatarUrl", hp.avatarUrl)
            obj.put("tags", hp.tags)
            obj.put("strongAgainst", hp.strongAgainst)
            obj.put("strongAgainstNotes", hp.strongAgainstNotes)
            obj.put("weakAgainst", hp.weakAgainst)
            obj.put("weakAgainstNotes", hp.weakAgainstNotes)
            obj.put("dos", hp.dos)
            obj.put("donts", hp.donts)
            obj.put("combos", hp.combos)
            obj.put("coreItems", hp.coreItems)
            obj.put("durability", hp.durability)
            obj.put("offense", hp.offense)
            obj.put("crowdControl", hp.crowdControl)
            obj.put("isPinned", hp.isPinned)
            obj.put("updatedAt", hp.updatedAt)
            playbooksArr.put(obj)
        }
        root.put("heroPlaybooks", playbooksArr)

        // Role Lane Notes Serialization
        val laneNotesArr = JSONArray()
        for (rn in roleLaneNotes) {
            val obj = JSONObject()
            obj.put("roleLane", rn.roleLane)
            obj.put("title", rn.title)
            obj.put("generalNotes", rn.generalNotes)
            obj.put("updatedAt", rn.updatedAt)
            laneNotesArr.put(obj)
        }
        root.put("roleLaneNotes", laneNotesArr)

        val situationsArr = JSONArray()
        for (sit in tacticalSituations) {
            val obj = JSONObject()
            obj.put("id", sit.id)
            obj.put("title", sit.title)
            obj.put("sortOrder", sit.sortOrder)
            obj.put("createdAt", sit.createdAt)
            situationsArr.put(obj)
        }
        root.put("tacticalSituations", situationsArr)

        return root.toString(2)
    }

    data class ImportData(
        val gameGroups: List<GameGroup>,
        val ruleItems: List<RuleItem>,
        val matchLogs: List<MatchLog>,
        val statuses: List<MatchRuleStatus>,
        val settings: AppSettingsBackup? = null,
        val tacticalRoles: List<TacticalRole> = emptyList(),
        val tacticalPrinciples: List<TacticalPrinciple> = emptyList(),
        val tacticalMatchEvals: List<TacticalMatchEval> = emptyList(),
        val tacticalEvalItems: List<TacticalEvalItem> = emptyList(),
        val heroPlaybooks: List<com.example.tactical.model.HeroPlaybook> = emptyList(),
        val roleLaneNotes: List<com.example.tactical.model.RoleLaneNote> = emptyList(),
        val tacticalSituations: List<com.example.tactical.model.TacticalSituation> = emptyList()
    )

    fun parseFromJson(jsonString: String): ImportData {
        val root = try {
            JSONObject(jsonString)
        } catch (e: Exception) {
            throw IllegalArgumentException("Format data JSON tidak valid: ${e.localizedMessage}")
        }

        // Validasi appName == "GameCheck"
        val appName = root.optString("appName", "")
        if (appName != "GameCheck") {
            throw IllegalArgumentException("File backup bukan untuk aplikasi GameCheck (appName: '$appName')")
        }

        // Validasi field version
        if (!root.has("version")) {
            throw IllegalArgumentException("File backup tidak memiliki field 'version'")
        }
        val version = root.optInt("version", -1)
        if (version < 1) {
            throw IllegalArgumentException("Versi file backup tidak valid ($version)")
        }

        val gamesList = mutableListOf<GameGroup>()
        val gamesArr = root.optJSONArray("gameGroups") ?: JSONArray()
        for (i in 0 until gamesArr.length()) {
            val obj = gamesArr.getJSONObject(i)
            gamesList.add(
                GameGroup(
                    id = obj.optLong("id", 0L),
                    name = obj.getString("name"),
                    iconName = obj.optString("iconName", "gamepad"),
                    colorHex = obj.optString("colorHex", "#D96B43"),
                    isDeleted = obj.optBoolean("isDeleted", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val rulesList = mutableListOf<RuleItem>()
        val rulesArr = root.optJSONArray("ruleItems") ?: JSONArray()
        for (i in 0 until rulesArr.length()) {
            val obj = rulesArr.getJSONObject(i)
            rulesList.add(
                RuleItem(
                    id = obj.optLong("id", 0L),
                    gameGroupId = obj.getLong("gameGroupId"),
                    title = obj.getString("title"),
                    iconName = obj.optString("iconName", "check_circle"),
                    colorHex = obj.optString("colorHex", "#709775"),
                    isDeleted = obj.optBoolean("isDeleted", false),
                    sortOrder = obj.optInt("sortOrder", 0),
                    isDefaultDone = obj.optBoolean("isDefaultDone", false),
                    description = if (obj.has("description") && !obj.isNull("description")) obj.getString("description") else null,
                    groupName = if (obj.has("groupName") && !obj.isNull("groupName")) obj.getString("groupName") else null,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val matchesList = mutableListOf<MatchLog>()
        val matchesArr = root.optJSONArray("matchLogs") ?: JSONArray()
        for (i in 0 until matchesArr.length()) {
            val obj = matchesArr.getJSONObject(i)
            matchesList.add(
                MatchLog(
                    id = obj.optLong("id", 0L),
                    matchNumber = obj.getInt("matchNumber"),
                    gameGroupId = obj.getLong("gameGroupId"),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    matchResult = if (obj.has("matchResult") && !obj.isNull("matchResult")) obj.getString("matchResult") else null,
                    notes = if (obj.has("notes") && !obj.isNull("notes")) obj.getString("notes") else null,
                    emotionLevel = if (obj.has("emotionLevel") && !obj.isNull("emotionLevel")) obj.getString("emotionLevel") else null,
                    matchMode = if (obj.has("matchMode") && !obj.isNull("matchMode")) obj.getString("matchMode") else null,
                    constantCount = if (obj.has("constantCount") && !obj.isNull("constantCount")) obj.getInt("constantCount") else null
                )
            )
        }

        val statusesList = mutableListOf<MatchRuleStatus>()
        val statusesArr = root.optJSONArray("matchRuleStatuses") ?: JSONArray()
        for (i in 0 until statusesArr.length()) {
            val obj = statusesArr.getJSONObject(i)
            statusesList.add(
                MatchRuleStatus(
                    id = obj.optLong("id", 0L),
                    matchLogId = obj.getLong("matchLogId"),
                    ruleItemId = obj.getLong("ruleItemId"),
                    isDone = obj.getBoolean("isDone")
                )
            )
        }

        // Parsing settings (jika ada di v2, jika v1 abaikan tanpa error)
        var settingsBackup: AppSettingsBackup? = null
        if (root.has("settings") && !root.isNull("settings")) {
            try {
                val settingsObj = root.getJSONObject("settings")

                val outcomesList = mutableListOf<String>()
                val outcomesArr = settingsObj.optJSONArray("customOutcomes")
                if (outcomesArr != null) {
                    for (i in 0 until outcomesArr.length()) {
                        val item = outcomesArr.getString(i)
                        if (item.isNotBlank()) outcomesList.add(item)
                    }
                }

                var rankSettings = RankSettings()
                val rankObj = settingsObj.optJSONObject("rankSettings")
                if (rankObj != null) {
                    val bonusMap = mutableMapOf<String, Int>()
                    val bonusMapObj = rankObj.optJSONObject("outcomeRpBonusMap")
                    if (bonusMapObj != null) {
                        val keys = bonusMapObj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            bonusMap[key] = bonusMapObj.getInt(key)
                        }
                    }
                    rankSettings = RankSettings(
                        base100 = rankObj.optInt("base100", 45),
                        base80 = rankObj.optInt("base80", 30),
                        base50 = rankObj.optInt("base50", 10),
                        streakBonus = rankObj.optInt("streakBonus", 3),
                        winBonus = rankObj.optInt("winBonus", 8),
                        loseBonus = rankObj.optInt("loseBonus", 0),
                        drawBonus = rankObj.optInt("drawBonus", 0),
                        outcomeRpBonusMap = bonusMap
                    )
                }

                val filterMode = settingsObj.optString("matchFilterMode", "TODAY")
                settingsBackup = AppSettingsBackup(
                    customOutcomes = if (outcomesList.isNotEmpty()) outcomesList else listOf("Menang", "Kalah", "Seri"),
                    rankSettings = rankSettings,
                    matchFilterMode = filterMode
                )
            } catch (e: Exception) {
                // Abaikan kesalahan parsial jika parsing settings gagal
            }
        }

        // Parsing Tactical Data (jika ada di v3, backward compatible jika tidak ada)
        val tacticalRolesList = mutableListOf<TacticalRole>()
        val rolesArr = root.optJSONArray("tacticalRoles") ?: JSONArray()
        for (i in 0 until rolesArr.length()) {
            val obj = rolesArr.getJSONObject(i)
            tacticalRolesList.add(
                TacticalRole(
                    id = obj.optLong("id", 0L),
                    name = obj.getString("name"),
                    iconName = obj.optString("iconName", "sports_esports"),
                    colorHex = obj.optString("colorHex", "#FFB300"),
                    sortOrder = obj.optInt("sortOrder", 0),
                    isDeleted = obj.optBoolean("isDeleted", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val tacticalPrinciplesList = mutableListOf<TacticalPrinciple>()
        val principlesArr = root.optJSONArray("tacticalPrinciples") ?: JSONArray()
        for (i in 0 until principlesArr.length()) {
            val obj = principlesArr.getJSONObject(i)
            tacticalPrinciplesList.add(
                TacticalPrinciple(
                    id = obj.optLong("id", 0L),
                    roleId = obj.getLong("roleId"),
                    text = obj.getString("text"),
                    description = if (obj.has("description") && !obj.isNull("description")) obj.optString("description") else null,
                    sortOrder = obj.optInt("sortOrder", 0),
                    isDeleted = obj.optBoolean("isDeleted", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val tacticalMatchEvalsList = mutableListOf<TacticalMatchEval>()
        val evalsArr = root.optJSONArray("tacticalMatchEvals") ?: JSONArray()
        for (i in 0 until evalsArr.length()) {
            val obj = evalsArr.getJSONObject(i)
            tacticalMatchEvalsList.add(
                TacticalMatchEval(
                    id = obj.optLong("id", 0L),
                    roleId = obj.getLong("roleId"),
                    matchNumber = obj.getInt("matchNumber"),
                    gameName = obj.optString("gameName", "Mobile Legends"),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    matchResult = obj.optString("matchResult", "MENANG"),
                    heroName = obj.optString("heroName", ""),
                    complexSituation = obj.optString("complexSituation", ""),
                    medal = obj.optString("medal", "GOLD"),
                    deathCount = obj.optString("deathCount", "≥ 2"),
                    notes = obj.optString("notes", "")
                )
            )
        }

        val tacticalEvalItemsList = mutableListOf<TacticalEvalItem>()
        val evalItemsArr = root.optJSONArray("tacticalEvalItems") ?: JSONArray()
        for (i in 0 until evalItemsArr.length()) {
            val obj = evalItemsArr.getJSONObject(i)
            tacticalEvalItemsList.add(
                TacticalEvalItem(
                    id = obj.optLong("id", 0L),
                    evalId = obj.getLong("evalId"),
                    principleId = obj.getLong("principleId"),
                    isDone = obj.optBoolean("isDone", true),
                    status = obj.optInt("status", if (obj.optBoolean("isDone", true)) 1 else 0)
                )
            )
        }

        // Parsing Playbook Heroes & Role Notes (backward compatible jika kosong)
        val playbooksList = mutableListOf<com.example.tactical.model.HeroPlaybook>()
        val playbooksArr = root.optJSONArray("heroPlaybooks") ?: JSONArray()
        for (i in 0 until playbooksArr.length()) {
            val obj = playbooksArr.getJSONObject(i)
            playbooksList.add(
                com.example.tactical.model.HeroPlaybook(
                    heroId = obj.getString("heroId"),
                    heroName = obj.optString("heroName", ""),
                    roleLane = obj.optString("roleLane", "EXP"),
                    avatarUrl = obj.optString("avatarUrl", ""),
                    tags = obj.optString("tags", ""),
                    strongAgainst = obj.optString("strongAgainst", ""),
                    strongAgainstNotes = obj.optString("strongAgainstNotes", ""),
                    weakAgainst = obj.optString("weakAgainst", ""),
                    weakAgainstNotes = obj.optString("weakAgainstNotes", ""),
                    dos = obj.optString("dos", ""),
                    donts = obj.optString("donts", ""),
                    combos = obj.optString("combos", ""),
                    coreItems = obj.optString("coreItems", ""),
                    durability = obj.optInt("durability", 5),
                    offense = obj.optInt("offense", 5),
                    crowdControl = obj.optInt("crowdControl", 5),
                    isPinned = obj.optBoolean("isPinned", false),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val laneNotesList = mutableListOf<com.example.tactical.model.RoleLaneNote>()
        val laneNotesArr = root.optJSONArray("roleLaneNotes") ?: JSONArray()
        for (i in 0 until laneNotesArr.length()) {
            val obj = laneNotesArr.getJSONObject(i)
            laneNotesList.add(
                com.example.tactical.model.RoleLaneNote(
                    roleLane = obj.getString("roleLane"),
                    title = obj.optString("title", ""),
                    generalNotes = obj.optString("generalNotes", ""),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val situationsList = mutableListOf<com.example.tactical.model.TacticalSituation>()
        val situationsArr = root.optJSONArray("tacticalSituations") ?: JSONArray()
        for (i in 0 until situationsArr.length()) {
            val obj = situationsArr.getJSONObject(i)
            situationsList.add(
                com.example.tactical.model.TacticalSituation(
                    id = obj.optLong("id", 0L),
                    title = obj.getString("title"),
                    sortOrder = obj.optInt("sortOrder", 0),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        return ImportData(
            gameGroups = gamesList,
            ruleItems = rulesList,
            matchLogs = matchesList,
            statuses = statusesList,
            settings = settingsBackup,
            tacticalRoles = tacticalRolesList,
            tacticalPrinciples = tacticalPrinciplesList,
            tacticalMatchEvals = tacticalMatchEvalsList,
            tacticalEvalItems = tacticalEvalItemsList,
            heroPlaybooks = playbooksList,
            roleLaneNotes = laneNotesList,
            tacticalSituations = situationsList
        )
    }
}
