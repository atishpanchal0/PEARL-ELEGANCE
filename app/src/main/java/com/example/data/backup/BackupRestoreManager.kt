package com.example.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.ResidentType
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupRestoreManager {

    private const val BACKUP_VERSION = 1
    private const val SOCIETY_NAME = "Pearl Elegance"

    /**
     * Converts a list of VehicleEntity objects into a formatted JSON backup string.
     */
    fun createBackupJson(vehicles: List<VehicleEntity>): String {
        val root = JSONObject()
        val now = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        
        root.put("version", BACKUP_VERSION)
        root.put("society", SOCIETY_NAME)
        root.put("exportedAtMillis", now)
        root.put("exportedAtDate", dateFormat.format(Date(now)))
        root.put("totalRecords", vehicles.size)

        val array = JSONArray()
        for (v in vehicles) {
            val obj = JSONObject()
            obj.put("registrationNumber", v.registrationNumber)
            obj.put("flatNumber", v.flatNumber)
            obj.put("ownerName", v.ownerName)
            obj.put("contactNumber", v.contactNumber)
            obj.put("alternateContactNumber", v.alternateContactNumber)
            obj.put("parkingSlot", v.parkingSlot)
            obj.put("vehicleType", v.vehicleType)
            obj.put("makeModel", v.makeModel)
            obj.put("color", v.color)
            obj.put("stickerNumber", v.stickerNumber)
            obj.put("residentType", v.residentType)
            obj.put("notes", v.notes)
            obj.put("createdAt", v.createdAt)
            array.put(obj)
        }
        root.put("vehicles", array)

        return root.toString(2)
    }

    /**
     * Parses a JSON string (either full backup object or raw vehicle array) into a list of VehicleEntity objects.
     */
    fun parseBackupJson(jsonString: String): Result<List<VehicleEntity>> {
        return runCatching {
            val trimmed = jsonString.trim()
            if (trimmed.isEmpty()) {
                throw IllegalArgumentException("Backup data is empty.")
            }

            val array = if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                root.optJSONArray("vehicles") ?: throw IllegalArgumentException("Missing 'vehicles' list in backup file.")
            } else if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                throw IllegalArgumentException("Invalid backup format. Expected JSON object or array.")
            }

            val resultList = mutableListOf<VehicleEntity>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val reg = obj.optString("registrationNumber", "").trim().uppercase()
                val flat = obj.optString("flatNumber", "").trim().uppercase()
                val owner = obj.optString("ownerName", "").trim()
                val contact = obj.optString("contactNumber", "").trim()
                val altContact = obj.optString("alternateContactNumber", "").trim()
                val slot = obj.optString("parkingSlot", "").trim()
                val type = obj.optString("vehicleType", VehicleType.FOUR_WHEELER.name).trim()
                val make = obj.optString("makeModel", "").trim()
                val color = obj.optString("color", "").trim()
                val sticker = obj.optString("stickerNumber", "").trim().uppercase()
                val resident = obj.optString("residentType", ResidentType.OWNER.name).trim()
                val notes = obj.optString("notes", "").trim()
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())

                if (reg.isNotEmpty() && flat.isNotEmpty()) {
                    resultList.add(
                        VehicleEntity(
                            id = 0L, // Will be generated or mapped on insert
                            registrationNumber = reg,
                            flatNumber = flat,
                            ownerName = owner,
                            contactNumber = contact,
                            alternateContactNumber = altContact,
                            parkingSlot = slot,
                            vehicleType = type,
                            makeModel = make,
                            color = color,
                            stickerNumber = sticker,
                            residentType = resident,
                            notes = notes,
                            createdAt = createdAt
                        )
                    )
                }
            }

            if (resultList.isEmpty()) {
                throw IllegalArgumentException("No valid vehicle entries found in the provided backup data.")
            }

            resultList
        }
    }

    /**
     * Writes the backup JSON string to a local cache file for sharing.
     */
    fun saveBackupToCacheFile(context: Context, jsonString: String): File {
        val backupDir = File(context.cacheDir, "backups").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(backupDir, "PearlElegance_Vehicles_Backup_$timeStamp.json")
        FileOutputStream(file).use { out ->
            out.write(jsonString.toByteArray(Charsets.UTF_8))
        }
        return file
    }

    /**
     * Launches the Android Share Sheet with the backup file.
     */
    fun shareBackupFile(context: Context, file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Pearl Elegance Vehicle Registry Backup")
            putExtra(Intent.EXTRA_TEXT, "Offline Backup file for Pearl Elegance Vehicle Database (${file.name})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(sendIntent, "Export & Save Backup File")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /**
     * Reads text content from a selected content Uri (e.g. from File Picker).
     */
    fun readTextFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                    reader.readText()
                }
            }
        }.getOrNull()
    }
}
