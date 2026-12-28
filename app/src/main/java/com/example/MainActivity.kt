package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.FloatingPillNavBar
import com.example.ui.screens.ChecklistConfigScreen
import com.example.ui.screens.LogMatchSheet
import com.example.ui.screens.ManageScreen
import com.example.ui.screens.MatchScreen
import com.example.ui.screens.RankScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.GameCheckTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MatchFilterMode
import com.example.ui.viewmodel.GameHabitViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: GameHabitViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

            GameCheckTheme(darkTheme = isDarkMode) {
                val appMode by viewModel.appMode.collectAsStateWithLifecycle()
                val tacticalTab by viewModel.tacticalTab.collectAsStateWithLifecycle()
                val tacticalRoles by viewModel.tacticalRoles.collectAsStateWithLifecycle()
                val tacticalPrinciples by viewModel.tacticalPrinciples.collectAsStateWithLifecycle()
                val tacticalEvalsDetail by viewModel.tacticalEvalsDetail.collectAsStateWithLifecycle()
                val tacticalFailureStats by viewModel.tacticalFailureStats.collectAsStateWithLifecycle()
                val tacticalCorrelationStat by viewModel.tacticalCorrelationStat.collectAsStateWithLifecycle()
                val selectedTacticalRoleId by viewModel.selectedTacticalRoleId.collectAsStateWithLifecycle()
                val heroPlaybooks by viewModel.allHeroPlaybooks.collectAsStateWithLifecycle()
                val roleLaneNotes by viewModel.allRoleLaneNotes.collectAsStateWithLifecycle()
                val tacticalSituations by viewModel.allTacticalSituations.collectAsStateWithLifecycle()

                val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
                val games by viewModel.gameGroups.collectAsStateWithLifecycle()
                val allRules by viewModel.allRules.collectAsStateWithLifecycle()
                val matches by viewModel.filteredMatches.collectAsStateWithLifecycle()
                val stats by viewModel.stats.collectAsStateWithLifecycle()
                val rankProfile by viewModel.rankProfile.collectAsStateWithLifecycle()
                val rankSettings by viewModel.rankSettings.collectAsStateWithLifecycle()
                val customOutcomes by viewModel.customMatchOutcomes.collectAsStateWithLifecycle()
                val selectedGameId by viewModel.selectedGameFilterId.collectAsStateWithLifecycle()
                val timeRange by viewModel.timeRangeFilter.collectAsStateWithLifecycle()
                val matchFilterMode by viewModel.matchFilterMode.collectAsStateWithLifecycle()

                val isLoggingOpen by viewModel.isLoggingOpen.collectAsStateWithLifecycle()
                val editingMatchDetail by viewModel.editingMatchDetail.collectAsStateWithLifecycle()
                val loggingGameId by viewModel.loggingGameId.collectAsStateWithLifecycle()
                val ruleSelections by viewModel.loggingRuleSelections.collectAsStateWithLifecycle()
                val matchResult by viewModel.loggingResult.collectAsStateWithLifecycle()
                val loggingEmotion by viewModel.loggingEmotion.collectAsStateWithLifecycle()
                val loggingMode by viewModel.loggingMode.collectAsStateWithLifecycle()
                val loggingConstantCount by viewModel.loggingConstantCount.collectAsStateWithLifecycle()
                val loggingTimestamp by viewModel.loggingTimestamp.collectAsStateWithLifecycle()
                val loggingNotes by viewModel.loggingNotes.collectAsStateWithLifecycle()

                val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { it != SheetValue.Hidden })

                // Back press handling: return to Match screen if on another tab
                BackHandler(enabled = currentTab != AppTab.MATCHES) {
                    viewModel.setCurrentTab(AppTab.MATCHES)
                }

                // User Feedback snackbar
                LaunchedEffect(userMessage) {
                    userMessage?.let { msg ->
                        scope.launch {
                            snackbarHostState.showSnackbar(msg)
                            viewModel.dismissUserMessage()
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Crossfade(
                        targetState = appMode,
                        label = "app_mode_crossfade"
                    ) { mode ->
                        when (mode) {
                            com.example.ui.viewmodel.AppMode.DISIPLIN -> {
                                Scaffold(
                                    snackbarHost = { SnackbarHost(snackbarHostState) },
                                    containerColor = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.fillMaxSize()
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        Crossfade(
                                            targetState = currentTab,
                                            label = "tab_crossfade"
                                        ) { tab ->
                                            when (tab) {
                                                AppTab.MATCHES -> {
                                                    MatchScreen(
                                                        matches = matches,
                                                        games = games,
                                                        selectedGameId = selectedGameId,
                                                        onGameSelected = { viewModel.setSelectedGameFilter(it) },
                                                        matchFilterMode = matchFilterMode,
                                                        onMatchFilterModeChanged = { viewModel.setMatchFilterMode(it) },
                                                        onOpenLogMatch = { viewModel.openLogMatchDialog() },
                                                        onEditMatch = { viewModel.openEditMatch(it) },
                                                        onDeleteMatch = { viewModel.deleteMatch(it) },
                                                        isDarkMode = isDarkMode,
                                                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                                                        onSwitchToTactical = { viewModel.setAppMode(com.example.ui.viewmodel.AppMode.TAKTIS) }
                                                    )
                                                }

                                                AppTab.CHECKLIST -> {
                                                    ChecklistConfigScreen(
                                                        games = games,
                                                        allRules = allRules,
                                                        onToggleDefaultDone = { ruleId, isDefaultDone ->
                                                            viewModel.toggleRuleDefaultDone(ruleId, isDefaultDone)
                                                        },
                                                        onAddRule = { gameId, title, icon, color, description, groupName ->
                                                            viewModel.addRuleItem(gameId, title, icon, color, description, groupName)
                                                        },
                                                        onUpdateRule = { viewModel.updateRuleItem(it) },
                                                        onDeleteRule = { viewModel.deleteRuleItem(it) },
                                                        onAddGame = { name, icon, color ->
                                                            viewModel.addGameGroup(name, icon, color)
                                                        },
                                                        onDeleteGame = { viewModel.deleteGameGroup(it) },
                                                        onDeleteAllTemplates = { viewModel.deleteAllPresetTemplates() },
                                                        customOutcomes = customOutcomes,
                                                        onAddCustomOutcome = { viewModel.addCustomMatchOutcome(it) },
                                                        onUpdateCustomOutcome = { old, new -> viewModel.updateCustomMatchOutcome(old, new) },
                                                        onDeleteCustomOutcome = { viewModel.deleteCustomMatchOutcome(it) }
                                                    )
                                                }

                                                AppTab.STATS -> {
                                                    StatsScreen(
                                                        stats = stats,
                                                        games = games,
                                                        selectedGameId = selectedGameId,
                                                        onGameSelected = { viewModel.setSelectedGameFilter(it) },
                                                        timeRange = timeRange,
                                                        onTimeRangeSelected = { viewModel.setTimeRangeFilter(it) }
                                                    )
                                                }

                                                AppTab.RANK -> {
                                                    RankScreen(
                                                        rankProfile = rankProfile,
                                                        rankSettings = rankSettings,
                                                        customOutcomes = customOutcomes,
                                                        onSaveRankSettings = { viewModel.updateRankSettings(it) }
                                                    )
                                                }

                                                AppTab.MANAGE -> {
                                                    ManageScreen(
                                                        games = games,
                                                        isDarkMode = isDarkMode,
                                                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                                                        onAddGame = { name, icon, color -> viewModel.addGameGroup(name, icon, color) },
                                                        onUpdateGame = { viewModel.updateGameGroup(it) },
                                                        onDeleteGame = { viewModel.deleteGameGroup(it) },
                                                        onExportData = { onReady -> viewModel.exportData(onReady) },
                                                        onImportData = { json, overwrite, callback -> viewModel.importData(json, overwrite, callback) },
                                                        onReseedDefaults = { viewModel.reseedDefaults() },
                                                        onDeleteAllTemplates = { viewModel.deleteAllPresetTemplates() }
                                                    )
                                                }
                                            }
                                        }

                                        // Floating Pill Bottom Navigation
                                        FloatingPillNavBar(
                                            currentTab = currentTab,
                                            onTabSelected = { viewModel.setCurrentTab(it) },
                                            modifier = Modifier.align(Alignment.BottomCenter)
                                        )
                                    }
                                }
                            }

                            com.example.ui.viewmodel.AppMode.TAKTIS -> {
                                com.example.tactical.ui.TacticalMainScreen(
                                    currentTab = tacticalTab,
                                    onTabSelected = { viewModel.setTacticalTab(it) },
                                    roles = tacticalRoles,
                                    principles = tacticalPrinciples,
                                    evalDetails = tacticalEvalsDetail,
                                    failureStats = tacticalFailureStats,
                                    correlationStat = tacticalCorrelationStat,
                                    selectedRoleId = selectedTacticalRoleId,
                                    onSelectRole = { viewModel.setSelectedTacticalRole(it) },
                                    onSaveEval = { roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation ->
                                        viewModel.logTacticalEvaluation(roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation)
                                    },
                                    onUpdateEval = { evalId, roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation ->
                                        viewModel.updateTacticalEvaluation(evalId, roleId, gameName, evalMap, matchResult, medal, deathCount, notes, heroName, complexSituation)
                                    },
                                    onDeleteEval = { viewModel.deleteTacticalMatchEval(it) },
                                    onAddPrinciple = { roleId, text, desc ->
                                        viewModel.addTacticalPrinciple(roleId, text, desc)
                                    },
                                    onUpdatePrinciple = { viewModel.updateTacticalPrinciple(it) },
                                    onDeletePrinciple = { viewModel.deleteTacticalPrinciple(it) },
                                    onAddRole = { viewModel.addTacticalRole(it) },
                                    onUpdateRole = { viewModel.updateTacticalRole(it) },
                                    onDeleteRole = { viewModel.deleteTacticalRole(it) },
                                    onSwitchToDiscipline = { viewModel.setAppMode(com.example.ui.viewmodel.AppMode.DISIPLIN) },
                                    heroPlaybooks = heroPlaybooks,
                                    roleLaneNotes = roleLaneNotes,
                                    tacticalSituations = tacticalSituations,
                                    onAddSituation = { viewModel.addTacticalSituation(it) },
                                    onUpdateSituation = { viewModel.updateTacticalSituation(it) },
                                    onDeleteSituation = { viewModel.deleteTacticalSituation(it) },
                                    onSaveHeroPlaybook = { viewModel.updateHeroPlaybook(it) },
                                    onSaveRoleLaneNote = { lane, title, notes ->
                                        viewModel.saveRoleLaneNote(lane, title, notes)
                                    }
                                )
                            }
                        }
                    }

                    // Log Match Modal Bottom Sheet
                    if (isLoggingOpen) {
                        LogMatchSheet(
                            isOpen = isLoggingOpen,
                            onDismiss = { viewModel.closeLogMatchDialog() },
                            sheetState = sheetState,
                            games = games,
                            allRules = allRules,
                            selectedGameId = loggingGameId,
                            onSelectGame = { viewModel.selectLoggingGame(it) },
                            ruleSelections = ruleSelections,
                            onToggleRule = { viewModel.toggleRuleSelection(it) },
                            onSetAllDone = { viewModel.setAllRulesDone() },
                            onResetRules = { viewModel.resetAllRulesSelection() },
                            matchResult = matchResult,
                            onSelectResult = { viewModel.setLoggingResult(it) },
                            timestamp = loggingTimestamp,
                            onSetTimestamp = { viewModel.setLoggingTimestamp(it) },
                            notes = loggingNotes,
                            onSetNotes = { viewModel.setLoggingNotes(it) },
                            emotionLevel = loggingEmotion,
                            onSelectEmotion = { viewModel.setLoggingEmotion(it) },
                            matchMode = loggingMode,
                            onSelectMode = { viewModel.setLoggingMode(it) },
                            constantCount = loggingConstantCount,
                            onSetConstantCount = { viewModel.setLoggingConstantCount(it) },
                            isEditing = editingMatchDetail != null,
                            editingMatchNumber = editingMatchDetail?.matchLog?.matchNumber,
                            customOutcomes = customOutcomes,
                            onSubmit = { viewModel.submitMatchLog() }
                        )
                    }

                    // Tier Up Blazing Fire Celebration Animation Modal
                    val tierUpEvent by viewModel.tierUpEvent.collectAsStateWithLifecycle()
                    tierUpEvent?.let { event ->
                        com.example.ui.components.TierUpFireCelebrationDialog(
                            previousTier = event.previousTier,
                            newTier = event.newTier,
                            onDismiss = { viewModel.dismissTierUpEvent() }
                        )
                    }
                }
            }
        }
    }
}
