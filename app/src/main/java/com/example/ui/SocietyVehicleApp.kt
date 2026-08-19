package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ResidentType
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
import com.example.ui.auth.LoginScreen
import com.example.ui.components.AddEditVehicleBottomSheet
import com.example.ui.components.AdminBackupRestoreBottomSheet
import com.example.ui.components.QuickAlertBottomSheet
import com.example.ui.components.SocietyInviteDialog
import com.example.ui.components.VehicleCard
import com.example.ui.components.VehicleDetailBottomSheet
import com.example.ui.theme.FlatBadgeBg
import com.example.ui.theme.FlatBadgeText
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityBorderMedium
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSecondaryContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySecondaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceContainer
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.viewmodel.SortOption
import com.example.ui.viewmodel.VehicleStats
import com.example.ui.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocietyVehicleApp(
    viewModel: VehicleViewModel,
    modifier: Modifier = Modifier
) {
    val currentSession by viewModel.currentSession.collectAsStateWithLifecycle()
    val authErrorMessage by viewModel.authErrorMessage.collectAsStateWithLifecycle()

    // If not logged in, show the Login Screen for 140 Flats + Admin
    val session = currentSession
    if (session == null) {
        LoginScreen(
            onMemberLogin = { flat, pin ->
                viewModel.loginAsMember(flat, pin)
            },
            onAdminLogin = { username, pass ->
                viewModel.loginAsAdmin(username, pass)
            },
            errorMessage = authErrorMessage,
            onClearError = { viewModel.clearAuthError() }
        )
        return
    }

    // Logged in Dashboard
    val vehicles by viewModel.filteredVehicles.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val selectedResidentFilter by viewModel.selectedResidentFilter.collectAsStateWithLifecycle()
    val selectedBlockFilter by viewModel.selectedBlockFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

    var showAddSheet by remember { mutableStateOf(false) }
    var vehicleToEdit by remember { mutableStateOf<VehicleEntity?>(null) }
    var vehicleForDetail by remember { mutableStateOf<VehicleEntity?>(null) }
    var vehicleForAlert by remember { mutableStateOf<VehicleEntity?>(null) }
    var showTopMenu by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showAdminOnlyDialog by remember { mutableStateOf(false) }
    var showConfirmClearDialog by remember { mutableStateOf(false) }
    var showBackupRestoreSheet by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }

    // Spinning animation for sync icon
    val infiniteTransition = rememberInfiniteTransition(label = "sync_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing)
        ),
        label = "spin_angle"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HighDensityBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Pearl Elegance",
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = HighDensityTextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Real-time Cloud status indicator
                            Surface(
                                shape = CircleShape,
                                color = if (syncStatus.isCloudActive) Color(0xFF10B981) else HighDensityTextSecondary,
                                modifier = Modifier.size(7.dp)
                            ) {}
                        }

                        // Role & Flat Badge
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (session.isAdmin) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = HighDensitySecondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = HighDensityOnSecondaryContainer,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "ADMIN • 140 FLATS CONTROL",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HighDensityOnSecondaryContainer
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = FlatBadgeBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Home,
                                            contentDescription = null,
                                            tint = FlatBadgeText,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "FLAT ${session.flatNumber} • LIVE VIEW",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FlatBadgeText
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                actions = {
                    // Real-Time Live Sync Button
                    IconButton(
                        onClick = { viewModel.triggerManualSync() },
                        modifier = Modifier.testTag("sync_btn")
                    ) {
                        Icon(
                            imageVector = if (syncStatus.isCloudActive) Icons.Default.Sync else Icons.Default.Refresh,
                            contentDescription = "Sync Cloud",
                            tint = if (syncStatus.isSyncing) HighDensityPrimary else HighDensityTextSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(if (syncStatus.isSyncing) spinAngle else 0f)
                        )
                    }

                    IconButton(
                        onClick = { showSortDialog = true },
                        modifier = Modifier.testTag("sort_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Sort Vehicles",
                            tint = HighDensityTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Avatar Icon Badge
                    Surface(
                        shape = CircleShape,
                        color = if (session.isAdmin) HighDensitySecondaryContainer else HighDensityPrimaryContainer,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable { showTopMenu = true }
                            .testTag("top_menu_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (session.isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                contentDescription = "Profile Options",
                                tint = if (session.isAdmin) HighDensityOnSecondaryContainer else HighDensityOnPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    DropdownMenu(
                        expanded = showTopMenu,
                        onDismissRequest = { showTopMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = session.displayName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = HighDensityTextPrimary
                                    )
                                    Text(
                                        text = if (session.isAdmin) "Access Control Center (Full Rights)" else "140 Society Member View",
                                        fontSize = 11.sp,
                                        color = HighDensityTextSecondary
                                    )
                                }
                            },
                            onClick = {}
                        )

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = { Text("Invite 140 Members / QR Code") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = HighDensityPrimary)
                            },
                            onClick = {
                                showTopMenu = false
                                showInviteDialog = true
                            }
                        )

                        if (session.isAdmin) {
                            DropdownMenuItem(
                                text = { Text("Backup & Restore Data") },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Backup, contentDescription = null, tint = HighDensityPrimary)
                                },
                                onClick = {
                                    showTopMenu = false
                                    showBackupRestoreSheet = true
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Clear All Vehicles", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                },
                                onClick = {
                                    showTopMenu = false
                                    showConfirmClearDialog = true
                                }
                            )
                        }

                        DropdownMenuItem(
                            text = { Text("About 140 Flats Registry") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Info, contentDescription = null)
                            },
                            onClick = {
                                showTopMenu = false
                                showInfoDialog = true
                            }
                        )

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = { Text("Switch Account / Logout", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                showTopMenu = false
                                viewModel.logout()
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HighDensityBg
                )
            )
        },
        floatingActionButton = {
            if (session.isAdmin) {
                // Admin FAB: Add new vehicle
                FloatingActionButton(
                    onClick = {
                        vehicleToEdit = null
                        showAddSheet = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = HighDensitySecondaryContainer,
                    contentColor = HighDensityOnSecondaryContainer,
                    modifier = Modifier
                        .size(56.dp)
                        .navigationBarsPadding()
                        .testTag("add_vehicle_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Vehicle (Admin)",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // 1. Search Bar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        placeholder = {
                            Text(
                                "Search by plate (e.g. GJ01), flat (A-304), owner...",
                                color = HighDensityTextSecondary,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = HighDensityTextSecondary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { viewModel.onSearchQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = HighDensityTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = HighDensitySurfaceVariant,
                            unfocusedContainerColor = HighDensitySurfaceVariant,
                            focusedBorderColor = HighDensityPrimary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("search_input_field")
                    )
                }
            }

            // 2. Society 140 Flats / Block Filter Chips
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // All Flats Chip
                    item {
                        HighDensityChip(
                            label = "All (140 Flats)",
                            isSelected = selectedBlockFilter == null,
                            onClick = { viewModel.onBlockFilterSelected(null) },
                            tag = "filter_block_all"
                        )
                    }

                    // My Flat (if member logged in)
                    if (session.isMember && session.flatNumber != null) {
                        item {
                            HighDensityChip(
                                label = "My Flat (${session.flatNumber})",
                                isSelected = selectedBlockFilter == "MY_FLAT",
                                onClick = {
                                    if (selectedBlockFilter == "MY_FLAT") viewModel.onBlockFilterSelected(null)
                                    else viewModel.onBlockFilterSelected("MY_FLAT")
                                },
                                tag = "filter_my_flat"
                            )
                        }
                    }

                    // Block A (42 flats)
                    item {
                        HighDensityChip(
                            label = "Block A (42)",
                            isSelected = selectedBlockFilter == "A",
                            onClick = {
                                if (selectedBlockFilter == "A") viewModel.onBlockFilterSelected(null)
                                else viewModel.onBlockFilterSelected("A")
                            },
                            tag = "filter_block_a"
                        )
                    }

                    // Block B (49 flats)
                    item {
                        HighDensityChip(
                            label = "Block B (49)",
                            isSelected = selectedBlockFilter == "B",
                            onClick = {
                                if (selectedBlockFilter == "B") viewModel.onBlockFilterSelected(null)
                                else viewModel.onBlockFilterSelected("B")
                            },
                            tag = "filter_block_b"
                        )
                    }

                    // Block C (49 flats)
                    item {
                        HighDensityChip(
                            label = "Block C (49)",
                            isSelected = selectedBlockFilter == "C",
                            onClick = {
                                if (selectedBlockFilter == "C") viewModel.onBlockFilterSelected(null)
                                else viewModel.onBlockFilterSelected("C")
                            },
                            tag = "filter_block_c"
                        )
                    }
                }
            }

            // 3. Vehicle Type & Resident Type Filters
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // 4 Wheelers Chip
                    item {
                        HighDensityChip(
                            label = "4W (${stats.fourWheelerCount})",
                            isSelected = selectedTypeFilter == VehicleType.FOUR_WHEELER,
                            onClick = {
                                if (selectedTypeFilter == VehicleType.FOUR_WHEELER) {
                                    viewModel.onTypeFilterSelected(null)
                                } else {
                                    viewModel.onTypeFilterSelected(VehicleType.FOUR_WHEELER)
                                }
                            },
                            tag = "filter_4w"
                        )
                    }

                    // 2 Wheelers Chip
                    item {
                        HighDensityChip(
                            label = "2W (${stats.twoWheelerCount})",
                            isSelected = selectedTypeFilter == VehicleType.TWO_WHEELER,
                            onClick = {
                                if (selectedTypeFilter == VehicleType.TWO_WHEELER) {
                                    viewModel.onTypeFilterSelected(null)
                                } else {
                                    viewModel.onTypeFilterSelected(VehicleType.TWO_WHEELER)
                                }
                            },
                            tag = "filter_2w"
                        )
                    }

                    // Owners Chip
                    item {
                        HighDensityChip(
                            label = "Owners",
                            isSelected = selectedResidentFilter == ResidentType.OWNER,
                            onClick = {
                                if (selectedResidentFilter == ResidentType.OWNER) {
                                    viewModel.onResidentFilterSelected(null)
                                } else {
                                    viewModel.onResidentFilterSelected(ResidentType.OWNER)
                                }
                            },
                            tag = "filter_owners"
                        )
                    }

                    // Tenants Chip
                    item {
                        HighDensityChip(
                            label = "Tenants",
                            isSelected = selectedResidentFilter == ResidentType.TENANT,
                            onClick = {
                                if (selectedResidentFilter == ResidentType.TENANT) {
                                    viewModel.onResidentFilterSelected(null)
                                } else {
                                    viewModel.onResidentFilterSelected(ResidentType.TENANT)
                                }
                            },
                            tag = "filter_tenants"
                        )
                    }
                }
            }

            // 4. Vehicle List
            if (vehicles.isEmpty()) {
                item {
                    EmptyVehiclesState(
                        searchQuery = searchQuery,
                        isAdmin = session.isAdmin,
                        onClearSearch = {
                            viewModel.onSearchQueryChange("")
                            viewModel.onTypeFilterSelected(null)
                            viewModel.onResidentFilterSelected(null)
                            viewModel.onBlockFilterSelected(null)
                        },
                        onAddNew = {
                            if (session.isAdmin) {
                                vehicleToEdit = null
                                showAddSheet = true
                            } else {
                                showAdminOnlyDialog = true
                            }
                        }
                    )
                }
            } else {
                items(
                    items = vehicles,
                    key = { it.id }
                ) { vehicle ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        VehicleCard(
                            vehicle = vehicle,
                            onClick = { vehicleForDetail = vehicle },
                            onEdit = {
                                if (session.isAdmin) {
                                    vehicleToEdit = vehicle
                                    showAddSheet = true
                                } else {
                                    showAdminOnlyDialog = true
                                }
                            },
                            onDelete = {
                                if (session.isAdmin) {
                                    viewModel.deleteVehicle(vehicle)
                                } else {
                                    showAdminOnlyDialog = true
                                }
                            },
                            onSendAlert = { vehicleForAlert = vehicle },
                            isAdmin = session.isAdmin,
                            currentUserFlat = session.flatNumber
                        )
                    }
                }
            }
        }
    }

    // Add / Edit Bottom Sheet (Admin only)
    if (showAddSheet && session.isAdmin) {
        AddEditVehicleBottomSheet(
            vehicleToEdit = vehicleToEdit,
            onDismiss = {
                showAddSheet = false
                vehicleToEdit = null
            },
            onSave = { id, type, reg, flat, name, contact, altContact, slot, model, color, sticker, resident, notes ->
                viewModel.saveVehicle(
                    id = id,
                    vehicleType = type,
                    registrationNumber = reg,
                    flatNumber = flat,
                    ownerName = name,
                    contactNumber = contact,
                    alternateContactNumber = altContact,
                    parkingSlot = slot,
                    makeModel = model,
                    color = color,
                    stickerNumber = sticker,
                    residentType = resident,
                    notes = notes
                )
            }
        )
    }

    // Full Details Sheet
    val detailVehicle = vehicleForDetail
    if (detailVehicle != null) {
        VehicleDetailBottomSheet(
            vehicle = detailVehicle,
            onDismiss = { vehicleForDetail = null },
            onEdit = { v ->
                if (session.isAdmin) {
                    vehicleForDetail = null
                    vehicleToEdit = v
                    showAddSheet = true
                } else {
                    showAdminOnlyDialog = true
                }
            },
            onDelete = { v ->
                if (session.isAdmin) {
                    viewModel.deleteVehicle(v)
                    vehicleForDetail = null
                } else {
                    showAdminOnlyDialog = true
                }
            },
            onSendAlert = { v ->
                vehicleForDetail = null
                vehicleForAlert = v
            },
            isAdmin = session.isAdmin
        )
    }

    // Quick Alert Sheet
    val alertVehicle = vehicleForAlert
    if (alertVehicle != null) {
        QuickAlertBottomSheet(
            vehicle = alertVehicle,
            onDismiss = { vehicleForAlert = null }
        )
    }

    // Admin Backup & Restore Bottom Sheet
    if (showBackupRestoreSheet && session.isAdmin) {
        AdminBackupRestoreBottomSheet(
            vehicles = vehicles,
            onDismiss = { showBackupRestoreSheet = false },
            onRestore = { jsonString, replaceAll ->
                viewModel.restoreFromJson(jsonString, replaceAll)
            },
            onPushToCloud = {
                viewModel.syncAllVehiclesToCloud()
            },
            onRemoveDuplicates = {
                viewModel.removeDuplicates()
            }
        )
    }

    // Society 140 Member Invite & QR Share Dialog
    if (showInviteDialog) {
        SocietyInviteDialog(
            onDismiss = { showInviteDialog = false }
        )
    }

    // Admin Only Notice Dialog
    if (showAdminOnlyDialog) {
        AlertDialog(
            onDismissRequest = { showAdminOnlyDialog = false },
            icon = {
                Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = HighDensityPrimary)
            },
            title = { Text("Admin Permission Required", color = HighDensityTextPrimary) },
            text = {
                Text(
                    "Only the Society Administrator has authorization to add, edit, or delete vehicle registry data.\n\n" +
                            "You are currently logged in as a resident (${session.displayName}).",
                    color = HighDensityTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAdminOnlyDialog = false }) {
                    Text("OK", color = HighDensityPrimary)
                }
            }
        )
    }

    // Sort Selection Dialog
    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Sort Vehicles By", color = HighDensityTextPrimary) },
            text = {
                Column {
                    SortOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.onSortOptionSelected(option)
                                    showSortDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.label,
                                fontWeight = if (sortOption == option) FontWeight.Bold else FontWeight.Normal,
                                color = if (sortOption == option) HighDensityPrimary else HighDensityTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text("Done", color = HighDensityPrimary)
                }
            }
        )
    }

    // Information Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Pearl Elegance Registry", color = HighDensityTextPrimary) },
            text = {
                Text(
                    "Pearl Elegance vehicle registry for 140 Member Flats across 3 blocks:\n\n" +
                            "• Block A: 101 to 706 (42 flats)\n" +
                            "• Block B: 101 to 707 (49 flats)\n" +
                            "• Block C: 101 to 707 (49 flats)\n" +
                            "• Total: 140 Flats + 1 Admin Account\n\n" +
                            "Real-Time Multi-Phone Sync:\n" +
                            "• When Admin adds, modifies or deletes vehicles, all 140 members' phones update in real time.\n" +
                            "• Members have read-only instant lookup, intercom contact, and security alerting.",
                    color = HighDensityTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Got It", color = HighDensityPrimary)
                }
            }
        )
    }

    // Confirm Clear All Dialog (Protects against accidental deletion)
    if (showConfirmClearDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmClearDialog = false },
            icon = {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            },
            title = { Text("Clear All Vehicle Data?", color = HighDensityTextPrimary) },
            text = {
                Text(
                    "This will delete all saved vehicle records in the database. Are you sure you want to proceed?",
                    color = HighDensityTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmClearDialog = false
                        viewModel.clearAllVehicles()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete All", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClearDialog = false }) {
                    Text("Cancel", color = HighDensityTextPrimary)
                }
            }
        )
    }
}

