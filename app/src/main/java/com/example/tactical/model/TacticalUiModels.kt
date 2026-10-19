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

data class TacticalCorrelationStat(
    val perfectMatchesCount: Int, // 0 blunder
    val perfectWinsCount: Int,
    val perfectWinRate: Float,
    val perfectMvpGoldCount: Int,
    val perfectMvpGoldRate: Float,

    val flawedMatchesCount: Int, // >= 1 blunder
    val flawedWinsCount: Int,
    val flawedWinRate: Float,
    val flawedMvpGoldCount: Int,
    val flawedMvpGoldRate: Float,

    val totalMvpCount: Int,
    val totalGoldCount: Int,
    val totalSilverCount: Int,
    val totalBronzeCount: Int,

    // Distribusi KDA: ≥ 2, 2, ≤ 1
    val kdaGte2Count: Int,
    val kda2Count: Int,
    val kdaLte1Count: Int,

    // Korelasi KDA Bagus (≥ 2) vs KDA Rendah (≤ 1)
    val highKdaMatchesCount: Int,
    val highKdaWinRate: Float,
    val lowKdaMatchesCount: Int,
    val lowKdaWinRate: Float
)

