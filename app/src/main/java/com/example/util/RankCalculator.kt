package com.example.util

import com.example.data.model.AchievementCategory
import com.example.data.model.MatchDetail
import com.example.data.model.MatchRpLog
import com.example.data.model.RankProfile
import com.example.data.model.RankSettings
import com.example.data.model.RankTier
import com.example.data.model.SamuraiAchievement
import com.example.data.model.SeasonHistoryItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object RankCalculator {

    private val indonesianMonths = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun computeRankProfile(matches: List<MatchDetail>, rankSettings: RankSettings = RankSettings()): RankProfile {
        val nowCal = Calendar.getInstance()
        val currentYear = nowCal.get(Calendar.YEAR)
        val currentMonth = nowCal.get(Calendar.MONTH) // 0-indexed

        // Current season range
        val startOfSeasonCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfSeason = startOfSeasonCal.timeInMillis

        val endOfSeasonCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        val endOfSeason = endOfSeasonCal.timeInMillis

        val maxDaysInMonth = endOfSeasonCal.get(Calendar.DAY_OF_MONTH)
        val currentDayOfMonth = nowCal.get(Calendar.DAY_OF_MONTH)
        val daysLeftInSeason = (maxDaysInMonth - currentDayOfMonth).coerceAtLeast(0)

        val currentSeasonMonthName = indonesianMonths.getOrElse(currentMonth) { "Bulan" }
        val currentSeasonKey = String.format(Locale.US, "%04d-%02d", currentYear, currentMonth + 1)
        val currentSeasonTitle = "Season • $currentSeasonMonthName $currentYear"

        // Group matches by season key (YYYY-MM)
        val matchesBySeason = matches.groupBy { match ->
            val cal = Calendar.getInstance().apply { timeInMillis = match.matchLog.timestamp }
            String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }

        // Process Current Season matches
        val currentSeasonMatches = matches
            .filter { it.matchLog.timestamp in startOfSeason..endOfSeason }
            .sortedBy { it.matchLog.timestamp }

        var currentRp = 0
        var currentStreak = 0
        var highestStreak = 0
        var disciplinedCount = 0
        var totalRulesChecked = 0
        var totalDoneRules = 0

        val rpLogs = mutableListOf<MatchRpLog>()

        for (match in currentSeasonMatches) {
            val rules = match.ruleStatuses
            val total = rules.size
            val done = rules.count { it.isDone }

            totalRulesChecked += total
            totalDoneRules += done

            val compliancePercent = if (total > 0) ((done.toFloat() / total) * 100).toInt() else 0
            val tierBefore = RankTier.getTierForPoints(currentRp)
            val mult = tierBefore.multiplier

            val resultStr = match.matchLog.matchResult?.trim()
            val outcomeBonus = rankSettings.getOutcomeBonus(resultStr)
            val outcomeReason = if (!resultStr.isNullOrEmpty() && outcomeBonus != 0) {
                val sign = if (outcomeBonus > 0) "+$outcomeBonus" else "$outcomeBonus"
                " • $resultStr ($sign RP)"
            } else ""

            val konstanDeduction = if (match.matchLog.matchMode == "KONSTAN") -10 else 0
            val konstanReason = if (konstanDeduction != 0) " • Mode Konstan (-10 RP)" else ""

            val rpDelta: Int
            val reason: String
            val isGain: Boolean

            when {
                compliancePercent == 100 -> {
                    disciplinedCount++
                    currentStreak++
                    if (currentStreak > highestStreak) highestStreak = currentStreak

                    val streakBonus = (currentStreak * rankSettings.streakBonus).coerceAtMost(15)
                    val rawGain = rankSettings.base100 + streakBonus + outcomeBonus + konstanDeduction
                    val finalGain = if (rawGain > 0) {
                        kotlin.math.round(rawGain * mult).toInt()
                    } else rawGain
                    rpDelta = finalGain
                    val multDetail = if (mult < 1.0 && rawGain > 0) " • Multiplier ${tierBefore.title} (${mult}x = +$finalGain RP)" else ""
                    reason = "100% Checklist (+${rankSettings.base100})" +
                        (if (streakBonus > 0) " • Streak x$currentStreak (+$streakBonus)" else "") +
                        outcomeReason +
                        konstanReason +
                        multDetail
                    isGain = finalGain >= 0
                    currentRp = (currentRp + finalGain).coerceAtLeast(0)
                }
                compliancePercent >= 80 -> {
                    disciplinedCount++
                    currentStreak++
                    if (currentStreak > highestStreak) highestStreak = currentStreak

                    val streakBonus = (currentStreak * (rankSettings.streakBonus - 1).coerceAtLeast(1)).coerceAtMost(12)
                    val rawGain = rankSettings.base80 + streakBonus + outcomeBonus + konstanDeduction
                    val finalGain = if (rawGain > 0) {
                        kotlin.math.round(rawGain * mult).toInt()
                    } else rawGain
                    rpDelta = finalGain
                    val multDetail = if (mult < 1.0 && rawGain > 0) " • Multiplier ${tierBefore.title} (${mult}x = +$finalGain RP)" else ""
                    reason = "$compliancePercent% Checklist (+${rankSettings.base80})" +
                        (if (streakBonus > 0) " • Streak x$currentStreak (+$streakBonus)" else "") +
                        outcomeReason +
                        konstanReason +
                        multDetail
                    isGain = finalGain >= 0
                    currentRp = (currentRp + finalGain).coerceAtLeast(0)
                }
                compliancePercent >= 50 -> {
                    currentStreak = 0
                    val rawGain = rankSettings.base50 + outcomeBonus + konstanDeduction
                    val finalGain = if (rawGain > 0) {
                        kotlin.math.round(rawGain * mult).toInt()
                    } else rawGain
                    rpDelta = finalGain
                    val multDetail = if (mult < 1.0 && rawGain > 0) " • Multiplier ${tierBefore.title} (${mult}x = +$finalGain RP)" else ""
                    reason = "$compliancePercent% Checklist (+${rankSettings.base50})" + outcomeReason + konstanReason + multDetail
                    isGain = finalGain >= 0
                    currentRp = (currentRp + finalGain).coerceAtLeast(0)
                }
                else -> {
                    currentStreak = 0
                    val penalty = tierBefore.penaltyDeduction
                    val netDelta = -penalty + outcomeBonus + konstanDeduction
                    rpDelta = netDelta
                    reason = "$compliancePercent% Checklist (Penalti -$penalty RP di ${tierBefore.title})" + outcomeReason + konstanReason
                    isGain = netDelta >= 0
                    currentRp = (currentRp + netDelta).coerceAtLeast(0)
                }
            }

            val gameName = match.gameGroup?.name ?: "Game"
            rpLogs.add(
                MatchRpLog(
                    matchId = match.matchLog.id,
                    matchNumber = match.matchLog.matchNumber,
                    gameName = gameName,
                    timestamp = match.matchLog.timestamp,
                    compliancePercent = compliancePercent,
                    matchResult = match.matchLog.matchResult,
                    rpDelta = rpDelta,
                    rpAfter = currentRp,
                    reason = reason,
                    isGain = isGain
                )
            )
        }

        // Current Season Rank Profile
        val currentTier = RankTier.getTierForPoints(currentRp)
        val allTiers = RankTier.values()
        val currentTierIndex = allTiers.indexOf(currentTier)
        val nextTier = if (currentTierIndex < allTiers.size - 1) allTiers[currentTierIndex + 1] else null

        val pointsInTier = currentRp - currentTier.minPoints
        val pointsSpan = if (nextTier != null) (nextTier.minPoints - currentTier.minPoints) else 700
        val progressPercent = (pointsInTier.toFloat() / pointsSpan).coerceIn(0f, 1f)

        val divisionName = if (nextTier == null) {
            "TENNO (KAISAR)"
        } else {
            val third = pointsSpan / 3
            when {
                pointsInTier < third -> "${currentTier.title} III"
                pointsInTier < third * 2 -> "${currentTier.title} II"
                else -> "${currentTier.title} I"
            }
        }

        val pointsRequiredForNext = if (nextTier != null) (nextTier.minPoints - currentRp).coerceAtLeast(0) else 0
        val avgDiscipline = if (totalRulesChecked > 0) ((totalDoneRules.toFloat() / totalRulesChecked) * 100).toInt() else 0

        // Build Season History (including past seasons & current season)
        val allSeasonKeys = matchesBySeason.keys.toMutableSet()
        allSeasonKeys.add(currentSeasonKey)

        val seasonHistoryList = allSeasonKeys.sortedDescending().map { sKey ->
            val isCurrent = sKey == currentSeasonKey
            val parts = sKey.split("-")
            val y = parts.getOrNull(0)?.toIntOrNull() ?: currentYear
            val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
            val mName = indonesianMonths.getOrElse(m) { "Bulan" }
            val sTitle = "Season • $mName $y"

            if (isCurrent) {
                SeasonHistoryItem(
                    seasonKey = sKey,
                    seasonTitle = sTitle,
                    finalTier = currentTier,
                    divisionName = divisionName,
                    finalPoints = currentRp,
                    totalMatches = currentSeasonMatches.size,
                    disciplinePercent = avgDiscipline,
                    isCurrentSeason = true
                )
            } else {
                // Compute past season metrics
                val pastMatches = matchesBySeason[sKey].orEmpty().sortedBy { it.matchLog.timestamp }
                var pastRp = 0
                var pRules = 0
                var pDone = 0

                for (pm in pastMatches) {
                    val pTotal = pm.ruleStatuses.size
                    val pD = pm.ruleStatuses.count { it.isDone }
                    pRules += pTotal
                    pDone += pD
                    val pComp = if (pTotal > 0) ((pD.toFloat() / pTotal) * 100).toInt() else 0
                    val t = RankTier.getTierForPoints(pastRp)

                    val pRes = pm.matchLog.matchResult?.trim()
                    val pOutcomeBonus = rankSettings.getOutcomeBonus(pRes)
                    val pKonstan = if (pm.matchLog.matchMode == "KONSTAN") -10 else 0
                    val pMult = t.multiplier

                    when {
                        pComp == 100 -> {
                            val raw = rankSettings.base100 + pOutcomeBonus + pKonstan
                            val gain = if (raw > 0) kotlin.math.round(raw * pMult).toInt() else raw
                            pastRp = (pastRp + gain).coerceAtLeast(0)
                        }
                        pComp >= 80 -> {
                            val raw = rankSettings.base80 + pOutcomeBonus + pKonstan
                            val gain = if (raw > 0) kotlin.math.round(raw * pMult).toInt() else raw
                            pastRp = (pastRp + gain).coerceAtLeast(0)
                        }
                        pComp >= 50 -> {
                            val raw = rankSettings.base50 + pOutcomeBonus + pKonstan
                            val gain = if (raw > 0) kotlin.math.round(raw * pMult).toInt() else raw
                            pastRp = (pastRp + gain).coerceAtLeast(0)
                        }
                        else -> pastRp = (pastRp - t.penaltyDeduction + pOutcomeBonus + pKonstan).coerceAtLeast(0)
                    }
                }

                val pTier = RankTier.getTierForPoints(pastRp)
                val pAvg = if (pRules > 0) ((pDone.toFloat() / pRules) * 100).toInt() else 0

                SeasonHistoryItem(
                    seasonKey = sKey,
                    seasonTitle = sTitle,
                    finalTier = pTier,
                    divisionName = pTier.title,
                    finalPoints = pastRp,
                    totalMatches = pastMatches.size,
                    disciplinePercent = pAvg,
                    isCurrentSeason = false
                )
            }
        }

        // Evaluasi Pencapaian Samurai (Budo & Bushido Achievements)
        val pastDisciplineList = seasonHistoryList.filter { !it.isCurrentSeason && it.totalMatches >= 3 }.map { it.disciplinePercent }
        val currentDiscipline = if (currentSeasonMatches.size >= 3) avgDiscipline else 0
        val maxSeasonDiscipline = (pastDisciplineList + listOf(currentDiscipline)).maxOrNull() ?: 0

        val achievementsList = listOf(
            // Kategori 1: SEISHIN (精神 - Kedisiplinan Akhir Season)
            SamuraiAchievement(
                id = "kenshin_100",
                titleJapanese = "献身の心",
                titleRomaji = "Kenshin no Kokoro",
                description = "Tembus 100% kedisiplinan checklist di akhir season (Disiplin Mutlak).",
                category = AchievementCategory.SEISHIN,
                iconName = "kenshin_100",
                currentProgress = maxSeasonDiscipline.coerceAtMost(100),
                targetGoal = 100,
                isUnlocked = maxSeasonDiscipline >= 100,
                progressLabel = "$maxSeasonDiscipline% / 100% Disiplin"
            ),
            SamuraiAchievement(
                id = "meiyo_90",
                titleJapanese = "名誉",
                titleRomaji = "Meiyo (Kehormatan)",
                description = "Meraih kedisiplinan checklist season minimal 90%.",
                category = AchievementCategory.SEISHIN,
                iconName = "meiyo_90",
                currentProgress = maxSeasonDiscipline.coerceAtMost(90),
                targetGoal = 90,
                isUnlocked = maxSeasonDiscipline >= 90,
                progressLabel = "$maxSeasonDiscipline% / 90% Disiplin"
            ),
            SamuraiAchievement(
                id = "giri_80",
                titleJapanese = "義理の道",
                titleRomaji = "Giri no Michi (Jalan Kewajiban)",
                description = "Mempertahankan kedisiplinan checklist season minimal 80%.",
                category = AchievementCategory.SEISHIN,
                iconName = "giri_80",
                currentProgress = maxSeasonDiscipline.coerceAtMost(80),
                targetGoal = 80,
                isUnlocked = maxSeasonDiscipline >= 80,
                progressLabel = "$maxSeasonDiscipline% / 80% Disiplin"
            ),

            // Kategori 2: FUDOSHIN (不動心 - Konsistensi Streak)
            SamuraiAchievement(
                id = "ichigeki_3",
                titleJapanese = "一撃",
                titleRomaji = "Ichi-Geki (Langkah Awal)",
                description = "Mencapai 3x streak checklist beruntun tanpa pernah gagal.",
                category = AchievementCategory.FUDOSHIN,
                iconName = "ichigeki_3",
                currentProgress = highestStreak.coerceAtMost(3),
                targetGoal = 3,
                isUnlocked = highestStreak >= 3,
                progressLabel = "$highestStreak / 3 Streak"
            ),
            SamuraiAchievement(
                id = "fudoshin_5",
                titleJapanese = "不動心",
                titleRomaji = "Fudoshin (Tak Tergoyahkan)",
                description = "Mencapai 5x streak checklist beruntun (Fokus kokoh no-tilt).",
                category = AchievementCategory.FUDOSHIN,
                iconName = "fudoshin_5",
                currentProgress = highestStreak.coerceAtMost(5),
                targetGoal = 5,
                isUnlocked = highestStreak >= 5,
                progressLabel = "$highestStreak / 5 Streak"
            ),
            SamuraiAchievement(
                id = "musashi_10",
                titleJapanese = "武蔵",
                titleRomaji = "Musashi (Legenda Dua Pedang)",
                description = "Mencapai 10x streak checklist beruntun tanpa putus.",
                category = AchievementCategory.FUDOSHIN,
                iconName = "musashi_10",
                currentProgress = highestStreak.coerceAtMost(10),
                targetGoal = 10,
                isUnlocked = highestStreak >= 10,
                progressLabel = "$highestStreak / 10 Streak"
            ),
            SamuraiAchievement(
                id = "kensei_15",
                titleJapanese = "剣聖",
                titleRomaji = "Kensei (Santo Pedang)",
                description = "Mencapai 15x streak checklist beruntun (Kedisiplinan batin tertinggi).",
                category = AchievementCategory.FUDOSHIN,
                iconName = "kensei_15",
                currentProgress = highestStreak.coerceAtMost(15),
                targetGoal = 15,
                isUnlocked = highestStreak >= 15,
                progressLabel = "$highestStreak / 15 Streak"
            ),

            // Kategori 3: KASSEN (合戦 - Pertempuran & Jam Terbang)
            SamuraiAchievement(
                id = "hatsujin_1",
                titleJapanese = "初陣",
                titleRomaji = "Hatsujin (Laga Perdana)",
                description = "Menyelesaikan dan mencatat match pertama di aplikasi.",
                category = AchievementCategory.KASSEN,
                iconName = "hatsujin_1",
                currentProgress = matches.size.coerceAtMost(1),
                targetGoal = 1,
                isUnlocked = matches.isNotEmpty(),
                progressLabel = "${matches.size} / 1 Match"
            ),
            SamuraiAchievement(
                id = "hyakusen_25",
                titleJapanese = "百戦錬磨",
                titleRomaji = "Hyakusen Renma (Veteran Laga)",
                description = "Mencatat total 25 match sepanjang perjalanan bermain.",
                category = AchievementCategory.KASSEN,
                iconName = "hyakusen_25",
                currentProgress = matches.size.coerceAtMost(25),
                targetGoal = 25,
                isUnlocked = matches.size >= 25,
                progressLabel = "${matches.size} / 25 Match"
            ),
            SamuraiAchievement(
                id = "sengun_50",
                titleJapanese = "千軍万馬",
                titleRomaji = "Sengun Banba (Panglima Perang)",
                description = "Mencatat total 50 match sepanjang perjalanan bermain.",
                category = AchievementCategory.KASSEN,
                iconName = "sengun_50",
                currentProgress = matches.size.coerceAtMost(50),
                targetGoal = 50,
                isUnlocked = matches.size >= 50,
                progressLabel = "${matches.size} / 50 Match"
            ),
            SamuraiAchievement(
                id = "hatamoto_honor",
                titleJapanese = "旗本の誇り",
                titleRomaji = "Hatamoto no Hokori (Pengawal Elit)",
                description = "Berhasil meraih gelar kehormatan Hatamoto (≥ 750 RP) atau lebih tinggi.",
                category = AchievementCategory.KASSEN,
                iconName = "hatamoto_honor",
                currentProgress = currentRp.coerceAtMost(RankTier.HATAMOTO.minPoints),
                targetGoal = RankTier.HATAMOTO.minPoints,
                isUnlocked = currentTier.minPoints >= RankTier.HATAMOTO.minPoints,
                progressLabel = if (currentTier.minPoints >= RankTier.HATAMOTO.minPoints) "Gelar Diraih!" else "$currentRp / ${RankTier.HATAMOTO.minPoints} RP"
            )
        )

        return RankProfile(
            currentPoints = currentRp,
            currentTier = currentTier,
            divisionName = divisionName,
            nextTier = nextTier,
            pointsInTier = pointsInTier,
            pointsRequiredForNext = pointsRequiredForNext,
            progressPercent = progressPercent,
            currentStreak = currentStreak,
            highestStreak = highestStreak,
            totalMatchesInSeason = currentSeasonMatches.size,
            disciplinedMatchesCount = disciplinedCount,
            averageDisciplinePercent = avgDiscipline,
            seasonName = currentSeasonTitle,
            daysLeftInSeason = daysLeftInSeason,
            rpLogs = rpLogs.reversed(), // Newest match first for easy review
            seasonHistory = seasonHistoryList,
            achievements = achievementsList
        )
    }
}
