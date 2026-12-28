package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.ui.theme.DrawGray
import com.example.ui.theme.DrawGrayContainer
import com.example.ui.theme.LoseCoral
import com.example.ui.theme.LoseCoralContainer
import com.example.ui.theme.SkippedRed
import com.example.ui.theme.SkippedRedContainer
import com.example.ui.theme.WinGold
import com.example.ui.theme.WinGoldContainer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogMatchSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    sheetState: SheetState,
    games: List<GameGroup>,
    allRules: List<RuleItem>,
    selectedGameId: Long?,
    onSelectGame: (Long) -> Unit,
    ruleSelections: Map<Long, Boolean>,
    onToggleRule: (Long) -> Unit,
    onSetAllDone: () -> Unit,
    onResetRules: () -> Unit,
    matchResult: String?,
    onSelectResult: (String?) -> Unit,
    timestamp: Long,
    onSetTimestamp: (Long) -> Unit,
    notes: String,
    onSetNotes: (String) -> Unit,
    emotionLevel: String? = null,
    onSelectEmotion: (String?) -> Unit = {},
    matchMode: String = "BIASA",
    onSelectMode: (String) -> Unit = {},
    constantCount: String = "",
    onSetConstantCount: (String) -> Unit = {},
    isEditing: Boolean = false,
    editingMatchNumber: Int? = null,
    customOutcomes: List<String> = emptyList(),
    onSubmit: () -> Unit
) {
    if (!isOpen) return

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var ruleToCheck by remember { mutableStateOf<RuleItem?>(null) }

    val currentRules = remember(selectedGameId, allRules) {
        if (selectedGameId != null) {
            allRules.filter { it.gameGroupId == selectedGameId }
        } else {
            emptyList()
        }
    }

    val selectedGame = remember(selectedGameId, games) {
        games.firstOrNull { it.id == selectedGameId }
    }

    val formattedTime = remember(timestamp) {
        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID"))
        sdf.format(Date(timestamp))
    }

    fun openDateTimePicker() {
        try {
            val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    cal.set(Calendar.YEAR, year)
                    cal.set(Calendar.MONTH, month)
                    cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    try {
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                                cal.set(Calendar.MINUTE, minute)
                                onSetTimestamp(cal.timeInMillis)
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            true
                        ).show()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetGesturesEnabled = false, // geser ke bawah tidak menutup sheet
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(48.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isEditing) "Edit Match #${editingMatchNumber ?: ""}" else "Catat Match",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEditing) "Perbarui checklist atau hasil match ini" else "Centang aturan yang sudah kamu lakukan",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Pilih Game (Horizontal Chips)
            Text(
                text = "PILIH KELOMPOK GAME",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (games.isEmpty()) {
                Text(
                    text = "Belum ada kelompok game. Tambahkan di tab Kelola.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                GameFilterRow(
                    games = games,
                    selectedGameId = selectedGameId,
                    onGameSelected = { id ->
                        if (id != null) onSelectGame(id)
                    },
                    showAllOption = false,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Timestamp quick adjust
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .clickable { openDateTimePicker() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Waktu",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Waktu Match: $formattedTime",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Ubah",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Checklist Aturan (Besar & Sekali Ketuk)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CHECKLIST ATURAN MATCH",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSetAllDone()
                        },
                        modifier = Modifier.testTag("btn_check_all_rules")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = DoneGreen
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Semua Dilakukan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DoneGreen
                        )
                    }

                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onResetRules()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (currentRules.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Kelompok game ini belum memiliki aturan.\nKamu bisa menambahkan aturan di tab 'Kelola'.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    var lastGroup: String? = null
                    currentRules.sortedWith(compareBy({ it.groupName ?: "" }, { it.sortOrder })).forEach { rule ->
                        val grp = rule.groupName?.takeIf { it.isNotBlank() }
                        if (grp != null && grp != lastGroup) {
                            Text(text = grp.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        lastGroup = grp
                        val isDone = ruleSelections[rule.id] == true
                        val ruleColor = IconHelper.parseColor(rule.colorHex)
                        val ruleIcon = IconHelper.getIconVector(rule.iconName)

                        val containerColor by animateColorAsState(
                            targetValue = if (isDone) DoneGreenContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            label = "rule_container_color"
                        )

                        val borderColor by animateColorAsState(
                            targetValue = if (isDone) DoneGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            label = "rule_border_color"
                        )

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = containerColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rule_toggle_${rule.id}")
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.2.dp, borderColor, RoundedCornerShape(18.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (!isDone) {
                                        // Posisi awal Dilewati (merah) -> mau diubah menjadi Dilakukan (hijau) -> Beri jeda 10 detik agar sadar & jujur!
                                        ruleToCheck = rule
                                    } else {
                                        onToggleRule(rule.id)
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ruleColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = ruleIcon,
                                            contentDescription = null,
                                            tint = ruleColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Text(
                                        text = rule.title,
                                        fontSize = 14.sp,
                                        fontWeight = if (isDone) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Status Pill Indicator
                                if (isDone) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(DoneGreen)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Dilakukan",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Dilakukan",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(SkippedRedContainer)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dilewati",
                                            tint = SkippedRed,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Dilewati",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = SkippedRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Hasil Match (Fleksibel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "HASIL MATCH (FLEKSIBEL)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                Text(
                    text = "Diatur di tab Ceklist",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchResultOptionChip(
                    label = "Menang",
                    isSelected = matchResult == "WIN",
                    selectedBg = WinGoldContainer,
                    selectedFg = WinGold,
                    onClick = { onSelectResult("WIN") },
                    modifier = Modifier.weight(1f)
                )

                MatchResultOptionChip(
                    label = "Kalah",
                    isSelected = matchResult == "LOSE",
                    selectedBg = LoseCoralContainer,
                    selectedFg = LoseCoral,
                    onClick = { onSelectResult("LOSE") },
                    modifier = Modifier.weight(1f)
                )

                MatchResultOptionChip(
                    label = "Seri",
                    isSelected = matchResult == "DRAW",
                    selectedBg = DrawGrayContainer,
                    selectedFg = DrawGray,
                    onClick = { onSelectResult("DRAW") },
                    modifier = Modifier.weight(1f)
                )

                MatchResultOptionChip(
                    label = "Kosong",
                    isSelected = matchResult == null,
                    selectedBg = MaterialTheme.colorScheme.surfaceVariant,
                    selectedFg = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { onSelectResult(null) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Pilihan Hasil Kustom Tambahan (diatur di ChecklistConfigScreen)
            if (customOutcomes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "HASIL KUSTOM",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    customOutcomes.chunked(3).forEach { rowOutcomes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowOutcomes.forEach { outcome ->
                                val isSelected = matchResult == outcome
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            width = if (isSelected) 1.2.dp else 0.5.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            onSelectResult(if (isSelected) null else outcome)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = outcome,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            // Fill remaining spaces in row if less than 3
                            repeat(3 - rowOutcomes.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Level Emosi: Tanpa Rasa - Medium - Hyper
            Text(
                text = "LEVEL EMOSI",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "TANPA_RASA" to "Tanpa Rasa",
                    "MEDIUM" to "Medium",
                    "HYPER" to "Hyper"
                ).forEach { (value, label) ->
                    val isSelected = emotionLevel == value
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .border(
                                width = if (isSelected) 1.2.dp else 0.5.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectEmotion(value) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "MODE MATCH", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("BIASA" to "Biasa", "KONSTAN" to "Konstan").forEach { (value, label) ->
                    val isSelected = matchMode == value
                    Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(width = if (isSelected) 1.2.dp else 0.5.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp))
                        .clickable { onSelectMode(value) }
                        .padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(text = label, fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            if (matchMode == "KONSTAN") {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = constantCount,
                    onValueChange = onSetConstantCount,
                    label = { Text("Jumlah match tanpa berhenti") },
                    placeholder = { Text("Contoh: 5") },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Catatan Singkat (Opsional)
            OutlinedTextField(
                value = notes,
                onValueChange = onSetNotes,
                label = { Text("Catatan singkat match (opsional)") },
                placeholder = { Text("Contoh: Menang comeback, fokus terjaga") },
                shape = RoundedCornerShape(16.dp),
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_match_notes")
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Action Button (Big & Thumb-friendly)
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSubmit()
                },
                enabled = selectedGameId != null,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_submit_match_log")
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "Simpan Perubahan Match" else "Simpan Catatan Match",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Dialog Jeda 10 Detik Saat Menandai Aturan Menjadi Dilakukan / Centang Hijau (Agar Sadar & Jujur)
    ruleToCheck?.let { targetRule ->
        var secondsLeft by remember(targetRule.id) { mutableStateOf(10) }

        LaunchedEffect(targetRule.id) {
            secondsLeft = 10
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
        }

        AlertDialog(
            onDismissRequest = {
                ruleToCheck = null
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
                        text = "Anda akan menandai aturan ini sebagai DILAKUKAN (Centang Hijau):",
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
                        text = "Apakah Tuan Ciro benar-benar sudah menjalankan aturan ini secara nyata saat match? Jangan sampai Anda mencentangnya hijau padahal tidak dijalani! Ambil jeda 10 detik sejenak untuk sadar dan jujur pada diri sendiri.",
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
                        ruleToCheck = null
                        onToggleRule(ruleId)
                    },
                    enabled = secondsLeft == 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DoneGreen,
                        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (secondsLeft > 0) "Tunggu ($secondsLeft s)" else "Ya, Saya Sudah Melakukannya",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { ruleToCheck = null }
                ) {
                    Text("Batal (Tetap Dilewati)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        )
    }
}

@Composable
private fun MatchResultOptionChip(
    label: String,
    isSelected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isSelected) selectedBg else MaterialTheme.colorScheme.surface
    val fg = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (isSelected) selectedFg.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.2.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = fg
        )
    }
}
