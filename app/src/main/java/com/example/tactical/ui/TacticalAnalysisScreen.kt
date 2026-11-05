package com.example.tactical.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.example.gamecheck.R
import com.example.tactical.model.PrincipleFailureStat
import com.example.tactical.model.TacticalCorrelationStat
import com.example.tactical.model.TacticalRole
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.SkippedRed

@Composable
fun TacticalAnalysisScreen(
    roles: List<TacticalRole>,
    failureStats: List<PrincipleFailureStat>,
    correlationStat: TacticalCorrelationStat,
    evalDetails: List<com.example.tactical.model.TacticalEvalDetail> = emptyList(),
    selectedRoleId: Long?,
    onSelectRole: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredFailures = remember(failureStats, selectedRoleId) {
        val list = if (selectedRoleId == null) failureStats
        else {
            val roleName = roles.find { it.id == selectedRoleId }?.name.orEmpty()
            failureStats.filter { it.roleName.equals(roleName, ignoreCase = true) }
        }
        list.filter { it.failCount > 0 }.sortedByDescending { it.failCount }
    }

    // Hitung Situasi Rumit Paling Sering Muncul
    val filteredSituations = remember(evalDetails, selectedRoleId) {
        val list = if (selectedRoleId == null) evalDetails
        else evalDetails.filter { it.eval.roleId == selectedRoleId }
        
        list.map { it.eval.complexSituation.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
    }

    // Hitung Statistik Hero: Doyan Blunder vs Minim Blunder
    data class HeroBlunderStat(
        val heroName: String,
        val totalMatches: Int,
        val blunderMatches: Int,
        val cleanMatches: Int,
        val totalBlunders: Int,
        val blunderRate: Float // blunderMatches / totalMatches
    )

    val (topDoyanBlunder, topMinimBlunder) = remember(evalDetails, selectedRoleId) {
        val list = if (selectedRoleId == null) evalDetails
        else evalDetails.filter { it.eval.roleId == selectedRoleId }

        val heroGroup = list.filter { it.eval.heroName.isNotBlank() }
            .groupBy { it.eval.heroName.trim() }

        val stats = heroGroup.map { (hero, evals) ->
            val total = evals.size
            var blunderMatches = 0
            var cleanMatches = 0
            var totalBlunders = 0

            evals.forEach { ev ->
                val fails = ev.items.count { it.item.status == 0 } // Hanya hitung status 0 (blunder), abaikan status 2 (N/A)
                if (fails > 0) {
                    blunderMatches++
                    totalBlunders += fails
                } else {
                    cleanMatches++
                }
            }
            val rate = if (total > 0) blunderMatches.toFloat() / total else 0f
            HeroBlunderStat(
                heroName = hero,
                totalMatches = total,
                blunderMatches = blunderMatches,
                cleanMatches = cleanMatches,
                totalBlunders = totalBlunders,
                blunderRate = rate
            )
        }

        // Top Doyan Blunder: urutkan dari blunder rate tertinggi atau total blunder terbanyak
        val doyan = stats.filter { it.totalBlunders > 0 }
            .sortedWith(compareByDescending<HeroBlunderStat> { it.blunderRate }.thenByDescending { it.totalBlunders })

        // Top Minim Blunder: hero yang pernah dimainkan dan punya clean matches (disiplin) tinggi
        val minim = stats.filter { it.cleanMatches > 0 }
            .sortedWith(compareBy<HeroBlunderStat> { it.blunderRate }.thenByDescending { it.cleanMatches })

        Pair(doyan, minim)
    }

    val totalMatches = correlationStat.perfectMatchesCount + correlationStat.flawedMatchesCount

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Info
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Analisa & Hubungan Taktis 📊",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Membuktikan hubungan antara eksekusi strategi dengan hasil menang, raihan MVP/Medali, dan jumlah mati.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Role Selector Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        val isSelected = selectedRoleId == null
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onSelectRole(null) }
                        ) {
                            Text(
                                text = "Semua Role",
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    items(roles) { role ->
                        val isSelected = selectedRoleId == role.id
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onSelectRole(role.id) }
                        ) {
                            Text(
                                text = role.name,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (totalMatches == 0) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = null,
                                modifier = Modifier.size(52.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Belum ada data evaluasi match",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Lakukan evaluasi match di Tab Evaluasi untuk melihat hubungan taktis!",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // 1. KARTU LEADERBOARD KESALAHAN PALING SERING (Ditaruh di ATAS)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingDown,
                                    contentDescription = null,
                                    tint = SkippedRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Pola Kesalahan Paling Sering (Leaderboard)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (filteredFailures.isEmpty()) {
                                Text(
                                    text = "Belum ada catatan blunder. Pertahankan gameplay bersihmu!",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                val maxFail = filteredFailures.maxOfOrNull { it.failCount } ?: 1
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    filteredFailures.take(5).forEachIndexed { idx, stat ->
                                        AnalysisBlunderBarItem(
                                            rank = idx + 1,
                                            title = stat.principleText,
                                            failCount = stat.failCount,
                                            maxFail = maxFail
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 1.5 KARTU POLA SITUASI RUMIT PALING SERING (Tepat di bawah Pola Kesalahan)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "⚡", fontSize = 16.sp)
                                Text(
                                    text = "Pola Situasi Rumit Paling Sering",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (filteredSituations.isEmpty()) {
                                Text(
                                    text = "Belum ada catatan situasi rumit. Game berjalan lancar!",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                val maxSitCount = filteredSituations.maxOfOrNull { it.second } ?: 1
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    filteredSituations.take(5).forEachIndexed { idx, pair ->
                                        AnalysisSituationBarItem(
                                            rank = idx + 1,
                                            title = pair.first,
                                            count = pair.second,
                                            maxCount = maxSitCount
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 1.6 KARTU STATISTIK HERO: DOYAN BLUNDER VS MINIM BLUNDER
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "🎭", fontSize = 16.sp)
                                Text(
                                    text = "Statistik Kedisiplinan Hero",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Sub-seksi 1: Top Hero Doyan Blunder
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = "⚠️", fontSize = 13.sp)
                                    Text(
                                        text = "Top Hero Doyan Blunder",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SkippedRed
                                    )
                                }

                                if (topDoyanBlunder.isEmpty()) {
                                    Text(
                                        text = "Belum ada hero dengan catatan blunder.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    topDoyanBlunder.take(4).forEachIndexed { idx, stat ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(SkippedRed.copy(alpha = 0.08f))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "#${idx + 1}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SkippedRed
                                                )
                                                Text(
                                                    text = stat.heroName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "(${stat.totalMatches} match)",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = SkippedRed.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = "${stat.totalBlunders} blunder (${(stat.blunderRate * 100).toInt()}%)",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SkippedRed,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                            // Sub-seksi 2: Top Hero Minim Blunder (Disiplin)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = "🛡️", fontSize = 13.sp)
                                    Text(
                                        text = "Top Hero Minim Blunder (Disiplin)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DoneGreen
                                    )
                                }

                                if (topMinimBlunder.isEmpty()) {
                                    Text(
                                        text = "Belum ada hero dengan catatan bersih.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    topMinimBlunder.take(4).forEachIndexed { idx, stat ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(DoneGreen.copy(alpha = 0.08f))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "#${idx + 1}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DoneGreen
                                                )
                                                Text(
                                                    text = stat.heroName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "(${stat.totalMatches} match)",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = DoneGreen.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = "${stat.cleanMatches} bersih / 0 blunder",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DoneGreen,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. KARTU PERBANDINGAN KOMPREHENSIF: Saat Sempurna vs Ada Blunder
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = DoneGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Hubungan Disiplin Taktis vs Hasil Match",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Kolom Sempurna (0 Blunder)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DoneGreen.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SentimentSatisfiedAlt,
                                            contentDescription = null,
                                            tint = DoneGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Saat Bermain Sempurna (0 Blunder) - ${correlationStat.perfectMatchesCount} Match:",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DoneGreen
                                        )
                                    }

                                    // Win Rate
                                    val perfTotal = correlationStat.perfectMatchesCount
                                    val perfWr = if (perfTotal > 0) (correlationStat.perfectWinsCount.toFloat() / perfTotal * 100f).toInt() else 0
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("⚔️ Win Rate", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "$perfWr% (${correlationStat.perfectWinsCount}x)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DoneGreen
                                        )
                                    }

                                    Divider(color = DoneGreen.copy(alpha = 0.15f))

                                    // Medali Breakdown (6 Kasta Patch Baru)
                                    Text("Raihan Medali (Patch Baru):", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val perfRow1 = listOf(
                                        Triple("S-MVP", R.drawable.medal_supreme_mvp, correlationStat.perfectSupremeMvpCount),
                                        Triple("MVP", R.drawable.medal_mvp, correlationStat.perfectMvpCount),
                                        Triple("SUPREME", R.drawable.medal_supreme, correlationStat.perfectSupremeCount)
                                    )
                                    val perfRow2 = listOf(
                                        Triple("GOLD", R.drawable.medal_gold, correlationStat.perfectGoldCount),
                                        Triple("SILVER", R.drawable.medal_silver, correlationStat.perfectSilverCount),
                                        Triple("BRONZE", R.drawable.medal_bronze, correlationStat.perfectBronzeCount)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(perfRow1, perfRow2).forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                for (item in rowItems) {
                                                    val label = item.first
                                                    val iconRes = item.second
                                                    val count = item.third
                                                    val pct = if (perfTotal > 0) (count.toFloat() / perfTotal * 100f).toInt() else 0
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = MaterialTheme.colorScheme.surface,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Image(
                                                                painter = painterResource(id = iconRes),
                                                                contentDescription = label,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                            Column {
                                                                Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                                Text("$pct% (${count}x)", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = DoneGreen)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Divider(color = DoneGreen.copy(alpha = 0.15f))

                                    // KDA Breakdown
                                    Text("Performa KDA:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            Triple("≥ 2 KDA", correlationStat.perfectKdaGte2Count, perfTotal),
                                            Triple("2 KDA", correlationStat.perfectKda2Count, perfTotal),
                                            Triple("≤ 1 KDA", correlationStat.perfectKdaLte1Count, perfTotal)
                                        ).forEach { (label, count, total) ->
                                            val pct = if (total > 0) (count.toFloat() / total * 100f).toInt() else 0
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                                    Text("$pct%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DoneGreen)
                                                    Text("(${count}x)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Kolom Ada Blunder (≥ 1 Blunder)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkippedRed.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SentimentDissatisfied,
                                            contentDescription = null,
                                            tint = SkippedRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Saat Ada Blunder (≥ 1 Blunder) - ${correlationStat.flawedMatchesCount} Match:",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SkippedRed
                                        )
                                    }

                                    // Win Rate
                                    val flawTotal = correlationStat.flawedMatchesCount
                                    val flawWr = if (flawTotal > 0) (correlationStat.flawedWinsCount.toFloat() / flawTotal * 100f).toInt() else 0
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("💀 Win Rate", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "$flawWr% (${correlationStat.flawedWinsCount}x)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SkippedRed
                                        )
                                    }

                                    Divider(color = SkippedRed.copy(alpha = 0.15f))

                                    // Medali Breakdown (6 Kasta Patch Baru)
                                    Text("Raihan Medali (Patch Baru):", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val flawRow1 = listOf(
                                        Triple("S-MVP", R.drawable.medal_supreme_mvp, correlationStat.flawedSupremeMvpCount),
                                        Triple("MVP", R.drawable.medal_mvp, correlationStat.flawedMvpCount),
                                        Triple("SUPREME", R.drawable.medal_supreme, correlationStat.flawedSupremeCount)
                                    )
                                    val flawRow2 = listOf(
                                        Triple("GOLD", R.drawable.medal_gold, correlationStat.flawedGoldCount),
                                        Triple("SILVER", R.drawable.medal_silver, correlationStat.flawedSilverCount),
                                        Triple("BRONZE", R.drawable.medal_bronze, correlationStat.flawedBronzeCount)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(flawRow1, flawRow2).forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                for (item in rowItems) {
                                                    val label = item.first
                                                    val iconRes = item.second
                                                    val count = item.third
                                                    val pct = if (flawTotal > 0) (count.toFloat() / flawTotal * 100f).toInt() else 0
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = MaterialTheme.colorScheme.surface,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Image(
                                                                painter = painterResource(id = iconRes),
                                                                contentDescription = label,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                            Column {
                                                                Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                                Text("$pct% (${count}x)", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = SkippedRed)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Divider(color = SkippedRed.copy(alpha = 0.15f))

                                    // KDA Breakdown
                                    Text("Performa KDA:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            Triple("≥ 2 KDA", correlationStat.flawedKdaGte2Count, flawTotal),
                                            Triple("2 KDA", correlationStat.flawedKda2Count, flawTotal),
                                            Triple("≤ 1 KDA", correlationStat.flawedKdaLte1Count, flawTotal)
                                        ).forEach { (label, count, total) ->
                                            val pct = if (total > 0) (count.toFloat() / total * 100f).toInt() else 0
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                                    Text("$pct%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkippedRed)
                                                    Text("(${count}x)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MedalPill(emoji: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 11.sp)
            Text(
                text = "$count",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DeathPill(label: String, count: Int, isGood: Boolean, modifier: Modifier = Modifier) {
    val color = if (isGood) DoneGreen else SkippedRed
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "$count match",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun AnalysisBlunderBarItem(
    rank: Int,
    title: String,
    failCount: Int,
    maxFail: Int
) {
    val progress = (failCount.toFloat() / maxFail.coerceAtLeast(1)).coerceIn(0.1f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "#$rank",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SkippedRed,
                    modifier = Modifier.padding(top = 1.dp)
                )
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SkippedRed.copy(alpha = 0.15f),
                modifier = Modifier.padding(top = 1.dp)
            ) {
                Text(
                    text = "${failCount}x gagal",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SkippedRed,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SkippedRed)
            )
        }
    }
}

@Composable
fun AnalysisSituationBarItem(
    rank: Int,
    title: String,
    count: Int,
    maxCount: Int
) {
    val progress = (count.toFloat() / maxCount.coerceAtLeast(1)).coerceIn(0.1f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "#$rank",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 1.dp)
                )
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 1.dp)
            ) {
                Text(
                    text = "${count}x muncul",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}
