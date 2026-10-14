package com.example

import com.example.data.ExportImportHelper
import com.example.data.model.GameGroup
import com.example.data.model.MatchDetail
import com.example.data.model.MatchLog
import com.example.data.model.MatchRuleStatus
import com.example.data.model.RuleItem
import com.example.data.model.RuleStatusDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleUnitTest {

    @Test
    fun testExportImportJsonRoundtrip() {
        val games = listOf(
            GameGroup(id = 1L, name = "Mobile Legends", iconName = "sports_esports", colorHex = "#D96B43")
        )
        val rules = listOf(
            RuleItem(id = 10L, gameGroupId = 1L, title = "Istirahat 10 Menit", iconName = "timer", colorHex = "#709775")
        )
        val matches = listOf(
            MatchLog(id = 100L, matchNumber = 1, gameGroupId = 1L, timestamp = 1700000000L, matchResult = "WIN", notes = "Nice win")
        )
        val statuses = listOf(
            MatchRuleStatus(id = 1000L, matchLogId = 100L, ruleItemId = 10L, isDone = true)
        )

        val json = ExportImportHelper.exportToJson(games, rules, matches, statuses)
        assertTrue(json.contains("Mobile Legends"))
        assertTrue(json.contains("Istirahat 10 Menit"))

        val parsed = ExportImportHelper.parseFromJson(json)
        assertEquals(1, parsed.gameGroups.size)
        assertEquals("Mobile Legends", parsed.gameGroups[0].name)
        assertEquals(1, parsed.ruleItems.size)
        assertEquals("Istirahat 10 Menit", parsed.ruleItems[0].title)
        assertEquals(1, parsed.matchLogs.size)
        assertEquals("WIN", parsed.matchLogs[0].matchResult)
        assertEquals(1, parsed.statuses.size)
        assertTrue(parsed.statuses[0].isDone)
    }

    @Test
    fun testMatchDetailCompliancePercentage() {
        val game = GameGroup(id = 1L, name = "MLBB")
        val matchLog = MatchLog(id = 1L, matchNumber = 1, gameGroupId = 1L)
        val r1 = RuleItem(id = 1, gameGroupId = 1, title = "Rule 1")
        val r2 = RuleItem(id = 2, gameGroupId = 1, title = "Rule 2")
        val r3 = RuleItem(id = 3, gameGroupId = 1, title = "Rule 3")
        val r4 = RuleItem(id = 4, gameGroupId = 1, title = "Rule 4")

        val detail = MatchDetail(
            matchLog = matchLog,
            gameGroup = game,
            ruleStatuses = listOf(
                RuleStatusDetail(r1, isDone = true),
                RuleStatusDetail(r2, isDone = true),
                RuleStatusDetail(r3, isDone = true),
                RuleStatusDetail(r4, isDone = false)
            )
        )

        assertEquals(4, detail.totalRules)
        assertEquals(3, detail.doneCount)
        assertEquals(1, detail.skippedCount)
        assertEquals(75, detail.compliancePercentage)
    }

    @Test
    fun testMatchFilterModeValues() {
        assertEquals("Hari Ini", com.example.ui.viewmodel.MatchFilterMode.TODAY.label)
        assertEquals("Semua", com.example.ui.viewmodel.MatchFilterMode.ALL.label)
    }
}
