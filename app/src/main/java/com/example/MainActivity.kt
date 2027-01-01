package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.LocalMovies
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.VexoraRepository
import com.example.data.local.VexoraDatabase
import com.example.data.remote.ApkInstallLaunchResult
import com.example.data.remote.AppUpdateDownloadState
import com.example.data.remote.AppUpdateInstaller
import com.example.data.remote.AppUpdatePreferences
import com.example.data.remote.AppUpdateUiState
import com.example.data.remote.FirebaseSyncRepository
import com.example.model.ChannelCategory
import com.example.model.SearchContentScope
import com.example.notifications.UpdateNotificationHelper
import com.example.ui.ImportPlaylistUiState
import com.example.ui.VexoraViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.ensureFirebaseInitialized
import com.example.ui.auth.safeAuthStateFlow
import com.example.ui.auth.safeFirebaseAuth
import com.example.ui.auth.signOut
import com.example.ui.components.AccountProfileDialog
import com.example.ui.components.AdminUpdatePromptDialog
import com.example.ui.components.ChristmasHairlineDivider
import com.example.ui.components.ChristmasSnowfallOverlay
import com.example.ui.components.CountryPickerSheet
import com.example.ui.components.LocalIsAdminUser
import com.example.ui.components.LocalOpenAdminStudioAction
import com.example.ui.components.LocalOpenDrawerAction
import com.example.ui.components.SettingsSheet
import com.example.ui.components.VexoraBrandMark
import com.example.ui.components.VoiceLanguageSheet
import com.example.ui.components.tvFocusHighlight
import com.example.ui.navigation.AdminRoute
import com.example.ui.navigation.HomeRoute
import com.example.util.DeviceFormFactor
import com.example.util.rememberDeviceAnalysisReport
import com.example.ui.navigation.LiveTvRoute
import com.example.ui.navigation.MoviesRoute
import com.example.ui.navigation.MyListRoute
import com.example.ui.navigation.PlayerRoute
import com.example.ui.navigation.ProfileRoute
import com.example.ui.navigation.SearchRoute
import com.example.ui.navigation.SeriesDetailRoute
import com.example.ui.navigation.SeriesRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.SportsRoute
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SeriesDetailScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SportsScreen
import com.example.ui.screens.VexoraStartupScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraCyanContainer
import com.example.ui.theme.VexoraThemeState
import com.example.ui.theme.VexoraTvTheme
import com.example.ui.theme.VexoraViolet
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var openUpdatesFromNotification by mutableStateOf(false)
    private var autoInstallUpdatesFromNotification by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        ensureFirebaseInitialized(this)
        com.example.studio.configureAppCheck(this, intent)
        val prefs = getSharedPreferences("vexora_prefs", Context.MODE_PRIVATE)
        val initialChristmas = prefs.getBoolean("christmas_mode_enabled", false)
        val initialStudioPreset = com.example.studio.StudioThemePreset.fromId(
            prefs.getString("studio_theme_preset_id", null)
        )
        VexoraThemeState.christmasMode = initialChristmas
        VexoraThemeState.studioPreset = initialStudioPreset
        openUpdatesFromNotification =
            intent?.getBooleanExtra(UpdateNotificationHelper.EXTRA_OPEN_UPDATES, false) == true
        autoInstallUpdatesFromNotification =
            intent?.getBooleanExtra(UpdateNotificationHelper.EXTRA_AUTO_INSTALL_UPDATES, false) == true
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianSurface.toArgb())
        )
        applyImmersiveStatusBar()
        setContent {
            VexoraRoot(
                initialChristmasMode = initialChristmas,
                openUpdatesFromNotification = openUpdatesFromNotification,
                autoInstallUpdatesFromNotification = autoInstallUpdatesFromNotification,
                onConsumeOpenUpdatesNotification = { openUpdatesFromNotification = false },
                onConsumeAutoInstallNotification = { autoInstallUpdatesFromNotification = false }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        applyImmersiveStatusBar()
    }

    override fun onPause() {
        releaseWindowBrightnessToSystem()
        super.onPause()
    }

    override fun onStop() {
        releaseWindowBrightnessToSystem()
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveStatusBar()
        } else {
            releaseWindowBrightnessToSystem()
        }
    }

    private fun releaseWindowBrightnessToSystem() {
        runCatching {
            val attrs = window.attributes
            if (attrs.screenBrightness != WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) {
                attrs.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = attrs
            }
        }
    }

    private fun applyImmersiveStatusBar() {
        runCatching {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars())
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(UpdateNotificationHelper.EXTRA_OPEN_UPDATES, false)) {
            openUpdatesFromNotification = true
        }
        if (intent.getBooleanExtra(UpdateNotificationHelper.EXTRA_AUTO_INSTALL_UPDATES, false)) {
            autoInstallUpdatesFromNotification = true
        }
    }
}

