package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VehicleEntity
import com.example.ui.theme.FlatBadgeBg
import com.example.ui.theme.FlatBadgeText
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityOnPrimary
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySecondaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.ParkingSlotAmber

data class AlertTemplate(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val generateMessage: (VehicleEntity) -> String
)

val alertTemplates = listOf(
    AlertTemplate(
        title = "Wrong Parking Slot",
        description = "Vehicle parked in someone else's allotted slot",
        icon = Icons.Default.LocalParking,
        generateMessage = { v ->
            "🚨 Pearl Elegance Security: Your vehicle ${v.registrationNumber} (Flat ${v.flatNumber}) is parked in another resident's parking slot. Kindly move it to your designated slot."
        }
    ),
    AlertTemplate(
        title = "Vehicle Blocking Driveway",
        description = "Blocking main path or another vehicle",
        icon = Icons.Default.Block,
        generateMessage = { v ->
            "🚨 Pearl Elegance Security: Your vehicle ${v.registrationNumber} is blocking the driveway/another resident's exit. Please move it immediately."
        }
    ),
    AlertTemplate(
        title = "Headlights / Hazard Left ON",
        description = "Lights or electricals left running",
        icon = Icons.Default.Highlight,
        generateMessage = { v ->
            "⚠️ Pearl Elegance Notice: The lights of your vehicle ${v.registrationNumber} (Flat ${v.flatNumber}) are left turned ON. Please switch them off to prevent battery drain."
        }
    ),
    AlertTemplate(
        title = "Window Open / Unlocked",
        description = "Security or rain risk warning",
        icon = Icons.Default.MeetingRoom,
        generateMessage = { v ->
            "⚠️ Pearl Elegance Security: The window/door of your vehicle ${v.registrationNumber} appears to be open/unlocked in the parking area."
        }
    ),
    AlertTemplate(
        title = "General Security Notice",
        description = "Custom society management notice",
        icon = Icons.Default.Warning,
        generateMessage = { v ->
            "📢 Pearl Elegance Notice for Vehicle ${v.registrationNumber} (Flat ${v.flatNumber}): Please contact society security regarding your parked vehicle."
        }
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAlertBottomSheet(
    vehicle: VehicleEntity,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val context = LocalContext.current
    var selectedTemplate by remember { mutableStateOf<AlertTemplate?>(alertTemplates[0]) }
    var selectedPhone by remember { mutableStateOf(vehicle.contactNumber) }
    var customMessage by remember {
        mutableStateOf(alertTemplates[0].generateMessage(vehicle))
    }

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
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Quick Guard & Parking Alert",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "Send immediate notification to vehicle owner",
                        style = MaterialTheme.typography.bodySmall,
                        color = HighDensityTextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_alert_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = HighDensityTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Vehicle Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HighDensitySurface,
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = vehicle.registrationNumber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = HighDensityTextPrimary
                        )
                        Text(
                            text = if (vehicle.alternateContactNumber.isNotBlank())
                                "${vehicle.ownerName} • ${vehicle.contactNumber} | ${vehicle.alternateContactNumber}"
                            else
                                "${vehicle.ownerName} • ${vehicle.contactNumber}",
                            fontSize = 12.sp,
                            color = HighDensityTextSecondary
                        )
                    }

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
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preset Quick Templates
            Text(
                text = "Select Alert Reason",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = HighDensityTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            alertTemplates.forEach { template ->
                val isSelected = selectedTemplate == template
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            selectedTemplate = template
                            customMessage = template.generateMessage(vehicle)
                        }
                        .testTag("alert_template_${template.title.replace(" ", "_")}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) HighDensityPrimaryContainer.copy(alpha = 0.5f) else HighDensitySurface
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) HighDensityPrimary else HighDensityBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) HighDensityPrimary else HighDensitySecondaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = template.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else ParkingSlotAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = template.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = HighDensityTextPrimary
                            )
                            Text(
                                text = template.description,
                                fontSize = 12.sp,
                                color = HighDensityTextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Message Preview / Customizer
            Text(
                text = "Alert Message Preview",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = HighDensityTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = customMessage,
                onValueChange = { customMessage = it },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = HighDensitySurface,
                    unfocusedContainerColor = HighDensitySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alert_message_input")
            )

            if (vehicle.alternateContactNumber.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Send Alert To Number",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = HighDensityTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedPhone == vehicle.contactNumber,
                        onClick = { selectedPhone = vehicle.contactNumber },
                        label = { Text("Primary: ${vehicle.contactNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HighDensityPrimaryContainer,
                            selectedLabelColor = HighDensityOnPrimaryContainer
                        )
                    )
                    FilterChip(
                        selected = selectedPhone == vehicle.alternateContactNumber,
                        onClick = { selectedPhone = vehicle.alternateContactNumber },
                        label = { Text("Alt: ${vehicle.alternateContactNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HighDensityPrimaryContainer,
                            selectedLabelColor = HighDensityOnPrimaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Send Buttons: WhatsApp / SMS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // WhatsApp Send
                Button(
                    onClick = {
                        val phoneToUse = selectedPhone.ifBlank { vehicle.contactNumber }
                        sendWhatsAppMessage(context, phoneToUse, customMessage)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("send_whatsapp_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.White
                    )
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                // SMS Send
                Button(
                    onClick = {
                        val phoneToUse = selectedPhone.ifBlank { vehicle.contactNumber }
                        sendSmsMessage(context, phoneToUse, customMessage)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("send_sms_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HighDensityPrimary,
                        contentColor = HighDensityOnPrimary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Direct SMS", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun sendWhatsAppMessage(context: Context, phoneNumber: String, message: String) {
    try {
        val cleanNumber = phoneNumber.replace("[^0-9+]".toRegex(), "")
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanNumber&text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp not available, launching SMS", Toast.LENGTH_SHORT).show()
        sendSmsMessage(context, phoneNumber, message)
    }
}

private fun sendSmsMessage(context: Context, phoneNumber: String, message: String) {
    try {
        val cleanNumber = phoneNumber.replace(" ", "")
        val uri = Uri.parse("smsto:$cleanNumber")
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            putExtra("sms_body", message)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open SMS app: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
