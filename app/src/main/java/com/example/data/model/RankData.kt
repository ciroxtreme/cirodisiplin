package com.example.data.model

enum class RankTier(
    val title: String,
    val subtitle: String,
    val minPoints: Int,
    val maxPoints: Int,
    val colorHex: String,
    val penaltyDeduction: Int,
    val iconName: String,
    val multiplier: Double = 1.0
) {
    ASHIGARU("Ashigaru", "Prajurit Tombak Pemula", 0, 199, "#8D99AE", 8, "tier_ashigaru", 1.0),
    RONIN("Ronin", "Pendekar Tanpa Tuan", 200, 449, "#CD7F32", 12, "tier_ronin", 0.9),
    SAMURAI("Samurai", "Ksatria Bushido Tangguh", 450, 749, "#B0BEC5", 15, "tier_samurai", 0.8),
    HATAMOTO("Hatamoto", "Pengawal Elit Kehormatan", 750, 1099, "#EAB308", 18, "tier_hatamoto", 0.75),
    DAIMYO("Daimyo", "Tuan Feodal Berkuasa", 1100, 1499, "#06B6D4", 22, "tier_daimyo", 0.7),
    TAISHO("Taisho", "Jenderal Perang Legendaris", 1500, 1999, "#38BDF8", 26, "tier_taisho", 0.65),
    SHOGUN("Shogun", "Panglima Tertinggi Perang", 2000, 2699, "#A855F7", 30, "tier_shogun", 0.6),
    TENNO("Tenno (Kaisar)", "Kaisar Agung Kekaisaran", 2700, 99999, "#F59E0B", 35, "tier_tenno", 0.5);

    companion object {
        fun getTierForPoints(points: Int): RankTier {
            val pts = points.coerceAtLeast(0)
            return values().lastOrNull { pts >= it.minPoints } ?: ASHIGARU
        }
    }
}

data class RankSettings(
    val base100: Int = 45,
    val base80: Int = 30,
    val base50: Int = 10,
    val streakBonus: Int = 3,
    val winBonus: Int = 8,
    val loseBonus: Int = 0,
    val drawBonus: Int = 0,
    val outcomeRpBonusMap: Map<String, Int> = emptyMap()
) {
    fun getOutcomeBonus(result: String?): Int {
        if (result.isNullOrBlank()) return 0
        outcomeRpBonusMap[result]?.let { return it }
        outcomeRpBonusMap.entries.firstOrNull { it.key.equals(result, ignoreCase = true) }?.let { return it.value }
        return when {
            result.equals("WIN", true) || result.equals("Menang", true) -> winBonus
            result.equals("LOSE", true) || result.equals("Kalah", true) -> loseBonus
            result.equals("DRAW", true) || result.equals("Seri", true) -> drawBonus
            else -> 0
        }
    }
}

data class MatchRpLog(
    val matchId: Long,
    val matchNumber: Int,
    val gameName: String,
    val timestamp: Long,
    val compliancePercent: Int,
    val matchResult: String?,
    val rpDelta: Int,
    val rpAfter: Int,
    val reason: String,
    val isGain: Boolean
)

data class SeasonHistoryItem(
    val seasonKey: String, // e.g. "2026-10"
    val seasonTitle: String, // e.g. "Season 1 • Oktober 2026"
    val finalTier: RankTier,
    val divisionName: String,
    val finalPoints: Int,
    val totalMatches: Int,
    val disciplinePercent: Int,
    val isCurrentSeason: Boolean
)

data class RankProfile(
    val currentPoints: Int,
    val currentTier: RankTier,
    val divisionName: String,
    val nextTier: RankTier?,
    val pointsInTier: Int,
    val pointsRequiredForNext: Int,
    val progressPercent: Float,
    val currentStreak: Int,
    val highestStreak: Int,
    val totalMatchesInSeason: Int,
    val disciplinedMatchesCount: Int,
    val averageDisciplinePercent: Int,
    val seasonName: String,
    val daysLeftInSeason: Int,
    val rpLogs: List<MatchRpLog>,
    val seasonHistory: List<SeasonHistoryItem>,
    val achievements: List<SamuraiAchievement> = emptyList()
)

enum class AchievementCategory(val title: String, val subtitle: String) {
    SEISHIN("Seishin (精神)", "Kedisiplinan Pikiran & Akhir Season"),
    FUDOSHIN("Fudoshin (不動心)", "Konsistensi Streak Tanpa Putus"),
    KASSEN("Kassen (合戦)", "Jam Terbang & Pencapaian Pertempuran")
}

data class SamuraiAchievement(
    val id: String,
    val titleJapanese: String,
    val titleRomaji: String,
    val description: String,
    val category: AchievementCategory,
    val iconName: String,
    val currentProgress: Int,
    val targetGoal: Int,
    val isUnlocked: Boolean,
    val progressLabel: String
)
