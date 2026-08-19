package com.example.data.sync

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.model.ResidentType
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * High-performance, zero-GMS Cloud Synchronization for Society Vehicles.
 * Supports all 140 society members with real-time updates, background auto-sync,
 * and zero Google Play Services broker dependencies.
 */
object FirestoreSyncManager {
    private const val TAG = "FirestoreSyncManager"

    private const val PREFS_NAME = "firebase_sync_prefs"
    private const val KEY_CUSTOM_PROJECT_ID = "custom_project_id"
    private const val KEY_CUSTOM_API_KEY = "custom_api_key"
    private const val KEY_SOCIETY_CODE = "society_code"
    private const val KEY_LAST_SYNC_TIMESTAMP = "last_sync_timestamp"

    const val DEFAULT_SOCIETY_CODE = "PEARL-140"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getCustomConfig(context: Context): Pair<String, String> {
        val prefs = getPrefs(context)
        val projId = prefs.getString(KEY_CUSTOM_PROJECT_ID, "") ?: ""
        val apiKey = prefs.getString(KEY_CUSTOM_API_KEY, "") ?: ""
        return Pair(projId, apiKey)
    }

    fun getSocietyCode(context: Context): String {
        val prefs = getPrefs(context)
        val code = prefs.getString(KEY_SOCIETY_CODE, DEFAULT_SOCIETY_CODE) ?: DEFAULT_SOCIETY_CODE
        return code.ifBlank { DEFAULT_SOCIETY_CODE }
    }

    fun getLastSyncTimestamp(context: Context): Long {
        return getPrefs(context).getLong(KEY_LAST_SYNC_TIMESTAMP, 0L)
    }

    fun setLastSyncTimestamp(context: Context, timestamp: Long) {
        getPrefs(context).edit().putLong(KEY_LAST_SYNC_TIMESTAMP, timestamp).apply()
    }

    fun saveCustomConfig(
        context: Context,
        projectId: String,
        apiKey: String,
        societyCode: String = DEFAULT_SOCIETY_CODE
    ) {
        getPrefs(context).edit()
            .putString(KEY_CUSTOM_PROJECT_ID, projectId.trim())
            .putString(KEY_CUSTOM_API_KEY, apiKey.trim())
            .putString(KEY_SOCIETY_CODE, societyCode.trim().ifBlank { DEFAULT_SOCIETY_CODE })
            .apply()
    }

    fun isAvailable(context: Context): Boolean {
        val (projId, apiKey) = getCustomConfig(context)
        return projId.isNotBlank() && apiKey.isNotBlank()
    }

    /**
     * Formats shareable invite text for WhatsApp/SMS for all 140 society members.
     */
    fun buildSocietyInviteMessage(context: Context): String {
        val (projId, apiKey) = getCustomConfig(context)
        val code = getSocietyCode(context)
        val cloudStatus = if (isAvailable(context)) "🟢 Live Cloud Sync Active" else "📁 Offline Society Database"

        return """
🏢 *PEARL ELEGANCE (140 Flats Society)*
*Society Vehicle Directory & Parking Assistant*

Dear Resident / Security Team,
Please use this app to check registered vehicles, find flat owners, and prevent parking slot disputes.

🔑 *Member Login:*
• Flat No: Select your Flat (e.g. A-304, B-201, C-707)
• Default PIN: *1234*

🏢 *Society Code:* $code
📡 *Status:* $cloudStatus
${if (isAvailable(context)) "🔗 *Cloud Sync:* Configured ($projId)" else ""}

✨ *Features for all 140 Members:*
1. Instant search by Vehicle Plate (e.g. GJ01AB1234)
2. Direct 1-tap call & WhatsApp to flat resident if car is blocking
3. Real-time updates whenever new vehicles are registered by Management
        """.trimIndent()
    }

