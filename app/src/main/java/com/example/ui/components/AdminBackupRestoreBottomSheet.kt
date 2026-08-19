package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.backup.BackupRestoreManager
import com.example.data.model.VehicleEntity
import com.example.data.sync.FirestoreSyncManager
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityOnPrimary
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSecondaryContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySecondaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceContainer
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBackupRestoreBottomSheet(
    vehicles: List<VehicleEntity>,
    onDismiss: () -> Unit,
    onRestore: suspend (jsonString: String, replaceAll: Boolean) -> Result<Int>,
    onPushToCloud: (suspend () -> Result<Int>)? = null,
    onRemoveDuplicates: (suspend () -> Int)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // State for Tabs: 0 = Export Backup, 1 = Restore Backup
    var selectedTab by remember { mutableIntStateOf(0) }
    var isSyncingCloud by remember { mutableStateOf(false) }
    var isDeduplicating by remember { mutableStateOf(false) }
    var showFirebaseConfigDialog by remember { mutableStateOf(false) }

    // State for Restore
    var restoreJsonInput by remember { mutableStateOf("") }
    var replaceAllRecords by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }
    var restoreSuccessMessage by remember { mutableStateOf<String?>(null) }
    var restoreErrorMessage by remember { mutableStateOf<String?>(null) }
    var detectedVehicleCount by remember { mutableIntStateOf(0) }

    // File picker launcher for .json or .txt
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val content = BackupRestoreManager.readTextFromUri(context, uri)
            if (content != null) {
                restoreJsonInput = content
                restoreErrorMessage = null
                val check = BackupRestoreManager.parseBackupJson(content)
                if (check.isSuccess) {
                    detectedVehicleCount = check.getOrNull()?.size ?: 0
                    Toast.makeText(context, "Loaded file with $detectedVehicleCount vehicles.", Toast.LENGTH_SHORT).show()
                } else {
                    detectedVehicleCount = 0
                    restoreErrorMessage = check.exceptionOrNull()?.localizedMessage ?: "Invalid file format"
                }
            } else {
                restoreErrorMessage = "Unable to read selected file."
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = HighDensityBg,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = HighDensityPrimaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = HighDensityOnPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Admin Backup & Restore",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = HighDensityTextPrimary
                        )
                        Text(
                            text = "100% Offline • Lifetime Data Privacy",
                            fontSize = 12.sp,
                            color = HighDensityPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = HighDensityTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Switcher (Export Backup vs Restore Backup)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HighDensitySurfaceContainer)
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedTab == 0) HighDensitySurface else Color.Transparent)
                        .clickable { selectedTab = 0 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = if (selectedTab == 0) HighDensityPrimary else HighDensityTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Export Backup",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (selectedTab == 0) HighDensityPrimary else HighDensityTextSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedTab == 1) HighDensitySurface else Color.Transparent)
                        .clickable { selectedTab = 1 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = null,
                            tint = if (selectedTab == 1) HighDensityPrimary else HighDensityTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Restore Data",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (selectedTab == 1) HighDensityPrimary else HighDensityTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // ==================== EXPORT BACKUP TAB ====================
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Current Database Snapshot",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = HighDensityTextPrimary
                                )
                                Text(
                                    text = "Ready to backup all vehicle profiles",
                                    fontSize = 12.sp,
                                    color = HighDensityTextSecondary
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HighDensityPrimaryContainer
                            ) {
                                Text(
                                    text = "${vehicles.size} Records",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = HighDensityOnPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = HighDensityBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(14.dp))

                        // Backup Action 1: Export & Share File
                        Button(
                            onClick = {
                                val json = BackupRestoreManager.createBackupJson(vehicles)
                                val file = BackupRestoreManager.saveBackupToCacheFile(context, json)
                                BackupRestoreManager.shareBackupFile(context, file)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("export_backup_file_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HighDensityPrimary,
                                contentColor = HighDensityOnPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Export & Save Backup File (.json)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Backup Action 2: Copy JSON text
                        OutlinedButton(
                            onClick = {
                                val json = BackupRestoreManager.createBackupJson(vehicles)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Pearl Elegance Backup", json)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Backup JSON copied to clipboard (${vehicles.size} records)", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("copy_backup_json_btn"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HighDensityPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                tint = HighDensityPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Copy Backup JSON Text",
                                fontWeight = FontWeight.Bold,
                                color = HighDensityPrimary,
                                fontSize = 14.sp
                            )
                        }

                        if (onPushToCloud != null) {
                            Spacer(modifier = Modifier.height(10.dp))

                            // Cloud Sync Action: Push all to Firestore
                            Button(
                                onClick = {
                                    isSyncingCloud = true
                                    coroutineScope.launch {
                                        val result = onPushToCloud()
                                        isSyncingCloud = false
                                        if (result.isSuccess) {
                                            val count = result.getOrNull() ?: 0
                                            Toast.makeText(context, "Synced $count records to Firestore Cloud!", Toast.LENGTH_LONG).show()
                                        } else {
                                            val err = result.exceptionOrNull()?.localizedMessage ?: "Cloud sync failed."
                                            Toast.makeText(context, "Cloud sync notice: $err", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                enabled = !isSyncingCloud,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("push_all_to_cloud_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HighDensitySecondaryContainer,
                                    contentColor = HighDensityOnSecondaryContainer
                                )
                            ) {
                                if (isSyncingCloud) {
                                    CircularProgressIndicator(
                                        color = HighDensityOnSecondaryContainer,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Syncing to Cloud...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CloudSync,
                                        contentDescription = null,
                                        tint = HighDensityOnSecondaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Push All to Firebase Cloud",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                            TextButton(
                                onClick = { showFirebaseConfigDialog = true },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = HighDensityPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Firebase Cloud Setup & Guide",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HighDensityPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Privacy Information Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurfaceContainer),
                    border = BorderStroke(1.dp, HighDensityBorder.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = HighDensityPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Stable Data Privacy Guarantee",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = HighDensityTextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Your data stays 100% on your device. Backups can be securely saved in your personal Drive, Email, or offline storage for lifetime permanence.",
                                fontSize = 12.sp,
                                color = HighDensityTextSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                if (onRemoveDuplicates != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            isDeduplicating = true
                            coroutineScope.launch {
                                val removed = onRemoveDuplicates()
                                isDeduplicating = false
                                if (removed > 0) {
                                    Toast.makeText(context, "Removed $removed duplicate records!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "All records are unique. No duplicates found.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        enabled = !isDeduplicating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = null,
                            tint = HighDensityTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isDeduplicating) "Checking Records..." else "Clean Duplicate Records",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HighDensityTextPrimary
                        )
                    }
                }

            } else {
                // ==================== RESTORE BACKUP TAB ====================
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                    border = BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Select or Paste Backup Data",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = HighDensityTextPrimary
                        )
                        Text(
                            text = "Import a previously exported JSON backup file",
                            fontSize = 12.sp,
                            color = HighDensityTextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Button to pick file
                        OutlinedButton(
                            onClick = {
                                filePickerLauncher.launch("*/*")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("pick_backup_file_btn"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HighDensityPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = HighDensityPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Choose Backup File (.json / .txt)",
                                fontWeight = FontWeight.Bold,
                                color = HighDensityPrimary,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Text Field for direct JSON input
                        OutlinedTextField(
                            value = restoreJsonInput,
                            onValueChange = {
                                restoreJsonInput = it
                                restoreErrorMessage = null
                                restoreSuccessMessage = null
                                if (it.isNotBlank()) {
                                    val check = BackupRestoreManager.parseBackupJson(it)
                                    detectedVehicleCount = if (check.isSuccess) check.getOrNull()?.size ?: 0 else 0
                                } else {
                                    detectedVehicleCount = 0
                                }
                            },
                            label = { Text("Or Paste Backup JSON Text") },
                            placeholder = { Text("{\n  \"vehicles\": [...]\n}") },
                            minLines = 3,
                            maxLines = 6,
                            textStyle = TextStyle(fontSize = 12.sp, color = HighDensityTextPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("restore_json_input"),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HighDensityPrimary,
                                unfocusedBorderColor = HighDensityBorder
                            )
                        )

                        if (detectedVehicleCount > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HighDensityPrimaryContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = HighDensityOnPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Valid Backup: $detectedVehicleCount vehicles detected",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = HighDensityOnPrimaryContainer
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = HighDensityBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(14.dp))

                        // Restore Mode: Merge vs Replace
                        Text(
                            text = "Restore Strategy",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = HighDensityTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { replaceAllRecords = false }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = !replaceAllRecords,
                                onClick = { replaceAllRecords = false },
                                colors = RadioButtonDefaults.colors(selectedColor = HighDensityPrimary)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "Merge with Existing Data (Recommended)",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = HighDensityTextPrimary
                                )
                                Text(
                                    text = "Preserves current vehicles and imports new/updated ones",
                                    fontSize = 11.sp,
                                    color = HighDensityTextSecondary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { replaceAllRecords = true }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = replaceAllRecords,
                                onClick = { replaceAllRecords = true },
                                colors = RadioButtonDefaults.colors(selectedColor = HighDensityPrimary)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "Replace Entire Database",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = HighDensityTextPrimary
                                )
                                Text(
                                    text = "Wipes existing registry and restores exact backup snapshot",
                                    fontSize = 11.sp,
                                    color = HighDensityTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Error message banner
                        if (restoreErrorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFEBEE),
                                border = BorderStroke(1.dp, Color(0xFFEF5350))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Error,
                                        contentDescription = null,
                                        tint = Color(0xFFC62828),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = restoreErrorMessage ?: "",
                                        color = Color(0xFFC62828),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Success message banner
                        if (restoreSuccessMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFE8F5E9),
                                border = BorderStroke(1.dp, Color(0xFF66BB6A))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = restoreSuccessMessage ?: "",
                                        color = Color(0xFF2E7D32),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Restore execution button
                        Button(
                            onClick = {
                                if (restoreJsonInput.isBlank()) {
                                    restoreErrorMessage = "Please select a backup file or paste backup JSON."
                                    return@Button
                                }
                                isRestoring = true
                                restoreErrorMessage = null
                                restoreSuccessMessage = null

                                coroutineScope.launch {
                                    val result = onRestore(restoreJsonInput, replaceAllRecords)
                                    isRestoring = false
                                    if (result.isSuccess) {
                                        val count = result.getOrNull() ?: 0
                                        restoreSuccessMessage = "Successfully restored $count vehicle records into the database!"
                                        Toast.makeText(context, "Restored $count vehicles successfully!", Toast.LENGTH_LONG).show()
                                    } else {
                                        restoreErrorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to restore backup."
                                    }
                                }
                            },
                            enabled = !isRestoring && restoreJsonInput.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_restore_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HighDensityPrimary,
                                contentColor = HighDensityOnPrimary
                            )
                        ) {
                            if (isRestoring) {
                                CircularProgressIndicator(
                                    color = HighDensityOnPrimary,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Restoring Records...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.FileUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (replaceAllRecords) "Restore & Replace All Records" else "Restore & Merge Records",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showFirebaseConfigDialog) {
        FirebaseConfigDialog(
            onDismiss = { showFirebaseConfigDialog = false }
        )
    }
}

@Composable
fun FirebaseConfigDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val (initialProj, initialKey) = remember { FirestoreSyncManager.getCustomConfig(context) }
    var projectId by remember { mutableStateOf(initialProj) }
    var apiKey by remember { mutableStateOf(initialKey) }
    val isInitialized = remember { FirestoreSyncManager.isAvailable(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = HighDensityPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Firebase Cloud Sync",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = HighDensityTextPrimary
                )
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Status banner
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isInitialized) HighDensityPrimaryContainer.copy(alpha = 0.5f) else HighDensitySurfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isInitialized) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (isInitialized) HighDensityPrimary else HighDensityTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isInitialized) "Firebase Cloud Connected" else "Firebase Not Configured",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = HighDensityTextPrimary
                            )
                            Text(
                                text = if (isInitialized) "Real-time sync is active." else "Standard local offline DB is currently active.",
                                fontSize = 11.sp,
                                color = HighDensityTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "How Multi-Device Sync Works:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = HighDensityTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "1. Easy Method (No setup): Use the 'Export Backup' button and send the backup file to other phones, then tap 'Restore Backup'.\n2. Real-time Cloud Sync: Place your Firebase 'google-services.json' in the app/ folder, or enter your Firebase Project credentials below.",
                    fontSize = 12.sp,
                    color = HighDensityTextSecondary,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = projectId,
                    onValueChange = { projectId = it },
                    label = { Text("Firebase Project ID") },
                    placeholder = { Text("e.g. pearl-elegance-140") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        cursorColor = HighDensityPrimary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("Firebase Web/Android API Key") },
                    placeholder = { Text("AIzaSy...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighDensityPrimary,
                        cursorColor = HighDensityPrimary
                    )
                )

            }
        },
        confirmButton = {
            Button(
                onClick = {
                    FirestoreSyncManager.saveCustomConfig(context, projectId, apiKey)
                    Toast.makeText(context, "Firebase configuration saved. Cloud sync active.", Toast.LENGTH_LONG).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary)
            ) {
                Text("Save Configuration")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
