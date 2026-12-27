package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MatchDetail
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
import java.util.Date
import java.util.Locale

private val matchDateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID"))

@Composable
fun MatchItemCard(
    matchDetail: MatchDetail,
    onEditMatch: (MatchDetail) -> Unit,
    onDeleteMatch: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "arrow_rotation"
    )

    val game = matchDetail.gameGroup
    val gameColor = remember(game?.colorHex) {
        if (game != null) IconHelper.parseColor(game.colorHex) else null
    } ?: MaterialTheme.colorScheme.primary
    val gameIcon = remember(game?.iconName) {
        if (game != null) IconHelper.getIconVector(game.iconName) else Icons.Default.SportsEsports
    }

    val formattedDate = remember(matchDetail.matchLog.timestamp) {
        synchronized(matchDateFormat) {
            matchDateFormat.format(Date(matchDetail.matchLog.timestamp))
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${matchDetail.matchLog.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Header Row: Game info & Match number + Result Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(gameColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = gameIcon,
                            contentDescription = game?.name ?: "Game",
                            tint = gameColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        // Baris 1: Nama Game penuh + ResultBadge di kanan
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = game?.name ?: "Game Dihapus",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            matchDetail.matchLog.matchResult?.let { result ->
                                Spacer(modifier = Modifier.width(6.dp))
                                ResultBadge(result = result)
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Baris 2: Match #N • Tanggal + Panah Expand di kanan
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Match #${matchDetail.matchLog.matchNumber} • $formattedDate",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Expand details",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .rotate(rotationState)
                                    .size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Adherence Progress Bar & Ratio
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${matchDetail.doneCount}/${matchDetail.totalRules} Aturan Dilakukan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "${matchDetail.compliancePercentage}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (matchDetail.compliancePercentage >= 75) DoneGreen else if (matchDetail.compliancePercentage >= 50) MaterialTheme.colorScheme.primary else SkippedRed
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = {
                    if (matchDetail.totalRules > 0) matchDetail.doneCount.toFloat() / matchDetail.totalRules else 0f
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (matchDetail.compliancePercentage >= 75) DoneGreen else if (matchDetail.compliancePercentage >= 50) MaterialTheme.colorScheme.primary else SkippedRed,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            // Optional Notes snippet
            matchDetail.matchLog.notes?.let { notes ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Catatan: $notes",
                    fontSize = 11.sp,
                    maxLines = if (isExpanded) 5 else 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }

            // Expanded Rule Checklist Section
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )

                    Text(
                        text = "DETAIL STATUS ATURAN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    matchDetail.matchLog.emotionLevel?.let { emotion ->
                        Text(
                            text = "Level Emosi: " + when (emotion) {
                                "TANPA_RASA" -> "Tanpa Rasa"
                                "MEDIUM" -> "Medium"
                                "HYPER" -> "Hyper"
                                else -> emotion
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (matchDetail.matchLog.matchMode == "KONSTAN") {
                        Text(
                            text = "Mode Konstan: ${matchDetail.matchLog.constantCount ?: 0}x tanpa berhenti",
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    matchDetail.ruleStatuses.forEach { item ->
                        val ruleColor = IconHelper.parseColor(item.ruleItem.colorHex)
                        val ruleIcon = IconHelper.getIconVector(item.ruleItem.iconName)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = ruleIcon,
                                    contentDescription = null,
                                    tint = ruleColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = item.ruleItem.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (item.isDone) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(DoneGreenContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Dilakukan",
                                        tint = DoneGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Dilakukan",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DoneGreen
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SkippedRedContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dilewati",
                                        tint = SkippedRed,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Dilewati",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SkippedRed
                                    )
                                }
                            }
                        }
                    }

                    // Action row: Edit & Delete
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onEditMatch(matchDetail) },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("btn_edit_match_${matchDetail.matchLog.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Match",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("delete_match_${matchDetail.matchLog.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Match",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Catatan Match?") },
            text = { Text("Data checklist untuk Match #${matchDetail.matchLog.matchNumber} akan dihapus secara permanen.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMatch(matchDetail.matchLog.id)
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
fun ResultBadge(result: String) {
    val (bgColor, fgColor, text) = when (result) {
        "WIN" -> Triple(WinGoldContainer, WinGold, "MENANG")
        "LOSE" -> Triple(LoseCoralContainer, LoseCoral, "KALAH")
        "DRAW" -> Triple(DrawGrayContainer, DrawGray, "SERI")
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, result)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = fgColor
        )
    }
}
