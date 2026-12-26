package com.example

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.stringResource
import com.example.ads.VaultAdManager
import com.example.data.CloudVaultRepository
import com.example.data.IndianDocType
import com.example.data.SecurityPreferences
import com.example.data.SecuritySettings
import com.example.data.VaultDocument
import com.example.ui.VaultTab
import com.example.ui.VaultViewModel
import com.example.ui.auth.signOutAccount
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassBottomNav
import com.example.ui.components.NetflixLogoIntro
import com.example.ui.screens.AddEditDocumentScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.DocumentDetailScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VaultHomeScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.KoshVaultTheme
import com.example.ui.theme.LocalLiquidGlass
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

import kotlinx.coroutines.delay

class MainActivity : FragmentActivity() {
    private var activeViewModel: VaultViewModel? = null
    private lateinit var adManager: VaultAdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application
        val securityPrefs = SecurityPreferences(app)
        adManager = VaultAdManager(app)
        adManager.initialize()

        setContent {
            val prefsState by securityPrefs.settingsFlow.collectAsStateWithLifecycle(
                initialValue = SecuritySettings()
            )
            var showIntro by remember { mutableStateOf(true) }
            var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            LaunchedEffect(prefsState.screenPrivacyEnabled) {
                if (prefsState.screenPrivacyEnabled) {
                    window.setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE
                    )
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            KoshVaultTheme(darkTheme = prefsState.darkThemeEnabled) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (currentUser == null) {
                        activeViewModel = null
                        AuthScreen(
                            onAuthSuccess = {
                                currentUser = Firebase.auth.currentUser
                            },
                            onReplayIntro = { showIntro = true }
                        )
                    } else {
                        val user = currentUser!!
                        val uid = user.uid
                        key(uid) {
                            val cloudRepo = remember(uid) { CloudVaultRepository(app) }
                            val vm: VaultViewModel = viewModel(
                                key = uid,
                                factory = VaultViewModel.provideFactory(
                                    application = app,
                                    cloudRepo = cloudRepo,
                                    userId = uid,
                                    userDisplayName = user.displayName.orEmpty(),
                                    userEmail = user.email.orEmpty()
                                )
                            )
                            activeViewModel = vm
                            val uiState by vm.uiState.collectAsStateWithLifecycle()

                            AndroidVaultApp(
                                activity = this@MainActivity,
                                adManager = adManager,
                                viewModel = vm,
                                uiState = uiState,
                                userEmail = user.email.orEmpty(),
                                userDisplayName = user.displayName.orEmpty(),
                                onReplayIntro = { showIntro = true }
                            )
                        }
                    }

                    // Netflix-style Cinematic ANDROID VAULT Intro Overlay
                    AnimatedVisibility(
                        visible = showIntro,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        NetflixLogoIntro(onFinished = { showIntro = false })
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (!::adManager.isInitialized || !adManager.isShowingFullScreenAd) {
            activeViewModel?.onAppPaused()
        }
    }

    override fun onResume() {
        super.onResume()
        activeViewModel?.onAppResumed()
    }
}

private sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data class Detail(val docId: Long) : ActiveOverlay
    data class AddEdit(
        val existingDoc: VaultDocument? = null,
        val initialType: IndianDocType = IndianDocType.AADHAAR
    ) : ActiveOverlay
}

@Composable
private fun AndroidVaultApp(
    activity: FragmentActivity,
    adManager: VaultAdManager,
    viewModel: VaultViewModel,
    uiState: com.example.ui.VaultUiState,
    userEmail: String,
    userDisplayName: String,
    onReplayIntro: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableStateOf(VaultTab.HOME) }
    var activeOverlay by remember { mutableStateOf<ActiveOverlay>(ActiveOverlay.None) }

