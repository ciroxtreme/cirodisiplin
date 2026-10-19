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

    val death0xCount: Int,
    val death1xCount: Int,
    val death2xCount: Int,
    val death3xPlusCount: Int,

    // Korelasi Tingkat Kematian Rendah (≤ 1x) vs Tinggi (≥ 2x)
    val lowDeathMatchesCount: Int, // 0x atau 1x mati
    val lowDeathWinRate: Float,
    val highDeathMatchesCount: Int, // 2x atau >3x mati
    val highDeathWinRate: Float
)

