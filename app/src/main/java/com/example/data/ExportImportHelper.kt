package com.example.data

import com.example.data.model.GameGroup
import com.example.data.model.MatchLog
import com.example.data.model.MatchRuleStatus
import com.example.data.model.RuleItem
import org.json.JSONArray
import org.json.JSONObject

object ExportImportHelper {

    fun exportToJson(
        gameGroups: List<GameGroup>,
        ruleItems: List<RuleItem>,
        matchLogs: List<MatchLog>,
        statuses: List<MatchRuleStatus>
    ): String {
        val root = JSONObject()
        root.put("version", 1)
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

        return root.toString(2)
    }

    data class ImportData(
        val gameGroups: List<GameGroup>,
        val ruleItems: List<RuleItem>,
        val matchLogs: List<MatchLog>,
        val statuses: List<MatchRuleStatus>
    )

    fun parseFromJson(jsonString: String): ImportData {
        val root = JSONObject(jsonString)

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
                    notes = if (obj.has("notes") && !obj.isNull("notes")) obj.getString("notes") else null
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

        return ImportData(
            gameGroups = gamesList,
            ruleItems = rulesList,
            matchLogs = matchesList,
            statuses = statusesList
        )
    }
}