    val adSdkInitialized by adManager.isInitialized.collectAsStateWithLifecycle()
    val rewardedLoaded by adManager.isRewardedLoaded.collectAsStateWithLifecycle()
    val adFreeUntilMillis by adManager.adFreeUntilMillis.collectAsStateWithLifecycle()
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(adFreeUntilMillis) {
        nowMillis = System.currentTimeMillis()
        val remaining = adFreeUntilMillis - nowMillis
        if (remaining > 0L) {
            delay(remaining + 50L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val isAdFree = adFreeUntilMillis > nowMillis
    val adFreeMinutesRemaining = if (isAdFree) {
        ((adFreeUntilMillis - nowMillis) + 59_999L) / 60_000L
    } else {
        0L
    }

    LaunchedEffect(uiState.isUnlocked) {
        if (!uiState.isUnlocked) {
            activeOverlay = ActiveOverlay.None
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        viewModel.showMessage("$label copied to clipboard")
    }

    if (!uiState.isUnlocked) {
        LockScreen(
            isPinConfigured = uiState.settings.isPinConfigured,
            configuredPinLength = uiState.settings.pinLength,
            biometricEnabled = uiState.settings.biometricEnabled,
            biometricStatus = uiState.biometricStatus,
            lockError = uiState.lockError,
            lockoutRemainingSeconds = uiState.lockoutRemainingSeconds,
            onSetupPin = { pin, enableBio -> viewModel.setupMasterPin(pin, enableBio) },
            onVerifyPin = { pin, onResult -> viewModel.verifyAndUnlock(pin, onResult) },
            onBiometricSuccess = { viewModel.unlockWithBiometric() },
            onBiometricError = { msg -> viewModel.showMessage(msg) },
            onClearError = { viewModel.clearLockError() },
            onReplayIntro = onReplayIntro
        )
    } else {
        val glass = LocalLiquidGlass.current
        LiquidGlassBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 680.dp

                when (val overlay = activeOverlay) {
                    is ActiveOverlay.Detail -> {
                        val doc = uiState.documents.firstOrNull { it.id == overlay.docId }
                        if (doc != null) {
                            DocumentDetailScreen(
                                document = doc,
                                decryptAttachment = { fileName ->
                                    viewModel.decryptAttachment(fileName)
                                },
                                onBack = { activeOverlay = ActiveOverlay.None },
                                onEdit = {
                                    activeOverlay = ActiveOverlay.AddEdit(existingDoc = doc, initialType = doc.type)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(doc) },
                                onCopyText = { lbl, value -> copyToClipboard(lbl, value) },
                                onDelete = {
                                    viewModel.deleteDocument(doc)
                                    activeOverlay = ActiveOverlay.None
                                }
                            )
                        } else {
                            activeOverlay = ActiveOverlay.None
                        }
                    }

                    is ActiveOverlay.AddEdit -> {
                        AddEditDocumentScreen(
                            existingDoc = overlay.existingDoc,
                            initialType = overlay.initialType,
                            onBack = {
                                activeOverlay = if (overlay.existingDoc != null) {
                                    ActiveOverlay.Detail(overlay.existingDoc.id)
                                } else {
                                    ActiveOverlay.None
                                }
                            },
                            onSave = { doc, fUri, bUri, rmF, rmB, onDone ->
                                val isNewDocument = overlay.existingDoc == null
                                viewModel.saveDocument(doc, fUri, bUri, rmF, rmB) { saved ->
                                    onDone(saved)
                                    if (saved && isNewDocument) {
                                        adManager.showInterstitialIfEligible(activity) {}
                                    }
                                }
                            }
                        )
                    }

                    ActiveOverlay.None -> {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = {
                                val homeBannerActive = selectedTab == VaultTab.HOME && adSdkInitialized && !isAdFree
                                SnackbarHost(
                                    hostState = snackbarHostState,
                                    modifier = Modifier.padding(
                                        bottom = when {
                                            isWideScreen && homeBannerActive -> 92.dp
                                            isWideScreen -> 12.dp
                                            homeBannerActive -> 184.dp
                                            else -> 94.dp
                                        }
                                    )
                                )
                            },
                            floatingActionButton = {
                                if (selectedTab != VaultTab.SETTINGS) {
                                    val homeBannerActive = selectedTab == VaultTab.HOME && adSdkInitialized && !isAdFree
                                    FloatingActionButton(
                                        onClick = {
                                            activeOverlay = ActiveOverlay.AddEdit(initialType = IndianDocType.AADHAAR)
                                        },
                                        containerColor = glass.accentCyan,
                                        contentColor = Color(0xFF06101E),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .padding(
                                                bottom = when {
                                                    isWideScreen && homeBannerActive -> 92.dp
                                                    isWideScreen -> 8.dp
                                                    homeBannerActive -> 182.dp
                                                    else -> 84.dp
                                                }
                                            )
                                            .testTag("main_fab_add")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add new document"
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(modifier = Modifier.fillMaxSize()) {
                                if (isWideScreen) {
                                    NavigationRail(
                                        containerColor = glass.navBarFill,
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .windowInsetsPadding(WindowInsets.safeDrawing)
                                    ) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        VaultTab.entries.forEach { tab ->
                                            val icon = when (tab) {
                                                VaultTab.HOME -> Icons.Rounded.Folder
                                                VaultTab.CATEGORIES -> Icons.Rounded.Category
                                                VaultTab.WALLET -> Icons.Rounded.CreditCard
                                                VaultTab.SETTINGS -> Icons.Rounded.Shield
                                            }
                                            NavigationRailItem(
                                                selected = selectedTab == tab,
                                                onClick = { selectedTab = tab },
                                                icon = { Icon(icon, contentDescription = tab.label) },
                                                label = { Text(tab.label) }
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    AnimatedContent(
                                        targetState = selectedTab,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "tab_content"
                                    ) { tab ->
                                        when (tab) {
                                            VaultTab.HOME -> VaultHomeScreen(
                                                uiState = uiState,
                                                adSdkInitialized = adSdkInitialized,
                                                isAdFree = isAdFree,
                                                bannerAdUnitId = stringResource(R.string.admob_banner_home_id),
                                                onSearchChange = viewModel::setSearchQuery,
                                                onSelectCategory = viewModel::setCategoryFilter,
                                                onToggleFavorites = viewModel::toggleFavoritesOnly,
                                                onToggleGridView = viewModel::toggleGridView,
                                                onOpenDocument = { doc -> activeOverlay = ActiveOverlay.Detail(doc.id) },
                                                onCopyNumber = { doc ->
                                                    copyToClipboard(doc.type.primaryNumberLabel, doc.primaryNumber)
                                                },
                                                onAddDocument = {
                                                    activeOverlay = ActiveOverlay.AddEdit(initialType = IndianDocType.AADHAAR)
                                                },
                                                onLockNow = viewModel::lockVault,
                                                contentPadding = innerPadding
                                            )

                                            VaultTab.CATEGORIES -> CategoriesScreen(
                                                uiState = uiState,
                                                adSdkInitialized = adSdkInitialized,
                                                isAdFree = isAdFree,
                                                nativeAdUnitId = stringResource(R.string.admob_native_categories_id),
                                                onOpenCategory = { cat ->
                                                    viewModel.setCategoryFilter(cat)
                                                    selectedTab = VaultTab.HOME
                                                },
                                                onQuickAddType = { type ->
                                                    activeOverlay = ActiveOverlay.AddEdit(initialType = type)
                                                },
                                                contentPadding = innerPadding
                                            )

                                            VaultTab.WALLET -> WalletScreen(
                                                uiState = uiState,
                                                adSdkInitialized = adSdkInitialized,
                                                isAdFree = isAdFree,
                                                bannerAdUnitId = stringResource(R.string.admob_banner_wallet_id),
                                                onOpenDocument = { doc -> activeOverlay = ActiveOverlay.Detail(doc.id) },
                                                onCopyNumber = { doc ->
                                                    copyToClipboard(doc.type.primaryNumberLabel, doc.primaryNumber)
                                                },
                                                onAddCard = {
                                                    activeOverlay = ActiveOverlay.AddEdit(initialType = IndianDocType.DEBIT_CARD)
                                                },
                                                contentPadding = innerPadding
                                            )

                                            VaultTab.SETTINGS -> SettingsScreen(
                                                uiState = uiState,
                                                userEmail = userEmail,
                                                userDisplayName = userDisplayName,
                                                adFreeMinutesRemaining = adFreeMinutesRemaining,
                                                isRewardedAdReady = rewardedLoaded,
                                                onWatchAdForAdFree = {
                                                    adManager.showRewardedAdForAdFreePass(
                                                        activity = activity,
                                                        onRewardGranted = { mins ->
                                                            viewModel.showMessage("Ad-free pass active for $mins minutes!")
                                                        },
                                                        onUnavailable = { msg ->
                                                            viewModel.showMessage(msg)
                                                        }
                                                    )
                                                },
                                                onToggleBiometric = viewModel::setBiometricEnabled,
                                                onToggleScreenPrivacy = viewModel::setScreenPrivacyEnabled,
                                                onToggleDarkTheme = viewModel::setDarkThemeEnabled,
                                                onChangeAutoLock = viewModel::setAutoLockTimeout,
                                                onChangePin = viewModel::changeMasterPin,
                                                onReplayIntro = onReplayIntro,
                                                onLockVault = viewModel::lockVault,
                                                onSignOut = {
                                                    viewModel.clearLocalOnlyOnSignOut()
                                                    signOutAccount(credentialManager, scope)
                                                },
                                                onWipeVault = {
                                                    viewModel.wipeEntireVault()
                                                    signOutAccount(credentialManager, scope)
                                                },
                                                contentPadding = innerPadding
                                            )
                                        }
                                    }

                                    if (!isWideScreen) {
                                        LiquidGlassBottomNav(
                                            selectedTab = selectedTab,
                                            onSelectTab = { selectedTab = it },
                                            modifier = Modifier.align(Alignment.BottomCenter)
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
}