@Composable
private fun VexoraRoot(
    initialChristmasMode: Boolean = false,
    openUpdatesFromNotification: Boolean = false,
    autoInstallUpdatesFromNotification: Boolean = false,
    onConsumeOpenUpdatesNotification: () -> Unit = {},
    onConsumeAutoInstallNotification: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val prefs = remember(context) { context.getSharedPreferences("vexora_prefs", Context.MODE_PRIVATE) }

    var christmasModeEnabled by rememberSaveable {
        mutableStateOf(prefs.getBoolean("christmas_mode_enabled", initialChristmasMode))
    }
    var snowfallEnabled by rememberSaveable {
        mutableStateOf(prefs.getBoolean("snowfall_enabled", true))
    }

    var firebaseAuthState by remember { mutableStateOf(safeFirebaseAuth(context)) }
    val authFlow = remember(firebaseAuthState) { firebaseAuthState.safeAuthStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = firebaseAuthState?.currentUser)
    var signedInUserOverride by remember { mutableStateOf<FirebaseUser?>(null) }
    var guestModeEnabled by rememberSaveable {
        mutableStateOf(prefs.getBoolean("guest_mode_enabled", false))
    }
    var startupCompleted by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(firebaseAuthState) {
        val activeAuth = firebaseAuthState ?: safeFirebaseAuth(context)?.also { firebaseAuthState = it }
        if (activeAuth?.currentUser == null && signedInUserOverride == null && !guestModeEnabled) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    firebaseAuthState = safeFirebaseAuth(context) ?: firebaseAuthState
                    if (signedInUserOverride == null) {
                        signedInUserOverride = firebaseAuthState?.currentUser
                    }
                    startupCompleted = false
                    guestModeEnabled = false
                    prefs.edit().putBoolean("guest_mode_enabled", false).apply()
                },
                onUnauthenticated = {},
                scope = scope,
                onAuthUserResolved = { resolved ->
                    firebaseAuthState = safeFirebaseAuth(context) ?: firebaseAuthState
                    signedInUserOverride = resolved
                }
            )
        }
    }

    VexoraTvTheme(
        christmasMode = christmasModeEnabled,
        studioPreset = VexoraThemeState.studioPreset
    ) {
        val user = currentUser ?: signedInUserOverride ?: firebaseAuthState?.currentUser
        if (user == null && !guestModeEnabled) {
            Box(modifier = Modifier.fillMaxSize()) {
                AuthScreen(
                    onAuthUserResolved = { resolved ->
                        firebaseAuthState = safeFirebaseAuth(context) ?: firebaseAuthState
                        signedInUserOverride = resolved
                    },
                    onAuthSuccess = {
                        firebaseAuthState = safeFirebaseAuth(context) ?: firebaseAuthState
                        if (signedInUserOverride == null) {
                            signedInUserOverride = firebaseAuthState?.currentUser
                        }
                        startupCompleted = false
                        guestModeEnabled = false
                        prefs.edit().putBoolean("guest_mode_enabled", false).apply()
                    },
                    onContinueWithoutAccount = {
                        startupCompleted = false
                        guestModeEnabled = true
                        prefs.edit().putBoolean("guest_mode_enabled", true).apply()
                    }
                )
                if (christmasModeEnabled && snowfallEnabled) {
                    ChristmasSnowfallOverlay(modifier = Modifier.fillMaxSize())
                }
            }
        } else {
            AnimatedContent(
                targetState = startupCompleted,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
                label = "vexora_startup_transition"
            ) { isReady ->
                if (!isReady) {
                    VexoraStartupScreen(
                        onStartupComplete = { startupCompleted = true },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val sessionKey = user?.uid ?: "local_guest"
                    key(sessionKey) {
                        VexoraTvApp(
                            currentUser = user,
                            christmasModeEnabled = christmasModeEnabled,
                            snowfallEnabled = snowfallEnabled,
                            openUpdatesFromNotification = openUpdatesFromNotification,
                            autoInstallUpdatesFromNotification = autoInstallUpdatesFromNotification,
                            onConsumeOpenUpdatesNotification = onConsumeOpenUpdatesNotification,
                            onConsumeAutoInstallNotification = onConsumeAutoInstallNotification,
                            onToggleChristmasMode = { enabled ->
                                christmasModeEnabled = enabled
                                VexoraThemeState.christmasMode = enabled
                                prefs.edit().putBoolean("christmas_mode_enabled", enabled).apply()
                            },
                            onToggleSnowfall = { enabled ->
                                snowfallEnabled = enabled
                                prefs.edit().putBoolean("snowfall_enabled", enabled).apply()
                            },
                            onSignOut = {
                                signedInUserOverride = null
                                startupCompleted = false
                                guestModeEnabled = false
                                prefs.edit().putBoolean("guest_mode_enabled", false).apply()
                                signOut(credentialManager = credentialManager, scope = scope)
                            },
                            onConnectGoogle = {
                                signedInUserOverride = null
                                startupCompleted = false
                                guestModeEnabled = false
                                prefs.edit().putBoolean("guest_mode_enabled", false).apply()
                            }
                        )
                    }
                }
            }
        }
    }
}

private data class TopLevelDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any,
    val testTag: String
)

