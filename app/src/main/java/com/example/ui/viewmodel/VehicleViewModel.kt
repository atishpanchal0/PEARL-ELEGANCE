package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupRestoreManager
import com.example.data.local.VehicleDatabase
import com.example.data.model.AuthSession
import com.example.data.model.ResidentType
import com.example.data.model.SocietyDirectory
import com.example.data.model.UserRole
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
import com.example.data.repository.VehicleRepository
import com.example.data.sync.FirestoreSyncManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    RECENT("Recently Added"),
    FLAT_ASC("Flat Number (A-Z)"),
    REG_ASC("Plate Number (A-Z)"),
    OWNER_ASC("Owner Name (A-Z)")
}

data class VehicleStats(
    val totalCount: Int = 0,
    val fourWheelerCount: Int = 0,
    val twoWheelerCount: Int = 0,
    val totalFlats: Int = 0
)

data class SyncStatus(
    val isSyncing: Boolean = false,
    val isCloudActive: Boolean = false,
    val societyCode: String = "PEARL-140",
    val lastSyncTimestamp: Long = 0L,
    val statusMessage: String? = null
)

private data class FilterState(
    val query: String,
    val typeFilter: VehicleType?,
    val resFilter: ResidentType?,
    val blockFilter: String?,
    val sort: SortOption,
    val session: AuthSession?
)

class VehicleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VehicleRepository

    // Authentication State
    private val _currentSession = MutableStateFlow<AuthSession?>(null)
    val currentSession: StateFlow<AuthSession?> = _currentSession.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow<VehicleType?>(null)
    val selectedTypeFilter: StateFlow<VehicleType?> = _selectedTypeFilter.asStateFlow()

    private val _selectedResidentFilter = MutableStateFlow<ResidentType?>(null)
    val selectedResidentFilter: StateFlow<ResidentType?> = _selectedResidentFilter.asStateFlow()

    private val _selectedBlockFilter = MutableStateFlow<String?>(null) // "A", "B", "C", "MY_FLAT"
    val selectedBlockFilter: StateFlow<String?> = _selectedBlockFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.RECENT)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _activeVehicle = MutableStateFlow<VehicleEntity?>(null)
    val activeVehicle: StateFlow<VehicleEntity?> = _activeVehicle.asStateFlow()

    private val _syncStatus = MutableStateFlow(
        SyncStatus(
            isSyncing = false,
            isCloudActive = FirestoreSyncManager.isAvailable(application),
            societyCode = FirestoreSyncManager.getSocietyCode(application),
            lastSyncTimestamp = FirestoreSyncManager.getLastSyncTimestamp(application)
        )
    )
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    val allVehicles: StateFlow<List<VehicleEntity>>

    val filteredVehicles: StateFlow<List<VehicleEntity>>

    val stats: StateFlow<VehicleStats>

    init {
        val db = VehicleDatabase.getDatabase(application)
        repository = VehicleRepository(db.vehicleDao())

        allVehicles = repository.allVehicles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        stats = allVehicles.combine(_searchQuery) { list, _ ->
            VehicleStats(
                totalCount = list.size,
                fourWheelerCount = list.count { it.vehicleType == VehicleType.FOUR_WHEELER.name },
                twoWheelerCount = list.count { it.vehicleType == VehicleType.TWO_WHEELER.name },
                totalFlats = list.map { it.flatNumber.trim().uppercase() }.filter { it.isNotEmpty() }.distinct().size
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VehicleStats()
        )

        // Clean up any historical duplicate entries on startup
        viewModelScope.launch {
            repository.deduplicateExistingVehicles()
        }

        // Start background real-time sync loop for all 140 members
        startRealtimeBackgroundSync()

        // Combine filter params into intermediate flow
        val filterParams1 = combine(_searchQuery, _selectedTypeFilter, _selectedResidentFilter) { q, t, r ->
            Triple(q, t, r)
        }
        val filterParams2 = combine(_selectedBlockFilter, _sortOption, _currentSession) { b, s, sess ->
            Triple(b, s, sess)
        }
        val filterStateFlow = combine(filterParams1, filterParams2) { p1, p2 ->
            FilterState(
                query = p1.first,
                typeFilter = p1.second,
                resFilter = p1.third,
                blockFilter = p2.first,
                sort = p2.second,
                session = p2.third
            )
        }

        filteredVehicles = combine(allVehicles, filterStateFlow) { vehicles, filterState ->
            var list = vehicles

            // Block / My Flat Filter
            val blockFilter = filterState.blockFilter
            if (!blockFilter.isNullOrBlank()) {
                list = when (blockFilter) {
                    "MY_FLAT" -> {
                        val myFlat = filterState.session?.flatNumber?.trim()?.uppercase() ?: ""
                        if (myFlat.isNotEmpty()) list.filter { it.flatNumber.trim().uppercase() == myFlat } else list
                    }
                    "A" -> list.filter { it.flatNumber.trim().uppercase().startsWith("A") }
                    "B" -> list.filter { it.flatNumber.trim().uppercase().startsWith("B") }
                    "C" -> list.filter { it.flatNumber.trim().uppercase().startsWith("C") }
                    else -> list
                }
            }

            val query = filterState.query
            if (query.isNotBlank()) {
                val q = query.trim().lowercase()
                list = list.filter { v ->
                    v.registrationNumber.lowercase().contains(q) ||
                            v.flatNumber.lowercase().contains(q) ||
                            v.ownerName.lowercase().contains(q) ||
                            v.contactNumber.lowercase().contains(q) ||
                            v.alternateContactNumber.lowercase().contains(q) ||
                            v.parkingSlot.lowercase().contains(q) ||
                            v.makeModel.lowercase().contains(q) ||
                            v.color.lowercase().contains(q) ||
                            v.stickerNumber.lowercase().contains(q)
                }
            }

            val typeFilter = filterState.typeFilter
            if (typeFilter != null) {
                list = list.filter { it.vehicleType == typeFilter.name }
            }

            val resFilter = filterState.resFilter
            if (resFilter != null) {
                list = list.filter { it.residentType == resFilter.name }
            }

            when (filterState.sort) {
                SortOption.RECENT -> list.sortedByDescending { it.id }
                SortOption.FLAT_ASC -> list.sortedBy { it.flatNumber }
                SortOption.REG_ASC -> list.sortedBy { it.registrationNumber }
                SortOption.OWNER_ASC -> list.sortedBy { it.ownerName.lowercase() }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    private fun startRealtimeBackgroundSync() {
        viewModelScope.launch {
            // Initial sync on startup
            fetchFromCloudInternal()

            // Continuous background sync loop every 15 seconds
            while (isActive) {
                delay(15_000)
                if (FirestoreSyncManager.isAvailable(getApplication())) {
                    fetchFromCloudInternal(isSilent = true)
                }
            }
        }
    }

    private suspend fun fetchFromCloudInternal(isSilent: Boolean = false) {
        val app = getApplication<Application>()
        val isCloudAvailable = FirestoreSyncManager.isAvailable(app)

        if (!isCloudAvailable) {
            _syncStatus.value = _syncStatus.value.copy(
                isSyncing = false,
                isCloudActive = false,
                societyCode = FirestoreSyncManager.getSocietyCode(app)
            )
            return
        }

        if (!isSilent) {
            _syncStatus.value = _syncStatus.value.copy(isSyncing = true)
        }

        val result = FirestoreSyncManager.fetchAllFromCloud(app)
        val list = result.getOrNull()

        if (list != null) {
            if (list.isNotEmpty()) {
                repository.restoreVehicles(list, replaceAll = false)
            }
            _syncStatus.value = SyncStatus(
                isSyncing = false,
                isCloudActive = true,
                societyCode = FirestoreSyncManager.getSocietyCode(app),
                lastSyncTimestamp = System.currentTimeMillis(),
                statusMessage = "Synced ${list.size} society vehicles"
            )
        } else {
            val error = result.exceptionOrNull()?.message
            _syncStatus.value = _syncStatus.value.copy(
                isSyncing = false,
                isCloudActive = true,
                statusMessage = if (!isSilent) error else _syncStatus.value.statusMessage
            )
        }
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            _syncStatus.value = _syncStatus.value.copy(isSyncing = true)
            fetchFromCloudInternal(isSilent = false)
        }
    }

    // --- Authentication ---

    fun loginAsMember(flatNumber: String, pin: String): Boolean {
        val cleanFlat = flatNumber.trim().uppercase()
        if (cleanFlat.isEmpty()) {
            _authErrorMessage.value = "Please select your Flat Number (140 Flats available)"
            return false
        }
        if (!SocietyDirectory.ALL_FLATS.contains(cleanFlat)) {
            _authErrorMessage.value = "Flat $cleanFlat is not found in Pearl Elegance Society."
            return false
        }
        if (pin.trim() != SocietyDirectory.MEMBER_DEFAULT_PIN) {
            _authErrorMessage.value = "Invalid Member PIN. Default PIN is 1234."
            return false
        }

        val block = when {
            cleanFlat.startsWith("A") -> "Block A"
            cleanFlat.startsWith("B") -> "Block B"
            cleanFlat.startsWith("C") -> "Block C"
            else -> "Member"
        }

        _authErrorMessage.value = null
        _currentSession.value = AuthSession(
            role = UserRole.MEMBER,
            flatNumber = cleanFlat,
            block = block,
            displayName = "Flat $cleanFlat Resident"
        )
        return true
    }

    fun loginAsAdmin(username: String, pass: String): Boolean {
        if (username.trim().lowercase() != SocietyDirectory.ADMIN_USERNAME ||
            pass != SocietyDirectory.ADMIN_DEFAULT_PASSWORD
        ) {
            _authErrorMessage.value = "Invalid Admin credentials. (Default: admin / admin)"
            return false
        }

        _authErrorMessage.value = null
        _currentSession.value = AuthSession(
            role = UserRole.ADMIN,
            flatNumber = null,
            block = null,
            displayName = "Access Control Center"
        )
        return true
    }

    fun logout() {
        _currentSession.value = null
        _authErrorMessage.value = null
        _searchQuery.value = ""
    }

    fun clearAuthError() {
        _authErrorMessage.value = null
    }

    // --- Search and Filters ---

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onTypeFilterSelected(type: VehicleType?) {
        _selectedTypeFilter.value = type
    }

    fun onResidentFilterSelected(res: ResidentType?) {
        _selectedResidentFilter.value = res
    }

    fun onBlockFilterSelected(block: String?) {
        _selectedBlockFilter.value = block
    }

    fun onSortOptionSelected(sort: SortOption) {
        _sortOption.value = sort
    }

    fun setActiveVehicle(vehicle: VehicleEntity?) {
        _activeVehicle.value = vehicle
    }

    // --- Data Management (Admin Guarded with Real-Time Cloud Broadcast) ---

    fun saveVehicle(
        id: Long = 0,
        vehicleType: VehicleType,
        registrationNumber: String,
        flatNumber: String,
        ownerName: String,
        contactNumber: String,
        alternateContactNumber: String = "",
        parkingSlot: String,
        makeModel: String,
        color: String,
        stickerNumber: String,
        residentType: ResidentType,
        notes: String
    ): Boolean {
        if (_currentSession.value?.isAdmin != true) {
            return false
        }

        viewModelScope.launch {
            val formattedReg = registrationNumber.trim().uppercase()
            val entity = VehicleEntity(
                id = id,
                vehicleType = vehicleType.name,
                registrationNumber = formattedReg,
                flatNumber = flatNumber.trim().uppercase(),
                ownerName = ownerName.trim(),
                contactNumber = contactNumber.trim(),
                alternateContactNumber = alternateContactNumber.trim(),
                parkingSlot = parkingSlot.trim(),
                makeModel = makeModel.trim(),
                color = color.trim(),
                stickerNumber = stickerNumber.trim().uppercase(),
                residentType = residentType.name,
                notes = notes.trim()
            )
            if (id == 0L) {
                repository.insertVehicle(entity)
            } else {
                repository.updateVehicle(entity)
            }
            // Instant Cloud Broadcast to all 140 members
            FirestoreSyncManager.saveVehicle(getApplication(), entity)
            _syncStatus.value = _syncStatus.value.copy(lastSyncTimestamp = System.currentTimeMillis())
        }
        return true
    }

    fun deleteVehicle(vehicle: VehicleEntity): Boolean {
        if (_currentSession.value?.isAdmin != true) {
            return false
        }

        viewModelScope.launch {
            repository.deleteVehicle(vehicle)
            // Instant Cloud Broadcast deletion
            FirestoreSyncManager.deleteVehicle(getApplication(), vehicle.registrationNumber)
            _syncStatus.value = _syncStatus.value.copy(lastSyncTimestamp = System.currentTimeMillis())
        }
        return true
    }

    fun clearAllVehicles(): Boolean {
        if (_currentSession.value?.isAdmin != true) {
            return false
        }
        viewModelScope.launch {
            repository.clearAllVehicles()
        }
        return true
    }

    suspend fun syncAllVehiclesToCloud(): Result<Int> {
        if (_currentSession.value?.isAdmin != true) {
            return Result.failure(IllegalAccessException("Only Admin can trigger cloud sync."))
        }
        _syncStatus.value = _syncStatus.value.copy(isSyncing = true)
        val result = FirestoreSyncManager.pushAllToCloud(getApplication(), allVehicles.value)
        _syncStatus.value = _syncStatus.value.copy(
            isSyncing = false,
            isCloudActive = FirestoreSyncManager.isAvailable(getApplication()),
            lastSyncTimestamp = System.currentTimeMillis()
        )
        return result
    }

    // --- Admin Backup & Privacy Restore ---

    fun generateBackupJson(): String? {
        if (_currentSession.value?.isAdmin != true) {
            return null
        }
        return BackupRestoreManager.createBackupJson(allVehicles.value)
    }

    suspend fun restoreFromJson(
        jsonString: String,
        replaceAll: Boolean
    ): Result<Int> {
        if (_currentSession.value?.isAdmin != true) {
            return Result.failure(IllegalAccessException("Only Admin can perform restore."))
        }

        val parseResult = BackupRestoreManager.parseBackupJson(jsonString)
        if (parseResult.isFailure) {
            return Result.failure(parseResult.exceptionOrNull() ?: Exception("Failed to parse backup."))
        }

        val vehicles = parseResult.getOrThrow()
        repository.restoreVehicles(vehicles, replaceAll = replaceAll)
        // Push restored dataset to cloud for all 140 members
        FirestoreSyncManager.pushAllToCloud(getApplication(), vehicles)
        _syncStatus.value = _syncStatus.value.copy(lastSyncTimestamp = System.currentTimeMillis())
        return Result.success(vehicles.size)
    }

    suspend fun removeDuplicates(): Int {
        return repository.deduplicateExistingVehicles()
    }
}
