package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AchievementCategory
import com.example.data.model.MatchRpLog
import com.example.data.model.RankProfile
import com.example.data.model.RankSettings
import com.example.data.model.RankTier
import com.example.data.model.SamuraiAchievement
import com.example.data.model.SeasonHistoryItem
import com.example.ui.components.IconHelper
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.DoneGreenContainer
import com.example.ui.theme.SkippedRed
import com.example.ui.theme.SkippedRedContainer
import com.example.ui.theme.WinGold
import com.example.ui.theme.WinGoldContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class RankSubTab(val title: String) {
    RP_HISTORY("Riwayat RP"),
    SEASON_HISTORY("Riwayat Season"),
    ACHIEVEMENTS("Pencapaian")
}

@Composable
fun RankScreen(
    rankProfile: RankProfile,
    rankSettings: RankSettings,
    customOutcomes: List<String>,
    onSaveRankSettings: (RankSettings) -> Unit,
    onTestSwordSlash: () -> Unit = {},
    onTestSwordSlashWithTier: (RankTier) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(RankSubTab.RP_HISTORY) }
    var showMenu by remember { mutableStateOf(false) }
    var showLadderDialog by remember { mutableStateOf(false) }
    var showVariablesDialog by remember { mutableStateOf(false) }
    var showSeasonInfoDialog by remember { mutableStateOf(false) }

    val tierColor = remember(rankProfile.currentTier) {
        IconHelper.parseColor(rankProfile.currentTier.colorHex)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // App Top Bar with 3 dots menu on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Rank & Season",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "${rankProfile.seasonName} • ${rankProfile.daysLeftInSeason} hari tersisa",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Titik 3 Vertikal di sisi atas kanan
            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.testTag("rank_more_options_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Pilihan Rank & Season",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFFD96B43))
                                Text("Animasi Tebasan Samurai ⚔️", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        onClick = {
                            showMenu = false
                            onTestSwordSlash()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Atur Variabel RP & Tier", fontSize = 13.sp)
                            }
                        },
                        onClick = {
                            showMenu = false
                            showVariablesDialog = true
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Daftar Tangga Rank", fontSize = 13.sp)
                            }
                        },
                        onClick = {
                            showMenu = false
                            showLadderDialog = true
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Informasi Reset Season", fontSize = 13.sp)
                            }
                        },
                        onClick = {
                            showMenu = false
                            showSeasonInfoDialog = true
                        }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("rank_screen_column"),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 95.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hero Tier Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.5.dp,
                            color = tierColor.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Season Header Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = rankProfile.seasonName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Text(
                                text = "${rankProfile.daysLeftInSeason} Hari Tersisa",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Tier Badge + Title + Current Points
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tierColor.copy(alpha = 0.16f))
                                        .border(1.2.dp, tierColor, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = IconHelper.getIconVector(rankProfile.currentTier.iconName),
                                        contentDescription = null,
                                        tint = tierColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = rankProfile.divisionName.uppercase(),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = rankProfile.currentTier.subtitle,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = tierColor
                                    )
                                }
                            }

                            // Current Points Chip + Tebas ⚔️ Action
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tierColor.copy(alpha = 0.15f))
                                        .border(1.dp, tierColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${rankProfile.currentPoints} RP",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tierColor
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF24101A))
                                        .border(1.2.dp, Color(0xFFFFD54F).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                        .clickable { onTestSwordSlash() }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                        .testTag("hero_sword_slash_btn")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FlashOn,
                                            contentDescription = "Animasi Tebasan Samurai",
                                            tint = Color(0xFFFFD54F),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Tebas ⚔️",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // Progress Bar
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (rankProfile.nextTier != null) {
                                        "Menuju ${rankProfile.nextTier.title}"
                                    } else {
                                        "Puncak Tertinggi (Kaisar / Tenno)"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = if (rankProfile.nextTier != null) {
                                        "${rankProfile.pointsRequiredForNext} RP lagi"
                                    } else {
                                        "Maksimal"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { rankProfile.progressPercent },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = tierColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }

                        // Quick Stats Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(vertical = 8.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Streak
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = if (rankProfile.currentStreak > 0) WinGold else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "${rankProfile.currentStreak} Streak",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (rankProfile.currentStreak > 0) WinGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Tertinggi: ${rankProfile.highestStreak}",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Disiplin %
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${rankProfile.averageDisciplinePercent}%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rankProfile.averageDisciplinePercent >= 75) DoneGreen else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Disiplin Season",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Match Total
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${rankProfile.totalMatchesInSeason}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Match Season Ini",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Tab Switcher: Riwayat RP vs Riwayat Season
            item {
                TabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = Color.Transparent,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    RankSubTab.values().forEach { tab ->
                        Tab(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            text = {
                                Text(
                                    text = tab.title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }
            }

            // TAB 1: RIWAYAT RP
            if (selectedTab == RankSubTab.RP_HISTORY) {
                if (rankProfile.rpLogs.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Belum Ada Riwayat RP di Season Ini",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Catat match dengan menyelesaikan checklist kebiasaan untuk mulai mendapatkan RP dan menaikkan tier rank!",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "LOG PERTAMBAHAN & PENGURANGAN RP (${rankProfile.rpLogs.size})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Match Terbaru",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(rankProfile.rpLogs, key = { "rp_log_${it.matchId}_${it.matchNumber}" }) { log ->
                        RpLogCard(log = log)
                    }
                }
            }

            // TAB 2: RIWAYAT SEASON
            if (selectedTab == RankSubTab.SEASON_HISTORY) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Setiap awal bulan (tanggal 1), Season baru akan dimulai. Tier dan RP kamu akan direset agar tantangan selalu seru dan konsisten!",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                if (rankProfile.seasonHistory.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Belum ada riwayat season sebelumnya.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(rankProfile.seasonHistory, key = { "season_${it.seasonKey}" }) { season ->
                        SeasonHistoryCard(season = season)
                    }
                }
            }

            // TAB 3: PENCAPAIAN (SAMURAI ACHIEVEMENTS)
            if (selectedTab == RankSubTab.ACHIEVEMENTS) {
                val unlockedCount = rankProfile.achievements.count { it.isUnlocked }
                val totalCount = rankProfile.achievements.size
                val unlockProgress = if (totalCount > 0) unlockedCount.toFloat() / totalCount else 0f

                // Summary Banner Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(WinGold.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = WinGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = "Kehormatan Bushido",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Gelar Kedisiplinan Ksatria Samurai",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(WinGoldContainer)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$unlockedCount / $totalCount Diraih",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WinGold
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { unlockProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = WinGold,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            Text(
                                text = "Buktikan ketangguhan mental dan kedisiplinanmu lewat konsistensi streak tanpa tilt, kesempurnaan checklist season, dan jam terbang pertempuran.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                // Render achievements grouped by category
                AchievementCategory.values().forEach { category ->
                    val categoryAchievements = rankProfile.achievements.filter { it.category == category }
                    if (categoryAchievements.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = category.title.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "• ${category.subtitle}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(categoryAchievements, key = { "ach_${it.id}" }) { achievement ->
                            SamuraiAchievementCard(achievement = achievement)
                        }
                    }
                }
            }
        }
    }

    // Dialog 1: Daftar Tangga Rank (Ladder)
    if (showLadderDialog) {
        RankLadderDialog(
            currentTier = rankProfile.currentTier,
            onTestSwordSlashWithTier = onTestSwordSlashWithTier,
            onDismiss = { showLadderDialog = false }
        )
    }

    // Dialog 2: Atur Variabel Tier & RP
    if (showVariablesDialog) {
        TierVariablesConfigDialog(
            currentSettings = rankSettings,
            customOutcomes = customOutcomes,
            onSave = onSaveRankSettings,
            onDismiss = { showVariablesDialog = false }
        )
    }

    // Dialog 3: Info Reset Season
    if (showSeasonInfoDialog) {
        AlertDialog(
            onDismissRequest = { showSeasonInfoDialog = false },
            title = {
                Text("Sistem Season Bulanan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "1. Reset Otomatis Setiap Bulan:\nSetiap tanggal 1 pada pukul 00:00, musim akan berganti ke bulan baru.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "2. Kecepatan Naik Tier Diselaraskan:\nDengan 45 RP tiap 100% checklist + bonus streak & win, pemain aktif dapat mencapai Platinum/Diamond dalam 1 bulan, sementara Master ke Immortal membutuhkan disiplin tingkat tinggi.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "3. Riwayat Tersimpan Rapi:\nHasil akhir tier dan persentase disiplin setiap season otomatis diarsipkan di tab 'Riwayat Season'.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSeasonInfoDialog = false }) {
                    Text("Mengerti")
                }
            }
        )
    }
}

