package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameGroup

@Composable
fun GameFilterRow(
    games: List<GameGroup>,
    selectedGameId: Long?,
    onGameSelected: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    showAllOption: Boolean = true
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showAllOption) {
            val isAllSelected = selectedGameId == null
            GameChipItem(
                label = "Semua Game",
                isSelected = isAllSelected,
                icon = {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Semua Game",
                        tint = if (isAllSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                },
                accentColor = MaterialTheme.colorScheme.primary,
                onClick = { onGameSelected(null) },
                testTag = "filter_chip_all_games"
            )
        }

        games.forEach { game ->
            val isSelected = selectedGameId == game.id
            val gameColor = IconHelper.parseColor(game.colorHex)
            GameChipItem(
                label = game.name,
                isSelected = isSelected,
                icon = {
                    Icon(
                        imageVector = IconHelper.getIconVector(game.iconName),
                        contentDescription = game.name,
                        tint = if (isSelected) gameColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                },
                accentColor = gameColor,
                onClick = { onGameSelected(game.id) },
                testTag = "filter_chip_game_${game.id}"
            )
        }
    }
}

@Composable
private fun GameChipItem(
    label: String,
    isSelected: Boolean,
    icon: @Composable () -> Unit,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val backgroundColor = if (isSelected) {
        accentColor.copy(alpha = 0.15f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    val borderColor = if (isSelected) {
        accentColor.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    val textColor = if (isSelected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            icon()
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}
