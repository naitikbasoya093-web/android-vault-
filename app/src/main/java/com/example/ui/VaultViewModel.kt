package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AutoLockTimeout
import com.example.data.CloudVaultRepository
import com.example.data.DocumentCategory
import com.example.data.SecurityPreferences
import com.example.data.SecuritySettings
import com.example.data.UserProfile
import com.example.data.VaultDatabase
import com.example.data.VaultDocument
import com.example.data.VaultFileManager
import com.example.data.VaultRepository
import com.example.security.BiometricHelper
import com.example.security.BiometricStatus
import com.example.security.CryptoManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VaultTab(val label: String) {
    HOME("Vault"),
    CATEGORIES("Types"),
    WALLET("Wallet"),
    SETTINGS("Security")
}

data class VaultUiState(
    val settings: SecuritySettings = SecuritySettings(),
    val settingsLoaded: Boolean = false,
    val isUnlocked: Boolean = false,
    val biometricStatus: BiometricStatus = BiometricStatus.UNAVAILABLE,
    val keystoreReady: Boolean = true,
    val selectedCategory: DocumentCategory? = null,
    val searchQuery: String = "",
    val favoritesOnly: Boolean = false,
    val isGridView: Boolean = false,
    val documents: List<VaultDocument> = emptyList(),
    val filteredDocuments: List<VaultDocument> = emptyList(),
    val userProfile: UserProfile? = null,
    val cloudSyncMessage: String = "Cloud backup active",
    val lockError: String? = null,
    val lockoutRemainingSeconds: Int = 0,
    val snackbarMessage: String? = null,
    val lastBackgroundTimeMs: Long = 0L
)

