package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SocietyDirectory
import com.example.data.sync.FirestoreSyncManager
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityBorderMedium
import com.example.ui.theme.HighDensityOnPrimary
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceContainer
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary

@Composable
fun SocietyInviteDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val societyCode = FirestoreSyncManager.getSocietyCode(context)
    val isCloudConnected = FirestoreSyncManager.isAvailable(context)
    val inviteMessage = FirestoreSyncManager.buildSocietyInviteMessage(context)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = HighDensityPrimaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = HighDensityPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "140 Society Member Sync",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "Pearl Elegance • Real-Time Directory",
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Cloud Sync Status Pill
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCloudConnected) HighDensityPrimaryContainer.copy(alpha = 0.4f) else HighDensitySurfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCloudConnected) Icons.Default.CheckCircle else Icons.Default.Cloud,
                            contentDescription = null,
                            tint = if (isCloudConnected) HighDensityPrimary else HighDensityTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isCloudConnected) "Live Real-Time Sync Active" else "Society Sync Code: $societyCode",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = HighDensityTextPrimary
                            )
                            Text(
                                text = if (isCloudConnected)
                                    "When Admin adds/edits vehicles, all 140 members see it instantly."
                                else
                                    "Connect Firebase Cloud in Admin Menu for instant multi-phone push.",
                                fontSize = 11.sp,
                                color = HighDensityTextSecondary,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 140 Flats Breakdown Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HighDensitySurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "140 Flats Architecture",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = HighDensityTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FlatStatMiniBadge(label = "Block A", count = "42 Flats", range = "101-706")
                            FlatStatMiniBadge(label = "Block B", count = "49 Flats", range = "101-707")
                            FlatStatMiniBadge(label = "Block C", count = "49 Flats", range = "101-707")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // High Tech Visual Society QR
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HighDensitySurfaceContainer, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(modifier = Modifier.size(130.dp)) {
                            val stroke = 8.dp.toPx()
                            val corner = 16.dp.toPx()
                            val col = HighDensityPrimary

                            // Stylized QR pattern frame
                            drawRoundRect(
                                color = col,
                                topLeft = Offset(0f, 0f),
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(corner, corner),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                            )
                            // Corner markers
                            drawRect(col, topLeft = Offset(14f, 14f), size = Size(36f, 36f))
                            drawRect(col, topLeft = Offset(size.width - 50f, 14f), size = Size(36f, 36f))
                            drawRect(col, topLeft = Offset(14f, size.height - 50f), size = Size(36f, 36f))

                            // Matrix lines
                            drawCircle(col, radius = 6f, center = Offset(size.width / 2, size.height / 2))
                            drawCircle(col, radius = 5f, center = Offset(size.width / 2 - 20f, size.height / 2 - 20f))
                            drawCircle(col, radius = 5f, center = Offset(size.width / 2 + 20f, size.height / 2 + 20f))
                            drawCircle(col, radius = 5f, center = Offset(size.width / 2 + 20f, size.height / 2 - 20f))
                            drawCircle(col, radius = 5f, center = Offset(size.width / 2 - 20f, size.height / 2 + 20f))
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "PEARL-140 REAL-TIME SYNC",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityPrimary
                        )
                        Text(
                            text = "Scan or Share with 140 Members",
                            fontSize = 10.sp,
                            color = HighDensityTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Actions: Share via WhatsApp & Copy
                Button(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, inviteMessage)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share with Pearl Elegance WhatsApp Group"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("share_whatsapp_invite_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HighDensityPrimary,
                        contentColor = HighDensityOnPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share to Society WhatsApp Group",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(inviteMessage))
                        Toast.makeText(context, "Society invite text copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorderMedium)
                ) {
                    Text(
                        text = "Copy Member Instructions",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HighDensityTextPrimary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = HighDensityPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun FlatStatMiniBadge(
    label: String,
    count: String,
    range: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(HighDensitySurfaceContainer, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HighDensityPrimary)
        Text(text = count, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, color = HighDensityTextPrimary)
        Text(text = range, fontSize = 9.sp, color = HighDensityTextSecondary)
    }
}
