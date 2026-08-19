package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
import com.example.ui.theme.ActionIconTint
import com.example.ui.theme.FlatBadgeBg
import com.example.ui.theme.FlatBadgeText
import com.example.ui.theme.FourWheelerIconBg
import com.example.ui.theme.FourWheelerIconTint
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.TwoWheelerIconBg
import com.example.ui.theme.TwoWheelerIconTint

@Composable
fun VehicleCard(
    vehicle: VehicleEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSendAlert: () -> Unit,
    isAdmin: Boolean = false,
    currentUserFlat: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }

    val isFourWheeler = vehicle.vehicleType == VehicleType.FOUR_WHEELER.name
    val iconBg = if (isFourWheeler) FourWheelerIconBg else TwoWheelerIconBg
    val iconTint = if (isFourWheeler) FourWheelerIconTint else TwoWheelerIconTint
    val vehicleIcon = if (isFourWheeler) Icons.Default.DirectionsCar else Icons.Default.TwoWheeler

    val isUserFlat = currentUserFlat != null && vehicle.flatNumber.equals(currentUserFlat, ignoreCase = true)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("vehicle_card_${vehicle.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUserFlat) HighDensityPrimaryContainer.copy(alpha = 0.35f) else HighDensitySurface
        ),
        border = BorderStroke(if (isUserFlat) 1.5.dp else 1.dp, if (isUserFlat) HighDensityPrimary else HighDensityBorder),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // High Density Left Vehicle Icon Box (12x12 -> 48x48dp rounded-xl)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBg,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = vehicleIcon,
                        contentDescription = if (isFourWheeler) "4 Wheeler" else "2 Wheeler",
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Main Content Body
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Top Line: Plate Number + Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = vehicle.registrationNumber.ifBlank { "NO PLATE" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace,
                        color = HighDensityTextPrimary,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isUserFlat) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = HighDensityPrimary
                            ) {
                                Text(
                                    text = "YOUR FLAT",
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        // Flat Badge Pill (e.g., "FLAT 402-A")
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = FlatBadgeBg,
                            modifier = Modifier.testTag("flat_badge_${vehicle.id}")
                        ) {
                            Text(
                                text = "FLAT ${vehicle.flatNumber.ifBlank { "N/A" }}",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = FlatBadgeText,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom Line: Owner Name & Info + Action Icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Owner Name + Parking Slot info
                    val subtitle = buildString {
                        append(vehicle.ownerName.ifBlank { "Resident" })
                        if (vehicle.parkingSlot.isNotBlank()) {
                            append(" • ${vehicle.parkingSlot}")
                        } else if (vehicle.makeModel.isNotBlank()) {
                            append(" • ${vehicle.makeModel}")
                        }
                    }

                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = HighDensityTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Action Icons (Call, Chat/Alert, Menu)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Call Icon
                        IconButton(
                            onClick = {
                                if (vehicle.contactNumber.isNotBlank()) {
                                    launchDialer(context, vehicle.contactNumber)
                                } else {
                                    Toast.makeText(context, "No contact number registered", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("call_btn_${vehicle.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = ActionIconTint,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Alert / Chat Icon
                        IconButton(
                            onClick = onSendAlert,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("alert_btn_${vehicle.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "Alert / Chat",
                                tint = ActionIconTint,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // More Menu
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("menu_btn_${vehicle.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Options",
                                    tint = HighDensityTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("View Full Details") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Default.Info, contentDescription = null)
                                    },
                                    onClick = {
                                        showMenu = false
                                        onClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Send Guard Alert") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null)
                                    },
                                    onClick = {
                                        showMenu = false
                                        onSendAlert()
                                    }
                                )

                                if (isAdmin) {
                                    DropdownMenuItem(
                                        text = { Text("Edit Vehicle (Admin)") },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                                        },
                                        onClick = {
                                            showMenu = false
                                            onEdit()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete Entry (Admin)", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                        },
                                        onClick = {
                                            showMenu = false
                                            onDelete()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun launchDialer(context: Context, phoneNumber: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${phoneNumber.replace(" ", "")}")
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open dialer: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
