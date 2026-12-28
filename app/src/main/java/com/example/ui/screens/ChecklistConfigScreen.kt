package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.data.model.GameGroup
import com.example.data.model.RuleItem
import com.example.ui.components.GameFilterRow
import com.example.ui.components.IconHelper
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.DoneGreenContainer
import com.example.ui.theme.SkippedRed
import com.example.ui.theme.SkippedRedContainer
import com.example.ui.theme.WinGold

@Composable
fun ChecklistConfigScreen(
    games: List<GameGroup>,
    allRules: List<RuleItem>,
    onToggleDefaultDone: (ruleId: Long, isDefaultDone: Boolean) -> Unit,
    onAddRule: (gameId: Long, title: String, icon: String, color: String, description: String?, groupName: String?) -> Unit,
    onUpdateRule: (RuleItem) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onAddGame: (name: String, icon: String, color: String) -> Unit,
    onDeleteGame: (Long) -> Unit,
    onDeleteAllTemplates: (() -> Unit)? = null,
    customOutcomes: List<String> = emptyList(),
    onAddCustomOutcome: (String) -> Unit = {},
    onUpdateCustomOutcome: (String, String) -> Unit = { _, _ -> },
    onDeleteCustomOutcome: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var selectedGameId by remember(games) {
        mutableStateOf(games.firstOrNull()?.id)
    }

    var showRuleDialog by remember { mutableStateOf(false) }
    var editingRule by remember { mutableStateOf<RuleItem?>(null) }
    var ruleToDelete by remember { mutableStateOf<RuleItem?>(null) }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var showDeleteGameConfirm by remember { mutableStateOf(false) }
    var showDeleteAllTemplatesConfirm by remember { mutableStateOf(false) }
    var expandedNotes by remember { mutableStateOf(setOf<Long>()) }

    var showCustomOutcomeDialog by remember { mutableStateOf(false) }
    var editingCustomOutcome by remember { mutableStateOf<String?>(null) }
    var customOutcomeInput by remember { mutableStateOf("") }
    var ruleToEnableDefault by remember { mutableStateOf<RuleItem?>(null) }

    val selectedGame = remember(selectedGameId, games) {
        games.firstOrNull { it.id == selectedGameId }
    }

    val currentRules = remember(selectedGameId, allRules) {
        if (selectedGameId != null) {
            allRules.filter { it.gameGroupId == selectedGameId }
        } else {
            emptyList()
        }
    }

    val defaultCheckedCount = currentRules.count { it.isDefaultDone }
    val hasPresetTemplates = remember(games) {
        games.any { it.name.equals("Mobile Legends", true) || it.name.equals("Honor of Kings", true) || it.name.equals("PUBG Mobile", true) }
    }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlaylistAddCheck,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Atur Checklist Game",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Pilih nama game dan atur aturan mana yang dicentang secara default",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Horizontal Game Selector Chips
        GameFilterRow(
            games = games,
            selectedGameId = selectedGameId,
            onGameSelected = { id ->
                if (id != null) selectedGameId = id
            },
            showAllOption = false,
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("checklist_config_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedGame == null) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Belum Ada Kelompok Game",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tambahkan nama game baru untuk mulai mengatur checklist.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(onClick = { showAddGameDialog = true }) {
                                Text("+ Tambah Kelompok Game")
                            }
                        }
                    }
                }
            } else {
                // Info Banner for Selected Game
                item {
                    val gameColor = IconHelper.parseColor(selectedGame.colorHex)
                    val gameIcon = IconHelper.getIconVector(selectedGame.iconName)

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = gameColor.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(gameColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = gameIcon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = selectedGame.name,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${currentRules.size} Aturan • $defaultCheckedCount Dicentang Otomatis",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Tombol Hapus Template Game
                                IconButton(
                                    onClick = { showDeleteGameConfirm = true },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                                        .testTag("btn_delete_game_template")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Hapus Template Game Ini",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Tombol + Tambah Aturan
                                IconButton(
                                    onClick = {
                                        editingRule = null
                                        showRuleDialog = true
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(gameColor)
                                        .testTag("btn_add_rule_for_game")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Tambah Aturan",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Section: Rules List with Default Check Switch
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PILIH ATURAN YG OTOMATIS DICENTANG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "Aktifkan switch",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (currentRules.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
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
                                    text = "Game ${selectedGame.name} belum memiliki aturan checklist.\nPilih dari template cepat di bawah atau buat aturan kustom.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    currentRules.groupBy { it.groupName?.takeIf { g -> g.isNotBlank() } }.entries
                        .sortedBy { it.key ?: "" }.forEach { (grp, grpRules) ->
                        if (grp != null) {
                            item(key = "grp_$grp") {
                                Text(text = grp.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    items(grpRules, key = { "rule_${it.id}" }) { rule ->
                        val ruleColor = IconHelper.parseColor(rule.colorHex)
                        val ruleIcon = IconHelper.getIconVector(rule.iconName)

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rule_config_card_${rule.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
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
                                                text = rule.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )

                                            // Status Badge
                                            if (rule.isDefaultDone) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    modifier = Modifier.padding(top = 1.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = DoneGreen,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Text(
                                                        text = "Otomatis dicentang tiap match",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = DoneGreen
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "Dicentang manual saat match",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                    modifier = Modifier.padding(top = 1.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Switch to toggle default checked!
                                    Switch(
                                        checked = rule.isDefaultDone,
                                        onCheckedChange = { checked ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            if (checked) {
                                                // Mau mengaktifkan default centang otomatis -> Beri jeda 10 detik agar sadar dan jujur
                                                ruleToEnableDefault = rule
                                            } else {
                                                onToggleDefaultDone(rule.id, false)
                                            }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = DoneGreen
                                        ),
                                        modifier = Modifier.testTag("switch_default_done_${rule.id}")
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Bottom actions: Note (if description exists), Edit, Delete
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Tombol Catatan hanya muncul jika deskripsi ada
                                    if (!rule.description.isNullOrBlank()) {
                                        val isNoteExpanded = expandedNotes.contains(rule.id)
                                        TextButton(
                                            onClick = {
                                                expandedNotes = if (isNoteExpanded) expandedNotes - rule.id else expandedNotes + rule.id
                                            },
                                            modifier = Modifier.testTag("btn_rule_note_${rule.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Description,
                                                contentDescription = "Catatan Aturan",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isNoteExpanded) "Tutup Catatan" else "Catatan",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = {
                                                editingRule = rule
                                                showRuleDialog = true
                                            }
                                        ) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Edit", fontSize = 11.sp)
                                        }

                                        TextButton(
                                            onClick = { ruleToDelete = rule }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Hapus", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                        }
                                    }
                                }

                                // Tampilan Catatan jika tombol dibuka
                                if (!rule.description.isNullOrBlank() && expandedNotes.contains(rule.id)) {
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Notes,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = rule.description,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                // Opsi Bersihkan Template Bawaan jika masih ada di database
                if (hasPresetTemplates && onDeleteAllTemplates != null) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Template Game Bawaan",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Hapus template bawaan (ML, HoK, PUBG) agar statistik bersih.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = { showDeleteAllTemplatesConfirm = true }
                                ) {
                                    Text(
                                        text = "Hapus Bawaan",
                                        color = MaterialTheme.colorScheme.error,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Bagian Bawah: Atur Hasil Match Kustom (Fleksibel)
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_outcomes_config_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SportsEsports,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Hasil Match (Fleksibel)",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "Label hasil match yang dapat dipilih saat mencatat match",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = {
                                        editingCustomOutcome = null
                                        customOutcomeInput = ""
                                        showCustomOutcomeDialog = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("btn_add_custom_outcome")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tambah", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Keterangan Hasil Standar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Standar:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text("Menang", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = WinGold)
                                Text("•", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("Kalah", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SkippedRed)
                                Text("•", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("Seri", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Text(
                                text = "DAFTAR HASIL KUSTOM (${customOutcomes.size})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (customOutcomes.isEmpty()) {
                                Text(
                                    text = "Belum ada hasil kustom. Ketuk \"+ Tambah\" untuk menambahkan (misal: ⭐ MVP, 🛡️ Lose MVP, 🏳️ Surrender, dll).",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    customOutcomes.forEach { outcome ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = outcome,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = {
                                                        editingCustomOutcome = outcome
                                                        customOutcomeInput = outcome
                                                        showCustomOutcomeDialog = true
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                                }

                                                IconButton(
                                                    onClick = { onDeleteCustomOutcome(outcome) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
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

    // Dialogs
    if (showDeleteGameConfirm && selectedGame != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteGameConfirm = false },
            title = { Text("Hapus Template ${selectedGame.name}?", fontWeight = FontWeight.Bold) },
            text = { Text("Semua aturan checklist dan catatan match untuk template ini akan dihapus permanen agar tidak muncul lagi di statistik.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = selectedGame.id
                        showDeleteGameConfirm = false
                        val remaining = games.filter { it.id != id }
                        selectedGameId = remaining.firstOrNull()?.id
                        onDeleteGame(id)
                    }
                ) {
                    Text("Hapus Template", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteGameConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDeleteAllTemplatesConfirm && onDeleteAllTemplates != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteAllTemplatesConfirm = false },
            title = { Text("Hapus Semua Template Bawaan?", fontWeight = FontWeight.Bold) },
            text = { Text("Template bawaan (Mobile Legends, Honor of Kings, PUBG Mobile) serta data contohnya akan dihapus bersih dari aplikasi.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAllTemplatesConfirm = false
                        onDeleteAllTemplates()
                    }
                ) {
                    Text("Hapus Semua", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllTemplatesConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showRuleDialog && selectedGame != null) {
        RuleItemDialog(
            initialRule = editingRule,
            gameName = selectedGame.name,
            onDismiss = { showRuleDialog = false },
            onSave = { title, icon, color, description, groupName ->
                showRuleDialog = false
                if (editingRule == null) {
                    onAddRule(selectedGame.id, title, icon, color, description, groupName)
                } else {
                    onUpdateRule(editingRule!!.copy(title = title, iconName = icon, colorHex = color, description = description, groupName = groupName))
                }
            }
        )
    }

    if (showAddGameDialog) {
        GameGroupDialog(
            initialGame = null,
            onDismiss = { showAddGameDialog = false },
            onSave = { name, icon, color ->
                showAddGameDialog = false
                onAddGame(name, icon, color)
            }
        )
    }

    ruleToDelete?.let { rule ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { ruleToDelete = null },
            title = { Text("Hapus Aturan?") },
            text = { Text("Aturan \"${rule.title}\" akan dihapus dari game ini. Riwayat match sebelumnya tetap aman.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = rule.id
                        ruleToDelete = null
                        onDeleteRule(id)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { ruleToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showCustomOutcomeDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCustomOutcomeDialog = false },
            title = {
                Text(
                    text = if (editingCustomOutcome == null) "Tambah Hasil Match Kustom" else "Edit Hasil Match Kustom",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Masukkan nama label hasil match (misal: ⭐ MVP, 🛡️ Lose MVP, 🏳️ Surrender, Comeback):",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = customOutcomeInput,
                        onValueChange = { customOutcomeInput = it },
                        placeholder = { Text("Contoh: ⭐ MVP") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = customOutcomeInput.trim()
                        if (trimmed.isNotEmpty()) {
                            if (editingCustomOutcome == null) {
                                onAddCustomOutcome(trimmed)
                            } else {
                                onUpdateCustomOutcome(editingCustomOutcome!!, trimmed)
                            }
                        }
                        showCustomOutcomeDialog = false
                    }
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomOutcomeDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Jeda 10 Detik Saat Mengaktifkan Default Dicentang Otomatis (Agar Sadar & Jujur)
    ruleToEnableDefault?.let { targetRule ->
        var secondsLeft by remember(targetRule.id) { mutableStateOf(10) }

        LaunchedEffect(targetRule.id) {
            secondsLeft = 10
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
        }

        androidx.compose.material3.AlertDialog(
            onDismissRequest = {
                ruleToEnableDefault = null
            },
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(DoneGreen.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint = DoneGreen,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Jeda Sadar & Jujur (10 Detik)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Anda akan mengaktifkan CENTANG OTOMATIS untuk aturan:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"${targetRule.title}\"",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }

                    Text(
                        text = "Apakah Tuan Ciro benar-benar berkomitmen konsisten menjalankan aturan ini di setiap match? Atau jangan-jangan Anda mengotomatiskan centang padahal nanti tidak dijalani? Ambil jeda 10 detik sejenak untuk sadar dan jujur pada diri sendiri.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center
                    )

                    LinearProgressIndicator(
                        progress = { ((10 - secondsLeft) / 10f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (secondsLeft == 0) DoneGreen else SkippedRed,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Text(
                        text = if (secondsLeft > 0) {
                            "⏳ Tunggu $secondsLeft detik untuk merenung..."
                        } else {
                            "✅ Waktu jeda selesai. Silakan pilih:"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (secondsLeft > 0) SkippedRed else DoneGreen,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ruleId = targetRule.id
                        ruleToEnableDefault = null
                        onToggleDefaultDone(ruleId, true)
                    },
                    enabled = secondsLeft == 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DoneGreen,
                        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (secondsLeft > 0) "Tunggu ($secondsLeft s)" else "Ya, Jadikan Otomatis Dicentang",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { ruleToEnableDefault = null }
                ) {
                    Text("Batal (Tetap Manual)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        )
    }
}
