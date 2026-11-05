package com.example.tactical.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.tactical.model.PrincipleFailureStat
import com.example.tactical.model.TacticalEvalDetail
import com.example.tactical.model.TacticalPrinciple
import com.example.tactical.model.TacticalRole
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.SkippedRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun isSameDay(t1: Long, t2: Long = System.currentTimeMillis()): Boolean {
    val c1 = java.util.Calendar.getInstance().apply { timeInMillis = t1 }
    val c2 = java.util.Calendar.getInstance().apply { timeInMillis = t2 }
    return c1.get(java.util.Calendar.YEAR) == c2.get(java.util.Calendar.YEAR) &&
           c1.get(java.util.Calendar.DAY_OF_YEAR) == c2.get(java.util.Calendar.DAY_OF_YEAR)
}

enum class TacticalFilterMode(val label: String) {
    TODAY("Hari Ini"),
    ALL("Semua")
}

@Composable
fun TacticalEvalScreen(
    roles: List<TacticalRole>,
    principles: List<TacticalPrinciple>,
    evalDetails: List<TacticalEvalDetail>,
    failureStats: List<PrincipleFailureStat>,
    selectedRoleId: Long?,
    onSelectRole: (Long?) -> Unit,
    heroes: List<com.example.tactical.model.HeroPlaybook> = emptyList(),
    situations: List<com.example.tactical.model.TacticalSituation> = emptyList(),
    onSaveEval: (roleId: Long, gameName: String, evalMap: Map<Long, Int>, matchResult: String, medal: String, deathCount: String, notes: String, heroName: String, complexSituation: String) -> Unit,
    onUpdateEval: (evalId: Long, roleId: Long, gameName: String, evalMap: Map<Long, Int>, matchResult: String, medal: String, deathCount: String, notes: String, heroName: String, complexSituation: String) -> Unit,
    onDeleteEval: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingEvalDetail by remember { mutableStateOf<TacticalEvalDetail?>(null) }
    var filterMode by remember { mutableStateOf(TacticalFilterMode.TODAY) }

    // Filter evalDetails by selectedRoleId
    val roleFilteredEvals = remember(evalDetails, selectedRoleId) {
        if (selectedRoleId == null) evalDetails
        else evalDetails.filter { it.eval.roleId == selectedRoleId }
    }

    val todayCount = remember(roleFilteredEvals) {
        roleFilteredEvals.count { isSameDay(it.eval.timestamp) }
    }
    val allCount = roleFilteredEvals.size

    var matchSearchQuery by remember { mutableStateOf("") }

    // Filter evalDetails by TODAY vs ALL & Search Query
    val displayedEvals = remember(roleFilteredEvals, filterMode, matchSearchQuery) {
        val baseList = when (filterMode) {
            TacticalFilterMode.TODAY -> roleFilteredEvals.filter { isSameDay(it.eval.timestamp) }
            TacticalFilterMode.ALL -> roleFilteredEvals
        }
        if (matchSearchQuery.isBlank()) baseList
        else {
            val q = matchSearchQuery.trim().lowercase()
            baseList.filter {
                it.eval.heroName.lowercase().contains(q) ||
                it.eval.complexSituation.lowercase().contains(q) ||
                it.eval.notes.lowercase().contains(q) ||
                it.roleName.lowercase().contains(q)
            }
        }
    }

    val filteredFailures = remember(failureStats, selectedRoleId) {
        val list = if (selectedRoleId == null) failureStats
        else {
            val roleName = roles.find { it.id == selectedRoleId }?.name.orEmpty()
            failureStats.filter { it.roleName.equals(roleName, ignoreCase = true) }
        }
        list.filter { it.failCount > 0 }.sortedByDescending { it.failCount }
    }

    val activeRole = remember(roles, selectedRoleId) {
        roles.find { it.id == selectedRoleId } ?: roles.firstOrNull()
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Section: Search Bar & Role Selector Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Search Bar di Tab Evaluasi
                    OutlinedTextField(
                        value = matchSearchQuery,
                        onValueChange = { matchSearchQuery = it },
                        placeholder = { Text("Cari hero, situasi, atau catatan...", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        trailingIcon = {
                            if (matchSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { matchSearchQuery = "" }) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                        contentDescription = "Hapus",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    Text(
                        text = "PILIH ROLE ANALISA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFFC08A3E) // Champagne Gold MLBBHub
                    )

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
            }

            // Button Evaluasi Match Baru
            item {
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Evaluasi Match Baru",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Evaluasi Match Baru",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Section Riwayat Evaluasi Match dengan Filter Ringan (Hari Ini vs Semua)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (filterMode == TacticalFilterMode.TODAY) "RIWAYAT HARI INI (${displayedEvals.size})" else "SEMUA RIWAYAT MATCH (${displayedEvals.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = Color(0xFFC08A3E) // Champagne Gold MLBBHub
                        )
                    }

                    // Toggle Filter: Hari Ini vs Semua
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isToday = filterMode == TacticalFilterMode.TODAY
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { filterMode = TacticalFilterMode.TODAY }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⚡ Hari Ini ($todayCount)",
                                    fontSize = 12.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val isAll = filterMode == TacticalFilterMode.ALL
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isAll) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { filterMode = TacticalFilterMode.ALL }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📜 Semua ($allCount)",
                                    fontSize = 12.sp,
                                    fontWeight = if (isAll) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isAll) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (displayedEvals.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (filterMode == TacticalFilterMode.TODAY) "Belum ada evaluasi match hari ini" else "Belum ada evaluasi tersimpan",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(displayedEvals, key = { it.eval.id }) { item ->
                    TacticalEvalCard(
                        detail = item,
                        heroes = heroes,
                        onEdit = { editingEvalDetail = item },
                        onDelete = { onDeleteEval(item.eval.id) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        TacticalLogDialog(
            roles = roles,
            principles = principles,
            heroes = heroes,
            situations = situations,
            defaultRoleId = activeRole?.id ?: roles.firstOrNull()?.id ?: 0L,
            onDismiss = { showDialog = false },
            onSave = { roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation ->
                onSaveEval(roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation)
                showDialog = false
            }
        )
    }

    editingEvalDetail?.let { detail ->
        TacticalLogDialog(
            roles = roles,
            principles = principles,
            heroes = heroes,
            situations = situations,
            defaultRoleId = detail.eval.roleId,
            initialEvalDetail = detail,
            onDismiss = { editingEvalDetail = null },
            onSave = { roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation ->
                onUpdateEval(detail.eval.id, roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation)
                editingEvalDetail = null
            }
        )
    }
}

@Composable
fun TacticalEvalCard(
    detail: TacticalEvalDetail,
    heroes: List<com.example.tactical.model.HeroPlaybook> = emptyList(),
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "eval_card_arrow"
    )

    val dateStr = remember(detail.eval.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        sdf.format(Date(detail.eval.timestamp))
    }

    val failCount = detail.items.count { it.item.status == 0 }
    val passCount = detail.items.count { it.item.status == 1 }
    val naCount = detail.items.count { it.item.status == 2 }

    val isWin = detail.eval.matchResult == "MENANG"
    val accentColor = if (isWin) Color(0xFF10B981) else Color(0xFFEF4444)

    // Deteksi Ikon Lane Berdasarkan Nama Role
    val laneIconRes = remember(detail.roleName) {
        val r = detail.roleName.lowercase()
        when {
            r.contains("roam") -> R.drawable.ic_lane_roam
            r.contains("jung") -> R.drawable.ic_lane_jungle
            r.contains("mid") -> R.drawable.ic_lane_mid
            r.contains("exp") -> R.drawable.ic_lane_exp
            r.contains("gold") -> R.drawable.ic_lane_gold
            else -> null
        }
    }

    // Cari avatar hero yang cocok jika ada nama hero
    val playedHeroName = detail.eval.heroName.trim()
    val matchedHero = remember(playedHeroName, heroes) {
        if (playedHeroName.isBlank()) null
        else heroes.firstOrNull { it.heroName.equals(playedHeroName, ignoreCase = true) }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Model 2: Bilah Aksen Kiri (Left Accent Strip 4.5dp)
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Baris 1: Ikon Lane + MATCH #X + Tanggal & Checklist Counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Ikon Lane Geometris MLBB
                        if (laneIconRes != null) {
                            Image(
                                painter = painterResource(id = laneIconRes),
                                contentDescription = detail.roleName,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Text(
                            text = "MATCH #${detail.eval.matchNumber}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = Color(0xFFC08A3E) // Champagne Gold MLBBHub
                        )
                        Text(
                            text = "•  $dateStr",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DoneGreen.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DoneGreen.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "✓ $passCount",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DoneGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (failCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SkippedRed.copy(alpha = 0.12f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SkippedRed.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "✕ $failCount",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SkippedRed,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { isExpanded = !isExpanded },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Sembunyikan detail" else "Tampilkan detail",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .rotate(rotationState)
                                    .size(22.dp)
                            )
                        }
                    }
                }

                // Baris 2: Micro-Pills Status (Menang/Kalah + Medali 6 Kasta + KDA)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Badge Menang / Kalah
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accentColor.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = if (isWin) "✓ MENANG" else "✕ KALAH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    // Badge Medali Patch Baru dengan Ikon Asli
                    val medalInfo = when (detail.eval.medal) {
                        "SUPREME_MVP" -> Triple("S-MVP", R.drawable.medal_supreme_mvp, Color(0xFF8B5CF6))
                        "MVP" -> Triple("MVP", R.drawable.medal_mvp, Color(0xFFF59E0B))
                        "SUPREME" -> Triple("SUPREME", R.drawable.medal_supreme, Color(0xFF8B5CF6))
                        "GOLD" -> Triple("GOLD", R.drawable.medal_gold, Color(0xFFD97706))
                        "SILVER" -> Triple("SILVER", R.drawable.medal_silver, Color(0xFF94A3B8))
                        else -> Triple("BRONZE", R.drawable.medal_bronze, Color(0xFFB45309))
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = medalInfo.third.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, medalInfo.third.copy(alpha = 0.3f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Image(
                                painter = painterResource(id = medalInfo.second),
                                contentDescription = medalInfo.first,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = medalInfo.first,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = medalInfo.third
                            )
                        }
                    }

                    // Badge KDA
                    val kdaText = detail.eval.deathCount.let {
                        if (it.contains("kda", ignoreCase = true)) it.uppercase()
                        else "$it KDA"
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "⚔️ $kdaText",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Baris 3: Hero yang Dimainkan (Avatar Bulat 22dp + Nama) & Situasi Rumit
                val playedHero = detail.eval.heroName
                val complexSit = detail.eval.complexSituation
                if (playedHero.isNotBlank() || complexSit.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (playedHero.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 2.dp, bottom = 2.dp)
                                ) {
                                    val avatarUrl = matchedHero?.avatarUrl.orEmpty()
                                    if (avatarUrl.isNotBlank()) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(avatarUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = playedHero,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Text(
                                            text = "🎭",
                                            fontSize = 11.sp
                                        )
                                    }

                                    Text(
                                        text = playedHero,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        if (complexSit.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = "⚡ $complexSit",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Bagian Detail Informasi yang Disembunyikan (Collapsible)
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Text(
                            text = "DETAIL EVALUASI ATURAN TAKTIS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            detail.items.forEach { itemWithPrinciple ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val statusIcon = when (itemWithPrinciple.item.status) {
                                        1 -> "✅"
                                        0 -> "❎"
                                        else -> "➖"
                                    }
                                    val statusColor = when (itemWithPrinciple.item.status) {
                                        1 -> MaterialTheme.colorScheme.onSurface
                                        0 -> SkippedRed
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    }
                                    val isBlunder = (itemWithPrinciple.item.status == 0)

                                    Text(
                                        text = statusIcon,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(top = 1.dp)
                                    )
                                    Text(
                                        text = if (itemWithPrinciple.item.status == 2) "${itemWithPrinciple.principleText} (N/A)" else itemWithPrinciple.principleText,
                                        fontSize = 12.sp,
                                        color = statusColor,
                                        fontWeight = if (isBlunder) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (detail.eval.notes.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Catatan: ${detail.eval.notes}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        // Baris Aksi Edit & Hapus
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onEdit,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Edit Match",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Hapus Match",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Catatan Match #${detail.eval.matchNumber}?", fontWeight = FontWeight.Bold) },
            text = { Text("Evaluasi match taktis ini akan dihapus secara permanen dari riwayat dan statistik.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun TacticalLogDialog(
    roles: List<TacticalRole>,
    principles: List<TacticalPrinciple>,
    defaultRoleId: Long,
    heroes: List<com.example.tactical.model.HeroPlaybook> = emptyList(),
    situations: List<com.example.tactical.model.TacticalSituation> = emptyList(),
    initialEvalDetail: TacticalEvalDetail? = null,
    onDismiss: () -> Unit,
    onSave: (roleId: Long, gameName: String, evalMap: Map<Long, Int>, matchResult: String, medal: String, deathCount: String, notes: String, heroName: String, complexSituation: String) -> Unit
) {
    val isEdit = initialEvalDetail != null
    var selectedRoleId by remember { mutableStateOf(initialEvalDetail?.eval?.roleId ?: defaultRoleId) }
    var selectedHero by remember { mutableStateOf(initialEvalDetail?.eval?.heroName.orEmpty()) }
    var selectedSituation by remember { mutableStateOf(initialEvalDetail?.eval?.complexSituation.orEmpty()) }
    var selectedResult by remember { mutableStateOf(initialEvalDetail?.eval?.matchResult ?: "MENANG") }
    var selectedMedal by remember { mutableStateOf(initialEvalDetail?.eval?.medal ?: "GOLD") }
    var selectedDeath by remember { mutableStateOf(initialEvalDetail?.eval?.deathCount ?: "≥ 2") }
    var notes by remember { mutableStateOf(initialEvalDetail?.eval?.notes.orEmpty()) }

    // Input KDA manual (Kill, Death, Assist)
    var killInput by remember { mutableStateOf("") }
    var deathInput by remember { mutableStateOf("") }
    var assistInput by remember { mutableStateOf("") }
    var kdaInsight by remember { mutableStateOf<String?>(null) }

    // Set item yang sedang di-expand penjelasannya
    val expandedPrincipleMap = remember { mutableStateMapOf<Long, Boolean>() }

    val rolePrinciples = remember(principles, selectedRoleId) {
        principles.filter { it.roleId == selectedRoleId && !it.isDeleted }
    }

    // Map: PrincipleId -> Status (1 = Aman ✅, 0 = Gagal/Blunder ❎, 2 = N/A Abaikan ➖)
    val checkStates = remember(rolePrinciples, initialEvalDetail) {
        mutableStateMapOf<Long, Int>().apply {
            if (initialEvalDetail != null) {
                val existingMap = initialEvalDetail.items.associate { it.item.principleId to it.item.status }
                rolePrinciples.forEach { put(it.id, existingMap[it.id] ?: 1) }
            } else {
                rolePrinciples.forEach { put(it.id, 1) }
            }
        }
    }

    // Hitung otomatis saat K/D/A diinput
    fun calculateKdaAuto() {
        val k = killInput.toIntOrNull()
        val d = deathInput.toIntOrNull()
        val a = assistInput.toIntOrNull()
        if (k != null && d != null && a != null) {
            val ratio = (k + a).toFloat() / maxOf(1, d).toFloat()
            val ratioStr = String.format(Locale.US, "%.1f", ratio)
            if (ratio >= 2.5f || d <= 2) {
                selectedDeath = "≥ 2"
                kdaInsight = "KDA $ratioStr (K:$k D:$d A:$a) - Kontribusi tim tinggi & rotasi solid! ⚔️"
            } else if (ratio >= 1.5f) {
                selectedDeath = "2"
                kdaInsight = "KDA $ratioStr (K:$k D:$d A:$a) - Pertukaran seimbang, masih batas aman."
            } else {
                selectedDeath = "≤ 1"
                kdaInsight = "KDA $ratioStr (K:$k D:$d A:$a) - Sering ter-pickoff, evaluasi positioning! 💀"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEdit) "Edit Match #${initialEvalDetail?.eval?.matchNumber} ✏️" else "Evaluasi Match Baru 🎯",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pilih Role
                Text(text = "Role Kamu di Match Ini:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(roles) { role ->
                        val isSelected = role.id == selectedRoleId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { selectedRoleId = role.id }
                        ) {
                            Text(
                                text = role.name,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Pilih Hero (Mode Instant Search - Cepat & Praktis)
                var heroSearchQuery by remember { mutableStateOf("") }
                val filteredHeroes = remember(heroes, heroSearchQuery) {
                    if (heroSearchQuery.isBlank()) heroes.take(8)
                    else heroes.filter { it.heroName.contains(heroSearchQuery.trim(), ignoreCase = true) }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hero Dimainkan (Opsional):",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selectedHero.isNotBlank()) {
                            Text(
                                text = "Terpilih: $selectedHero (Hapus)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable { selectedHero = "" }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = heroSearchQuery,
                        onValueChange = { heroSearchQuery = it },
                        placeholder = { Text("Ketik nama hero (misal: Claude, Miya)...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    if (filteredHeroes.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(filteredHeroes, key = { it.heroId }) { h ->
                                val isHeroSelected = selectedHero.equals(h.heroName, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isHeroSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.clickable {
                                        selectedHero = if (isHeroSelected) "" else h.heroName
                                    }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = h.heroName,
                                            fontSize = 11.sp,
                                            fontWeight = if (isHeroSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isHeroSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Pilih Situasi Rumit (Picker Singkat)
                if (situations.isNotEmpty()) {
                    Text(text = "Situasi Rumit (Opsional):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(situations, key = { "eval_sit_${it.id}" }) { sit ->
                            val isSitSelected = selectedSituation.equals(sit.title, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSitSelected) Color(0xFFFF9100).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.clickable {
                                    selectedSituation = if (isSitSelected) "" else sit.title
                                }
                            ) {
                                Text(
                                    text = "⚡ ${sit.title}",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSitSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSitSelected) Color(0xFFFF9100) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Hasil Match & Medali (Chip Cepat)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("MENANG" to "⚔️ Menang", "KALAH" to "💀 Kalah").forEach { (resKey, resLabel) ->
                        val isSelected = selectedResult == resKey
                        val activeColor = if (resKey == "MENANG") DoneGreen else SkippedRed
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) activeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedResult = resKey }
                        ) {
                            Text(
                                text = resLabel,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Pilihan Medali (6 Kasta Patch Baru Moonton)
                Text(text = "Raihan Medali:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val medalRow1 = listOf(
                    Triple("SUPREME_MVP", "S-MVP", R.drawable.medal_supreme_mvp),
                    Triple("MVP", "MVP", R.drawable.medal_mvp),
                    Triple("SUPREME", "SUPREME", R.drawable.medal_supreme)
                )
                val medalRow2 = listOf(
                    Triple("GOLD", "GOLD", R.drawable.medal_gold),
                    Triple("SILVER", "SILVER", R.drawable.medal_silver),
                    Triple("BRONZE", "BRONZE", R.drawable.medal_bronze)
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(medalRow1, medalRow2).forEach { rowMedals ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (item in rowMedals) {
                                val medKey = item.first
                                val medLabel = item.second
                                val iconRes = item.third
                                val isSelected = selectedMedal == medKey
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedMedal = medKey }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = iconRes),
                                            contentDescription = medLabel,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = medLabel,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Kalkulator K/D/A Otomatis & Pilihan KDA
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Kalkulator KDA (Ketik Kill, Death, Assist):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = killInput,
                                onValueChange = {
                                    killInput = it.filter { char -> char.isDigit() }
                                    calculateKdaAuto()
                                },
                                label = { Text("Kill", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = deathInput,
                                onValueChange = {
                                    deathInput = it.filter { char -> char.isDigit() }
                                    calculateKdaAuto()
                                },
                                label = { Text("Death", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = assistInput,
                                onValueChange = {
                                    assistInput = it.filter { char -> char.isDigit() }
                                    calculateKdaAuto()
                                },
                                label = { Text("Assist", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                        }

                        if (!kdaInsight.isNullOrBlank()) {
                            Text(
                                text = kdaInsight!!,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedDeath == "≥ 2") DoneGreen else if (selectedDeath == "2") MaterialTheme.colorScheme.primary else SkippedRed
                            )
                        }

                        // Chip KDA Tier Cepat
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("≥ 2" to "≥ 2 KDA", "2" to "2 KDA", "≤ 1" to "≤ 1 KDA").forEach { (kdaKey, kdaLabel) ->
                                val isSelected = selectedDeath == kdaKey
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedDeath = kdaKey }
                                ) {
                                    Text(
                                        text = kdaLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Divider()

                Text(
                    text = "Ceklist Ingatan Singkat (Tap untuk ubah ✅ Aman / ❎ Blunder / ➖ N/A):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (rolePrinciples.isEmpty()) {
                    Text(
                        text = "Belum ada poin ingatan singkat untuk role ini. Kamu bisa menambahkannya di tab 'Ingatan Singkat'.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rolePrinciples.forEach { item ->
                            val currentStatus = checkStates[item.id] ?: 1 // 1 = Done, 0 = Blunder, 2 = N/A
                            val hasDesc = !item.description.isNullOrBlank()
                            val isItemExpanded = expandedPrincipleMap[item.id] == true

                            // Siklus 3 Status: 1 (Done) -> 0 (Blunder) -> 2 (N/A) -> 1 (Done)
                            val nextStatus = when (currentStatus) {
                                1 -> 0
                                0 -> 2
                                else -> 1
                            }

                            val cardBgColor = when (currentStatus) {
                                1 -> DoneGreen.copy(alpha = 0.1f)
                                0 -> SkippedRed.copy(alpha = 0.12f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }

                            val statusLabel = when (currentStatus) {
                                1 -> "✅ Aman"
                                0 -> "❎ Gagal"
                                else -> "➖ N/A (Abaikan)"
                            }

                            val statusColor = when (currentStatus) {
                                1 -> DoneGreen
                                0 -> SkippedRed
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = cardBgColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { checkStates[item.id] = nextStatus }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = item.text,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (currentStatus == 2) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )

                                            // Ikon Catatan / Info Deskripsi
                                            if (hasDesc) {
                                                IconButton(
                                                    onClick = {
                                                        expandedPrincipleMap[item.id] = !isItemExpanded
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Description,
                                                        contentDescription = "Lihat Catatan",
                                                        tint = if (isItemExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = statusLabel,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor
                                        )
                                    }

                                    // Accordion Turun ke Bawah (Deskripsi)
                                    AnimatedVisibility(
                                        visible = isItemExpanded && hasDesc,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp)
                                        ) {
                                            Text(
                                                text = item.description.orEmpty(),
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Tambahan (Opsional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedRoleId, "Mobile Legends", checkStates.toMap(), selectedResult, selectedMedal, selectedDeath, notes, selectedHero, selectedSituation)
                },
                enabled = rolePrinciples.isNotEmpty()
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan Evaluasi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