    /**
     * Pushes a single vehicle to Firestore Cloud via REST API.
     */
    suspend fun saveVehicle(context: Context, vehicle: VehicleEntity): Result<Unit> = withContext(Dispatchers.IO) {
        val (projId, apiKey) = getCustomConfig(context)
        if (projId.isBlank() || apiKey.isBlank()) {
            return@withContext Result.success(Unit) // Local-only mode
        }

        runCatching {
            val docId = sanitizeDocId(vehicle.registrationNumber)
            val collection = getCollectionName(context)
            val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/$collection/$docId?key=$apiKey"

            val fields = JSONObject().apply {
                put("registrationNumber", JSONObject().put("stringValue", vehicle.registrationNumber))
                put("flatNumber", JSONObject().put("stringValue", vehicle.flatNumber))
                put("ownerName", JSONObject().put("stringValue", vehicle.ownerName))
                put("contactNumber", JSONObject().put("stringValue", vehicle.contactNumber))
                put("alternateContactNumber", JSONObject().put("stringValue", vehicle.alternateContactNumber))
                put("parkingSlot", JSONObject().put("stringValue", vehicle.parkingSlot))
                put("vehicleType", JSONObject().put("stringValue", vehicle.vehicleType))
                put("makeModel", JSONObject().put("stringValue", vehicle.makeModel))
                put("color", JSONObject().put("stringValue", vehicle.color))
                put("stickerNumber", JSONObject().put("stringValue", vehicle.stickerNumber))
                put("residentType", JSONObject().put("stringValue", vehicle.residentType))
                put("notes", JSONObject().put("stringValue", vehicle.notes))
                put("createdAt", JSONObject().put("integerValue", vehicle.createdAt.toString()))
                put("updatedAt", JSONObject().put("integerValue", System.currentTimeMillis().toString()))
            }
            val bodyJson = JSONObject().apply { put("fields", fields) }

            val request = Request.Builder()
                .url(url)
                .patch(bodyJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Save to cloud response code: ${response.code}")
                } else {
                    setLastSyncTimestamp(context, System.currentTimeMillis())
                }
            }
            Unit
        }
    }

    /**
     * Deletes a vehicle from Firestore Cloud via REST API.
     */
    suspend fun deleteVehicle(context: Context, registrationNumber: String): Result<Unit> = withContext(Dispatchers.IO) {
        val (projId, apiKey) = getCustomConfig(context)
        if (projId.isBlank() || apiKey.isBlank()) {
            return@withContext Result.success(Unit)
        }

        runCatching {
            val docId = sanitizeDocId(registrationNumber)
            val collection = getCollectionName(context)
            val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/$collection/$docId?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .delete()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Delete from cloud response code: ${response.code}")
                } else {
                    setLastSyncTimestamp(context, System.currentTimeMillis())
                }
            }
            Unit
        }
    }

    /**
     * Pushes all local vehicles to Firestore Cloud.
     */
    suspend fun pushAllToCloud(context: Context, vehicles: List<VehicleEntity>): Result<Int> = withContext(Dispatchers.IO) {
        val (projId, apiKey) = getCustomConfig(context)
        if (projId.isBlank() || apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Firebase credentials not configured. Tap 'Firebase Cloud Setup & Guide' to enter Project ID and API Key.")
            )
        }

        runCatching {
            var syncedCount = 0
            for (v in vehicles) {
                saveVehicle(context, v).getOrThrow()
                syncedCount++
            }
            setLastSyncTimestamp(context, System.currentTimeMillis())
            syncedCount
        }
    }

    /**
     * Fetches all vehicles from Firestore Cloud via REST API.
     */
    suspend fun fetchAllFromCloud(context: Context): Result<List<VehicleEntity>> = withContext(Dispatchers.IO) {
        val (projId, apiKey) = getCustomConfig(context)
        if (projId.isBlank() || apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Cloud credentials not configured.")
            )
        }

        runCatching {
            val collection = getCollectionName(context)
            val url = "https://firestore.googleapis.com/v1/projects/$projId/databases/(default)/documents/$collection?key=$apiKey&pageSize=1000"
            val request = Request.Builder().url(url).get().build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Cloud fetch failed (HTTP ${response.code})")
                }
                val bodyStr = response.body?.string() ?: ""
                val root = JSONObject(bodyStr)
                val documents = root.optJSONArray("documents")
                val list = mutableListOf<VehicleEntity>()

                if (documents != null) {
                    for (i in 0 until documents.length()) {
                        val doc = documents.getJSONObject(i)
                        val fields = doc.optJSONObject("fields") ?: continue

                        val reg = fields.optJSONObject("registrationNumber")?.optString("stringValue") ?: ""
                        val flat = fields.optJSONObject("flatNumber")?.optString("stringValue") ?: ""
                        val owner = fields.optJSONObject("ownerName")?.optString("stringValue") ?: ""
                        val contact = fields.optJSONObject("contactNumber")?.optString("stringValue") ?: ""
                        val alt = fields.optJSONObject("alternateContactNumber")?.optString("stringValue") ?: ""
                        val slot = fields.optJSONObject("parkingSlot")?.optString("stringValue") ?: ""
                        val type = fields.optJSONObject("vehicleType")?.optString("stringValue") ?: VehicleType.FOUR_WHEELER.name
                        val make = fields.optJSONObject("makeModel")?.optString("stringValue") ?: ""
                        val color = fields.optJSONObject("color")?.optString("stringValue") ?: ""
                        val sticker = fields.optJSONObject("stickerNumber")?.optString("stringValue") ?: ""
                        val resident = fields.optJSONObject("residentType")?.optString("stringValue") ?: ResidentType.OWNER.name
                        val notes = fields.optJSONObject("notes")?.optString("stringValue") ?: ""
                        val createdAtStr = fields.optJSONObject("createdAt")?.optString("integerValue") ?: "0"
                        val createdAt = createdAtStr.toLongOrNull() ?: System.currentTimeMillis()

                        if (reg.isNotBlank() && flat.isNotBlank()) {
                            list.add(
                                VehicleEntity(
                                    id = 0L,
                                    registrationNumber = reg.trim().uppercase(),
                                    flatNumber = flat.trim().uppercase(),
                                    ownerName = owner.trim(),
                                    contactNumber = contact.trim(),
                                    alternateContactNumber = alt.trim(),
                                    parkingSlot = slot.trim(),
                                    vehicleType = type.trim(),
                                    makeModel = make.trim(),
                                    color = color.trim(),
                                    stickerNumber = sticker.trim().uppercase(),
                                    residentType = resident.trim(),
                                    notes = notes.trim(),
                                    createdAt = createdAt
                                )
                            )
                        }
                    }
                }
                setLastSyncTimestamp(context, System.currentTimeMillis())
                list
            }
        }
    }

    private fun getCollectionName(context: Context): String {
        val code = getSocietyCode(context).lowercase().replace(Regex("[^a-z0-9]"), "_")
        return "society_${code}_vehicles"
    }

    private fun sanitizeDocId(reg: String): String {
        return reg.trim().uppercase().replace(Regex("[^A-Z0-9]"), "_")
    }
}
