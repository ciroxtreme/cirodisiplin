package com.example.data.model

data class RuleStatusDetail(
    val ruleItem: RuleItem,
    val isDone: Boolean
)

data class MatchDetail(
    val matchLog: MatchLog,
    val gameGroup: GameGroup?,
    val ruleStatuses: List<RuleStatusDetail>
) {
    val totalRules: Int get() = ruleStatuses.size
    val doneCount: Int get() = ruleStatuses.count { it.isDone }
    val skippedCount: Int get() = ruleStatuses.count { !it.isDone }
    val compliancePercentage: Int
        get() = if (totalRules > 0) ((doneCount.toFloat() / totalRules) * 100).toInt() else 0
}
