package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ComparisonPeriod
import com.example.data.model.GameGroup
import com.example.data.model.OutcomeComplianceStat
import com.example.data.model.OverallStats
import com.example.data.model.RuleStat
import com.example.data.model.TimeRange
import com.example.data.model.TrendComparison
import com.example.data.model.TrendDirection
import com.example.data.model.WinLossStats
import com.example.ui.components.IconHelper
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.DoneGreenContainer
import com.example.ui.theme.LoseCoral
import com.example.ui.theme.LoseCoralContainer
import com.example.ui.theme.SkippedRed
import com.example.ui.theme.SkippedRedContainer
import com.example.ui.theme.WinGold
import com.example.ui.theme.WinGoldContainer
import kotlin.math.abs

@Composable
fun StatsScreen(
    stats: OverallStats,
    games: List<GameGroup>,
    selectedGameId: Long?,
    onGameSelected: (Long?) -> Unit,
    timeRange: TimeRange,
    onTimeRangeSelected: (TimeRange) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedComparisonPeriod by remember { mutableStateOf(ComparisonPeriod.WEEK) }
    var showEmotion by remember { mutableStateOf(false) }
    var showPeriodDialog by remember { mutableStateOf(false) }
    var showGameDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Screen Header (Compact)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Statistik Kepatuhan",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Analisa tren & perbandingan kepatuhan per match",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Dua kotak: Kepatuhan / Emosi
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(false to "Kepatuhan", true to "Emosi").forEach { (value, label) ->
                val isSelected = showEmotion == value
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .clickable { showEmotion = value }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(timeRange.displayName + " \u25be" to { showPeriodDialog = true },
                   (games.firstOrNull { it.id == selectedGameId }?.name ?: "Semua grup") + " \u25be" to { showGameDialog = true }
            ).forEach { (label, action) ->
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .clickable { action() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        if (showPeriodDialog) {
            AlertDialog(
                onDismissRequest = { showPeriodDialog = false },
                title = { Text("Periode") },
                text = {
                    Column {
                        TimeRange.values().forEach { range ->
                            TextButton(onClick = { onTimeRangeSelected(range); showPeriodDialog = false }) {
                                Text(range.displayName)
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }
        if (showGameDialog) {
            AlertDialog(
                onDismissRequest = { showGameDialog = false },
                title = { Text("Grup") },
                text = {
                    Column {
                        TextButton(onClick = { onGameSelected(null); showGameDialog = false }) { Text("Semua grup") }
                        games.forEach { game ->
                            TextButton(onClick = { onGameSelected(game.id); showGameDialog = false }) { Text(game.name) }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        if (showEmotion) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Naik Turun Emosi", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Hyper di atas · Medium tengah · Tanpa Rasa bawah", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            val seq = stats.emotionSequence
                            val lineColor = MaterialTheme.colorScheme.primary
                            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                                val padX = 12f; val padY = 12f
                                val w = size.width - padX * 2; val h = size.height - padY * 2
                                for (i in 0..2) {
                                    val y = padY + h * i / 2f
                                    drawLine(gridColor, Offset(padX, y), Offset(padX + w, y), strokeWidth = 1f)
                                }
                                if (seq.isNotEmpty()) {
                                    val pts = seq.mapIndexed { idx, v ->
                                        val x = if (seq.size == 1) padX + w / 2f else padX + w * idx / (seq.size - 1)
                                        val y = padY + h * (2 - v) / 2f
                                        Offset(x, y)
                                    }
                                    if (pts.size > 1) {
                                        val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
                                        drawPath(path, lineColor, style = Stroke(width = 3f))
                                    }
                                    pts.forEach { drawCircle(lineColor, radius = 5f, center = it) }
                                }
                            }
                            if (seq.isEmpty()) Text("Belum ada match dengan level emosi.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            val emosi = stats.emotionDaily
                            val patuh = stats.complianceDaily
                            val orange = Color(0xFFD96B43); val green = Color(0xFF2E9E5B)
                            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                                val padX = 12f; val padY = 12f
                                val w = size.width - padX * 2; val h = size.height - padY * 2
                                for (i in 0..2) { val y = padY + h * i / 2f; drawLine(gridColor, Offset(padX,y), Offset(padX+w,y), 1f) }
                                fun drawSeries(vals: List<Float>, color: Color) {
                                    if (vals.isEmpty()) return
                                    val pts = vals.mapIndexed { idx, v ->
                                        Offset(if (vals.size==1) padX+w/2f else padX + w*idx/(vals.size-1), padY + h*(1f-v.coerceIn(0f,1f)))
                                    }
                                    if (pts.size>1) drawPath(Path().apply{moveTo(pts[0].x,pts[0].y); pts.drop(1).forEach{lineTo(it.x,it.y)}}, color, style=Stroke(width=3f))
                                    drawCircle(color, radius=6f, center=pts.last())
                                }
                                drawSeries(patuh, green); drawSeries(emosi, orange)
                            }
                            Text("per hari", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterHorizontally))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("\u25cf Emosi (turun = bagus)", fontSize = 12.sp, color = Color(0xFFD96B43))
                            Text("\u25cf Kepatuhan (naik = bagus)", fontSize = 12.sp, color = Color(0xFF2E9E5B))
                        }
                    }
                }
                items(stats.emotionStats) { e ->
                    Card(shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(e.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${e.compliancePercentage}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("${e.matchCount} match",
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { e.compliancePercentage / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
                item {
                    val tanpa = stats.emotionStats.firstOrNull { it.emotionLevel == "TANPA_RASA" }
                    val hyper = stats.emotionStats.firstOrNull { it.emotionLevel == "HYPER" }
                    if (tanpa != null && hyper != null && tanpa.matchCount > 0 && hyper.matchCount > 0) {
                        val diff = tanpa.compliancePercentage - hyper.compliancePercentage
                        Text(
                            if (diff > 0) "Pas Hyper kepatuhanmu turun $diff% dibanding Tanpa Rasa."
                            else if (diff < 0) "Pas Hyper kepatuhanmu malah naik ${-diff}% dibanding Tanpa Rasa."
                            else "Kepatuhanmu sama aja pas Hyper dan Tanpa Rasa.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("Catat match dengan level emosi dulu biar kelihatan pengaruhnya.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("stats_list_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top KPI Summary Cards (Compact)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Total Match
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "TOTAL MATCH",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${stats.totalMatches}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${stats.totalRulesChecked} checklist dinilai",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Average Adherence
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "RATA-RATA KEPATUHAN",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${stats.overallCompliancePercentage}%",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (stats.overallCompliancePercentage >= 75) DoneGreen else if (stats.overallCompliancePercentage >= 50) MaterialTheme.colorScheme.primary else SkippedRed
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${stats.totalDoneRules} aturan dilakukan",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(text = "KEPATUHAN IN GAME / OUT GAME", fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        stats.ruleGroupStats.forEach { g ->
                            Row(modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(text = g.label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "${g.doneRules}/${g.totalRules} aturan dilakukan",
                                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(text = if (g.totalRules > 0) "${g.compliancePercentage}%" else "-",
                                    fontSize = 22.sp, fontWeight = FontWeight.Bold,
                                    color = if (g.compliancePercentage >= 75) DoneGreen else if (g.compliancePercentage >= 50) MaterialTheme.colorScheme.primary else SkippedRed)
                            }
                            LinearProgressIndicator(
                                progress = { if (g.totalRules > 0) g.compliancePercentage / 100f else 0f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (g.compliancePercentage >= 75) DoneGreen else MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // --- SECTION: ANALISA TREN & PERBANDINGAN PERIODE ---
            item {
                val trendComparison = stats.comparisons[selectedComparisonPeriod]
                ComparisonAnalysisCard(
                    comparison = trendComparison,
                    selectedPeriod = selectedComparisonPeriod,
                    onSelectPeriod = { selectedComparisonPeriod = it }
                )
            }

            // Highlight Cards: Paling Konsisten & Paling Sering Dilewati
            if (stats.mostConsistentRule != null || stats.mostSkippedRule != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        stats.mostConsistentRule?.let { consistent ->
                            ConsistentRuleHighlightCard(consistent)
                        }

                        stats.mostSkippedRule?.let { skipped ->
                            SkippedRuleHighlightCard(skipped)
                        }
                    }
                }
            }

            // Flexible Outcome Adherence Breakdown (Bisa diedit / ditambah fleksibel)
            if (stats.outcomeStats.isNotEmpty() || stats.winLossStats.winCount > 0 || stats.winLossStats.loseCount > 0) {
                item {
                    FlexibleOutcomeComplianceCard(
                        outcomeStats = stats.outcomeStats,
                        winLossStats = stats.winLossStats
                    )
                }
            }

            // Per Rule Breakdown Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RINCIAN PER ATURAN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "${stats.ruleStats.size} Aturan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (stats.ruleStats.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada data aturan pada filter ini.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(stats.ruleStats, key = { "stat_rule_${it.ruleItem.id}" }) { ruleStat ->
                    RuleStatRowCard(ruleStat = ruleStat)
                }
            }
        }
        }
    }
}

/**
 * Comparative analysis card comparing current period vs previous period (Today vs Yesterday, This Week vs Last Week, etc.)
 */
@Composable
private fun ComparisonAnalysisCard(
    comparison: TrendComparison?,
    selectedPeriod: ComparisonPeriod,
    onSelectPeriod: (ComparisonPeriod) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Judul Analisa Tren Pertandingan (sendiri tanpa badge sejajar)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Insights,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "ANALISA TREN PERTANDINGAN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Period Selector Chips (Hari, Minggu, Bulan, Tahun)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ComparisonPeriod.values().forEach { period ->
                    val isSelected = period == selectedPeriod
                    val bg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    val fg = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .clickable { onSelectPeriod(period) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.shortLabel,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = fg
                        )
                    }
                }
            }

            // Indikator Tren Naik/Turun (Ditaruh di baris tersendiri, TIDAK sejajar dengan judul)
            comparison?.let { comp ->
                val (badgeBg, badgeFg, icon, trendLabel) = when (comp.trend) {
                    TrendDirection.UP -> {
                        val sign = if (comp.complianceDiff > 0) "+${comp.complianceDiff}%" else "Naik"
                        Quad(DoneGreenContainer, DoneGreen, Icons.Default.TrendingUp, "Tren Meningkat $sign (Kepatuhan Naik ↗)")
                    }
                    TrendDirection.DOWN -> {
                        val sign = "-${abs(comp.complianceDiff)}%"
                        Quad(SkippedRedContainer, SkippedRed, Icons.Default.TrendingDown, "Tren Menurun $sign (Kepatuhan Turun ↘)")
                    }
                    TrendDirection.NEUTRAL -> {
                        Quad(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, Icons.Default.TrendingFlat, "Tren Stabil (Kepatuhan Sama =)")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = badgeFg, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = trendLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg
                    )
                }
            }

            // Side-by-side Comparison Metrics
            if (comparison != null) {
                val cur = comparison.current
                val prev = comparison.previous

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Current Period
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = selectedPeriod.currentLabel.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${cur.compliancePercentage}%",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (cur.compliancePercentage >= 75) DoneGreen else if (cur.compliancePercentage >= 50) MaterialTheme.colorScheme.primary else SkippedRed
                        )
                        Text(
                            text = "${cur.matchCount} Match (${cur.totalDoneRules}/${cur.totalRulesChecked})",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // VS divider icon
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Previous Period
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = selectedPeriod.previousLabel.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${prev.compliancePercentage}%",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (prev.matchCount > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = if (prev.matchCount > 0) "${prev.matchCount} Match (${prev.totalDoneRules}/${prev.totalRulesChecked})" else "Belum ada match",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Summary Explanation
                val summaryNote = when {
                    cur.matchCount == 0 && prev.matchCount == 0 ->
                        "Belum ada catatan match di periode ${selectedPeriod.currentLabel.lowercase()} maupun ${selectedPeriod.previousLabel.lowercase()}."
                    prev.matchCount == 0 ->
                        "Mencatat ${cur.matchCount} match di ${selectedPeriod.currentLabel.lowercase()} dengan kepatuhan ${cur.compliancePercentage}%. Terus pertahankan!"
                    comparison.trend == TrendDirection.UP ->
                        "Kepatuhan meningkat +${comparison.complianceDiff}% dibanding ${selectedPeriod.previousLabel.lowercase()} (${cur.compliancePercentage}% vs ${prev.compliancePercentage}%). Kebiasaan bermainmu makin disiplin!"
                    comparison.trend == TrendDirection.DOWN ->
                        "Kepatuhan menurun -${abs(comparison.complianceDiff)}% dibanding ${selectedPeriod.previousLabel.lowercase()} (${cur.compliancePercentage}% vs ${prev.compliancePercentage}%). Evaluasi checklist sebelum match berikutnya!"
                    else ->
                        "Kepatuhan stabil di ${cur.compliancePercentage}% sama dengan ${selectedPeriod.previousLabel.lowercase()}. Konsistensi kamu sangat terjaga."
                }

                Text(
                    text = summaryNote,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun ConsistentRuleHighlightCard(ruleStat: RuleStat) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DoneGreenContainer.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DoneGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ATURAN PALING KONSISTEN",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = DoneGreen
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = ruleStat.ruleItem.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${ruleStat.gameGroupName} • ${ruleStat.doneCount}x dilakukan (${ruleStat.compliancePercentage}%)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SkippedRuleHighlightCard(ruleStat: RuleStat) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SkippedRedContainer.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SkippedRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ReportProblem,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PALING SERING DILEWATI",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = SkippedRed
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = ruleStat.ruleItem.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${ruleStat.gameGroupName} • ${ruleStat.skipCount}x dilewati (${100 - ruleStat.compliancePercentage}% skip)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FlexibleOutcomeComplianceCard(
    outcomeStats: List<OutcomeComplianceStat>,
    winLossStats: WinLossStats
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Insights,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "KEPATUHAN: HASIL MATCH FLEKSIBEL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Dinamis",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (outcomeStats.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    outcomeStats.forEach { stat ->
                        val isWin = stat.outcomeName.contains("win", true) || stat.outcomeName.contains("menang", true) || stat.outcomeName.contains("mvp", true)
                        val isLose = stat.outcomeName.contains("lose", true) || stat.outcomeName.contains("kalah", true) || stat.outcomeName.contains("surrender", true)
                        val (barColor, bgColor) = when {
                            isWin -> Pair(WinGold, WinGoldContainer)
                            isLose -> Pair(LoseCoral, LoseCoralContainer)
                            else -> Pair(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bgColor)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = stat.outcomeName.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = barColor
                                        )
                                    }
                                    Text(
                                        text = "${stat.matchCount} Match (${stat.doneRules}/${stat.totalRules} aturan)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = "${stat.compliancePercentage}%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = barColor
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            LinearProgressIndicator(
                                progress = { stat.compliancePercentage / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = barColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            } else {
                val winPct = winLossStats.winCompliancePercentage
                val losePct = winLossStats.loseCompliancePercentage

                // Bar Menang
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Saat Menang (${winLossStats.winCount} Match)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (winPct != null) "$winPct%" else "-",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = WinGold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (winPct ?: 0) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = WinGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Bar Kalah
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Saat Kalah (${winLossStats.loseCount} Match)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (losePct != null) "$losePct%" else "-",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LoseCoral
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (losePct ?: 0) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = LoseCoral,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Insight Note
            val winPct = winLossStats.winCompliancePercentage
            val losePct = winLossStats.loseCompliancePercentage
            if (winPct != null && losePct != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val diff = winPct - losePct
                val insightText = if (diff > 0) {
                    "Kepatuhan saat menang +$diff% lebih tinggi! Menjaga rutinitas fisik & mental berdampak positif nyata."
                } else if (diff < 0) {
                    "Kepatuhan saat menang selisih $diff%. Tetap jalankan checklist bahkan saat match sulit!"
                } else {
                    "Kepatuhan seimbang ($winPct%) di berbagai hasil match. Konsistensimu sangat terjaga!"
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = insightText,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleStatRowCard(ruleStat: RuleStat) {
    val ruleColor = IconHelper.parseColor(ruleStat.ruleItem.colorHex)
    val ruleIcon = IconHelper.getIconVector(ruleStat.ruleItem.iconName)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ruleColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ruleIcon,
                            contentDescription = null,
                            tint = ruleColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column {
                        Text(
                            text = ruleStat.ruleItem.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = ruleStat.gameGroupName,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "${ruleStat.compliancePercentage}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (ruleStat.compliancePercentage >= 75) DoneGreen else if (ruleStat.compliancePercentage >= 50) MaterialTheme.colorScheme.primary else SkippedRed
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = {
                    if (ruleStat.totalCount > 0) ruleStat.doneCount.toFloat() / ruleStat.totalCount else 0f
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (ruleStat.compliancePercentage >= 75) DoneGreen else if (ruleStat.compliancePercentage >= 50) MaterialTheme.colorScheme.primary else SkippedRed,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${ruleStat.doneCount} Dilakukan",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = DoneGreen
                )
                Text(
                    text = "${ruleStat.skipCount} Dilewati",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SkippedRed
                )
                Text(
                    text = "Total ${ruleStat.totalCount}x dinilai",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

