package com.example.ui.components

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ResidentType
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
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
fun AddEditVehicleBottomSheet(
    vehicleToEdit: VehicleEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        vehicleType: VehicleType,
        registrationNumber: String,
        flatNumber: String,
        ownerName: String,
        contactNumber: String,
        alternateContactNumber: String,
        parkingSlot: String,
        makeModel: String,
        color: String,
        stickerNumber: String,
        residentType: ResidentType,
        notes: String
    ) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var vehicleType by remember(vehicleToEdit) {
        mutableStateOf(
            if (vehicleToEdit != null) VehicleType.fromString(vehicleToEdit.vehicleType)
            else VehicleType.FOUR_WHEELER
        )
    }
    var registrationNumber by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.registrationNumber ?: "")
    }
    var flatNumber by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.flatNumber ?: "")
    }
    var ownerName by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.ownerName ?: "")
    }
    var contactNumber by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.contactNumber ?: "")
    }
    var alternateContactNumber by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.alternateContactNumber ?: "")
    }
    var parkingSlot by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.parkingSlot ?: "")
    }
    var makeModel by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.makeModel ?: "")
    }
    var color by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.color ?: "")
    }
    var stickerNumber by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.stickerNumber ?: "")
    }
    var residentType by remember(vehicleToEdit) {
        mutableStateOf(
            if (vehicleToEdit != null) ResidentType.fromString(vehicleToEdit.residentType)
            else ResidentType.OWNER
        )
    }
    var notes by remember(vehicleToEdit) {
        mutableStateOf(vehicleToEdit?.notes ?: "")
    }

    var showError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = HighDensityBg,
        modifier = Modifier.imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (vehicleToEdit == null) "Add Society Vehicle" else "Edit Vehicle Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextPrimary
                    )
                    Text(
                        text = "Fill registration, resident and flat details",
                        style = MaterialTheme.typography.bodySmall,
                        color = HighDensityTextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = HighDensityTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Vehicle Type Selector (4-Wheeler vs 2-Wheeler)
            Text(
                text = "Vehicle Category *",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = HighDensityTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 4-Wheeler Card Option
                val is4W = vehicleType == VehicleType.FOUR_WHEELER
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { vehicleType = VehicleType.FOUR_WHEELER }
                        .testTag("type_4w_option"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (is4W) FourWheelerIconBg else HighDensitySurface,
                    border = if (is4W) BorderStroke(2.dp, FourWheelerIconTint) else BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "4 Wheeler",
                            tint = if (is4W) FourWheelerIconTint else HighDensityTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "4 Wheeler (Car)",
                            fontWeight = if (is4W) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (is4W) FourWheelerIconTint else HighDensityTextSecondary
                        )
                    }
                }

                // 2-Wheeler Card Option
                val is2W = vehicleType == VehicleType.TWO_WHEELER
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { vehicleType = VehicleType.TWO_WHEELER }
                        .testTag("type_2w_option"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (is2W) TwoWheelerIconBg else HighDensitySurface,
                    border = if (is2W) BorderStroke(2.dp, TwoWheelerIconTint) else BorderStroke(1.dp, HighDensityBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TwoWheeler,
                            contentDescription = "2 Wheeler",
                            tint = if (is2W) TwoWheelerIconTint else HighDensityTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "2 Wheeler (Bike)",
                            fontWeight = if (is2W) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (is2W) TwoWheelerIconTint else HighDensityTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Registration Number (Mandatory)
            OutlinedTextField(
                value = registrationNumber,
                onValueChange = { registrationNumber = it.uppercase() },
                label = { Text("Registration / Plate Number *") },
                placeholder = { Text("e.g. MH 12 AB 1234") },
                leadingIcon = {
                    Icon(
                        imageVector = if (vehicleType == VehicleType.FOUR_WHEELER) Icons.Default.DirectionsCar else Icons.Default.TwoWheeler,
                        contentDescription = "Plate",
                        tint = HighDensityPrimary
                    )
                },
                isError = showError && registrationNumber.isBlank(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = HighDensitySurface,
                    unfocusedContainerColor = HighDensitySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_reg_number")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Flat Number & Resident Type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Flat Number (Mandatory)
                OutlinedTextField(
                    value = flatNumber,
                    onValueChange = { flatNumber = it.uppercase() },
                    label = { Text("Flat Number *") },
                    placeholder = { Text("e.g. A-402, B-105") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Home, contentDescription = "Flat", tint = HighDensityPrimary)
                    },
                    isError = showError && flatNumber.isBlank(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = HighDensitySurface,
                        unfocusedContainerColor = HighDensitySurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_flat_number")
                )

                // Parking Slot
                OutlinedTextField(
                    value = parkingSlot,
                    onValueChange = { parkingSlot = it },
                    label = { Text("Parking Slot") },
                    placeholder = { Text("e.g. P-14 / B1") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Slot", tint = HighDensityPrimary)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = HighDensitySurface,
                        unfocusedContainerColor = HighDensitySurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_parking_slot")
                )
            }

            // Quick Block Prefixes for Admin
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("140 Flats:", fontSize = 11.sp, color = HighDensityTextSecondary)
                listOf("A-", "B-", "C-").forEach { prefix ->
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = HighDensitySurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable {
                                if (!flatNumber.startsWith(prefix)) {
                                    flatNumber = prefix
                                }
                            }
                    ) {
                        Text(
                            text = "Block $prefix",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Owner Name & Contact Number
            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                label = { Text("Owner / Resident Name *") },
                placeholder = { Text("e.g. Rahul Sharma") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Person, contentDescription = "Name", tint = HighDensityPrimary)
                },
                isError = showError && ownerName.isBlank(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = HighDensitySurface,
                    unfocusedContainerColor = HighDensitySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_owner_name")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = contactNumber,
                onValueChange = { contactNumber = it },
                label = { Text("Contact Phone Number *") },
                placeholder = { Text("e.g. +91 98765 43210") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Phone", tint = HighDensityPrimary)
                },
                isError = showError && contactNumber.isBlank(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = HighDensitySurface,
                    unfocusedContainerColor = HighDensitySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_contact_number")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Alternative Contact Number (Optional)
            OutlinedTextField(
                value = alternateContactNumber,
                onValueChange = { alternateContactNumber = it },
                label = { Text("Alternative Number (Optional)") },
                placeholder = { Text("e.g. +91 98765 00000") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Alternative Phone", tint = HighDensityPrimary)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = HighDensitySurface,
                    unfocusedContainerColor = HighDensitySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_alternate_contact_number")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Resident Category Chips
            Text(
                text = "Resident Category",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = HighDensityTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResidentType.entries.forEach { res ->
                    FilterChip(
                        selected = residentType == res,
                        onClick = { residentType = res },
                        label = { Text(res.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HighDensityPrimaryContainer,
                            selectedLabelColor = HighDensityOnPrimaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Make/Model & Color
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = makeModel,
                    onValueChange = { makeModel = it },
                    label = { Text("Make / Model") },
                    placeholder = { Text(if (vehicleType == VehicleType.FOUR_WHEELER) "e.g. Honda City" else "e.g. Activa 6G") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = HighDensitySurface,
                        unfocusedContainerColor = HighDensitySurface
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("input_make_model")
                )

                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("Color") },
                    placeholder = { Text("e.g. Silver") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Palette, contentDescription = "Color", tint = HighDensityPrimary)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = HighDensitySurface,
                        unfocusedContainerColor = HighDensitySurface
                    ),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("input_color")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sticker Number / Society Pass
            OutlinedTextField(
                value = stickerNumber,
                onValueChange = { stickerNumber = it.uppercase() },
                label = { Text("Society Sticker / Pass ID") },
                placeholder = { Text("e.g. SOC-2024-088") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.QrCode, contentDescription = "Sticker", tint = HighDensityPrimary)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = HighDensitySurface,
                    unfocusedContainerColor = HighDensitySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_sticker_number")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Additional Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Security Remarks") },
                placeholder = { Text("e.g. Authorized visitor / EV point connected") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = HighDensitySurface,
                    unfocusedContainerColor = HighDensitySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_notes")
            )

            if (showError) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Please fill all required fields (*)",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save Button
            Button(
                onClick = {
                    if (registrationNumber.isBlank() || flatNumber.isBlank() || ownerName.isBlank() || contactNumber.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            vehicleToEdit?.id ?: 0L,
                            vehicleType,
                            registrationNumber,
                            flatNumber,
                            ownerName,
                            contactNumber,
                            alternateContactNumber,
                            parkingSlot,
                            makeModel,
                            color,
                            stickerNumber,
                            residentType,
                            notes
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_vehicle_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HighDensityPrimary,
                    contentColor = HighDensityOnPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (vehicleToEdit == null) "Save Vehicle Details" else "Update Vehicle Details",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