@Composable
private fun RpLogCard(log: MatchRpLog) {
    val sdf = remember { SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID")) }
    val timeFormatted = remember(log.timestamp) { sdf.format(Date(log.timestamp)) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Gain or Loss Icon Box
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (log.isGain) DoneGreenContainer else SkippedRedContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (log.isGain) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = if (log.isGain) DoneGreen else SkippedRed,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Match #${log.matchNumber} • ${log.gameName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (log.matchResult != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when {
                                            log.matchResult.contains("win", true) || log.matchResult.contains("menang", true) -> WinGoldContainer
                                            log.matchResult.contains("lose", true) || log.matchResult.contains("kalah", true) -> SkippedRedContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = log.matchResult.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        log.matchResult.contains("win", true) || log.matchResult.contains("menang", true) -> WinGold
                                        log.matchResult.contains("lose", true) || log.matchResult.contains("kalah", true) -> SkippedRed
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = log.reason,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 13.sp
                    )

                    Text(
                        text = "$timeFormatted • ${log.compliancePercent}% Kepatuhan",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // RP Delta badge
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (log.isGain) "+${log.rpDelta} RP" else "${log.rpDelta} RP",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (log.isGain) DoneGreen else SkippedRed
                )
                Text(
                    text = "Total: ${log.rpAfter} RP",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SeasonHistoryCard(season: SeasonHistoryItem) {
    val tierColor = IconHelper.parseColor(season.finalTier.colorHex)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (season.isCurrentSeason) 1.5.dp else 0.5.dp,
                color = if (season.isCurrentSeason) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tierColor.copy(alpha = 0.15f))
                        .border(1.dp, tierColor, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconHelper.getIconVector(season.finalTier.iconName),
                        contentDescription = null,
                        tint = tierColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = season.seasonTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (season.isCurrentSeason) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "AKTIF",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Text(
                        text = "Tier: ${season.divisionName} • ${season.finalPoints} RP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tierColor
                    )

                    Text(
                        text = "${season.totalMatches} Match • Rata-rata Disiplin ${season.disciplinePercent}%",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(tierColor.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = season.finalTier.title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = tierColor
                )
            }
        }
    }
}

@Composable
private fun RankLadderDialog(
    currentTier: RankTier,
    onTestSwordSlashWithTier: (RankTier) -> Unit = {},
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Tangga Rank & Tier", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Dapatkan RP dari setiap match dengan kepatuhan tinggi. Semakin tinggi tier Samurai, perolehan RP semakin menantang (multiplier ${RankTier.ASHIGARU.multiplier}x turun hingga ${RankTier.TENNO.multiplier}x) dan penalti pelanggaran semakin besar. Tekan ikon ⚔️ untuk melihat animasi tebasan promosi tier.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                RankTier.values().reversed().forEach { tier ->
                    val color = IconHelper.parseColor(tier.colorHex)
                    val isCurrent = tier == currentTier

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) color.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isCurrent) 1.5.dp else 0.dp,
                                color = if (isCurrent) color else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = IconHelper.getIconVector(tier.iconName),
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = tier.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) color else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${tier.minPoints} - ${if (tier.maxPoints > 5000) "∞" else tier.maxPoints} RP",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Mult: ${tier.multiplier}x",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (tier.multiplier < 1.0) MaterialTheme.colorScheme.primary else DoneGreen
                                    )
                                    Text(
                                        text = "Penalti: -${tier.penaltyDeduction} RP",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SkippedRed
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onDismiss()
                                        onTestSwordSlashWithTier(tier)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FlashOn,
                                        contentDescription = "Uji Tebasan ${tier.title}",
                                        tint = color,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun TierVariablesConfigDialog(
    currentSettings: RankSettings,
    customOutcomes: List<String>,
    onSave: (RankSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var base100 by remember(currentSettings) { mutableStateOf(currentSettings.base100.toString()) }
    var base80 by remember(currentSettings) { mutableStateOf(currentSettings.base80.toString()) }
    var base50 by remember(currentSettings) { mutableStateOf(currentSettings.base50.toString()) }
    var streakBonus by remember(currentSettings) { mutableStateOf(currentSettings.streakBonus.toString()) }

    // Unifikasi semua hasil match: Menang, Kalah, Seri + hasil kustom dalam satu daftar
    val unifiedOutcomes = remember(customOutcomes) {
        val list = mutableListOf("Menang", "Kalah", "Seri")
        customOutcomes.forEach { o ->
            if (!list.contains(o)) list.add(o)
        }
        list
    }

    val outcomeRpMap = remember(currentSettings, unifiedOutcomes) {
        val map = mutableStateMapOf<String, String>()
        unifiedOutcomes.forEach { outcome ->
            val v = when (outcome) {
                "Menang" -> currentSettings.outcomeRpBonusMap["Menang"]
                    ?: currentSettings.outcomeRpBonusMap["WIN"]
                    ?: currentSettings.winBonus
                "Kalah" -> currentSettings.outcomeRpBonusMap["Kalah"]
                    ?: currentSettings.outcomeRpBonusMap["LOSE"]
                    ?: currentSettings.loseBonus
                "Seri" -> currentSettings.outcomeRpBonusMap["Seri"]
                    ?: currentSettings.outcomeRpBonusMap["DRAW"]
                    ?: currentSettings.drawBonus
                else -> currentSettings.outcomeRpBonusMap[outcome] ?: 0
            }
            map[outcome] = v.toString()
        }
        map
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Atur Variabel RP & Tier", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Sesuaikan reward RP per match. Poin yang kamu peroleh juga otomatis dikalikan Multiplier tier Samurai saat ini (1.0x hingga 0.5x di tier Tenno):",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )

                // Section 1: Checklist Disiplin RP
                Text(
                    text = "REWARD KEPATUHAN CHECKLIST",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = base100,
                    onValueChange = { base100 = it },
                    label = { Text("RP 100% Checklist (Disiplin Sempurna)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = base80,
                    onValueChange = { base80 = it },
                    label = { Text("RP Kepatuhan ≥ 80%") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = base50,
                    onValueChange = { base50 = it },
                    label = { Text("RP Kepatuhan ≥ 50%") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = streakBonus,
                    onValueChange = { streakBonus = it },
                    label = { Text("Bonus Streak Per Match (RP)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Section 2: Hasil Match & Kustom (Disatukan dalam satu grup)
                Text(
                    text = "BONUS RP HASIL MATCH & KUSTOM",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Semua hasil match (Menang, Kalah, Seri, dan kustom) disatukan di sini. Cadangan data lamamu tetap 100% aman dan tidak akan rusak:",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )

                unifiedOutcomes.forEach { outcome ->
                    val currentVal = outcomeRpMap[outcome] ?: "0"
                    val labelText = when (outcome) {
                        "Menang" -> "Menang (Win)"
                        "Kalah" -> "Kalah (Lose) • Ketahanan Mental"
                        "Seri" -> "Seri (Draw)"
                        else -> "Hasil: $outcome"
                    }
                    val hintText = when (outcome) {
                        "Menang" -> "Bonus RP jika match menang (default: +8 RP)"
                        "Kalah" -> "Bisa diset angka positif (misal +20 atau +30 RP) untuk ketahanan mental saat kalah!"
                        "Seri" -> "Bonus RP jika match berakhir seri"
                        else -> "Bonus RP khusus untuk hasil \"$outcome\""
                    }

                    OutlinedTextField(
                        value = currentVal,
                        onValueChange = { outcomeRpMap[outcome] = it },
                        label = { Text(labelText) },
                        supportingText = {
                            Text(
                                text = hintText,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val outcomeMap = mutableMapOf<String, Int>()
                outcomeRpMap.forEach { (k, v) ->
                    val intVal = v.trim().toIntOrNull() ?: 0
                    outcomeMap[k] = intVal
                }
                val winVal = outcomeRpMap["Menang"]?.trim()?.toIntOrNull() ?: currentSettings.winBonus
                val loseVal = outcomeRpMap["Kalah"]?.trim()?.toIntOrNull() ?: currentSettings.loseBonus
                val drawVal = outcomeRpMap["Seri"]?.trim()?.toIntOrNull() ?: currentSettings.drawBonus

                // Kompatibilitas 100% dengan backup JSON lama yang menggunakan kode WIN/LOSE/DRAW
                outcomeMap["WIN"] = winVal
                outcomeMap["LOSE"] = loseVal
                outcomeMap["DRAW"] = drawVal
                outcomeMap["Menang"] = winVal
                outcomeMap["Kalah"] = loseVal
                outcomeMap["Seri"] = drawVal

                val newSettings = RankSettings(
                    base100 = base100.trim().toIntOrNull() ?: 45,
                    base80 = base80.trim().toIntOrNull() ?: 30,
                    base50 = base50.trim().toIntOrNull() ?: 10,
                    streakBonus = streakBonus.trim().toIntOrNull() ?: 3,
                    winBonus = winVal,
                    loseBonus = loseVal,
                    drawBonus = drawVal,
                    outcomeRpBonusMap = outcomeMap
                )
                onSave(newSettings)
                onDismiss()
            }) {
                Text("Simpan Variabel", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun SamuraiAchievementCard(achievement: SamuraiAchievement) {
    val isUnlocked = achievement.isUnlocked
    val iconVector = IconHelper.getIconVector(achievement.iconName)
    val progressFraction = if (achievement.targetGoal > 0) {
        (achievement.currentProgress.toFloat() / achievement.targetGoal).coerceIn(0f, 1f)
    } else 0f

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 1.5.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isUnlocked) 1.dp else 0.dp,
                color = if (isUnlocked) WinGold.copy(alpha = 0.35f) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .testTag("card_achievement_${achievement.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon emblem box
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isUnlocked) WinGold.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isUnlocked) WinGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) iconVector else Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (isUnlocked) WinGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Info column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = achievement.titleJapanese,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = achievement.titleRomaji,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isUnlocked) WinGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = achievement.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Progress Bar & Label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (isUnlocked) DoneGreen else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = achievement.progressLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) DoneGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Status Badge
            if (isUnlocked) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DoneGreenContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = DoneGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Diraih",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DoneGreen
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Terkunci",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