class VaultViewModel(
    application: Application,
    private val cloudRepo: CloudVaultRepository,
    val userId: String,
    private val userDisplayName: String,
    private val userEmail: String
) : AndroidViewModel(application) {
    private val securityPrefs = SecurityPreferences(application)
    private val database = VaultDatabase.getInstance(application)
    private val fileManager = VaultFileManager(application)
    val repository = VaultRepository(database.vaultDocumentDao(), fileManager)

    private val _isUnlocked = MutableStateFlow(false)
    private val _selectedCategory = MutableStateFlow<DocumentCategory?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _favoritesOnly = MutableStateFlow(false)
    private val _isGridView = MutableStateFlow(false)
    private val _lockError = MutableStateFlow<String?>(null)
    private val _lockoutSeconds = MutableStateFlow(0)
    private val _snackbar = MutableStateFlow<String?>(null)
    private val _settingsLoaded = MutableStateFlow(false)
    private val _lastBackgroundMs = MutableStateFlow(0L)
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    private val _cloudSyncMsg = MutableStateFlow("Syncing cloud vault...")

    private val biometricStatus = MutableStateFlow(BiometricHelper.checkAvailability(application))
    private val keystoreReady = CryptoManager.isKeystoreReady()

    val uiState: StateFlow<VaultUiState> = combine(
        securityPrefs.settingsFlow,
        repository.documentsFlow,
        combine(_isUnlocked, _userProfile, _cloudSyncMsg) { unlocked, profile, sync ->
            CloudMeta(unlocked, profile, sync)
        },
        combine(_selectedCategory, _searchQuery, _favoritesOnly, _isGridView) { cat, q, fav, grid ->
            FilterParams(cat, q, fav, grid)
        },
        combine(_lockError, _lockoutSeconds, _snackbar, _settingsLoaded, _lastBackgroundMs) { err, sec, msg, loaded, bg ->
            MetaParams(err, sec, msg, loaded, bg)
        }
    ) { settings, docs, cloudMeta, filter, meta ->
        val filtered = docs.filter { doc ->
            val catMatch = filter.category == null || doc.type.category == filter.category
            val favMatch = !filter.favoritesOnly || doc.isFavorite
            val query = filter.query.trim().lowercase()
            val queryMatch = query.isEmpty() ||
                doc.title.lowercase().contains(query) ||
                doc.type.displayName.lowercase().contains(query) ||
                doc.holderName.lowercase().contains(query) ||
                doc.secondaryInfo.lowercase().contains(query) ||
                doc.notes.lowercase().contains(query)
            catMatch && favMatch && queryMatch
        }
        VaultUiState(
            settings = settings,
            settingsLoaded = meta.loaded,
            isUnlocked = cloudMeta.unlocked,
            biometricStatus = biometricStatus.value,
            keystoreReady = keystoreReady,
            selectedCategory = filter.category,
            searchQuery = filter.query,
            favoritesOnly = filter.favoritesOnly,
            isGridView = filter.gridView,
            documents = docs,
            filteredDocuments = filtered,
            userProfile = cloudMeta.profile,
            cloudSyncMessage = cloudMeta.syncMessage,
            lockError = meta.lockError,
            lockoutRemainingSeconds = meta.lockoutSec,
            snackbarMessage = meta.snackbar,
            lastBackgroundTimeMs = meta.lastBgMs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VaultUiState()
    )

    init {
        viewModelScope.launch {
            val initialSettings = securityPrefs.settingsFlow.first()
            _settingsLoaded.value = true
            // Ensure no leftover example records remain
            repository.removeExamples()
            if (initialSettings.lockoutUntilEpochMs > System.currentTimeMillis()) {
                startLockoutCountdown(initialSettings.lockoutUntilEpochMs)
            }
        }

        if (userId.isNotBlank()) {
            viewModelScope.launch {
                cloudRepo.upsertProfile(
                    displayName = userDisplayName.ifBlank { "Vault User" },
                    email = userEmail
                ).onFailure { err ->
                    _cloudSyncMsg.value = err.message ?: "Cloud profile offline"
                }
            }

            viewModelScope.launch {
                cloudRepo.observeProfile()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        _cloudSyncMsg.value = (fsErr ?: error).message ?: "Offline mode"
                    }
                    .collect { profile ->
                        _userProfile.value = profile
                    }
            }

            viewModelScope.launch {
                cloudRepo.observeDocuments()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        _cloudSyncMsg.value = "Sync paused (offline)"
                    }
                    .collect { cloudDocs ->
                        repository.syncCloudDocuments(cloudDocs)
                        _cloudSyncMsg.value = "Cloud synced (${cloudDocs.size} backed up)"
                    }
            }
        }
    }

    fun refreshBiometricStatus() {
        biometricStatus.value = BiometricHelper.checkAvailability(getApplication())
    }

    fun setCategoryFilter(category: DocumentCategory?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun toggleGridView() {
        _isGridView.value = !_isGridView.value
    }

    fun clearLockError() {
        _lockError.value = null
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun showMessage(msg: String) {
        _snackbar.value = msg
    }

    fun onAppPaused() {
        _lastBackgroundMs.value = System.currentTimeMillis()
    }

    fun onAppResumed() {
        refreshBiometricStatus()
        val pausedAt = _lastBackgroundMs.value
        val timeout = uiState.value.settings.autoLockTimeout
        if (_isUnlocked.value && pausedAt > 0L && timeout != AutoLockTimeout.NEVER) {
            val elapsed = System.currentTimeMillis() - pausedAt
            if (elapsed >= timeout.millis) {
                _isUnlocked.value = false
            }
        }
        _lastBackgroundMs.value = 0L
    }

    fun lockVault() {
        _isUnlocked.value = false
        _lockError.value = null
    }

    fun unlockWithBiometric() {
        viewModelScope.launch {
            securityPrefs.resetFailedAttempts()
            _lockError.value = null
            _isUnlocked.value = true
        }
    }

    fun setupMasterPin(pin: String, enableBiometric: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val hashed = CryptoManager.hashPin(pin)
            securityPrefs.savePin(
                pinLength = pin.length,
                saltBase64 = hashed.saltBase64,
                hashBase64 = hashed.hashBase64,
                enableBiometric = enableBiometric
            )
            _lockError.value = null
            _isUnlocked.value = true
            _snackbar.value = "Vault locked with your ${pin.length}-digit PIN"
            onDone()
        }
    }

    fun changeMasterPin(newPin: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val hashed = CryptoManager.hashPin(newPin)
            securityPrefs.savePin(
                pinLength = newPin.length,
                saltBase64 = hashed.saltBase64,
                hashBase64 = hashed.hashBase64,
                enableBiometric = null
            )
            _snackbar.value = "Master PIN updated successfully"
            onDone()
        }
    }

    fun verifyAndUnlock(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val settings = securityPrefs.settingsFlow.first()
            val now = System.currentTimeMillis()
            if (settings.lockoutUntilEpochMs > now) {
                startLockoutCountdown(settings.lockoutUntilEpochMs)
                onResult(false)
                return@launch
            }
            val matches = CryptoManager.verifyPin(pin, settings.pinSalt, settings.pinHash)
            if (matches) {
                securityPrefs.resetFailedAttempts()
                _lockError.value = null
                _isUnlocked.value = true
                onResult(true)
            } else {
                val nextAttempts = settings.failedAttempts + 1
                if (nextAttempts >= 5) {
                    val lockoutUntil = now + 30_000L
                    securityPrefs.recordFailedAttempt(0, lockoutUntil)
                    _lockError.value = "Too many attempts. Vault paused for 30s."
                    startLockoutCountdown(lockoutUntil)
                } else {
                    securityPrefs.recordFailedAttempt(nextAttempts, 0L)
                    val remaining = 5 - nextAttempts
                    _lockError.value = "Incorrect PIN. $remaining attempt${if (remaining == 1) "" else "s"} left."
                }
                onResult(false)
            }
        }
    }

    private fun startLockoutCountdown(untilEpochMs: Long) {
        viewModelScope.launch {
            while (true) {
                val remMs = untilEpochMs - System.currentTimeMillis()
                if (remMs <= 0L) {
                    _lockoutSeconds.value = 0
                    _lockError.value = null
                    break
                }
                _lockoutSeconds.value = ((remMs + 999L) / 1000L).toInt()
                delay(500L)
            }
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            securityPrefs.setBiometricEnabled(enabled)
            _snackbar.value = if (enabled) "Biometric unlock enabled" else "Biometric unlock turned off"
        }
    }

    fun setScreenPrivacyEnabled(enabled: Boolean) {
        viewModelScope.launch {
            securityPrefs.setScreenPrivacyEnabled(enabled)
            _snackbar.value = if (enabled) "Screenshots blocked for privacy" else "Screen privacy disabled"
        }
    }

    fun setDarkThemeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            securityPrefs.setDarkThemeEnabled(enabled)
        }
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        viewModelScope.launch {
            securityPrefs.setAutoLockTimeout(timeout)
            _snackbar.value = "Auto-lock set to ${timeout.label}"
        }
    }

    fun saveDocument(
        doc: VaultDocument,
        frontUri: Uri? = null,
        backUri: Uri? = null,
        removeFront: Boolean = false,
        removeBack: Boolean = false,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val localResult = repository.saveDocument(doc, frontUri, backUri, removeFront, removeBack)
            if (localResult.isSuccess) {
                val savedLocal = localResult.getOrThrow()
                val cloudResult = cloudRepo.upsertDocument(savedLocal)
                if (cloudResult.isSuccess) {
                    val cloudId = cloudResult.getOrThrow()
                    if (savedLocal.cloudId.isBlank()) {
                        repository.updateCloudId(savedLocal.id, cloudId)
                    }
                    _snackbar.value = "${savedLocal.title} saved & backed up to cloud"
                } else {
                    _snackbar.value = "${savedLocal.title} saved locally (cloud sync pending)"
                }
                onComplete(true)
            } else {
                _snackbar.value = localResult.exceptionOrNull()?.message ?: "Could not save document"
                onComplete(false)
            }
        }
    }

    fun toggleFavorite(doc: VaultDocument) {
        viewModelScope.launch {
            val nextFav = !doc.isFavorite
            repository.toggleFavorite(doc.id, nextFav)
            if (doc.cloudId.isNotBlank()) {
                cloudRepo.toggleFavorite(doc.cloudId, nextFav)
            }
        }
    }

    fun deleteDocument(doc: VaultDocument) {
        viewModelScope.launch {
            repository.deleteDocument(doc)
            if (doc.cloudId.isNotBlank()) {
                cloudRepo.deleteDocument(doc.cloudId)
            }
            _snackbar.value = "${doc.title} permanently deleted"
        }
    }

    fun clearLocalOnlyOnSignOut() {
        viewModelScope.launch {
            repository.wipeAllData()
            _isUnlocked.value = false
        }
    }

    fun wipeEntireVault() {
        viewModelScope.launch {
            cloudRepo.deleteAllUserDocuments()
            repository.wipeAllData()
            securityPrefs.wipeAllPreferences()
            _isUnlocked.value = false
            _snackbar.value = "Vault completely erased"
        }
    }

    suspend fun decryptAttachment(fileName: String): Result<ByteArray> =
        repository.fileManager.decryptToMemory(fileName)

    private data class CloudMeta(
        val unlocked: Boolean,
        val profile: UserProfile?,
        val syncMessage: String
    )

    private data class FilterParams(
        val category: DocumentCategory?,
        val query: String,
        val favoritesOnly: Boolean,
        val gridView: Boolean
    )

    private data class MetaParams(
        val lockError: String?,
        val lockoutSec: Int,
        val snackbar: String?,
        val loaded: Boolean,
        val lastBgMs: Long
    )

    companion object {
        fun provideFactory(
            application: Application,
            cloudRepo: CloudVaultRepository,
            userId: String,
            userDisplayName: String,
            userEmail: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return VaultViewModel(
                    application = application,
                    cloudRepo = cloudRepo,
                    userId = userId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail
                ) as T
            }
        }
    }
}