@Composable
fun HighDensityChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) HighDensityPrimaryContainer else HighDensitySurface,
        border = if (!isSelected) BorderStroke(1.dp, HighDensityBorderMedium) else null,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityTextSecondary
        )
    }
}

@Composable
fun EmptyVehiclesState(
    searchQuery: String,
    isAdmin: Boolean,
    onClearSearch: () -> Unit,
    onAddNew: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = HighDensityPrimaryContainer,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (searchQuery.isNotEmpty()) Icons.Outlined.SearchOff else Icons.Outlined.DirectionsCar,
                    contentDescription = null,
                    tint = HighDensityOnPrimaryContainer,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (searchQuery.isNotEmpty()) "No Vehicles Matching \"$searchQuery\"" else "No Vehicles Registered",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = HighDensityTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (searchQuery.isNotEmpty())
                "Check the registration plate number or flat number again."
            else if (isAdmin)
                "Register society 4-wheelers and 2-wheelers with flat and contact numbers."
            else
                "No registered vehicles currently listed.",
            fontSize = 13.sp,
            color = HighDensityTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (searchQuery.isNotEmpty()) {
            TextButton(onClick = onClearSearch) {
                Text("Clear Search & Filters", color = HighDensityPrimary)
            }
        } else if (isAdmin) {
            TextButton(onClick = onAddNew) {
                Text("+ Add First Vehicle", color = HighDensityPrimary)
            }
        }
    }
}
