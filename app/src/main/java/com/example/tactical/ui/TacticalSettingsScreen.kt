package com.example.tactical.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tactical.model.TacticalRole

@Composable
fun TacticalSettingsScreen(
    roles: List<TacticalRole>,
    situations: List<com.example.tactical.model.TacticalSituation> = emptyList(),
    onAddRole: (name: String) -> Unit,
    onUpdateRole: (TacticalRole) -> Unit,
    onDeleteRole: (Long) -> Unit,
    onAddSituation: (String) -> Unit = {},
    onUpdateSituation: (com.example.tactical.model.TacticalSituation) -> Unit = {},
    onDeleteSituation: (Long) -> Unit = {},
    onSwitchToDiscipline: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddRoleDialog by remember { mutableStateOf(false) }
    var editingRole by remember { mutableStateOf<TacticalRole?>(null) }
    var showAddSituationDialog by remember { mutableStateOf(false) }
    var editingSituation by remember { mutableStateOf<com.example.tactical.model.TacticalSituation?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Switch Quick Action
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Beralih Mode Aplikasi",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Kembali ke Mode Disiplin untuk tracking aturan kebiasaan bermain, rekap rank samurai, dan kedisiplinan match.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onSwitchToDiscipline,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🛡️ Kembali ke Mode Disiplin")
                        }
                    }
                }
            }

            // Section Kelola Role Taktis
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Role Taktis (${roles.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Button(
                        onClick = { showAddRoleDialog = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Tambah Role", fontSize = 12.sp)
                    }
                }
            }

            items(roles, key = { "role_${it.id}" }) { role ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = role.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { editingRole = role }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteRole(role.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- SECTION SITUASI RUMIT ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "⚡ Daftar Situasi Rumit",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Opsi kondisi apes/khusus saat evaluasi match",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { showAddSituationDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Tambah", fontSize = 12.sp)
                    }
                }
            }

            items(situations, key = { "situation_${it.id}" }) { sit ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = sit.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { editingSituation = sit }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteSituation(sit.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddRoleDialog) {
        var roleName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddRoleDialog = false },
            title = { Text("Tambah Role Baru", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = roleName,
                    onValueChange = { roleName = it },
                    label = { Text("Nama Role (misal: Roamer, Jungler)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (roleName.isNotBlank()) {
                            onAddRole(roleName.trim())
                            showAddRoleDialog = false
                        }
                    },
                    enabled = roleName.isNotBlank()
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddRoleDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

        if (showAddSituationDialog) {
        var situationTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSituationDialog = false },
            title = { Text("Tambah Situasi Rumit", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = situationTitle,
                    onValueChange = { situationTitle = it },
                    label = { Text("Contoh: MM Lawan Agresif Dive") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (situationTitle.isNotBlank()) {
                            onAddSituation(situationTitle.trim())
                            showAddSituationDialog = false
                        }
                    },
                    enabled = situationTitle.isNotBlank()
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSituationDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    editingSituation?.let { sit ->
        var editTitle by remember { mutableStateOf(sit.title) }
        AlertDialog(
            onDismissRequest = { editingSituation = null },
            title = { Text("Edit Situasi Rumit", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = { Text("Nama Situasi") },
                    placeholder = { Text("Contoh: Mm agresif") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editTitle.isNotBlank()) {
                            onUpdateSituation(sit.copy(title = editTitle.trim()))
                            editingSituation = null
                        }
                    },
                    enabled = editTitle.isNotBlank()
                ) {
                    Text("Perbarui")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSituation = null }) {
                    Text("Batal")
                }
            }
        )
    }

    editingRole?.let { role ->
        var editName by remember { mutableStateOf(role.name) }
        AlertDialog(
            onDismissRequest = { editingRole = null },
            title = { Text("Edit Role", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Nama Role") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank()) {
                            onUpdateRole(role.copy(name = editName.trim()))
                            editingRole = null
                        }
                    },
                    enabled = editName.isNotBlank()
                ) {
                    Text("Perbarui")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRole = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
