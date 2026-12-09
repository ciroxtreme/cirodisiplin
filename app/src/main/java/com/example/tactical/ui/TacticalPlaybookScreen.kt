package com.example.tactical.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.rotate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.tactical.model.HeroPlaybook
import com.example.tactical.model.RoleLaneNote

enum class LaneFolder(val code: String, val title: String, val subtitle: String, val colorHex: String, val icon: String) {
    GOLD("GOLD", "Gold Lane", "Marksman / Late Game Carry", "#FFB300", "💰"),
    EXP("EXP", "EXP Lane", "Fighter / Offlaner / Inisiator", "#00E676", "🛡️"),
    MID("MID", "Mid Lane", "Mage / High Burst / Rotator", "#00B0FF", "🔮"),
    ROAM("ROAM", "Roamer", "Tank / Support / Open Map Vision", "#E040FB", "👁️"),
    JUNGLE("JUNGLE", "Jungler", "Assassin / Objective Retri Master", "#FF5252", "⚔️")
}

@Composable
fun TacticalPlaybookScreen(
    heroes: List<HeroPlaybook>,
    laneNotes: List<RoleLaneNote>,
    evalDetails: List<com.example.tactical.model.TacticalEvalDetail> = emptyList(),
    onSaveHero: (HeroPlaybook) -> Unit,
    onSaveLaneNote: (lane: String, title: String, notes: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLane by remember { mutableStateOf<LaneFolder?>(null) }
    var selectedHero by remember { mutableStateOf<HeroPlaybook?>(null) }

    // Back navigation handling
    BackHandler(enabled = selectedHero != null || selectedLane != null) {
        if (selectedHero != null) {
            selectedHero = null
        } else if (selectedLane != null) {
            selectedLane = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            // Level 3: Detail Hero Playbook Screen (Custom Role, Multi-Tags, DO, DON'T, COMBO, ITEM)
            selectedHero != null -> {
                val currentHero = selectedHero!!
                HeroDetailPlaybookScreen(
                    hero = currentHero,
                    allHeroes = heroes,
                    evalDetails = evalDetails,
                    onBack = { selectedHero = null },
                    onSave = { updated ->
                        onSaveHero(updated)
                        selectedHero = updated
                    }
                )
            }
            // Level 2: Inside Folder Screen (Catatan Umum Lane + Tag Filter + Grid Heroes)
            selectedLane != null -> {
                val currentLane = selectedLane!!
                val currentNote = laneNotes.find { it.roleLane == currentLane.code }
                    ?: RoleLaneNote(roleLane = currentLane.code, title = currentLane.title, generalNotes = "")
                val laneHeroes = heroes.filter {
                    it.roleLane.split(",").map { r -> r.trim().uppercase() }.contains(currentLane.code.uppercase())
                }

                LaneFolderDetailScreen(
                    lane = currentLane,
                    laneNote = currentNote,
                    heroes = laneHeroes,
                    onBack = { selectedLane = null },
                    onSelectHero = { selectedHero = it },
                    onSaveLaneNote = { notes ->
                        onSaveLaneNote(currentLane.code, currentLane.title, notes)
                    }
                )
            }
            // Level 1: Daftar 5 Folder Lane + Global Search Bar
            else -> {
                LaneFoldersOverviewScreen(
                    heroes = heroes,
                    onSelectFolder = { selectedLane = it },
                    onSelectHero = { selectedHero = it }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// LEVEL 1: FOLDER OVERVIEW + GLOBAL SEARCH BAR
// -------------------------------------------------------------
@Composable
private fun LaneFoldersOverviewScreen(
    heroes: List<HeroPlaybook>,
    onSelectFolder: (LaneFolder) -> Unit,
    onSelectHero: (HeroPlaybook) -> Unit
) {
    var globalSearchQuery by remember { mutableStateOf("") }

    val searchedHeroes = remember(heroes, globalSearchQuery) {
        if (globalSearchQuery.isBlank()) emptyList()
        else {
            val q = globalSearchQuery.trim().lowercase()
            heroes.filter {
                it.heroName.lowercase().contains(q) || it.tags.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = "📁 Playbook Hero MLBB",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${heroes.size} Hero",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Global Search Bar di Halaman Depan
        OutlinedTextField(
            value = globalSearchQuery,
            onValueChange = { globalSearchQuery = it },
            placeholder = { Text("Cari hero atau tag apa saja...", fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (globalSearchQuery.isNotEmpty()) {
                    IconButton(onClick = { globalSearchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Jika user sedang mencari, tampilkan hasil pencarian hero secara instan
        if (globalSearchQuery.isNotBlank()) {
            Text(
                text = "Hasil Pencarian (${searchedHeroes.size} Hero Ditemukan):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (searchedHeroes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Hero atau tag '$globalSearchQuery' tidak ditemukan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 76.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(searchedHeroes, key = { it.heroId }) { hero ->
                        HeroGridItemCard(
                            hero = hero,
                            onClick = { onSelectHero(hero) }
                        )
                    }
                }
            }
        } else {
            // Tampilan normal: 5 Folder Lane
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Pilih folder lane untuk melihat catatan & hero spesifik:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 14.dp)
                )

                LaneFolder.entries.forEach { lane ->
                    val count = heroes.count {
                        it.roleLane.split(",").map { r -> r.trim().uppercase() }.contains(lane.code.uppercase())
                    }
                    val hasNotesCount = heroes.count {
                        it.roleLane.split(",").map { r -> r.trim().uppercase() }.contains(lane.code.uppercase()) &&
                                (it.dos.isNotBlank() || it.donts.isNotBlank() || it.combos.isNotBlank() || it.coreItems.isNotBlank() || it.tags.isNotBlank())
                    }

                    FolderCard(
                        lane = lane,
                        heroCount = count,
                        notedCount = hasNotesCount,
                        onClick = { onSelectFolder(lane) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(76.dp))
            }
        }
    }
}

@Composable
private fun FolderCard(
    lane: LaneFolder,
    heroCount: Int,
    notedCount: Int,
    onClick: () -> Unit
) {
    val folderColor = remember(lane.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(lane.colorHex))
        } catch (e: Exception) {
            Color(0xFFFFB300)
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(folderColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lane.icon,
                    fontSize = 24.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lane.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = lane.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$heroCount Hero",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = folderColor
                    )
                    if (notedCount > 0) {
                        Text(
                            text = " • $notedCount ada catatan",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = null,
                tint = folderColor.copy(alpha = 0.8f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// LEVEL 2: INSIDE FOLDER (CATATAN UMUM + FILTER TAG FLEKSIBEL + GRID)
// -------------------------------------------------------------
@Composable
private fun LaneFolderDetailScreen(
    lane: LaneFolder,
    laneNote: RoleLaneNote,
    heroes: List<HeroPlaybook>,
    onBack: () -> Unit,
    onSelectHero: (HeroPlaybook) -> Unit,
    onSaveLaneNote: (String) -> Unit
) {
    // Parser pemisah catatan umum dan penjelasan hero
    val delimiter = "\n---PENJELASAN_HERO---\n"
    val initialGeneral = remember(laneNote.generalNotes) {
        if (laneNote.generalNotes.contains(delimiter)) {
            laneNote.generalNotes.substringBefore(delimiter).trim()
        } else {
            laneNote.generalNotes.trim()
        }
    }
    val initialHeroExplanation = remember(laneNote.generalNotes) {
        if (laneNote.generalNotes.contains(delimiter)) {
            laneNote.generalNotes.substringAfter(delimiter).trim()
        } else {
            ""
        }
    }

    var isEditingGeneralNotes by remember { mutableStateOf(false) }
    var isNotesVisible by remember { mutableStateOf(false) } // Default tersembunyi / collapse sesuai permintaan Tuan Ciro
    var notesText by remember(initialGeneral) { mutableStateOf(initialGeneral) }

    var isEditingHeroExplanation by remember { mutableStateOf(false) }
    var isHeroExplanationVisible by remember { mutableStateOf(false) }
    var heroExplanationText by remember(initialHeroExplanation) { mutableStateOf(initialHeroExplanation) }

    fun saveCombinedNotes(updatedGeneral: String, updatedHeroExp: String) {
        val combined = if (updatedHeroExp.isNotBlank()) {
            "${updatedGeneral.trim()}$delimiter${updatedHeroExp.trim()}"
        } else {
            updatedGeneral.trim()
        }
        onSaveLaneNote(combined)
    }

    var selectedTagFilter by remember { mutableStateOf<String?>(null) } // null = Semua Tag
    var localSearchQuery by remember { mutableStateOf("") }

    // Ekstrak seluruh tag unik yang ada di hero-hero lane ini
    val availableTags = remember(heroes) {
        heroes.flatMap { hero ->
            hero.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }.distinct().sorted()
    }

    val filteredHeroes = remember(heroes, selectedTagFilter, localSearchQuery) {
        var list = heroes
        if (selectedTagFilter != null) {
            list = list.filter { hero ->
                hero.tags.split(",").map { it.trim().lowercase() }.contains(selectedTagFilter!!.lowercase())
            }
        }
        if (localSearchQuery.isNotBlank()) {
            val q = localSearchQuery.trim().lowercase()
            list = list.filter { it.heroName.lowercase().contains(q) }
        }
        // Urutkan hero: yang disematkan (isPinned = true) SELALU tampil di posisi paling atas!
        list.sortedWith(compareByDescending<HeroPlaybook> { it.isPinned }.thenBy { it.heroName.lowercase() })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Folder Header & Back Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
            Text(
                text = "${lane.icon} ${lane.title}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "${filteredHeroes.size} Hero",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 76.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. [CATATAN UMUM FOLDER]
        val chevronRotation by animateFloatAsState(
            targetValue = if (isNotesVisible) 180f else 0f,
            label = "lane_notes_chevron"
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .clickable {
                    if (!isEditingGeneralNotes) {
                        isNotesVisible = !isNotesVisible
                    }
                }
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Catatan Umum ${lane.title}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.weight(1f))

                    // Tombol Edit
                    IconButton(
                        onClick = {
                            if (!isNotesVisible) {
                                isNotesVisible = true
                            }
                            if (isEditingGeneralNotes) {
                                saveCombinedNotes(notesText, heroExplanationText)
                            }
                            isEditingGeneralNotes = !isEditingGeneralNotes
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditingGeneralNotes) Icons.Default.Check else Icons.Default.Edit,
                            contentDescription = if (isEditingGeneralNotes) "Selesai" else "Edit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Tombol Toggle Hide / Show Catatan
                    IconButton(
                        onClick = { isNotesVisible = !isNotesVisible },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isNotesVisible) "Sembunyikan Catatan" else "Tampilkan Catatan",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(chevronRotation)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isNotesVisible,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        if (isEditingGeneralNotes) {
                            OutlinedTextField(
                                value = notesText,
                                onValueChange = { notesText = it },
                                label = { Text("Tulis instruksi & prioritas ${lane.title} di sini") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                maxLines = 8,
                                colors = OutlinedTextFieldDefaults.colors()
                            )
                        } else {
                            Text(
                                text = if (notesText.isNotBlank()) notesText else "Belum ada catatan umum. Tap icon pensil di atas untuk menulis mindset lane ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (notesText.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // 1b. [PENJELASAN HERO FOLDER]
        val heroExpChevronRotation by animateFloatAsState(
            targetValue = if (isHeroExplanationVisible) 180f else 0f,
            label = "lane_hero_exp_chevron"
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .clickable {
                    if (!isEditingHeroExplanation) {
                        isHeroExplanationVisible = !isHeroExplanationVisible
                    }
                }
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Penjelasan Hero",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.weight(1f))

                    // Tombol Edit
                    IconButton(
                        onClick = {
                            if (!isHeroExplanationVisible) {
                                isHeroExplanationVisible = true
                            }
                            if (isEditingHeroExplanation) {
                                saveCombinedNotes(notesText, heroExplanationText)
                            }
                            isEditingHeroExplanation = !isEditingHeroExplanation
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditingHeroExplanation) Icons.Default.Check else Icons.Default.Edit,
                            contentDescription = if (isEditingHeroExplanation) "Selesai" else "Edit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Tombol Toggle Hide / Show Penjelasan Hero
                    IconButton(
                        onClick = { isHeroExplanationVisible = !isHeroExplanationVisible },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isHeroExplanationVisible) "Sembunyikan Penjelasan" else "Tampilkan Penjelasan",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(heroExpChevronRotation)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isHeroExplanationVisible,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        if (isEditingHeroExplanation) {
                            OutlinedTextField(
                                value = heroExplanationText,
                                onValueChange = { heroExplanationText = it },
                                label = { Text("Tulis penjelasan & klasifikasi hero di sini") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                maxLines = 10,
                                colors = OutlinedTextFieldDefaults.colors()
                            )
                        } else {
                            Text(
                                text = if (heroExplanationText.isNotBlank()) heroExplanationText else "Belum ada penjelasan hero. Tap icon pensil di atas untuk menulis penjelasan hero ${lane.title}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (heroExplanationText.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // 2. [FILTER TAG FLEKSIBEL]
        if (availableTags.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏷️",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(end = 2.dp)
                )
                // Filter Semua
                FilterChip(
                    selected = selectedTagFilter == null,
                    onClick = { selectedTagFilter = null },
                    label = { Text("Semua (${heroes.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )

                // Daftar Tag Unik
                availableTags.forEach { tag ->
                    val isSelected = selectedTagFilter.equals(tag, ignoreCase = true)
                    val tagCount = heroes.count { it.tags.split(",").map { t -> t.trim().lowercase() }.contains(tag.lowercase()) }

                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedTagFilter = if (isSelected) null else tag
                        },
                        label = { Text("$tag ($tagCount)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }
        }

        // 3. [SEARCH BAR HERO DI DALAM FOLDER]
        OutlinedTextField(
            value = localSearchQuery,
            onValueChange = { localSearchQuery = it },
            placeholder = { Text("Cari hero ${lane.title}...", fontSize = 12.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            trailingIcon = {
                if (localSearchQuery.isNotEmpty()) {
                    IconButton(onClick = { localSearchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        }
        }

        // 4. [GRID HEROES]
        if (filteredHeroes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = "Tidak ada hero yang sesuai filter tag / pencarian.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredHeroes, key = { it.heroId }) { hero ->
                HeroGridItemCard(
                    hero = hero,
                    onClick = { onSelectHero(hero) }
                )
            }
        }
        }
    }
}

@Composable
private fun HeroGridItemCard(
    hero: HeroPlaybook,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val hasNotes = remember(hero) {
        hero.dos.isNotBlank() || hero.donts.isNotBlank() || hero.combos.isNotBlank() || hero.coreItems.isNotBlank()
    }
    val tagsList = remember(hero.tags) {
        hero.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.78f)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(hero.avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = hero.heroName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    }
                },
                error = {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = hero.heroName.take(1),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )

            // Gradient gelap halus di bagian bawah untuk teks nama & tag
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.55f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Badge Sematkan (Pin) di sudut kiri atas
            if (hero.isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "📌",
                        fontSize = 9.sp
                    )
                }
            }

            // Indikator jika ada catatan taktis
            if (hasNotes) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E676))
                        .border(1.5.dp, Color.Black.copy(alpha = 0.5f), CircleShape)
                )
            }

            // Nama Hero + 1 baris Tag Pill berwarna di bagian bawah
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Text(
                    text = hero.heroName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )

                if (tagsList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val firstTag = tagsList.first()
                        val tagColor = remember(firstTag) { getTagPillColor(firstTag) }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = tagColor.copy(alpha = 0.9f),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = firstTag,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                            )
                        }

                        if (tagsList.size > 1) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "+${tagsList.size - 1}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getTagPillColor(tag: String): Color {
    val palette = listOf(
        Color(0xFF00897B), // Teal
        Color(0xFF1E88E5), // Blue
        Color(0xFFE53935), // Red
        Color(0xFF8E24AA), // Purple
        Color(0xFFD81B60), // Pink
        Color(0xFFFB8C00), // Orange
        Color(0xFF43A047), // Green
        Color(0xFF3949AB)  // Indigo
    )
    val idx = (tag.lowercase().hashCode() and 0x7FFFFFFF) % palette.size
    return palette[idx]
}

// -------------------------------------------------------------
// LEVEL 3: HERO DETAIL PLAYBOOK SCREEN (ROLE CUSTOM, MULTI-TAG, 4 CARDS)
// -------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroDetailPlaybookScreen(
    hero: HeroPlaybook,
    allHeroes: List<HeroPlaybook> = emptyList(),
    evalDetails: List<com.example.tactical.model.TacticalEvalDetail> = emptyList(),
    onBack: () -> Unit,
    onSave: (HeroPlaybook) -> Unit
) {
    val context = LocalContext.current

    // State Input Taktis
    var dosText by remember(hero.dos) { mutableStateOf(hero.dos) }
    var dontsText by remember(hero.donts) { mutableStateOf(hero.donts) }
    var combosText by remember(hero.combos) { mutableStateOf(hero.combos) }
    var itemsText by remember(hero.coreItems) { mutableStateOf(hero.coreItems) }

    // Counter Laning States
    var strongList by remember(hero.strongAgainst) {
        mutableStateOf(hero.strongAgainst.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList())
    }
    var strongNotesText by remember(hero.strongAgainstNotes) { mutableStateOf(hero.strongAgainstNotes) }

    var weakList by remember(hero.weakAgainst) {
        mutableStateOf(hero.weakAgainst.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList())
    }
    var weakNotesText by remember(hero.weakAgainstNotes) { mutableStateOf(hero.weakAgainstNotes) }

    // Auto-Reflect (Opsi B): Mendeteksi hero lain yang mencatat hero ini
    // 1. Hero lain yang menyatakan mereka LEMAH lawan hero ini -> otomatis jadi KUAT LAWAN bagi hero ini
    val reflectedStrongHeroes = remember(allHeroes, hero.heroName, strongList) {
        allHeroes.filter { other ->
            !other.heroName.equals(hero.heroName, ignoreCase = true) &&
            other.weakAgainst.split(",").any { it.trim().equals(hero.heroName, ignoreCase = true) } &&
            !strongList.any { it.equals(other.heroName, ignoreCase = true) }
        }
    }

    // 2. Hero lain yang menyatakan mereka KUAT lawan hero ini -> otomatis jadi LEMAH LAWAN bagi hero ini
    val reflectedWeakHeroes = remember(allHeroes, hero.heroName, weakList) {
        allHeroes.filter { other ->
            !other.heroName.equals(hero.heroName, ignoreCase = true) &&
            other.strongAgainst.split(",").any { it.trim().equals(hero.heroName, ignoreCase = true) } &&
            !weakList.any { it.equals(other.heroName, ignoreCase = true) }
        }
    }

    // Atribut Bar Hero (Durability, Offense, CC) - Level 1 s.d. 10
    var durabilityVal by remember(hero.durability) { mutableStateOf(hero.durability.coerceIn(1, 10)) }
    var offenseVal by remember(hero.offense) { mutableStateOf(hero.offense.coerceIn(1, 10)) }
    var ccVal by remember(hero.crowdControl) { mutableStateOf(hero.crowdControl.coerceIn(1, 10)) }

    // Status Sematkan Hero di Paling Atas (Pin)
    var isPinnedVal by remember(hero.isPinned) { mutableStateOf(hero.isPinned) }

    var showStrongHeroPicker by remember { mutableStateOf(false) }
    var showWeakHeroPicker by remember { mutableStateOf(false) }

    // Modal Dialog States for Blunder & Situasi Rumit breakdown
    var showBlunderBreakdown by remember { mutableStateOf(false) }
    var showSituationBreakdown by remember { mutableStateOf(false) }

    // Hitung statistik performa Tuan untuk hero ini secara otomatis
    val heroMatches = remember(evalDetails, hero.heroName) {
        evalDetails.filter { it.eval.heroName.equals(hero.heroName, ignoreCase = true) }
    }
    val totalHeroMatches = heroMatches.size
    val heroWins = heroMatches.count { it.eval.matchResult.equals("MENANG", ignoreCase = true) }
    val heroWinRate = if (totalHeroMatches > 0) (heroWins.toFloat() / totalHeroMatches) * 100f else 0f

    // Hitung frekuensi blunder (hanya status == 0 / blunder nyata)
    val blunderCounts = remember(heroMatches) {
        val map = mutableMapOf<String, Int>()
        heroMatches.forEach { detail ->
            detail.items.forEach { item ->
                if (item.item.status == 0) {
                    map[item.principleText] = (map[item.principleText] ?: 0) + 1
                }
            }
        }
        map.toList().sortedByDescending { it.second }
    }
    val totalBlunders = blunderCounts.sumOf { it.second }

    // Hitung frekuensi situasi rumit
    val situationCounts = remember(heroMatches) {
        val map = mutableMapOf<String, Int>()
        heroMatches.forEach { detail ->
            val sit = detail.eval.complexSituation.trim()
            if (sit.isNotBlank()) {
                map[sit] = (map[sit] ?: 0) + 1
            }
        }
        map.toList().sortedByDescending { it.second }
    }
    val totalSituations = situationCounts.sumOf { it.second }

    // Hitung perolehan medali patch baru untuk hero ini
    val supremeMvpCount = remember(heroMatches) { heroMatches.count { it.eval.medal.equals("SUPREME_MVP", ignoreCase = true) } }
    val mvpCount = remember(heroMatches) { heroMatches.count { it.eval.medal.equals("MVP", ignoreCase = true) } }
    val supremeCount = remember(heroMatches) { heroMatches.count { it.eval.medal.equals("SUPREME", ignoreCase = true) } }
    val goldCount = remember(heroMatches) { heroMatches.count { it.eval.medal.equals("GOLD", ignoreCase = true) } }
    val silverCount = remember(heroMatches) { heroMatches.count { it.eval.medal.equals("SILVER", ignoreCase = true) } }
    val bronzeCount = remember(heroMatches) { heroMatches.count { it.eval.medal.equals("BRONZE", ignoreCase = true) } }

    var showHeroHistoryScreen by remember { mutableStateOf(false) }

    // BackHandler khusus jika sedang membuka Riwayat Match Hero
    BackHandler(enabled = showHeroHistoryScreen) {
        showHeroHistoryScreen = false
    }

    if (showHeroHistoryScreen) {
        HeroMatchHistoryScreen(
            hero = hero,
            matches = heroMatches,
            allHeroes = allHeroes,
            onBack = { showHeroHistoryScreen = false }
        )
        return
    }

    // Dynamic Tags Presets yang pernah dibuat Tuan Ciro di seluruh hero
    val dynamicTagPresets = remember(allHeroes) {
        allHeroes.flatMap { h ->
            h.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }.distinct().sorted()
    }

    // State Multi-Role Lanes yang dipilih Tuan Ciro
    var selectedLanes by remember(hero.roleLane) {
        mutableStateOf(
            hero.roleLane.split(",").map { it.trim().uppercase() }.filter { it.isNotBlank() }.toSet()
        )
    }

    // State Multi-Tags fleksibel
    var tagsList by remember(hero.tags) {
        mutableStateOf(
            hero.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList()
        )
    }
    var newTagInput by remember { mutableStateOf("") }

    val formattedLanes = remember(selectedLanes) {
        if (selectedLanes.isEmpty()) "EXP" else selectedLanes.joinToString(",")
    }
    val formattedTags = remember(tagsList) {
        tagsList.joinToString(",")
    }

    val formattedStrong = remember(strongList) { strongList.joinToString(",") }
    val formattedWeak = remember(weakList) { weakList.joinToString(",") }

    val hasChanges = dosText != hero.dos ||
            dontsText != hero.donts ||
            combosText != hero.combos ||
            itemsText != hero.coreItems ||
            formattedLanes != hero.roleLane ||
            formattedTags != hero.tags ||
            formattedStrong != hero.strongAgainst ||
            strongNotesText != hero.strongAgainstNotes ||
            formattedWeak != hero.weakAgainst ||
            weakNotesText != hero.weakAgainstNotes ||
            durabilityVal != hero.durability ||
            offenseVal != hero.offense ||
            ccVal != hero.crowdControl ||
            isPinnedVal != hero.isPinned

    fun buildUpdatedHero() = hero.copy(
        roleLane = formattedLanes,
        tags = formattedTags,
        strongAgainst = formattedStrong,
        strongAgainstNotes = strongNotesText,
        weakAgainst = formattedWeak,
        weakAgainstNotes = weakNotesText,
        dos = dosText,
        donts = dontsText,
        combos = combosText,
        coreItems = itemsText,
        durability = durabilityVal,
        offense = offenseVal,
        crowdControl = ccVal,
        isPinned = isPinnedVal,
        updatedAt = System.currentTimeMillis()
    )

    // Auto-save debounce setiap kali ada perubahan agar tidak hilang saat keluar/backup
    LaunchedEffect(
        hasChanges,
        dosText, dontsText, combosText, itemsText,
        formattedLanes, formattedTags,
        formattedStrong, strongNotesText,
        formattedWeak, weakNotesText,
        durabilityVal, offenseVal, ccVal, isPinnedVal
    ) {
        if (hasChanges) {
            kotlinx.coroutines.delay(800)
            onSave(buildUpdatedHero())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Action Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            IconButton(onClick = {
                if (hasChanges) onSave(buildUpdatedHero())
                onBack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
            Text(
                text = "Taktik Hero",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    onSave(buildUpdatedHero())
                },
                enabled = hasChanges,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Simpan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Hero Header Profile Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(hero.avatarUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = hero.heroName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = hero.heroName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Tombol Toggle Sematkan Hero (Pin)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPinnedVal) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.clickable { isPinnedVal = !isPinnedVal }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isPinnedVal) "📌 Disematkan" else "📌 Sematkan",
                                    fontSize = 10.sp,
                                    fontWeight = if (isPinnedVal) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isPinnedVal) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "ID Hero: #${hero.heroId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // MLBB Style Attribute Bars (Durability, Daya Serang, Crowd Control)
                    MlbbAttributeBarRow(
                        label = "Durability",
                        value = durabilityVal,
                        onDecrement = { if (durabilityVal > 1) durabilityVal-- },
                        onIncrement = { if (durabilityVal < 10) durabilityVal++ }
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    MlbbAttributeBarRow(
                        label = "Daya Serang",
                        value = offenseVal,
                        onDecrement = { if (offenseVal > 1) offenseVal-- },
                        onIncrement = { if (offenseVal < 10) offenseVal++ }
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    MlbbAttributeBarRow(
                        label = "Efek Crowd Control",
                        value = ccVal,
                        onDecrement = { if (ccVal > 1) ccVal-- },
                        onIncrement = { if (ccVal < 10) ccVal++ }
                    )
                }
            }

            // Stat Bar Performa Hero (Match, WR, Blunder, Rumit)
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Match Count
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("MATCH", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$totalHeroMatches", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Win Rate
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("WIN RATE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val wrColor = if (heroWinRate >= 60f) Color(0xFF00E676) else if (heroWinRate >= 50f) MaterialTheme.colorScheme.primary else Color(0xFFFF5252)
                    Text(
                        if (totalHeroMatches > 0) String.format(java.util.Locale.US, "%.0f%%", heroWinRate) else "-",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = wrColor
                    )
                }

                // Blunder Clickable
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (totalBlunders > 0) Color(0xFFFF5252).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1.2f)
                        .clickable { showBlunderBreakdown = true }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🚨 BLUNDER", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (totalBlunders > 0) Color(0xFFFF5252) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("$totalBlunders kali ℹ️", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (totalBlunders > 0) Color(0xFFFF5252) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Situasi Rumit Clickable
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (totalSituations > 0) Color(0xFFFF9100).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1.3f)
                        .clickable { showSituationBreakdown = true }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⚡ RUMIT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (totalSituations > 0) Color(0xFFFF9100) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("$totalSituations kali ℹ️", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (totalSituations > 0) Color(0xFFFF9100) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Garis Pemisah & Deretan Distribusi Medali Hero
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "DISTRIBUSI MEDALI PATCH BARU",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFFC08A3E)
                )

                val medalList = listOf(
                    Triple("S-MVP", R.drawable.medal_supreme_mvp, supremeMvpCount),
                    Triple("MVP", R.drawable.medal_mvp, mvpCount),
                    Triple("SUPREME", R.drawable.medal_supreme, supremeCount),
                    Triple("GOLD", R.drawable.medal_gold, goldCount),
                    Triple("SILVER", R.drawable.medal_silver, silverCount),
                    Triple("BRONZE", R.drawable.medal_bronze, bronzeCount)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    medalList.forEach { item ->
                        val label = item.first
                        val iconRes = item.second
                        val count = item.third
                        val hasEarned = count > 0

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (hasEarned) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (hasEarned) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$count",
                                    fontSize = 11.sp,
                                    fontWeight = if (hasEarned) FontWeight.ExtraBold else FontWeight.Normal,
                                    color = if (hasEarned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }

                // Tombol Buka Halaman Riwayat Match Khusus Hero
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHeroHistoryScreen = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("📜", fontSize = 13.sp)
                            Text(
                                text = "Riwayat Match ${hero.heroName} ($totalHeroMatches Match)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Buka Riwayat",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // BAGIAN A: PILIH ROLE/LANE MANDIRI (Multi-Select Chip)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🎯 Folder Role Hero Ini (Bisa Pilih > 1)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Centang lane tempat hero ini boleh muncul di folder:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LaneFolder.entries.forEach { lane ->
                        val isChecked = selectedLanes.contains(lane.code)
                        FilterChip(
                            selected = isChecked,
                            onClick = {
                                val updated = selectedLanes.toMutableSet()
                                if (isChecked) {
                                    if (updated.size > 1) updated.remove(lane.code)
                                } else {
                                    updated.add(lane.code)
                                }
                                selectedLanes = updated
                            },
                            label = {
                                Text(
                                    text = "${lane.icon} ${lane.title}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // BAGIAN B: TAG FLEKSIBEL (Multi-Tag Bebas Diedit)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Label,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "🏷️ Tag Hero Fleksibel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Tambahkan label bebas (misal: Tag S, Comfort Pick, Late Game, Anti-CC, dll):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Daftar Tag Aktif
                if (tagsList.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        tagsList.forEachIndexed { index, tag ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.padding(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus Tag",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable {
                                                val updated = tagsList.toMutableList()
                                                updated.removeAt(index)
                                                tagsList = updated
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                // Input Tambah Tag Baru - Desain Rapih dan Anti-Nabrak
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = newTagInput,
                        onValueChange = { newTagInput = it },
                        placeholder = { Text("Tulis tag baru...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors()
                    )

                    Button(
                        onClick = {
                            val trimmed = newTagInput.trim()
                            if (trimmed.isNotBlank() && !tagsList.contains(trimmed)) {
                                val updated = tagsList.toMutableList()
                                updated.add(trimmed)
                                tagsList = updated
                                newTagInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Preset Tag Dinamis dari Seluruh Tag Hero yang Pernah Dibuat
                val unusedPresets = remember(dynamicTagPresets, tagsList) {
                    dynamicTagPresets.filter { !tagsList.contains(it) }
                }
                if (unusedPresets.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("💡 Rekomendasi Tag Preset:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        unusedPresets.forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable {
                                    if (!tagsList.contains(preset)) {
                                        val updated = tagsList.toMutableList()
                                        updated.add(preset)
                                        tagsList = updated
                                    }
                                }
                            ) {
                                Text(
                                    text = "+ $preset",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // BAGIAN MATCHUP COUNTER LANING (KUAT LAWAN & LEMAH LAWAN)
        // 1. KUAT LAWAN (Strong Against)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text("🟢", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Kuat Lawan (Counter)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { showStrongHeroPicker = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676).copy(alpha = 0.2f), contentColor = Color(0xFF00E676))
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pilih Hero", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "Hero yang diunggulkan/mudah dikalahkan oleh ${hero.heroName}:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val hasAnyStrong = strongList.isNotEmpty() || reflectedStrongHeroes.isNotEmpty()
                if (hasAnyStrong) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        // Hero yang di-input manual di hero ini
                        strongList.forEachIndexed { idx, hName ->
                            val matchedHero = allHeroes.find { it.heroName.equals(hName, ignoreCase = true) }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF00E676).copy(alpha = 0.15f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    if (matchedHero != null && matchedHero.avatarUrl.isNotBlank()) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context).data(matchedHero.avatarUrl).crossfade(true).build(),
                                            contentDescription = hName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(20.dp).clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(hName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus",
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable {
                                                val updated = strongList.toMutableList()
                                                updated.removeAt(idx)
                                                strongList = updated
                                            }
                                    )
                                }
                            }
                        }

                        // Hero yang otomatis terdeteksi (Reflected dari Lemah Lawan hero lain)
                        reflectedStrongHeroes.forEach { rHero ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF00E676).copy(alpha = 0.15f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    if (rHero.avatarUrl.isNotBlank()) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context).data(rHero.avatarUrl).crossfade(true).build(),
                                            contentDescription = rHero.heroName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(20.dp).clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        rHero.heroName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = strongNotesText,
                    onValueChange = { strongNotesText = it },
                    placeholder = { Text("Taktik & alasan kuat (misal: poking jarak jauh bikin musuh ga bisa farm)...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // 2. LEMAH LAWAN (Weak Against)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text("🔴", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lemah Lawan (Dicounter)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF5252)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { showWeakHeroPicker = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252).copy(alpha = 0.2f), contentColor = Color(0xFFFF5252))
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pilih Hero", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "Hero yang berbahaya & mencounter ${hero.heroName}:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val hasAnyWeak = weakList.isNotEmpty() || reflectedWeakHeroes.isNotEmpty()
                if (hasAnyWeak) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        // Hero yang di-input manual di hero ini
                        weakList.forEachIndexed { idx, hName ->
                            val matchedHero = allHeroes.find { it.heroName.equals(hName, ignoreCase = true) }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFF5252).copy(alpha = 0.15f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    if (matchedHero != null && matchedHero.avatarUrl.isNotBlank()) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context).data(matchedHero.avatarUrl).crossfade(true).build(),
                                            contentDescription = hName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(20.dp).clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(hName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus",
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable {
                                                val updated = weakList.toMutableList()
                                                updated.removeAt(idx)
                                                weakList = updated
                                            }
                                    )
                                }
                            }
                        }

                        // Hero yang otomatis terdeteksi (Reflected dari Kuat Lawan hero lain)
                        reflectedWeakHeroes.forEach { rHero ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFF5252).copy(alpha = 0.15f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    if (rHero.avatarUrl.isNotBlank()) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context).data(rHero.avatarUrl).crossfade(true).build(),
                                            contentDescription = rHero.heroName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(20.dp).clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        rHero.heroName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = weakNotesText,
                    onValueChange = { weakNotesText = it },
                    placeholder = { Text("Taktik bertahan & mitigasi (misal: freeze lane dekat tower, tunggu gank roamer)...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // BAGIAN C: 4 CARD CATATAN TAKTIS

        // 1. DO (Wajib Dilakukan)
        TacticInputCard(
            title = "DO (Wajib Dilakukan)",
            iconText = "🟢",
            placeholder = "Contoh: Jaga jarak di belakang tank, poke musuh dengan skill 1, perhatikan minimap...",
            value = dosText,
            onValueChange = { dosText = it },
            accentColor = Color(0xFF00E676),
            allowMaximize = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 2. DON'T (Dilarang / Blunder Keras)
        TacticInputCard(
            title = "DON'T (Dilarang / Blunder)",
            iconText = "🔴",
            placeholder = "Contoh: Jangan face-check semak tanpa skill, jangan buang spell kabur untuk ofensif konyol...",
            value = dontsText,
            onValueChange = { dontsText = it },
            accentColor = Color(0xFFFF5252),
            allowMaximize = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. CARA COMBO SKILL
        TacticInputCard(
            title = "Cara Combo Skill",
            iconText = "⚡",
            placeholder = "Contoh: Skill 2 (dash) -> Skill 1 (slow) -> Ultimate -> Basic Attack spam...",
            value = combosText,
            onValueChange = { combosText = it },
            accentColor = Color(0xFFFFD600),
            allowMaximize = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 4. ITEM WAJIB & COUNTER
        TacticInputCard(
            title = "Item Wajib & Counter",
            iconText = "⚔️",
            placeholder = "Contoh: Core: Demon Hunter Sword + Golden Staff. Counter: Beli Wind of Nature jika musuh assassin physical...",
            value = itemsText,
            onValueChange = { itemsText = it },
            accentColor = Color(0xFF00B0FF),
            allowMaximize = true
        )

        Spacer(modifier = Modifier.height(80.dp))
    }

    // Modal Hero Picker Dialog (untuk Kuat Lawan)
    if (showStrongHeroPicker) {
        HeroSelectPickerDialog(
            title = "Pilih Hero (Kuat Lawan)",
            allHeroes = allHeroes.filter { it.heroName != hero.heroName && !strongList.contains(it.heroName) },
            onSelect = { selectedH ->
                val updated = strongList.toMutableList()
                updated.add(selectedH.heroName)
                strongList = updated
                showStrongHeroPicker = false
            },
            onDismiss = { showStrongHeroPicker = false }
        )
    }

    // Modal Hero Picker Dialog (untuk Lemah Lawan)
    if (showWeakHeroPicker) {
        HeroSelectPickerDialog(
            title = "Pilih Hero (Lemah Lawan / Counter)",
            allHeroes = allHeroes.filter { it.heroName != hero.heroName && !weakList.contains(it.heroName) },
            onSelect = { selectedH ->
                val updated = weakList.toMutableList()
                updated.add(selectedH.heroName)
                weakList = updated
                showWeakHeroPicker = false
            },
            onDismiss = { showWeakHeroPicker = false }
        )
    }

    // Modal Dialog Detail Blunder
    if (showBlunderBreakdown) {
        AlertDialog(
            onDismissRequest = { showBlunderBreakdown = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚨 Riwayat Blunder", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("(${hero.heroName})", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                }
            },
            text = {
                if (blunderCounts.isEmpty()) {
                    Text(
                        "Bersih! Belum ada pelanggaran prinsip/blunder saat memakai hero ini.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Text(
                                "Daftar prinsip/disiplin yang paling sering dilanggar:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(blunderCounts) { entry ->
                            val principle = entry.first
                            val count = entry.second
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = principle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFF5252).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "$count x",
                                            color = Color(0xFFFF5252),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBlunderBreakdown = false }) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Modal Dialog Detail Situasi Rumit
    if (showSituationBreakdown) {
        AlertDialog(
            onDismissRequest = { showSituationBreakdown = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚡ Riwayat Situasi Rumit", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("(${hero.heroName})", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                }
            },
            text = {
                if (situationCounts.isEmpty()) {
                    Text(
                        "Aman! Belum ada catatan situasi rumit yang terjadi di match hero ini.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Text(
                                "Kondisi permainan rumit yang tercatat:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(situationCounts) { entry ->
                            val situation = entry.first
                            val count = entry.second
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = situation,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFF9100).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "$count x",
                                            color = Color(0xFFFF9100),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSituationBreakdown = false }) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun HeroSelectPickerDialog(
    title: String,
    allHeroes: List<HeroPlaybook>,
    onSelect: (HeroPlaybook) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(allHeroes, searchQuery) {
        if (searchQuery.isBlank()) allHeroes
        else allHeroes.filter { it.heroName.contains(searchQuery.trim(), ignoreCase = true) }
    }
    val context = androidx.compose.ui.platform.LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama hero...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(10.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.heroId }) { h ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(h) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                SubcomposeAsyncImage(
                                    model = ImageRequest.Builder(context).data(h.avatarUrl).crossfade(true).build(),
                                    contentDescription = h.heroName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(h.heroName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(h.roleLane, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun TacticInputCard(
    title: String,
    iconText: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    accentColor: Color,
    allowMaximize: Boolean = false
) {
    var isMaximized by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(text = iconText, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (allowMaximize) {
                    IconButton(
                        onClick = { isMaximized = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = "Perbesar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 8,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
        }
    }

    if (isMaximized) {
        Dialog(
            onDismissRequest = { isMaximized = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.82f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(text = iconText, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { isMaximized = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup"
                            )
                        }
                    }

                    OutlinedTextField(
                        value = value,
                        onValueChange = onValueChange,
                        placeholder = { Text(placeholder, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { isMaximized = false },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Selesai")
                    }
                }
            }
        }
    }
}

/**
 * Bar Atribut MLBB Interaktif (Durability, Daya Serang, Efek Crowd Control)
 * Sesuai foto referensi Tuan Ciro (Cyan-Blue Bar dengan tombol - dan +)
 */
@Composable
private fun MlbbAttributeBarRow(
    label: String,
    value: Int, // 1 s.d. 10
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = (value.toFloat() / 10f).coerceIn(0.1f, 1.0f)
    val barColor = Color(0xFF00B0FF) // Cyan-Blue khas bar MLBB
    val trackColor = Color(0xFF37474F).copy(alpha = 0.5f) // Gelap transparan

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Kontrol level angka dan tombol plus/minus
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(enabled = value > 1, onClick = onDecrement)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("-", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "$value/10",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )

                Spacer(modifier = Modifier.width(5.dp))

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(enabled = value < 10, onClick = onIncrement)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Progress Bar Horizontal Khas MLBB
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

// -------------------------------------------------------------
// LEVEL 4: HALAMAN RIWAYAT MATCH KHUSUS HERO (HERO MATCH HISTORY)
// -------------------------------------------------------------
@Composable
private fun HeroMatchHistoryScreen(
    hero: HeroPlaybook,
    matches: List<com.example.tactical.model.TacticalEvalDetail>,
    allHeroes: List<HeroPlaybook>,
    onBack: () -> Unit
) {
    val totalMatches = matches.size
    val totalWins = matches.count { it.eval.matchResult.equals("MENANG", ignoreCase = true) }
    val winRate = if (totalMatches > 0) (totalWins.toFloat() / totalMatches) * 100f else 0f
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // Top Bar: Tombol Kembali + Info Hero & Win Rate
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali ke Taktik Hero"
                )
            }

            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(hero.avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = hero.heroName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Riwayat Match: ${hero.heroName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$totalMatches Match • ${String.format(java.util.Locale.US, "%.0f%%", winRate)} WR ($totalWins W - ${totalMatches - totalWins} L)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (matches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🎭",
                        fontSize = 40.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Belum Ada Riwayat Match ${hero.heroName}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Mainkan hero ini dan input evaluasi taktisnya untuk melihat jejak performa di sini.",
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matches, key = { it.eval.id }) { item ->
                    TacticalEvalCard(
                        detail = item,
                        heroes = allHeroes,
                        onEdit = { /* View only from hero playbook */ },
                        onDelete = { /* Protected from hero playbook */ }
                    )
                }
            }
        }
    }
}
