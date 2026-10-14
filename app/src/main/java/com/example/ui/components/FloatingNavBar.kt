package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AppTab

@Composable
fun FloatingPillNavBar(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(32.dp),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
                .clip(RoundedCornerShape(32.dp))
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavPillItem(
                    tab = AppTab.MATCHES,
                    icon = Icons.Default.FormatListBulleted,
                    label = "Match",
                    isSelected = currentTab == AppTab.MATCHES,
                    onSelect = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTabSelected(AppTab.MATCHES)
                    }
                )

                NavPillItem(
                    tab = AppTab.CHECKLIST,
                    icon = Icons.Default.PlaylistAddCheck,
                    label = "Atur Checklist",
                    isSelected = currentTab == AppTab.CHECKLIST,
                    onSelect = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTabSelected(AppTab.CHECKLIST)
                    }
                )

                NavPillItem(
                    tab = AppTab.STATS,
                    icon = Icons.Default.BarChart,
                    label = "Statistik",
                    isSelected = currentTab == AppTab.STATS,
                    onSelect = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTabSelected(AppTab.STATS)
                    }
                )

                NavPillItem(
                    tab = AppTab.RANK,
                    icon = Icons.Default.EmojiEvents,
                    label = "Rank",
                    isSelected = currentTab == AppTab.RANK,
                    onSelect = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTabSelected(AppTab.RANK)
                    }
                )

                NavPillItem(
                    tab = AppTab.MANAGE,
                    icon = Icons.Default.Settings,
                    label = "Data",
                    isSelected = currentTab == AppTab.MANAGE,
                    onSelect = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTabSelected(AppTab.MANAGE)
                    }
                )
            }
        }
    }
}

@Composable
private fun NavPillItem(
    tab: AppTab,
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_pill_bg"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_pill_fg"
    )

    Row(
        modifier = Modifier
            .testTag("nav_tab_${tab.name.lowercase()}")
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .clickable(onClick = onSelect)
            .padding(horizontal = if (isSelected) 14.dp else 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn() + expandHorizontally(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut() + shrinkHorizontally(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
        ) {
            Text(
                text = label,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}