@Composable
fun VexoraTvApp(
    currentUser: FirebaseUser?,
    christmasModeEnabled: Boolean = false,
    snowfallEnabled: Boolean = true,
    openUpdatesFromNotification: Boolean = false,
    autoInstallUpdatesFromNotification: Boolean = false,
    onConsumeOpenUpdatesNotification: () -> Unit = {},
    onConsumeAutoInstallNotification: () -> Unit = {},
    onToggleChristmasMode: (Boolean) -> Unit = {},
    onToggleSnowfall: (Boolean) -> Unit = {},
    onSignOut: () -> Unit,
    onConnectGoogle: () -> Unit = {}
) {
    val sessionKey = currentUser?.uid ?: "local_guest"
    val viewModel: VexoraViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val syncRepo = if (currentUser != null) {
                    runCatching {
                        val db = FirebaseFirestore.getInstance(
                            app.getString(R.string.firestore_database_id)
                        )
                        FirebaseSyncRepository(db, safeFirebaseAuth(app))
                    }.getOrNull()
                } else {
                    null
                }
                val repo = VexoraRepository(
                    dao = VexoraDatabase.getInstance(app).vexoraDao(),
                    cloudSync = syncRepo,
                    currentUserId = currentUser?.uid
                )
                val vmPrefs = app.getSharedPreferences("vexora_prefs", Context.MODE_PRIVATE)
                VexoraViewModel(repo, currentUser, vmPrefs)
            }
        }
    )

    val studioViewModel: com.example.studio.StudioViewModel = viewModel(
        key = "studio_$sessionKey",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val studioRepo = if (currentUser != null) {
                    runCatching {
                        val db = FirebaseFirestore.getInstance(
                            app.getString(R.string.firestore_database_id)
                        )
                        com.example.data.remote.StudioRepository(db, safeFirebaseAuth(app))
                    }.getOrNull()
                } else {
                    null
                }
                com.example.studio.StudioViewModel(studioRepo)
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val studioState by studioViewModel.uiState.collectAsStateWithLifecycle()
    val smartSearchState by viewModel.smartSearchState.collectAsStateWithLifecycle()
    val requestedMyListTab by viewModel.requestedMyListTab.collectAsStateWithLifecycle()
    val autoInstallRequest by viewModel.autoInstallRequest.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(uiState.isAdmin, currentUser?.uid) {
        studioViewModel.setAdminAccess(uiState.isAdmin)
    }
    LaunchedEffect(studioState.latestRelease?.id, studioState.latestRelease?.versionCode) {
        viewModel.syncLatestCloudRelease(context, studioState.latestRelease)
    }
    val uiScope = rememberCoroutineScope()
    val hostView = LocalView.current
    val prefs = remember(context) { context.getSharedPreferences("vexora_prefs", Context.MODE_PRIVATE) }
    LaunchedEffect(studioState.config?.themePresetId) {
        val remoteId = studioState.config?.themePresetId ?: return@LaunchedEffect
        val resolved = com.example.studio.StudioThemePreset.fromId(remoteId)
        if (VexoraThemeState.studioPreset != resolved) {
            VexoraThemeState.studioPreset = resolved
        }
        prefs.edit().putString("studio_theme_preset_id", resolved.id).apply()
    }
    var keepScreenOn by rememberSaveable {
        mutableStateOf(prefs.getBoolean("keep_screen_on", true))
    }

    DisposableEffect(hostView, keepScreenOn) {
        val prev = hostView.keepScreenOn
        hostView.keepScreenOn = keepScreenOn
        onDispose {
            hostView.keepScreenOn = prev
        }
    }

    var showAccountDialog by remember { mutableStateOf(false) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showGlobalVoiceSheet by remember { mutableStateOf(false) }
    var showAdminUpdatePromptDialog by remember { mutableStateOf(false) }
    var awaitingInstallPermissionPath by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    fun launchAutoApkInstaller(localFilePath: String) {
        when (val result = AppUpdateInstaller.launchInstaller(context, localFilePath)) {
            ApkInstallLaunchResult.LaunchedInstaller -> {
                awaitingInstallPermissionPath = null
            }
            is ApkInstallLaunchResult.NeedsUnknownSourcesPermission -> {
                awaitingInstallPermissionPath = localFilePath
                runCatching { context.startActivity(result.settingsIntent) }
                    .onFailure {
                        awaitingInstallPermissionPath = null
                        uiScope.launch {
                            snackbarHostState.showSnackbar(
                                "Activa 'Instalar aplicaciones desconocidas' para Vexora TV en Ajustes."
                            )
                        }
                    }
                    .onSuccess {
                        uiScope.launch {
                            snackbarHostState.showSnackbar(
                                "Activa 'Permitir de esta fuente' y vuelve para instalar automáticamente."
                            )
                        }
                    }
            }
            ApkInstallLaunchResult.FileMissing -> {
                awaitingInstallPermissionPath = null
                viewModel.reDownloadAvailableUpdate(context)
            }
            is ApkInstallLaunchResult.Error -> {
                awaitingInstallPermissionPath = null
                uiScope.launch {
                    snackbarHostState.showSnackbar(result.message)
                }
            }
        }
    }

    LaunchedEffect(autoInstallRequest) {
        val req = autoInstallRequest ?: return@LaunchedEffect
        viewModel.consumeAutoInstallRequest(req.id)
        launchAutoApkInstaller(req.localFilePath)
    }

    DisposableEffect(lifecycleOwner, awaitingInstallPermissionPath) {
        val pendingPath = awaitingInstallPermissionPath
        if (pendingPath == null) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME &&
                    AppUpdateInstaller.canRequestPackageInstalls(context)
                ) {
                    awaitingInstallPermissionPath = null
                    launchAutoApkInstaller(pendingPath)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val state = uiState.appUpdateState
            if (state is AppUpdateUiState.UpdateAvailable &&
                uiState.appUpdateDownloadState !is AppUpdateDownloadState.Downloaded &&
                !AppUpdatePreferences.hasNotifiedAvailable(context, state.info)
            ) {
                AppUpdatePreferences.markAvailableNotified(context, state.info)
                UpdateNotificationHelper.showUpdateAvailableNotification(context, state.info)
            }
        }
    }

    fun requestNotificationPermissionIfNeeded(forceAsk: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !UpdateNotificationHelper.hasNotificationPermission(context)
        ) {
            val alreadyAsked = prefs.getBoolean("notif_permission_asked", false)
            if (forceAsk || !alreadyAsked) {
                prefs.edit().putBoolean("notif_permission_asked", true).apply()
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val userEmail = uiState.userProfile?.email ?: currentUser?.email
    val userPhotoUrl = uiState.userProfile?.photoUrl ?: currentUser?.photoUrl?.toString()
    val userDisplayName = uiState.userProfile?.displayName ?: currentUser?.displayName.orEmpty()

    LaunchedEffect(Unit) {
        UpdateNotificationHelper.ensureChannel(context)
        requestNotificationPermissionIfNeeded(forceAsk = false)
        viewModel.checkForAppUpdates(context)
    }

    LaunchedEffect(uiState.importState) {
        when (val state = uiState.importState) {
            is ImportPlaylistUiState.Success -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearImportStatus()
            }
            is ImportPlaylistUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearImportStatus()
            }
            else -> Unit
        }
    }

    LaunchedEffect(uiState.cloudError) {
        val err = uiState.cloudError
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
            viewModel.dismissCloudError()
        }
    }

    LaunchedEffect(uiState.archiveStatusMessage) {
        val msg = uiState.archiveStatusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissArchiveStatus()
        }
    }

    val destinations = remember {
        listOf(
            TopLevelDestination(
                label = "Inicio",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                route = HomeRoute,
                testTag = "nav_home"
            ),
            TopLevelDestination(
                label = "Canales",
                selectedIcon = Icons.Filled.LiveTv,
                unselectedIcon = Icons.Outlined.LiveTv,
                route = LiveTvRoute,
                testTag = "nav_channels"
            ),
            TopLevelDestination(
                label = "Series",
                selectedIcon = Icons.Filled.Movie,
                unselectedIcon = Icons.Outlined.Movie,
                route = SeriesRoute,
                testTag = "nav_series"
            ),
            TopLevelDestination(
                label = "Favoritos",
                selectedIcon = Icons.Filled.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder,
                route = MyListRoute,
                testTag = "nav_mylist"
            ),
            TopLevelDestination(
                label = "Ajustes",
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                route = SettingsRoute,
                testTag = "nav_settings"
            )
        )
    }

    val sideMenuDestinations = remember(uiState.isAdmin) {
        buildList {
            add(TopLevelDestination("Inicio", Icons.Filled.Home, Icons.Outlined.Home, HomeRoute, "nav_home"))
            add(TopLevelDestination("TV en Vivo", Icons.Filled.LiveTv, Icons.Outlined.LiveTv, LiveTvRoute, "nav_channels"))
            add(TopLevelDestination("Películas", Icons.Filled.LocalMovies, Icons.Outlined.LocalMovies, MoviesRoute, "nav_movies"))
            add(TopLevelDestination("Series", Icons.Filled.Movie, Icons.Outlined.Movie, SeriesRoute, "nav_series"))
            add(TopLevelDestination("Deportes", Icons.Filled.SportsSoccer, Icons.Outlined.SportsSoccer, SportsRoute, "nav_sports"))
            add(TopLevelDestination("Continuar viendo", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, MyListRoute, "side_continue"))
            add(TopLevelDestination("Favoritos", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, MyListRoute, "nav_mylist"))
            add(TopLevelDestination("Recientes", Icons.Filled.History, Icons.Outlined.History, MoviesRoute, "side_recent"))
            add(TopLevelDestination("Configuración", Icons.Filled.Settings, Icons.Outlined.Settings, SettingsRoute, "nav_settings"))
            add(TopLevelDestination("Perfil", Icons.Filled.Person, Icons.Outlined.Person, ProfileRoute, "nav_profile"))
            if (uiState.isAdmin) {
                add(TopLevelDestination("VEXORA TV STUDIO", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, AdminRoute, "nav_admin"))
            }
        }
    }

    val showChrome = currentDestination?.let { dest ->
        dest.hasRoute<HomeRoute>() ||
            dest.hasRoute<LiveTvRoute>() ||
            dest.hasRoute<MoviesRoute>() ||
            dest.hasRoute<SeriesRoute>() ||
            dest.hasRoute<SportsRoute>() ||
            dest.hasRoute<MyListRoute>() ||
            dest.hasRoute<ProfileRoute>() ||
            dest.hasRoute<SettingsRoute>()
    } ?: true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(openUpdatesFromNotification, autoInstallUpdatesFromNotification, uiState.appUpdateState) {
        if (openUpdatesFromNotification) {
            navigateTopLevel(SettingsRoute)
            onConsumeOpenUpdatesNotification()
        }
        if (autoInstallUpdatesFromNotification && uiState.appUpdateState is AppUpdateUiState.UpdateAvailable) {
            onConsumeAutoInstallNotification()
            viewModel.installDownloadedUpdate(context)
        }
    }

    LaunchedEffect(showChrome) {
        if (!showChrome) {
            snackbarHostState.currentSnackbarData?.dismiss()
        }
    }

    LaunchedEffect(uiState.appUpdateState, showChrome) {
        if (!showChrome) return@LaunchedEffect
        val state = uiState.appUpdateState
        if (state is AppUpdateUiState.UpdateAvailable) {
            val alreadyDownloaded = uiState.appUpdateDownloadState is AppUpdateDownloadState.Downloaded ||
                AppUpdatePreferences.loadValidDownloadedUpdate(context, state.info) != null
            if (!alreadyDownloaded && !AppUpdatePreferences.hasNotifiedAvailable(context, state.info)) {
                AppUpdatePreferences.markAvailableNotified(context, state.info)
                UpdateNotificationHelper.showUpdateAvailableNotification(context, state.info)
                val snackbarResult = snackbarHostState.showSnackbar(
                    message = "Nueva actualización en Vexora TV: ¡Actualización ya! (v${state.info.remoteVersionName})",
                    actionLabel = "Ver",
                    duration = SnackbarDuration.Long
                )
                if (snackbarResult == SnackbarResult.ActionPerformed) {
                    navigateTopLevel(SettingsRoute)
                }
            }
        }
    }

    LaunchedEffect(uiState.appUpdateDownloadState, showChrome) {
        if (!showChrome) return@LaunchedEffect
        val dl = uiState.appUpdateDownloadState
        val availableInfo = (uiState.appUpdateState as? AppUpdateUiState.UpdateAvailable)?.info
        if (dl is AppUpdateDownloadState.Downloaded &&
            availableInfo != null &&
            !AppUpdatePreferences.hasNotifiedDownloaded(context, availableInfo)
        ) {
            AppUpdatePreferences.markDownloadedNotified(context, availableInfo)
            UpdateNotificationHelper.showUpdateDownloadedNotification(context, dl)
            val res = snackbarHostState.showSnackbar(
                message = "Vexora TV v${dl.versionName} lista para instalar",
                actionLabel = "Instalar",
                duration = SnackbarDuration.Long
            )
            if (res == SnackbarResult.ActionPerformed) {
                viewModel.installDownloadedUpdate(context)
            }
        }
    }

    val deviceReport = rememberDeviceAnalysisReport()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 560.dp || maxWidth > maxHeight || deviceReport.formFactor == DeviceFormFactor.TV
        val sidebarWidth = if (maxWidth >= 900.dp) 216.dp else 184.dp

        val checkSideSelected: (TopLevelDestination) -> Boolean = { dest ->
            when (dest.testTag) {
                "nav_home" -> currentDestination?.hasRoute<HomeRoute>() == true
                "nav_channels" -> currentDestination?.hasRoute<LiveTvRoute>() == true
                "nav_movies" -> currentDestination?.hasRoute<MoviesRoute>() == true && !uiState.moviesRecentRequested
                "side_recent" -> currentDestination?.hasRoute<MoviesRoute>() == true && uiState.moviesRecentRequested
                "nav_series" -> currentDestination?.hasRoute<SeriesRoute>() == true
                "nav_sports" -> currentDestination?.hasRoute<SportsRoute>() == true
                "side_continue" -> currentDestination?.hasRoute<MyListRoute>() == true && requestedMyListTab == 1
                "nav_mylist" -> currentDestination?.hasRoute<MyListRoute>() == true && requestedMyListTab == 0
                "nav_profile" -> currentDestination?.hasRoute<ProfileRoute>() == true
                "nav_settings" -> currentDestination?.hasRoute<SettingsRoute>() == true
                "nav_admin" -> currentDestination?.hasRoute<AdminRoute>() == true
                else -> false
            }
        }

        fun navigateFromSideMenu(dest: TopLevelDestination) {
            when (dest.testTag) {
                "side_continue" -> viewModel.selectMyListTab(1)
                "nav_mylist" -> viewModel.selectMyListTab(0)
                "side_recent" -> viewModel.setMoviesRecentRequested(true)
                "nav_movies" -> viewModel.setMoviesRecentRequested(false)
            }
            navigateTopLevel(dest.route)
        }

        val drawerOpenAction: (() -> Unit)? = if (!useRail && showChrome) {
            { uiScope.launch { drawerState.open() } }
        } else {
            null
        }

        LaunchedEffect(showChrome, useRail) {
            if ((!showChrome || useRail) && drawerState.isOpen) {
                drawerState.close()
            }
        }

        val openAdminStudioAction: (() -> Unit)? = if (uiState.isAdmin) {
            { navController.navigate(AdminRoute) }
        } else {
            null
        }

        CompositionLocalProvider(
            LocalOpenDrawerAction provides drawerOpenAction,
            LocalIsAdminUser provides uiState.isAdmin,
            LocalOpenAdminStudioAction provides openAdminStudioAction
        ) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = !useRail && showChrome,
                drawerContent = {
                    if (!useRail) {
                        ModalDrawerSheet(
                            drawerContainerColor = ObsidianBg,
                            modifier = Modifier.width(268.dp)
                        ) {
                            VexoraCinematicSideMenu(
                                destinations = sideMenuDestinations,
                                isSelected = checkSideSelected,
                                isAdmin = uiState.isAdmin,
                                onSelectDestination = { dest ->
                                    uiScope.launch { drawerState.close() }
                                    navigateFromSideMenu(dest)
                                },
                                tagPrefix = "drawer_",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        if (showChrome) {
                            SnackbarHost(hostState = snackbarHostState)
                        }
                    },
                    bottomBar = {
                        if (showChrome && !useRail) {
                            Column {
                                if (christmasModeEnabled) {
                                    ChristmasHairlineDivider()
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.5.dp)
                                            .background(
                                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                    listOf(
                                                        VexoraCyan.copy(alpha = 0.7f),
                                                        com.example.ui.theme.VexoraViolet.copy(alpha = 0.7f),
                                                        com.example.ui.theme.VexoraAmber.copy(alpha = 0.65f),
                                                        VexoraCyan.copy(alpha = 0.7f)
                                                    )
                                                )
                                            )
                                    )
                                }
                                NavigationBar(
                                    containerColor = ObsidianSurface.copy(alpha = 0.98f),
                                    contentColor = TextPrimary,
                                    tonalElevation = 0.dp,
                                    windowInsets = NavigationBarDefaults.windowInsets
                                ) {
                                    destinations.forEach { dest ->
                                        val selected = when (dest.route) {
                                            is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                            is LiveTvRoute -> currentDestination?.hasRoute<LiveTvRoute>() == true
                                            is SeriesRoute -> currentDestination?.hasRoute<SeriesRoute>() == true
                                            is MyListRoute -> currentDestination?.hasRoute<MyListRoute>() == true
                                            is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                            else -> false
                                        }
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(dest.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = dest.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = VexoraCyan,
                                                selectedTextColor = VexoraCyan,
                                                indicatorColor = VexoraCyan.copy(alpha = 0.16f),
                                                unselectedIconColor = TextMuted,
                                                unselectedTextColor = TextMuted
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showChrome && useRail) {
                            VexoraCinematicSideMenu(
                                destinations = sideMenuDestinations,
                                isSelected = checkSideSelected,
                                isAdmin = uiState.isAdmin,
                                onSelectDestination = { dest -> navigateFromSideMenu(dest) },
                                tagPrefix = "",
                                sidebarWidth = sidebarWidth
                            )
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        enterTransition = { fadeIn(tween(180)) },
                        exitTransition = { fadeOut(tween(150)) },
                        popEnterTransition = { fadeIn(tween(180)) },
                        popExitTransition = { fadeOut(tween(150)) }
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                userPhotoUrl = userPhotoUrl,
                                onSearchClick = {
                                    viewModel.openSearchScoped(SearchContentScope.ALL)
                                    navController.navigate(SearchRoute)
                                },
                                onAccountClick = { showAccountDialog = true },
                                onPlayChannel = { channel ->
                                    viewModel.saveChannelWatch(channel)
                                    navController.navigate(
                                        PlayerRoute(itemType = "CHANNEL", itemId = channel.id)
                                    )
                                },
                                onOpenSeries = { series ->
                                    navController.navigate(SeriesDetailRoute(seriesId = series.id))
                                },
                                onPlayFeaturedFirstEpisode = { series ->
                                    val firstEp = series.episodes.firstOrNull()
                                    if (firstEp != null) {
                                        navController.navigate(
                                            PlayerRoute(
                                                itemType = "EPISODE",
                                                itemId = firstEp.id,
                                                seriesId = series.id
                                            )
                                        )
                                    } else {
                                        navController.navigate(SeriesDetailRoute(seriesId = series.id))
                                    }
                                },
                                onToggleFeaturedFavorite = { series ->
                                    viewModel.toggleSeriesFavorite(series)
                                },
                                onContinueWatchingClick = { progress ->
                                    navController.navigate(
                                        PlayerRoute(
                                            itemType = progress.itemType,
                                            itemId = progress.itemId,
                                            seriesId = progress.seriesId
                                        )
                                    )
                                },
                                onSeeAllChannels = { navigateTopLevel(LiveTvRoute) },
                                onSeeAllSeries = { genre ->
                                    if (genre != null) {
                                        viewModel.selectSeriesGenre(genre)
                                    }
                                    navigateTopLevel(SeriesRoute)
                                },
                                onOpenFootballLeague = { league ->
                                    viewModel.selectFootballLeague(league)
                                    navigateTopLevel(LiveTvRoute)
                                },
                                onOpenSportsChannels = {
                                    viewModel.selectChannelCategory(ChannelCategory.SPORTS)
                                    navigateTopLevel(LiveTvRoute)
                                },
                                onOpenChannelCategory = { category ->
                                    viewModel.selectChannelCategory(category)
                                    navigateTopLevel(LiveTvRoute)
                                },
                                onLoadMoreSeries = { viewModel.loadMoreArchiveSeries() },
                                onCountryClick = { showCountrySheet = true },
                                onSettingsClick = { showSettingsSheet = true },
                                onOpenUpdates = { navigateTopLevel(SettingsRoute) },
                                onDownloadUpdate = {
                                    requestNotificationPermissionIfNeeded(forceAsk = true)
                                    viewModel.downloadAvailableUpdate(context)
                                },
                                onOpenMoviesHub = { navigateTopLevel(MoviesRoute) },
                                onOpenSportsHub = { navigateTopLevel(SportsRoute) },
                                onOpenProfile = { navigateTopLevel(ProfileRoute) },
                                onOpenAdminPanel = { navController.navigate(AdminRoute) },
                                onOpenFavorites = { navigateTopLevel(MyListRoute) },
                                studioConfig = studioState.config,
                                onCheckForUpdates = {
                                    requestNotificationPermissionIfNeeded(forceAsk = true)
                                    viewModel.checkForAppUpdates(context)
                                },
                                onOpenAdminUpdatePrompt = if (uiState.isAdmin) {
                                    { showAdminUpdatePromptDialog = true }
                                } else null
                            )
                        }

                        composable<LiveTvRoute> {
                            LiveTvScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                userPhotoUrl = userPhotoUrl,
                                onSearchClick = {
                                    viewModel.openSearchScoped(SearchContentScope.LIVE_TV)
                                    navController.navigate(SearchRoute)
                                },
                                onAccountClick = { showAccountDialog = true },
                                onSelectCategory = viewModel::selectChannelCategory,
                                onSelectLeague = viewModel::selectFootballLeague,
                                onPlayChannel = { channel ->
                                    viewModel.saveChannelWatch(channel)
                                    navController.navigate(
                                        PlayerRoute(itemType = "CHANNEL", itemId = channel.id)
                                    )
                                },
                                onToggleFavorite = viewModel::toggleChannelFavorite,
                                onLoadPublicChannels = viewModel::loadPublicSpanishChannels,
                                onCleanDeadChannels = viewModel::cleanDeadAndWeakChannels,
                                onLoadHorrorSeriesIptv = viewModel::loadHorrorAndSeriesIptv,
                                onLoadSportsIptv = viewModel::loadGuatemalaAndUsaSportsIptv,
                                onLoadLaLigaChampionsIptv = viewModel::loadLaLigaAndChampionsIptv,
                                onLoadEspnProIptv = viewModel::loadEspnProSignals,
                                onCountryClick = { showCountrySheet = true },
                                onSettingsClick = { showSettingsSheet = true }
                            )
                        }

                        composable<SeriesRoute> {
                            SeriesScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                userPhotoUrl = userPhotoUrl,
                                onSearchClick = {
                                    viewModel.openSearchScoped(SearchContentScope.SERIES)
                                    navController.navigate(SearchRoute)
                                },
                                onAccountClick = { showAccountDialog = true },
                                onSelectGenre = viewModel::selectSeriesGenre,
                                onOpenSeries = { series ->
                                    navController.navigate(SeriesDetailRoute(seriesId = series.id))
                                },
                                onLoadMoreSeries = { viewModel.loadMoreArchiveSeries() },
                                onOpenIptvChannels = { category ->
                                    viewModel.selectChannelCategory(category)
                                    navigateTopLevel(LiveTvRoute)
                                },
                                onCountryClick = { showCountrySheet = true },
                                onSettingsClick = { showSettingsSheet = true }
                            )
                        }

                        composable<MyListRoute> {
                            MyListScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                userPhotoUrl = userPhotoUrl,
                                requestedTab = requestedMyListTab,
                                onSelectTab = viewModel::selectMyListTab,
                                onSearchClick = {
                                    viewModel.openSearchScoped(SearchContentScope.ALL)
                                    navController.navigate(SearchRoute)
                                },
                                onAccountClick = { showAccountDialog = true },
                                onOpenFavoriteChannel = { channel ->
                                    viewModel.saveChannelWatch(channel)
                                    navController.navigate(
                                        PlayerRoute(itemType = "CHANNEL", itemId = channel.id)
                                    )
                                },
                                onOpenFavoriteSeries = { series ->
                                    navController.navigate(SeriesDetailRoute(seriesId = series.id))
                                },
                                onRemoveFavorite = { fav ->
                                    viewModel.removeFavorite(fav)
                                },
                                onResumeHistory = { progress ->
                                    navController.navigate(
                                        PlayerRoute(
                                            itemType = progress.itemType,
                                            itemId = progress.itemId,
                                            seriesId = progress.seriesId
                                        )
                                    )
                                },
                                onClearHistory = viewModel::clearHistory,
                                onExploreChannels = { navigateTopLevel(LiveTvRoute) },
                                onCountryClick = { showCountrySheet = true },
                                onSettingsClick = { showSettingsSheet = true }
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsScreen(
                                userEmail = userEmail,
                                userPhotoUrl = userPhotoUrl,
                                keepScreenOn = keepScreenOn,
                                christmasModeEnabled = christmasModeEnabled,
                                snowfallEnabled = snowfallEnabled,
                                selectedCountry = uiState.selectedCountry,
                                voiceSettings = uiState.voiceSettings,
                                appUpdateState = uiState.appUpdateState,
                                appUpdateDownloadState = uiState.appUpdateDownloadState,
                                onSearchClick = { navController.navigate(SearchRoute) },
                                onAccountClick = { showAccountDialog = true },
                                onCountryClick = { showCountrySheet = true },
                                onToggleKeepScreenOn = { enabled ->
                                    keepScreenOn = enabled
                                    prefs.edit().putBoolean("keep_screen_on", enabled).apply()
                                },
                                onToggleChristmasMode = onToggleChristmasMode,
                                onToggleSnowfall = onToggleSnowfall,
                                onCheckForUpdates = {
                                    requestNotificationPermissionIfNeeded(forceAsk = true)
                                    viewModel.checkForAppUpdates(context)
                                },
                                onDownloadUpdate = {
                                    requestNotificationPermissionIfNeeded(forceAsk = true)
                                    viewModel.downloadAvailableUpdate(context)
                                },
                                onSaveDownloadedApkToUri = { path, uri ->
                                    viewModel.saveDownloadedApkToUri(context, path, uri)
                                },
                                onSyncCatalog = { viewModel.syncCatalogFromSettings() },
                                onSelectCountry = viewModel::selectCountry,
                                onOpenVoiceChanger = { showGlobalVoiceSheet = true },
                                onOpenAdminUpdatePrompt = if (uiState.isAdmin) {
                                    { showAdminUpdatePromptDialog = true }
                                } else null
                            )
                        }

                        composable<MoviesRoute> {
                            MoviesScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                userPhotoUrl = userPhotoUrl,
                                onSearchClick = {
                                    viewModel.openSearchScoped(SearchContentScope.MOVIES)
                                    navController.navigate(SearchRoute)
                                },
                                onAccountClick = { showAccountDialog = true },
                                onOpenMovie = { movie ->
                                    navController.navigate(SeriesDetailRoute(seriesId = movie.id))
                                },
                                onPlayMovieFirst = { movie ->
                                    val firstEp = movie.episodes.firstOrNull()
                                    if (firstEp != null) {
                                        navController.navigate(
                                            PlayerRoute(
                                                itemType = "EPISODE",
                                                itemId = firstEp.id,
                                                seriesId = movie.id
                                            )
                                        )
                                    } else {
                                        navController.navigate(SeriesDetailRoute(seriesId = movie.id))
                                    }
                                },
                                onLoadMoreMovies = { viewModel.loadMoreArchiveSeries(com.example.model.SeriesGenre.MOVIES) },
                                onOpenFavoritesTab = {
                                    viewModel.selectMyListTab(0)
                                    navigateTopLevel(MyListRoute)
                                },
                                onCountryClick = { showCountrySheet = true },
                                onSettingsClick = { showSettingsSheet = true }
                            )
                        }

                        composable<SportsRoute> {
                            SportsScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                userPhotoUrl = userPhotoUrl,
                                onSearchClick = { navController.navigate(SearchRoute) },
                                onAccountClick = { showAccountDialog = true },
                                onPlayChannel = { channel ->
                                    viewModel.saveChannelWatch(channel)
                                    navController.navigate(
                                        PlayerRoute(itemType = "CHANNEL", itemId = channel.id)
                                    )
                                },
                                onOpenChannelCategory = { category ->
                                    viewModel.selectChannelCategory(category)
                                    navigateTopLevel(LiveTvRoute)
                                },
                                onSyncSportsIptv = viewModel::loadLaLigaAndChampionsIptv,
                                onCountryClick = { showCountrySheet = true },
                                onSettingsClick = { showSettingsSheet = true }
                            )
                        }

                        composable<ProfileRoute> {
                            ProfileScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                userDisplayName = userDisplayName,
                                userPhotoUrl = userPhotoUrl,
                                isGuestMode = currentUser == null,
                                onSearchClick = { navController.navigate(SearchRoute) },
                                onAccountClick = { showAccountDialog = true },
                                onSelectAvatarPreset = viewModel::updateAvatarPreset,
                                onUpdateCustomAvatarUri = viewModel::updateCustomAvatarUri,
                                onUpdateLanguage = viewModel::updatePreferredLanguage,
                                onUpdateNotifications = viewModel::updateNotificationPreferences,
                                onSetParentalControl = viewModel::setParentalControl,
                                onUnlockParentalSession = viewModel::unlockParentalSession,
                                onLockParentalSession = viewModel::lockParentalSession,
                                onOpenFavorites = { navigateTopLevel(MyListRoute) },
                                onOpenSettings = { navigateTopLevel(SettingsRoute) },
                                onOpenAdminPanel = { navController.navigate(AdminRoute) },
                                onConnectGoogle = onConnectGoogle,
                                onSignOut = onSignOut,
                                onCountryClick = { showCountrySheet = true },
                                onSettingsTopClick = { showSettingsSheet = true }
                            )
                        }

                        composable<AdminRoute> {
                            AdminPanelScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                isGuestMode = currentUser == null,
                                studioState = studioState,
                                onBackClick = { navController.popBackStack() },
                                onConnectGoogle = onConnectGoogle,
                                onSaveCatalogItem = { id, type, title, subtitle, cat, url, img, s, e, pId, comp, sched ->
                                    viewModel.saveAdminCatalogItem(
                                        itemId = id,
                                        itemType = type,
                                        title = title,
                                        subtitle = subtitle,
                                        categoryOrGenre = cat,
                                        streamUrl = url,
                                        imageUrl = img,
                                        seasonNumber = s,
                                        episodeNumber = e,
                                        parentSeriesId = pId,
                                        competitionOrCountry = comp,
                                        scheduleLabel = sched
                                    )
                                },
                                onDeleteCatalogItem = viewModel::deleteAdminCatalogItem,
                                onSaveBanner = { id, title, sub, badge, cta, target, img ->
                                    viewModel.saveAdminBanner(id, title, sub, badge, cta, target, imageUrl = img)
                                },
                                onDeleteBanner = viewModel::deleteAdminBanner,
                                onSaveAnnouncement = viewModel::saveAdminAnnouncement,
                                onDeleteAnnouncement = viewModel::deleteAdminAnnouncement,
                                onSaveUserRole = viewModel::saveUserPermission,
                                onDeleteUserRole = viewModel::deleteUserPermission,
                                onSaveStudioConfig = studioViewModel::saveConfigWithBackup,
                                onCreateStudioBackup = studioViewModel::createManualBackup,
                                onRestoreStudioBackup = studioViewModel::restoreBackup,
                                onDeleteStudioBackup = studioViewModel::deleteBackup,
                                onAnalyzeWithAi = studioViewModel::analyzeWithAi,
                                onClearDiagnostics = studioViewModel::clearDiagnostics,
                                onUpdateAiRepairStatus = studioViewModel::updateAiRepairStatus,
                                onPublishRelease = studioViewModel::publishRelease,
                                onDeleteRelease = studioViewModel::deleteRelease,
                                onRunSecurityAuditLog = studioViewModel::logSecurityCheck,
                                onDismissStudioStatus = studioViewModel::dismissStatus
                            )
                        }

                        composable<SearchRoute> {
                            SearchScreen(
                                uiState = uiState,
                                smartState = smartSearchState,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSubmitQuery = viewModel::submitSmartSearch,
                                onSelectScope = viewModel::selectSearchScope,
                                onSelectSmartMediaType = viewModel::selectSmartMediaType,
                                onSelectGenre = viewModel::selectSearchGenre,
                                onSelectYearFilter = viewModel::selectSearchYear,
                                onSelectSortMode = viewModel::selectSearchSortMode,
                                onToggleOnlyPlayable = viewModel::toggleSmartOnlyPlayable,
                                onClearFilters = viewModel::clearSearchFilters,
                                onLoadNextSmartPage = viewModel::loadNextSmartSearchPage,
                                onRetrySmartSearch = viewModel::retrySmartSearch,
                                onOpenSmartItem = viewModel::openSmartSearchItem,
                                onPlaySmartItemDirect = { item ->
                                    val prepared = viewModel.prepareSmartPlayback(item)
                                    if (prepared != null) {
                                        navController.navigate(
                                            PlayerRoute(
                                                itemType = "EPISODE",
                                                itemId = prepared.second,
                                                seriesId = prepared.first
                                            )
                                        )
                                    } else {
                                        viewModel.openSmartSearchItem(item)
                                    }
                                },
                                onCloseSmartDetail = viewModel::closeSmartSearchDetail,
                                onRetrySmartDetailSources = viewModel::retrySmartDetailSources,
                                onPlaySmartDetailSource = { item, src ->
                                    val prepared = viewModel.prepareSmartPlayback(item, source = src)
                                    if (prepared != null) {
                                        navController.navigate(
                                            PlayerRoute(
                                                itemType = "EPISODE",
                                                itemId = prepared.second,
                                                seriesId = prepared.first
                                            )
                                        )
                                    }
                                },
                                onPlaySmartDetailEpisode = { item, ep ->
                                    val prepared = viewModel.prepareSmartPlayback(item, episodeId = ep.id, source = ep.playbackSource)
                                    if (prepared != null) {
                                        navController.navigate(
                                            PlayerRoute(
                                                itemType = "EPISODE",
                                                itemId = prepared.second,
                                                seriesId = prepared.first
                                            )
                                        )
                                    }
                                },
                                onRemoveRecentQuery = viewModel::removeRecentSmartQuery,
                                onClearRecentQueries = viewModel::clearRecentSmartQueries,
                                onBackClick = { navController.popBackStack() },
                                onPlayChannel = { channel ->
                                    viewModel.saveChannelWatch(channel)
                                    navController.navigate(
                                        PlayerRoute(itemType = "CHANNEL", itemId = channel.id)
                                    )
                                },
                                onToggleFavoriteChannel = viewModel::toggleChannelFavorite
                            )
                        }

                        composable<SeriesDetailRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<SeriesDetailRoute>()
                            val series = uiState.series.find { it.id == route.seriesId }
                                ?: viewModel.getSeries(route.seriesId)
                            if (series != null) {
                                val similar = remember(series.id, uiState.series) {
                                    uiState.series
                                        .filter { it.id != series.id && it.genre == series.genre }
                                        .ifEmpty { uiState.series.filter { it.id != series.id } }
                                        .take(10)
                                }
                                SeriesDetailScreen(
                                    series = series,
                                    isFavorite = uiState.favoriteIds.contains(series.id),
                                    watchHistory = uiState.watchHistory,
                                    isLoadingEpisodes = uiState.isLoadingSeriesEpisodes,
                                    similarSeries = similar,
                                    onSeriesOpened = viewModel::ensureSeriesEpisodesLoaded,
                                    onBackClick = { navController.popBackStack() },
                                    onToggleFavorite = { viewModel.toggleSeriesFavorite(series) },
                                    onPlayEpisode = { episode ->
                                        navController.navigate(
                                            PlayerRoute(
                                                itemType = "EPISODE",
                                                itemId = episode.id,
                                                seriesId = series.id
                                            )
                                        )
                                    },
                                    onOpenSeries = { other ->
                                        navController.navigate(SeriesDetailRoute(seriesId = other.id))
                                    }
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }

                        composable<PlayerRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<PlayerRoute>()
                            if (route.itemType == "CHANNEL") {
                                val channel = uiState.channels.find { it.id == route.itemId }
                                    ?: uiState.channels.firstOrNull()
                                if (channel == null) {
                                    LaunchedEffect(Unit) { navController.popBackStack() }
                                } else {
                                    val zappingPool = remember(channel.id, uiState.filteredChannels, uiState.countryChannels) {
                                        viewModel.channelsForZappingContext(channel)
                                    }
                                    VideoPlayerScreen(
                                        isChannel = true,
                                        title = channel.name,
                                        subtitle = channel.currentProgram,
                                        streamUrl = channel.streamUrl,
                                        fallbackStreamUrl = channel.fallbackStreamUrl,
                                        initialPositionMs = 0L,
                                        isFavorite = uiState.favoriteIds.contains(channel.id),
                                        channelsForZapping = zappingPool,
                                        seriesForEpisodes = null,
                                        currentItemId = channel.id,
                                        voiceSettings = uiState.voiceSettings,
                                        onSelectAudioLanguage = viewModel::selectAudioLanguage,
                                        onSelectVoicePreset = viewModel::selectVoicePresetForLanguage,
                                        onSelectTtsVoice = viewModel::selectTtsVoiceForLanguage,
                                        onResetVoiceSettings = viewModel::resetVoiceSettings,
                                        onBackClick = { navController.popBackStack() },
                                        onToggleFavorite = { viewModel.toggleChannelFavorite(channel) },
                                        onSelectChannel = { nextChannel ->
                                            viewModel.saveChannelWatch(nextChannel)
                                            navController.navigate(
                                                PlayerRoute(
                                                    itemType = "CHANNEL",
                                                    itemId = nextChannel.id
                                                )
                                            ) {
                                                popUpTo<PlayerRoute> { inclusive = true }
                                            }
                                        },
                                        onSelectEpisode = {},
                                        onSaveProgress = { _, _ -> },
                                        keepScreenOnEnabled = keepScreenOn
                                    )
                                }
                            } else {
                                val series = route.seriesId?.let { id ->
                                    uiState.series.find { it.id == id } ?: viewModel.getSeries(id)
                                } ?: uiState.series.firstOrNull()
                                if (series == null) {
                                    LaunchedEffect(Unit) { navController.popBackStack() }
                                } else {
                                    LaunchedEffect(series.id, series.episodesLoaded) {
                                        if (!series.episodesLoaded) {
                                            viewModel.ensureSeriesEpisodesLoaded(series.id)
                                        }
                                    }
                                    val episode = series.episodes.find { it.id == route.itemId }
                                        ?: series.episodes.firstOrNull()
                                        ?: uiState.series.firstNotNullOfOrNull { it.episodes.firstOrNull() }
                                    if (episode == null) {
                                        LaunchedEffect(Unit) { navController.popBackStack() }
                                    } else {
                                        VideoPlayerScreen(
                                            isChannel = false,
                                            title = "${series.title} • ${episode.title}",
                                            subtitle = "Temporada ${episode.season}, Episodio ${episode.episodeNumber}",
                                            streamUrl = episode.streamUrl,
                                            fallbackStreamUrl = episode.fallbackStreamUrl,
                                            initialPositionMs = viewModel.getSavedPositionForEpisode(episode.id),
                                            isFavorite = uiState.favoriteIds.contains(series.id),
                                            channelsForZapping = emptyList(),
                                            seriesForEpisodes = series,
                                            currentItemId = episode.id,
                                            voiceSettings = uiState.voiceSettings,
                                            onSelectAudioLanguage = viewModel::selectAudioLanguage,
                                            onSelectVoicePreset = viewModel::selectVoicePresetForLanguage,
                                            onSelectTtsVoice = viewModel::selectTtsVoiceForLanguage,
                                            onResetVoiceSettings = viewModel::resetVoiceSettings,
                                            onBackClick = { navController.popBackStack() },
                                            onToggleFavorite = { viewModel.toggleSeriesFavorite(series) },
                                            onSelectChannel = {},
                                            onSelectEpisode = { nextEp ->
                                                navController.navigate(
                                                    PlayerRoute(
                                                        itemType = "EPISODE",
                                                        itemId = nextEp.id,
                                                        seriesId = series.id
                                                    )
                                                ) {
                                                    popUpTo<PlayerRoute> { inclusive = true }
                                                }
                                            },
                                            onSaveProgress = { pos, dur ->
                                                viewModel.saveEpisodeProgress(series, episode, pos, dur)
                                            },
                                            keepScreenOnEnabled = keepScreenOn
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

        if (christmasModeEnabled && snowfallEnabled && showChrome) {
            ChristmasSnowfallOverlay(modifier = Modifier.fillMaxSize())
        }
    }

    if (showAccountDialog) {
        AccountProfileDialog(
            displayName = userDisplayName,
            email = userEmail.orEmpty(),
            photoUrl = userPhotoUrl,
            favoritesCount = uiState.favorites.size,
            historyCount = uiState.watchHistory.size,
            isGuestMode = currentUser == null,
            isAdmin = uiState.isAdmin,
            onOpenAdminStudioClick = {
                showAccountDialog = false
                navController.navigate(AdminRoute)
            },
            onConnectGoogleClick = {
                showAccountDialog = false
                onConnectGoogle()
            },
            onOpenSettingsClick = {
                showAccountDialog = false
                navigateTopLevel(SettingsRoute)
            },
            onDismiss = { showAccountDialog = false },
            onSignOutClick = {
                showAccountDialog = false
                onSignOut()
            }
        )
    }

    if (showAdminUpdatePromptDialog && uiState.isAdmin) {
        AdminUpdatePromptDialog(
            adminEmail = userEmail,
            studioConfig = studioState.config,
            diagnosticEvents = studioState.diagnosticEvents,
            aiRepairs = studioState.aiRepairs,
            onCheckOfficialApk = {
                requestNotificationPermissionIfNeeded(forceAsk = true)
                viewModel.checkForAppUpdates(context)
                navigateTopLevel(SettingsRoute)
            },
            onDismiss = { showAdminUpdatePromptDialog = false }
        )
    }

    if (showCountrySheet) {
        CountryPickerSheet(
            selectedCountry = uiState.selectedCountry,
            onSelectCountry = viewModel::selectCountry,
            onDismiss = { showCountrySheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            keepScreenOn = keepScreenOn,
            christmasModeEnabled = christmasModeEnabled,
            snowfallEnabled = snowfallEnabled,
            selectedCountry = uiState.selectedCountry,
            voiceSettings = uiState.voiceSettings,
            appUpdateState = uiState.appUpdateState,
            appUpdateDownloadState = uiState.appUpdateDownloadState,
            onToggleKeepScreenOn = { enabled ->
                keepScreenOn = enabled
                prefs.edit().putBoolean("keep_screen_on", enabled).apply()
            },
            onToggleChristmasMode = onToggleChristmasMode,
            onToggleSnowfall = onToggleSnowfall,
            onCheckForUpdates = {
                requestNotificationPermissionIfNeeded(forceAsk = true)
                viewModel.checkForAppUpdates(context)
            },
            onDownloadUpdate = {
                requestNotificationPermissionIfNeeded(forceAsk = true)
                viewModel.downloadAvailableUpdate(context)
            },
            onSaveDownloadedApkToUri = { path, uri ->
                viewModel.saveDownloadedApkToUri(context, path, uri)
            },
            onSyncCatalog = { viewModel.syncCatalogFromSettings() },
            onSelectCountry = viewModel::selectCountry,
            onOpenVoiceChanger = {
                showSettingsSheet = false
                showGlobalVoiceSheet = true
            },
            onOpenAdminUpdatePrompt = if (uiState.isAdmin) {
                {
                    showSettingsSheet = false
                    showAdminUpdatePromptDialog = true
                }
            } else null,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showGlobalVoiceSheet) {
        VoiceLanguageSheet(
            videoTitle = "Vexora TV",
            videoSubtitle = "Configuración global de idioma y voz",
            audioTracks = emptyList(),
            settings = uiState.voiceSettings,
            onDismiss = { showGlobalVoiceSheet = false },
            onSelectLanguage = viewModel::selectAudioLanguage,
            onSelectVoicePreset = viewModel::selectVoicePresetForLanguage,
            onSelectTtsVoice = viewModel::selectTtsVoiceForLanguage,
            onSelectAudioTrack = {},
            onResetAll = viewModel::resetVoiceSettings
        )
    }
}

@Composable
private fun VexoraCinematicSideMenu(
    destinations: List<TopLevelDestination>,
    isSelected: (TopLevelDestination) -> Boolean,
    isAdmin: Boolean = false,
    onSelectDestination: (TopLevelDestination) -> Unit,
    tagPrefix: String = "",
    sidebarWidth: androidx.compose.ui.unit.Dp = 216.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianSurfaceElevated, ObsidianSurface, ObsidianBg)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            VexoraBrandMark(modifier = Modifier.size(34.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "VEXORA TV",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    ),
                    color = TextPrimary
                )
                if (isAdmin) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VexoraAmber.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, VexoraAmber),
                        modifier = Modifier.testTag("${tagPrefix}side_menu_admin_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Administrador oficial",
                                tint = VexoraAmber,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "ADMIN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = VexoraAmber
                            )
                        }
                    }
                } else {
                    Text(
                        text = "STREAMING PREMIUM",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = VexoraCyan
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            destinations.forEach { dest ->
                val selected = isSelected(dest)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    border = if (selected) {
                        BorderStroke(1.dp, Brush.horizontalGradient(listOf(VexoraViolet, VexoraCyan)))
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .tvFocusHighlight(shape = RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectDestination(dest) }
                        .minimumInteractiveComponentSize()
                        .testTag("$tagPrefix${dest.testTag}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (selected) {
                                    Modifier.background(
                                        Brush.horizontalGradient(listOf(VexoraViolet, VexoraCyan.copy(alpha = 0.85f)))
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            tint = if (selected) Color.White else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) Color.White else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(listOf(VexoraViolet.copy(alpha = 0.7f), VexoraCyan.copy(alpha = 0.7f)))
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = VexoraAmber,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "VEXORA TV",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
                Text(
                    text = "Tu entretenimiento sin límites",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = VexoraCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

