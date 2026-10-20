package com.example.tactical.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tactical.model.PrincipleFailureStat
import com.example.tactical.model.TacticalEvalDetail
import com.example.tactical.model.TacticalPrinciple
import com.example.tactical.model.TacticalRole
import com.example.ui.viewmodel.TacticalTab

@Composable
fun TacticalMainScreen(
    currentTab: TacticalTab,
    onTabSelected: (TacticalTab) -> Unit,
    roles: List<TacticalRole>,
    principles: List<TacticalPrinciple>,
    evalDetails: List<TacticalEvalDetail>,
    failureStats: List<PrincipleFailureStat>,
    correlationStat: com.example.tactical.model.TacticalCorrelationStat,
    selectedRoleId: Long?,
    onSelectRole: (Long?) -> Unit,
    onSaveEval: (roleId: Long, gameName: String, evalMap: Map<Long, Boolean>, matchResult: String, medal: String, deathCount: String, notes: String, heroName: String, complexSituation: String) -> Unit,
    onUpdateEval: (evalId: Long, roleId: Long, gameName: String, evalMap: Map<Long, Boolean>, matchResult: String, medal: String, deathCount: String, notes: String, heroName: String, complexSituation: String) -> Unit,
    onDeleteEval: (Long) -> Unit,
    onAddPrinciple: (roleId: Long, text: String, description: String?) -> Unit,
    onUpdatePrinciple: (TacticalPrinciple) -> Unit,
    onDeletePrinciple: (Long) -> Unit,
    onAddRole: (name: String) -> Unit,
    onUpdateRole: (TacticalRole) -> Unit,
    onDeleteRole: (Long) -> Unit,
    onSwitchToDiscipline: () -> Unit,
    heroPlaybooks: List<com.example.tactical.model.HeroPlaybook> = emptyList(),
    roleLaneNotes: List<com.example.tactical.model.RoleLaneNote> = emptyList(),
    tacticalSituations: List<com.example.tactical.model.TacticalSituation> = emptyList(),
    onAddSituation: (String) -> Unit = {},
    onUpdateSituation: (com.example.tactical.model.TacticalSituation) -> Unit = {},
    onDeleteSituation: (Long) -> Unit = {},
    onSaveHeroPlaybook: (com.example.tactical.model.HeroPlaybook) -> Unit = {},
    onSaveRoleLaneNote: (String, String, String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = currentTab != TacticalTab.EVALUASI) {
        onTabSelected(TacticalTab.EVALUASI)
    }

    Scaffold(
        topBar = {
            TacticalTopBar(onSwitchToDiscipline = onSwitchToDiscipline)
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = currentTab,
                label = "tactical_tab_crossfade"
            ) { tab ->
                when (tab) {
                    TacticalTab.EVALUASI -> {
                        TacticalEvalScreen(
                            roles = roles,
                            principles = principles,
                            evalDetails = evalDetails,
                            failureStats = failureStats,
                            selectedRoleId = selectedRoleId,
                            onSelectRole = onSelectRole,
                            heroes = heroPlaybooks,
                            situations = tacticalSituations,
                            onSaveEval = onSaveEval,
                            onUpdateEval = onUpdateEval,
                            onDeleteEval = onDeleteEval
                        )
                    }

                    TacticalTab.ANALISA -> {
                        TacticalAnalysisScreen(
                            roles = roles,
                            failureStats = failureStats,
                            correlationStat = correlationStat,
                            evalDetails = evalDetails,
                            selectedRoleId = selectedRoleId,
                            onSelectRole = onSelectRole
                        )
                    }

                    TacticalTab.INGATAN -> {
                        TacticalPrinciplesScreen(
                            roles = roles,
                            principles = principles,
                            selectedRoleId = selectedRoleId,
                            onSelectRole = onSelectRole,
                            onAddPrinciple = onAddPrinciple,
                            onUpdatePrinciple = onUpdatePrinciple,
                            onDeletePrinciple = onDeletePrinciple
                        )
                    }

                    TacticalTab.PLAYBOOK -> {
                        TacticalPlaybookScreen(
                            heroes = heroPlaybooks,
                            laneNotes = roleLaneNotes,
                            evalDetails = evalDetails,
                            onSaveHero = onSaveHeroPlaybook,
                            onSaveLaneNote = onSaveRoleLaneNote
                        )
                    }

                    TacticalTab.SETTINGS -> {
                        TacticalSettingsScreen(
                            roles = roles,
                            situations = tacticalSituations,
                            onAddRole = onAddRole,
                            onUpdateRole = onUpdateRole,
                            onDeleteRole = onDeleteRole,
                            onAddSituation = onAddSituation,
                            onUpdateSituation = onUpdateSituation,
                            onDeleteSituation = onDeleteSituation,
                            onSwitchToDiscipline = onSwitchToDiscipline
                        )
                    }
                }
            }

            // Tactical Floating Pill Bottom Navigation
            TacticalFloatingNavBar(
                currentTab = currentTab,
                onTabSelected = onTabSelected,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun TacticalTopBar(
    onSwitchToDiscipline: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Mode Taktis",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                // Badge TAKTIK: Tap untuk beralih kembali ke Mode Disiplin (Simetris dengan badge SAMURAI di Mode Disiplin)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.clickable { onSwitchToDiscipline() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🎯 TAKTIK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "⇄ 侍",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Text(
                text = "Evaluasi blunder & ingatan singkat gameplay",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TacticalFloatingNavBar(
    currentTab: TacticalTab,
    onTabSelected: (TacticalTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = Color.Black.copy(alpha = 0.15f),
                spotColor = Color.Black.copy(alpha = 0.25f)
            ),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TacticalNavItem(
                icon = Icons.Default.Assessment,
                label = "Evaluasi",
                selected = currentTab == TacticalTab.EVALUASI,
                onClick = { onTabSelected(TacticalTab.EVALUASI) }
            )
            TacticalNavItem(
                icon = Icons.Default.BarChart,
                label = "Analisa",
                selected = currentTab == TacticalTab.ANALISA,
                onClick = { onTabSelected(TacticalTab.ANALISA) }
            )
            TacticalNavItem(
                icon = Icons.Default.FormatListNumbered,
                label = "Ingatan",
                selected = currentTab == TacticalTab.INGATAN,
                onClick = { onTabSelected(TacticalTab.INGATAN) }
            )
            TacticalNavItem(
                icon = Icons.Default.MenuBook,
                label = "Playbook",
                selected = currentTab == TacticalTab.PLAYBOOK,
                onClick = { onTabSelected(TacticalTab.PLAYBOOK) }
            )
            TacticalNavItem(
                icon = Icons.Default.Settings,
                label = "Pengaturan",
                selected = currentTab == TacticalTab.SETTINGS,
                onClick = { onTabSelected(TacticalTab.SETTINGS) }
            )
        }
    }
}

@Composable
private fun TacticalNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "nav_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "nav_fg"
    )

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            if (selected) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
        }
    }
}
