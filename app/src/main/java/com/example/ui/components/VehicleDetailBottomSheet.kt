package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ResidentType
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
import com.example.ui.theme.ActionIconTint
import com.example.ui.theme.FlatBadgeBg
import com.example.ui.theme.FlatBadgeText
import com.example.ui.theme.FourWheelerIconBg
import com.example.ui.theme.FourWheelerIconTint
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityOnPrimary
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.TwoWheelerIconBg
import com.example.ui.theme.TwoWheelerIconTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailBottomSheet(
    vehicle: VehicleEntity,
    onDismiss: () -> Unit,
    onEdit: (VehicleEntity) -> Unit,
    onDelete: (VehicleEntity) -> Unit,
    onSendAlert: (VehicleEntity) -> Unit,
    isAdmin: Boolean = false,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isFourWheeler = vehicle.vehicleType == VehicleType.FOUR_WHEELER.name
    val iconBg = if (isFourWheeler) FourWheelerIconBg else TwoWheelerIconBg
    val iconTint = if (isFourWheeler) FourWheelerIconTint else TwoWheelerIconTint
    val vehicleIcon = if (isFourWheeler) Icons.Default.DirectionsCar else Icons.Default.TwoWheeler

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = HighDensityBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header: Icon + Plate + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = iconBg,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = vehicleIcon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = vehicle.registrationNumber,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = HighDensityTextPrimary,
                            letterSpacing = 0.5.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = FlatBadgeBg
                            ) {
                                Text(
                                    text = "FLAT ${vehicle.flatNumber}",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FlatBadgeText
                                )
                            }
                            Text(
                                text = "•  ${ResidentType.fromString(vehicle.residentType).label}",
                                fontSize = 12.sp,
                                color = HighDensityTextSecondary
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_detail_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = HighDensityTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons Row: Call, WhatsApp/Alert, Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Call Button
                Button(
                    onClick = {
                        if (vehicle.contactNumber.isNotBlank()) {
                            launchDialer(context, vehicle.contactNumber)
                        } else {
                            Toast.makeText(context, "No contact number registered", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_call_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HighDensityPrimary,
                        contentColor = HighDensityOnPrimary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Owner", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // Alert Button
                FilledTonalButton(
                    onClick = { onSendAlert(vehicle) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_alert_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = HighDensityPrimaryContainer,
                        contentColor = HighDensityOnPrimaryContainer
                    )
                ) {
                    Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Alert", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Details Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HighDensitySurface,
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Vehicle & Resident Information",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = HighDensityTextPrimary
                    )

                    HorizontalDivider(color = HighDensityBorder.copy(alpha = 0.5f))

                    DetailItemRow(
                        icon = Icons.Default.Person,
                        label = "Owner / Resident",
                        value = vehicle.ownerName.ifBlank { "Not Specified" }
                    )

                    DetailItemRow(
                        icon = Icons.Default.Phone,
                        label = "Contact Phone",
                        value = vehicle.contactNumber.ifBlank { "Not Specified" },
                        isCopyable = vehicle.contactNumber.isNotBlank(),
                        onCopy = {
                            copyToClipboard(context, "Phone Number", vehicle.contactNumber)
                        },
                        onAction = if (vehicle.contactNumber.isNotBlank()) {
                            { launchDialer(context, vehicle.contactNumber) }
                        } else null,
                        actionIcon = Icons.Default.Call,
                        actionDesc = "Call Primary"
                    )

                    if (vehicle.alternateContactNumber.isNotBlank()) {
                        DetailItemRow(
                            icon = Icons.Default.Phone,
                            label = "Alternative Contact Number",
                            value = vehicle.alternateContactNumber,
                            isCopyable = true,
                            onCopy = {
                                copyToClipboard(context, "Alternative Phone Number", vehicle.alternateContactNumber)
                            },
                            onAction = { launchDialer(context, vehicle.alternateContactNumber) },
                            actionIcon = Icons.Default.Call,
                            actionDesc = "Call Alternative"
                        )
                    }

                    DetailItemRow(
                        icon = Icons.Default.Home,
                        label = "Flat / Apartment",
                        value = vehicle.flatNumber.ifBlank { "Not Specified" }
                    )

                    DetailItemRow(
                        icon = Icons.Default.LocationOn,
                        label = "Society Parking Slot",
                        value = vehicle.parkingSlot.ifBlank { "Unassigned / Open Parking" }
                    )

                    if (vehicle.makeModel.isNotBlank() || vehicle.color.isNotBlank()) {
                        DetailItemRow(
                            icon = if (isFourWheeler) Icons.Default.DirectionsCar else Icons.Default.TwoWheeler,
                            label = "Make / Model & Color",
                            value = listOf(vehicle.makeModel, vehicle.color).filter { it.isNotBlank() }.joinToString(" • ")
                        )
                    }

                    if (vehicle.stickerNumber.isNotBlank()) {
                        DetailItemRow(
                            icon = Icons.Default.QrCode,
                            label = "Sticker / Pass Number",
                            value = vehicle.stickerNumber,
                            isCopyable = true,
                            onCopy = {
                                copyToClipboard(context, "Sticker ID", vehicle.stickerNumber)
                            }
                        )
                    }

                    if (vehicle.notes.isNotBlank()) {
                        DetailItemRow(
                            icon = Icons.Default.Chat,
                            label = "Notes / Remarks",
                            value = vehicle.notes
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isAdmin) {
                // Action Buttons: Edit, Share, Delete (Admin Only)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEdit(vehicle) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("detail_edit_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = HighDensityTextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit", color = HighDensityTextPrimary, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { shareVehicleDetails(context, vehicle) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("detail_share_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = HighDensityTextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", color = HighDensityTextPrimary, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("detail_delete_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            } else {
                // Member View: Share button & Admin Notice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { shareVehicleDetails(context, vehicle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("detail_share_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HighDensityBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = HighDensityTextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Vehicle Info", color = HighDensityTextPrimary, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HighDensitySurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = HighDensityTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save and Delete permissions are restricted to Admin.",
                            fontSize = 11.sp,
                            color = HighDensityTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Vehicle Entry?") },
            text = {
                Text("Are you sure you want to remove ${vehicle.registrationNumber} (Flat ${vehicle.flatNumber}) from the society registry?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(vehicle)
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailItemRow(
    icon: ImageVector,
    label: String,
    value: String,
    isCopyable: Boolean = false,
    onCopy: () -> Unit = {},
    onAction: (() -> Unit)? = null,
    actionIcon: ImageVector? = null,
    actionDesc: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HighDensityTextSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = HighDensityTextSecondary
                )
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (onAction != null && actionIcon != null) {
                IconButton(
                    onClick = onAction,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = actionDesc ?: "Action",
                        tint = HighDensityPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (isCopyable) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = ActionIconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied $label to clipboard", Toast.LENGTH_SHORT).show()
}

private fun shareVehicleDetails(context: Context, vehicle: VehicleEntity) {
    val shareText = buildString {
        appendLine("🚗 Society Vehicle Details:")
        appendLine("Plate: ${vehicle.registrationNumber}")
        appendLine("Flat: ${vehicle.flatNumber}")
        appendLine("Resident: ${vehicle.ownerName}")
        appendLine("Contact: ${vehicle.contactNumber}")
        if (vehicle.alternateContactNumber.isNotBlank()) {
            appendLine("Alternative Contact: ${vehicle.alternateContactNumber}")
        }
        appendLine("Slot: ${vehicle.parkingSlot.ifBlank { "N/A" }}")
        appendLine("Type: ${if (vehicle.vehicleType == VehicleType.FOUR_WHEELER.name) "4-Wheeler (Car)" else "2-Wheeler (Bike)"}")
    }.trim()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Vehicle Details - ${vehicle.registrationNumber}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Vehicle Info"))
}
