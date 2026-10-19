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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tactical.model.PrincipleFailureStat
import com.example.tactical.model.TacticalEvalDetail
import com.example.tactical.model.TacticalPrinciple
import com.example.tactical.model.TacticalRole
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.SkippedRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TacticalEvalScreen(
    roles: List<TacticalRole>,
    principles: List<TacticalPrinciple>,
    evalDetails: List<TacticalEvalDetail>,
    failureStats: List<PrincipleFailureStat>,
    selectedRoleId: Long?,
    onSelectRole: (Long?) -> Unit,
    onSaveEval: (roleId: Long, gameName: String, evalMap: Map<Long, Boolean>, notes: String) -> Unit,
    onDeleteEval: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    // Filter evalDetails and failureStats by selectedRoleId if present
    val filteredEvals = remember(evalDetails, selectedRoleId) {
        if (selectedRoleId == null) evalDetails
        else evalDetails.filter { it.eval.roleId == selectedRoleId }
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
            // Header Section: Role Selector Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pilih Role Analisa:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = "+ Evaluasi Match Baru",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bagian Rekap Frekuensi Kesalahan (Leaderboard Gagal)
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
                                text = "Pola Kesalahan Paling Sering (Blunder)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (filteredFailures.isEmpty()) {
                            Text(
                                text = "Belum ada catatan blunder. Lakukan evaluasi match untuk mulai mendeteksi kesalahan berulang!",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            val maxFail = filteredFailures.maxOfOrNull { it.failCount } ?: 1
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                filteredFailures.take(5).forEachIndexed { idx, stat ->
                                    BlunderBarItem(
                                        rank = idx + 1,
                                        title = stat.principleText,
                                        roleName = stat.roleName,
                                        failCount = stat.failCount,
                                        maxFail = maxFail
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Riwayat Evaluasi Match
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Riwayat Match (${filteredEvals.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (filteredEvals.isEmpty()) {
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
                                text = "Belum ada evaluasi tersimpan",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredEvals, key = { it.eval.id }) { item ->
                    TacticalEvalCard(
                        detail = item,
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
            defaultRoleId = activeRole?.id ?: roles.firstOrNull()?.id ?: 0L,
            onDismiss = { showDialog = false },
            onSave = { roleId, gameName, evalMap, notes ->
                onSaveEval(roleId, gameName, evalMap, notes)
                showDialog = false
            }
        )
    }
}

@Composable
private fun BlunderBarItem(
    rank: Int,
    title: String,
    roleName: String,
    failCount: Int,
    maxFail: Int
) {
    val progress = (failCount.toFloat() / maxFail.coerceAtLeast(1)).coerceIn(0.1f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#$rank",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SkippedRed
                )
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${failCount}x gagal",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SkippedRed
            )
        }

        // Visual progress bar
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
fun TacticalEvalCard(
    detail: TacticalEvalDetail,
    onDelete: () -> Unit
) {
    val dateStr = remember(detail.eval.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        sdf.format(Date(detail.eval.timestamp))
    }

    val failCount = detail.items.count { !it.item.isDone }
    val passCount = detail.items.count { it.item.isDone }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Match #${detail.eval.matchNumber}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = detail.roleName,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = dateStr,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "✅ $passCount",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DoneGreen
                    )
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "❎ $failCount",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkippedRed
                    )

                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                detail.items.forEach { itemWithPrinciple ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (itemWithPrinciple.item.isDone) "✅" else "❎",
                            fontSize = 14.sp
                        )
                        Text(
                            text = itemWithPrinciple.principleText,
                            fontSize = 13.sp,
                            color = if (itemWithPrinciple.item.isDone) MaterialTheme.colorScheme.onSurface
                            else SkippedRed,
                            fontWeight = if (!itemWithPrinciple.item.isDone) FontWeight.SemiBold else FontWeight.Normal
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
        }
    }
}

@Composable
fun TacticalLogDialog(
    roles: List<TacticalRole>,
    principles: List<TacticalPrinciple>,
    defaultRoleId: Long,
    onDismiss: () -> Unit,
    onSave: (roleId: Long, gameName: String, evalMap: Map<Long, Boolean>, notes: String) -> Unit
) {
    var selectedRoleId by remember { mutableStateOf(defaultRoleId) }
    var notes by remember { mutableStateOf("") }

    val rolePrinciples = remember(principles, selectedRoleId) {
        principles.filter { it.roleId == selectedRoleId && !it.isDeleted }
    }

    // Map: PrincipleId -> Boolean (true = Aman ✅, false = Gagal ❎)
    // Default true (Aman)
    val checkStates = remember(rolePrinciples) {
        mutableStateMapOf<Long, Boolean>().apply {
            rolePrinciples.forEach { put(it.id, true) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Evaluasi Match Baru 🎯", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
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

                Divider()

                Text(
                    text = "Ceklist Ingatan Singkat (Tap untuk ubah ✅ / ❎):",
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
                            val isDone = checkStates[item.id] ?: true
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isDone) DoneGreen.copy(alpha = 0.1f) else SkippedRed.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { checkStates[item.id] = !isDone }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.text,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isDone) "✅ Aman" else "❎ Gagal",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDone) DoneGreen else SkippedRed
                                    )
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
                    onSave(selectedRoleId, "Mobile Legends", checkStates.toMap(), notes)
                },
                enabled = rolePrinciples.isNotEmpty()
            ) {
                Text("Simpan Evaluasi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
