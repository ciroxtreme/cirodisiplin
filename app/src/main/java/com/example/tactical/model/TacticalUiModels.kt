package com.example.tactical.model

data class TacticalEvalDetail(
    val eval: TacticalMatchEval,
    val roleName: String,
    val items: List<TacticalEvalItemWithPrinciple>
)

data class TacticalEvalItemWithPrinciple(
    val item: TacticalEvalItem,
    val principleText: String
)

data class PrincipleFailureStat(
    val principleId: Long,
    val principleText: String,
    val roleName: String,
    val failCount: Int,
    val passCount: Int,
    val totalTested: Int,
    val failRatePercentage: Float
)

data class RoleTacticalSummary(
    val roleId: Long,
    val roleName: String,
    val totalMatches: Int,
    val totalChecks: Int,
    val totalFails: Int,
    val totalPasses: Int,
    val adherencePercentage: Float
)
