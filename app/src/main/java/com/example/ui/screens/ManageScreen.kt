package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameGroup
import com.example.ui.components.IconHelper
import com.example.ui.theme.DoneGreen
import com.example.ui.theme.DoneGreenContainer
import com.example.util.ApkExtractorHelper
import com.example.util.ExtractedApkResult
import com.example.sync.AutoBackupManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ManageScreen(
    games: List<GameGroup>,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onAddGame: (name: String, icon: String, color: String) -> Unit,
    onUpdateGame: (GameGroup) -> Unit,
    onDeleteGame: (Long) -> Unit,
    onExportData: (onReady: (String) -> Unit) -> Unit,
    onImportData: (json: String, overwrite: Boolean, onResult: (Boolean, String) -> Unit) -> Unit,
    onReseedDefaults: () -> Unit,
    onDeleteAllTemplates: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Dialog states
    var showGameDialog by remember { mutableStateOf(false) }
    var editingGame by remember { mutableStateOf<GameGroup?>(null) }
    var gameToDelete by remember { mutableStateOf<GameGroup?>(null) }

    var showReseedConfirm by remember { mutableStateOf(false) }
    var showDeleteAllTemplatesConfirm by remember { mutableStateOf(false) }

    var extractedApk by remember { mutableStateOf<ExtractedApkResult?>(null) }
    var isProcessingApk by remember { mutableStateOf(false) }
    var apkStatusMessage by remember { mutableStateOf<String?>(null) }

    // Launcher for user to pick their own folder via SAF (Storage Access Framework)
    val customFolderApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingApk = true
                apkStatusMessage = "Menyimpan file ke folder yang kamu pilih..."
                val result = withContext(Dispatchers.IO) {
                    ApkExtractorHelper.writeApkToUri(context, uri)
                }
                isProcessingApk = false
                if (result != null) {
                    extractedApk = result
                    apkStatusMessage = "Sukses! File GameCheck.apk tersimpan di folder pilihanmu."
                    Toast.makeText(context, "File APK berhasil disimpan!", Toast.LENGTH_SHORT).show()
                } else {
                    apkStatusMessage = "Gagal menulis file ke folder yang dipilih. Coba pilih folder lain."
                }
            }
        }
    }

    // Launcher untuk menyimpan file backup kustom .cirodisiplin ke folder pilihan user via SAF
    val saveCiroBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            onExportData { json ->
                scope.launch(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Berkas cadangan .cirodisiplin berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Gagal menyimpan berkas: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    // State untuk konfirmasi pemulihan dari berkas .cirodisiplin
    var pendingRestoreContent by remember { mutableStateOf<String?>(null) }
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }

    // Launcher untuk memilih dan membaca berkas backup .cirodisiplin dari penyimpanan
    val restoreCiroFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    }
                    if (!content.isNullOrBlank()) {
                        withContext(Dispatchers.Main) {
                            pendingRestoreContent = content
                            showRestoreConfirmDialog = true
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Berkas .cirodisiplin kosong atau tidak valid!", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Gagal membaca berkas: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Helper untuk membagikan berkas .cirodisiplin ke Telegram / aplikasi lain
    fun shareCiroFile() {
        onExportData { json ->
            scope.launch(Dispatchers.IO) {
                try {
                    val cacheDir = File(context.cacheDir, "backups").apply { mkdirs() }
                    val sdf = SimpleDateFormat("yyyy_MM_dd", Locale.US)
                    val fileName = "Backup_${sdf.format(Date())}.cirodisiplin"
                    val backupFile = File(cacheDir, fileName)
                    backupFile.writeText(json, Charsets.UTF_8)

                    val contentUri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        backupFile
                    )

                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/octet-stream"
                        putExtra(Intent.EXTRA_STREAM, contentUri)
                        putExtra(Intent.EXTRA_SUBJECT, fileName)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    withContext(Dispatchers.Main) {
                        context.startActivity(Intent.createChooser(shareIntent, "Kirim / Bagikan Berkas .cirodisiplin"))
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Gagal membagikan berkas: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Screen Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Pengaturan & Alat",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Ekstrak file APK, kelola nama game, cadangan data & tema",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("manage_list_column"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- SECTION 1: EKSTRAK FILE APK KE HP (BISA PILIH FOLDER SENDIRI) ---
            item(key = "section_header_apk") {
                Text(
                    text = "EKSTRAK FILE APK (DOWNLOAD KE HP)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item(key = "card_apk_extractor") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Ekstrak GameCheck.apk",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Pilih folder sendiri atau bagikan langsung",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Ekstrak file APK installer ke folder pilihanmu agar mudah ditemukan di file manager HP, lalu bisa langsung kamu upload ke file.wiki tanpa PC.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )

                        // Primary Action: User chooses the destination folder themselves!
                        Button(
                            onClick = {
                                try {
                                    customFolderApkLauncher.launch("GameCheck.apk")
                                } catch (e: ActivityNotFoundException) {
                                    // Fallback if device lacks standard document picker
                                    scope.launch {
                                        isProcessingApk = true
                                        val res = withContext(Dispatchers.IO) {
                                            ApkExtractorHelper.saveToPublicDownloads(context)
                                        }
                                        isProcessingApk = false
                                        extractedApk = res
                                        apkStatusMessage = if (res != null) "Tersimpan di Downloads!" else "Gagal mengekstrak APK."
                                    }
                                } catch (e: Exception) {
                                    apkStatusMessage = "Gagal membuka file picker: ${e.localizedMessage}"
                                }
                            },
                            enabled = !isProcessingApk,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_choose_folder_apk")
                        ) {
                            Icon(imageVector = Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isProcessingApk) "Memproses..." else "Pilih Folder & Simpan APK",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        // Secondary Actions: Direct Share & Save to Downloads
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ApkExtractorHelper.shareApk(
                                        context = context,
                                        customUri = extractedApk?.uri,
                                        fileSizeFormatted = extractedApk?.fileSizeFormatted ?: ApkExtractorHelper.getApkFileSizeFormatted(context)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("btn_share_apk_direct")
                            ) {
                                Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Bagikan APK", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isProcessingApk = true
                                        apkStatusMessage = "Menyimpan ke folder Downloads..."
                                        val res = withContext(Dispatchers.IO) {
                                            ApkExtractorHelper.saveToPublicDownloads(context)
                                        }
                                        isProcessingApk = false
                                        if (res != null) {
                                            extractedApk = res
                                            apkStatusMessage = "Tersimpan di: ${res.savedLocationDesc}"
                                            Toast.makeText(context, "Tersimpan di Downloads!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            apkStatusMessage = "Gagal menyimpan otomatis. Gunakan tombol 'Pilih Folder'."
                                        }
                                    }
                                },
                                enabled = !isProcessingApk,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("btn_save_downloads_apk")
                            ) {
                                Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ke Downloads", fontSize = 12.sp)
                            }
                        }

                        // Result Card when APK is extracted or saved
                        extractedApk?.let { apk ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(DoneGreenContainer)
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = DoneGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "GameCheck.apk Siap (${apk.fileSizeFormatted})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = DoneGreen
                                        )
                                    }

                                    Text(
                                        text = "Lokasi: ${apk.savedLocationDesc}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                ApkExtractorHelper.shareApk(
                                                    context = context,
                                                    customUri = apk.uri,
                                                    fileSizeFormatted = apk.fileSizeFormatted
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DoneGreen),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Kirim / Bagikan", fontSize = 12.sp, color = Color.White)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                ApkExtractorHelper.copyTextToClipboard(
                                                    context = context,
                                                    text = apk.savedLocationDesc,
                                                    label = "Path APK"
                                                )
                                                Toast.makeText(context, "Lokasi disalin!", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Salin Lokasi", fontSize = 12.sp)
                                        }
                                    }

                                    Button(
                                        onClick = { ApkExtractorHelper.openFileWiki(context) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Buka file.wiki di Browser untuk Upload", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        apkStatusMessage?.let { status ->
                            if (extractedApk == null) {
                                Text(
                                    text = status,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // --- SECTION 2: KELOMPOK GAME ---
            item(key = "section_header_games") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "KELOMPOK GAME (${games.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            editingGame = null
                            showGameDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.testTag("btn_add_game")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tambah Game",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            items(games, key = { "game_item_${it.id}" }) { game ->
                val gameColor = IconHelper.parseColor(game.colorHex)
                val gameIcon = IconHelper.getIconVector(game.iconName)

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(gameColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = gameIcon,
                                    contentDescription = null,
                                    tint = gameColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Text(
                                text = game.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    editingGame = game
                                    showGameDialog = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Game",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = { gameToDelete = game }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Hapus Game",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- SECTION 3: TAMPILAN & TEMA ---
            item(key = "section_header_theme") {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "TAMPILAN & TEMA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item(key = "card_theme_toggle") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = if (isDarkMode) "Mode Gelap Aktif" else "Mode Terang Aktif",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Sesuaikan tampilan malam/siang",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { onToggleDarkMode() },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White)
                        )
                    }
                }
            }

            // --- SECTION 4: CADANGAN DATA FILE KUSTOM (.CIRO) ---
            item(key = "section_header_backup") {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CADANGAN & PEMULIHAN BERKAS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item(key = "card_backup_restore") {
                val todayStr = remember {
                    val sdf = SimpleDateFormat("yyyy_MM_dd", Locale.US)
                    sdf.format(Date())
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Cadangan Data File Kustom (.cirodisiplin)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Simpan & pulihkan data match dan kebiasaan dalam format berkas .cirodisiplin pribadi tanpa salin-tempel teks.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }


                        // Tombol 0: Backup Online Instan ke Telegram & Google Drive (Fitur Unggulan)
                        Button(
                            onClick = {
                                onExportData { json ->
                                    AutoBackupManager.triggerAutoBackup(
                                        context = context,
                                        jsonBackup = json,
                                        itemTitle = "Cadangan Manual (Tombol Online)",
                                        action = "manual",
                                        isManual = true
                                    )
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0284C7),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Backup Online Instan",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Kirim cadangan ke Telegram & Google Drive",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }

                        // Tombol 1: Simpan File .cirodisiplin - Tombol Utama Warna Gelap/Dominan
                        Button(
                            onClick = {
                                try {
                                    saveCiroBackupLauncher.launch("Backup_${todayStr}.cirodisiplin")
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF141923),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SaveAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Simpan File Cadangan",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Backup_${todayStr}.cirodisiplin",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        // Tombol 2: Kirim / Bagikan File .cirodisiplin ke Telegram
                        OutlinedButton(
                            onClick = { shareCiroFile() },
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Kirim / Bagikan File .cirodisiplin ke Telegram",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        // Tombol 3: Pulihkan dari Berkas (.cirodisiplin)
                        OutlinedButton(
                            onClick = {
                                try {
                                    restoreCiroFileLauncher.launch(arrayOf("*/*"))
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Pulihkan dari Berkas (.cirodisiplin)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pulihkan template game & aturan bawaan",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { showReseedConfirm = true }) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pulihkan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (onDeleteAllTemplates != null && games.any { it.name.equals("Mobile Legends", true) || it.name.equals("Honor of Kings", true) || it.name.equals("PUBG Mobile", true) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Hapus semua template bawaan (bersihkan data)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error
                                )

                                TextButton(onClick = { showDeleteAllTemplatesConfirm = true }) {
                                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Hapus Template", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // --- SECTION 5: PRIVACY BADGE ---
            item(key = "footer_privacy") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "100% Offline • Data tersimpan lokal di perangkatmu",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }

    // --- DIALOGS ---
    if (showGameDialog) {
        GameGroupDialog(
            initialGame = editingGame,
            onDismiss = { showGameDialog = false },
            onSave = { name, icon, color ->
                showGameDialog = false
                if (editingGame == null) {
                    onAddGame(name, icon, color)
                } else {
                    onUpdateGame(editingGame!!.copy(name = name, iconName = icon, colorHex = color))
                }
            }
        )
    }

    gameToDelete?.let { game ->
        AlertDialog(
            onDismissRequest = { gameToDelete = null },
            title = { Text("Hapus Kelompok Game?") },
            text = {
                Text(
                    "Game \"${game.name}\" akan dihapus dari daftar aktif. Riwayat match lama yang menggunakan game ini tetap aman dan tersimpan di database."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = game.id
                        gameToDelete = null
                        onDeleteGame(id)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { gameToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showRestoreConfirmDialog && pendingRestoreContent != null) {
        val restoreContent = pendingRestoreContent!!
        AlertDialog(
            onDismissRequest = {
                showRestoreConfirmDialog = false
                pendingRestoreContent = null
            },
            title = {
                Text(
                    text = "Pulihkan Data dari Berkas .cirodisiplin?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Aplikasi akan memulihkan seluruh kelompok game, checklist, dan riwayat match dari berkas ini.\n\nApakah kamu ingin mengganti data saat ini dengan data dari berkas cadangan ini?",
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirmDialog = false
                        pendingRestoreContent = null
                        onImportData(restoreContent, true) { success, message ->
                            Toast.makeText(
                                context,
                                if (success) "Data berhasil dipulihkan dari berkas .cirodisiplin!" else "Gagal memulihkan: $message",
                                if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Ya, Pulihkan Data", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestoreConfirmDialog = false
                        pendingRestoreContent = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    if (showReseedConfirm) {
        AlertDialog(
            onDismissRequest = { showReseedConfirm = false },
            title = { Text("Pulihkan Preset Bawaan?") },
            text = {
                Text("Aplikasi akan memulihkan kelompok game preset (Mobile Legends, Honor of Kings, PUBG) jika belum ada.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showReseedConfirm = false
                        onReseedDefaults()
                    }
                ) {
                    Text("Pulihkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReseedConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDeleteAllTemplatesConfirm && onDeleteAllTemplates != null) {
        AlertDialog(
            onDismissRequest = { showDeleteAllTemplatesConfirm = false },
            title = { Text("Hapus Semua Template Bawaan?") },
            text = {
                Text("Template bawaan (Mobile Legends, Honor of Kings, PUBG Mobile) beserta seluruh aturan dan data contohnya akan dihapus permanen agar tidak muncul di statistik.")
            },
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
}
