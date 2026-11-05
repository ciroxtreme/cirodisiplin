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
    val perfectSupremeMvpCount: Int = 0,
    val perfectMvpCount: Int,
    val perfectSupremeCount: Int = 0,
    val perfectGoldCount: Int,
    val perfectSilverCount: Int,
    val perfectBronzeCount: Int,
    val perfectKdaGte2Count: Int,
    val perfectKda2Count: Int,
    val perfectKdaLte1Count: Int,

    val flawedMatchesCount: Int, // >= 1 blunder
    val flawedWinsCount: Int,
    val flawedWinRate: Float,
    val flawedSupremeMvpCount: Int = 0,
    val flawedMvpCount: Int,
    val flawedSupremeCount: Int = 0,
    val flawedGoldCount: Int,
    val flawedSilverCount: Int,
    val flawedBronzeCount: Int,
    val flawedKdaGte2Count: Int,
    val flawedKda2Count: Int,
    val flawedKdaLte1Count: Int,

    val totalSupremeMvpCount: Int = 0,
    val totalMvpCount: Int = 0,
    val totalSupremeCount: Int = 0,
    val totalGoldCount: Int = 0,
    val totalSilverCount: Int = 0,
    val totalBronzeCount: Int = 0,
    val kdaGte2Count: Int = 0,
    val kda2Count: Int = 0,
    val kdaLte1Count: Int = 0
)

