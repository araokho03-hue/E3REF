package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AnalysisState
import com.example.data.AppTab
import com.example.data.AppThemeMode
import com.example.data.DiscoveryRepository
import com.example.data.OverlayScreen
import com.example.data.ScanMode
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.E3refDatabase
import com.example.data.preferences.SettingsRepository
import com.example.ui.E3refViewModel
import com.example.ui.components.AnalyzingOverlay
import com.example.ui.screens.AssistantChatScreen
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.E3refTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = E3refDatabase.getInstance(applicationContext)
        val aiRepository = PlaceholderAiRepository()
        val discoveryRepository = DiscoveryRepository(
            context = applicationContext,
            dao = db.discoveryDao(),
            aiRepository = aiRepository
        )
        val settingsRepository = SettingsRepository(applicationContext)
        val factory = E3refViewModel.Factory(
            context = applicationContext,
            discoveryRepository = discoveryRepository,
            settingsRepository = settingsRepository
        )

        setContent {
            val viewModel: E3refViewModel = viewModel(factory = factory)
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            E3refTheme(darkTheme = useDarkTheme) {
                E3refAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class NavTabItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainNavItems = listOf(
    NavTabItem(AppTab.Home, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTabItem(AppTab.History, R.string.nav_history, Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
    NavTabItem(AppTab.Camera, R.string.nav_camera, Icons.Rounded.CameraAlt, Icons.Outlined.CameraAlt, "nav_camera"),
    NavTabItem(AppTab.Favorites, R.string.nav_favorites, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
    NavTabItem(AppTab.Settings, R.string.nav_settings, Icons.Rounded.Person, Icons.Outlined.Person, "nav_settings")
)

@Composable
private fun E3refAppRoot(viewModel: E3refViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val overlayStack by viewModel.overlayStack.collectAsStateWithLifecycle()
    val scanMode by viewModel.scanMode.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allDiscoveries by viewModel.allDiscoveries.collectAsStateWithLifecycle()
    val filteredHistory by viewModel.filteredHistory.collectAsStateWithLifecycle()
    val favoriteDiscoveries by viewModel.favoriteDiscoveries.collectAsStateWithLifecycle()
    val filteredFavorites by viewModel.filteredFavorites.collectAsStateWithLifecycle()
    val historyQuery by viewModel.historyQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val favoritesQuery by viewModel.favoritesQuery.collectAsStateWithLifecycle()
    val activeDiscovery by viewModel.activeDiscovery.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val isChatSending by viewModel.isChatSending.collectAsStateWithLifecycle()

    var pendingInitialQuestion by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.analyzeGalleryImage(uri, scanMode)
        }
    }

    val openGallery: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    // Allow Back button to return to Home tab from secondary tabs
    BackHandler(enabled = overlayStack.isEmpty() && currentTab != AppTab.Home) {
        viewModel.selectTab(AppTab.Home)
    }

    val topOverlay = overlayStack.lastOrNull()
    val currentActiveDiscovery = activeDiscovery

    Box(modifier = Modifier.fillMaxSize()) {
        if (topOverlay != null && currentActiveDiscovery != null) {
            when (topOverlay) {
                is OverlayScreen.Result -> ResultScreen(
                    discovery = currentActiveDiscovery,
                    showConfidenceWarnings = settings.showConfidenceWarnings,
                    onBack = { viewModel.popOverlay() },
                    onToggleFavorite = { viewModel.toggleFavorite(currentActiveDiscovery) },
                    onSaveToHistory = { viewModel.saveTransientDiscovery(currentActiveDiscovery) },
                    onDelete = { viewModel.deleteDiscovery(currentActiveDiscovery.id) },
                    onOpenAssistant = { question ->
                        pendingInitialQuestion = question
                        viewModel.openAssistantChat(currentActiveDiscovery)
                    }
                )
                is OverlayScreen.AssistantChat -> AssistantChatScreen(
                    discovery = currentActiveDiscovery,
                    messages = activeChatMessages,
                    isSending = isChatSending,
                    initialQuestion = pendingInitialQuestion,
                    onBack = {
                        pendingInitialQuestion = null
                        viewModel.popOverlay()
                    },
                    onSendMessage = { question ->
                        viewModel.sendChatMessage(currentActiveDiscovery, question)
                    }
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                if (useRail) {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                mainNavItems.forEach { item ->
                                    val selected = currentTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                            TabContentHost(
                                currentTab = currentTab,
                                viewModel = viewModel,
                                settings = settings,
                                allDiscoveries = allDiscoveries,
                                filteredHistory = filteredHistory,
                                favoriteDiscoveries = favoriteDiscoveries,
                                filteredFavorites = filteredFavorites,
                                historyQuery = historyQuery,
                                selectedCategory = selectedCategory,
                                favoritesQuery = favoritesQuery,
                                scanMode = scanMode,
                                onPickFromGallery = openGallery,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                mainNavItems.forEach { item ->
                                    val selected = currentTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        TabContentHost(
                            currentTab = currentTab,
                            viewModel = viewModel,
                            settings = settings,
                            allDiscoveries = allDiscoveries,
                            filteredHistory = filteredHistory,
                            favoriteDiscoveries = favoriteDiscoveries,
                            filteredFavorites = filteredFavorites,
                            historyQuery = historyQuery,
                            selectedCategory = selectedCategory,
                            favoritesQuery = favoritesQuery,
                            scanMode = scanMode,
                            onPickFromGallery = openGallery,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }

        when (val state = analysisState) {
            is AnalysisState.Idle -> Unit
            is AnalysisState.Analyzing -> AnalyzingOverlay(
                mode = state.mode,
                imageUri = state.imageUri
            )
            is AnalysisState.Error -> {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissAnalysisError() },
                    title = { Text("تعذّر إكمال التحليل") },
                    text = { Text(state.message) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.dismissAnalysisError() }) {
                            Text("حسناً")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TabContentHost(
    currentTab: AppTab,
    viewModel: E3refViewModel,
    settings: com.example.data.UserSettings,
    allDiscoveries: List<com.example.data.local.DiscoveryEntity>,
    filteredHistory: List<com.example.data.local.DiscoveryEntity>,
    favoriteDiscoveries: List<com.example.data.local.DiscoveryEntity>,
    filteredFavorites: List<com.example.data.local.DiscoveryEntity>,
    historyQuery: String,
    selectedCategory: com.example.data.DiscoveryCategory,
    favoritesQuery: String,
    scanMode: ScanMode,
    onPickFromGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    Crossfade(targetState = currentTab, label = "tabCrossfade", modifier = modifier) { tab ->
        when (tab) {
            AppTab.Home -> HomeScreen(
                userName = settings.displayName,
                recentDiscoveries = allDiscoveries,
                trendingTopics = viewModel.trendingTopics,
                favoritesCount = favoriteDiscoveries.size,
                onOpenCamera = { mode -> viewModel.openCamera(mode) },
                onPickFromGallery = onPickFromGallery,
                onOpenHistory = { viewModel.selectTab(AppTab.History) },
                onOpenDiscovery = { id -> viewModel.openDiscovery(id) },
                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                onOpenTrendingTopic = { topic -> viewModel.openTrendingTopic(topic) }
            )
            AppTab.History -> HistoryScreen(
                discoveries = filteredHistory,
                query = historyQuery,
                selectedCategory = selectedCategory,
                onQueryChange = { viewModel.updateHistoryQuery(it) },
                onSelectCategory = { viewModel.selectCategory(it) },
                onOpenDiscovery = { id -> viewModel.openDiscovery(id) },
                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                onDeleteDiscovery = { id -> viewModel.deleteDiscovery(id) },
                onClearAll = { viewModel.clearAllHistory() },
                onRestoreExamples = { viewModel.restoreStarterExamples() }
            )
            AppTab.Camera -> CameraScreen(
                scanMode = scanMode,
                onModeChange = { viewModel.setScanMode(it) },
                createOutputFile = { viewModel.createCaptureOutputFile() },
                onCapturedFile = { file -> viewModel.analyzeCapturedFile(file, scanMode) },
                onPickFromGallery = onPickFromGallery,
                onUseSampleFrame = { viewModel.analyzeSampleFrame(scanMode) }
            )
            AppTab.Favorites -> FavoritesScreen(
                favorites = filteredFavorites,
                query = favoritesQuery,
                onQueryChange = { viewModel.updateFavoritesQuery(it) },
                onOpenDiscovery = { id -> viewModel.openDiscovery(id) },
                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                onExploreHome = { viewModel.selectTab(AppTab.Home) }
            )
            AppTab.Settings -> SettingsScreen(
                settings = settings,
                totalDiscoveries = allDiscoveries.size,
                totalFavorites = favoriteDiscoveries.size,
                totalOcrScans = allDiscoveries.count { it.scanModeId == ScanMode.OCR.id },
                isLiveAiEnabled = viewModel.isLiveAiEnabled,
                onUpdateName = { viewModel.updateDisplayName(it) },
                onUpdateTheme = { viewModel.updateThemeMode(it) },
                onUpdateOcrLanguage = { viewModel.updateOcrLanguage(it) },
                onUpdateAutoSave = { viewModel.updateAutoSave(it) },
                onUpdateConfidenceWarnings = { viewModel.updateConfidenceWarnings(it) },
                onClearAllHistory = { viewModel.clearAllHistory() }
            )
        }
    }
}
