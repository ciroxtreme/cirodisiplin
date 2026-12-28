package com.example.data.model

enum class TimeRange(val displayName: String, val days: Int?) {
    LAST_7_DAYS("7 Hari", 7),
    LAST_30_DAYS("30 Hari", 30),
    ALL_TIME("Semua Waktu", null)
}

enum class ComparisonPeriod(
    val title: String,
    val shortLabel: String,
    val currentLabel: String,
    val previousLabel: String
) {
    DAY("Hari Ini vs Kemarin", "Hari", "Hari Ini", "Kemarin"),
    WEEK("Minggu Ini vs Lalu", "Minggu", "Minggu Ini", "Minggu Lalu"),
    MONTH("Bulan Ini vs Lalu", "Bulan", "Bulan Ini", "Bulan Lalu"),
    YEAR("Tahun Ini vs Lalu", "Tahun", "Tahun Ini", "Tahun Lalu")
}

enum class TrendDirection {
    UP,      // Meningkat
    DOWN,    // Menurun
    NEUTRAL  // Tetap / Stabil
}

data class PeriodMetric(
    val matchCount: Int,
    val totalRulesChecked: Int,
    val totalDoneRules: Int,
    val compliancePercentage: Int
)

data class TrendComparison(
    val period: ComparisonPeriod,
    val current: PeriodMetric,
    val previous: PeriodMetric,
    val complianceDiff: Int, // e.g. +12 or -5
    val matchDiff: Int,      // e.g. +2 or -1
    val trend: TrendDirection
)

data class RuleStat(
    val ruleItem: RuleItem,
    val gameGroupName: String,
    val doneCount: Int,
    val skipCount: Int,
    val totalCount: Int,
    val compliancePercentage: Int
)

data class OutcomeComplianceStat(
    val outcomeName: String,
    val matchCount: Int,
    val totalRules: Int,
    val doneRules: Int,
    val compliancePercentage: Int
)

data class WinLossStats(
    val winCount: Int,
    val winTotalRules: Int,
    val winDoneRules: Int,
    val winCompliancePercentage: Int?,

    val loseCount: Int,
    val loseTotalRules: Int,
    val loseDoneRules: Int,
    val loseCompliancePercentage: Int?,

    val drawCount: Int,
    val unrecordedResultCount: Int
)

data class EmotionStat(
    val emotionLevel: String,
    val label: String,
    val matchCount: Int,
    val compliancePercentage: Int,
    val winCount: Int,
    val loseCount: Int
)

data class RuleGroupStat(
    val label: String,
    val totalRules: Int,
    val doneRules: Int,
    val compliancePercentage: Int
)

data class OverallStats(
    val totalMatches: Int,
    val totalRulesChecked: Int,
    val totalDoneRules: Int,
    val overallCompliancePercentage: Int,
    val ruleStats: List<RuleStat>,
    val mostConsistentRule: RuleStat?,
    val mostSkippedRule: RuleStat?,
    val winLossStats: WinLossStats,
    val comparisons: Map<ComparisonPeriod, TrendComparison> = emptyMap(),
    val outcomeStats: List<OutcomeComplianceStat> = emptyList(),
    val emotionStats: List<EmotionStat> = emptyList(),
    val emotionSequence: List<Int> = emptyList(),
    val emotionDaily: List<Float> = emptyList(),
    val complianceDaily: List<Float> = emptyList(),
    val ruleGroupStats: List<RuleGroupStat> = emptyList()
)
