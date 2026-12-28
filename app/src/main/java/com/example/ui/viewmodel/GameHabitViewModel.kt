package com.example.ui.viewmodel

import com.example.sync.AutoBackupManager

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ExportImportHelper
import com.example.data.GameRepository
import com.example.data.model.ComparisonPeriod
import com.example.data.model.GameGroup
import com.example.data.model.MatchDetail
import com.example.data.model.OutcomeComplianceStat
import com.example.data.model.EmotionStat
import com.example.data.model.OverallStats
import com.example.data.model.PeriodMetric
import com.example.data.model.RankProfile
import com.example.data.model.RankSettings
import com.example.data.model.RankTier
import com.example.data.model.RuleItem
import com.example.data.model.RuleStat
import com.example.data.model.RuleGroupStat
import com.example.data.model.TimeRange
import com.example.data.model.TrendComparison
import com.example.data.model.TrendDirection
import com.example.data.model.WinLossStats
import com.example.util.RankCalculator
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    MATCHES("Match"),
    CHECKLIST("Atur Checklist"),
    STATS("Statistik"),
    RANK("Rank"),
    MANAGE("Pengaturan")
}

enum class MatchFilterMode(val label: String) {
    TODAY("Hari Ini"),
    ALL("Semua")
}

enum class AppMode {
    DISIPLIN,
    TAKTIS
}

enum class TacticalTab(val label: String) {
    EVALUASI("Evaluasi"),
    ANALISA("Analisa"),
    INGATAN("Ingatan Singkat"),
    PLAYBOOK("Playbook"),
    SETTINGS("Pengaturan")
}

class GameHabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository
    private val tacticalRepository: com.example.tactical.data.TacticalRepository
    private val prefs = application.getSharedPreferences("game_check_prefs", Context.MODE_PRIVATE)

    // Mode Switch: Disiplin vs Taktis
    private val _appMode = MutableStateFlow(AppMode.DISIPLIN)
    val appMode: StateFlow<AppMode> = _appMode.asStateFlow()

    fun setAppMode(mode: AppMode) {
        _appMode.value = mode
    }

    // Tactical Navigation Tab
    private val _tacticalTab = MutableStateFlow(TacticalTab.EVALUASI)
    val tacticalTab: StateFlow<TacticalTab> = _tacticalTab.asStateFlow()

    fun setTacticalTab(tab: TacticalTab) {
        _tacticalTab.value = tab
    }

    // Tactical Data Flows
    val tacticalRoles = com.example.data.AppDatabase.getInstance(application).tacticalDao().getActiveRolesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tacticalPrinciples = com.example.data.AppDatabase.getInstance(application).tacticalDao().getAllActivePrinciplesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _tacticalRepo: com.example.tactical.data.TacticalRepository by lazy {
        com.example.tactical.data.TacticalRepository(com.example.data.AppDatabase.getInstance(application).tacticalDao())
    }

    val tacticalEvalsDetail = _tacticalRepo.getEvalDetailsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tacticalFailureStats = _tacticalRepo.getPrincipleFailureStatsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tacticalCorrelationStat: StateFlow<com.example.tactical.model.TacticalCorrelationStat> = _tacticalRepo.getCorrelationStatFlow()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            com.example.tactical.model.TacticalCorrelationStat(
                perfectMatchesCount = 0,
                perfectWinsCount = 0,
                perfectWinRate = 0f,
                perfectSupremeMvpCount = 0,
                perfectMvpCount = 0,
                perfectSupremeCount = 0,
                perfectGoldCount = 0,
                perfectSilverCount = 0,
                perfectBronzeCount = 0,
                perfectKdaGte2Count = 0,
                perfectKda2Count = 0,
                perfectKdaLte1Count = 0,
                flawedMatchesCount = 0,
                flawedWinsCount = 0,
                flawedWinRate = 0f,
                flawedSupremeMvpCount = 0,
                flawedMvpCount = 0,
                flawedSupremeCount = 0,
                flawedGoldCount = 0,
                flawedSilverCount = 0,
                flawedBronzeCount = 0,
                flawedKdaGte2Count = 0,
                flawedKda2Count = 0,
                flawedKdaLte1Count = 0
            )
        )

    // --- PLAYBOOK STATE FLOWS ---
    val allHeroPlaybooks: StateFlow<List<com.example.tactical.model.HeroPlaybook>> =
        _tacticalRepo.getAllHeroPlaybooksFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRoleLaneNotes: StateFlow<List<com.example.tactical.model.RoleLaneNote>> =
        _tacticalRepo.getAllRoleLaneNotesFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTacticalSituations: StateFlow<List<com.example.tactical.model.TacticalSituation>> =
        _tacticalRepo.getAllSituationsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTacticalSituation(title: String) {
        viewModelScope.launch {
            _tacticalRepo.addSituation(title)
        }
    }

    fun updateTacticalSituation(situation: com.example.tactical.model.TacticalSituation) {
        viewModelScope.launch {
            _tacticalRepo.updateSituation(situation)
        }
    }

    fun deleteTacticalSituation(id: Long) {
        viewModelScope.launch {
            _tacticalRepo.deleteSituation(id)
        }
    }

    fun updateHeroPlaybook(hero: com.example.tactical.model.HeroPlaybook) {
        viewModelScope.launch {
            _tacticalRepo.updateHeroPlaybook(hero)
        }
    }

    fun saveRoleLaneNote(lane: String, title: String, generalNotes: String) {
        viewModelScope.launch {
            _tacticalRepo.saveRoleLaneNote(lane, title, generalNotes)
        }
    }

    // Selected Role Filter for Tactical Evaluation
    private val _selectedTacticalRoleId = MutableStateFlow<Long?>(null)
    val selectedTacticalRoleId: StateFlow<Long?> = _selectedTacticalRoleId.asStateFlow()

    fun setSelectedTacticalRole(roleId: Long?) {
        _selectedTacticalRoleId.value = roleId
    }

    fun addTacticalRole(name: String, colorHex: String = "#FFB300") {
        viewModelScope.launch {
            _tacticalRepo.addRole(name, colorHex)
            showToast("Role '$name' berhasil ditambahkan!")
        }
    }

    fun updateTacticalRole(role: com.example.tactical.model.TacticalRole) {
        viewModelScope.launch {
            _tacticalRepo.updateRole(role)
            showToast("Role diperbarui!")
        }
    }

    fun deleteTacticalRole(roleId: Long) {
        viewModelScope.launch {
            _tacticalRepo.deleteRole(roleId)
            showToast("Role dihapus!")
        }
    }

    fun addTacticalPrinciple(roleId: Long, text: String, description: String? = null) {
        viewModelScope.launch {
            _tacticalRepo.addPrinciple(roleId, text, description)
            showToast("Ingatan singkat ditambahkan!")
        }
    }

    fun updateTacticalPrinciple(principle: com.example.tactical.model.TacticalPrinciple) {
        viewModelScope.launch {
            _tacticalRepo.updatePrinciple(principle)
            showToast("Ingatan singkat diperbarui!")
        }
    }

    fun deleteTacticalPrinciple(principleId: Long) {
        viewModelScope.launch {
            _tacticalRepo.deletePrinciple(principleId)
            showToast("Ingatan singkat dihapus!")
        }
    }

    fun logTacticalEvaluation(
        roleId: Long,
        gameName: String,
        evalMap: Map<Long, Int>,
        matchResult: String = "MENANG",
        medal: String = "GOLD",
        deathCount: String = "≥ 2",
        notes: String = "",
        heroName: String = "",
        complexSituation: String = ""
    ) {
        viewModelScope.launch {
            _tacticalRepo.logMatchEvaluation(
                roleId = roleId,
                gameName = gameName,
                evalMap = evalMap,
                matchResult = matchResult,
                medal = medal,
                deathCount = deathCount,
                notes = notes,
                heroName = heroName,
                complexSituation = complexSituation
            )
            showToast("✅ Evaluasi Match disimpan!")
            val tTitle = if (heroName.isNotBlank()) "Evaluasi Taktikal: $heroName ($gameName)" else "Evaluasi Taktikal ($gameName)"
            triggerCloudBackup(title = tTitle, action = "match")
        }
    }

    fun updateTacticalEvaluation(
        evalId: Long,
        roleId: Long,
        gameName: String,
        evalMap: Map<Long, Int>,
        matchResult: String,
        medal: String,
        deathCount: String,
        notes: String,
        heroName: String = "",
        complexSituation: String = ""
    ) {
        viewModelScope.launch {
            _tacticalRepo.updateMatchEvaluation(
                evalId = evalId,
                roleId = roleId,
                gameName = gameName,
                evalMap = evalMap,
                matchResult = matchResult,
                medal = medal,
                deathCount = deathCount,
                notes = notes,
                heroName = heroName,
                complexSituation = complexSituation
            )
            showToast("✅ Evaluasi diperbarui!")
            val tTitle = if (heroName.isNotBlank()) "Update Evaluasi: $heroName" else "Update Evaluasi Taktikal"
            triggerCloudBackup(title = tTitle, action = "match")
        }
    }

    fun deleteTacticalMatchEval(evalId: Long) {
        viewModelScope.launch {
            _tacticalRepo.deleteMatchEval(evalId)
            showToast("Evaluasi Match dihapus!")
            triggerCloudBackup(title = "Hapus Evaluasi #$evalId", action = "delete")
        }
    }

    init {
        val db = AppDatabase.getInstance(application)
        repository = GameRepository(db)
        tacticalRepository = _tacticalRepo
        val hasInitialized = prefs.getBoolean("has_initialized_seed", false)
        if (!hasInitialized) {
            viewModelScope.launch {
                try {
                    repository.seedPresetDataIfEmpty()
                    tacticalRepository.seedDefaultsIfEmpty()
            tacticalRepository.seedHeroPlaybooksIfEmpty(application)
                    prefs.edit().putBoolean("has_initialized_seed", true).apply()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            viewModelScope.launch {
                tacticalRepository.seedDefaultsIfEmpty()
            tacticalRepository.seedHeroPlaybooksIfEmpty(application)
            }
        }
    }

    // App Navigation Tab
    private val _currentTab = MutableStateFlow(AppTab.MATCHES)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    fun setCurrentTab(tab: AppTab) {
        _currentTab.value = tab
    }

    // Dark Mode Toggle
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        prefs.edit().putBoolean("dark_mode", next).apply()
    }

    // Filters
    private val _selectedGameFilterId = MutableStateFlow<Long?>(null) // null = Semua Game
    val selectedGameFilterId: StateFlow<Long?> = _selectedGameFilterId.asStateFlow()

    fun setSelectedGameFilter(gameId: Long?) {
        _selectedGameFilterId.value = gameId
    }

    private val _timeRangeFilter = MutableStateFlow(TimeRange.ALL_TIME)
    val timeRangeFilter: StateFlow<TimeRange> = _timeRangeFilter.asStateFlow()

    fun setTimeRangeFilter(range: TimeRange) {
        _timeRangeFilter.value = range
    }

    // Match Filter Mode (Hari Ini vs Semua / Scroll)
    private val _matchFilterMode = MutableStateFlow(
        try {
            val saved = prefs.getString("match_filter_mode", MatchFilterMode.TODAY.name)
            MatchFilterMode.valueOf(saved ?: MatchFilterMode.TODAY.name)
        } catch (_: Exception) {
            MatchFilterMode.TODAY
        }
    )
    val matchFilterMode: StateFlow<MatchFilterMode> = _matchFilterMode.asStateFlow()

    fun setMatchFilterMode(mode: MatchFilterMode) {
        _matchFilterMode.value = mode
        prefs.edit().putString("match_filter_mode", mode.name).apply()
    }

    // Database flows
    val gameGroups: StateFlow<List<GameGroup>> = repository.activeGameGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRules: StateFlow<List<RuleItem>> = repository.allActiveRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchDetails: StateFlow<List<MatchDetail>> = repository.matchDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Match Details
    val filteredMatches: StateFlow<List<MatchDetail>> = combine(
        matchDetails,
        _selectedGameFilterId
    ) { matches, selectedGameId ->
        if (selectedGameId == null) {
            matches
        } else {
            matches.filter { it.matchLog.gameGroupId == selectedGameId }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Statistics Flow
    val stats: StateFlow<OverallStats> = combine(
        matchDetails,
        gameGroups,
        allRules,
        _selectedGameFilterId,
        _timeRangeFilter
    ) { matches, games, rules, selectedGameId, timeRange ->
        computeStats(matches, games, rules, selectedGameId, timeRange)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        OverallStats(
            totalMatches = 0,
            totalRulesChecked = 0,
            totalDoneRules = 0,
            overallCompliancePercentage = 0,
            ruleStats = emptyList(),
            mostConsistentRule = null,
            mostSkippedRule = null,
            winLossStats = WinLossStats(0, 0, 0, null, 0, 0, 0, null, 0, 0)
        )
    )

    // Gamified Rank & Achievements Flow
    private fun loadRankSettings(): RankSettings {
        val b100 = prefs.getInt("rank_base_100", 45)
        val b80 = prefs.getInt("rank_base_80", 30)
        val b50 = prefs.getInt("rank_base_50", 10)
        val streak = prefs.getInt("rank_streak_bonus", 3)
        val win = prefs.getInt("rank_win_bonus", 8)
        val lose = prefs.getInt("rank_lose_bonus", 0)
        val draw = prefs.getInt("rank_draw_bonus", 0)
        val customMapStr = prefs.getString("rank_custom_outcome_rp", "") ?: ""
        val customMap = mutableMapOf<String, Int>()
        if (customMapStr.isNotBlank()) {
            customMapStr.split(";;").forEach { entry ->
                val parts = entry.split("==")
                if (parts.size == 2) {
                    val k = parts[0]
                    val v = parts[1].toIntOrNull() ?: 0
                    customMap[k] = v
                }
            }
        }
        return RankSettings(
            base100 = b100,
            base80 = b80,
            base50 = b50,
            streakBonus = streak,
            winBonus = win,
            loseBonus = lose,
            drawBonus = draw,
            outcomeRpBonusMap = customMap
        )
    }

    private val _rankSettings = MutableStateFlow(loadRankSettings())
    val rankSettings: StateFlow<RankSettings> = _rankSettings.asStateFlow()

    fun updateRankSettings(newSettings: RankSettings) {
        val encodedMap = newSettings.outcomeRpBonusMap.entries.joinToString(";;") { "${it.key}==${it.value}" }
        prefs.edit()
            .putInt("rank_base_100", newSettings.base100)
            .putInt("rank_base_80", newSettings.base80)
            .putInt("rank_base_50", newSettings.base50)
            .putInt("rank_streak_bonus", newSettings.streakBonus)
            .putInt("rank_win_bonus", newSettings.winBonus)
            .putInt("rank_lose_bonus", newSettings.loseBonus)
            .putInt("rank_draw_bonus", newSettings.drawBonus)
            .putString("rank_custom_outcome_rp", encodedMap)
            .apply()
        _rankSettings.value = newSettings
        showToast("Variabel RP & Tier berhasil disimpan!")
    }

    val rankProfile: StateFlow<RankProfile> = combine(
        matchDetails,
        _rankSettings
    ) { matches, settings ->
        RankCalculator.computeRankProfile(matches, settings)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        RankCalculator.computeRankProfile(emptyList(), loadRankSettings())
    )

    private fun computeStats(
        allMatches: List<MatchDetail>,
        games: List<GameGroup>,
        rules: List<RuleItem>,
        selectedGameId: Long?,
        timeRange: TimeRange
    ): OverallStats {
        val now = System.currentTimeMillis()
        val cutoff = if (timeRange.days != null) now - (timeRange.days * 86400000L) else 0L

        val filtered = allMatches.filter { match ->
            match.matchLog.timestamp >= cutoff &&
                    (selectedGameId == null || match.matchLog.gameGroupId == selectedGameId)
        }

        val gamesMap = games.associateBy { it.id }
        val relevantRules = if (selectedGameId != null) {
            rules.filter { it.gameGroupId == selectedGameId }
        } else {
            rules
        }

        var totalRulesChecked = 0
        var totalDoneRules = 0

        val ruleDoneMap = mutableMapOf<Long, Int>()
        val ruleSkipMap = mutableMapOf<Long, Int>()

        var winCount = 0
        var winTotalRules = 0
        var winDoneRules = 0

        var loseCount = 0
        var loseTotalRules = 0
        var loseDoneRules = 0

        var drawCount = 0
        var unrecordedCount = 0

        for (match in filtered) {
            val result = match.matchLog.matchResult
            when (result) {
                "WIN" -> winCount++
                "LOSE" -> loseCount++
                "DRAW" -> drawCount++
                else -> unrecordedCount++
            }

            for (status in match.ruleStatuses) {
                totalRulesChecked++
                val ruleId = status.ruleItem.id
                if (status.isDone) {
                    totalDoneRules++
                    ruleDoneMap[ruleId] = (ruleDoneMap[ruleId] ?: 0) + 1
                    if (result == "WIN") winDoneRules++
                    if (result == "LOSE") loseDoneRules++
                } else {
                    ruleSkipMap[ruleId] = (ruleSkipMap[ruleId] ?: 0) + 1
                }

                if (result == "WIN") winTotalRules++
                if (result == "LOSE") loseTotalRules++
            }
        }

        val ruleStats = relevantRules.map { rule ->
            val done = ruleDoneMap[rule.id] ?: 0
            val skip = ruleSkipMap[rule.id] ?: 0
            val total = done + skip
            val pct = if (total > 0) ((done.toFloat() / total) * 100).toInt() else 0
            RuleStat(
                ruleItem = rule,
                gameGroupName = gamesMap[rule.gameGroupId]?.name ?: "Game",
                doneCount = done,
                skipCount = skip,
                totalCount = total,
                compliancePercentage = pct
            )
        }.sortedByDescending { it.compliancePercentage }

        val activeRuleStats = ruleStats.filter { it.totalCount > 0 }
        val mostConsistent = activeRuleStats.maxByOrNull { it.compliancePercentage }
        val mostSkipped = activeRuleStats.filter { it.skipCount > 0 }.maxByOrNull { it.skipCount }

        val overallPct = if (totalRulesChecked > 0) {
            ((totalDoneRules.toFloat() / totalRulesChecked) * 100).toInt()
        } else 0

        val winPct = if (winTotalRules > 0) ((winDoneRules.toFloat() / winTotalRules) * 100).toInt() else null
        val losePct = if (loseTotalRules > 0) ((loseDoneRules.toFloat() / loseTotalRules) * 100).toInt() else null

        val gameMatches = allMatches.filter { match ->
            selectedGameId == null || match.matchLog.gameGroupId == selectedGameId
        }
        val comparisons = computeAllComparisons(gameMatches)

        val outcomeMap = mutableMapOf<String, Pair<Int, Pair<Int, Int>>>()
        for (match in filtered) {
            val outcomeName = match.matchLog.matchResult ?: "Tanpa Hasil"
            val totalR = match.ruleStatuses.size
            val doneR = match.ruleStatuses.count { it.isDone }
            val existing = outcomeMap[outcomeName] ?: Pair(0, Pair(0, 0))
            outcomeMap[outcomeName] = Pair(
                existing.first + 1,
                Pair(existing.second.first + doneR, existing.second.second + totalR)
            )
        }

        val outcomeStats = outcomeMap.map { (name, data) ->
            val matchCount = data.first
            val doneR = data.second.first
            val totalR = data.second.second
            val pct = if (totalR > 0) ((doneR.toFloat() / totalR) * 100).toInt() else 0
            OutcomeComplianceStat(
                outcomeName = name,
                matchCount = matchCount,
                totalRules = totalR,
                doneRules = doneR,
                compliancePercentage = pct
            )
        }.sortedByDescending { it.matchCount }

        return OverallStats(
            totalMatches = filtered.size,
            totalRulesChecked = totalRulesChecked,
            totalDoneRules = totalDoneRules,
            overallCompliancePercentage = overallPct,
            ruleStats = ruleStats,
            mostConsistentRule = mostConsistent,
            mostSkippedRule = mostSkipped,
            winLossStats = WinLossStats(
                winCount = winCount,
                winTotalRules = winTotalRules,
                winDoneRules = winDoneRules,
                winCompliancePercentage = winPct,
                loseCount = loseCount,
                loseTotalRules = loseTotalRules,
                loseDoneRules = loseDoneRules,
                loseCompliancePercentage = losePct,
                drawCount = drawCount,
                unrecordedResultCount = unrecordedCount
            ),
            comparisons = comparisons,
            ruleGroupStats = listOf("In Game", "Out Game").map { label ->
                val statuses = filtered.flatMap { it.ruleStatuses }.filter { it.ruleItem.groupName == label }
                val done = statuses.count { it.isDone }
                RuleGroupStat(label, statuses.size, done,
                    if (statuses.isNotEmpty()) ((done.toFloat() / statuses.size) * 100).toInt() else 0)
            },
            outcomeStats = outcomeStats,
            emotionStats = listOf(
                "TANPA_RASA" to "Tanpa Rasa",
                "MEDIUM" to "Medium",
                "HYPER" to "Hyper"
            ).map { (level, label) ->
                val ms = filtered.filter { it.matchLog.emotionLevel == level }
                val totalR = ms.sumOf { it.ruleStatuses.size }
                val doneR = ms.sumOf { m -> m.ruleStatuses.count { it.isDone } }
                EmotionStat(
                    emotionLevel = level,
                    label = label,
                    matchCount = ms.size,
                    compliancePercentage = if (totalR > 0) ((doneR.toFloat() / totalR) * 100).toInt() else 0,
                    winCount = ms.count { it.matchLog.matchResult == "WIN" },
                    loseCount = ms.count { it.matchLog.matchResult == "LOSE" }
                )
            },
            emotionSequence = filtered.sortedBy { it.matchLog.timestamp }.mapNotNull {
                when (it.matchLog.emotionLevel) {
                    "TANPA_RASA" -> 0
                    "MEDIUM" -> 1
                    "HYPER" -> 2
                    else -> null
                }
            },
            emotionDaily = filtered.sortedBy { it.matchLog.timestamp }
                .groupBy { it.matchLog.timestamp / 86400000L }.values.mapNotNull { day ->
                    val vals = day.mapNotNull { when(it.matchLog.emotionLevel){"TANPA_RASA"->0f;"MEDIUM"->0.5f;"HYPER"->1f;else->null} }
                    if (vals.isEmpty()) null else vals.average().toFloat()
                },
            complianceDaily = filtered.sortedBy { it.matchLog.timestamp }
                .groupBy { it.matchLog.timestamp / 86400000L }.values.map { day ->
                    val total = day.sumOf { it.ruleStatuses.size }
                    val done = day.sumOf { m -> m.ruleStatuses.count { it.isDone } }
                    if (total > 0) done.toFloat() / total else 0f
                }
        )
    }

    private fun computePeriodMetric(matches: List<MatchDetail>, start: Long, end: Long): PeriodMetric {
        val inRange = matches.filter { it.matchLog.timestamp in start until end }
        var rulesTotal = 0
        var rulesDone = 0
        for (m in inRange) {
            for (r in m.ruleStatuses) {
                rulesTotal++
                if (r.isDone) rulesDone++
            }
        }
        val pct = if (rulesTotal > 0) ((rulesDone.toFloat() / rulesTotal) * 100).toInt() else 0
        return PeriodMetric(
            matchCount = inRange.size,
            totalRulesChecked = rulesTotal,
            totalDoneRules = rulesDone,
            compliancePercentage = pct
        )
    }

    private fun computeAllComparisons(matches: List<MatchDetail>): Map<ComparisonPeriod, TrendComparison> {
        // 1. Day: Hari Ini vs Kemarin
        val calDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfToday = calDay.timeInMillis
        val endOfToday = startOfToday + 86400000L
        calDay.add(Calendar.DAY_OF_YEAR, -1)
        val startOfYesterday = calDay.timeInMillis
        val endOfYesterday = startOfToday

        val currentDayMetric = computePeriodMetric(matches, startOfToday, endOfToday)
        val previousDayMetric = computePeriodMetric(matches, startOfYesterday, endOfYesterday)

        // 2. Week: Minggu Ini vs Minggu Lalu
        val calWeek = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        val startOfThisWeek = calWeek.timeInMillis
        val endOfThisWeek = startOfThisWeek + (7 * 86400000L)
        calWeek.add(Calendar.WEEK_OF_YEAR, -1)
        val startOfLastWeek = calWeek.timeInMillis
        val endOfLastWeek = startOfThisWeek

        val currentWeekMetric = computePeriodMetric(matches, startOfThisWeek, endOfThisWeek)
        val previousWeekMetric = computePeriodMetric(matches, startOfLastWeek, endOfLastWeek)

        // 3. Month: Bulan Ini vs Bulan Lalu
        val calMonth = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val startOfThisMonth = calMonth.timeInMillis
        calMonth.add(Calendar.MONTH, 1)
        val endOfThisMonth = calMonth.timeInMillis
        calMonth.add(Calendar.MONTH, -2)
        val startOfLastMonth = calMonth.timeInMillis
        val endOfLastMonth = startOfThisMonth

        val currentMonthMetric = computePeriodMetric(matches, startOfThisMonth, endOfThisMonth)
        val previousMonthMetric = computePeriodMetric(matches, startOfLastMonth, endOfLastMonth)

        // 4. Year: Tahun Ini vs Tahun Lalu
        val calYear = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.DAY_OF_YEAR, 1)
        }
        val startOfThisYear = calYear.timeInMillis
        calYear.add(Calendar.YEAR, 1)
        val endOfThisYear = calYear.timeInMillis
        calYear.add(Calendar.YEAR, -2)
        val startOfLastYear = calYear.timeInMillis
        val endOfLastYear = startOfThisYear

        val currentYearMetric = computePeriodMetric(matches, startOfThisYear, endOfThisYear)
        val previousYearMetric = computePeriodMetric(matches, startOfLastYear, endOfLastYear)

        fun createComparison(
            period: ComparisonPeriod,
            cur: PeriodMetric,
            prev: PeriodMetric
        ): TrendComparison {
            val compDiff = if (prev.matchCount > 0) cur.compliancePercentage - prev.compliancePercentage else cur.compliancePercentage
            val matchDiff = cur.matchCount - prev.matchCount
            val trend = when {
                cur.matchCount == 0 && prev.matchCount == 0 -> TrendDirection.NEUTRAL
                prev.matchCount == 0 && cur.matchCount > 0 -> TrendDirection.UP
                compDiff > 0 -> TrendDirection.UP
                compDiff < 0 -> TrendDirection.DOWN
                else -> TrendDirection.NEUTRAL
            }
            return TrendComparison(
                period = period,
                current = cur,
                previous = prev,
                complianceDiff = if (prev.matchCount > 0) compDiff else 0,
                matchDiff = matchDiff,
                trend = trend
            )
        }

        return mapOf(
            ComparisonPeriod.DAY to createComparison(ComparisonPeriod.DAY, currentDayMetric, previousDayMetric),
            ComparisonPeriod.WEEK to createComparison(ComparisonPeriod.WEEK, currentWeekMetric, previousWeekMetric),
            ComparisonPeriod.MONTH to createComparison(ComparisonPeriod.MONTH, currentMonthMetric, previousMonthMetric),
            ComparisonPeriod.YEAR to createComparison(ComparisonPeriod.YEAR, currentYearMetric, previousYearMetric)
        )
    }

    // --- CUSTOM MATCH OUTCOMES STATE ---
    private fun loadCustomMatchOutcomes(): List<String> {
        val raw = prefs.getString("custom_match_outcomes_list", null)
        return if (raw != null) {
            raw.split(";;;").filter { it.isNotBlank() }
        } else {
            listOf("⭐ MVP", "🛡️ Lose MVP", "🏳️ Surrender", "🔥 Comeback")
        }
    }

    private val _customMatchOutcomes = MutableStateFlow(loadCustomMatchOutcomes())
    val customMatchOutcomes: StateFlow<List<String>> = _customMatchOutcomes.asStateFlow()

    fun addCustomMatchOutcome(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val current = _customMatchOutcomes.value.toMutableList()
        if (!current.contains(trimmed)) {
            current.add(trimmed)
            _customMatchOutcomes.value = current
            prefs.edit().putString("custom_match_outcomes_list", current.joinToString(";;;")).apply()
            showToast("Hasil kustom \"$trimmed\" ditambahkan")
        }
    }

    fun updateCustomMatchOutcome(oldName: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val current = _customMatchOutcomes.value.toMutableList()
        val index = current.indexOf(oldName)
        if (index != -1) {
            current[index] = trimmed
            _customMatchOutcomes.value = current
            prefs.edit().putString("custom_match_outcomes_list", current.joinToString(";;;")).apply()
            showToast("Hasil kustom diperbarui")
        }
    }

    fun deleteCustomMatchOutcome(name: String) {
        val current = _customMatchOutcomes.value.toMutableList()
        if (current.remove(name)) {
            _customMatchOutcomes.value = current
            prefs.edit().putString("custom_match_outcomes_list", current.joinToString(";;;")).apply()
            showToast("Hasil kustom \"$name\" dihapus")
        }
    }

    // --- QUICK MATCH LOGGING & EDITING STATE ---
    private val _isLoggingOpen = MutableStateFlow(false)
    val isLoggingOpen: StateFlow<Boolean> = _isLoggingOpen.asStateFlow()

    private val _editingMatchDetail = MutableStateFlow<MatchDetail?>(null)
    val editingMatchDetail: StateFlow<MatchDetail?> = _editingMatchDetail.asStateFlow()

    private val _loggingGameId = MutableStateFlow<Long?>(null)
    val loggingGameId: StateFlow<Long?> = _loggingGameId.asStateFlow()

    private val _loggingRuleSelections = MutableStateFlow<Map<Long, Boolean>>(emptyMap())
    val loggingRuleSelections: StateFlow<Map<Long, Boolean>> = _loggingRuleSelections.asStateFlow()

    private val _loggingResult = MutableStateFlow<String?>(null) // null, "WIN", "LOSE", "DRAW", or custom
    val loggingResult: StateFlow<String?> = _loggingResult.asStateFlow()

    private val _loggingTimestamp = MutableStateFlow(System.currentTimeMillis())
    val loggingTimestamp: StateFlow<Long> = _loggingTimestamp.asStateFlow()

    private val _loggingNotes = MutableStateFlow("")
    val loggingNotes: StateFlow<String> = _loggingNotes.asStateFlow()

    private val _loggingEmotion = MutableStateFlow<String?>(null) // "TANPA_RASA", "MEDIUM", "HYPER"
    val loggingEmotion: StateFlow<String?> = _loggingEmotion.asStateFlow()

    private val _loggingMode = MutableStateFlow("BIASA") // "BIASA", "KONSTAN"
    val loggingMode: StateFlow<String> = _loggingMode.asStateFlow()
    private val _loggingConstantCount = MutableStateFlow("")
    val loggingConstantCount: StateFlow<String> = _loggingConstantCount.asStateFlow()

    fun openLogMatchDialog() {
        _editingMatchDetail.value = null
        val lastUsed = prefs.getLong("last_used_game_id", -1L)
        val availableGames = gameGroups.value
        val defaultGameId = if (lastUsed > 0 && availableGames.any { it.id == lastUsed }) {
            lastUsed
        } else {
            availableGames.firstOrNull()?.id
        }

        _loggingGameId.value = defaultGameId
        _loggingTimestamp.value = System.currentTimeMillis()
        _loggingResult.value = null
        _loggingNotes.value = ""
        _loggingEmotion.value = null
        _loggingMode.value = "BIASA"
        _loggingConstantCount.value = ""

        initRuleSelectionsForGame(defaultGameId)
        _isLoggingOpen.value = true
    }

    fun openEditMatch(matchDetail: MatchDetail) {
        _editingMatchDetail.value = matchDetail
        _loggingGameId.value = matchDetail.matchLog.gameGroupId
        _loggingTimestamp.value = matchDetail.matchLog.timestamp
        _loggingResult.value = matchDetail.matchLog.matchResult
        _loggingNotes.value = matchDetail.matchLog.notes ?: ""
        _loggingEmotion.value = matchDetail.matchLog.emotionLevel
        _loggingMode.value = matchDetail.matchLog.matchMode ?: "BIASA"
        _loggingConstantCount.value = matchDetail.matchLog.constantCount?.toString() ?: ""

        val map = matchDetail.ruleStatuses.associate { it.ruleItem.id to it.isDone }.toMutableMap()
        // Also ensure any newly added rules for this game are present (defaulting to false if unrecorded)
        val gameRules = allRules.value.filter { it.gameGroupId == matchDetail.matchLog.gameGroupId }
        for (r in gameRules) {
            if (!map.containsKey(r.id)) {
                map[r.id] = false
            }
        }
        _loggingRuleSelections.value = map
        _isLoggingOpen.value = true
    }

    fun closeLogMatchDialog() {
        _editingMatchDetail.value = null
        _isLoggingOpen.value = false
    }

    fun selectLoggingGame(gameId: Long) {
        _loggingGameId.value = gameId
        initRuleSelectionsForGame(gameId)
    }

    private fun initRuleSelectionsForGame(gameId: Long?) {
        if (gameId == null) {
            _loggingRuleSelections.value = emptyMap()
            return
        }
        val rules = allRules.value.filter { it.gameGroupId == gameId }
        val map = rules.associate { it.id to it.isDefaultDone }.toMutableMap()
        _loggingRuleSelections.value = map
    }

    fun toggleRuleDefaultDone(ruleId: Long, isDefaultDone: Boolean) {
        viewModelScope.launch {
            repository.toggleRuleDefaultDone(ruleId, isDefaultDone)
        }
    }

    fun toggleRuleSelection(ruleId: Long) {
        val current = _loggingRuleSelections.value.toMutableMap()
        val currentVal = current[ruleId] ?: false
        current[ruleId] = !currentVal
        _loggingRuleSelections.value = current
    }

    fun setAllRulesDone() {
        val current = _loggingRuleSelections.value.toMutableMap()
        for (k in current.keys) {
            current[k] = true
        }
        _loggingRuleSelections.value = current
    }

    fun resetAllRulesSelection() {
        val current = _loggingRuleSelections.value.toMutableMap()
        for (k in current.keys) {
            current[k] = false
        }
        _loggingRuleSelections.value = current
    }

    fun setLoggingResult(result: String?) {
        _loggingResult.value = if (_loggingResult.value == result) null else result
    }

    fun setLoggingTimestamp(timestamp: Long) {
        _loggingTimestamp.value = timestamp
    }

    // --- TIER UP FIRE CELEBRATION EVENT ---
    data class TierUpEvent(
        val previousTier: RankTier?,
        val newTier: RankTier
    )

    private val _tierUpEvent = MutableStateFlow<TierUpEvent?>(null)
    val tierUpEvent: StateFlow<TierUpEvent?> = _tierUpEvent.asStateFlow()

    fun dismissTierUpEvent() {
        _tierUpEvent.value = null
    }

    fun setLoggingEmotion(emotion: String?) {
        _loggingEmotion.value = if (_loggingEmotion.value == emotion) null else emotion
    }

    fun setLoggingMode(mode: String) { _loggingMode.value = mode }
    fun setLoggingConstantCount(v: String) { _loggingConstantCount.value = v.filter { it.isDigit() } }

    fun setLoggingNotes(notes: String) {
        _loggingNotes.value = notes
    }

    fun submitMatchLog() {
        val gameId = _loggingGameId.value ?: return
        val timestamp = _loggingTimestamp.value
        val result = _loggingResult.value
        val notes = _loggingNotes.value.trim().ifEmpty { null }
        val emotion = _loggingEmotion.value
        val mode = _loggingMode.value
        val constantCount = if (mode == "KONSTAN") _loggingConstantCount.value.toIntOrNull() else null
        val selections = _loggingRuleSelections.value
        val editTarget = _editingMatchDetail.value

        viewModelScope.launch {
            // Catat tier sebelum input data match baru
            val previousTier = rankProfile.value.currentTier

            if (editTarget != null) {
                repository.updateMatch(
                    matchLogId = editTarget.matchLog.id,
                    gameGroupId = gameId,
                    timestamp = timestamp,
                    matchResult = result,
                    notes = notes,
                    emotionLevel = emotion,
                    matchMode = mode,
                    constantCount = constantCount,
                    ruleSelections = selections
                )
                _editingMatchDetail.value = null
                _isLoggingOpen.value = false
                showToast("Match #${editTarget.matchLog.matchNumber} berhasil diperbarui!")
                triggerCloudBackup(title = "Match #${editTarget.matchLog.matchNumber} diperbarui", action = "match")
            } else {
                repository.logMatch(
                    gameGroupId = gameId,
                    timestamp = timestamp,
                    matchResult = result,
                    notes = notes,
                    emotionLevel = emotion,
                    matchMode = mode,
                    constantCount = constantCount,
                    ruleSelections = selections
                )
                prefs.edit().putLong("last_used_game_id", gameId).apply()
                _isLoggingOpen.value = false
                showToast("Match berhasil dicatat!")
                triggerCloudBackup(title = "Catat Match Baru", action = "match")

                // Hitung tier profil terbaru secara deterministik
                val latestMatches = repository.matchDetails.first()
                val newProfile = RankCalculator.computeRankProfile(latestMatches, _rankSettings.value)
                val newTier = newProfile.currentTier

                // Jika tier naik lebih tinggi (ordinal lebih besar), picu animasi api satu kali
                if (newTier.ordinal > previousTier.ordinal) {
                    _tierUpEvent.value = TierUpEvent(previousTier = previousTier, newTier = newTier)
                }
            }
        }
    }

    fun deleteMatch(matchLogId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(matchLogId)
            showToast("Catatan match dihapus")
            triggerCloudBackup(title = "Hapus Match #$matchLogId", action = "delete")
        }
    }

    // --- GAME MANAGEMENT ---
    fun addGameGroup(name: String, iconName: String, colorHex: String) {
        viewModelScope.launch {
            val id = repository.addGameGroup(name, iconName, colorHex)
            prefs.edit().putLong("last_used_game_id", id).apply()
            showToast("Kelompok game \"$name\" berhasil ditambahkan")
        }
    }

    fun updateGameGroup(gameGroup: GameGroup) {
        viewModelScope.launch {
            repository.updateGameGroup(gameGroup)
            showToast("Kelompok game diperbarui")
        }
    }

    fun deleteGameGroup(gameGroupId: Long) {
        viewModelScope.launch {
            repository.softDeleteGameGroup(gameGroupId)
            if (_selectedGameFilterId.value == gameGroupId) {
                _selectedGameFilterId.value = null
            }
            showToast("Template game dan aturannya berhasil dihapus bersih")
        }
    }

    fun deleteAllPresetTemplates() {
        viewModelScope.launch {
            repository.deleteAllPresetTemplates()
            _selectedGameFilterId.value = null
            showToast("Semua template bawaan berhasil dihapus")
        }
    }

    // --- RULE MANAGEMENT ---
    fun addRuleItem(gameGroupId: Long, title: String, iconName: String, colorHex: String, description: String? = null, groupName: String? = null) {
        viewModelScope.launch {
            repository.addRuleItem(gameGroupId, title, iconName, colorHex, description, groupName)
            showToast("Aturan baru ditambahkan")
        }
    }

    fun updateRuleItem(ruleItem: RuleItem) {
        viewModelScope.launch {
            repository.updateRuleItem(ruleItem)
            showToast("Aturan berhasil diperbarui")
        }
    }

    fun deleteRuleItem(ruleItemId: Long) {
        viewModelScope.launch {
            repository.deleteRuleItem(ruleItemId)
            showToast("Aturan checklist berhasil dihapus bersih")
        }
    }

    // --- BACKUP & RESTORE ---
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun dismissUserMessage() {
        _userMessage.value = null
    }

    private fun showToast(msg: String) {
        _userMessage.value = msg
    }


    fun triggerCloudBackup(title: String = "Data Disiplin", action: String = "save", isManual: Boolean = false) {
        viewModelScope.launch {
            val settings = ExportImportHelper.AppSettingsBackup(
                customOutcomes = _customMatchOutcomes.value,
                rankSettings = _rankSettings.value,
                matchFilterMode = _matchFilterMode.value.name
            )
            val json = repository.exportDataJson(settings)
            AutoBackupManager.triggerAutoBackup(
                context = getApplication(),
                jsonBackup = json,
                itemTitle = title,
                action = action,
                isManual = isManual
            )
        }
    }

    fun exportData(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val settings = ExportImportHelper.AppSettingsBackup(
                customOutcomes = _customMatchOutcomes.value,
                rankSettings = _rankSettings.value,
                matchFilterMode = _matchFilterMode.value.name
            )
            val json = repository.exportDataJson(settings)
            onReady(json)
        }
    }

    fun importData(jsonString: String, overwrite: Boolean = false, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val data = ExportImportHelper.parseFromJson(jsonString)
                val success = repository.importData(data, overwrite)
                if (success) {
                    // Restore settings jika ada di file backup (v2). Jika tidak ada (v1), abaikan tanpa error.
                    data.settings?.let { s ->
                        if (s.customOutcomes.isNotEmpty()) {
                            _customMatchOutcomes.value = s.customOutcomes
                            prefs.edit().putString("custom_match_outcomes_list", s.customOutcomes.joinToString(";;;")).apply()
                        }
                        updateRankSettings(s.rankSettings)
                        try {
                            val mode = MatchFilterMode.valueOf(s.matchFilterMode)
                            _matchFilterMode.value = mode
                            prefs.edit().putString("match_filter_mode", mode.name).apply()
                        } catch (_: Exception) {}
                    }
                    val msg = if (overwrite) "Data & pengaturan berhasil digantikan dari backup!" else "Data backup berhasil digabungkan!"
                    // Pastikan hero baru di assets (seperti Esmeralda) tetap di-seed jika backup lama belum memilikinya
                    tacticalRepository.seedHeroPlaybooksIfEmpty(getApplication())
                    showToast(msg)
                    onResult(true, msg)
                } else {
                    val msg = "Format data backup tidak valid"
                    showToast(msg)
                    onResult(false, msg)
                }
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Gagal memproses file backup"
                showToast("Gagal impor: $msg")
                onResult(false, msg)
            }
        }
    }

    fun reseedDefaults() {
        viewModelScope.launch {
            repository.seedPresetDataIfEmpty()
            showToast("Preset game & aturan berhasil dipulihkan")
        }
    }
}
