package com.example.tactical.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
            // Level 3: Detail Hero Playbook Screen (DO, DON'T, COMBO, ITEM)
            selectedHero != null -> {
                HeroDetailPlaybookScreen(
                    hero = selectedHero!!,
                    onBack = { selectedHero = null },
                    onSave = { updated ->
                        onSaveHero(updated)
                        selectedHero = updated
                    }
                )
            }
            // Level 2: Inside Folder Screen (Catatan Umum Lane + Grid Heroes)
            selectedLane != null -> {
                val currentLane = selectedLane!!
                val currentNote = laneNotes.find { it.roleLane == currentLane.code }
                    ?: RoleLaneNote(roleLane = currentLane.code, title = currentLane.title, generalNotes = "")
                val laneHeroes = heroes.filter { it.roleLane.split(",").map { r -> r.trim().uppercase() }.contains(currentLane.code.uppercase()) }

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
            // Level 1: Daftar 5 Folder Lane
            else -> {
                LaneFoldersOverviewScreen(
                    heroes = heroes,
                    onSelectFolder = { selectedLane = it }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// LEVEL 1: FOLDER OVERVIEW
// -------------------------------------------------------------
@Composable
private fun LaneFoldersOverviewScreen(
    heroes: List<HeroPlaybook>,
    onSelectFolder: (LaneFolder) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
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
                    text = "${heroes.size} Hero Terdata",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Text(
            text = "Pilih folder lane untuk melihat catatan umum dan taktik hero spesifik:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LaneFolder.entries.forEach { lane ->
            val count = heroes.count { it.roleLane.split(",").map { r -> r.trim().uppercase() }.contains(lane.code.uppercase()) }
            val hasNotesCount = heroes.count { 
                it.roleLane.split(",").map { r -> r.trim().uppercase() }.contains(lane.code.uppercase()) && 
                (it.dos.isNotBlank() || it.donts.isNotBlank() || it.combos.isNotBlank() || it.coreItems.isNotBlank())
            }

            FolderCard(
                lane = lane,
                heroCount = count,
                notedCount = hasNotesCount,
                onClick = { onSelectFolder(lane) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(72.dp)) // padding for floating nav bar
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
// LEVEL 2: INSIDE FOLDER (CATATAN UMUM + HERO GRID)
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
    var isEditingGeneralNotes by remember { mutableStateOf(false) }
    var notesText by remember(laneNote.generalNotes) { mutableStateOf(laneNote.generalNotes) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredHeroes = remember(heroes, searchQuery) {
        if (searchQuery.isBlank()) heroes
        else heroes.filter { it.heroName.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Folder Header & Back Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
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

        // Catatan Umum Folder Lane
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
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
                    IconButton(
                        onClick = {
                            if (isEditingGeneralNotes) {
                                onSaveLaneNote(notesText)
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
                }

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
                        text = if (notesText.isNotBlank()) notesText else "Belum ada catatan umum. Tap tombol pensil di atas untuk menulis mindset lane ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (notesText.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Search Bar Hero
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari hero ${lane.title}...", fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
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
                .padding(bottom = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Grid Heroes
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 76.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredHeroes, key = { it.heroId }) { hero ->
                HeroGridItemCard(
                    hero = hero,
                    onClick = { onSelectHero(hero) }
                )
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

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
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
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )

                // Indikator jika sudah ada catatan
                if (hasNotes) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676))
                            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = hero.heroName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// -------------------------------------------------------------
// LEVEL 3: HERO DETAIL PLAYBOOK SCREEN (DO, DON'T, COMBO, ITEMS)
// -------------------------------------------------------------
@Composable
private fun HeroDetailPlaybookScreen(
    hero: HeroPlaybook,
    onBack: () -> Unit,
    onSave: (HeroPlaybook) -> Unit
) {
    val context = LocalContext.current

    var dosText by remember(hero.dos) { mutableStateOf(hero.dos) }
    var dontsText by remember(hero.donts) { mutableStateOf(hero.donts) }
    var combosText by remember(hero.combos) { mutableStateOf(hero.combos) }
    var itemsText by remember(hero.coreItems) { mutableStateOf(hero.coreItems) }

    val hasChanges = dosText != hero.dos || dontsText != hero.donts || combosText != hero.combos || itemsText != hero.coreItems

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            IconButton(onClick = onBack) {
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
                    onSave(
                        hero.copy(
                            dos = dosText,
                            donts = dontsText,
                            combos = combosText,
                            coreItems = itemsText
                        )
                    )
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

        // Hero Info Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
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
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = hero.heroName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "LANE: ${hero.roleLane}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // 1. DO (Wajib Dilakukan)
        TacticInputCard(
            title = "DO (Wajib Dilakukan)",
            iconText = "🟢",
            placeholder = "Contoh: Jaga jarak di belakang tank, poke musuh dengan skill 1, perhatikan minimap...",
            value = dosText,
            onValueChange = { dosText = it },
            accentColor = Color(0xFF00E676)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 2. DON'T (Dilarang / Blunder Keras)
        TacticInputCard(
            title = "DON'T (Dilarang / Blunder)",
            iconText = "🔴",
            placeholder = "Contoh: Jangan face-check semak tanpa skill, jangan buang spell kabur untuk ofensif konyol...",
            value = dontsText,
            onValueChange = { dontsText = it },
            accentColor = Color(0xFFFF5252)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. CARA COMBO SKILL
        TacticInputCard(
            title = "Cara Combo Skill",
            iconText = "⚡",
            placeholder = "Contoh: Skill 2 (dash) -> Skill 1 (slow) -> Ultimate -> Basic Attack spam...",
            value = combosText,
            onValueChange = { combosText = it },
            accentColor = Color(0xFFFFD600)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 4. ITEM WAJIB & COUNTER
        TacticInputCard(
            title = "Item Wajib & Counter",
            iconText = "⚔️",
            placeholder = "Contoh: Core: Demon Hunter Sword + Golden Staff. Counter: Beli Wind of Nature jika musuh assassin physical...",
            value = itemsText,
            onValueChange = { itemsText = it },
            accentColor = Color(0xFF00B0FF)
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun TacticInputCard(
    title: String,
    iconText: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    accentColor: Color
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(text = iconText, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
}
