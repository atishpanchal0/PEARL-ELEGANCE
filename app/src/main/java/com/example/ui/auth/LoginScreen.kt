package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SocietyDirectory
import com.example.ui.theme.FlatBadgeBg
import com.example.ui.theme.FlatBadgeText
import com.example.ui.theme.FourWheelerIconTint
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityBorderMedium
import com.example.ui.theme.HighDensityOnPrimary
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSecondaryContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySecondaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onMemberLogin: (flatNumber: String, pin: String) -> Unit,
    onAdminLogin: (username: String, pass: String) -> Unit,
    errorMessage: String?,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isAccessControlMode by remember { mutableStateOf(false) }

    // Member State
    var selectedBlock by remember { mutableStateOf("A") }
    var selectedFlat by remember { mutableStateOf("A-101") }
    var selectedFloor by remember { mutableIntStateOf(1) }
    var memberPin by remember { mutableStateOf("1234") }
    var showPin by remember { mutableStateOf(false) }

    // Admin / Access Control State
    var adminUsername by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var showAdminPassword by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HighDensityBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        if (!isAccessControlMode) {
            // ==========================================
            // RESIDENT PORTAL (DEFAULT MAIN VIEW)
            // ==========================================

            // App Identity Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HighDensitySecondaryContainer,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "App Logo",
                            tint = HighDensityOnSecondaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Pearl Elegance",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "Vehicle Registry",
                        fontSize = 12.sp,
                        color = HighDensityTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Error message banner if any
            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = errorMessage,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Member Resident Login Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "1. Select Block",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = HighDensityTextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Block Chips: Block A, Block B, Block C
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BlockSelectCard(
                            blockName = "Block A",
                            isSelected = selectedBlock == "A",
                            onClick = {
                                selectedBlock = "A"
                                selectedFloor = 1
                                selectedFlat = "A-101"
                                onClearError()
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "select_block_a"
                        )

                        BlockSelectCard(
                            blockName = "Block B",
                            isSelected = selectedBlock == "B",
                            onClick = {
                                selectedBlock = "B"
                                selectedFloor = 1
                                selectedFlat = "B-101"
                                onClearError()
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "select_block_b"
                        )

                        BlockSelectCard(
                            blockName = "Block C",
                            isSelected = selectedBlock == "C",
                            onClick = {
                                selectedBlock = "C"
                                selectedFloor = 1
                                selectedFlat = "C-101"
                                onClearError()
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "select_block_c"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Floor Selector (1 to 7)
                    Text(
                        text = "2. Select Floor",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = HighDensityTextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items((1..7).toList()) { floor ->
                            val isFloorSelected = selectedFloor == floor
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isFloorSelected) HighDensityPrimaryContainer else HighDensitySurfaceVariant,
                                border = if (isFloorSelected) BorderStroke(1.5.dp, HighDensityPrimary) else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedFloor = floor
                                        selectedFlat = "$selectedBlock-$floor%02d".format(1)
                                    }
                            ) {
                                Text(
                                    text = "Floor $floor",
                                    fontSize = 12.sp,
                                    fontWeight = if (isFloorSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isFloorSelected) HighDensityOnPrimaryContainer else HighDensityTextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Flat Units on Selected Floor
                    val unitsOnFloor = if (selectedBlock == "A") (1..6).toList() else (1..7).toList()
                    Text(
                        text = "3. Select Flat Unit",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = HighDensityTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        unitsOnFloor.forEach { unit ->
                            val flatId = "$selectedBlock-$selectedFloor%02d".format(unit)
                            val isThisFlatSelected = selectedFlat == flatId
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isThisFlatSelected) FourWheelerIconTint else HighDensitySurfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedFlat = flatId
                                        onClearError()
                                    }
                                    .testTag("flat_unit_$flatId")
                            ) {
                                Text(
                                    text = flatId,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    textAlign = TextAlign.Center,
                                    color = if (isThisFlatSelected) Color.White else HighDensityTextPrimary,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Selected Flat Confirmation Banner
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FlatBadgeBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = null,
                                    tint = FlatBadgeText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Logging into Flat $selectedFlat",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FlatBadgeText
                                )
                            }

                            Text(
                                text = "Resident",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = FlatBadgeText.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4-Digit PIN Input
                    OutlinedTextField(
                        value = memberPin,
                        onValueChange = {
                            if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                                memberPin = it
                            }
                        },
                        label = { Text("4-Digit Flat Security PIN") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Key, contentDescription = null, tint = HighDensityPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { showPin = !showPin }) {
                                Icon(
                                    imageVector = if (showPin) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPin) "Hide PIN" else "Show PIN",
                                    tint = HighDensityTextSecondary
                                )
                            }
                        },
                        visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onMemberLogin(selectedFlat, memberPin) }),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = HighDensitySurface,
                            unfocusedContainerColor = HighDensitySurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_member_pin")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Default Flat PIN: 1234",
                            fontSize = 11.sp,
                            color = HighDensityTextSecondary
                        )

                        TextButton(
                            onClick = {
                                memberPin = "1234"
                                onClearError()
                            }
                        ) {
                            Text("Reset PIN", fontSize = 11.sp, color = HighDensityPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Resident Sign In Button
                    Button(
                        onClick = { onMemberLogin(selectedFlat, memberPin) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_member_login"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighDensityPrimary,
                            contentColor = HighDensityOnPrimary
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Login as Flat $selectedFlat Resident",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Resident Permissions Summary
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HighDensitySurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Resident Account Access:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "✓ Look up 4-wheelers and 2-wheelers by plate or flat\n" +
                                "✓ Call owners and send one-tap security parking alerts",
                        fontSize = 12.sp,
                        color = HighDensityTextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Discreet Access Control Center Entry at bottom of page
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = HighDensitySurface,
                border = BorderStroke(1.dp, HighDensityBorderMedium),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        isAccessControlMode = true
                        onClearError()
                    }
                    .testTag("btn_open_access_control")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = HighDensityTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Access Control Center",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = HighDensityTextSecondary
                    )
                }
            }
        } else {
            // ==========================================
            // ACCESS CONTROL CENTER (ADMIN PRIVILEGES)
            // ==========================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HighDensitySecondaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = HighDensityOnSecondaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Access Control Center",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "Pearl Elegance Security & Management",
                        fontSize = 12.sp,
                        color = HighDensityTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Error message banner if any
            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = errorMessage,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
                border = BorderStroke(1.dp, HighDensityBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Authorized Access Authentication",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "Authorized personnel only. Grants save and delete permissions.",
                        fontSize = 12.sp,
                        color = HighDensityTextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Access Username
                    OutlinedTextField(
                        value = adminUsername,
                        onValueChange = { adminUsername = it },
                        label = { Text("Access ID / Username") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = HighDensityPrimary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = HighDensitySurface,
                            unfocusedContainerColor = HighDensitySurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_admin_username")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Access Password
                    OutlinedTextField(
                        value = adminPassword,
                        onValueChange = { adminPassword = it },
                        label = { Text("Security Password") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = HighDensityPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { showAdminPassword = !showAdminPassword }) {
                                Icon(
                                    imageVector = if (showAdminPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showAdminPassword) "Hide password" else "Show password",
                                    tint = HighDensityTextSecondary
                                )
                            }
                        },
                        visualTransformation = if (showAdminPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onAdminLogin(adminUsername, adminPassword) }),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = HighDensitySurface,
                            unfocusedContainerColor = HighDensitySurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_admin_password")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Access Control Sign In Button
                    Button(
                        onClick = { onAdminLogin(adminUsername, adminPassword) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_admin_login"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighDensityPrimary,
                            contentColor = HighDensityOnPrimary
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Login to Access Control Center",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Privileges Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HighDensityPrimaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, HighDensityPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🛡️ Access Control Center Privileges:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "• Add new 4-wheeler and 2-wheeler records\n" +
                                "• Edit registration, flat, owner and contact numbers\n" +
                                "• Delete old or unlisted vehicles\n" +
                                "• Full registry management",
                        fontSize = 12.sp,
                        color = HighDensityTextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Return to Resident View Button
            OutlinedButton(
                onClick = {
                    isAccessControlMode = false
                    onClearError()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HighDensityBorderMedium)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = HighDensityTextSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Return to Resident Login",
                    fontSize = 13.sp,
                    color = HighDensityTextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Designer Attribution
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Design By Atish Panchal",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = HighDensityTextSecondary,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun BlockSelectCard(
    blockName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) HighDensityPrimaryContainer else HighDensitySurfaceVariant,
        border = if (isSelected) BorderStroke(1.5.dp, HighDensityPrimary) else BorderStroke(1.dp, HighDensityBorder),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = blockName,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityTextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}
